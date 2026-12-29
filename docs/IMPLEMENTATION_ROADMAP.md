# SWITCH UNIVERSAL GROUP — IMPLEMENTATION ROADMAP

**Official Attribution:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Governance:** Commercial activation occurs stage-by-stage only after credentials, legal agreements, regulatory approvals, and verification checks pass.

---

## Phase-by-Phase Execution Matrix

| Phase | Scope | Repo Status | Commercial Gate |
|---|---|---|---|
| **Phase 0 — Audit** | Repository discovery, architecture inventory, baseline builds & tests, 6 `/docs/*.md` baselines | **COMPLETED (In Repo)** | Internal sign-off complete |
| **Phase 1 — Core Foundation** | 10-role RBAC, organisations, 9 subsidiaries, Migration 011 UUID schema, Fastify `/api/v1` gateway | **IMPLEMENTED (In-Memory + SQL DDL)** | Provision RDS PostgreSQL 17 + Redis 7 in `af-south-1` |
| **Phase 2 — Switch Core** | Customer/provider directories, lifecycle statuses (`PROSPECT`→`LIVE_VERIFIED`), offers, referrals, HTTP 402 gate | **IMPLEMENTED** | Execute signed ISP/FNO contracts & live coverage APIs |
| **Phase 3 — Group Control Centre** | `control-centre.html`, `/api/v1/group/control-centre/summary`, audit logs, feature flags, subsidiary isolation | **IMPLEMENTED** | Configure SSO/MFA enforcement in production IdP |
| **Phase 4 — Switch GPT & RAG** | Gemini server adapter, `knowledge_*` pgvector schema, subsidiary-scoped RAG citations | **IMPLEMENTED (Lexical Fallback)** | Inject server-side `GEMINI_API_KEY` + enable `pgvector` extension |
| **Phase 5 — Universal Actions** | 17 typed actions, FunctionGemma interpreter, validation, human approval, idempotency, DRY_RUN_ONLY | **IMPLEMENTED** | Wire native Android hardware/OS intents after runtime permission flow |
| **Phase 6 — AETHER-NeT & Illuminated** | Network topology, diagnostics specs, 17 paid B2B/BPO SKUs, POF-1 RF link planner | **IMPLEMENTED (Blueprint/Simulated)** | Local regulatory type approval (ICASA/FCC/Ofcom/ETSI) & real telemetry feeds |
| **Phase 7 — Switch Care BPO** | Agent CRM, SLA tickets, live chat/WebRTC adapter, QA, knowledge base | **IMPLEMENTED (SIP Gated)** | Provision Asterisk/SIP trunk credentials (`TELEPHONY_SIP_*`) |
| **Phase 8 — SwitchList** | Non-custodial marketplace, KYB merchants, categories, order intents, disputes | **IMPLEMENTED** | Connect authorised payment aggregator & webhook HMAC secret |
| **Phase 9 — SwitchWealth** | Financial education, FSP directory, consent-gated referrals | **IMPLEMENTED (Referral-Only)** | Legal sign-off on partner FSP mandates |
| **Phase 10 — SwitchVoyage & Insure** | 195-country roaming directory, travel/broker enquiry workflows | **IMPLEMENTED (Enquiry-Only)** | Authorised travel/insurance partner APIs |
| **Phase 11 — Switch Research** | R&D projects, confidential IP register, deliverables | **IMPLEMENTED** | Provision encrypted S3 bucket for research artefacts |
| **Phase 12 — Media Intelligence** | Real indexed 2:49 narrated showcase (17 chapters) + 105s brand film, segment search, rights & retention metadata | **IMPLEMENTED (Bundled Films)** | Provision S3 + Redis + FFmpeg worker for raw user uploads |
| **Phase 13 — Internationalisation** | Priority launch config (`ZA`, `US`, `GB`, `AU`, `CA`) + roadmap toward `195+` countries / `45` currencies | **CONFIGURED (Targets)** | Verify local tax, licensing, providers & support per country |
| **Phase 14 — Hardening & Launch** | Security headers, rate limiting, audit logs, CI/CD, Terraform `af-south-1`, load/DR drills | **PARTIAL (Config Ready)** | Explicit budget approval to deploy AWS prod + external penetration test |

---

## Release Promotion Criteria (Before Commercial Go-Live)

1. Verified PostgreSQL 17 database connected (`DATABASE_URL`) and migrations `001`–`011` applied cleanly with automated backup/restore drill passed.
2. Live payment aggregator verified in sandbox + production with HMAC SHA-256 webhook replay protection.
3. No `ACTUAL` revenue entry permitted without reconciled settlement reference and supporting provider evidence.
4. All automated financial/external workflows locked to `DRY_RUN_ONLY` until named human approver flips verified feature flag.
5. External third-party security audit / penetration test completed against staging environment.

---

© 2026 Switch Universal Connect Integrated (Pty) Ltd
