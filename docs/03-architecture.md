# Architecture
Scope: [requirements](01-requirements.md). Versions and commands: [stack](02-stack.md). Limits and risks: [constraints and risks](04-constraints-and-risks.md). Choices: [decisions](decisions.md). Visual spec: [mockup D](mockups/d-mix/index.html).

Shape in one line: a **Python pipeline** on one free VM turns open data into **static files on R2**; the **Android app** reads those files plus the DPC radar API directly, and computes everything personal (current state, notifications, verification) **on the device**. One tiny **Worker** takes anonymous reports. No server answers per-user queries.

## Components
| Component | Responsibility | Depends on | Folder |
|---|---|---|---|
| App UI | Compose screens (home, hourly/daily, sea, mountain, aviation, map, places, settings, onboarding, attribution), navigation, theme tokens | core-domain, core-data, MapLibre | `android/app/src/main/.../ui/` |
| App background | WorkManager `CheckWorker` (every 15 min) and `MorningWorker` (daily), local notifications, ongoing notification, Glance widget | core-domain, core-data | `android/app/src/main/.../work/`, `.../widget/` |
| Map | MapLibre + OpenFreeMap basemap, PMTiles raster layers, GeoJSON layers (lightning, stations, warnings, reports), timeline, wind particles (custom GL layer) | core-data | `android/app/src/main/.../map/` |
| core-domain | Pure Kotlin (JVM, no Android imports, KMP-ready): models, rain fusion (R-01/R-02), intensity classes, nowcast sentence (R-07), nowcast→model handover (R-13), reliability labels (R-11), notification rules and dedup (R-26…R-30), verification scores (R-38), METAR/TAF decoder (R-16), feels-like, heat level, sun times, units, staleness rules (R-49) | nothing | `android/core-domain/` |
| core-data | Room, DataStore, OkHttp clients (R2, DPC radar, Worker), DTOs, repositories, bundled places DB | core-domain | `android/core-data/` |
| Pipeline jobs | Fetch sources, compute products, publish to R2, write manifest and health | sources below, R2 | `pipeline/src/prometeo/` |
| Pipeline deploy | systemd units and timers, bootstrap script, secrets template | VM | `pipeline/deploy/` |
| Places builder | Builds the bundled places SQLite (ISTAT comuni + GeoNames localities, FTS) and the Italy/radar-coverage masks | ISTAT, GeoNames, DPC | `pipeline/tools/` (output copied to `android/core-data/src/main/assets/`) |
| Worker (reports + file proxy) | `POST/GET /v1/reports`, rate limit, 1 h TTL; `GET /v1/files/*` serves R2 objects through the bucket binding (ETag, Range, Cache-Control) | D1, R2 binding | `worker/` |
| R2 bucket | Private bucket (no r2.dev), read only through the Worker: manifest, health, map tiles, point bundles, obs files | — | (cloud) |

Module rule: three Android modules (`app`, `core-domain`, `core-data`). A `feature-*` module is split out only when it brings its own heavy dependency or build time hurts (first candidate: the map with the wind-particle GL code). The pipeline is one Python package; one module per source, one per product.

## Main flows
### 1. "Raining now" on the device (R-01…R-05, R-49)
```mermaid
sequenceDiagram
  participant UI as Home / Widget
  participant D as core-data
  participant DPC as DPC radar API
  participant R2 as R2 (pipeline files)
  UI->>D: currentState(place)
  par direct radar
    D->>DPC: latest SRI frame time + value at place (small tile, see spike S-2)
  and pipeline files
    D->>R2: manifest.json (30 s cache)
    D->>R2: stations tile, nowcast tile, lightning, point bundle (only if id changed)
  end
  D->>UI: raw inputs with source + UTC time
  Note over UI: core-domain fuses: radar decides rain, station gives numbers (R-02);<br/>radar age >15 min banner, >60 min stations+model (R-49);<br/>pipeline down → DPC still gives "raining now"
```
- Foreground: refresh every 5 min while the app is visible. Background: every 15 min (WorkManager floor).
- If DPC is unreachable but the pipeline is up, step 0 of the nowcast tile stands in for the radar (labelled with its frame time).

