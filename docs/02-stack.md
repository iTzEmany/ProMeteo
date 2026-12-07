# Stack
Versions verified on 2026-12-07 from official release pages and registry metadata (Maven Central, Google Maven, PyPI, npm, services.gradle.org). Re-check before pinning when a row says "verify".

Repository layout (monorepo): `android/` (app), `pipeline/` (Python data service), `worker/` (Cloudflare Worker for user reports), `docs/`.

## Android app
| Component | Choice | Version | Why | Rejected alternatives |
|---|---|---|---|---|
| Language | Kotlin | 2.5.0 (2026-12-02) | Native Android, F-Droid friendly | — |
| Build | Android Gradle Plugin + Gradle | AGP 9.5.3, Gradle 9.9.3, JDK 17 | Current stable; AGP 9 has built-in Kotlin (do not apply `org.jetbrains.kotlin.android`) | — |
| SDK levels | compileSdk / targetSdk 37, minSdk 26 | API 37 = Android 17 | Latest; minSdk 26 covers most phones in use | — |
| UI | Jetpack Compose (BOM) + Material 3 | BOM 2026.12.00 (material3 1.5.0, ui 1.13.1) | Standard, adaptive layouts for phone/tablet | Views/XML |
| Compose compiler | Kotlin Compose compiler plugin | = Kotlin 2.5.0 | Bundled with Kotlin | — |
| Map | MapLibre Native Android | verify: Maven shows 13.8.0, GitHub "latest" 13.5.5 (2026-12-03) | Open (BSD-2), raster/vector, no Google SDK | Google Maps SDK (proprietary, F-Droid) |
| Basemap | OpenFreeMap vector tiles | service | Free, no limits, attribution | OSM raster tiles (policy forbids app prefetch) |
| Widgets | Jetpack Glance | 1.2.0 | Compose-style app widgets | RemoteViews by hand |
| Background work | WorkManager | 2.12.0 | Periodic (min 15 min) and one-off jobs, local notifications | Firebase Cloud Messaging (proprietary, needs server) |
| Local DB | Room | 2.8.5 | Places, cached forecasts, archive, verification history | SQLDelight |
| Settings | DataStore (Preferences) | 1.3.0 | Settings and thresholds | SharedPreferences |
| HTTP | OkHttp | 5.5.1 | Mature, cache, interceptors | Ktor client 3.6.2 (better if moving to KMP later) |
| JSON | kotlinx.serialization | 1.13.0 | Kotlin-native | Moshi, Gson |
| Async | kotlinx.coroutines | 1.11.0 | Standard | RxJava |
| DI | Hilt | 2.61 | Compile-time, WorkManager integration | Koin 4.2.2 |
| Lint/format | Android Lint + ktlint | ktlint 1.8.0 | detekt stable 1.23.8 does not support Kotlin 2.5; detekt 2.x is alpha → add when 2.0 is stable | detekt |

## Data pipeline (Oracle Cloud Always Free VM, Ampere ARM)
| Component | Choice | Version | Why | Rejected alternatives |
|---|---|---|---|---|
| Language | Python | 3.13 (pysteps 1.21 needs < 3.14; xarray and rasterio need ≥ 3.12) | Scientific ecosystem for GRIB and radar | — |
| Env/packaging | uv | 0.13.13 | Fast, lockfile | pip-tools, poetry |
| GRIB | eccodes + cfgrib + xarray | eccodes 2.50.1, cfgrib 0.9.15.1, xarray 2026.12.0 | Standard for ICON/ECMWF GRIB2 | pygrib |
| Raster | rasterio + rio-tiler + rio-cogeo | 1.5.2, 7.0.4, verify rio-cogeo | GeoTIFF, COG, tiles | GDAL CLI scripts |
| Nowcast | pysteps | pin 1.21.x (1.21.3, 2026-08-03) | Radar extrapolation and motion vectors (R-06, R-08); 2.0.0 on PyPI flagged "change of provenance" → do not use until verified | Own optical flow |
| Map tiles | pmtiles | 9.6.0 | One file per layer/time, HTTP range requests from static storage | XYZ tile folders |
| ECMWF client | ecmwf-opendata | verify | Official client, param/step subsetting | Raw HTTP |
| Scheduler | systemd timers | OS | Simple, restarts, logs in journal | cron, Airflow |
| Tests/lint/types | pytest, ruff, mypy | 9.2.0, 0.17.6, 2.4.1 | Standard | — |

