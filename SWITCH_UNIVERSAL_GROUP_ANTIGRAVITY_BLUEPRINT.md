# SWITCH UNIVERSAL GROUP — COMPLETE MASTER BLUEPRINT (GOOGLE ANTIGRAVITY EDITION)

> **Exclusive Public Attribution:** `© 2026 Switch Universal Connect Integrated (Pty) Ltd`  
> **Tagline:** `CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.`  
> **HQ & Cloud Region:** Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (`af-south-1`)  
> **Support:** `+27 73 377 7093` • **Zero-Data USSD:** `*120*789#`  
> **Live Settled Revenue Baseline:** `ACTUAL R0.00` • **Capital Target:** `R2,500,000 TARGET_NOT_SECURED`  
> **Generated:** Verified directly against repository files & test suites on disk.

---

## 1. Non-Negotiable Architecture, Compliance & Honesty Guardrails

Every change made inside Google Antigravity **MUST** preserve these invariants:

1. **Exclusive Attribution:** Public copy, headers, footers, OpenAPI metadata, PDFs, and API payloads must credit **only** `© 2026 Switch Universal Connect Integrated (Pty) Ltd`.
2. **Honesty Over Hype:**
   - Settled revenue baseline is **`ACTUAL R0.00`** until backed by verified payment-processor/provider evidence.
   - Funding target is **`R2,500,000 TARGET_NOT_SECURED`**.
   - **No 3,000- or 6,000-lead scraped dataset exists** in the repo. Those figures are strictly **blueprint target capacity slots** (`3,000 Commercial + 6,000 Funder/Partner = 9,000 TARGET_CAPACITY_BLUEPRINT`), never live scraped leads.
   - Never fabricate companies, personal emails, phone numbers, coverage availability, or signed contracts.
   - Tag projections/models as `ESTIMATE`, `BLUEPRINT`, or `CONCEPTUAL_RD`.
3. **Zero-Trust Privacy & Consent Gate:**
   - Curated outbound leads originate strictly from public `https://` corporate/government tender portals (no `@` credentials in URLs, no scraped personal PII).
   - Every portal/imported lead defaults to `consentGiven = false`, `consentStatus = "PENDING_CONSENT"`, 64-character SHA-256 contact hash, and `humanApprovalRequired = true`.
   - **Immediate 7-Word Opt-Out Gate:** `stop`, `unsubscribe`, `opt out`, `opt-out`, `pare`, `arreter`, `stopp` (works even without `GEMINI_API_KEY`).
   - **10-Jurisdiction AI Disclosure Engine:** `ZA` (POPIA Sec 69), `GB` (UK GDPR/PECR), `EU` (GDPR + AI Act Art. 50), `US` (TCPA/CCPA), `AE` (UAE PDPL), `NG` (NDPA), `IN` (India DPDP Act), `AU` (AU Privacy Act), `BR` (Brazil LGPD), `GLOBAL` (Baseline).
4. **Security Hardening:**
   - Never hardcode `GEMINI_API_KEY` or any credentials. Backend reads `process.env.GEMINI_API_KEY`; Android uses **Firebase AI Logic** + App Check.
   - Zero `innerHTML` usage across all `public/*.html` web storefronts (use `textContent` / safe DOM builders only).
   - Global Fastify security headers (`X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy`, `X-XSS-Protection: 0`, HSTS in production) + sliding-window rate limiter (`server/src/middleware/rateLimit.ts`).
   - Keep `signingConfigs` (`release` and `debugConfig`) in `app/build.gradle.kts` intact. Do not create `local.properties`.
   - Keep `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API` in `metadata.json`.

---

## 2. Verified Repository Topology