### 2. Pipeline cycles (VM, systemd timers, UTC)
| Job | Timer | Steps |
|---|---|---|
| `radar` | every 5 min | DPC SRI (+ POH) → pysteps 1.21 extrapolation 0–120 min, 5-min steps, + motion vectors → PMTiles frames (observed + 24 nowcast) → sparse nowcast tiles per 2° region → manifest |
| `obs` | every 10 min | METAR/TAF + ARPA adapters → QC → stations tiles; DPC LTG → lightning JSON; satellite frame; DPC warnings (if new commit) → warnings JSON → manifest |
| `models` | every 20 min (poll) | New run of ICON-2I / ECMWF HRES+ENS / ECMWF waves / CAMS? → subset Italy → regrid to internal grid → model map PMTiles per hour/variable → assemble point bundles (latest of each source) → manifest |
| `daily` | 01:30 UTC | Yesterday's observed file per region (hourly radar rain from SRT1, hourly station T) for R-38/R-54; R2 cleanup safety pass |

Every job: write data files first, manifest last (under `flock`, one writer at a time), then update `health.json` and ping the dead-man switch. A failed job leaves the previous manifest valid.

### 3. Background notification check (R-26…R-30, R-34, R-35)
```mermaid
flowchart LR
  W[CheckWorker every 15 min] --> P[places: saved + last known position]
  P --> F[fetch manifest, nowcast tiles, lightning, warnings, DPC point value]
  F --> R[core-domain rules: rain within 30 min, strike ≤ 15 km, new yellow+ warning]
  R --> Q{quiet hours? already sent for this episode/warning/day?}
  Q -- no --> N[post local notification + NotificationLog]
  Q -- yes --> X[skip, log]
  F --> U[update widget + ongoing notification + obs samples]
```
- Lead time: nowcast latency (~5 min) + check interval (≤ 15 min, more under Doze) leaves ≥ 10 min of the 30 min warning. Stated in the help text.
- Morning summary (R-29): `MorningWorker`, one-off work re-enqueued daily for the chosen time (inexact, ±15 min).
- Background position: last foreground position by default; true background location only if the user opts in (extra permission).

## Data
### Entities
| Entity | Where | Written by | Notes |
|---|---|---|---|
| Place (favourites, order, name) | Room | app | Never leaves the device (R-50) |
| Settings, thresholds, quiet hours, units | DataStore | app | Defaults from [decisions](decisions.md) |
| Places search index | bundled SQLite asset (FTS) | places builder | ISTAT + GeoNames, CC-BY; offline search < 300 ms |
| Italy + radar-coverage masks | bundled asset | places builder | R-36 |
| Cached point bundles, tiles | Room blob table + OkHttp cache | app | Shown offline with age (R-48) |
| ForecastSnapshot (place, valid hour, run, rain, T) | Room | app | What the app showed yesterday → verification |
| VerificationDay, ArchiveDay | Room | app (core-domain scores) | R-38, R-54; kept 400 days |
| NotificationLog | Room | app | Dedup per episode / warning / day |
| Published products | R2 | pipeline | See layout |
| Reports | D1 | Worker | Rounded position, kind, time; deleted after 1 h |

### Internal grid and point forecasts without a server query
- Pipeline regrids every model to one regular **0.02° lat/lon grid** over Italy (~2 km, ICON-2I scale). ECMWF (0.1°/0.25°) is interpolated onto the same points.
- **Point bundles**: Italy is cut into **0.25° cells** (~1,000 with land or coast). One gzipped JSON per cell holds, for all grid points inside: ICON-2I hourly to +72 h (T, feels-like inputs, rain, snow, snow level, freezing level, wind/gust/dir, clouds L/M/H, humidity, pressure, visibility or fog proxy), ECMWF daily to +10 d, ensemble stats, CAMS pollen/AQ/UV (+4 d), waves (coastal cells), source + run time per block. Values quantised to integers, arrays per variable. Target 50–100 KB gz.
- The app computes the cell from lat/lon, downloads the bundle once per bundle id, picks the nearest grid point. No server code, any place in Italy.
- **ICON-2I extraction (spike S-1)**: if MeteoHub ships a regular lat/lon grid → xarray nearest selection. If native unstructured (GRIB grid template 101, needs the grid file) → build a nearest-neighbour index (KD-tree) from native cells to the 0.02° points once per grid version, cache it on disk, then gather. Same output either way. S-1 also confirms licence, fields (visibility? snow level?), runs/day, length, latency.
- **Reliability (R-11)**: pipeline computes per cell and day, from ECMWF ENS (50 members): rain probability (members > 1 mm), T max/min spread (std), precip spread. If ICON-2I EPS is public (S-1) it replaces ENS for days 1–2. The **thresholds live in core-domain** (one table, tested); the pipeline publishes raw stats only. Hourly rain probability: ICON-2I EPS if available, else ENS 3-hourly fraction.
- **Nowcast tiles**: per cycle and per 2° region (~12 regions), a sparse file: only 2 km cells with any rain in 0–120 min, each with 24 intensity classes (1 byte each) + motion vector. Dry region ≈ 100 B, rainy ≈ 5–20 KB gz.

