-- =============================================================================
-- SWITCH UNIVERSAL GROUP — MIGRATION 004: AETHER-NeT SUPER (v6)
-- Standalone Product Division: Global VNO, Quad-Play & 7-Continent Utility Hub
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
-- =============================================================================

CREATE TABLE IF NOT EXISTS aether_net_pops (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pop_code VARCHAR(16) UNIQUE NOT NULL,
    city VARCHAR(80) NOT NULL,
    country VARCHAR(80) NOT NULL,
    continent VARCHAR(40) NOT NULL,
    network_stack JSONB NOT NULL DEFAULT '[]'::jsonb,
    target_failover_ms INTEGER NOT NULL DEFAULT 10,
    status VARCHAR(40) NOT NULL DEFAULT 'ARCHITECTURE_SPEC',
    metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_net_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sku VARCHAR(64) UNIQUE NOT NULL,
    name VARCHAR(120) NOT NULL,
    monthly_usd NUMERIC(12, 2) NOT NULL DEFAULT 0,
    monthly_zar NUMERIC(12, 2) NOT NULL DEFAULT 0,
    monthly_gbp NUMERIC(12, 2) NOT NULL DEFAULT 0,
    contract_months INTEGER NOT NULL DEFAULT 0,
    speed_label VARCHAR(80) NOT NULL,
    channels_label VARCHAR(80) NOT NULL,
    features JSONB NOT NULL DEFAULT '[]'::jsonb,
    is_quad_play BOOLEAN NOT NULL DEFAULT FALSE,
    is_free_tier BOOLEAN NOT NULL DEFAULT FALSE,
    metric_label VARCHAR(20) NOT NULL DEFAULT 'ESTIMATE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_net_utility_providers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code VARCHAR(40) UNIQUE NOT NULL,
    name VARCHAR(120) NOT NULL,
    continent VARCHAR(40) NOT NULL,
    country VARCHAR(80) NOT NULL,
    utility_type VARCHAR(32) NOT NULL,
    customer_fee_pct NUMERIC(5, 2) NOT NULL DEFAULT 0.00,
    target_merchant_rebate_pct NUMERIC(5, 2) NOT NULL DEFAULT 2.50,
    rebate_metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    adapter_status VARCHAR(40) NOT NULL DEFAULT 'BLOCKED_CREDENTIALS_REQUIRED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_net_utility_orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id VARCHAR(64) NOT NULL DEFAULT 'default',
    provider_code VARCHAR(40) NOT NULL REFERENCES aether_net_utility_providers(code),
    meter_number VARCHAR(64) NOT NULL,
    amount NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    currency VARCHAR(3) NOT NULL CHECK (currency IN ('ZAR', 'USD', 'GBP')),
    customer_email VARCHAR(255) NOT NULL,
    customer_fee NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    projected_merchant_rebate NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    rebate_metric_label VARCHAR(20) NOT NULL DEFAULT 'PROJECTION',
    payment_status VARCHAR(40) NOT NULL DEFAULT 'AWAITING_PAYMENT',
    custody_notice TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_net_ai_specialists (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code_name VARCHAR(64) UNIQUE NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    role_title VARCHAR(120) NOT NULL,
    line_code VARCHAR(16) NOT NULL CHECK (line_code IN ('CUST-100', 'CLNT-200', 'PART-300', 'OMNI')),
    line_label VARCHAR(80) NOT NULL,
    specialty TEXT NOT NULL,
    voice_mesh_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    is_ai_persona BOOLEAN NOT NULL DEFAULT TRUE,
    disclosure_text TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_net_bot_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id VARCHAR(64) NOT NULL DEFAULT 'default',
    specialist_id VARCHAR(64) NOT NULL,
    line_code VARCHAR(16) NOT NULL,
    customer_identifier VARCHAR(255) NOT NULL,
    mode VARCHAR(20) NOT NULL CHECK (mode IN ('CHAT', 'WEBRTC_VOICE')),
    webrtc_signaling_ref VARCHAR(128),
    voice_status VARCHAR(40) NOT NULL DEFAULT 'BLOCKED_CREDENTIALS_REQUIRED',
    is_ai_generated BOOLEAN NOT NULL DEFAULT TRUE,
    ai_disclosure TEXT NOT NULL,
    last_prompt TEXT NOT NULL,
    last_response TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS aether_net_referrals (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id VARCHAR(64) NOT NULL DEFAULT 'default',
    ref_code VARCHAR(80) NOT NULL,
    partner_id VARCHAR(64),
    customer_identifier VARCHAR(255) NOT NULL,
    plan_id VARCHAR(64) NOT NULL,
    attribution_window_days INTEGER NOT NULL DEFAULT 90,
    expires_at TIMESTAMPTZ NOT NULL,
    recurring_commission_rate_pct NUMERIC(5, 2) NOT NULL DEFAULT 15.00,
    estimated_monthly_commission_zar NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    metric_label VARCHAR(20) NOT NULL DEFAULT 'ESTIMATE',
    status VARCHAR(40) NOT NULL DEFAULT 'ATTRIBUTED_PENDING_PAYMENT',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_aether_referrals_ref_code ON aether_net_referrals(ref_code);
CREATE INDEX IF NOT EXISTS idx_aether_utility_orders_email ON aether_net_utility_orders(customer_email);
CREATE INDEX IF NOT EXISTS idx_aether_bot_sessions_line ON aether_net_bot_sessions(line_code);