```text
/
├── metadata.json                         # AI Studio platform identity ("Switch Universal")
├── settings.gradle.kts                   # rootProject.name = "Switch Universal", includes :app
├── build.gradle.kts                      # Root Gradle Kotlin DSL
├── wrangler.jsonc                        # Cloudflare Workers static assets deploy (./public)
├── firebase.json / firestore.rules       # Firebase config & zero-trust rules
├── firebase-blueprint.json               # /users/{userId}/operational_logs/{logId} schema
├── .env.example                          # Placeholder-only env documentation
├── switch_gemini_v60.py                  # Hardened Python Gemini V60 companion (verified)
├── switch_gemini_v50.py                  # Legacy V50 Python companion
├── switch_gemini_pof1_v47.py             # POF-1 V47 Python companion
├── switch_gemini_v46.py                  # V46 Python companion
├── switch_google_ai_studio_sio_v2.py     # SIO v2.0 Python companion
├── docs/
│   ├── GROK_TEST_PACK.md                 # External verification prompt pack
│   └── V48_OPERATIONAL_RUNBOOK.md        # V48 operational runbook
├── infra/terraform/                      # AWS af-south-1 IaC
│   ├── main.tf, variables.tf, outputs.tf
│   ├── vpc.tf, ecs.tf, rds.tf, elasticache.tf, secrets.tf
├── apps/api/src/ai/                      # Standalone AI SDK helpers
│   ├── google-ai-studio-sio-v2.ts
│   └── switch-gemini-v46.ts
├── public/                               # 16 static web storefronts (zero innerHTML)
├── server/                               # Fastify v5 + TypeScript API (Node ESM)
│   ├── package.json                      # build: tsc | test: node --test test/*.test.js
│   ├── src/server.ts                     # Registers 25 route plugins + Swagger UI (/documentation)
│   ├── src/ai/                           # 12 AI, CRM, POF-1, V47/V48/V60, funding engines
│   ├── src/data/                         # Aether-NeT, PnL, Autopilot, Global Prospects, 195-Country ISP
│   ├── src/db/inMemoryStore.ts           # Thread-safe dev/test store
│   ├── src/db/migrations/                # 001..010 PostgreSQL SQL migrations
│   ├── src/middleware/                   # auth.ts, rateLimit.ts
│   ├── src/routes/                       # 25 Fastify route modules
│   └── test/                             # 18 automated test suites (152/152 passing)
└── app/                                  # Android Kotlin + Jetpack Compose + Room + Firebase
    ├── build.gradle.kts                  # applicationId = com.aistudio.switchuniversal.ops, namespace = com.example
    ├── src/main/java/com/example/        # MainActivity, CustomerPortalActivity, SwitchApplication, AppCheckHelper
    ├── src/main/java/com/example/switchuniversal/
    │   ├── auth/GoogleAuthComponents.kt
    │   ├── data/ai/                      # 10 domain engines (V46, V47, V48, V60, POF-1, Funding, CRM50, ISP, Gemini)
    │   ├── data/firestore/               # FirestoreErrorHandler.kt
    │   ├── data/local/                   # SwitchDatabase, Phase2Daos, OperationalLogDao (Room)
    │   ├── data/model/                   # Plan, Scan, OperationalLog, Phase2, AetherNet, Autopilot
    │   ├── data/repository/              # 12 repositories incl. Phase2Repository (unified CRM sync + CSV/JSON import + enrichment)
    │   ├── ui/components/                # CommonComponents, QrCodeScanner, QuantumBackdrop, WorldwideCheckoutDialog
    │   ├── ui/screens/                   # 26 Compose screens & tabs
    │   └── ui/viewmodel/SwitchUniversalViewModel.kt
    └── src/test/                         # 23 JVM/Robolectric test suites (95/95 passing)
```

---

## 3. Separate Storefronts & Group Entities (16 Web Pages)

Customer-facing storefronts remain intentionally independent until profit/customer milestones trigger Phase 2+ unification:

| File | Storefront / Purpose |
| :--- | :--- |
| `public/index.html` | Switch Universal CORE — Residential & SME Connectivity (`195 countries / 45 currencies`, `50M–10G`, First 6 Months FREE on 100 Mbps then R499/mo, SwitchWAN™, SwitchLiFi™, QR eSIM, Bulk MDU R119–R349/unit/mo, Switch-Guard™ R99/mo, SwitchTV™ free, SwitchStage™ R0/R299/R799/mo flat) |
| `public/illuminated-connect.html` | Illuminated-Connect (Sovereign Master OS v6.0) — Standalone B2B, enterprise & BPO (17 paid SKUs, zero free tiers, HTTP 402 escrow + 7-day pilot deposit gate) |
| `public/aether-net.html` | AETHER-NeT SUPER v8 — Standalone Global VNO (GSMA SGP.22 LPA `rsp.aether-net.super` / `rsp.universalconnect.group`, 18 streams, 9 playbooks, net P&L engine) |
| `public/matrix-gpt.html` | The Matrix GPT™ (Division 08) — 75+ Frontier AI Model Studio (6 commercial tiers R0–R4,999/mo) |
| `public/pof1-fabric.html` | POF-1 Planetary Omni-Fabric (Storefront 05) — Optical/RF bonding blueprints & ODM pre-order specs |
| `public/videos.html` | Switch Universal Cinema (Storefront 06) — 24-chapter film & commercial studio (`switch_universal_group_film.mp4`) |
| `public/crm-global-leads.html` | Global 5-Sector CRM (Storefront 07) — Merged curated portals + `BULK_IMPORTED` (up to 10,000 rows), **Website/Email/Phone display**, **Enrich Contact editor**, **CSV Template download**, pagination |
| `public/bots-command.html` | 50-Bot Command Suite (`BOT-01..BOT-50` across 6 continents & 5 sectors) |
| `public/lead-bots.html` | 9-Sector AI Lead Bot Swarm Console |
| `public/omni-supply-command.html` | V60 Omni-Supply, 115-Bot Swarm (`SBOT-01..50`, `FBOT-51..75`, `RBOT-76..100`, `CBOT-101..115`) & 1G–100G Command |
| `public/revenue-streams-36.html` | V60 36 Automated Revenue Streams (`STR-01..STR-36`, `ACTUAL R0.00` baseline) |
| `public/funding.html` | Flagship Command Centre — Interior, Exterior & `R2,500,000 TARGET_NOT_SECURED` Funding Layout |
| `public/cinema-v46.html` | V46 Cinema & HTTP 402 Escrow Console |
| `public/v47-sovereign.html` | V47 Sovereign Shield — Firmware verification, security audit & omni-sector blueprint |
| `public/v48-sovereign-os.html` | V48 Sovereign Platform OS — 18 systems, 11 products, 12 controlled AI teams, double-entry ledger, CycloneDX 1.5 SBOM |
| `public/worldwide-isp.html` | Switch Signature Internet™ — Worldwide ISP Grid (195 countries + Antarctica = 196 ISO-2 nodes across 7 continents) |

Shared frontend assets: `public/app.js`, `public/styles.css`, `public/_headers`, `public/logo.png`, `public/switch_universal_group_film.mp4`, `public/images/`, `public/assets/`, `public/illuminated_connect/`.

---

## 4. V60 Master Engine Architecture (`server/src/ai/v60-master-engine.ts`)

### 4.1 Six V55 Capability Programs
- `PROG-ACADEMY-CERT` — Switch Academy & Field Certification (`SwitchCare Universal BPO`)
- `PROG-DEV-API-EXCHANGE` — Developer API & Open Telecom Exchange (`SwitchGPT & The Matrix GPT™`)
- `PROG-ENERGY-SOLAR-GRID` — Micro-Solar & Resilience Node Grid (`Illuminated-Connect`, `CONCEPTUAL_RD`)
- `PROG-PUBLIC-CLINIC-SCHOOL` — Public Clinics & Schools Connectivity (`Switch Universal CORE`)
- `PROG-GLOBAL-FRANCHISE-7030` — Global 70/30 Reseller & Franchise Blueprint (`AETHER-NeT SUPER v8`, `ESTIMATE`)
- `PROG-PQC-COMPLIANCE-SHIELD` — Post-Quantum & 10-Jurisdiction Shield (`Switch Research`, `CONCEPTUAL_RD`)