### Verification (R-38) and archive (R-54) on the device
- Forecast side: at each refresh the app stores the hourly values it showed for each place (ForecastSnapshot, issued ≥ 12 h before the hour).
- Observed side: the `daily` job publishes per region yesterday's hourly radar rain (DPC SRT1 ≥ 0.1 mm) per 2 km cell and hourly station T. The app downloads it once a day for its places, so no gaps when the OS skipped background runs. Fallback when the file is missing: the app's own 15-min radar samples (hours without samples are excluded and the coverage is shown).
- core-domain scores rain yes/no per hour and T error vs nearest station; stores daily rows; shows yesterday and 30 days.

### Other sources
| Product | Source | Pipeline output | App use |
|---|---|---|---|
| Stations (R-03, R-25) | METAR aviationweather.gov (1 bbox request), ARPA adapters (one per region, enabled only with a recorded licence) | One normalised schema, QC (range, age), per-2°-region JSON; stations > 90 min dropped | Nearest valid station; map markers |
| METAR/TAF (R-16, R-52) | aviationweather.gov | `obs/aviation/latest.json` raw strings, Italian airports | Decoded on device |
| Warnings (R-23, R-27) | DPC bulletins repo `github.com/pcm-dpc` (one poll per 15 min, raw files) | `warnings/latest.json` (zone id → level today/tomorrow, issue time); zones GeoJSON simplified, versioned, rarely changes | Point-in-polygon for places on device; map fill |
| Gale warnings (R-14) | Source unverified (Meteoalarm Italy coastal events) | In warnings file when found | Sea view; else "model wind ≥ 34 kt" labelled as model |
| Pollen, AQ, UV (R-05, R-17) | CAMS Europe via ADS (key on VM), daily, 0.1° | Into point bundles | Values + source |
| Waves (R-14) | ECMWF open data wave stream (swh, mwd, mwp) | Into coastal point bundles | Sea view |
| Lightning (R-04, R-22, R-28) | DPC LTG product (10 min) | `obs/lightning/latest.json`: strikes of last 30 min (lat, lon, UTC) — format of LTG to confirm in S-2 | Distance/count on device; map layer aged by colour |
| Hail (R-53) | DPC POH | In nowcast tiles as a flag | Place warning |
| Satellite (R-19) | MTG FCI via EUMETSAT Data Store (key) or EUMETView WMS (terms unverified) | PMTiles frame per 10 min, last 3 h | Map layer |
| Cloud type (R-20) | EUMETView FCI Cloud Type RGB **if terms allow**; else derived from ICON-2I low/mid/high cloud + convective indices (CAPE, convective rain) | PMTiles per frame/hour, `kind: observed|model` | Legend says which one |
| Model comparison (R-39) | ICON-2I + ECMWF HRES already in bundles | — | Chart on device |

### Published layout on R2
```
v1/manifest.json                      mutable, Cache-Control max-age=30
v1/health.json                        mutable, max-age=30
v1/radar/<yyyymmddThhmmZ>.pmtiles     observed frames, last 2 h        (CC BY-SA)
v1/nowcast/<cycle>/f<+mm>.pmtiles     24 frames per cycle               (CC BY-SA)
v1/nowcast/<cycle>/r<region>.json.gz  sparse point nowcast + motion     (CC BY-SA)
v1/models/<model>/<run>/<var>/h<hh>.pmtiles   map fields, z0–6
v1/points/<bundleId>/<cell>.json.gz   point bundles (cell = lat_lon of SW corner)
v1/obs/stations/<time>/r<region>.json.gz
v1/obs/aviation/<time>.json.gz
v1/obs/lightning/<time>.json.gz
v1/obs/daily/<yyyy-mm-dd>/r<region>.json.gz   verification/archive input
v1/sat/<kind>/<time>.pmtiles
v1/warnings/<issue>.json, v1/warnings/zones-<version>.geojson.gz
```
- Every key except manifest and health is **immutable** (time or id in the key; `max-age=31536000, immutable`).
- `manifest.json`: `schema` (int), `minAppSchema`, `generated` (UTC), and per product: latest key(s), valid/run time, source, licence, attribution text. The app reads nothing that the manifest does not point to.
- Breaking format change → new prefix `v2/` published in parallel; old prefix kept until `minAppSchema` moves; app older than `minAppSchema` shows "aggiorna l'app".
- Retention: the pipeline deletes old keys itself (deletes are free): radar 2 h, nowcast 2 cycles, models 2 runs, points 2 bundles, obs 1 h, daily 35 days. Bucket lifecycle rule (3 days on short-lived prefixes) as safety net.

