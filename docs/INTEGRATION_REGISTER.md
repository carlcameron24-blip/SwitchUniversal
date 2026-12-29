# SWITCH UNIVERSAL GROUP — INTEGRATION & CREDENTIAL REGISTER

**Official Attribution:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Secret Policy:** Never commit real keys or credentials to Git or client code. Configure server-side secrets via AWS Secrets Manager (`af-south-1`) or AI Studio Secrets Panel.

---

## 1. Integration Status Register

| Integration | Subsidiary Scope | Required Env Var(s) | Current Status | Verification / Notes |
|---|---|---|---|---|
| **PostgreSQL 17 + pgvector** | All 9 Subsidiaries | `DATABASE_URL` | `MIGRATION_READY_NOT_CONNECTED` | Migrations `001`–`011` ready; dev/test runs on `inMemoryStore.ts` |
| **Redis 7 (Queues / Cache)** | Gateway, Workers, Media | `REDIS_URL` | `CONFIGURED_NOT_CONNECTED` | Terraform `elasticache.tf` ready for `af-south-1` |
| **Gemini Server API** | SwitchGPT, RAG, V46/V50/V60 | `GEMINI_API_KEY` | `BLOCKED_CREDENTIALS_REQUIRED` | Server returns honest HTTP 503 when unset |
| **Firebase AI Logic (Android)** | Android App | App Check Attestation (`google-services.json`) | `CONFIGURED` | No client API key required; App Check enabled |
| **OpenAI / Anthropic (Optional)** | SwitchGPT Multi-Model | `OPENAI_API_KEY`, `ANTHROPIC_API_KEY` | `BLOCKED_CREDENTIALS_REQUIRED` | Optional failover providers |
| **Google AI Edge / LiteRT Weights** | Edge Gallery, Actions | Local `.litertlm` side-load | `WEIGHTS_NOT_BUNDLED` | Lexical/MRL fallback active (`LEXICAL_FALLBACK_NO_WEIGHTS`) |
| **EmbeddingGemma-Biomed 270M** | Switch Research (Non-Clinical) | Local weights side-load | `WEIGHTS_NOT_BUNDLED` | Strictly gated by `NOT_FOR_CLINICAL_DIAGNOSIS` policy |
| **Telephony / SIP Trunk** | Switch Care BPO | `TELEPHONY_SIP_HOST`, `TELEPHONY_SIP_USER`, `TELEPHONY_SIP_PASS` | `BLOCKED_CREDENTIALS_REQUIRED` | WebRTC session signaling adapter ready |
| **Payment Aggregator (Peach / Ozow)** | Core, SwitchList, Orders | `PAYMENT_GATEWAY_KEY`, `PAYMENT_WEBHOOK_SECRET` | `DRY_RUN_ONLY` | HTTP 402 `ESCROW_HOLD` + HMAC webhook verification required |
| **S3 Encrypted Object Storage** | Media Intelligence, Research, Docs | `AWS_S3_BUCKET`, `AWS_REGION` (`af-south-1`) | `NOT_CONNECTED` | Required before raw video uploads / FFmpeg workers |
| **FFmpeg Media Worker** | Media Intelligence | Worker runtime (`MEDIA_WORKER_URL`) | `PENDING_STORAGE` | Bundled showcase (2:49 HD) & brand film (105s) already indexed |
| **GSMA SGP.22 eSIM RSP** | Core, AETHER-NeT, Voyage | `ESIM_RSP_HOST`, `ESIM_RSP_TOKEN` | `ARCHITECTURE_SPEC` | LPA preview string generator only (`rsp.aether-net.super`) |
| **Prepaid STS Utility Aggregator** | AETHER-NeT SUPER | `UTILITY_STS_API_KEY` | `BLOCKED_CREDENTIALS_REQUIRED` | Non-custodial order intents only |
| **ISP / FNO Wholesale APIs** | Switch Core | Per-provider secrets | `PROSPECT_INTEGRATION_PENDING` | Zero providers marked `LIVE_VERIFIED` without verified API evidence |
| **Travel GDS / Insurance Broker APIs** | SwitchVoyage & Insure | Partner-issued API credentials | `BLOCKED_CREDENTIALS_REQUIRED` | Consent-based referral enquiries only |
| **Authorised FSP Partner Feeds** | SwitchWealth Universal | Partner-issued credentials | `REFERRAL_ONLY` | No deposit-taking, investment advice, or guaranteed returns |

---

## 2. Admin & Operator Service Tokens (Backend Environment)

| Env Var | Purpose | Fallback Behavior |
|---|---|---|
| `ADMIN_API_TOKEN` | Privileged `GROUP_SUPER_ADMIN` / `SUPER_ADMIN` API token | Test-only fixture active strictly when `NODE_ENV=test` |
| `OPS_API_TOKEN` | `OPERATIONS_MANAGER` / `OPERATOR` API token | Test-only fixture active strictly when `NODE_ENV=test` |
| `PARTNER_API_TOKEN` | `PARTNER_ADMIN` / `PARTNER` scoped token | Test-only fixture active strictly when `NODE_ENV=test` |
| `PARTNER_TENANT_ID` | Restricts partner token to single tenant scope | Defaults to `APEX-SWITCH-ZA` |

---

© 2026 Switch Universal Connect Integrated (Pty) Ltd
