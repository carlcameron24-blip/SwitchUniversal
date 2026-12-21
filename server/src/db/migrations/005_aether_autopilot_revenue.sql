-- =============================================================================
-- SWITCH UNIVERSAL GROUP — MIGRATION 005: AETHER-NeT SUPER v7 AUTOPILOT REVENUE
-- 12 Automated Revenue Streams, Trigger Playbooks & Projection Snapshots
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
-- =============================================================================

CREATE TABLE IF NOT EXISTS aether_revenue_streams (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    stream_code VARCHAR(64) UNIQUE NOT NULL,
    name VARCHAR(140) NOT NULL,
    category VARCHAR(32) NOT NULL CHECK (category IN ('SUBSCRIPTIONS', 'UTILITIES', 'ADS_AND_MESH', 'ENTERPRISE', 'AI_AND_API', 'COMMERCE_REFERRALS')),
    billing_cadence VARCHAR(32) NOT NULL,
    target_gross_margin_pct NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    automation_trigger TEXT NOT NULL,
    settlement_rail VARCHAR(80) NOT NULL,
    adapter_status VARCHAR(40) NOT NULL DEFAULT 'BLOCKED_CREDENTIALS_REQUIRED',
    metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    non_custodial_note TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_autopilot_playbooks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    playbook_code VARCHAR(64) UNIQUE NOT NULL,
    name VARCHAR(140) NOT NULL,
    trigger_event VARCHAR(120) NOT NULL,
    automated_action TEXT NOT NULL,
    ai_specialist_code VARCHAR(64) NOT NULL,
    required_secret VARCHAR(80) NOT NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    dry_run_count INTEGER NOT NULL DEFAULT 0,
    estimated_lift_pct NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_yield_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id VARCHAR(64) NOT NULL DEFAULT 'default',
    currency VARCHAR(3) NOT NULL CHECK (currency IN ('ZAR', 'USD', 'GBP')),
    active_subscribers INTEGER NOT NULL,
    b2b_tenants INTEGER NOT NULL,
    active_partners INTEGER NOT NULL,
    avg_utility_spend_zar NUMERIC(12, 2) NOT NULL,
    projected_mrr_zar NUMERIC(14, 2) NOT NULL,
    projected_arr_zar NUMERIC(14, 2) NOT NULL,
    actual_settled_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_aether_yield_created ON aether_yield_snapshots(created_at DESC);