### 4.2 POF-1 v3.0 Optical Speed Tiers (`BLUEPRINT` / `CONCEPTUAL_RD` — type-approval required)
| SKU | Speed | Target Monthly (ZAR) | ODM Deposit (ZAR) | Maturity |
| :--- | :--- | ---: | ---: | :--- |
| `POF1-1G-HOME-MDU` | 1 Gbps | R499 | R2,999 | `BLUEPRINT` |
| `POF1-10G-XGSPON-E-BAND` | 10 Gbps | R4,999 | R14,999 | `CONCEPTUAL_RD` |
| `POF1-25G-METRO-AGGREGATOR` | 25 Gbps | R14,999 | R34,999 | `CONCEPTUAL_RD` |
| `POF1-100G-QSFP28-DWDM-CORE` | 100 Gbps | R69,999 | R125,000 | `CONCEPTUAL_RD` |

### 4.3 Dual-Track Settlement Gate (Shared by TS API & `switch_gemini_v60.py`)
| Mode | Gate Condition | Activated (`200`) / Held (`402` or `403`) |
| :--- | :--- | :--- |
| `PRE_CLEARED_HTTP_402_ESCROW` | `escrowCleared == true` | `CLEARED_ESCROW_ACTIVE` / `ESCROW_HOLD` |
| `PROMO_DEFERRED_6M_FREE_SUBSCRIPTION` | `mandateVerified == true` | `SUBSCRIPTION_MANDATE_ACTIVE` / `MANDATE_OR_CARD_TOKEN_REQUIRED` |
| `RECURRING_MONTHLY_EMANDATE_OR_CARD` | `mandateVerified == true` | `SUBSCRIPTION_MANDATE_ACTIVE` / `MANDATE_OR_CARD_TOKEN_REQUIRED` |
| `APPROVED_ENTERPRISE_NET30_INVOICE` | Valid finance approval token | `NET30_APPROVED` / `FINANCE_CREDIT_APPROVAL_REQUIRED` |

### 4.4 115 Autonomous Super-Bots
- `SBOT-01..SBOT-50` — 5-Sector Commercial/Gov/Industrial/Enterprise/Residential Discovery
- `FBOT-51..FBOT-75` — Blueprint capacity swarm (`7,500` target capacity slots — NOT live leads)
- `RBOT-76..RBOT-100` — Revenue stream & partner lifecycle support
- `CBOT-101..CBOT-115` — Compliance, opt-out & audit monitoring

### 4.5 36 Revenue Streams (`STR-01..STR-36`, all anchored at `ACTUAL R0.00`)
- `STR-01..STR-08`: Switch Universal CORE (True Fibre™, SwitchWAN™, Bulk MDU, Switch-Guard™, SwitchStage™, SwitchTV™, USSD `*120*789#`, QR eSIM)
- `STR-09..STR-14`: Illuminated-Connect (BPO Pods, 500+ Seat Hubs, Mesh/Solar/PtP, Commercial/EV/Quantum, Wholesale Trunks, 7-Day Pilot Deposit)
- `STR-15..STR-17`: SwitchCare Universal BPO (24/7 SLA, AI Triage/QA, Switch Academy)
- `STR-18..STR-20`: SwitchGPT & Matrix GPT™ (SaaS R0–R4,999/mo, API Gateway, Sovereign Compliance Packs)
- `STR-21..STR-22`: SwitchList Universal (Safe-Escrow 2.0 Mediation, KYB Featured Listings)
- `STR-23`: SwitchWealth Universal (Authorised FSP Consent Referrals)
- `STR-24..STR-25`: SwitchVoyage & Insure (Travel eSIM Bundles, Broker Referrals)
- `STR-26..STR-27`: Switch Research (Market/RF Studies, PQC & 10-Jurisdiction Audits)
- `STR-28..STR-31`: AETHER-NeT SUPER v8 (Roaming eSIM Pools, Maritime/Multi-Orbit, IoT/Fleet SIMs, 70/30 Franchise)
- `STR-32..STR-33`: POF-1 Fabric v3.0 (1G–100G ODM Pre-Orders, Optical Core Engineering)
- `STR-34..STR-36`: Micro-Solar Kits, Public Clinics/Schools, White-Label Sovereign SaaS

