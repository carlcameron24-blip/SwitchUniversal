# Switch Universal Group — V48 Operational Runbook & Verified Audit

**© 2026 Switch Universal Connect Integrated (Pty) Ltd**

## 1. Verified Repository Audit (Evidence From Disk)

| Area | Status | Evidence |
|---|---|---|
| Android Application | `PRESENT` | Kotlin / Jetpack Compose under `app/src/main/java/com/example/switchuniversal` |
| Fastify Backend | `PRESENT` | TypeScript Fastify 5 API under `server/src` with OpenAPI at `/documentation` |
| PostgreSQL Migrations | `PRESENT_ON_DISK` | Migrations `001`–`008` in `server/src/db/migrations/` (live DB connection `NOT_CONFIGURED` in container) |
| GitLab Repository | `NOT_CONFIGURED` | `.github/workflows/ci-cd.yml` exists; no `.gitlab-ci.yml` or `.git` directory exists in container |
| Separate Storefronts | `PRESENT` | `public/index.html`, `public/illuminated-connect.html`, `public/aether-net.html`, `public/matrix-gpt.html` |
| V46 / V47 / Bot Swarm | `PRESENT_AND_TESTED` | Cinema/escrow/7-language opt-out, firmware SHA-256 anti-rollback, 9-sector `PENDING_CONSENT` bot swarm |
| V48 Auth & Rate Limit | `UPGRADED` | Hardcoded fixture tokens blocked outside `NODE_ENV=test`; `timingSafeEqual` + env tokens + global sliding-window limiter |
| Live Settled Revenue | `ACTUAL R0.00` | Zero external cleared payment receipts recorded |

## 2. Deployment & Database Migration

```bash
# 1. Build backend
npm --prefix ./server ci --no-audit --no-fund
npm --prefix ./server run build

# 2. Apply PostgreSQL migrations (set DATABASE_URL securely via Secrets / Vault)
for f in server/src/db/migrations/00*.sql; do
  psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f "$f"
done

# 3. Required production environment variables (never hardcode)
export NODE_ENV=production
export ADMIN_API_TOKEN="<strong-random-token>"
export OPS_API_TOKEN="<strong-random-token>"
export GEMINI_API_KEY="<server-side-key>"
export RATE_LIMIT_MAX=300
export RATE_LIMIT_WINDOW_MS=60000

# 4. Run full automated verification before rollout
npm --prefix ./server test
./gradlew :app:testDebugUnitTest --no-daemon --console=plain
```

## 3. Rollback Procedure (Migration 008)

Execute in exact reverse dependency order (non-destructive if no production rows exist):

```sql
DROP VIEW IF EXISTS v48_ledger_balance_check;
DROP TABLE IF EXISTS v48_supply_chain_sbom;
DROP TABLE IF EXISTS v48_consent_records;
DROP TABLE IF EXISTS v48_ai_tasks;
DROP TABLE IF EXISTS v48_ai_workforce_teams;
DROP TABLE IF EXISTS v48_ledger_entries;
DROP TABLE IF EXISTS v48_ledger_journals;
DROP TABLE IF EXISTS v48_ledger_accounts;
DROP TABLE IF EXISTS v48_revenue_products;
DROP TABLE IF EXISTS v48_sovereign_systems;
```

## 4. Monitoring, Backup Drill & Incident Response

- **Health & Audit**: `GET /health`, `GET /api/v1/v48/audit`, `GET /api/v1/v48/sbom`.
- **Ledger Integrity**: Periodically verify `SELECT * FROM v48_ledger_balance_check WHERE is_balanced = FALSE;` returns **0 rows**.
- **Backup Restoration Drill**: Run `pg_dump --format=custom "$DATABASE_URL" -f backup.dump`, restore into an isolated staging DB (`pg_restore`), confirm row counts and balanced ledger view.
- **Security Controls**: Reject any release lacking verified tests, SBOM digest, or signed artifact; rotate env tokens immediately on suspected exposure.

## 5. Phased Delivery Order (V48)

1. **Phase 1**: Repository audit & secure CORE foundation *(completed in repo)*.
2. **Phase 2**: V46.1 escrow, payment verification, identity & consent integrity *(double-entry + `providerEvidenceRef` gate built; live gateway creds `NOT_CONFIGURED`)*.
3. **Phase 3**: Connectivity referral launch & revenue reconciliation *(78 curated public HTTPS portals ready with `PENDING_CONSENT`)*.
4. **Phase 4**: SwitchGPT & SwitchCare commercial MVP *(live Gemini AI Logic integrated; billing gateway `NOT_CONFIGURED`)*.
5. **Phase 5**: Product, partner & marketplace engines *(11 demand-gated products registered)*.
6. **Phase 6**: Enterprise & international expansion *(10-jurisdiction policy engine active)*.
7. **Phase 7**: Additional regulated & infrastructure-dependent divisions *(compliance-gated pending signed FSP/carrier/regulatory approvals)*.
