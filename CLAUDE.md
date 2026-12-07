# ProMeteo
Italy-only weather app (Android, GPL-3.0) modelled on meteoam.it: current state from real observations (DPC radar, stations), forecasts from ICON-2I and ECMWF open data, for people tired of imprecise weather apps. Never uses the Open-Meteo API.

## Layout
`android/` app (Kotlin, Compose) · `pipeline/` Python data service (Oracle VM, publishes to R2) · `worker/` Cloudflare Worker (reports + file proxy) · `docs/`

## Commands
| What | Command |
|---|---|
| App run · targeted · static · suite · build | `cd android && ./gradlew installDebug` · `:<module>:testDebugUnitTest --tests '<Class>'` · `lintDebug ktlintCheck` · `testDebugUnitTest` · `assembleDebug` |
| Pipeline install · targeted · static · suite | `cd pipeline && uv sync` · `uv run pytest <path>` · `uv run ruff check . && uv run ruff format --check . && uv run mypy src` · `uv run pytest` |
| Worker test · types | `cd worker && npm test` · `npx tsc --noEmit` |
Heavy Gradle commands run through `~/.claude/scripts/watch.sh --heavy`.

## Documents
- `docs/00-vision.md`, `docs/01-requirements.md`, `docs/02-stack.md`, `docs/03-architecture.md`, `docs/04-constraints-and-risks.md`, `docs/decisions.md`, `docs/action-plan.md`, `docs/handoff.md`, `docs/CODING_STANDARDS.md`
- Visual spec: `docs/mockups/d-mix/index.html` (tokens in `docs/decisions.md`)
- Autonomous routine profile: `.claude/pilot.md`

## Invariants
1. No proprietary SDK in the app (no Firebase, Play Services, Google Maps, analytics): F-Droid.
2. No user data leaves the device except anonymous reports and plain GETs of public files. No account, no tracking.
3. Notifications are computed on the device. No push server.
4. `core-domain` has no Android, network or storage imports; UI never calls the network, only `core-data` does. The app never needs the pipeline for "raining now" (reads DPC radar directly).
5. UTC inside, Europe/Rome only in UI formatting.
6. Source + time on every value, shown in one tap.
7. Licence attribution from the manifest; radar-derived outputs are CC BY-SA 4.0 crediting Radar-DPC; a source with an unverified licence is not published until recorded in `docs/decisions.md`.
8. The manifest is the only entry point; data keys are immutable; the manifest is written last.
9. Published formats are versioned (`v1/`, `schema`); a breaking change needs a new prefix; writer, reader and contract fixture change in one PR.
10. User reports never change the computed state.
11. Secrets only on the VM or as Worker secrets, never in git or the APK.
12. Never claim "no rain" or "no warnings" from stale or missing data: show the staleness.
13. Italy only: outside the Italy mask, the R-36 message, never a forecast.
14. Italian UI strings only, all in string resources.

## Project rules
- No deploy to the VM or Cloudflare without the user's ok. No intensive polling of live sources: tests use recorded fixtures.
- Risk areas (reviewer effort high): secrets/deploy, reports Worker, "raining now" + notifications, licences/attribution, published file format.
- Commits, code and docs in English (Conventional Commits); UI in Italian.
