# SWITCH UNIVERSAL GROUP — MASTER ENGINEERING PLATFORM

**Version 1.1.0 — Live Integration & Multi-Company Commercial Deployment**  
**Company:** Switch Universal Connect Integrated (Pty) Ltd  
**Public Brand:** Switch Universal Group  
**Copyright:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Headquarters:** Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (`af-south-1`)  
**Deployment Region:** AWS Africa (Cape Town) `af-south-1`

---

## 1. Executive Summary & Non-Negotiable Governance

This repository contains the multi-tenant commercial platform, API microservices, and mobile operations control center for **Switch Universal Group**, operating under **Switch Universal Connect Integrated (Pty) Ltd**.

### Non-Negotiable Principles:
1. **Corporate Attribution**: Every software component, database schema, API route, mobile screen, and operational report is strictly attributed to **© 2026 Switch Universal Connect Integrated (Pty) Ltd**.
2. **The Five Official O's**:
   - **(1) OWN OUR TECHNOLOGY**: Proprietary server architecture, custom in-memory store with PostgreSQL 17 persistence, Redis 7 caching, and Kotlin Jetpack Compose frontends.
   - **(2) OWN OUR CUSTOMERS' EXPERIENCE**: End-to-end transparency, explicit affirmative consent, real-time SLA metrics.
   - **(3) OWN OUR PARTNERSHIP NETWORK**: Structured provider verification, transparent contract commission schedules.
   - **(4) OWN OUR REVENUE OPPORTUNITIES**: Multi-company monetization across BPO, AI gateway subscriptions, marketplace merchant fees, and referral reconciliations.
   - **(5) OWN OUR INDEPENDENCE**: Zero dependency on third-party backend-as-a-service providers; native PostgreSQL, Redis, and Fastify stack.
3. **Strict Data Integrity & Metric Labelling**:
   - Every financial metric is strictly categorized as `ACTUAL`, `ESTIMATE`, or `PROJECTION`.
   - Current live revenue figures are strictly labelled as `ACTUAL (R0.00 posted live until first cleared customer receipts)`.
   - Pipeline values and cost calculations are explicitly labelled as `ESTIMATE` or `PROJECTION`.
4. **Strict Non-Custodial & Compliance Declarations**:
   - **No Customer Funds Custody**: SwitchList Universal operates as a non-custodial merchant marketplace. Order intents are executed via signed payment provider adapters with HMAC SHA-256 webhook verification.
   - **No Unlicensed Financial or Insurance Operations**: SwitchWealth Universal and SwitchVoyage & Insure Universal operate strictly as authorized directory and consent-based referral conduits. No deposit-taking, lending, investment advice, or insurance underwriting is conducted.
5. **HTTP 402 Payment-Clearance Gate**:
   - Pre-provisioning payment checks enforce server-side payment verification prior to telecommunications circuit or hardware dispatch allocation.

---

## 2. Multi-Company Group Architecture

```
                          SWITCH UNIVERSAL CONNECT INTEGRATED (PTY) LTD
                                      [ Holding & Core Platform ]
                                                  │
         ┌──────────────────┬─────────────────────┼────────────────────┬─────────────────┐
         │                  │                     │                    │                 │
  SWITCH UNIVERSAL   SWITCH CARE BPO          SWITCHGPT          SWITCHLIST       SWITCHWEALTH
       CORE             UNIVERSAL             UNIVERSAL          UNIVERSAL         UNIVERSAL
  (Connectivity,     (BPO Services,        (Multi-Model AI      (Non-Custodial    (FSP Directory,
   Auth & AS329000)   Live Chat & QA)       Token Gateway)        Marketplace)     Referrals & FX)
         │                                                             │                 │
         └──────────────────────────┬──────────────────────────────────┴─────────────────┘
                                    │
                       SWITCH VOYAGE & INSURE              SWITCH RESEARCH
                              UNIVERSAL                       UNIVERSAL
                        (195-Country Passes &            (LiFi Mesh & Quantum
                         Insurance Referrals)               Security Lab)
```

### Detailed Operating Entity Profiles:

1. **Switch Universal Core**:
   - Customer identity and authentication with salted `scrypt` password hashing.
   - Multi-factor authentication (MFA TOTP) and secure account recovery.
   - Autonomous System ASN `AS329000` with 10Gbps symmetrical direct peering.
   - Multi-tier provider directory, KYC/KYB onboarding, and CRM lead pipeline.