---

## 5. Complete Fastify v5 API Endpoint Map (`server/src/routes/*.ts`)

Swagger UI is auto-served at `GET /documentation`.

- **Health:** `GET /health`
- **Auth:** `POST /api/v1/auth/{register,admin/register,login,logout,mfa/setup,mfa/verify,password-reset/request,password-reset/confirm}`, `GET|PATCH /api/v1/auth/me`
- **Providers & Offers:** `GET|POST /api/v1/providers`, `GET|PATCH /api/v1/providers/:id`, `GET|POST /api/v1/offers`
- **Core CRM & Partners:** `GET|POST /api/v1/crm/enquiries`, `PATCH|DELETE /api/v1/crm/enquiries/:id`, `GET /api/v1/crm/export-csv`, `GET /api/v1/partners`, `POST /api/v1/partners/apply`, `PATCH /api/v1/partners/:id`
- **Global 50-Bot CRM & Enrichment (`globalCrm50.ts`):**
  - `GET /api/v1/global-crm/summary`, `/bots`, `/disclosure/:jurisdiction`
  - `GET /api/v1/global-crm/leads` (supports `continent`, `sector`, `jurisdiction`, `origin`, `q`, `limit`, `offset`)
  - `GET /api/v1/global-crm/leads/overview` (PII-safe rollup of portals + customer enquiries + investors)
  - `GET /api/v1/global-crm/leads/enrichment-status` (reports `commercialTargetSlots: 3000`, `funderAndPartnerTargetSlots: 6000`, `totalBlueprintTargetSlots: 9000`, `TARGET_CAPACITY_BLUEPRINT_NOT_LIVE_LEADS`)
  - `GET /api/v1/global-crm/leads/template.csv` (pre-populated with curated HTTPS portals + blank enrichment columns)
  - `POST /api/v1/global-crm/leads/import` (`bodyLimit: 12MB`, max `10,000` rows, `https://`-only, deduped, `PENDING_CONSENT`)
  - `POST /api/v1/global-crm/leads/:id/enrich` (strict corporate email/phone/HTTPS source URL validation; preserves `PENDING_CONSENT` & recomputes SHA-256)
  - `POST /api/v1/global-crm/leads/:id/approve`, `/opt-out-check`, `/dispatch-check`
  - V50 Gateway: `POST /api/v1/v50/{parse-actions,escrow-order,outbound-lead,route-crm-lead,assistant}` (verify exact names in `globalCrm50.ts`)
