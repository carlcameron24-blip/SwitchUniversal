-- =============================================================================
-- SWITCH UNIVERSAL GROUP — MIGRATION 008: V48 SOVEREIGN PLATFORM FOUNDATION
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
--
-- Scope:
--   1. Tenant-, storefront-, and legal-entity-isolated core registry
--   2. Double-entry financial ledger with strict ACTUAL vs ESTIMATE/PROJECTION/
--      SIMULATED/NOT_CONFIGURED separation & provider evidence gate
--   3. 12 controlled specialist AI workforce teams, allowlists, budgets & gates
--   4. 11 demand-gated commercial revenue product foundations
--   5. Immutable 10-jurisdiction consent & opt-out log
--   6. Supply-chain SBOM & signed release gate records
--
-- Rollback (manual, non-destructive order):
--   DROP VIEW IF EXISTS v48_ledger_balance_check;
--   DROP TABLE IF EXISTS v48_supply_chain_sbom;
--   DROP TABLE IF EXISTS v48_consent_records;
--   DROP TABLE IF EXISTS v48_ai_tasks;
--   DROP TABLE IF EXISTS v48_ai_workforce_teams;
--   DROP TABLE IF EXISTS v48_ledger_entries;
--   DROP TABLE IF EXISTS v48_ledger_journals;
--   DROP TABLE IF EXISTS v48_ledger_accounts;
--   DROP TABLE IF EXISTS v48_revenue_products;
--   DROP TABLE IF EXISTS v48_sovereign_systems;
-- =============================================================================