## Hosting and services
| Component | Choice | Version | Why | Rejected alternatives |
|---|---|---|---|---|
| Static data | Cloudflare R2 (custom domain or r2.dev) | service; free 10 GB, free egress, 1M A / 10M B ops/month | Range requests for PMTiles, no egress cost | GitHub Pages (1 GB, 100 GB/month soft), Actions (ToS) |
| User reports | Cloudflare Worker + D1 | wrangler 4.171.1; free 100k req/day, D1 100k writes/day | Tiny writable API with rate limit and 1 h TTL | Supabase (pauses), Firebase (proprietary) |
| Worker language | TypeScript | — | Workers default | — |
| Distribution | Signed APK on GitHub Releases + F-Droid | — | 0 € (no Play account) | Google Play |

## Data sources
See [decisions](decisions.md). DPC radar (CC BY-SA), ICON-2I via MeteoHub (licence to verify), ECMWF open data incl. waves (CC-BY-4.0), CAMS Europe (CC-BY, ADS key), METAR aviationweather.gov, regional ARPA open data, DPC bulletins (github.com/pcm-dpc), Meteosat MTG via EUMETSAT (terms to verify), ISTAT + GeoNames (CC-BY).

## Skeleton deviations (2026-12-07, measured)
- compileSdk 37.1 (`release(37) { minorApiLevel = 1 }`): compose-ui 1.13.1 requires it; targetSdk 37.
- JDK 17 bytecode (javac/jvmTarget 17) built with the installed JDK 21; no toolchain download.
- ktlint via `org.jlleitschuh.gradle.ktlint` 14.2.0 (ktlint 1.8.0); `.editorconfig` allows Composable PascalCase names.
- Worker tests: `@cloudflare/vitest-plugin` (renamed from vitest-pool-workers), vitest ^4.1 (its peer range), TypeScript 7.0.2, `compatibility_date` 2026-08-01 (installed workerd rejects later dates).
- uv 0.13.13 installed with `pip install --user --break-system-packages` (PEP 668); uv provides Python 3.13.

## Commands
| What | Command |
|---|---|
| Install (app) | `cd android && ./gradlew --version` (wrapper downloads Gradle) |
| Run (app) | `cd android && ./gradlew installDebug` |
| Targeted tests (app) | `cd android && ./gradlew :<module>:testDebugUnitTest --tests '<Class>'` |
| Static (app) | `cd android && ./gradlew lintDebug ktlintCheck` |
| Full suite (app) | `cd android && ./gradlew testDebugUnitTest` |
| Build (app) | `cd android && ./gradlew assembleRelease` |
| Install (pipeline) | `cd pipeline && uv sync` |
| Targeted tests (pipeline) | `cd pipeline && uv run pytest <path>::<test>` |
| Static (pipeline) | `cd pipeline && uv run ruff check . && uv run ruff format --check . && uv run mypy src` |
| Full suite (pipeline) | `cd pipeline && uv run pytest` |
| Worker tests | `cd worker && npm test` |

**Dependency policy:** new dependencies are added without asking when they are maintained (release in the last 12 months), GPL-3.0-compatible (Apache-2.0, MIT, BSD, LGPL, MPL-2.0) and free of proprietary Google/Firebase code (F-Droid). Anything else needs approval. Versions are pinned (Gradle version catalog, `uv.lock`, `package-lock.json`).
