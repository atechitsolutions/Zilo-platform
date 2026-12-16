#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

command -v java >/dev/null || { echo 'Java 21 is required' >&2; exit 1; }
command -v mvn >/dev/null || { echo 'Maven is required (not bundled in this archive)' >&2; exit 1; }
command -v node >/dev/null || { echo 'Node.js 20+ is required' >&2; exit 1; }
command -v npm >/dev/null || { echo 'npm is required' >&2; exit 1; }

python -m py_compile ai-service/app.py
python scripts/verify-20-modules.py
python scripts/verify-45-workflows.py
(cd frontend && npm ci && npm run build && npm test)
(cd backend && mvn test)
if command -v docker >/dev/null; then docker compose config >/dev/null; else echo 'Docker not installed: skipped Compose validation'; fi

echo 'Local verification completed. This does not replace provider integration, security, load, or production acceptance tests.'
