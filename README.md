# ProMeteo

Italy-only weather app for Android, modelled on meteoam.it: current conditions from real observations (DPC radar, stations) and forecasts from ICON-2I and ECMWF open data. No account, no tracking, no proprietary SDK (F-Droid friendly).

## Layout
- `android/`: app (Kotlin, Compose) with modules `app`, `core-domain` (pure Kotlin), `core-data`
- `pipeline/`: Python data service that publishes products to R2
- `worker/`: Cloudflare Worker (reports and file proxy)
- `docs/`: vision, requirements, stack, architecture, decisions

## Commands
| What | Command |
|---|---|
| Fast checks | `scripts/fast-checks.sh` |
| Android build / tests / static | `cd android && ./gradlew assembleDebug` / `testDebugUnitTest` / `lintDebug ktlintCheck` |
| Pipeline install / tests / static | `cd pipeline && uv sync` / `uv run pytest` / `uv run ruff check . && uv run ruff format --check . && uv run mypy src` |
| Worker tests / types | `cd worker && npm test` / `npx tsc --noEmit` |

## Data sources
DPC radar (CC BY-SA), ICON-2I via MeteoHub, ECMWF open data (CC-BY-4.0), CAMS Europe, aviationweather.gov, regional ARPA open data, ISTAT and GeoNames (CC-BY), OpenFreeMap and OpenStreetMap contributors for the basemap. Details in `docs/`.

## Licence
GPL-3.0-or-later, see `LICENSE`.