2. **Switch Care Universal / Switch Care BPO**:
   - Enterprise BPO client acquisition, tiered SLA packages, and contract approval gates.
   - Real-time live chat and WebRTC voice integration architecture with AI agent suggestions.
   - Knowledge base publishing and search (`/api/v1/bpo/knowledge-base`).
   - Supervisor escalation, ticket SLA queues, and agent coaching reviews.
   - Telephony adapters configured with explicit `BLOCKED_CREDENTIALS_REQUIRED` status until live SIP trunk credentials are provided.
3. **SwitchGPT**:
   - Tenant-isolated multi-model AI gateway supporting Gemini, Claude, and OpenAI.
   - Verified live provider connectivity testing (`POST /api/v1/switchgpt/providers/test`).
   - Atomic quota reservation prior to inference (`reserveAiQuota`).
   - Mandatory AI response disclosure flags (`isAiGenerated: true`).
   - Tenant billing period closure and invoicing (`INV-AI-*`).
4. **SwitchList Universal**:
   - Verified merchant registration and KYB business verification.
   - Structured product category taxonomy and customer dispute mediation tracking.
   - Non-custodial order intents and HMAC SHA-256 webhook signature verification.
5. **SwitchWealth Universal**:
   - Directory of authorized Financial Services Providers (FSPs) with verified licence numbers.
   - Indicative FX rate comparison architecture strictly labeled `ESTIMATE`.
   - Affirmative consent referral tracking and non-custodial disclosures.
6. **SwitchVoyage & Insure Universal**:
   - Global 195-country travel pass directory and multi-IMSI eSIM connectivity.
   - Authorized insurance broker referral directory with affirmative consent verification.
7. **Switch Research Universal**:
   - R&D project register covering LiFi optical wireless mesh and post-quantum cryptographic security.
   - Prototype deliverable registers and private research workspaces.

---

## 3. Database Architecture & Migrations

All versioned migrations reside in `server/src/db/migrations/`:
- `001_phase2_core_schema.sql`: Core baseline tables (tenants, users, audit logs, providers, offers, customer enquiries, partners, commissions).
- `002_group_commercial_activation_schema.sql`: 26 tables for commercial activation (BPO clients, packages, contracts, agents, tickets, QA, AI plans, usage, group CRM accounts, opportunities, merchants, order intents, referral events, financial summaries, research deliverables).
- `003_v1_1_live_integration.sql`: 14 tables for v1.1.0 live integration (auth users, sessions, password resets, customer profiles, provider health checks, knowledge base, chat sessions, coaching records, switchlist categories, disputes, wealth catalog, voyage catalog, reconciliation ledgers, variance reports).

---

## 4. API Endpoints Catalog & OpenAPI Documentation

Interactive Swagger UI documentation is available at `http://localhost:8080/documentation` and OpenAPI 3.0 specification at `http://localhost:8080/documentation/json`.

### Authentication & Identity (`/api/v1/auth`)
- `POST /api/v1/auth/register` — Public customer registration.
- `POST /api/v1/auth/login` — Authentication with lockout protection.
- `POST /api/v1/auth/mfa/verify` — Validate MFA TOTP code.
- `POST /api/v1/auth/mfa/setup` — Provision MFA secret key.
- `POST /api/v1/auth/password-reset/request` — Issue password reset token.
- `POST /api/v1/auth/password-reset/confirm` — Set new password.
- `GET /api/v1/auth/me` — Current authenticated session and customer profile.
- `PATCH /api/v1/auth/me` — Update customer communication preferences.
- `POST /api/v1/auth/logout` — Revoke session token.
- `POST /api/v1/auth/admin/register` — Privileged operator/admin provisioning (SUPER_ADMIN only).

### Switch Care BPO (`/api/v1/bpo`)
- `GET /api/v1/bpo/clients` — Query BPO clients.
- `POST /api/v1/bpo/clients` — Onboard client lead.
- `GET & POST /api/v1/bpo/packages` — Service SLA packages.
- `GET & POST /api/v1/bpo/contracts` — Contract lifecycle.
- `PATCH /api/v1/bpo/contracts/:id/approve` — Human approval gate.
- `GET & POST /api/v1/bpo/knowledge-base` — Knowledge base article search & publishing.
- `POST /api/v1/bpo/chat/sessions` — Initiate chat session with WebRTC ID.
- `POST /api/v1/bpo/chat/sessions/:id/messages` — Post message with AI suggestion assistance.
- `PATCH /api/v1/bpo/chat/sessions/:id/escalate` — Escalate to Tier 2 supervisor.
- `PATCH /api/v1/bpo/chat/sessions/:id/close` — Close session and generate AI summary.
- `GET & POST /api/v1/bpo/coaching-records` — Supervisor agent coaching reviews.
- `GET /api/v1/bpo/adapters` — Telephony adapter status (`BLOCKED_CREDENTIALS_REQUIRED`).

