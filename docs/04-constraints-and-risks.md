# Constraints and risks
## Constraints
| Constraint | Detail | Consequence for the project |
|---|---|---|
| Platform | Android first; code base ready for iPhone later | Cross-platform or Kotlin Multiplatform-friendly stack; native widgets, lock-screen widget and background work on Android |
| Budget | 0 €/month and 0 € one-off: no paid server, no Google Play account, no Apple account | Distribution via signed APK (GitHub Releases) and F-Droid; iPhone release would need 99 $/year → only after a new decision |
| No server | The user has no server | Data processing on free scheduled jobs / static hosting or on the device; free-tier limits must be verified (round 4) |
| F-Droid compatibility | F-Droid rejects proprietary libraries (e.g. Firebase Cloud Messaging, Google Maps SDK) | Notifications computed on the device (background work), open map stack (MapLibre), no proprietary SDKs in the shipped app |
| Google Play Services | Phones without Google services are out of scope for v1 | Allowed to rely on platform features present on standard Android; not on proprietary SDKs (F-Droid rule above wins) |
| Privacy | No account; user data (places, settings, history) stays on the device; no tracking, no ads | Only anonymous user reports and data downloads leave the device |
| Data licences | Radar-DPC CC BY-SA (share-alike on derived images), ECMWF CC-BY-4.0, METAR public, others to verify | Visible attribution screen; derived radar products published under CC BY-SA |
| Code licence | GPL-3.0 | Dependencies must be GPL-compatible |
| Monetisation | Free, no ads, no tracking | Non-commercial use simplifies some data terms |
| Language | Italian UI only | — |
| Schedule | No deadline: quality before speed | — |
| Dev machine | 14 GB RAM, little disk | No local mirror of full model grids; GRIB processing in small subsets |

## Risks
| ID | Risk | Probability | Impact | Mitigation | Alarm signal |
|---|---|---|---|---|---|
| K-01 | Unverified source terms or formats: ICON-2I licence/grid/fields on MeteoHub, EUMETView terms, each ARPA dataset | Medium | High (ICON-2I is the core of R-09) | Spikes S-1/S-3 before pipeline code; nothing published without a recorded licence; fallback ECMWF IFS 0.1° for 0–72 h (labelled), cloud type derived from ICON-2I/ECMWF | Licence forbids redistribution/derivatives; native grid without grid file; 2 runs in a row not downloadable |
| K-02 | Oracle Always Free: idle reclaim (CPU p95 < 20 % over 7 days), ARM capacity, account closure or ToS issue | Medium | High (no nowcast, forecasts frozen) | Pipeline portable: uv lockfile, systemd units and bootstrap script in repo, rebuild on a new VM in < 1 h; app keeps "raining now" via DPC; stale banners | Oracle idle/reclaim email; dead-man switch silent > 20 min |
| K-03 | Upstream change: DPC radar API (already changed 2026-01-12, needs origin header, polling terms unknown) or DPC bulletins repo layout | High | High (R-01, R-23) | One adapter per source in app and pipeline, contract tests on recorded fixtures, health per source, app falls back to nowcast step 0 | `health.json` source stale > 15 min; app DPC errors 4xx/5xx |
| K-04 | Cloudflare free limits: Workers Free 100k requests/day shared by all file reads (incl. map range requests) and reports; R2 class A writes (~55 % used by design) | High at public release | High | Ops counted in health; nowcast cadence knob 5 → 10 min; self-deletion of old keys; custom domain with edge cache before public release | Monthly ops > 70 %; Worker daily requests > 70 % or HTTP 429 from the Worker |
| K-05 | pysteps provenance: 2.0.0 flagged "change of provenance"; 1.21.x pinned and capped at Python < 3.14 | Low | Medium (no nowcast/motion) | Pin 1.21.3 with hashes in `uv.lock`; review before any upgrade; fallback simple semi-Lagrangian extrapolation of the last two frames | Advisory on pysteps; 1.21 breaks with a numpy/xarray update |
| K-06 | Doze and OEM battery killers delay or stop WorkManager, 15 min floor → late or missing "rain arriving" | High | High (R-26…R-28 promise) | Onboarding asks battery-optimisation exemption (allowed outside Play) with per-brand guide; "last check" time in settings; widget refresh shows gaps; help text states lead time | Gap between checks > 45 min on test phones; user reports of late alerts |
| K-07 | Scope size: ~50 essential requirements, 3 codebases, one developer | High | High (nothing shipped) | Vertical slice first (raining now + nowcast + hourly for one place), each phase releasable, later layers behind the manifest | First phase not released after its planned window |
| K-08 | Accuracy below the promise: real-time radar unvalidated (clutter, gaps), nowcast skill drops after 60 min, beating the reference app not guaranteed | Medium | High (vision success criteria) | Verification visible (R-38) from day one; honest labels and source/time; 30-day comparison measured early; tune thresholds in core-domain | 30-day hit rate below the reference app; false "raining" reports in clear weather |

**Top concerns (user, 2026-12-07):** K-01 unverified terms/formats, K-02 Oracle, K-03 DPC API change, K-06 background work killed, K-08 accuracy. Each phase that touches them starts by checking its alarm signal.