- **Commercial, Orders & Audit:** `GET|POST /api/v1/commercial/{commissions,ledgers,variance-reports}`, `PATCH /api/v1/commercial/commissions/:id`, `GET /api/v1/commercial/summary`, `GET|POST /api/v1/orders`, `POST /api/v1/orders/checkout`, `GET /api/v1/orders/:id`, `GET /api/v1/audit/logs`
- **Group Entities:** `GET /api/v1/group/{overview,financial-summaries}`, `GET|POST /api/v1/group/{referrals,crm/accounts,crm/opportunities,commercial/reconciliation-batches,research/projects,research/deliverables}`, `POST /api/v1/group/crm/contacts`
- **SwitchCare BPO:** `/api/v1/bpo/{adapters,agents,clients,coaching-records,contracts,knowledge-base,packages,quality-reviews,tickets,chat/sessions}`
- **SwitchGPT & AI:** `GET /api/v1/ai/models`, `POST /api/v1/ai/{activation,agent,ledger}`, `/api/v1/switchgpt/{models,plans,providers,providers/health,usage,billing-periods,gateway/chat,plans/assign,providers/config,providers/test}`
- **SwitchList / SwitchWealth / SwitchVoyage:**
  - `/api/v1/switchlist/{categories,disputes,merchants,order-intents,payments/webhook}`
  - `/api/v1/wealth/{catalog,fx-rates,providers,referrals}`
  - `/api/v1/voyage/{catalog,coverage-countries,referrals}`
- **AETHER-NeT SUPER v8:** `/api/v1/aether-net/{overview,plans,pops,specialists,utilities,automation/status,autopilot/playbooks,autopilot/readiness,autopilot/evaluate,prospects,prospects/export,referrals,referrals/track,revenue/streams,revenue/snapshots,revenue/export,revenue/pnl,revenue/simulate,revenue/forecast-12m,super-bot,webhooks/stripe}`
- **Sovereign V6 / V46 / V47 / V48 / LeadBots / Funding:**
  - `/api/v1/sovereign/{catalog,policies,policies/:countryCode,activate,consent/check}`
  - `/api/v1/bots/{sectors,generate,global-engine/catalog,global-engine/continent-matrix,global-engine/deploy,global-engine/score}`
  - `/api/v1/funding/{summary,model-18m,month1-simultaneous,readiness/:itemId,allocations,investors}`
  - `/api/v1/v46/{cinema-chapters/:chapter,assistant,escrow-order,parse-actions}`
  - `/api/v1/v47/{blueprints,jurisdictions/:code,savings-estimate,security/audit}`
  - `/api/v1/v48/{audit,systems,products,workforce,workforce/tasks,ledger/summary,ledger/journal,sbom}`
- **POF-1 Fabric & 195-Country Worldwide ISP:**
  - `/api/v1/pof1/{summary,signature-bearers,signature-bond,rf-plan,preorders,regulatory/:countryCode}`
  - `/api/v1/pof1/v47/{health-matrix,assistant,escrow-order,parse-actions,rf-link}`
  - `/api/v1/pof1/worldwide-isp/{summary,countries,countries/:iso2,countries/:iso2/provision-blueprint}`
- **V60 Master:**
  - `GET /api/v1/v60/{summary,programs,revenue-streams,bots,optical-tiers}`
  - `POST /api/v1/v60/{settlement/evaluate,assistant}`

---

## 6. Database Schema & Migrations (`server/src/db/migrations/`)

1. `001_phase2_core_schema.sql` — Core providers, offers, CRM enquiries, partners, commissions, audit logs
2. `002_group_commercial_activation_schema.sql` — Group entities, referrals, reconciliation batches, research
3. `003_v1_1_live_integration.sql` — Live orders, payments, integration events
4. `004_aether_net_super.sql` — AETHER-NeT v6/v8 plans, POPs, specialists, utilities
5. `005_aether_autopilot_revenue.sql` — Autopilot playbooks & revenue streams
6. `006_aether_autopilot_v7_5.sql` — Extended autopilot rules
7. `007_aether_net_pnl_unit_economics.sql` — Unit-economics & P&L snapshots
8. `008_v48_sovereign_platform.sql` — Double-entry ledger, AI workforce tasks, system registry
9. `009_funding_command_centre.sql` — Investor pipeline, allocations, readiness checklist
10. `010_pof1_fabric.sql` — POF-1 optical pre-orders, RF plans, signature bonds

Cloud Firestore schema (`firebase-blueprint.json`): `/users/{userId}/operational_logs/{logId}` (authenticated Google Sign-In only via Credential Manager; anonymous auth prohibited).

---