### Cache and staleness
| Product | Expected age | App behaviour when older |
|---|---|---|
| DPC radar (direct) | ≤ 10 min | > 15 min banner "radar non aggiornato"; > 60 min current state from stations + model, stated (R-49) |
| Nowcast | ≤ 10 min | > 15 min: chart hidden, sentence from model hourly, banner "previsione a breve non aggiornata"; notifications for rain use model only if the user enabled it |
| ICON-2I bundle | ≤ 15 h | > 18 h banner "previsioni in ritardo" with run time; values still shown |
| ECMWF | ≤ 20 h | same pattern |
| Stations | ≤ 90 min | station hidden, next nearest valid |
| Warnings | ≤ 24 h | "bollettino non disponibile", never "no warnings" |
| Whole pipeline (health `generated` > 30 min) | — | Single banner "dati ProMeteo non aggiornati, radar DPC attivo"; DPC path keeps working |
| Offline | — | Last cached data with age (R-48) |

### Sizes and limits (estimates; re-measure after S-1/S-2)
| Item | Per day | Steady storage | R2 class A writes / month |
|---|---|---|---|
| Radar + nowcast frames (25 PMTiles × 288 cycles, ~0.2 MB each) | ~1.4 GB written | ~15 MB | ~216k |
| Nowcast region tiles (12 × 288) | ~20 MB | < 1 MB | ~104k |
| Point bundles (~1,000 × ~5 updates) | ~400 MB | ~200 MB | ~150k |
| Model maps (~4 vars × 72 h × 2 runs, ~0.3 MB) | ~170 MB | ~170 MB | ~17k |
| Stations, aviation, lightning, satellite, warnings, manifest, health (10-min cadence) | ~100 MB | ~50 MB | ~60k |
| Daily obs (12 regions) | ~3 MB | ~100 MB | < 1k |
| **Total** | — | **< 1 GB of 10 GB** | **~550k of 1M** |

Class B reads (10M/month) scale with users: ~30–60 GETs per active user per day → fine up to ~5,000 users without an edge cache. Cadence knob: nowcast every 10 min halves the two largest write lines.

### Mobile data per refresh (typical)
| Refresh | Data |
|---|---|
| Foreground or background check, forecast unchanged | manifest 2 KB + DPC point read (S-2, target < 50 KB) + nowcast/station tiles 2–20 KB + lightning/warnings 1–5 KB ≈ **30–80 KB** |
| New forecast bundle for a place | + 50–100 KB per cell (≈ 5 times a day) |
| Background, 3 places, all day | ≈ 3–6 MB/day |
| Map animation (radar 2 h + nowcast, visible tiles) | ≈ 2–5 MB per full play, cached |

### Public read path (decision: Worker proxy)
- The app reads every pipeline file through the Worker (`GET /v1/files/<key>`), never from r2.dev; the base URL is one constant in `core-data`.
- Budget: Workers Free 100k requests/day shared by file reads and reports. Each PMTiles range request is one request, so map browsing is the biggest consumer.
- App rules: honour ETag/`304`; poll `manifest.json` at most every 5 min in foreground and every 15 min in background; never refetch a bundle whose id is unchanged; map tiles cached on disk for the frame's lifetime.
- The Worker counts requests per day in `health.json`; above 70 % of the daily budget the app stops non-essential refreshes (map prefetch) — upgrade path: own domain (~10 €/year, needs a new decision) before the public release.

### Reports Worker API (R-40)
- `POST /v1/reports` `{ "lat": 45.49, "lon": 9.19, "kind": "rain"|"heavy_rain"|"hail"|"snow"|"no_rain", "device": "<random install id>" }` → `201` / `400` / `429`. Server: validate schema, body ≤ 512 B, position inside Italy bbox, round to 0.01°, store `hash(device)` and `hash(ip + daily salt)` only.
- `GET /v1/reports` → reports of the last 60 min (Italy, small), edge-cached 60 s. Called only while the map shows the reports layer.
- Limits: 3 reports/hour/device (default from decisions), 10/hour/IP hash, 1 per 5 min per device per 1 km. Cron every 15 min deletes rows older than 1 h; reads filter by time anyway.
- Budget: Workers free 100k requests/day, D1 100k writes/day. A report never changes the computed state.

