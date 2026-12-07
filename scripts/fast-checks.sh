#!/usr/bin/env bash
# Fast checks (< 30 s): pipeline lint, worker types, forbidden references in Android code.
set -euo pipefail
cd "$(dirname "$0")/.."
export PATH="$HOME/.local/bin:$PATH"

(cd pipeline && uv run ruff check .)
(cd worker && npx tsc --noEmit)

if grep -rniE 'com\.google\.firebase|play-services|open-meteo' android \
  --include='*.kt' --include='*.kts' --include='*.gradle' --include='*.toml' --include='*.xml' \
  --include='*.properties' --exclude-dir=build --exclude-dir=.gradle; then
  echo "forbidden reference found (Firebase / Play Services / Open-Meteo)" >&2
  exit 1
fi
echo "fast checks OK"
