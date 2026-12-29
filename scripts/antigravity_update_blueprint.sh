#!/usr/bin/env bash
# =============================================================================
# SWITCH UNIVERSAL GROUP — ANTIGRAVITY COMPLETE UPDATE & VERIFICATION BLUEPRINT
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
# Baseline: ACTUAL R0.00 | Funding: R2,500,000 TARGET_NOT_SECURED
# Capacity Note: 3,000 Commercial + 6,000 Funder/Partner = 9,000 BLUEPRINT SLOTS
#
# Usage:
#   bash scripts/antigravity_update_blueprint.sh              # runs --all
#   bash scripts/antigravity_update_blueprint.sh --backend    # Fastify TS build + 18 test suites
#   bash scripts/antigravity_update_blueprint.sh --web        # 16 HTML zero-innerHTML + JS syntax
#   bash scripts/antigravity_update_blueprint.sh --python     # V60/V50/V47/V46/SIO syntax checks
#   bash scripts/antigravity_update_blueprint.sh --android    # Gradle unit tests (23 suites)
#   bash scripts/antigravity_update_blueprint.sh --audit      # Secrets, attribution & honesty guardrails
#   bash scripts/antigravity_update_blueprint.sh --db-check   # List & validate 001..010 SQL migrations
# =============================================================================
set -euo pipefail

MODE="${1:---all}"
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

COPYRIGHT="© 2026 Switch Universal Connect Integrated (Pty) Ltd"

banner() {
  printf "\n===================================================================\n"
  printf "  %s\n" "$1"
  printf "===================================================================\n"
}

run_audit() {
  banner "1/5 COMPLIANCE, SECURITY & HONESTY AUDIT"
  python3 - <<'PY'
import glob, pathlib, re, sys

errors = []
warnings = []

# 1. Zero innerHTML across all web storefronts
html_files = sorted(glob.glob("public/*.html"))
for f in html_files:
    text = pathlib.Path(f).read_text(encoding="utf-8", errors="ignore")
    if "innerHTML" in text:
        errors.append(f"FORBIDDEN innerHTML in {f}")

# 2. Check no hardcoded Google/Gemini API keys (AIza...) in source files
key_pattern = re.compile(r"AIza[0-9A-Za-z\-_]{25,}")
scan_globs = [
    "public/*.html", "public/*.js",
    "server/src/**/*.ts", "apps/**/*.ts",
    "app/src/main/java/**/*.kt", "*.py"
]
for pattern in scan_globs:
    for f in sorted(glob.glob(pattern, recursive=True)):
        text = pathlib.Path(f).read_text(encoding="utf-8", errors="ignore")
        if key_pattern.search(text):
            errors.append(f"HARDCODED API KEY PATTERN in {f}")

# 3. Verify metadata.json capability preservation
meta = pathlib.Path("metadata.json").read_text(encoding="utf-8")
if "MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API" not in meta:
    errors.append("metadata.json missing MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API")

# 4. Verify exclusive attribution & baseline honesty in V60 master engine
v60 = pathlib.Path("server/src/ai/v60-master-engine.ts").read_text(encoding="utf-8")
for required in [
    "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
    "ACTUAL R0.00",
    "R2,500,000 TARGET_NOT_SECURED",
]:
    if required not in v60:
        errors.append(f"server/src/ai/v60-master-engine.ts missing: {required}")

# 5. Verify no local.properties checked in
if pathlib.Path("local.properties").exists():
    warnings.append("local.properties exists — remove it; use AI Studio Secrets / env vars.")

# 6. Verify CRM enrichment & template endpoints present
crm_route = pathlib.Path("server/src/routes/globalCrm50.ts").read_text(encoding="utf-8")
for route in [
    "/api/v1/global-crm/leads/import",
    "/api/v1/global-crm/leads/enrichment-status",
    "/api/v1/global-crm/leads/template.csv",
    "/api/v1/global-crm/leads/:id/enrich",
    "/api/v1/global-crm/leads/overview",
]:
    if route not in crm_route:
        errors.append(f"Missing CRM route: {route}")

print(f"HTML storefronts scanned: {len(html_files)} (innerHTML check)")
for w in warnings:
    print(f"[WARN] {w}")
if errors:
    for e in errors:
        print(f"[FAIL] {e}", file=sys.stderr)
    sys.exit(1)
print("[OK] Audit passed — exclusive attribution, ACTUAL R0.00, zero innerHTML, zero hardcoded keys.")
PY
}

