# SWITCH UNIVERSAL GROUP — PROJECT INVENTORY

**Official Attribution:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Tagline:** CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.  
**Application ID (Android):** `com.aistudio.switchuniversal.ops`  
**Audit Date:** 2026-12-26  
**Settled Revenue Baseline:** `ACTUAL R0.00` (until verified provider settlement events & reconciled accounting evidence exist)  
**Funding Status:** `R2,500,000 TARGET_NOT_SECURED`

---

## 1. Repository Surface Inventory

| Layer | Location | Technology | Count / Inventory | Verification Baseline |
|---|---|---|---|---|
| **Android App** | `app/` | Kotlin, Jetpack Compose, Material 3, Room, Firebase AI Logic, App Check, Credential Manager | 27 screen files in `ui/screens/`, 25 unit test suites | 106/106 unit tests passing (`compile_applet` green) |
| **Backend API** | `server/` | TypeScript, Fastify 5.12.8, `@fastify/swagger` (OpenAPI 3.0), `@google/genai` | 29 route modules, 16 AI engine modules, 21 test suites | 165/165 tests passing (`npm --prefix ./server test`), `npm audit`: 0 vulnerabilities |
| **Database Schema** | `server/src/db/migrations/` | PostgreSQL 17 (+ `pgvector` planned in Migration 011) | 11 migrations (`001`–`011_enterprise_blueprint_foundation.sql`) | SQL DDL verified on disk; `DATABASE_URL` unset in container (uses `inMemoryStore.ts` in dev/test) |
| **Web Storefronts** | `public/` | Responsive HTML5 / CSS3 / vanilla JS (strict zero `innerHTML`) | 18 storefronts (incl. `control-centre.html`) | 18/18 verified, 15 inline scripts, `innerHTML=0` |
| **Media Assets** | `public/` & `app/src/main/res/raw/` | H.264 / AAC 1280×720 HD MP4 | `switch_universal_showcase_film.mp4` (2:49 narrated, 24.4 MB web / 8.9 MB Android), `switch_universal_group_film.mp4` (105s raw / 4:00 web) | Validated via `ffprobe` & `volumedetect` |
| **Cloud Infrastructure** | `infra/terraform/` | Terraform (AWS `af-south-1` Cape Town planned primary region) | `main.tf`, `vpc.tf`, `rds.tf`, `elasticache.tf`, `ecs.tf`, `secrets.tf`, `variables.tf`, `outputs.tf` | Config-only; **NOT DEPLOYED** |
| **Python Companions** | Root `*.py` | Python 3 | `switch_gemini_v60.py`, `switch_gemini_v50.py`, `switch_gemini_pof1_v47.py`, `switch_gemini_v46.py`, `switch_google_ai_studio_sio_v2.py` | `py_compile` passing |
| **CI/CD & Verification** | `.github/workflows/`, `scripts/` | GitHub Actions, Bash | `scripts/antigravity_update_blueprint.sh` (`--audit`, `--db-check`, `--backend`, `--web`, `--python`, `--android`) | Executable locally |

---

## 2. Independent Subsidiaries & Product Domains (9 Entities)

| Subsidiary Code | Storefront Isolation | Implemented | Tested | Connected (Live External) | Configured (Env/Secrets) | Deployed (Prod) | Outstanding Dependencies |
|---|---|---|---|---|---|---|---|
| `SWITCH_CORE` | `public/index.html` (Separate Phase 1) | Yes | Yes | No (no live ISP APIs) | Partial | No | Signed ISP/FNO contracts, live coverage APIs, `DATABASE_URL` |
| `SWITCH_CARE_BPO` | BPO routes + Android | Yes | Yes | No (SIP `BLOCKED_CREDENTIALS_REQUIRED`) | Partial | No | SIP trunk credentials (`TELEPHONY_SIP_*`), WebRTC TURN server |
| `SWITCH_GPT` | `public/matrix-gpt.html` (Separate Phase 1) | Yes | Yes | Optional (`GEMINI_API_KEY` unset) | Partial | No | Server-side AI provider secrets in Secrets Manager |
| `SWITCH_LIST` | Marketplace routes + Android | Yes | Yes | No (non-custodial intents only) | Partial | No | Authorised payment aggregator keys, KYB provider API |
| `SWITCH_WEALTH` | Referral routes + Android | Yes | Yes | No (referral-only) | Partial | No | Legal review & signed FSP partner agreements |
| `SWITCH_VOYAGE_INSURE` | Travel/Broker routes + Android | Yes | Yes | No (referral/enquiry only) | Partial | No | Authorised travel GDS / insurer broker APIs |
| `SWITCH_RESEARCH` | Research routes + Android | Yes | Yes | N/A (internal IP register) | Partial | No | Encrypted object storage for research docs |
| `AETHER_NET_SUPER` | `public/aether-net.html` (Separate Phase 1) | Yes | Yes | No (no live telemetry feed) | Partial | No | Carrier peering, GSMA SGP.22 RSP credentials, STS aggregator |
| `ILLUMINATED_CONNECT` | `public/illuminated-connect.html` (Separate Phase 1) | Yes | Yes | No (conceptual/blueprint SKUs) | Partial | No | Hardware ODM sign-off, local type approval (ICASA/FCC/Ofcom/ETSI) |

---

## 3. Notable Findings & Honest Disclosures

1. **Dual Store Truthfulness:** Backend currently runs against `server/src/db/inMemoryStore.ts` when `DATABASE_URL` is unset. PostgreSQL 17 DDL migrations (`001`–`011`) are production-ready specifications awaiting a live RDS/Postgres instance.
2. **GroupAdminControlScreen Baseline Unified:** Historical sample `ACTUAL` revenues (`R845,000` / `R356,400`), `OPERATIONAL` statuses, and placeholder partner counts were removed from `app/src/main/java/com/example/switchuniversal/ui/screens/GroupAdminControlScreen.kt`. **Authoritative group settled revenue across Android, Web, Backend APIs, V60, Enterprise Control Centre, and database gates is now uniformly `ACTUAL R0.00` until verified settlement receipts exist.**
3. **Separate Storefronts Preserved:** `SWITCH_CORE`, `ILLUMINATED_CONNECT`, `AETHER_NET`, and `MATRIX_GPT` remain independent storefronts pending approved Phase 2+ milestones.
4. **No Fake Integrations:** External AI neural weights (`EmbeddingGemma 2`, `EmbeddingGemma-Biomed 270M`, `Gemma 3 270M`, `FunctionGemma 270M`, `Gemma 4 E2B/E4B`) are honestly marked `WEIGHTS_NOT_BUNDLED`. Search runs a deterministic MRL-truncated lexical/vector fallback (`LEXICAL_FALLBACK_NO_WEIGHTS`).
5. **Media Upload Pipeline:** The two bundled MP4 films are indexed and searchable in Edge Gallery & Media Intelligence. Raw user-uploaded video FFmpeg transcoding requires S3/object storage + Redis queue workers (not yet connected in this container).

---

© 2026 Switch Universal Connect Integrated (Pty) Ltd
