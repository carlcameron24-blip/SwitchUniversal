# SWITCH UNIVERSAL GROUP — SECURITY BASELINE

**Official Attribution:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Security Posture:** Least-Privilege, Zero-Trust Defaults, Server-Side Enforcement, Non-Custodial

---

## 1. Authentication, Session & RBAC Controls

- **Password Handling:** Salted cryptographic hashing (`scrypt`) server-side; account lockout after repeated failed attempts (`auth.ts`).
- **Session Tokens:** Dynamic tokens stored as SHA-256 digests (`tokenHash`). Constant-time comparison (`timingSafeEqual`) for environment-configured service tokens. Static test fixture tokens (`su-live-*-token-2026`) are strictly gated to `process.env.NODE_ENV === 'test'`.
- **Multi-Factor Authentication:** TOTP setup and verification endpoints implemented (`/api/v1/auth/mfa/*`).
- **10 Enterprise RBAC Roles:**
  1. `GROUP_SUPER_ADMIN` — Full group governance & approval override (audited)
  2. `GROUP_ADMIN` — Group administration without deleting immutable audit logs
  3. `SUBSIDIARY_ADMIN` — Scoped strictly to assigned `subsidiaryCode`
  4. `OPERATIONS_MANAGER` — Network, BPO, incident & workflow operations (scoped)
  5. `FINANCE_MANAGER` — Invoices, reconciliation, variance reports (`DRY_RUN_ONLY` payout staging)
  6. `SUPPORT_AGENT` — Ticket handling & customer support (scoped)
  7. `PARTNER_ADMIN` — Own partner referrals, agreements & statements only
  8. `PROVIDER_USER` — Own provider profile, catalogue & verified leads only
  9. `CUSTOMER` — Own account, consents, orders & support tickets only
  10. `READ_ONLY_AUDITOR` — Read-only access to permitted reports & audit logs
- **Server-Side Enforcement:** Every protected mutation verifies authenticated session, role permission, and subsidiary ownership on the server. Client UI filters are never treated as security boundaries.

---

## 2. Hardening Safeguards Verified in Codebase

| Control | Implementation | Status |
|---|---|---|
| **HTTP Security Headers** | `X-Content-Type-Options: nosniff`, `X-Frame-Options: SAMEORIGIN`, `Referrer-Policy`, `Permissions-Policy`, HSTS in production (`server.ts`) | **VERIFIED** |
| **API Rate Limiting** | Sliding-window rate limiter hook (`middleware/rateLimit.ts`) | **VERIFIED** |
| **Zero Hardcoded Secrets** | Automated regex scan for `AIza...` keys across `.html`, `.js`, `.ts`, `.kt`, `.py` via `scripts/antigravity_update_blueprint.sh --audit` | **VERIFIED** |
| **Zero `innerHTML` (XSS Defense)** | All 18 `public/*.html` storefronts verified via `DOM createElement` / `textContent` only | **VERIFIED** |
| **7-Word Opt-Out Gate** | Immediate suppression for `stop`, `unsubscribe`, `opt out`, `opt-out`, `pare`, `arreter`, `stopp` across AI/CRM/Decision Lab | **VERIFIED** |
| **Non-Custodial Financial Gate** | HTTP 402 `ESCROW_HOLD` verification prior to provisioning; zero customer funds custody | **VERIFIED** |
| **Idempotency & Replay Defense** | `idempotencyKey` tracking on Universal Actions & payment order intents; HMAC SHA-256 webhook verification interface | **VERIFIED** |
| **DRY_RUN_ONLY Default** | External sensitive automations & privileged actions default to `DRY_RUN_ONLY` pending human approval | **VERIFIED** |
| **Android App Check** | `firebase-appcheck-recaptcha` & `firebase-appcheck-debug` integrated in `app/build.gradle.kts` | **CONFIGURED** |
| **Signed Release Gate** | Release keystore credentials loaded exclusively from env vars (`STORE_PASSWORD`, `KEY_PASSWORD`) | **CONFIGURED** |

---

## 3. Known Gaps & Pre-Production Actions Required

1. **CORS Origin Allowlist:** `server/src/server.ts` currently uses `origin: true` for multi-portal dev flexibility; restrict to an explicit allowlist of production domains (`*.switchuniversal.com`) before public launch.
2. **PostgreSQL Row-Level Security (RLS):** Enable PostgreSQL RLS policies alongside application-layer `organisation_id` / `subsidiary_code` filtering once RDS PostgreSQL 17 is provisioned.
3. **Production Identity Provider / MFA Enforcement:** Require MFA unconditionally for `GROUP_SUPER_ADMIN`, `GROUP_ADMIN`, `SUBSIDIARY_ADMIN`, and `FINANCE_MANAGER` accounts before live commercial activation.
4. **Legacy UI Numbers:** Replace illustrative figures inside `GroupAdminControlScreen.kt`'s hardcoded subsidiary list with live `/api/v1/group/financial-summaries` reads when production API is connected.
5. **External Security Testing:** Schedule independent penetration testing against staging before handling live customer PII or payment traffic.
6. **Secret Rotation:** Configure AWS Secrets Manager automated rotation in `af-south-1` for DB passwords, HMAC webhook secrets, and third-party API keys.

---

© 2026 Switch Universal Connect Integrated (Pty) Ltd
