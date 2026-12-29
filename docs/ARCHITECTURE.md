# SWITCH UNIVERSAL GROUP — SYSTEM ARCHITECTURE

**Official Attribution:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Planned Primary Cloud Region:** AWS Africa (Cape Town) `af-south-1`  
**Architecture Style:** Modular Multi-Tenant Monolith API + Independent Subsidiary Storefronts + Offline-Aware Native Android App

---

## 1. High-Level Topology

```
  ┌─────────────────────────────────────────────────────────────────────┐
  │                         CLIENT INTERFACES                           │
  │  Android (Kotlin / Compose / M3)   │   18 Responsive Web Portals    │
  │  com.aistudio.switchuniversal.ops  │   (Zero innerHTML, CSP-safe)   │
  │  Room + Firebase AI Logic/AppCheck │   Separate Phase 1 Storefronts │
  └──────────────────┬─────────────────┴────────────────┬───────────────┘
                     │ HTTPS (Bearer / X-API-KEY)       │ HTTPS
                     ▼                                  ▼
  ┌─────────────────────────────────────────────────────────────────────┐
  │               FASTIFY 5 API GATEWAY (/api/v1/*)                     │
  │  Security Headers • Sliding-Window Rate Limit • OpenAPI / Swagger   │
  │  10-Role Enterprise RBAC • Tenant & Subsidiary Isolation • Audit    │
  └──────────────────┬─────────────────┬────────────────┬───────────────┘
                     │                 │                │
         ┌───────────▼──────┐  ┌───────▼────────┐  ┌────▼─────────────┐
         │  DOMAIN MODULES  │  │  AI & ACTIONS  │  │ MEDIA & COMMS    │
         │  9 Independent   │  │  Universal     │  │ Media Intell.    │
         │  Subsidiaries    │  │  Actions (17)  │  │ Showcase 2:49 HD │
         │  Provider Gate   │  │  RAG Engine    │  │ Brand Film 105s  │
         │  HTTP 402 Escrow │  │  Decision Lab  │  │ FFmpeg Worker    │
         │  DRY_RUN_ONLY    │  │  FunctionGemma │  │ (Pending S3)     │
         └───────────┬──────┘  └───────┬────────┘  └────┬─────────────┘
                     │                 │                │
                     ▼                 ▼                ▼
  ┌─────────────────────────────────────────────────────────────────────┐
  │                     DATA & INFRASTRUCTURE LAYER                     │
  │  PostgreSQL 17 + pgvector (Migrations 001–011, UUIDs, FK, RLS-ready)│
  │  Redis 7 (Queues, Rate-Limit, Session Cache — Planned ElastiCache)  │
  │  Encrypted Object Storage (Planned S3 af-south-1)                   │
  │  Dev/Test Fallback: server/src/db/inMemoryStore.ts                  │
  └─────────────────────────────────────────────────────────────────────┘
```

---

## 2. Independent Technology Layers

### 2.1 Android (`app/`)
- **Language / UI:** Kotlin, Jetpack Compose, Material Design 3 (M3).
- **Application ID:** `com.aistudio.switchuniversal.ops` (preserved).
- **Local Storage:** Room DB for offline-aware state caching.
- **Identity & AI:** Firebase Auth + Credential Manager (Google Sign-In), Firebase App Check, Firebase AI Logic (Gemini without embedded client API keys).
- **On-Device Edge Adapter:** `EdgeGalleryEngine.kt` & `UniversalActionsEngine.kt` (typed action validation, RBAC gating, approval flow, honest `WEIGHTS_NOT_BUNDLED` / hardware capability checks).

### 2.2 Backend (`server/`)
- **Runtime:** Node.js ESM + TypeScript + Fastify 5.12.8.
- **API Versioning:** All routes strictly under `/api/v1/*`. OpenAPI 3.0 served at `/documentation`.
- **Route Modularity:** Domain-isolated route plugins covering Auth, Providers, CRM, Partners, Commercial, Orders, BPO, SwitchGPT, SwitchList, Wealth, Voyage, Research, AETHER-NeT SUPER, Sovereign V6, V46/V47/V48/V60, POF-1, Global CRM 50-Bot, Revenue Accelerator, Edge Gallery, **Universal Actions** (`/api/v1/actions/*`), and **Enterprise Foundation** (`/api/v1/organisations`, `/subsidiaries`, `/roles`, `/permissions`, `/intelligence/*`, `/media/*`, `/automation/*`, `/international/*`).

### 2.3 Database (`server/src/db/migrations/`)
- Migrations `001`–`010`: Legacy Phase 2, Group Commercial, v1.1 Live Integration, AETHER-NeT, V48 Sovereign Double-Entry Ledger, Funding Command Centre, POF-1 Fabric.
- Migration `011_enterprise_blueprint_foundation.sql`:
  - UUID primary keys, explicit `organisation_id` + `subsidiary_code` ownership, soft deletion (`deleted_at`), `created_at` / `updated_at`.
  - 10 enterprise roles + granular permissions (`role_permissions`, `user_roles`).
  - Strict provider lifecycle constraint (`PROSPECT`, `CONTACTED`, `ONBOARDING`, `CONTRACTED`, `INTEGRATION_PENDING`, `LIVE_VERIFIED`, `SUSPENDED`).
  - `pgvector` knowledge RAG schema (`knowledge_documents`, `knowledge_chunks`, `knowledge_embeddings`, `knowledge_access_rules`, `knowledge_search_logs`).
  - Switch Universal Actions (`action_registry`, `action_executions`, `action_approvals`).
  - Automation engine (`automation_tasks`, `automation_runs`) defaulting sensitive external operations to `DRY_RUN_ONLY`.
  - Media Intelligence (`media_assets`, `media_segments`).
  - International config (`country_settings`, `currency_settings`, `feature_flags`, `integration_registry`).

### 2.4 Web Storefronts (`public/`)
- Preserved separate storefront identities:
  - `index.html` (`SWITCH_CORE`)
  - `illuminated-connect.html` (`ILLUMINATED_CONNECT`)
  - `aether-net.html` (`AETHER_NET_SUPER`)
  - `matrix-gpt.html` (`MATRIX_GPT` / `SWITCH_GPT`)
  - `control-centre.html` (Group Control Centre — RBAC, Actions, RAG, Media, Automation)
  - Supporting operational consoles (`crm-global-leads.html`, `edge-gallery.html`, `videos.html`, `pof1-fabric.html`, `worldwide-isp.html`, `revenue-streams-36.html`, `omni-supply-command.html`, `funding.html`, `v47-sovereign.html`, `v48-sovereign-os.html`, `cinema-v46.html`, `bots-command.html`, `lead-bots.html`).
- Strictly zero `innerHTML` across all HTML files to eliminate DOM XSS sinks.

---

## 3. Non-Custodial & Metric Separation Architecture

- **Non-Custodial Boundary:** Switch Universal does not hold, store, or control customer funds or utility float. Payment initiation routes through authorised payment aggregators (HTTP 402 `ESCROW_HOLD` verification gate prior to provisioning).
- **Metric Separation:** Every API and database record enforces strict classification: `ACTUAL`, `ESTIMATE`, or `PROJECTION`. Only verified provider settlement events with supporting evidence count as `ACTUAL`.

---

© 2026 Switch Universal Connect Integrated (Pty) Ltd
