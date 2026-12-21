-- ============================================================================
-- SWITCH UNIVERSAL CORE — PHASE 2 DATABASE MIGRATION
-- Database: PostgreSQL 15+
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ----------------------------------------------------------------------------
-- 1. PROVIDERS & VERIFICATION WORKFLOW
-- ----------------------------------------------------------------------------
CREATE TYPE provider_verification_status AS ENUM (
    'UNVERIFIED',
    'IN_REVIEW',
    'VERIFIED',
    'REJECTED',
    'SUSPENDED'
);

CREATE TABLE IF NOT EXISTS providers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    company_name VARCHAR(255) NOT NULL,
    trading_name VARCHAR(255),
    registration_number VARCHAR(100),
    country VARCHAR(100) NOT NULL DEFAULT 'South Africa',
    country_code VARCHAR(10) NOT NULL DEFAULT 'ZA',
    service_categories VARCHAR(255) NOT NULL DEFAULT 'Internet',
    website_url VARCHAR(500),
    contact_email VARCHAR(255) NOT NULL,
    contact_phone VARCHAR(50),
    coverage_areas TEXT NOT NULL,
    verification_status provider_verification_status NOT NULL DEFAULT 'IN_REVIEW',
    verification_evidence TEXT,
    review_history_notes TEXT,
    last_verified_at TIMESTAMPTZ,
    verified_by UUID,
    is_partner BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_providers_country ON providers(country);
CREATE INDEX IF NOT EXISTS idx_providers_verification_status ON providers(verification_status);

-- ----------------------------------------------------------------------------
-- 2. PROVIDER OFFERS & EXPIRY TRACKING
-- ----------------------------------------------------------------------------
CREATE TYPE offer_status AS ENUM (
    'ACTIVE',
    'EXPIRED',
    'UPDATED',
    'SUSPENDED'
);

CREATE TYPE offer_verification_badge AS ENUM (
    'VERIFIED_OFFER',
    'PARTNER_OFFER',
    'ESTIMATE',
    'DEMO_DATA',
    'UNVERIFIED_LISTING'
);

