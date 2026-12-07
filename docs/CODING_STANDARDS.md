# Coding standards
Read by the reviewer: every line applies to every diff. A bug class seen twice becomes a line here (or a profile fast check if a grep finds it).

## Recurring bug classes
- Time zones: data times are UTC inside (`Instant`, `datetime` with tz); convert to Europe/Rome only for display. A naive `datetime.now()` or `LocalDateTime` in data code is a bug.
- Units: store SI (mm/h, m/s, K or °C stated in the name: `tempC`, `windMs`); convert to the user's units only in the UI layer.
- Staleness: every value carries its source and observation/run time; code that shows a value without its time, or compares ages without the same clock, is a bug.
- Grid indexing: lat/lon order and row origin (north-up vs south-up GeoTIFF/GRIB) are checked by a fixture test with a known point (e.g. Bologna 44.494, 11.343).
- Missing data: a missing value is `null`/`NaN` handled explicitly, never `0` (0 mm/h means "dry").
- Published format: any change to a `v1/` file needs the same change in the app reader and the shared contract fixture in one PR.
- Polling: no network call in a loop without backoff, ETag/`If-None-Match` and a timeout; never in tests (use recorded fixtures).
- Android background: WorkManager work must be idempotent and finish under 10 min; no long-running services; notifications deduplicated by episode id.
- Strings: every user-visible string in Italian, in resources (`strings.xml`), none hard-coded in Kotlin.
- Licences: a new data layer is not done until its attribution appears on the credits screen and in the layer legend.

## Environment assumptions
- App: Android 8.0+ (minSdk 26), compile/target 37, Kotlin 2.5, JDK 17 for the build.
- Pipeline: Python 3.13 on Linux ARM64 (Oracle Ampere) and x86_64 (dev/CI), eccodes from the wheel; no GPU.
- Worker: Cloudflare Workers runtime, TypeScript, D1.
- Network: sources can be slow or down; every fetch has a timeout and a stale-data path.