## 7. Android Kotlin / Jetpack Compose App (`app/`)

- **Application ID:** `com.aistudio.switchuniversal.ops` (keep `namespace = "com.example"`)
- **SDK:** `minSdk = 24`, `compileSdk = 36.1`, `targetSdk = 36`, Java 11, KSP, Room, Compose M3, Navigation/state management via `SwitchUniversalViewModel` (`MutableStateFlow` + `collectAsStateWithLifecycle`)
- **Unified CRM Engine (Room + Offline-First):**
  - `Phase2Repository.buildMissingCuratedEnquiries()` merges Storefront 07 (`30` curated portals) + All-9-Sector Swarm + `LeadBotEngine` idempotently.
  - `Phase2Repository.buildBulkImportEnquiries()` / `importBulkLeadsFromText()` imports up to `10,000` CSV/JSON rows in 250-row Room chunks, validates `https://` URLs and optional `publicEmail`/`publicPhone`, deduplicates, and enforces `PENDING_CONSENT`.
  - `Phase2Repository.applyContactEnrichment()` / `updateEnquiryContact()` validates & saves website/email/phone, updates the notes SHA-256 hash, preserves `PENDING_CONSENT`, and logs telemetry.
  - `CrmPipelineScreen.kt`: Shows **Sync All**, **Import CSV** (zero-permission `ActivityResultContracts.OpenDocument`), **Lead Bots**, **CSV Export**, honest `3,000 + 6,000 = 9,000 blueprint target slots` banner, explicit Website/Email/Phone on every card, **Open Official Portal**, and scrollable **Verified Public Contact Enrichment** editor dialog.

---

## 8. Python Companion Module (`switch_gemini_v60.py`)

Verified pure-Python companion implementing:
- `OPT_OUT_WORDS` (7-word immediate suppression)
- `parse_assistant_actions(raw)` (`[[ACTION:KEY=VALUE]]` extractor)
- `JURISDICTION_LAWS` (10 jurisdictions)
- `activate_dual_track_tariff(...)` (validates 4 modes, Net-30 token HTTP 403/200 gate, SHA3-512 `auditHash`, `ACTUAL R0.00`)
- `ask_switch_gemini_v60(prompt, instructions)` (reads `os.environ["GEMINI_API_KEY"]`, guarded `google-genai` import, `GEMINI_MODEL_CASCADE`)

---

## 9. Exact Build, Test & Verification Commands

```bash
# 1. Backend API (Fastify + TypeScript, 18 suites / 152 tests)
(test -x server/node_modules/.bin/tsc || npm --prefix ./server install --no-audit --no-fund) \
  && npm --prefix ./server run build \
  && npm --prefix ./server test

# 2. Android Unit & Robolectric Tests (23 suites / 95 tests)
./gradlew :app:testDebugUnitTest

# 3. Android Debug Build
./gradlew :app:assembleDebug

# 4. Web Storefront Static Safety Check (zero innerHTML + inline JS syntax check)
python3 -c '
import glob, pathlib, re, subprocess, tempfile
for f in sorted(glob.glob("public/*.html")):
    p = pathlib.Path(f).read_text(encoding="utf-8")
    assert "innerHTML" not in p, f"innerHTML found in {f}"
    for s in re.findall(r"<script[^>]*>(.*?)</script>", p, flags=re.S | re.I):
        if s.strip():
            with tempfile.NamedTemporaryFile("w", suffix=".js", delete=False) as tf:
                tf.write(s); path = tf.name
            r = subprocess.run(["node", "--check", path], capture_output=True, text=True)
            pathlib.Path(path).unlink(missing_ok=True)
            assert r.returncode == 0, f"{f}: {r.stderr}"
print("WEB_STOREFRONTS_OK")
'

# 5. Python V60 Companion Syntax Check
python3 -m py_compile switch_gemini_v60.py

# 6. Cloudflare Static Assets Deploy (optional, requires Wrangler auth)
npx wrangler deploy
```

