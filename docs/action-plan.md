# Action plan
Phase state: todo · in progress · done. A phase closes only with verified criteria; each step is a small PR.
Every phase also requires: targeted tests and CI green, `docs/handoff.md` updated, new traps in `docs/gotchas.md`. UI phases compare with the visual spec `docs/mockups/d-mix/index.html` (decision "Visual direction" in [decisions](decisions.md)) at 360 px width on a test device.

## Phase 0 — Spikes on unverified sources
State: todo · Requirements: none (de-risks R-09, R-20, R-01) · Depends on: —
**Goal:** the facts the next phases build on are proven, not assumed (risk K-01, K-03).
**Steps:**
1. S-1 ICON-2I: download one real file set from MeteoHub; record licence text, grid type (`grib_ls -p gridType`), fields, steps, run times, sizes, latency — `pipeline/spikes/icon2i/` + `docs/sources/icon2i.md`
2. S-2 DPC radar: call `findLastProductByType` and `downloadProduct` for SRI, SRT1, LTG, POH a few times; record headers needed, CORS, format, projection, size, value of the Bologna pixel — `pipeline/spikes/dpc/` + `docs/sources/dpc-radar.md`
3. S-3 EUMETSAT: read EUMETView/Data Store terms and the FCI layer list; record whether reuse in a free public app is allowed — `docs/sources/eumetsat.md`
4. Record fixtures (small files) for tests: one ICON-2I subset, one SRI frame, one LTG — `pipeline/tests/fixtures/`, `android/core-data/src/test/resources/`
**Completion criteria:**
- [ ] Each `docs/sources/*.md` states licence (quoted, with URL and date), format, grid and the command + output that proves it — `ls docs/sources/{icon2i,dpc-radar,eumetsat}.md`
- [ ] Decisions recorded for each licence (publishable yes/no) — `grep -c "licence" docs/decisions.md`
- [ ] A test reads the SRI fixture and returns the Bologna pixel value — `cd pipeline && uv run pytest tests/spikes`
**Manual checks (user):** none.

## Phase 1 — "Piove adesso" on the phone, no server
State: todo · Requirements: R-01 (radar part), R-31, R-32, R-33, R-36, R-37, R-43, R-46, R-48, R-49 (radar part), NFR-01 · Depends on: Phase 0
**Goal:** install the APK, open it, and see whether it is raining now at the GPS position or a searched/saved place, straight from the DPC radar, with source and time.
**Visual spec:** `docs/mockups/d-mix/index.html` Home (header, "Piove adesso" card; map card arrives in Phase 3).
**Steps:**
1. Android skeleton per `docs/02-stack.md` (modules app, core-domain, core-data; Hilt; theme tokens from the decision) — `android/`
2. Places: bundled ISTAT + GeoNames DB, search, GPS, favourites, Italy mask (R-36) — `core-data/places`, `feature home`
3. DPC radar client + SRI pixel read for a position, cache, staleness rules (R-49 radar part) — `core-data/radar`, `core-domain/now`
4. Home "Piove adesso" card with intensity class, source and time (R-37), offline last data (R-48)
**Completion criteria:**
- [ ] Rain class from an SRI fixture at a position matches the table (0.1 mm/h threshold) — `cd android && ./gradlew :core-domain:testDebugUnitTest`
- [ ] Search "Castel" returns only Italian places in < 300 ms (unit benchmark) — `./gradlew :core-data:testDebugUnitTest --tests '*PlaceSearch*'`
- [ ] Position outside Italy → R-36 message (test) — `./gradlew :core-domain:testDebugUnitTest --tests '*ItalyMask*'`
- [ ] Debug APK builds — `./gradlew assembleDebug`
**Manual checks (user):** on a rainy day, the app says "Piove" when it rains outside (Redmi or Mi A3).

