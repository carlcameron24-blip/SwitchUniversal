-- =============================================================================
-- SWITCH UNIVERSAL GROUP — MIGRATION 011: ENTERPRISE BLUEPRINT FOUNDATION
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
--
-- Scope (Parts 4, 5, 6, 7, 8, 9, 10, 11, 12, 16):
--   1. Organisations & 9 independent Subsidiaries (separate Phase 1 storefronts)
--   2. 10 Enterprise RBAC roles, granular permissions, role_permissions, user_roles
--   3. Provider lifecycle enforcement (PROSPECT..LIVE_VERIFIED..SUSPENDED)
--   4. Universal AI Knowledge Engine (RAG + pgvector schema, access rules, search logs)
--   5. Switch Universal Actions (registry, approvals, executions, idempotency)
--   6. Automation & Autopilot (DRY_RUN_ONLY default, kill switches, run history)
--   7. Media Intelligence (assets, time-aligned segments, rights, retention)
--   8. Commercial non-custodial billing (invoices, payments, settlements, webhooks)
--   9. International config (country_settings, currency_settings, feature_flags)
--
-- Prerequisite extensions (PostgreSQL 17):
--   CREATE EXTENSION IF NOT EXISTS pgcrypto;
--   CREATE EXTENSION IF NOT EXISTS vector; -- Enable on RDS PostgreSQL 17 with pgvector
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. ORGANISATIONS & INDEPENDENT SUBSIDIARIES
CREATE TABLE IF NOT EXISTS organisations (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  org_code          TEXT NOT NULL UNIQUE,
  legal_name        TEXT NOT NULL,
  public_brand      TEXT NOT NULL,
  hq_country_code   CHAR(2) NOT NULL DEFAULT 'ZA',
  primary_region    TEXT NOT NULL DEFAULT 'af-south-1',
  is_active         BOOLEAN NOT NULL DEFAULT TRUE,
  created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at        TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS subsidiaries (
  id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id      UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code      TEXT NOT NULL UNIQUE CHECK (subsidiary_code IN (
                         'SWITCH_CORE', 'SWITCH_CARE_BPO', 'SWITCH_GPT', 'SWITCH_LIST',
                         'SWITCH_WEALTH', 'SWITCH_VOYAGE_INSURE', 'SWITCH_RESEARCH',
                         'AETHER_NET_SUPER', 'ILLUMINATED_CONNECT'
                       )),
  display_name         TEXT NOT NULL,
  storefront_path      TEXT NOT NULL,
  storefront_isolated  BOOLEAN NOT NULL DEFAULT TRUE,
  db_isolation_mode    TEXT NOT NULL DEFAULT 'LOGICAL_SUBSIDIARY_SCOPED',
  regulatory_status    TEXT NOT NULL DEFAULT 'PRE_LAUNCH_BLUEPRINT',
  commercial_status    TEXT NOT NULL CHECK (commercial_status IN (
                         'CONCEPTUAL', 'DEVELOPMENT', 'TESTED_INTERNAL', 'PILOT_GATED', 'LIVE_VERIFIED'
                       )) DEFAULT 'TESTED_INTERNAL',
  non_custodial        BOOLEAN NOT NULL DEFAULT TRUE,
  created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at           TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_subsidiaries_org ON subsidiaries(organisation_id);

-- 2. ENTERPRISE RBAC (10 ROLES + GRANULAR PERMISSIONS)
CREATE TABLE IF NOT EXISTS roles (
  id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  role_code    TEXT NOT NULL UNIQUE CHECK (role_code IN (
                 'GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN',
                 'OPERATIONS_MANAGER', 'FINANCE_MANAGER', 'SUPPORT_AGENT',
                 'PARTNER_ADMIN', 'PROVIDER_USER', 'CUSTOMER', 'READ_ONLY_AUDITOR'
               )),
  description  TEXT NOT NULL,
  is_system    BOOLEAN NOT NULL DEFAULT TRUE,
  created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS permissions (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  permission_code  TEXT NOT NULL UNIQUE,
  domain           TEXT NOT NULL,
  description      TEXT NOT NULL,
  created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS role_permissions (
  role_id        UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
  permission_id  UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
  granted_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE IF NOT EXISTS user_roles (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id  UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code  TEXT REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  user_id          UUID NOT NULL,
  role_id          UUID NOT NULL REFERENCES roles(id) ON DELETE RESTRICT,
  granted_by       UUID,
  granted_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  revoked_at       TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_user_roles_lookup ON user_roles(user_id, organisation_id, subsidiary_code)
  WHERE revoked_at IS NULL;

-- 3. PROVIDER LIFECYCLE REGISTRY (STRICT STATUS SEPARATION)
CREATE TABLE IF NOT EXISTS provider_lifecycle_registry (
  id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id        UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code        TEXT NOT NULL REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  provider_name          TEXT NOT NULL,
  country_code           CHAR(2) NOT NULL,
  lifecycle_status       TEXT NOT NULL CHECK (lifecycle_status IN (
                           'PROSPECT', 'CONTACTED', 'ONBOARDING', 'CONTRACTED',
                           'INTEGRATION_PENDING', 'LIVE_VERIFIED', 'SUSPENDED'
                         )) DEFAULT 'PROSPECT',
  verification_evidence  TEXT,
  CHECK (lifecycle_status <> 'LIVE_VERIFIED' OR (verification_evidence IS NOT NULL AND LENGTH(TRIM(verification_evidence)) > 0)),
  api_endpoint_https     TEXT CHECK (api_endpoint_https IS NULL OR api_endpoint_https LIKE 'https://%'),
  created_at             TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at             TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at             TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_provider_lifecycle_status ON provider_lifecycle_registry(subsidiary_code, lifecycle_status);

-- 4. UNIVERSAL AI KNOWLEDGE ENGINE (RAG + PGVECTOR)
CREATE TABLE IF NOT EXISTS knowledge_documents (
  id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id    UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code    TEXT NOT NULL REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  title              TEXT NOT NULL,
  source_type        TEXT NOT NULL CHECK (source_type IN ('PDF', 'DOCX', 'XLSX', 'CSV', 'TXT', 'MEDIA_METADATA', 'PROCEDURE', 'MANUAL', 'PROVIDER_DOC')),
  classification     TEXT NOT NULL CHECK (classification IN ('PUBLIC', 'INTERNAL', 'CONFIDENTIAL', 'RESTRICTED_IP')) DEFAULT 'INTERNAL',
  storage_uri        TEXT,
  sha256_checksum    CHAR(64),
  retention_until    TIMESTAMPTZ,
  created_by         UUID,
  created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at         TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS knowledge_chunks (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  document_id    UUID NOT NULL REFERENCES knowledge_documents(id) ON DELETE CASCADE,
  chunk_index    INTEGER NOT NULL CHECK (chunk_index >= 0),
  content_text   TEXT NOT NULL,
  token_count    INTEGER NOT NULL DEFAULT 0 CHECK (token_count >= 0),
  metadata_json  JSONB NOT NULL DEFAULT '{}'::jsonb,
  created_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (document_id, chunk_index)
);

-- NOTE: Stores JSONB fallback array so migration executes cleanly even before pgvector is enabled.
-- When pgvector is enabled on AWS RDS PostgreSQL 17, alter/add:
--   ALTER TABLE knowledge_embeddings ADD COLUMN embedding_vec vector(768);
--   CREATE INDEX idx_ke_vec ON knowledge_embeddings USING hnsw (embedding_vec vector_cosine_ops);
CREATE TABLE IF NOT EXISTS knowledge_embeddings (
  id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  chunk_id           UUID NOT NULL REFERENCES knowledge_chunks(id) ON DELETE CASCADE,
  model_id           TEXT NOT NULL,
  mrl_dimension      INTEGER NOT NULL CHECK (mrl_dimension IN (128, 256, 512, 768)) DEFAULT 256,
  engine_mode        TEXT NOT NULL CHECK (engine_mode IN ('NEURAL_EMBEDDING', 'LEXICAL_FALLBACK_NO_WEIGHTS')),
  embedding_json     JSONB NOT NULL,
  created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (chunk_id, model_id, mrl_dimension)
);

CREATE TABLE IF NOT EXISTS knowledge_access_rules (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  document_id      UUID NOT NULL REFERENCES knowledge_documents(id) ON DELETE CASCADE,
  role_code        TEXT NOT NULL REFERENCES roles(role_code) ON DELETE RESTRICT,
  subsidiary_code  TEXT REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  can_read         BOOLEAN NOT NULL DEFAULT TRUE,
  can_cite         BOOLEAN NOT NULL DEFAULT TRUE,
  created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS knowledge_search_logs (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id  UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code  TEXT,
  user_id          UUID,
  role_code        TEXT NOT NULL,
  query_sha256     CHAR(64) NOT NULL,
  results_count    INTEGER NOT NULL DEFAULT 0,
  engine_mode      TEXT NOT NULL,
  searched_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 5. SWITCH UNIVERSAL ACTIONS (REGISTRY, APPROVALS, EXECUTIONS)
CREATE TABLE IF NOT EXISTS action_registry (
  action_code            TEXT PRIMARY KEY,
  domain                 TEXT NOT NULL,
  description            TEXT NOT NULL,
  input_schema_json      JSONB NOT NULL DEFAULT '{}'::jsonb,
  required_roles_json    JSONB NOT NULL DEFAULT '[]'::jsonb,
  requires_approval      BOOLEAN NOT NULL DEFAULT FALSE,
  execution_target       TEXT NOT NULL CHECK (execution_target IN ('BACKEND_API', 'ANDROID_LOCAL_API', 'EXTERNAL_ADAPTER')),
  dry_run_only_default   BOOLEAN NOT NULL DEFAULT TRUE,
  is_enabled             BOOLEAN NOT NULL DEFAULT TRUE,
  created_at             TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS action_executions (
  id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id    UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code    TEXT REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  action_code        TEXT NOT NULL REFERENCES action_registry(action_code) ON DELETE RESTRICT,
  idempotency_key    TEXT NOT NULL UNIQUE,
  requested_by       TEXT NOT NULL,
  role_code          TEXT NOT NULL,
  payload_json       JSONB NOT NULL DEFAULT '{}'::jsonb,
  execution_mode     TEXT NOT NULL CHECK (execution_mode IN ('DRY_RUN_ONLY', 'LIVE_AUTHORIZED')) DEFAULT 'DRY_RUN_ONLY',
  status             TEXT NOT NULL CHECK (status IN (
                       'VALIDATED', 'AWAITING_APPROVAL', 'EXECUTED', 'DRY_RUN_COMPLETED',
                       'REJECTED_PERMISSION', 'BLOCKED_UNCONNECTED', 'CANCELLED', 'FAILED'
                     )),
  result_json        JSONB NOT NULL DEFAULT '{}'::jsonb,
  created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS action_approvals (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  execution_id   UUID NOT NULL REFERENCES action_executions(id) ON DELETE CASCADE,
  approver_id    TEXT NOT NULL,
  decision       TEXT NOT NULL CHECK (decision IN ('APPROVED', 'REJECTED')),
  notes          TEXT,
  decided_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. AUTOMATION & AUTOPILOT (DRY_RUN_ONLY DEFAULT + KILL SWITCH)
CREATE TABLE IF NOT EXISTS automation_tasks (
  id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id       UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code       TEXT REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  task_code             TEXT NOT NULL UNIQUE,
  owner_team            TEXT NOT NULL,
  trigger_spec          TEXT NOT NULL,
  required_permission   TEXT NOT NULL,
  approval_policy       TEXT NOT NULL CHECK (approval_policy IN ('HUMAN_REQUIRED', 'AUTO_READ_ONLY')),
  execution_mode        TEXT NOT NULL CHECK (execution_mode IN ('DRY_RUN_ONLY', 'LIVE_AUTHORIZED')) DEFAULT 'DRY_RUN_ONLY',
  max_retries           INTEGER NOT NULL DEFAULT 3 CHECK (max_retries BETWEEN 0 AND 10),
  timeout_seconds       INTEGER NOT NULL DEFAULT 60 CHECK (timeout_seconds BETWEEN 5 AND 3600),
  kill_switch_enabled   BOOLEAN NOT NULL DEFAULT FALSE,
  created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS automation_runs (
  id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  task_id        UUID NOT NULL REFERENCES automation_tasks(id) ON DELETE CASCADE,
  run_mode       TEXT NOT NULL CHECK (run_mode IN ('DRY_RUN_ONLY', 'LIVE_AUTHORIZED')) DEFAULT 'DRY_RUN_ONLY',
  status         TEXT NOT NULL CHECK (status IN ('QUEUED', 'RUNNING', 'SUCCEEDED', 'FAILED', 'KILLED')),
  summary_json   JSONB NOT NULL DEFAULT '{}'::jsonb,
  started_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  finished_at    TIMESTAMPTZ
);

-- 7. MEDIA INTELLIGENCE (ASSETS, SEGMENTS, RIGHTS, RETENTION)
CREATE TABLE IF NOT EXISTS media_assets (
  id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id     UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code     TEXT REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  asset_code          TEXT NOT NULL UNIQUE,
  title               TEXT NOT NULL,
  storage_uri         TEXT NOT NULL,
  mime_type           TEXT NOT NULL DEFAULT 'video/mp4',
  duration_seconds    NUMERIC(10, 3) NOT NULL CHECK (duration_seconds >= 0),
  resolution_label    TEXT NOT NULL DEFAULT '1280x720',
  rights_holder       TEXT NOT NULL DEFAULT '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
  retention_policy    TEXT NOT NULL DEFAULT 'RETAIN_ACTIVE_BRAND_ARCHIVE',
  pipeline_status     TEXT NOT NULL CHECK (pipeline_status IN ('INDEXED_LOCAL', 'PENDING_STORAGE_WORKER', 'PROCESSING', 'READY', 'FAILED')) DEFAULT 'INDEXED_LOCAL',
  created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at          TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS media_segments (
  id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  media_asset_id  UUID NOT NULL REFERENCES media_assets(id) ON DELETE CASCADE,
  segment_code    TEXT NOT NULL,
  chapter_label   TEXT NOT NULL,
  headline        TEXT NOT NULL,
  transcript_text TEXT,
  start_sec       NUMERIC(10, 3) NOT NULL CHECK (start_sec >= 0),
  end_sec         NUMERIC(10, 3) NOT NULL CHECK (end_sec > start_sec),
  tags_json       JSONB NOT NULL DEFAULT '[]'::jsonb,
  created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (media_asset_id, segment_code)
);

-- 8. COMMERCIAL NON-CUSTODIAL BILLING & WEBHOOK REPLAY DEFENSE
CREATE TABLE IF NOT EXISTS enterprise_invoices (
  id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id    UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code    TEXT NOT NULL REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  invoice_number     TEXT NOT NULL UNIQUE,
  currency_code      CHAR(3) NOT NULL DEFAULT 'ZAR',
  gross_amount       NUMERIC(14, 2) NOT NULL CHECK (gross_amount >= 0),
  fees_amount        NUMERIC(14, 2) NOT NULL DEFAULT 0 CHECK (fees_amount >= 0),
  tax_amount         NUMERIC(14, 2) NOT NULL DEFAULT 0 CHECK (tax_amount >= 0),
  net_amount         NUMERIC(14, 2) NOT NULL CHECK (net_amount >= 0),
  metric_type        TEXT NOT NULL CHECK (metric_type IN ('ACTUAL', 'ESTIMATE', 'PROJECTION')) DEFAULT 'ESTIMATE',
  status             TEXT NOT NULL CHECK (status IN ('DRAFT', 'ISSUED', 'PAID_UNRECONCILED', 'SETTLED', 'REFUNDED', 'DISPUTED', 'VOID')),
  created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  deleted_at         TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS enterprise_payments (
  id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  invoice_id           UUID NOT NULL REFERENCES enterprise_invoices(id) ON DELETE RESTRICT,
  provider_ref         TEXT NOT NULL UNIQUE,
  payment_mode         TEXT NOT NULL CHECK (payment_mode IN ('DRY_RUN_ONLY', 'LIVE_VERIFIED')) DEFAULT 'DRY_RUN_ONLY',
  currency_code        CHAR(3) NOT NULL DEFAULT 'ZAR',
  amount               NUMERIC(14, 2) NOT NULL CHECK (amount >= 0),
  non_custodial_rail   TEXT NOT NULL,
  status               TEXT NOT NULL CHECK (status IN ('INITIATED', 'CONFIRMED', 'FAILED', 'REFUNDED')),
  created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS enterprise_settlements (
  id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  payment_id           UUID NOT NULL REFERENCES enterprise_payments(id) ON DELETE RESTRICT,
  metric_type          TEXT NOT NULL CHECK (metric_type IN ('ACTUAL', 'ESTIMATE', 'PROJECTION')) DEFAULT 'ESTIMATE',
  evidence_reference   TEXT,
  CHECK (metric_type <> 'ACTUAL' OR (evidence_reference IS NOT NULL AND LENGTH(TRIM(evidence_reference)) > 0)),
  reconciled_by        TEXT,
  reconciled_at        TIMESTAMPTZ,
  created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS webhook_receipts (
  id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  provider_name     TEXT NOT NULL,
  event_id          TEXT NOT NULL,
  signature_valid   BOOLEAN NOT NULL DEFAULT FALSE,
  payload_sha256    CHAR(64) NOT NULL,
  received_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  UNIQUE (provider_name, event_id)
);

-- 9. SUPPORT, INTEGRATIONS, FEATURE FLAGS & INTERNATIONAL CONFIG
CREATE TABLE IF NOT EXISTS enterprise_support_tickets (
  id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  organisation_id  UUID NOT NULL REFERENCES organisations(id) ON DELETE RESTRICT,
  subsidiary_code  TEXT NOT NULL REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  ticket_ref       TEXT NOT NULL UNIQUE,
  subject          TEXT NOT NULL,
  priority         TEXT NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')) DEFAULT 'MEDIUM',
  status           TEXT NOT NULL CHECK (status IN ('OPEN', 'IN_PROGRESS', 'ESCALATED', 'RESOLVED', 'CLOSED')) DEFAULT 'OPEN',
  consent_logged   BOOLEAN NOT NULL DEFAULT FALSE,
  created_by       TEXT NOT NULL,
  created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS integration_registry (
  integration_code  TEXT PRIMARY KEY,
  subsidiary_code   TEXT REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  status            TEXT NOT NULL CHECK (status IN ('CONNECTED', 'CONFIGURED_NOT_LIVE', 'BLOCKED_CREDENTIALS_REQUIRED', 'DRY_RUN_ONLY', 'WEIGHTS_NOT_BUNDLED')),
  required_env_vars JSONB NOT NULL DEFAULT '[]'::jsonb,
  notes             TEXT NOT NULL DEFAULT '',
  updated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS country_settings (
  country_code           CHAR(2) PRIMARY KEY,
  country_name           TEXT NOT NULL,
  default_currency       CHAR(3) NOT NULL,
  primary_language       TEXT NOT NULL,
  timezone               TEXT NOT NULL,
  launch_tier            TEXT NOT NULL CHECK (launch_tier IN ('PRIORITY_FOCUS', 'ROADMAP_TARGET')),
  is_commercially_live   BOOLEAN NOT NULL DEFAULT FALSE,
  regulatory_notes       TEXT NOT NULL DEFAULT '',
  updated_at             TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS currency_settings (
  currency_code        CHAR(3) PRIMARY KEY,
  currency_name        TEXT NOT NULL,
  symbol               TEXT NOT NULL,
  minor_units          INTEGER NOT NULL DEFAULT 2,
  is_settlement_active BOOLEAN NOT NULL DEFAULT FALSE,
  updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS feature_flags (
  flag_key         TEXT PRIMARY KEY,
  subsidiary_code  TEXT REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  is_enabled       BOOLEAN NOT NULL DEFAULT FALSE,
  description      TEXT NOT NULL DEFAULT '',
  updated_by       TEXT NOT NULL DEFAULT 'system',
  updated_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Seed Root Organisation, 9 Official Subsidiaries & 10 Enterprise Roles (Idempotent)
INSERT INTO organisations (org_code, legal_name, public_brand, hq_country_code, primary_region)
VALUES ('SWITCH_UNIVERSAL_GROUP', 'Switch Universal Connect Integrated (Pty) Ltd', 'Switch Universal Group', 'ZA', 'af-south-1')
ON CONFLICT (org_code) DO NOTHING;

INSERT INTO subsidiaries (organisation_id, subsidiary_code, display_name, storefront_path, storefront_isolated, commercial_status)
SELECT o.id, s.code, s.name, s.path, TRUE, s.status
FROM organisations o
CROSS JOIN (VALUES
  ('SWITCH_CORE', 'Switch Universal Core', '/index.html', 'TESTED_INTERNAL'),
  ('SWITCH_CARE_BPO', 'Switch Care BPO', '/crm-global-leads.html', 'TESTED_INTERNAL'),
  ('SWITCH_GPT', 'Switch GPT / Matrix GPT', '/matrix-gpt.html', 'TESTED_INTERNAL'),
  ('SWITCH_LIST', 'SwitchList Universal', '/index.html#marketplace', 'TESTED_INTERNAL'),
  ('SWITCH_WEALTH', 'SwitchWealth Universal', '/funding.html', 'DEVELOPMENT'),
  ('SWITCH_VOYAGE_INSURE', 'SwitchVoyage & Insure Universal', '/worldwide-isp.html', 'DEVELOPMENT'),
  ('SWITCH_RESEARCH', 'Switch Research Universal', '/edge-gallery.html', 'TESTED_INTERNAL'),
  ('AETHER_NET_SUPER', 'AETHER-NeT SUPER', '/aether-net.html', 'TESTED_INTERNAL'),
  ('ILLUMINATED_CONNECT', 'Illuminated Connect', '/illuminated-connect.html', 'CONCEPTUAL')
) AS s(code, name, path, status)
WHERE o.org_code = 'SWITCH_UNIVERSAL_GROUP'
ON CONFLICT (subsidiary_code) DO NOTHING;

INSERT INTO roles (role_code, description) VALUES
  ('GROUP_SUPER_ADMIN', 'Full group governance and emergency approval override'),
  ('GROUP_ADMIN', 'Group-wide administration without audit deletion'),
  ('SUBSIDIARY_ADMIN', 'Scoped strictly to assigned subsidiary'),
  ('OPERATIONS_MANAGER', 'Network, BPO, incident and automation operations'),
  ('FINANCE_MANAGER', 'Invoices, reconciliation and DRY_RUN_ONLY payout staging'),
  ('SUPPORT_AGENT', 'Customer ticket handling and consented interactions'),
  ('PARTNER_ADMIN', 'Own partner referrals, agreements and statements'),
  ('PROVIDER_USER', 'Own provider profile, catalogue and verified leads'),
  ('CUSTOMER', 'Own account, consents, orders and support tickets'),
  ('READ_ONLY_AUDITOR', 'Read-only access to reports and audit logs')
ON CONFLICT (role_code) DO NOTHING;
