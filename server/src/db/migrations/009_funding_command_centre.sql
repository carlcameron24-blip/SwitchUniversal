-- =============================================================================
-- SWITCH UNIVERSAL GROUP — MIGRATION 009: FUNDING & INVESTMENT COMMAND CENTRE
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
--
-- Enforces:
--   - R2,500,000 TARGET_NOT_SECURED (R0.00 received until verified receipt)
--   - Expense-level UNIQUE constraint preventing double-funding the same line item
--   - Readiness VERIFIED requires non-empty evidence_ref (checkbox != proof)
--   - Verbal investor interest cannot carry committed_zar > 0
--
-- Rollback:
--   DROP TABLE IF EXISTS funding_expense_allocations;
--   DROP TABLE IF EXISTS funding_investor_leads;
--   DROP TABLE IF EXISTS funding_readiness_items;
-- =============================================================================

CREATE TABLE IF NOT EXISTS funding_readiness_items (
  item_id      TEXT PRIMARY KEY,
  agency       TEXT NOT NULL CHECK (agency IN ('SEDFA', 'NYDA', 'TIA')),
  requirement  TEXT NOT NULL,
  state        TEXT NOT NULL CHECK (state IN (
                 'NOT_STARTED', 'IN_PROGRESS', 'EVIDENCE_REQUIRED',
                 'UNDER_REVIEW', 'VERIFIED', 'NOT_ELIGIBLE',
                 'REQUIRES_SEDFA_CONFIRMATION'
               )),
  evidence_ref TEXT,
  CHECK (state <> 'VERIFIED' OR (evidence_ref IS NOT NULL AND LENGTH(TRIM(evidence_ref)) >= 4)),
  updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS funding_investor_leads (
  lead_id              TEXT PRIMARY KEY,
  organization         TEXT NOT NULL,
  stage                TEXT NOT NULL CHECK (stage IN (
                         'DISCOVERED', 'QUALIFIED', 'CONTACT_READY', 'OUTREACH_PREPARED',
                         'CONTACTED', 'RESPONSE_RECEIVED', 'MEETING_REQUESTED',
                         'MEETING_COMPLETED', 'DUE_DILIGENCE', 'TERM_SHEET',
                         'APPROVED', 'DECLINED', 'CLOSED'
                       )),
  target_tranche       TEXT NOT NULL CHECK (target_tranche IN ('SEDFA_BLENDED', 'PRIVATE_INVESTMENT', 'EQUIPMENT_SPONSORSHIP')),
  verbal_interest_only BOOLEAN NOT NULL DEFAULT TRUE,
  committed_zar        NUMERIC(14, 2) NOT NULL DEFAULT 0.00 CHECK (committed_zar >= 0),
  CHECK (verbal_interest_only = FALSE OR committed_zar = 0),
  CHECK (committed_zar = 0 OR stage IN ('APPROVED', 'CLOSED')),
  notes                TEXT NOT NULL DEFAULT '',
  created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS funding_expense_allocations (
  expense_line_id TEXT PRIMARY KEY,
  description     TEXT NOT NULL,
  source_tranche  TEXT NOT NULL CHECK (source_tranche IN ('SEDFA_BLENDED', 'PRIVATE_INVESTMENT', 'EQUIPMENT_SPONSORSHIP')),
  amount_zar      NUMERIC(14, 2) NOT NULL CHECK (amount_zar > 0),
  recorded_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
