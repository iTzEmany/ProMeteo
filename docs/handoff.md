# Handoff
Updated: 2026-12-07 · State: kickoff done; skeleton (android, pipeline, worker) green; repo https://github.com/iTzEmany/ProMeteo (public, main protected by checks android, pipeline, worker, fast-checks); Phase 0 (spikes) is next.

## Next session
Start prompt: `/pilot` (Phase 0 — spikes on unverified sources)

## Next goals
1. Phase 0 — spikes S-1 ICON-2I, S-2 DPC radar, S-3 EUMETSAT — recommended first because ICON-2I licence/grid and DPC API details decide the pipeline and the app reader (risks K-01, K-03).
2. Phase 1 — "Piove adesso" on the phone without any server — recommended because it delivers the core promise with zero infrastructure.

## Your turn
- [ ] Optional: index the repo for CodeGraph (`codegraph init` in the project folder) so agents navigate the code faster.
- [ ] Before Phase 2: create the Oracle Cloud Always Free account (card check, no charge) and an Ampere A1 VM (Ubuntu ARM); share only the SSH host, never keys in chat.
- [ ] Before Phase 2: create a Cloudflare account (free plan), an R2 bucket `prometeo` and a Workers subdomain.
- [ ] Before Phase 6: register on the Copernicus Atmosphere Data Store (ADS) and accept the CAMS licence; the API key goes only into the VM secrets file.
- [ ] Before Phase 2: if MeteoHub needs a login for ICON-2I, create it (Phase 0 tells).
- [ ] Phase 4 and later: on the Redmi Note 9 Pro (MIUI) allow ProMeteo autostart and no battery restriction when asked.

## Good to know
- GitHub Actions must not run the data pipeline (ToS: no serverless use); CI only builds and tests.
- pysteps 2.0.0 on PyPI is flagged "change of provenance": stay on 1.21.x until verified (Python 3.13, not 3.14).
- MapLibre Android version: Maven shows 13.8.0, GitHub "latest" 13.5.5 — verify before pinning.
- detekt is not used until 2.x supports Kotlin 2.5.
- Lock-screen widgets on phones are not guaranteed; the ongoing notification is the fallback.
- Gale warning source (R-14) is unverified: fallback is model wind, labelled "modello".
- Heat bulletins of the Ministry are HTML/PDF only: heat stress is computed (R-53).
- The Worker free tier (100k requests/day) is shared by all app file reads and reports: an own domain is needed before a public release.