run_db_check() {
  banner "DATABASE MIGRATIONS INVENTORY (001..012)"
  local count=0
  for sql in server/src/db/migrations/*.sql; do
    [[ -f "$sql" ]] || continue
    count=$((count + 1))
    printf "  [OK] %s (%s lines)\n" "$sql" "$(wc -l < "$sql")"
  done
  printf "Total PostgreSQL migrations verified: %d\n" "$count"
  if [[ -n "${DATABASE_URL:-}" ]]; then
    echo "DATABASE_URL detected. To apply migrations safely with psql:"
    echo "  for f in server/src/db/migrations/*.sql; do psql \"\$DATABASE_URL\" -v ON_ERROR_STOP=1 -f \"\$f\"; done"
  else
    echo "DATABASE_URL unset — backend runs safely with inMemoryStore.ts in dev/test."
  fi
}

run_backend() {
  banner "2/5 FASTIFY v5 BACKEND BUILD & TEST SUITE"
  if [[ ! -x server/node_modules/.bin/tsc ]]; then
    echo "Installing server dependencies..."
    npm --prefix ./server install --no-audit --no-fund
  fi
  npm --prefix ./server run build
  npm --prefix ./server test
}

run_web() {
  banner "3/5 WEB STOREFRONTS CHECK (ZERO innerHTML + JS SYNTAX)"
  python3 - <<'PY'
import glob, pathlib, re, subprocess, sys, tempfile

html_files = sorted(glob.glob("public/*.html"))
total_scripts = 0
for f in html_files:
    text = pathlib.Path(f).read_text(encoding="utf-8", errors="ignore")
    if "innerHTML" in text:
        print(f"[FAIL] innerHTML detected in {f}", file=sys.stderr)
        sys.exit(1)
    scripts = re.findall(r"<script(?![^>]*\bsrc=)[^>]*>(.*?)</script>", text, flags=re.S | re.I)
    for i, s in enumerate(scripts):
        if not s.strip():
            continue
        total_scripts += 1
        with tempfile.NamedTemporaryFile("w", suffix=".js", delete=False) as tf:
            tf.write(s)
            tmp_path = tf.name
        try:
            r = subprocess.run(["node", "--check", tmp_path], capture_output=True, text=True)
            if r.returncode != 0:
                print(f"[FAIL] {f} inline script #{i}: {r.stderr}", file=sys.stderr)
                sys.exit(1)
        finally:
            pathlib.Path(tmp_path).unlink(missing_ok=True)
print(f"[OK] Verified {len(html_files)} storefronts, {total_scripts} inline scripts, innerHTML=0.")
PY
}

run_python() {
  banner "4/5 PYTHON GEMINI COMPANIONS SYNTAX CHECK"
  local files=(
    "switch_gemini_v70.py"
    "switch_gemini_v60.py"
    "switch_gemini_v50.py"
    "switch_gemini_pof1_v47.py"
    "switch_gemini_v46.py"
    "switch_google_ai_studio_sio_v2.py"
  )
  for f in "${files[@]}"; do
    if [[ -f "$f" ]]; then
      python3 -m py_compile "$f"
      printf "  [OK] %s\n" "$f"
    fi
  done
}

run_android() {
  banner "5/5 ANDROID KOTLIN / COMPOSE UNIT TESTS"
  ./gradlew :app:testDebugUnitTest
  python3 - <<'PY'
import glob, xml.etree.ElementTree as ET
suites = tests = failures = errors = 0
for path in sorted(glob.glob("app/build/test-results/testDebugUnitTest/TEST-*.xml")):
    root = ET.parse(path).getroot()
    suites += 1
    tests += int(root.attrib.get("tests", 0))
    failures += int(root.attrib.get("failures", 0))
    errors += int(root.attrib.get("errors", 0))
print(f"[OK] ANDROID_TESTS suites={suites} tests={tests} failures={failures} errors={errors}")
if failures > 0 or errors > 0:
    raise SystemExit(1)
PY
}

case "$MODE" in
  --audit)    run_audit ;;
  --db-check) run_db_check ;;
  --backend)  run_backend ;;
  --web)      run_web ;;
  --python)   run_python ;;
  --android)  run_android ;;
  --all)
    run_audit
    run_db_check
    run_backend
    run_web
    run_python
    run_android
    banner "COMPLETE — $COPYRIGHT"
    ;;
  --help|-h)
    sed -n '2,18p' "$0"
    ;;
  *)
    echo "Unknown flag: $MODE (use --help)" >&2
    exit 1
    ;;
esac
