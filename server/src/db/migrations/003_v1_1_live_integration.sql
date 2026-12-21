-- ============================================================================
-- SWITCH UNIVERSAL GROUP — VERSION 1.1.0 DATABASE MIGRATION
-- Live Integration, Identity, BPO Realtime, Financial Ledgers & Multi-Company Core
-- Database: PostgreSQL 17 Compatible
-- Company: Switch Universal Connect Integrated (Pty) Ltd
-- Public Brand: Switch Universal Group
-- Copyright: © 2026 Switch Universal Connect Integrated (Pty) Ltd
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ----------------------------------------------------------------------------
-- 1. AUTHENTICATION, MFA & CUSTOMER IDENTITY
-- ----------------------------------------------------------------------------
CREATE TYPE auth_user_role AS ENUM (
    'SUPER_ADMIN',
    'OPERATOR',
    'PARTNER',
    'CUSTOMER',
    'VIEWER'
);

CREATE TABLE IF NOT EXISTS auth_users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    salt VARCHAR(64) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    role auth_user_role NOT NULL DEFAULT 'CUSTOMER',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    mfa_secret VARCHAR(64),
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMPTZ,
    last_login_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_auth_users_email ON auth_users(email);
CREATE INDEX IF NOT EXISTS idx_auth_users_tenant ON auth_users(tenant_id);
CREATE INDEX IF NOT EXISTS idx_auth_users_role ON auth_users(role);

CREATE TABLE IF NOT EXISTS auth_sessions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES auth_users(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    ip_address VARCHAR(50),
    user_agent TEXT,
    is_revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_auth_sessions_token ON auth_sessions(token_hash);
CREATE INDEX IF NOT EXISTS idx_auth_sessions_user ON auth_sessions(user_id);

CREATE TABLE IF NOT EXISTS auth_password_resets (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES auth_users(id) ON DELETE CASCADE,
    reset_token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    is_used BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_auth_password_resets_token ON auth_password_resets(reset_token_hash);

CREATE TABLE IF NOT EXISTS customer_profiles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL UNIQUE REFERENCES auth_users(id) ON DELETE CASCADE,
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    phone VARCHAR(50),
    address TEXT,
    country VARCHAR(100) NOT NULL DEFAULT 'South Africa',
    country_code VARCHAR(10) NOT NULL DEFAULT 'ZA',
    postal_code VARCHAR(20),
    national_id_or_passport VARCHAR(100),
    communication_preferences JSONB NOT NULL DEFAULT '{"email": true, "sms": false, "whatsapp": false}',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_customer_profiles_user ON customer_profiles(user_id);

-- ----------------------------------------------------------------------------
-- 2. SWITCHGPT PROVIDER HEALTH & REAL-TIME CONNECTIVITY
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS switchgpt_provider_health_checks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    provider_name VARCHAR(100) NOT NULL,
    status VARCHAR(50) NOT NULL, -- 'OPERATIONAL', 'DEGRADED', 'BLOCKED_CREDENTIALS_REQUIRED', 'FAILED'
    response_latency_ms INT,
    error_message TEXT,
    checked_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_switchgpt_health_provider ON switchgpt_provider_health_checks(provider_name);

-- ----------------------------------------------------------------------------
-- 3. SWITCH CARE BPO — LIVE CHAT, WEBRTC & KNOWLEDGE BASE
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bpo_knowledge_base (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    title VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    tags TEXT[] NOT NULL DEFAULT '{}',
    is_published BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_bpo_kb_tenant ON bpo_knowledge_base(tenant_id);
CREATE INDEX IF NOT EXISTS idx_bpo_kb_category ON bpo_knowledge_base(category);

CREATE TABLE IF NOT EXISTS bpo_chat_sessions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    client_id UUID REFERENCES bpo_clients(id) ON DELETE SET NULL,
    customer_identifier VARCHAR(255) NOT NULL,
    assigned_agent_id UUID REFERENCES bpo_agents(id) ON DELETE SET NULL,
    channel VARCHAR(50) NOT NULL DEFAULT 'WEBCHAT',
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE', -- 'ACTIVE', 'ESCALATED', 'CLOSED'
    webrtc_session_id VARCHAR(100),
    transcript JSONB NOT NULL DEFAULT '[]',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    closed_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_bpo_chat_status ON bpo_chat_sessions(status);
CREATE INDEX IF NOT EXISTS idx_bpo_chat_agent ON bpo_chat_sessions(assigned_agent_id);

CREATE TABLE IF NOT EXISTS bpo_coaching_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    agent_id UUID NOT NULL REFERENCES bpo_agents(id) ON DELETE CASCADE,
    supervisor_id VARCHAR(255) NOT NULL,
    review_period VARCHAR(50) NOT NULL,
    performance_score NUMERIC(5, 2) NOT NULL,
    strengths TEXT NOT NULL,
    areas_for_improvement TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_bpo_coaching_agent ON bpo_coaching_records(agent_id);

-- ----------------------------------------------------------------------------
-- 4. SWITCHLIST UNIVERSAL — CATEGORIES & DISPUTE RECORDS
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS switchlist_categories (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    category_name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE,
    parent_id UUID REFERENCES switchlist_categories(id) ON DELETE SET NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS switchlist_disputes (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_intent_id UUID NOT NULL REFERENCES marketplace_order_intents(id) ON DELETE RESTRICT,
    buyer_email VARCHAR(255) NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN', -- 'OPEN', 'UNDER_INVESTIGATION', 'RESOLVED_REFUNDED', 'DISMISSED'
    resolution_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    resolved_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_switchlist_disputes_order ON switchlist_disputes(order_intent_id);

-- ----------------------------------------------------------------------------
-- 5. SWITCHWEALTH & SWITCHVOYAGE/INSURE CATALOGUES
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS wealth_service_catalog (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    authorized_fsp_name VARCHAR(255) NOT NULL,
    fsp_license_number VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS voyage_service_catalog (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    destination_countries TEXT[] NOT NULL DEFAULT '{}',
    provider_name VARCHAR(255) NOT NULL,
    pricing_estimate_zar NUMERIC(12, 2) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 6. GROUP FINANCIAL OPERATIONS & VARIANCE REPORTING
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS financial_reconciliation_ledgers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subsidiary_code group_subsidiary_code NOT NULL,
    ledger_period VARCHAR(50) NOT NULL,
    total_cleared_revenue_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    total_costs_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    settled_profit_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(50) NOT NULL DEFAULT 'RECONCILED',
    approved_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS group_financial_variance_reports (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subsidiary_code group_subsidiary_code NOT NULL,
    financial_period VARCHAR(50) NOT NULL,
    actual_revenue_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    projected_revenue_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    variance_percentage NUMERIC(6, 2) NOT NULL DEFAULT 0.00,
    variance_analysis TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_variance_reports_sub ON group_financial_variance_reports(subsidiary_code);
