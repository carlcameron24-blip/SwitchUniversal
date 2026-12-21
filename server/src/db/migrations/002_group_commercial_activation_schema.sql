-- ============================================================================
-- SWITCH UNIVERSAL GROUP — VERSION 0.7.0 DATABASE MIGRATION
-- Group Commercial Activation & Multi-Company Integration
-- Database: PostgreSQL 15+
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
-- ============================================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ----------------------------------------------------------------------------
-- 0. SHARED TENANT & MULTI-COMPANY ENUMS
-- ----------------------------------------------------------------------------
CREATE TYPE group_subsidiary_code AS ENUM (
    'SWITCH_CORE',
    'SWITCH_CARE_BPO',
    'SWITCH_GPT',
    'SWITCH_LIST',
    'SWITCH_WEALTH',
    'SWITCH_VOYAGE_INSURE',
    'SWITCH_RESEARCH'
);

CREATE TYPE financial_metric_type AS ENUM (
    'ACTUAL',
    'ESTIMATE',
    'PROJECTION'
);

-- ----------------------------------------------------------------------------
-- 1. SWITCH CARE UNIVERSAL / SWITCH CARE BPO
-- ----------------------------------------------------------------------------
CREATE TYPE bpo_client_status AS ENUM (
    'LEAD',
    'QUALIFIED',
    'PROPOSAL_SENT',
    'CONTRACT_DRAFT',
    'PENDING_APPROVAL',
    'ACTIVE',
    'SUSPENDED',
    'TERMINATED'
);

