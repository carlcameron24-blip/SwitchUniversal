-- =============================================================================
-- SWITCH UNIVERSAL GROUP — MIGRATION 006: AETHER-NeT SUPER v7.5 HYPER-YIELD
-- Expands autopilot engine to 18 streams, 9 playbooks & 12-month cohort forecasts
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
-- =============================================================================

CREATE TABLE IF NOT EXISTS aether_revenue_forecasts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id VARCHAR(64) NOT NULL DEFAULT 'default',
    scenario_name VARCHAR(64) NOT NULL CHECK (scenario_name IN ('CONSERVATIVE', 'BASE', 'HYPERGROWTH')),
    currency VARCHAR(3) NOT NULL CHECK (currency IN ('ZAR', 'USD', 'GBP')),
    monthly_growth_rate_pct NUMERIC(5, 2) NOT NULL,
    monthly_churn_rate_pct NUMERIC(5, 2) NOT NULL,
    month_12_mrr_zar NUMERIC(14, 2) NOT NULL,
    cumulative_12m_zar NUMERIC(14, 2) NOT NULL,
    actual_settled_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_saved_scenarios (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id VARCHAR(64) NOT NULL DEFAULT 'default',
    label VARCHAR(120) NOT NULL,
    currency VARCHAR(3) NOT NULL CHECK (currency IN ('ZAR', 'USD', 'GBP')),
    active_subscribers INTEGER NOT NULL,
    avg_utility_spend_zar NUMERIC(12, 2) NOT NULL,
    b2b_tenants INTEGER NOT NULL,
    active_partners INTEGER NOT NULL,
    fast_tv_daily_hours NUMERIC(4, 2) NOT NULL,
    projected_mrr_zar NUMERIC(14, 2) NOT NULL,
    projected_arr_zar NUMERIC(14, 2) NOT NULL,
    blended_margin_pct NUMERIC(5, 2) NOT NULL,
    metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_aether_forecasts_created ON aether_revenue_forecasts(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_aether_scenarios_created ON aether_saved_scenarios(created_at DESC);
