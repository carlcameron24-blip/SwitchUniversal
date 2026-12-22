# Switch Universal Group — Central API & Microservices Platform

**Version 1.1.0 — Live Integration & Deployment**  
**Company:** Switch Universal Connect Integrated (Pty) Ltd  
**Public Brand:** Switch Universal Group  
**Copyright:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Headquarters:** Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (`af-south-1`)  
**Deployment Region:** AWS Africa (Cape Town) `af-south-1`

---

## 1. Governance & Strict Boundaries

1. **Corporate Attribution**: All group technology, APIs, schemas, and assets are solely attributed to **© 2026 Switch Universal Connect Integrated (Pty) Ltd**.
2. **The Five Official O's**:
   - (1) OWN OUR TECHNOLOGY
   - (2) OWN OUR CUSTOMERS' EXPERIENCE
   - (3) OWN OUR PARTNERSHIP NETWORK
   - (4) OWN OUR REVENUE OPPORTUNITIES
   - (5) OWN OUR INDEPENDENCE
3. **Data Integrity & Metric Labelling**:
   - Every financial metric is strictly categorized as `ACTUAL`, `ESTIMATE`, or `PROJECTION`.
   - Current live revenue figures are strictly labelled as `ACTUAL (R0.00 posted live until first cleared customer receipts)`.
4. **Strict Non-Custodial Safeguards**:
   - Non-custodial marketplace (SwitchList), non-custodial FSP directory (SwitchWealth), non-custodial travel insurance referrals (SwitchVoyage). Zero customer funds custody.
5. **HTTP 402 Gate**:
   - Paid telecommunications and hardware provisioning enforce server-side payment verification prior to resource allocation.

---

## 2. API Endpoints & OpenAPI 3.0 Documentation

Full interactive OpenAPI 3.0 documentation is served at `/documentation` (Swagger UI) and `/documentation/json`.

- `/api/v1/auth/*`: Registration, Login with lockout, MFA TOTP, Password Reset, Me, Logout, Admin Onboarding.
- `/api/v1/bpo/*`: Clients, Packages, Contracts, Agents, Tickets, QA, Knowledge Base, Live Chat & WebRTC, Coaching.
- `/api/v1/switchgpt/*`: Multi-Model Gateway, Quota Reservation, Provider Health Checks, Live Testing, Billing Periods.
- `/api/v1/switchlist/*`: Merchants, Categories, Order Intents, Signed HMAC Webhooks, Disputes.
- `/api/v1/wealth/*`: FSP Catalog, Affirmative Consent Referrals, Indicative FX Benchmark Rates.
- `/api/v1/voyage/*`: 195-Country Directory, Travel Packages, Insurance Broker Referrals.
- `/api/v1/commercial/*`: Commissions, Reconciled Double-Entry Ledgers, Variance Reports.
- `/api/v1/orders/*`: Worldwide Online Purchases with HTTP 402 Payment Required Gate.

---

## 3. Automated Test Execution

```bash
# 1. Install dependencies
npm --prefix ./server ci

# 2. Compile TypeScript
npm --prefix ./server run build

# 3. Execute all 84 automated tests across 4 suites
npm --prefix ./server test
```

All 84 tests across 4 suites pass with 0 failures (`aether_net_super.test.js`: 17, `api.test.js`: 20, `group_commercial.test.js`: 23, `v1_1_live_integration.test.js`: 24).

---

## 4. Production Deployment (AWS af-south-1)

```bash
# Production Docker stack (Fastify API + PostgreSQL 17 + Redis 7)
docker compose -f server/docker-compose.yml up -d
```