**Latest Verified Baseline:**
- Backend: **152 / 152 passing** (`18` suites, `0` failures)
- Android JVM Tests: **95 / 95 passing** (`23` suites, `0` failures, `0` errors)
- Web CRM (`public/crm-global-leads.html`): **`innerHTML = 0`**, inline JS syntax verified

---

## 10. Prioritized Roadmap for Further Enhancement in Google Antigravity

1. **PostgreSQL Persistence Adapter (`server/src/db/`):** Swap `inMemoryStore.ts` behind a repository interface backed by `pg` + migrations `001..010` (RDS `af-south-1`), including persistent CRM `leadStateOverlay` and bulk-imported leads across restarts.
2. **Real Authorised CRM Sync Between Android & Backend:** Connect Android `Phase2Repository` enrichment/import/sync actions to `/api/v1/global-crm/leads*` via Retrofit/Ktor with retry queue + Google Sign-In bearer token.
3. **Production Auth & Secret Management:** Replace any dev/test auth stubs with real JWT/OIDC verification, AWS Secrets Manager integration (matching `infra/terraform/secrets.tf`), and webhook HMAC verification (Stripe / Paystack / Ozow).
4. **Authorised Contact Enrichment Provider Adapter:** Add a server-side plugin interface (e.g., official company registry / CIPC / OpenCorporates / licensed B2B data API configured via env vars) feeding `enrichLeadContact()` strictly with corporate contacts + `contactSourceUrl` provenance.
5. **Dual-Track Live Payment Settlement Evidence:** Connect HTTP 402 escrow clearing and eMandate/card tokenisation webhooks so `ACTUAL R0.00` only increments upon cryptographically verified processor settlement events into the V48 double-entry ledger.
6. **Coverage & Provisioning Connectors:** Plug real authorised fibre/FNO feasibility APIs and GSMA SGP.22 SM-DP+ sandbox endpoints behind feature flags (keeping unverified addresses flagged until confirmed).
7. **CI/CD & E2E Smoke Suite:** Wire GitHub Actions (`.github/`) to run backend `tsc` + `node --test`, web zero-`innerHTML` + `node --check`, Python `py_compile`, and `./gradlew :app:testDebugUnitTest` on every PR.

---

## 11. Copy-Paste Kickoff Prompt for Google Antigravity

```text
You are continuing engineering on the Switch Universal Group monorepo.
Read SWITCH_UNIVERSAL_GROUP_ANTIGRAVITY_BLUEPRINT.md first.

Non-negotiable rules:
1. Exclusive public attribution: © 2026 Switch Universal Connect Integrated (Pty) Ltd
   Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
2. Preserve honesty baselines: ACTUAL R0.00 settled revenue, R2,500,000 TARGET_NOT_SECURED,
   and 3,000 Commercial + 6,000 Funder/Partner = 9,000 TARGET_CAPACITY_BLUEPRINT (never fabricate leads or PII).
3. Every outbound/imported lead requires https:// portal URL, SHA-256 contact hash,
   consentGiven=false (PENDING_CONSENT), humanApprovalRequired=true, 10-jurisdiction AI disclosures,
   and immediate 7-word opt-out suppression (stop, unsubscribe, opt out, opt-out, pare, arreter, stopp).
4. Zero hardcoded API keys, zero innerHTML in public/*.html, preserve app/build.gradle.kts signingConfigs.
5. Keep all tests green after every change:
   - Backend: npm --prefix ./server run build && npm --prefix ./server test (baseline: 152/152)
   - Android: ./gradlew :app:testDebugUnitTest (baseline: 95/95)
   - Web: zero innerHTML + node --check on inline scripts.

First task: [pick item #1–#7 from Section 10 — e.g. "Implement the PostgreSQL repository adapter using migrations 001..010 with full unit tests and graceful fallback when DATABASE_URL is unset."]
```