### SwitchGPT (`/api/v1/switchgpt`)
- `POST /api/v1/switchgpt/gateway/chat` — AI inference with quota reservation, token metering, and AI disclosure.
- `GET /api/v1/switchgpt/providers/health` — Live provider connectivity status.
- `POST /api/v1/switchgpt/providers/test` — Test live authenticated provider request.
- `GET /api/v1/switchgpt/usage` — Usage events log.
- `POST /api/v1/switchgpt/billing-periods/close` — Generate tenant billing invoice.

### SwitchList (`/api/v1/switchlist`)
- `GET & POST /api/v1/switchlist/categories` — Product taxonomy.
- `GET & POST /api/v1/switchlist/merchants` — Merchant onboarding.
- `POST /api/v1/switchlist/order-intents` — Non-custodial order intents.
- `POST /api/v1/switchlist/payments/webhook` — HMAC SHA-256 signed payment webhook.
- `GET, POST & PATCH /api/v1/switchlist/disputes` — Dispute filing and resolution.

### SwitchWealth & SwitchVoyage (`/api/v1/wealth`, `/api/v1/voyage`)
- `GET & POST /api/v1/wealth/catalog` — Authorized FSP service directory.
- `GET /api/v1/wealth/fx-rates` — Indicative FX rates (`ESTIMATE`).
- `POST /api/v1/wealth/referrals` — Affirmative consent FSP referral.
- `GET & POST /api/v1/voyage/catalog` — Travel eSIM & protection packages.
- `GET /api/v1/voyage/coverage-countries` — 195-country directory (AS329000).
- `POST /api/v1/voyage/referrals` — Affirmative consent insurance broker referral.

### Group Financial Operations (`/api/v1/commercial`, `/api/v1/group`)
- `POST /api/v1/orders/checkout` — Worldwide checkout with HTTP 402 Payment Required gate.
- `GET & POST /api/v1/commercial/ledgers` — Double-entry reconciled ledgers.
- `GET & POST /api/v1/commercial/variance-reports` — Financial variance reports (ACTUAL vs PROJECTION).

---

## 5. Development, CI/CD & Automated Testing

```bash
# 1. Install dependencies (clean lockfile install, matching CI)
npm --prefix ./server ci

# 2. Compile TypeScript
npm --prefix ./server run build

# 3. Execute all 84 backend automated tests across 4 suites
npm --prefix ./server test

# 4. Execute Android unit & Robolectric tests (43 tests across 8 suites, JDK 21)
./gradlew :app:testDebugUnitTest --no-daemon --stacktrace --console=plain
```

**CI/CD Workflow (`.github/workflows/ci-cd.yml`)**:
- Runs on pushes to `main` and `release/v1.1.0`, and pull requests targeting `main`.
- Uses Node.js 22 (`server/package-lock.json` cache), Java 21 (Temurin), `android-actions/setup-android@v3` with `platforms;android-36.1` & `build-tools;36.0.0`, and Gradle caching (`gradle/actions/setup-gradle@v4`).
- Deploys the backend container to AWS ECS (`af-south-1`) on pushes to `main` after `test-and-verify` succeeds.

---

## 6. Production Deployment (AWS af-south-1 & Cloudflare Static Assets)

```bash
# Local or Staging Docker deployment
docker compose -f server/docker-compose.yml up -d

# Production Terraform Infrastructure Deployment
cd infra/terraform
terraform init
terraform plan -out=tfplan
terraform apply tfplan
```

Static portal, brand film MP4 (`CONCEPTUAL PREVIEW`), and Illuminated-Connect v5/v6 blueprint artifacts are configured for Cloudflare Workers/Pages static assets via `wrangler.jsonc` (`assets.directory = "./public"`, `not_found_handling = "single-page-application"`, with `public/.assetsignore` and `public/_headers`).

---

**© 2026 Switch Universal Connect Integrated (Pty) Ltd. All rights reserved.**