CREATE TABLE IF NOT EXISTS provider_offers (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    provider_id UUID NOT NULL REFERENCES providers(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    monthly_price_zar NUMERIC(12, 2) NOT NULL,
    setup_fee_zar NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    cancellation_fee_zar NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    speed_or_allowance VARCHAR(255) NOT NULL,
    unlimited_data BOOLEAN NOT NULL DEFAULT TRUE,
    contract_length_months INT NOT NULL DEFAULT 0,
    status offer_status NOT NULL DEFAULT 'ACTIVE',
    verification_badge offer_verification_badge NOT NULL DEFAULT 'VERIFIED_OFFER',
    expires_at TIMESTAMPTZ,
    last_price_updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_offers_provider ON provider_offers(provider_id);
CREATE INDEX IF NOT EXISTS idx_offers_category ON provider_offers(category);
CREATE INDEX IF NOT EXISTS idx_offers_status ON provider_offers(status);

-- ----------------------------------------------------------------------------
-- 3. CUSTOMER CRM & ENQUIRIES
-- ----------------------------------------------------------------------------
CREATE TYPE crm_pipeline_stage AS ENUM (
    'NEW',
    'QUALIFIED',
    'CONTACTED',
    'OFFER_SENT',
    'FOLLOW_UP',
    'CONVERTED',
    'LOST'
);

CREATE TABLE IF NOT EXISTS customer_enquiries (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    customer_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    telephone VARCHAR(50) NOT NULL,
    country VARCHAR(100) NOT NULL DEFAULT 'South Africa',
    postal_code VARCHAR(20) NOT NULL,
    service_category VARCHAR(100) NOT NULL,
    current_provider VARCHAR(255),
    budget_monthly_zar NUMERIC(12, 2) NOT NULL,
    customer_requirements TEXT,
    selected_offer_id UUID REFERENCES provider_offers(id) ON DELETE SET NULL,
    selected_offer_title VARCHAR(255),
    lead_source VARCHAR(100) NOT NULL DEFAULT 'Website Comparison',
    referral_partner_id UUID,
    pipeline_stage crm_pipeline_stage NOT NULL DEFAULT 'NEW',
    consent_given BOOLEAN NOT NULL DEFAULT TRUE,
    consent_timestamp TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    consent_ip_address VARCHAR(50),
    assigned_agent_id UUID,
    notes TEXT,
    next_follow_up_at TIMESTAMPTZ,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_crm_pipeline_stage ON customer_enquiries(pipeline_stage);
CREATE INDEX IF NOT EXISTS idx_crm_email ON customer_enquiries(email);
CREATE INDEX IF NOT EXISTS idx_crm_created_at ON customer_enquiries(created_at);

-- ----------------------------------------------------------------------------
-- 4. PARTNERS & COMMERCIAL MANAGEMENT
-- ----------------------------------------------------------------------------
CREATE TYPE partner_type AS ENUM (
    'REFERRAL',
    'RESELLER',
    'WHITE_LABEL',
    'WHOLESALE',
    'API'
);

CREATE TYPE partner_agreement_status AS ENUM (
    'SUBMITTED',
    'UNDER_REVIEW',
    'APPROVED',
    'REJECTED',
    'SUSPENDED'
);

CREATE TABLE IF NOT EXISTS partners (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    business_name VARCHAR(255) NOT NULL,
    partner_type partner_type NOT NULL DEFAULT 'REFERRAL',
    country VARCHAR(100) NOT NULL DEFAULT 'South Africa',
    contact_person VARCHAR(255) NOT NULL,
    contact_email VARCHAR(255) NOT NULL UNIQUE,
    contact_phone VARCHAR(50),
    agreement_status partner_agreement_status NOT NULL DEFAULT 'SUBMITTED',
    contract_reference VARCHAR(100),
    agreed_commission_rate_pct NUMERIC(5, 2) NOT NULL DEFAULT 10.00,
    referral_code VARCHAR(50) NOT NULL UNIQUE,
    api_key_hash VARCHAR(255),
    total_referrals_count INT NOT NULL DEFAULT 0,
    approved_by UUID,
    approved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_partners_code ON partners(referral_code);
CREATE INDEX IF NOT EXISTS idx_partners_status ON partners(agreement_status);

-- ----------------------------------------------------------------------------
-- 5. COMMERCIAL COMMISSIONS & REVENUE
-- ----------------------------------------------------------------------------
CREATE TYPE commission_status AS ENUM (
    'PENDING',
    'APPROVED',
    'PAYABLE',
    'PAID',
    'REVERSED'
);

CREATE TABLE IF NOT EXISTS commissions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    partner_id UUID NOT NULL REFERENCES partners(id) ON DELETE CASCADE,
    enquiry_id UUID REFERENCES customer_enquiries(id) ON DELETE SET NULL,
    deal_title VARCHAR(255) NOT NULL,
    deal_gross_amount_zar NUMERIC(12, 2) NOT NULL,
    agreed_commission_rate_pct NUMERIC(5, 2) NOT NULL,
    calculated_commission_zar NUMERIC(12, 2) NOT NULL,
    status commission_status NOT NULL DEFAULT 'PENDING',
    approved_by VARCHAR(255),
    approved_at TIMESTAMPTZ,
    payout_reference VARCHAR(100),
    payout_date TIMESTAMPTZ,
    reversal_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_commissions_partner ON commissions(partner_id);
CREATE INDEX IF NOT EXISTS idx_commissions_status ON commissions(status);

-- ----------------------------------------------------------------------------
-- 6. AUDIT LOGS & SECURITY GOVERNANCE
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id VARCHAR(100),
    user_role VARCHAR(50) NOT NULL DEFAULT 'OPERATOR',
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(100),
    details JSONB NOT NULL DEFAULT '{}'::jsonb,
    ip_address VARCHAR(50),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_audit_action ON audit_logs(action);
CREATE INDEX IF NOT EXISTS idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_audit_created_at ON audit_logs(created_at);
