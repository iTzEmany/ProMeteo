# Decisions
Register of every choice, the user's or taken autonomously. A changed decision is never deleted: a new one supersedes it.
New rows (from /pilot too): same columns. Agents write `D-1`; `commit-task.sh` assigns the number (the max between the file and origin/<base>, plus one). Who = user or autonomy.
| ID | Date | Question | Choice | Alternatives | How to revert | Who |
|---|---|---|---|---|---|---|
| D-2 | 2026-12-07 | Forecast/observation sources | Official open data only (ICON-2I MeteoHub, ECMWF open data, DPC radar, METAR, ARPA, EUMETSAT); never the Open-Meteo API | Open-Meteo API, commercial APIs | New decision | user |
| D-3 | 2026-12-07 | Project size and audience | Large: built for the author, friends/family and the general Italian public (public release) | Personal prototype only | New decision; drop release work | user |
| D-4 | 2026-12-07 | Geographic scope | Italy only | Europe, world | New decision | user |
| D-5 | 2026-12-07 | Forecast horizon | Up to 7–10 days; no seasonal | 15 days, seasonal | New decision | user |
| D-6 | 2026-12-07 | Professional tools / user reports | Not excluded from scope (user did not mark them as "not"); decided in round 2 | — | — | user |
| D-7 | 2026-12-07 | Running cost | 0 €/month; no paid server (user has none) | Paid VPS / cloud | New decision | user |
| D-8 | 2026-12-07 | Which features are essential for v1 | All candidates of current conditions, nowcast, forecast, special forecasts (sea, mountain, aviation, pollen), map layers, notifications, places, widgets, transparency, user reports, settings, a11y, offline (R-01…R-50, R-52) | Smaller v1 | Lower priorities in 01-requirements | user |
| D-9 | 2026-12-07 | Smartwatch | Deferred after v1 (R-51) | Useful in v1 | Change priority | user |
| D-10 | 2026-12-07 | Hail and heat waves; archive of past days | Useful in v1, after essentials (R-53, R-54) | Essential / deferred | Change priority | user |
| D-11 | 2026-12-07 | Radar vs station conflict | Radar decides rain; station gives numbers; one source only → "possible light rain" (R-02) | Station wins within 5 km; show both | New decision | user |
| D-12 | 2026-12-07 | Stale radar | > 15 min banner; > 60 min fallback to stations + model, stated (R-49) | Hide radar after 30 min | New decision | user |
| D-13 | 2026-12-07 | Outside Italy / radar gaps | "Italy only" message + search; radar gaps use stations + model, stated (R-36) | Show ECMWF abroad | New decision | user |
| D-14 | 2026-12-07 | Rain notification trigger | Rain (even light) within 30 min, one per episode (R-26) | 60 min, moderate+ | New decision | user |
| D-15 | 2026-12-07 | User reports | Anonymous, map only for 1 h, never change computed state, anti-spam (R-40) | Account-based, 3+ reports correct state | New decision | user |
| D-16 | 2026-12-07 | Verification scope | Per user's places: yesterday + 30 days rain yes/no vs radar, temperature vs station (R-38) | National public stats | New decision | user |
| D-17 | 2026-12-07 | Accounts | None; all user data on device (R-50) | Optional sync account | New decision | user |
| D-18 | 2026-12-07 | Default thresholds | Rain ≥ 0.1 mm/h; station valid < 90 min; lightning ≤ 15 km; morning summary 07:00; quiet hours 23–07 except red warnings; 3 reports/hour/device | — | User-editable settings | user |
| D-19 | 2026-12-07 | Share forecast/map | Not included (not chosen) | Share image/link | New requirement | user |
| D-20 | 2026-12-07 | Platforms | Android first, code base ready for iPhone later | Android+iOS now; Android+web; PWA only | New decision | user |
| D-21 | 2026-12-07 | One-off costs | Zero: no Play Store; signed APK + F-Droid | Google Play 25 $ | New decision (Play account) | user |
| D-22 | 2026-12-07 | Deadline | None, quality first | 1–2 months MVP | — | user |
| D-23 | 2026-12-07 | Code licence | GPL-3.0 open source | MIT/Apache; private | Relicense (all contributors) | user |
| D-24 | 2026-12-07 | Monetisation | Free, no ads, no tracking | Donations; ads/paid | New decision | user |
| D-25 | 2026-12-07 | Out of scope v1 | English UI, Android Auto, phones without Google services | Tablet layout (kept in scope: adaptive layout) | New decision | user |
| D-26 | 2026-12-07 | App framework | Native Kotlin Android + Jetpack Compose (iPhone later = new UI) | KMP + Compose Multiplatform; Flutter; React Native | New decision; shared logic could move to KMP modules | user |
| D-27 | 2026-12-07 | Pipeline host | Oracle Cloud Always Free VM (card for identity check only) | Own PC always on; GitHub Actions (ToS forbids serverless use) | New decision; pipeline is a plain Python service, portable | user |
| D-28 | 2026-12-07 | Radar access | App reads DPC radar directly for "raining now"; pipeline adds the 2 h nowcast | Pipeline only | New decision | user |
| D-29 | 2026-12-07 | Lock-screen widget (R-35) | Optional ongoing notification with current conditions + lock-screen widget only where Android supports it | Ongoing notification only; defer | New decision | user |
| D-30 | 2026-12-07 | Heat waves (R-53) | Derived from forecast temperature/humidity heat-stress thresholds, link to Ministry bulletins | Scrape Ministry pages; defer | New decision | user |
| D-31 | 2026-12-07 | Stack without real alternatives | Python 3.12 pipeline (xarray, eccodes, cfgrib, rasterio, rio-tiler, pmtiles, pysteps pinned 1.21.x); MapLibre + OpenFreeMap; static files on Cloudflare R2; user reports on Cloudflare Workers + D1; places from ISTAT + GeoNames; pollen/AQ from CAMS; waves from ECMWF | — | New decision | user |
| D-32 | 2026-12-07 | Minor stack choices | minSdk 26; Hilt; OkHttp; Python 3.13; no detekt until it supports Kotlin 2.5 | Koin; Ktor; Python 3.12 | New decision | user |
| D-33 | 2026-12-07 | Visual direction | Variant D (`docs/mockups/d-mix/`): pastel-consumer style of variant B + local radar map card on Home under the city header (from variant C). Tokens light: ground #f3f5f7, surface #fff, raised #f2f8fd, ink #1b1d1f, muted #5c6064, accent #1d5fd6 (soft #dcf1ff / ink #0a3a80); dark: ground #0b0e11, surface #161a1f, ink #eef1f4, accent #7db1ff. Weather tints bg/ink: rain #dcf1ff/#0a3a80, sun #ffecc7/#7a3e00, wind #dff3e4/#1d5130, DPC yellow warning #fff3b8/#5a4300, sea #d5f0f3/#0b4a55, mountain #ece8e1/#463d33; never red for ordinary rain. Radar palette (0.1/1/2.5/5/10/20/50+ mm/h): #c3e4f4 #74b9de #2c7fc0 #f3d33b #ee8a2b #c0440c #5a1a4e. Type Manrope (bundle it; fallback system), scale 12/14/16/20/28/32, weights 400–600, tabular numbers. Radius: cards 20, tiles 12, controls 10, pills full. Contrast ≥ 4.5:1 measured on light theme by the inspector; dark theme and radar palette under colour-blind simulation to verify in the first UI phase | A ledger; B alone; C true black | New decision; tokens live in one theme file | user |
| D-34 | 2026-12-07 | How the app reads pipeline files | Through the Cloudflare Worker (`/v1/files/*`, R2 binding), free, 100k requests/day shared with reports | r2.dev (rate-limited, not for production); own domain ~10 €/year | New decision (own domain before public release) | user |
| D-35 | 2026-12-07 | Nowcast publication cadence | Every 5 min, configurable | 10 min | Config knob | user |
| D-36 | 2026-12-07 | Verification observed data (R-38) | Daily pipeline file (radar SRT1 rain + station T), fallback to phone samples | Phone samples only | New decision | user |
| D-37 | 2026-12-07 | Cloud type source (R-20) | Derived from ICON-2I low/mid/high cloud + convective indices, labelled "modello"; switch to EUMETSAT observed product if its terms allow | EUMETSAT only | New decision after spike S-3 | user |
| D-38 | 2026-12-07 | Per-point forecast format | One gzip JSON per 0.25° cell (~1000 files/run), manifest written last | One archive per run read with range requests | New decision; pipeline writer + app reader | user |
| D-39 | 2026-12-07 | Location for background notifications | Last known foreground position + saved places, no extra permission; background location only if the user enables it | Always ask background location | New decision | user |
| D-40 | 2026-12-07 | Work mode | PRs on a new PUBLIC GitHub repo with CI, auto-merge when green | Private repo; local only | New decision | user |
| D-41 | 2026-12-07 | New dependencies | Free to add if maintained, GPL-compatible, no proprietary Google code | Always approved | New decision | user |
| D-42 | 2026-12-07 | Risk areas | Secrets/deploy; reports Worker; "raining now" + notifications; licences/attribution; published file format | — | Edit `.claude/pilot.md` | user |
| D-43 | 2026-12-07 | Prohibitions | No deploy without the user's ok; no intensive live API polling (fixtures in tests). Cloud resource creation and APK/F-Droid publishing not forbidden (accounts still need the user) | — | Edit `.claude/pilot.md` | user |
| D-44 | 2026-12-07 | Project skills | Installed (project-level, copied): wrangler, workers-best-practices (cloudflare/skills); jetpack-compose-performance (android/skills); maplibre-tile-sources, maplibre-pmtiles-patterns (maplibre/maplibre-agent-skills) | android-cli, gradle-run | Delete `.claude/skills/<name>` | user |
