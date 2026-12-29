# SWITCH UNIVERSAL GROUP — COMPLETE ANTIGRAVITY COMMAND BLUEPRINT

> **Exclusive Public Attribution:** `© 2026 Switch Universal Connect Integrated (Pty) Ltd`  
> **Tagline:** `CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.`  
> **HQ & Cloud Region:** Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (`af-south-1`)  
> **Support:** `+27 73 377 7093` • **Zero-Data USSD:** `*120*789#`  
> **Live Settled Revenue Baseline:** `ACTUAL R0.00` • **Capital Target:** `R2,500,000 TARGET_NOT_SECURED`  
> **Blueprint Companion:** See [`SWITCH_UNIVERSAL_GROUP_ANTIGRAVITY_BLUEPRINT.md`](./SWITCH_UNIVERSAL_GROUP_ANTIGRAVITY_BLUEPRINT.md) for the full topology, API map, and entity inventory.

---

## 1. One-Command Full Group Update & Verification

Run the executable blueprint script included in this repo (`scripts/antigravity_update_blueprint.sh`):

```bash
# Make executable once
chmod +x scripts/antigravity_update_blueprint.sh

# Run full Switch Universal Group audit + DB check + Backend + Web + Python + Android
bash scripts/antigravity_update_blueprint.sh --all

# Or run individual layers
bash scripts/antigravity_update_blueprint.sh --audit
bash scripts/antigravity_update_blueprint.sh --db-check
bash scripts/antigravity_update_blueprint.sh --backend
bash scripts/antigravity_update_blueprint.sh --web
bash scripts/antigravity_update_blueprint.sh --python
bash scripts/antigravity_update_blueprint.sh --android
```

---

## 2. Layer-by-Layer Terminal Command Blueprint

### A. Repository Sync & Environment Setup (Zero Hardcoded Secrets)
```bash
# Check status and pull latest branch in Antigravity
git status
git fetch --all --prune
git pull --rebase

# Confirm no secrets/local.properties exist
test ! -f local.properties && echo "OK: no local.properties"
cat .env.example

# Export runtime secrets securely (NEVER commit .env values)
export NODE_ENV=development
export PORT=8080
export HOST=0.0.0.0
# Optional (only for live Gemini API calls; opt-out works without it):
# export GEMINI_API_KEY="your-secret-from-vault"
# Optional (for PostgreSQL RDS af-south-1 instead of inMemoryStore):
# export DATABASE_URL="postgres://USER:PASS@HOST:5432/switch_universal"
```

### B. Fastify v5 TypeScript Backend (25 Route Modules • 18 Test Suites)
```bash
# Install, compile TypeScript, and run all 152+ tests
(test -x server/node_modules/.bin/tsc || npm --prefix ./server install --no-audit --no-fund) \
  && npm --prefix ./server run build \
  && npm --prefix ./server test

# Start local API + Swagger UI at http://localhost:8080/documentation
AUTO_START=true node server/dist/server.js

# Live smoke checks (in a second terminal)
curl -s http://localhost:8080/health | head
curl -s http://localhost:8080/api/v1/v60/summary | head
curl -s http://localhost:8080/api/v1/global-crm/leads/enrichment-status | head
curl -s http://localhost:8080/api/v1/global-crm/leads/template.csv | head -n 5
curl -s http://localhost:8080/api/v1/pof1/worldwide-isp/summary | head
```

### C. PostgreSQL Database Migrations (`001..010` — AWS `af-south-1`)
```bash
# Inspect all 10 migrations
ls -1 server/src/db/migrations/*.sql

# Apply cleanly in order when DATABASE_URL is configured
for f in server/src/db/migrations/*.sql; do
  echo "Applying $f ..."
  psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f "$f"
done
```

### D. 16 Static Web Storefronts & Cloudflare Workers Deploy
```bash
# Verify zero innerHTML and valid inline JS across all 16 public/*.html storefronts
bash scripts/antigravity_update_blueprint.sh --web

# Preview locally
python3 -m http.server 8090 --directory public

# Deploy static assets to Cloudflare (wrangler.jsonc -> ./public)
npx wrangler deploy
```