CREATE TABLE IF NOT EXISTS bpo_clients (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    company_name VARCHAR(255) NOT NULL,
    trading_name VARCHAR(255),
    registration_number VARCHAR(100),
    industry VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL DEFAULT 'South Africa',
    country_code VARCHAR(10) NOT NULL DEFAULT 'ZA',
    primary_contact_name VARCHAR(255) NOT NULL,
    primary_contact_email VARCHAR(255) NOT NULL,
    primary_contact_phone VARCHAR(50) NOT NULL,
    billing_address TEXT NOT NULL,
    status bpo_client_status NOT NULL DEFAULT 'LEAD',
    onboarding_stage VARCHAR(100) NOT NULL DEFAULT 'INITIAL_ENQUIRY',
    sla_tier VARCHAR(50) NOT NULL DEFAULT 'STANDARD',
    account_manager_id UUID,
    approved_by UUID,
    approved_at TIMESTAMPTZ,
    notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_bpo_clients_tenant ON bpo_clients(tenant_id);
CREATE INDEX IF NOT EXISTS idx_bpo_clients_status ON bpo_clients(status);
CREATE INDEX IF NOT EXISTS idx_bpo_clients_email ON bpo_clients(primary_contact_email);

CREATE TABLE IF NOT EXISTS bpo_service_packages (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    package_name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    tier VARCHAR(50) NOT NULL DEFAULT 'TIER_1_STANDARD',
    channel_support VARCHAR(255) NOT NULL DEFAULT 'Email, Web Chat, Zero-Data USSD',
    included_hours_per_month INT NOT NULL DEFAULT 160,
    hourly_rate_zar NUMERIC(12, 2) NOT NULL DEFAULT 120.00,
    monthly_retainer_zar NUMERIC(12, 2) NOT NULL DEFAULT 19200.00,
    guaranteed_first_response_minutes INT NOT NULL DEFAULT 15,
    guaranteed_resolution_hours INT NOT NULL DEFAULT 24,
    dedicated_agents_count INT NOT NULL DEFAULT 1,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TYPE bpo_contract_status AS ENUM (
    'DRAFT',
    'PENDING_HUMAN_APPROVAL',
    'APPROVED',
    'ACTIVE',
    'EXPIRED',
    'RENEWAL_DUE',
    'TERMINATED'
);

CREATE TABLE IF NOT EXISTS bpo_contracts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    client_id UUID NOT NULL REFERENCES bpo_clients(id) ON DELETE RESTRICT,
    package_id UUID NOT NULL REFERENCES bpo_service_packages(id) ON DELETE RESTRICT,
    contract_reference VARCHAR(100) NOT NULL UNIQUE,
    monthly_billing_zar NUMERIC(12, 2) NOT NULL,
    setup_fee_zar NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    contract_start_date DATE NOT NULL,
    contract_end_date DATE NOT NULL,
    auto_renew BOOLEAN NOT NULL DEFAULT TRUE,
    status bpo_contract_status NOT NULL DEFAULT 'DRAFT',
    sla_first_response_min INT NOT NULL DEFAULT 15,
    sla_resolution_hrs INT NOT NULL DEFAULT 24,
    prepared_by VARCHAR(255) NOT NULL,
    approved_by VARCHAR(255),
    approved_at TIMESTAMPTZ,
    approval_notes TEXT,
    signature_evidence TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_bpo_contracts_client ON bpo_contracts(client_id);
CREATE INDEX IF NOT EXISTS idx_bpo_contracts_status ON bpo_contracts(status);

CREATE TYPE bpo_agent_role AS ENUM (
    'TIER_1_SUPPORT',
    'TIER_2_TECHNICAL',
    'ESCALATIONS_LEAD',
    'QA_SPECIALIST',
    'TEAM_SUPERVISOR'
);

CREATE TABLE IF NOT EXISTS bpo_agents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    agent_code VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(50) NOT NULL,
    role bpo_agent_role NOT NULL DEFAULT 'TIER_1_SUPPORT',
    assigned_client_id UUID REFERENCES bpo_clients(id) ON DELETE SET NULL,
    languages_spoken VARCHAR(255) NOT NULL DEFAULT 'English, isiZulu, Afrikaans',
    shift_pattern VARCHAR(100) NOT NULL DEFAULT '08:00-17:00 SAST',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS bpo_agent_skills (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    agent_id UUID NOT NULL REFERENCES bpo_agents(id) ON DELETE CASCADE,
    skill_category VARCHAR(100) NOT NULL,
    skill_name VARCHAR(100) NOT NULL,
    proficiency_level VARCHAR(50) NOT NULL DEFAULT 'INTERMEDIATE',
    certified_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_bpo_skills_agent ON bpo_agent_skills(agent_id);

CREATE TABLE IF NOT EXISTS bpo_agent_capacity (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    agent_id UUID NOT NULL REFERENCES bpo_agents(id) ON DELETE CASCADE,
    shift_date DATE NOT NULL,
    scheduled_hours NUMERIC(4, 2) NOT NULL DEFAULT 8.00,
    active_ticket_concurrency_limit INT NOT NULL DEFAULT 5,
    current_active_tickets INT NOT NULL DEFAULT 0,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_agent_shift UNIQUE(agent_id, shift_date)
);

CREATE TYPE bpo_ticket_status AS ENUM (
    'OPEN',
    'ASSIGNED',
    'IN_PROGRESS',
    'PENDING_CLIENT',
    'ESCALATED',
    'RESOLVED',
    'CLOSED'
);

CREATE TYPE bpo_ticket_priority AS ENUM (
    'LOW',
    'MEDIUM',
    'HIGH',
    'CRITICAL_SLA'
);

CREATE TABLE IF NOT EXISTS bpo_ticket_assignments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    ticket_reference VARCHAR(100) NOT NULL UNIQUE,
    client_id UUID NOT NULL REFERENCES bpo_clients(id) ON DELETE RESTRICT,
    assigned_agent_id UUID REFERENCES bpo_agents(id) ON DELETE SET NULL,
    customer_identifier VARCHAR(255) NOT NULL,
    customer_channel VARCHAR(50) NOT NULL DEFAULT 'EMAIL',
    subject VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    priority bpo_ticket_priority NOT NULL DEFAULT 'MEDIUM',
    status bpo_ticket_status NOT NULL DEFAULT 'OPEN',
    first_responded_at TIMESTAMPTZ,
    first_response_sla_breached BOOLEAN NOT NULL DEFAULT FALSE,
    resolution_sla_breached BOOLEAN NOT NULL DEFAULT FALSE,
    resolved_at TIMESTAMPTZ,
    resolution_notes TEXT,
    ai_assistance_used BOOLEAN NOT NULL DEFAULT FALSE,
    ai_suggested_reply TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_bpo_tickets_client ON bpo_ticket_assignments(client_id);
CREATE INDEX IF NOT EXISTS idx_bpo_tickets_agent ON bpo_ticket_assignments(assigned_agent_id);
CREATE INDEX IF NOT EXISTS idx_bpo_tickets_status ON bpo_ticket_assignments(status);

CREATE TABLE IF NOT EXISTS bpo_quality_reviews (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    ticket_id UUID NOT NULL REFERENCES bpo_ticket_assignments(id) ON DELETE CASCADE,
    reviewer_name VARCHAR(255) NOT NULL,
    communication_score INT NOT NULL CHECK(communication_score BETWEEN 1 AND 100),
    process_compliance_score INT NOT NULL CHECK(process_compliance_score BETWEEN 1 AND 100),
    accuracy_score INT NOT NULL CHECK(accuracy_score BETWEEN 1 AND 100),
    overall_score INT NOT NULL CHECK(overall_score BETWEEN 1 AND 100),
    feedback_notes TEXT,
    corrective_actions TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 2. SWITCHGPT ENTERPRISE AI GATEWAY & USAGE ACCOUNTING
-- ----------------------------------------------------------------------------
CREATE TYPE ai_plan_tier AS ENUM (
    'COMMUNITY_FREE',
    'PRO_RESEARCHER',
    'ENTERPRISE_CORE',
    'GROUP_UNLIMITED'
);

CREATE TABLE IF NOT EXISTS ai_customer_plans (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    customer_id VARCHAR(255) NOT NULL,
    customer_name VARCHAR(255) NOT NULL,
    plan_tier ai_plan_tier NOT NULL DEFAULT 'COMMUNITY_FREE',
    monthly_allowance_tokens BIGINT NOT NULL DEFAULT 500000,
    daily_request_limit INT NOT NULL DEFAULT 100,
    monthly_rate_zar NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    tokens_consumed_this_period BIGINT NOT NULL DEFAULT 0,
    requests_count_today INT NOT NULL DEFAULT 0,
    period_start_date DATE NOT NULL DEFAULT CURRENT_DATE,
    period_end_date DATE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_ai_tenant_customer UNIQUE(tenant_id, customer_id)
);

CREATE INDEX IF NOT EXISTS idx_ai_plans_customer ON ai_customer_plans(customer_id);

CREATE TABLE IF NOT EXISTS ai_usage_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    customer_id VARCHAR(255) NOT NULL,
    session_id VARCHAR(100),
    model_name VARCHAR(100) NOT NULL,
    prompt_tokens INT NOT NULL DEFAULT 0,
    completion_tokens INT NOT NULL DEFAULT 0,
    total_tokens INT NOT NULL DEFAULT 0,
    latency_ms INT NOT NULL DEFAULT 0,
    estimated_cost_usd NUMERIC(10, 6) NOT NULL DEFAULT 0.000000,
    estimated_cost_zar NUMERIC(10, 4) NOT NULL DEFAULT 0.0000,
    cost_metric_type financial_metric_type NOT NULL DEFAULT 'ESTIMATE',
    actual_provider_charge_zar NUMERIC(10, 4),
    status VARCHAR(50) NOT NULL DEFAULT 'SUCCESS',
    error_code VARCHAR(100),
    idempotency_key VARCHAR(100) UNIQUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_ai_usage_customer ON ai_usage_events(customer_id);
CREATE INDEX IF NOT EXISTS idx_ai_usage_created_at ON ai_usage_events(created_at);

CREATE TABLE IF NOT EXISTS ai_billing_periods (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    customer_id VARCHAR(255) NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    total_requests INT NOT NULL DEFAULT 0,
    total_tokens BIGINT NOT NULL DEFAULT 0,
    estimated_cost_zar NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    actual_cost_zar NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    invoice_reference VARCHAR(100),
    payment_status VARCHAR(50) NOT NULL DEFAULT 'UNBILLED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS ai_provider_configs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    provider_name VARCHAR(100) NOT NULL UNIQUE,
    is_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    secret_env_var_name VARCHAR(100) NOT NULL,
    models_supported JSONB NOT NULL DEFAULT '[]'::jsonb,
    rpm_limit INT NOT NULL DEFAULT 60,
    tpm_limit INT NOT NULL DEFAULT 100000,
    cost_per_million_input_usd NUMERIC(8, 4) NOT NULL DEFAULT 0.1500,
    cost_per_million_output_usd NUMERIC(8, 4) NOT NULL DEFAULT 0.6000,
    configured_by VARCHAR(255),
    last_verified_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 3. SHARED GROUP CRM & SALES PIPELINE
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS crm_accounts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    subsidiary_code group_subsidiary_code NOT NULL DEFAULT 'SWITCH_CORE',
    account_name VARCHAR(255) NOT NULL,
    industry VARCHAR(100),
    country VARCHAR(100) NOT NULL DEFAULT 'South Africa',
    country_code VARCHAR(10) NOT NULL DEFAULT 'ZA',
    postal_code VARCHAR(20) NOT NULL DEFAULT '4068',
    assigned_owner_id UUID,
    annual_revenue_estimate_zar NUMERIC(14, 2),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS crm_contacts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_id UUID REFERENCES crm_accounts(id) ON DELETE SET NULL,
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    subsidiary_code group_subsidiary_code NOT NULL DEFAULT 'SWITCH_CORE',
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(50) NOT NULL,
    job_title VARCHAR(100),
    consent_given BOOLEAN NOT NULL DEFAULT TRUE,
    consent_timestamp TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_crm_contacts_email ON crm_contacts(email);

CREATE TYPE crm_opportunity_stage AS ENUM (
    'DISCOVERY',
    'NEEDS_ANALYSIS',
    'PROPOSAL_VALUE_PROPOSITION',
    'DECISION_MAKERS_BOUGHT_IN',
    'NEGOTIATION_REVIEW',
    'CLOSED_WON',
    'CLOSED_LOST'
);

CREATE TABLE IF NOT EXISTS crm_opportunities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_id UUID REFERENCES crm_accounts(id) ON DELETE CASCADE,
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    subsidiary_code group_subsidiary_code NOT NULL DEFAULT 'SWITCH_CORE',
    opportunity_name VARCHAR(255) NOT NULL,
    stage crm_opportunity_stage NOT NULL DEFAULT 'DISCOVERY',
    estimated_deal_value_zar NUMERIC(14, 2) NOT NULL,
    probability_pct INT NOT NULL DEFAULT 20 CHECK(probability_pct BETWEEN 0 AND 100),
    weighted_value_zar NUMERIC(14, 2) GENERATED ALWAYS AS ((estimated_deal_value_zar * probability_pct) / 100) STORED,
    expected_close_date DATE NOT NULL,
    deal_owner VARCHAR(255) NOT NULL,
    lead_source VARCHAR(100) NOT NULL DEFAULT 'Website Enquiry',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS crm_activities (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    opportunity_id UUID REFERENCES crm_opportunities(id) ON DELETE CASCADE,
    contact_id UUID REFERENCES crm_contacts(id) ON DELETE SET NULL,
    activity_type VARCHAR(50) NOT NULL DEFAULT 'CALL',
    subject VARCHAR(255) NOT NULL,
    activity_summary TEXT NOT NULL,
    activity_date TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    performed_by VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS lead_conversion_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    enquiry_id UUID REFERENCES customer_enquiries(id) ON DELETE SET NULL,
    converted_account_id UUID REFERENCES crm_accounts(id) ON DELETE SET NULL,
    deal_value_zar NUMERIC(12, 2) NOT NULL,
    conversion_speed_hours NUMERIC(8, 2),
    converted_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 4. PROVIDER ONBOARDING & VERIFICATION CHECKS (SWITCH CORE)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS provider_applications (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    provider_id UUID REFERENCES providers(id) ON DELETE CASCADE,
    application_ref VARCHAR(100) NOT NULL UNIQUE,
    applicant_name VARCHAR(255) NOT NULL,
    applicant_role VARCHAR(100) NOT NULL,
    compliance_docs_submitted BOOLEAN NOT NULL DEFAULT FALSE,
    icasa_licence_number VARCHAR(100),
    wholesale_interconnect_evidence TEXT,
    network_sla_commitment VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'UNDER_COMPLIANCE_REVIEW',
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS provider_verification_checks (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    provider_id UUID NOT NULL REFERENCES providers(id) ON DELETE CASCADE,
    check_type VARCHAR(100) NOT NULL,
    is_passed BOOLEAN NOT NULL DEFAULT FALSE,
    verified_by VARCHAR(255) NOT NULL,
    evidence_notes TEXT NOT NULL,
    verified_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 5. SWITCHLIST UNIVERSAL (MARKETPLACE & MERCHANT WORKFLOW)
-- ----------------------------------------------------------------------------
CREATE TYPE merchant_verification_status AS ENUM (
    'PENDING_KYB',
    'VERIFIED',
    'REJECTED',
    'SUSPENDED'
);

CREATE TABLE IF NOT EXISTS merchant_accounts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    business_name VARCHAR(255) NOT NULL,
    trading_name VARCHAR(255),
    registration_number VARCHAR(100),
    country VARCHAR(100) NOT NULL DEFAULT 'South Africa',
    country_code VARCHAR(10) NOT NULL DEFAULT 'ZA',
    tax_number VARCHAR(100),
    contact_email VARCHAR(255) NOT NULL UNIQUE,
    contact_phone VARCHAR(50) NOT NULL,
    store_category VARCHAR(100) NOT NULL DEFAULT 'Networking & Hardware',
    verification_status merchant_verification_status NOT NULL DEFAULT 'PENDING_KYB',
    commission_rate_pct NUMERIC(5, 2) NOT NULL DEFAULT 8.50,
    subscription_plan VARCHAR(50) NOT NULL DEFAULT 'GROWTH_TIER',
    payout_bank_account_verified BOOLEAN NOT NULL DEFAULT FALSE,
    approved_by VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_merchants_status ON merchant_accounts(verification_status);

CREATE TYPE order_intent_status AS ENUM (
    'INTENT_CREATED',
    'SELLER_NOTIFIED',
    'PAYMENT_PENDING',
    'PAYMENT_CLEARED',
    'DISPATCHED',
    'DELIVERED',
    'CANCELLED'
);

CREATE TABLE IF NOT EXISTS marketplace_order_intents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    merchant_id UUID NOT NULL REFERENCES merchant_accounts(id) ON DELETE RESTRICT,
    buyer_name VARCHAR(255) NOT NULL,
    buyer_email VARCHAR(255) NOT NULL,
    buyer_phone VARCHAR(50) NOT NULL,
    buyer_delivery_address TEXT NOT NULL,
    listing_item_title VARCHAR(255) NOT NULL,
    listing_sku VARCHAR(100) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    unit_price_zar NUMERIC(12, 2) NOT NULL,
    total_amount_zar NUMERIC(12, 2) NOT NULL,
    status order_intent_status NOT NULL DEFAULT 'INTENT_CREATED',
    payment_reference VARCHAR(100),
    idempotency_key VARCHAR(100) UNIQUE,
    seller_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS payment_attempt_records (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_intent_id UUID REFERENCES marketplace_order_intents(id) ON DELETE SET NULL,
    transaction_reference VARCHAR(100) NOT NULL UNIQUE,
    payment_rail VARCHAR(50) NOT NULL DEFAULT 'OZOW_EFT',
    amount_zar NUMERIC(12, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'ZAR',
    status VARCHAR(50) NOT NULL DEFAULT 'INITIATED',
    webhook_signature_verified BOOLEAN NOT NULL DEFAULT FALSE,
    gateway_payload_hash VARCHAR(100),
    error_message TEXT,
    idempotency_key VARCHAR(100) UNIQUE,
    cleared_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_payments_reference ON payment_attempt_records(transaction_reference);

-- ----------------------------------------------------------------------------
-- 6. SWITCHWEALTH & SWITCHVOYAGE/INSURE (CONSENT-BASED REFERRALS)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS partner_referral_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tenant_id VARCHAR(100) NOT NULL DEFAULT 'default',
    subsidiary_code group_subsidiary_code NOT NULL,
    partner_id UUID NOT NULL REFERENCES partners(id) ON DELETE RESTRICT,
    customer_name VARCHAR(255) NOT NULL,
    customer_email VARCHAR(255) NOT NULL,
    customer_phone VARCHAR(50) NOT NULL,
    service_interest VARCHAR(255) NOT NULL,
    consent_recorded BOOLEAN NOT NULL DEFAULT TRUE,
    consent_timestamp TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    referral_status VARCHAR(50) NOT NULL DEFAULT 'HANDOVER_COMPLETED',
    referral_fee_payable_zar NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    partner_acknowledged_at TIMESTAMPTZ,
    reconciliation_batch_id UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_referrals_subsidiary ON partner_referral_events(subsidiary_code);

CREATE TABLE IF NOT EXISTS commission_reconciliation_batches (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_reference VARCHAR(100) NOT NULL UNIQUE,
    subsidiary_code group_subsidiary_code NOT NULL,
    total_commission_payable_zar NUMERIC(14, 2) NOT NULL,
    total_records_count INT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'RECONCILED_AWAITING_PAYOUT',
    reconciled_by VARCHAR(255) NOT NULL,
    payment_approval_date TIMESTAMPTZ,
    settlement_reference VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- ----------------------------------------------------------------------------
-- 7. SUBSIDIARY FINANCIAL SUMMARIES (ACTUAL, ESTIMATE, PROJECTION)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS subsidiary_financial_summaries (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    subsidiary_code group_subsidiary_code NOT NULL,
    financial_period VARCHAR(50) NOT NULL, -- e.g. '2026-Q1'
    metric_type financial_metric_type NOT NULL DEFAULT 'ESTIMATE',
    gross_revenue_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    cost_of_sales_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    operating_expenses_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    net_operating_profit_zar NUMERIC(14, 2) NOT NULL DEFAULT 0.00,
    reconciliation_notes TEXT,
    reported_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_sub_period_metric UNIQUE(subsidiary_code, financial_period, metric_type)
);

CREATE INDEX IF NOT EXISTS idx_fin_summaries_sub ON subsidiary_financial_summaries(subsidiary_code);

-- ----------------------------------------------------------------------------
-- 8. SWITCH RESEARCH UNIVERSAL
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS research_deliverables (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    project_code VARCHAR(100) NOT NULL,
    project_name VARCHAR(255) NOT NULL,
    lead_researcher VARCHAR(255) NOT NULL,
    deliverable_title VARCHAR(255) NOT NULL,
    deliverable_category VARCHAR(100) NOT NULL DEFAULT 'PROTOTYPE_SPECIFICATION',
    ip_classification VARCHAR(100) NOT NULL DEFAULT 'CONFIDENTIAL_PROPRIETARY',
    status VARCHAR(50) NOT NULL DEFAULT 'IN_PROGRESS',
    completion_percentage INT NOT NULL DEFAULT 0 CHECK(completion_percentage BETWEEN 0 AND 100),
    review_notes TEXT,
    published_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_research_code ON research_deliverables(project_code);
