-- =============================================================================
-- SWITCH UNIVERSAL GROUP — MIGRATION 007: AETHER-NeT SUPER v8 NET P&L ENGINE
-- Demand Realization, Marketing Spend (CAC/LTV), Regulatory & Licensing Costs
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
-- =============================================================================

CREATE TABLE IF NOT EXISTS aether_net_pnl_snapshots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id VARCHAR(64) NOT NULL DEFAULT 'default',
    currency VARCHAR(3) NOT NULL CHECK (currency IN ('ZAR', 'USD', 'GBP')),
    active_subscribers INTEGER NOT NULL,
    demand_realization_pct NUMERIC(5, 2) NOT NULL,
    marketing_spend_zar NUMERIC(14, 2) NOT NULL,
    blended_cac_zar NUMERIC(10, 2) NOT NULL,
    monthly_churn_pct NUMERIC(5, 2) NOT NULL,
    gross_capacity_mrr_zar NUMERIC(14, 2) NOT NULL,
    demand_adjusted_mrr_zar NUMERIC(14, 2) NOT NULL,
    gross_profit_zar NUMERIC(14, 2) NOT NULL,
    regulatory_compliance_zar NUMERIC(14, 2) NOT NULL,
    infra_ops_zar NUMERIC(14, 2) NOT NULL,
    net_ebitda_zar NUMERIC(14, 2) NOT NULL,
    ltv_to_cac_ratio NUMERIC(6, 2) NOT NULL,
    cac_payback_months NUMERIC(6, 2) NOT NULL,
    live_recorded_orders INTEGER NOT NULL DEFAULT 0,
    actual_settled_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_aether_pnl_created ON aether_net_pnl_snapshots(created_at DESC);