### Monitoring
- `v1/health.json`: per source `lastSuccess`, `lastError`, `lastErrorAt`, `dataTime`; per job duration and R2 ops this month (counted by the uploader).
- Dead-man switch: each successful `radar` cycle pings a free external check (e.g. healthchecks.io); missing pings for 20 min → email to the author. VM death or Oracle reclaim shows up here.
- systemd `OnFailure=` writes the error to health and journal; `journalctl` for details.

### Secrets
- On the VM only: R2 S3 token (write, bucket-scoped), CAMS ADS key, EUMETSAT key, MeteoHub login if needed. File `/etc/prometeo/secrets.env`, root 0600, loaded via systemd `EnvironmentFile`. Template in `pipeline/deploy/secrets.env.example`, never real values in git.
- Worker: IP-hash salt as a Worker secret. The app has **no secrets**: every read is public.

## Invariants
1. **No proprietary SDK** in the app: no Firebase, Play Services, Google Maps, analytics. Every dependency follows the policy in [stack](02-stack.md).
2. **No user data leaves the device** except anonymous reports (rounded position, kind, hashed random install id) and plain GETs of public files. No account, no tracking.
3. **Notifications are computed on the device** from public data. No push server.
4. **Boundaries**: `core-domain` has no Android, network or storage imports. UI never calls the network; only `core-data` does. The pipeline never serves requests; the app never needs the pipeline for "raining now".
5. **UTC inside**: all stored and published times are UTC (ISO 8601 `Z` or epoch seconds). Conversion to Europe/Rome happens only in UI formatting.
6. **Source + time on every value**: every published block and every domain value carries `source` and `time` (obs time or run time + lead). The UI can always show them in one tap (R-37).
7. **Licence attribution**: the manifest carries licence and attribution per product; the attribution screen and map attribution are built from it. Radar-derived outputs (frames, nowcast, hail, verification input) are published as **CC BY-SA 4.0** crediting Radar-DPC. A source with an unverified licence (ICON-2I, EUMETView, each ARPA dataset) is not published until its licence is recorded in [decisions](decisions.md).
8. **Manifest is the only entry point**: data keys are immutable; the manifest is written last; the app reads only what the manifest lists.
9. **Published formats are versioned** (`v1/` prefix, `schema` field). A breaking change needs a new prefix.
10. **User reports never change the computed state.**
11. **Secrets live only on the VM or as Worker secrets**, never in git or in the APK.
12. **Never claim "no rain" or "no warnings" from stale or missing data**: show the staleness instead (R-49).
13. **Italy only**: positions outside the Italy mask get the R-36 message, never a forecast.
14. **Italian UI strings only**, all in string resources (R-43).

## Where new code goes
| Type of change | Folder / module |
|---|---|
| New screen or UI component | `android/app/.../ui/<screen>/` |
| Map layer | `android/app/.../map/` (+ product in the pipeline) |
| Weather rule, threshold, sentence, score, decoder | `android/core-domain/` (pure Kotlin, table-driven tests) |
| New remote file, DTO, cache, Room table, setting | `android/core-data/` |
| Background job, notification, widget | `android/app/.../work/`, `.../widget/` |
| New data source (fetch + parse) | `pipeline/src/prometeo/sources/<source>.py` |
| New published product | `pipeline/src/prometeo/products/<product>.py` + manifest entry + layout above |
| Schedule change | `pipeline/deploy/*.timer` |
| Upload, manifest, health, retention | `pipeline/src/prometeo/publish/` |
| Grid / cell / region definitions | `pipeline/src/prometeo/grid.py` (mirrored in `core-domain` cell math; shared test vectors) |
| Bundled places or masks | `pipeline/tools/` → `android/core-data/src/main/assets/` |
| Reports API | `worker/src/` |

## Spikes before building on them
| ID | Question | Blocks |
|---|---|---|
| S-1 | ICON-2I on MeteoHub: licence, grid type (`grib_ls -p gridType`), fields, runs/day, length, latency; ICON-2I EPS public? | Point bundles, model maps, R-09, R-15, R-52 |
| S-2 | DPC radar API from a phone: smallest per-point read (WebP tile vs GeoTIFF), polling terms, LTG and POH formats | Flow 1, R-04, R-53 |
| S-3 | EUMETView / EUMETSAT Data Store terms for re-published FCI images and Cloud Type RGB | R-19, R-20 |