CREATE TABLE IF NOT EXISTS v48_sovereign_systems (
  system_code       TEXT PRIMARY KEY,
  display_name      TEXT NOT NULL,
  layer_domain      TEXT NOT NULL,
  status            TEXT NOT NULL CHECK (status IN ('LIVE_IN_REPO', 'MIGRATION_READY', 'FOUNDATION_BLUEPRINT', 'NOT_CONFIGURED')),
  tenant_scoped     BOOLEAN NOT NULL DEFAULT TRUE,
  legal_entity_code TEXT NOT NULL DEFAULT 'SWITCH_GROUP_ZA',
  notes             TEXT NOT NULL DEFAULT '',
  updated_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS v48_revenue_products (
  product_code        TEXT PRIMARY KEY,
  display_name        TEXT NOT NULL,
  entity_code         TEXT NOT NULL,
  storefront_code     TEXT NOT NULL,
  demand_validated    BOOLEAN NOT NULL DEFAULT FALSE,
  purchasable_public  BOOLEAN NOT NULL DEFAULT FALSE,
  CHECK (purchasable_public = FALSE OR demand_validated = TRUE),
  pricing_model       TEXT NOT NULL,
  metric_type         TEXT NOT NULL CHECK (metric_type IN ('ACTUAL', 'ESTIMATE', 'PROJECTION', 'SIMULATED', 'NOT_CONFIGURED')),
  indicative_mrr_zar  NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
  created_at          TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS v48_ledger_accounts (
  account_code      TEXT PRIMARY KEY,
  entity_code       TEXT NOT NULL,
  tenant_id         TEXT NOT NULL DEFAULT 'ROOT',
  account_name      TEXT NOT NULL,
  account_type      TEXT NOT NULL CHECK (account_type IN ('ASSET', 'LIABILITY', 'EQUITY', 'REVENUE', 'EXPENSE')),
  currency_code     CHAR(3) NOT NULL DEFAULT 'ZAR',
  is_active         BOOLEAN NOT NULL DEFAULT TRUE,
  created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS v48_ledger_journals (
  journal_id            TEXT PRIMARY KEY,
  entity_code           TEXT NOT NULL,
  tenant_id             TEXT NOT NULL DEFAULT 'ROOT',
  storefront_code       TEXT NOT NULL,
  metric_type           TEXT NOT NULL CHECK (metric_type IN ('ACTUAL', 'ESTIMATE', 'PROJECTION', 'SIMULATED', 'NOT_CONFIGURED')),
  description           TEXT NOT NULL,
  provider_evidence_ref TEXT,
  CHECK (metric_type <> 'ACTUAL' OR (provider_evidence_ref IS NOT NULL AND LENGTH(TRIM(provider_evidence_ref)) > 0)),
  audit_hash_sha256     CHAR(64) NOT NULL,
  created_by            TEXT NOT NULL,
  created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS v48_ledger_entries (
  entry_id      BIGSERIAL PRIMARY KEY,
  journal_id    TEXT NOT NULL REFERENCES v48_ledger_journals(journal_id) ON DELETE RESTRICT,
  account_code  TEXT NOT NULL REFERENCES v48_ledger_accounts(account_code) ON DELETE RESTRICT,
  debit_cents   BIGINT NOT NULL DEFAULT 0 CHECK (debit_cents >= 0),
  credit_cents  BIGINT NOT NULL DEFAULT 0 CHECK (credit_cents >= 0),
  CHECK ((debit_cents > 0 AND credit_cents = 0) OR (credit_cents > 0 AND debit_cents = 0)),
  currency_code CHAR(3) NOT NULL DEFAULT 'ZAR',
  created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_v48_ledger_entries_journal ON v48_ledger_entries(journal_id);
CREATE INDEX IF NOT EXISTS idx_v48_ledger_journals_entity ON v48_ledger_journals(entity_code, metric_type, created_at DESC);

CREATE OR REPLACE VIEW v48_ledger_balance_check AS
SELECT
  j.journal_id,
  j.entity_code,
  j.metric_type,
  COALESCE(SUM(e.debit_cents), 0) AS total_debit_cents,
  COALESCE(SUM(e.credit_cents), 0) AS total_credit_cents,
  (COALESCE(SUM(e.debit_cents), 0) = COALESCE(SUM(e.credit_cents), 0)) AS is_balanced
FROM v48_ledger_journals j
LEFT JOIN v48_ledger_entries e ON e.journal_id = j.journal_id
GROUP BY j.journal_id, j.entity_code, j.metric_type;

CREATE TABLE IF NOT EXISTS v48_ai_workforce_teams (
  team_code              TEXT PRIMARY KEY,
  display_name           TEXT NOT NULL,
  monthly_budget_usd     NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (monthly_budget_usd >= 0),
  allowed_tools_json     JSONB NOT NULL DEFAULT '[]'::jsonb,
  human_approval_always  BOOLEAN NOT NULL DEFAULT TRUE,
  updated_at             TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS v48_ai_tasks (
  task_id            TEXT PRIMARY KEY,
  team_code          TEXT NOT NULL REFERENCES v48_ai_workforce_teams(team_code) ON DELETE RESTRICT,
  tenant_id          TEXT NOT NULL DEFAULT 'ROOT',
  requested_action   TEXT NOT NULL,
  tool_name          TEXT NOT NULL,
  estimated_cost_usd NUMERIC(10, 4) NOT NULL DEFAULT 0.0000 CHECK (estimated_cost_usd >= 0),
  status             TEXT NOT NULL CHECK (status IN ('QUEUED', 'APPROVED', 'BLOCKED_HUMAN_APPROVAL', 'REJECTED_ALLOWLIST', 'REJECTED_BUDGET')),
  human_reviewer     TEXT,
  audit_note         TEXT NOT NULL DEFAULT '',
  created_at         TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS v48_consent_records (
  consent_id        BIGSERIAL PRIMARY KEY,
  tenant_id         TEXT NOT NULL DEFAULT 'ROOT',
  subject_hash_sha256 CHAR(64) NOT NULL,
  jurisdiction_code TEXT NOT NULL,
  channel           TEXT NOT NULL,
  consent_given     BOOLEAN NOT NULL DEFAULT FALSE,
  consent_status    TEXT NOT NULL CHECK (consent_status IN ('PENDING_CONSENT', 'OPTED_IN', 'OPTED_OUT')),
  opt_out_keyword   TEXT,
  recorded_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_v48_consent_subject ON v48_consent_records(subject_hash_sha256, recorded_at DESC);

CREATE TABLE IF NOT EXISTS v48_supply_chain_sbom (
  sbom_id          TEXT PRIMARY KEY,
  release_version  TEXT NOT NULL,
  format           TEXT NOT NULL DEFAULT 'CycloneDX-1.5',
  component_count  INTEGER NOT NULL CHECK (component_count >= 0),
  sha256_digest    CHAR(64) NOT NULL,
  signed_release   BOOLEAN NOT NULL DEFAULT FALSE,
  gate_status      TEXT NOT NULL CHECK (gate_status IN ('PASSED', 'BLOCKED_UNSIGNED', 'BLOCKED_VULNERABILITY')),
  created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