## Phase 2 — Pipeline and forecasts
State: todo · Requirements: R-02, R-03, R-09, R-10, R-11, R-12, R-42, R-52, NFR-03, NFR-04 · Depends on: Phase 1
**Goal:** hourly forecast to +72 h (ICON-2I) and 10 days (ECMWF) with reliability, nearest station values fused with the radar, all from the pipeline through the Worker.
**Steps:**
1. Pipeline skeleton (uv, ruff, mypy, pytest), manifest + health writer, R2 uploader — `pipeline/src/prometeo/`
2. Worker file proxy `GET /v1/files/*` with ETag/Range — `worker/`
3. ICON-2I job: per-0.25° cell JSON (hourly 72 h: sky, rain mm + probability, T, feels-like, wind, RH, pressure, visibility) — `pipeline/.../jobs/icon2i.py`
4. ECMWF job: daily 10 days + ensemble spread → reliability — `jobs/ecmwf.py`
5. Stations job: METAR + ARPA datasets with verified licences → one stations JSON — `jobs/stations.py`
6. App: forecast screens (hourly strip, 10-day list, details, sunrise/sunset), radar/station fusion (R-02), units setting (R-42)
7. VM deploy files (systemd timers, secrets template) — `pipeline/deploy/` (deploy itself only with the user's ok)
**Completion criteria:**
- [ ] Cell JSON from the ICON-2I fixture has 72 hourly rows with run time and source — `cd pipeline && uv run pytest tests/jobs/test_icon2i.py`
- [ ] Fusion table R-02 passes — `cd android && ./gradlew :core-domain:testDebugUnitTest --tests '*Fusion*'`
- [ ] Contract test: app reader parses the pipeline's fixture output — `./gradlew :core-data:testDebugUnitTest --tests '*Contract*'`
- [ ] Worker serves a file with ETag and 304 — `cd worker && npm test`
**Manual checks (user):** create Oracle VM, Cloudflare account, R2 bucket, ADS key (see handoff "Your turn"); approve the first deploy.

## Phase 3 — Next 2 hours and animated radar
State: todo · Requirements: R-06, R-07, R-08, R-13, R-18 · Depends on: Phase 2
**Goal:** minute-by-minute rain for the next 2 h, the sentence "Smette tra 25 min", cell motion, the Home radar map card and the full animated radar map.
**Visual spec:** `docs/mockups/d-mix/index.html` Home map card and Map screen.
**Steps:**
1. Nowcast job (pysteps 1.21.x) every 5 min: frames + motion vectors as PMTiles/COG, point series per cell — `jobs/nowcast.py`
2. App: nowcast chart and sentence (table-driven), nowcast → model handover (R-13)
3. MapLibre + OpenFreeMap basemap, radar layer with timeline −2 h…+1 h, Home map card
**Completion criteria:**
- [ ] Sentence table (≥ 15 cases) passes — `./gradlew :core-domain:testDebugUnitTest --tests '*NowcastSentence*'`
- [ ] Motion direction from a shifted fixture within ±20° — `cd pipeline && uv run pytest tests/jobs/test_nowcast.py`
- [ ] Map renders radar frames on device (screenshot 360 px compared with mockup) — breaker phase run
**Manual checks (user):** watch a real rain front on the map and the "smette tra" sentence.

## Phase 4 — Notifications, widgets, first run
State: todo · Requirements: R-26, R-28, R-29, R-30, R-34, R-35, R-45 · Depends on: Phase 3
**Goal:** the phone warns before rain and lightning, the morning summary arrives, the widget and the ongoing notification show the current state.
**Steps:**
1. CheckWorker (15 min) + foreground refresh; episode dedup; thresholds and quiet hours (DataStore)
2. Lightning near position from DPC LTG (R-28 needs R-04 data)
3. Glance home widget, ongoing notification, lock-screen widget where supported
4. Onboarding with permission explanations; battery-optimisation guidance for MIUI (K-06)
**Completion criteria:**
- [ ] Episode dedup and quiet-hours tables pass — `./gradlew :core-domain:testDebugUnitTest --tests '*Notification*'`
- [ ] WorkManager test with TestDriver fires one notification per episode — `./gradlew :app:testDebugUnitTest --tests '*CheckWorker*'`
**Manual checks (user):** 3 days with notifications on the Redmi (MIUI) and the Mi A3: note missed or late alerts.

## Phase 5 — Map layers and official warnings
State: todo · Requirements: R-04, R-19, R-20, R-21, R-22, R-23, R-24, R-25, R-27 · Depends on: Phase 3 (R-27 also Phase 4)
**Goal:** every map layer of the mockup works with legend, source and time; official DPC warnings on the map and as notifications.
**Steps:** 1. Satellite (per S-3) · 2. Cloud type derived from ICON-2I, labelled "modello" · 3. Model maps with hourly slider · 4. Lightning layer + R-04 card · 5. DPC bulletins → zones GeoJSON + R-27 notifications · 6. Wind particles (custom GL layer) · 7. Station markers
**Completion criteria:**
- [ ] Bulletin parser fixture → expected zones/colours — `cd pipeline && uv run pytest tests/jobs/test_bulletins.py`
- [ ] Each layer has legend + attribution from the manifest (unit test on layer registry) — `./gradlew :core-domain:testDebugUnitTest --tests '*Layer*'`
**Manual checks (user):** browse every layer on a phone; wind particles fluid on the Mi A3.

## Phase 6 — Special forecasts, air and pollen
State: todo · Requirements: R-05, R-14, R-15, R-16, R-17 · Depends on: Phase 2
**Goal:** sea, mountain, aviation, pollen, UV and air quality for any Italian place.
**Steps:** 1. ECMWF waves job · 2. Snow level / freezing level from ICON-2I · 3. METAR/TAF decoder in Italian · 4. CAMS pollen + AQ + UV job · 5. App screens
**Completion criteria:**
- [ ] METAR decoder table (≥ 20 real METARs) → expected Italian text — `./gradlew :core-domain:testDebugUnitTest --tests '*Metar*'`
- [ ] Waves and CAMS jobs from fixtures — `cd pipeline && uv run pytest tests/jobs/test_waves.py tests/jobs/test_cams.py`
**Manual checks (user):** check a coastal and a mountain place against meteoam.it.

## Phase 7 — Transparency and community
State: todo · Requirements: R-38, R-39, R-40, R-47 · Depends on: Phase 2, Phase 3
**Goal:** see how right yesterday's forecast was, compare models, send anonymous "piove qui" reports, read short explanations.
**Steps:** 1. Daily observed file job · 2. On-device verification store and screen · 3. Model comparison chart · 4. Reports Worker + D1 (rate limit, 1 h TTL) and map layer · 5. Term explanations
**Completion criteria:**
- [ ] Verification hit rate from fixture days — `./gradlew :core-domain:testDebugUnitTest --tests '*Verification*'`
- [ ] Worker refuses the 4th report in an hour and expires reports after 60 min — `cd worker && npm test`
**Manual checks (user):** approve the Worker deploy.

## Phase 8 — Polish and release
State: todo · Requirements: R-41, R-44, NFR-01, NFR-02, NFR-04 · Depends on: Phases 1–7
**Goal:** a signed APK for friends and family and an F-Droid submission ready.
**Steps:** 1. Theme follows system · 2. Accessibility audit (TalkBack labels, font scale 200 %, deuteranopia check of the radar palette) · 3. Credits screen from the manifest · 4. Signed release build, GitHub Release, F-Droid metadata (`fastlane/metadata/android/it-IT`)
**Completion criteria:**
- [ ] Accessibility checks pass — `./gradlew :app:testDebugUnitTest --tests '*Accessibility*'` and Android Lint a11y rules clean
- [ ] Release APK builds reproducibly — `./gradlew assembleRelease`
**Manual checks (user):** install from the GitHub Release on both phones; decide the custom domain before the public release (risk K-04).

## Phase 9 — Useful extras
State: todo · Requirements: R-53, R-54 · Depends on: Phase 8
**Goal:** hail probability, heat-stress level, archive of past days.
**Steps:** 1. POH hail layer + place warning · 2. Heat-stress index from T/RH with Ministry link · 3. Archive screen from the daily observed files
**Completion criteria:**
- [ ] Heat-stress table and POH threshold tests — `./gradlew :core-domain:testDebugUnitTest --tests '*Heat*' --tests '*Hail*'`

## After v1
- R-51 smartwatch app.
- Own domain for R2 (~10 €/year) before a public announcement (needs a new decision).
- iPhone release (needs a paid Apple account and a new decision).
