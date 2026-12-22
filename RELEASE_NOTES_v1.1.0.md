# SWITCH UNIVERSAL GROUP — RELEASE NOTES v1.1.0

**Release Tag:** `v1.1.0`  
**Release Name:** Live Integration & Multi-Company Commercial Deployment  
**Company:** Switch Universal Connect Integrated (Pty) Ltd  
**Public Brand:** Switch Universal Group  
**Copyright:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Headquarters:** Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (`af-south-1`)  
**Deployment Region:** AWS Africa (Cape Town) `af-south-1`

---

## 1. Overview & Major Milestones

Switch Universal Group CORE v1.1.0 represents the enterprise live integration and commercial deployment milestone for the group platform. Building upon the v0.7.0 architecture, v1.1.0 delivers production-grade customer authentication, MFA and session management, live AI gateway health checking, BPO real-time chat with WebRTC interfaces, non-custodial merchant dispute handling, Wealth & Voyage discovery catalogues, an HTTP 402 payment-clearance gate, and double-entry financial reconciliation ledgers.

---

## 2. Key Features Implemented by Subsidiary

### Switch Universal Core
- **Identity & Authentication Engine (`/api/v1/auth/*`)**: Secure customer registration, password hashing with cryptographic salt via `scrypt`, session management with sha256 token hashing, account lockout protection after 5 failed attempts (15-minute lock), and secure password reset tokens.
- **Multi-Factor Authentication (MFA)**: TOTP verification challenge and secret key provisioning.
- **Customer Profiles**: POPIA-compliant communication preferences and address management.
- **Privileged User Provisioning**: Separate RBAC-restricted administrator and operator onboarding.
- **HTTP 402 Payment-Clearance Gate**: Server-side verification requiring cleared funds before telecommunications circuit or hardware dispatch provisioning.

### SwitchGPT Enterprise AI Gateway
- **Multi-Provider Adapters**: Configurable support for Gemini, OpenAI, and Anthropic.
- **Real-Time Health Checks (`/api/v1/switchgpt/providers/health`)**: Verified live connectivity testing (`POST /api/v1/switchgpt/providers/test`). Providers are strictly prohibited from being marked operational unless authenticated live connectivity succeeds; absent API keys report `BLOCKED_CREDENTIALS_REQUIRED`.
- **Mandatory AI Disclosure**: All responses include explicit disclosures (`isAiGenerated: true`) and corporate parameter attributions.
- **Tenant Billing Periods (`/api/v1/switchgpt/billing-periods/close`)**: Invoicing generation and token consumption summaries labeled `ESTIMATE`.

### Switch Care Universal / Switch Care BPO
- **Live Chat & WebRTC Voice Architecture (`/api/v1/bpo/chat/*`)**: Real-time customer chat sessions with WebRTC session ID generation and AI suggestion assistance for human agents.
- **Supervisor Escalation**: One-click escalation of sensitive interactions to Tier 2 supervisors.
- **Knowledge Base (`/api/v1/bpo/knowledge-base`)**: Searchable article repository for SLA matrices, hitless failover SOPs, and compliance protocols.
- **Agent Coaching Records (`/api/v1/bpo/coaching-records`)**: Structured supervisor evaluation and scoring.
- **Telephony Adapters**: Adapter interface configured with clear `BLOCKED_CREDENTIALS_REQUIRED` status until live SIP trunk credentials are submitted.

### SwitchList Universal
- **Marketplace Categories (`/api/v1/switchlist/categories`)**: Structured hierarchies for Networking, SFP+ Optics, Micro-Solar, and Satellite gear.
- **Customer Disputes Management (`/api/v1/switchlist/disputes`)**: Dispute filing, investigation tracking, and merchant mediation.
- **Non-Custodial Architecture**: Direct buyer-seller settlement via signed payment webhooks with HMAC SHA-256 validation.

### SwitchWealth Universal
- **Financial Services Catalogue (`/api/v1/wealth/catalog`)**: Structured directory of authorized Financial Services Providers (FSPs) with verified licence numbers.
- **Indicative FX Comparison (`/api/v1/wealth/fx-rates`)**: Benchmark currency comparison strictly labeled `ESTIMATE`.
- **Consent-Based Referrals**: Gated behind affirmative customer consent with strict non-custodial disclosures.