### E. Android Kotlin / Jetpack Compose App (`com.aistudio.switchuniversal.ops`)
```bash
# Run all JVM / Robolectric unit tests (baseline: 23 suites / 95 tests)
./gradlew :app:testDebugUnitTest

# Build debug APK (signingConfigs preserved)
./gradlew :app:assembleDebug

# Optional: full Android lint check
./gradlew :app:lintDebug
```

### F. Python Gemini Companions (`switch_gemini_v60.py` + legacy modules)
```bash
# Syntax check all 5 Python modules
bash scripts/antigravity_update_blueprint.sh --python

# Smoke test V60 opt-out & dual-track settlement gates (no API key required)
python3 -c '
import switch_gemini_v60 as v60
assert v60.ask_switch_gemini_v60("stop", "")["model_used"] == "POLICY_ENGINE_IMMEDIATE"
r = v60.activate_dual_track_tariff("FIBRE-100M-6M-FREE", "PRE_CLEARED_HTTP_402_ESCROW", "ZA", "Test", escrow_cleared=False)
assert r["httpStatus"] == 402 and r["gateState"] == "ESCROW_HOLD" and r["actualSettledBaselineZar"] == 0.0
print("PY_V60_SMOKE_OK")
'
```

### G. Firebase / Firestore Rules & Terraform AWS `af-south-1`
```bash
# Verify Firestore rules test file (requires Firebase emulator if running locally)
ls -la firebase.json firestore.rules firestore.test.js firebase-blueprint.json

# Validate Terraform IaC without applying changes
terraform -chdir=infra/terraform fmt -check -recursive
terraform -chdir=infra/terraform init -backend=false
terraform -chdir=infra/terraform validate
```

### H. Git Commit & Push Workflow (Sync Back to GitHub / AI Studio)
```bash
git add -A
git status
git commit -m "chore: update Switch Universal Group via Antigravity blueprint"
git push origin HEAD
```

---

## 3. Master Antigravity Agent Command Prompts (Copy-Paste Sequence)

Paste these commands **one at a time** into Google Antigravity to upgrade the entire Switch Universal Group end-to-end while keeping every compliance gate and test suite green.

### Command 0 — Bootstrap & Baseline Lock
```text
Read SWITCH_UNIVERSAL_GROUP_ANTIGRAVITY_BLUEPRINT.md and ANTIGRAVITY_COMMAND_BLUEPRINT.md.
Run: bash scripts/antigravity_update_blueprint.sh --all
Do NOT modify copyright, ACTUAL R0.00 baseline, R2,500,000 TARGET_NOT_SECURED,
9,000 blueprint capacity labeling, app/build.gradle.kts signingConfigs, or metadata.json capabilities.
Report exact pass/fail counts before starting Phase 1.
```

### Command 1 — PostgreSQL Persistence Layer (Migrations `001..010`)
```text
Implement a typed PostgreSQL repository adapter under server/src/db/ implementing the same
interface as server/src/db/inMemoryStore.ts, wired to DATABASE_URL with automatic safe fallback
to inMemoryStore.ts when DATABASE_URL is unset.
Persist: core enquiries, partners, commissions, audit logs, AETHER-NeT records, V48 double-entry
ledger journals, funding readiness items, POF-1 pre-orders, and Global CRM leadStateOverlay +
BULK_IMPORTED rows + verified contact enrichment fields (email/phone/contactSourceUrl/SHA-256).
Keep all migrations idempotent, add tests, and run:
  bash scripts/antigravity_update_blueprint.sh --backend --audit
```

### Command 2 — Unified Android ↔ Fastify CRM Sync & Contact Enrichment
```text
Connect Android Phase2Repository to the Fastify backend Global CRM endpoints
(/api/v1/global-crm/leads, /leads/import, /leads/:id/enrich, /leads/enrichment-status,
/leads/template.csv) using Retrofit/OkHttp with graceful offline-first Room fallback and
Google Sign-In bearer token headers. Never fabricate leads, emails, or phone numbers;
preserve PENDING_CONSENT and SHA-256 contact hashes. Add unit tests and run:
  bash scripts/antigravity_update_blueprint.sh --android --backend --audit
```

