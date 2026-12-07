# Pilot profile — ProMeteo

> Read by `/pilot` at start. Written by `/kickoff` on 2026-12-07. Short: point to docs, do not copy them.

## Docs to read at start
- `CLAUDE.md`, `docs/action-plan.md`, `docs/decisions.md`, `docs/handoff.md`, `docs/gotchas.md` (if it exists)
- On demand, only the part the step touches: `docs/00-vision.md`, `docs/01-requirements.md`, `docs/02-stack.md`, `docs/03-architecture.md`, `docs/04-constraints-and-risks.md`, `docs/CODING_STANDARDS.md`; visual spec `docs/mockups/d-mix/index.html`

## Mode
- **PR**: public GitHub repo with CI; branch → PR → squash merge by `pr-wait.sh --merge` once checks are green
- Base branch: `main` · branch names: `<type>/<description>` · commit and document language: English, Conventional Commits; UI strings Italian
- Required CI checks: `android`, `pipeline`, `worker`, `fast-checks` (CI runs the **full suite** of the parts touched: android, pipeline, worker)

## Verification
| Level | Command | Estimate |
|---|---|---|
| fast checks (< 30 s, every commit) | `scripts/fast-checks.sh` | 10s |
| targeted (android) | `cd android && ./gradlew :<module>:testDebugUnitTest --tests '<Class>'` | 1m |
| targeted (pipeline) | `cd pipeline && uv run pytest <paths>` | 30s |
| targeted (worker) | `cd worker && npm test -- <files>` | 30s |
| fast static | `cd android && ./gradlew lintDebug ktlintCheck` · `cd pipeline && uv run ruff check . && uv run ruff format --check . && uv run mypy src` · `cd worker && npx tsc --noEmit` | 1m |
| full suite (phase end, or if test-strategist asks) | `cd android && ./gradlew testDebugUnitTest` · `cd pipeline && uv run pytest` · `cd worker && npm test` | 2m |
| build | `cd android && ./gradlew assembleDebug` | 2m |
| coverage (pipeline) | `cd pipeline && uv run pytest --cov=prometeo --cov-report=lcov:coverage/lcov.info <paths>` | 2m |
| CI wait (estimate passed to `pr-wait.sh`) | — | 5m |

## Parallelism
- Screenshot widths: 360,1440
- Implementation agents at once: 2 (Gradle builds are heavy on 14 GB RAM; 1 if available RAM < 4 GB at start)
- Heavy commands (Gradle build/test): always `watch.sh --heavy`, one at a time on the whole PC
- Steps (PRs) in parallel, one worktree each: only with free disk ≥ 20 %
- Worktree setup: `ln -s ../ProMeteo/pipeline/.venv pipeline/.venv; ln -s ../ProMeteo/worker/node_modules worker/node_modules` (run by `pilot.sh worktree`)
- Known flaky tests: docs/flaky.md (name · symptom · since)

## Cleanup (only with `cleanup.sh via`)
| When | What |
|---|---|
| after each merged step | `android/app/build/outputs/` already tested, `pipeline/coverage/`, step logs |
| end of phase | `android/**/build/` of modules the next phase does not touch, `pipeline/.pytest_cache`, `.taste-skill/inspect` |
| disk ≥ 90 % | `android/.gradle/`, `android/**/build/`, `pipeline/.mypy_cache`, `pipeline/.ruff_cache` |
| never | `~/.gradle` and `~/.cache/uv` while disk < 95 %, `worker/node_modules` while disk < 95 %, test fixtures (`pipeline/tests/fixtures/`, `android/**/src/test/resources/`) |

## Project extra rules
- Risk areas (reviewer effort high): secrets and deploy to the Oracle VM / Cloudflare (`pipeline/deploy/`, `worker/wrangler.toml`); reports Worker (abuse, rate limit, user data); "raining now" fusion and notifications (`core-domain` rules R-01, R-02, R-26…R-30, R-49); data licences and attribution (credits screen, CC BY-SA derived products); published file format (`docs/03-architecture.md` layout: pipeline writer and app reader change together, versioned path `v1/`).
- Extra checks when touching X: dependencies → licence must be GPL-3.0-compatible and no Google/Firebase proprietary code (F-Droid); published format → contract test with a shared fixture on both sides; UI → compare with `docs/mockups/d-mix/` at 360 width.
- Never do: deploy to the VM or Cloudflare without the user's ok; poll live source APIs intensively (DPC, MeteoHub, ECMWF, CAMS, aviationweather): tests use recorded fixtures, live calls only in a manual spike, a few requests; put secrets in git or the APK; use the Open-Meteo API.
- Allowed by the user: creating cloud resources and publishing APK releases/F-Droid submissions are not forbidden, but accounts need the user's identity (Oracle card check, Cloudflare, ADS key): those go to "Your turn" in the handoff.

## Devices and manual checks
- Redmi Note 9 Pro (serial `8bbad1cd`, MIUI) and Xiaomi Mi A3 (serial `0d7ae9df206e`, Android One) via adb: both **test** devices (the breaker may do anything, multi-device runs allowed). They are shared with other chats: always `device.sh free <serial>` then `device.sh take <serial> com.prometeo.app` before use, `device.sh release <serial>` after; if another session holds one, use the other or wait, never steal it. `snapshot`/`restore` settings around runs that change them. MIUI install prompt: `device.sh approve-install <serial>` in background during installs.
- PIN: only in `~/.config/pilot/pin/<serial>` (via `device.sh`); never in the profile, prompts, commands, goal files or messages.

## Measured estimates
<!-- add each measured time here: command · estimate · measured (date) -->
- android targeted test (cold) · 1m · 35s (2026-12-07, skeleton)
- android `lintDebug ktlintCheck` · 1m · 23s (2026-12-07)
- android `testDebugUnitTest` · 2m · 5s (2026-12-07, skeleton; grows with code)
- android `assembleDebug` · 2m · 43s (2026-12-07)
- pipeline static · 30s · 0.8s; pipeline suite · 30s · 0.6s (2026-12-07)
- worker `npm test` · 30s · 1.6s; `tsc --noEmit` · 0.5s (2026-12-07)
- `scripts/fast-checks.sh` · 10s · 0.7s (2026-12-07)
- Note: the shared PC queues heavy jobs of other chats (8 min wait seen): `watch.sh` time ≠ job time.
- CI full run (4 jobs, cold caches) · 15m · 3m10s (2026-12-07)