### SwitchVoyage & Insure Universal
- **Global Roaming Directory (`/api/v1/voyage/coverage-countries`)**: 195-country carrier alliance directory under autonomous system `AS329000`.
- **Travel Protection Packages (`/api/v1/voyage/catalog`)**: eSIM roaming packages and travel insurance referral conduit.

### Switch Research Universal
- **Emerging Technology IP Register**: Deliverable milestone tracking for LiFi optical wireless and post-quantum network resilience.

### Group Financial Operations
- **Double-Entry Reconciliation Ledgers (`/api/v1/commercial/ledgers`)**: Cleared revenue, operational costs, and settled profit auditing.
- **Financial Variance Reports (`/api/v1/commercial/variance-reports`)**: Formal comparison between ACTUAL settled figures and forward PROJECTIONS.

---

## 3. Technology & Infrastructure Additions

1. **PostgreSQL 17 Migration (`003_v1_1_live_integration.sql`)**: 14 new enterprise tables for identity, MFA, sessions, health checks, chat transcripts, knowledge base, disputes, and financial ledgers.
2. **OpenAPI 3.0 / Swagger UI**: Built-in interactive documentation available at `/documentation` and JSON schema at `/documentation/json`.
3. **Redis 7 Alpine**: Distributed caching and session rate-limiting container added to `docker-compose.yml`.
4. **Terraform IaC (AWS af-south-1)**: Production-ready infrastructure code for VPC, ECS Fargate, RDS PostgreSQL 17, ElastiCache Redis 7, S3 Backups, and Secrets Manager.
5. **CI/CD Pipeline (`.github/workflows/ci-cd.yml`)**: Automated Node.js 22 backend build/test, Java 21 (Temurin) + Android SDK `platforms;android-36.1` / `build-tools;36.0.0` setup, Gradle caching (`gradle/actions/setup-gradle@v4`), executable `gradlew` safeguard with `--stacktrace`, Robolectric test execution, and AWS `af-south-1` ECS deployment on `main`.
6. **Cloudflare Static Assets (`wrangler.jsonc` & `public/`)**: Static portal deployment configuration with SPA fallback, `.assetsignore`, security headers (`_headers`), brand logo, 1:45 HD MP4 Brand Film (`CONCEPTUAL PREVIEW`), and Illuminated-Connect v5/v6 blueprint artifacts.
7. **Android Operations App Polish**: `drawable-nodpi` bitmap memory optimization, `48.dp` accessibility touch target enforcement, KTX `toUri()` updates, `AETHER-NeT SUPER` module, **Worldwide Lead Bots** launcher (POPIA/GDPR public portals only, pending-consent CRM import, n8n JSON export, live Gemini brief), 1:45 HD MP4 Brand Film player with storyboard TTS fallback and zero-permission MP4 export, and **Illuminated-Connect Final Blueprint** tab (Zero-R0 paid tiers with hardware kit deposits, 8 indicative currencies, 60 named AI specialists, tokenomics simulator, 3-year projection card, and downloadable blueprint files).

---

## 4. Verification & Testing

- **Backend Test Suites (`npm --prefix ./server test`)**: **84 / 84 tests passing across 4 suites** (`aether_net_super.test.js`: 17, `api.test.js`: 20, `group_commercial.test.js`: 23, `v1_1_live_integration.test.js`: 24).
- **Android Unit & Robolectric Tests (`./gradlew :app:testDebugUnitTest`)**: **47 / 47 tests passing across 9 suites** (`AetherAutopilotTest`: 7, `AetherNetSuperTest`: 6, `BrandFilmTest`: 3, `ExampleRobolectricTest`: 17, `ExampleUnitTest`: 1, `GlobalProspectsTest`: 2, `IlluminatedConnectTest`: 4, `LeadBotEngineTest`: 4, `MainActivityLaunchTest`: 3).
- **Total Automated Tests**: **131 / 131 passing (0 failures, 0 skipped)**.
- **Compilation**: Clean TypeScript build (`npm --prefix ./server run build`) and green Android Gradle unit-test build with zero lint errors.

**© 2026 Switch Universal Connect Integrated (Pty) Ltd. All rights reserved.**