### Command 3 — Authorised Corporate Contact Enrichment Provider Adapter
```text
Create a pluggable server-side contact enrichment adapter interface in server/src/ai/
supporting official corporate registries / licensed B2B providers configured strictly via
environment variables (zero hardcoded keys, zero scraping of personal PII).
Every enriched contact must store contactSourceUrl (https:// only), preserve
consentGiven=false / PENDING_CONSENT, recompute the 64-char SHA-256 hash, and log an audit entry.
Wire it into POST /api/v1/global-crm/leads/:id/enrich and add unit tests.
Run: bash scripts/antigravity_update_blueprint.sh --backend --audit
```

### Command 4 — Production Auth, RBAC & Signed Payment Webhooks
```text
Harden server/src/middleware/auth.ts and payment webhook routes (Stripe / Paystack / Ozow
placeholders via env vars) with real JWT/OIDC verification, strict RBAC, HMAC-SHA256 webhook
signature checks, and idempotency keys. Ensure ACTUAL R0.00 and the V48 double-entry ledger ONLY
increment upon cryptographically verified provider settlement events—never on client requests.
Add negative security tests (missing/bad signature, expired token, replay) and run:
  bash scripts/antigravity_update_blueprint.sh --backend --audit
```

### Command 5 — Dual-Track Settlement & Storefront Rollout Polish
```text
Audit all 16 public/*.html storefronts and Android screens for consistent branding:
- Exclusive attribution: © 2026 Switch Universal Connect Integrated (Pty) Ltd
- Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
- Zero innerHTML across public/*.html
- Separate customer-facing storefronts (CORE, Illuminated-Connect, AETHER-NeT v8, Matrix GPT, POF-1, Cinema, CRM)
- Clear labeling of ESTIMATE / BLUEPRINT / CONCEPTUAL_RD / TARGET_CAPACITY_BLUEPRINT vs live verified data.
- Clear 48dp+ touch targets and testTags on Android Compose controls.
Run: bash scripts/antigravity_update_blueprint.sh --all
```

### Command 6 — Authorised Fibre Feasibility & GSMA SGP.22 eSIM Connectors
```text
Add feature-flagged provider connector interfaces (configured via env vars, disabled safely
when unconfigured) for:
1) Authorised FNO fibre coverage/feasibility lookups (never claim availability without verified response)
2) GSMA SGP.22 SM-DP+ LPA sandbox activation strings (rsp.aether-net.super / rsp.universalconnect.group)
Add mocked-adapter unit tests and verify live unconfigured mode cleanly returns HTTP 503/unverified status.
Run: bash scripts/antigravity_update_blueprint.sh --backend --android --audit
```

### Command 7 — CI/CD Gate (`.github/workflows/ci-cd.yml`)
```text
Update .github/workflows/ci-cd.yml to run scripts/antigravity_update_blueprint.sh --all on every
push and pull request (audit, backend tsc + tests, web zero-innerHTML + node --check,
Python py_compile, Android ./gradlew :app:testDebugUnitTest). Preserve least-privilege GitHub
token permissions and never print secrets in logs.
```

---

## 4. Non-Negotiable Release Checklist Before Production Go-Live

- [ ] `bash scripts/antigravity_update_blueprint.sh --all` exits `0`
- [ ] Backend: `152+ / 152+` passing (`18+` suites, `0` failures)
- [ ] Android: `95+ / 95+` passing (`23+` suites, `0` failures, `0` errors)
- [ ] Web: all `16` `public/*.html` files pass `innerHTML = 0` & inline JS syntax check
- [ ] Python: all `5` companion scripts pass `py_compile`
- [ ] Terraform: `fmt -check` and `validate` pass for `infra/terraform/`
- [ ] Secrets stored only in AI Studio Secrets / AWS Secrets Manager / Wrangler Secrets (zero hardcoded keys, zero `local.properties`)
- [ ] Attribution verified: `© 2026 Switch Universal Connect Integrated (Pty) Ltd`
