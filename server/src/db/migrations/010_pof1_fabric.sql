-- Migration 010: POF-1 Planetary Omni-Fabric v2.0 Schema
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
-- Rollback instructions at bottom of file.

CREATE TABLE IF NOT EXISTS pof1_regulatory_profiles (
  jurisdiction_code     VARCHAR(8) PRIMARY KEY,
  regulator             VARCHAR(64) NOT NULL,
  region_label          VARCHAR(120) NOT NULL,
  band_60ghz_guidance   TEXT NOT NULL,
  band_5ghz_guidance    TEXT NOT NULL,
  max_eirp_dbm_60ghz    INTEGER,
  type_approval_req     BOOLEAN NOT NULL DEFAULT TRUE,
  pre_licensed_claim    BOOLEAN NOT NULL DEFAULT FALSE CHECK (pre_licensed_claim = FALSE),
  updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS pof1_rf_link_plans (
  plan_id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  site_a_lat            DOUBLE PRECISION NOT NULL CHECK (site_a_lat BETWEEN -90 AND 90),
  site_a_lon            DOUBLE PRECISION NOT NULL CHECK (site_a_lon BETWEEN -180 AND 180),
  site_a_elev_m         DOUBLE PRECISION NOT NULL DEFAULT 15,
  site_b_lat            DOUBLE PRECISION NOT NULL CHECK (site_b_lat BETWEEN -90 AND 90),
  site_b_lon            DOUBLE PRECISION NOT NULL CHECK (site_b_lon BETWEEN -180 AND 180),
  site_b_elev_m         DOUBLE PRECISION NOT NULL DEFAULT 15,
  frequency_ghz         DOUBLE PRECISION NOT NULL CHECK (frequency_ghz > 0),
  distance_km           DOUBLE PRECISION NOT NULL CHECK (distance_km > 0),
  azimuth_a_to_b_deg    DOUBLE PRECISION NOT NULL,
  fresnel_f1_m          DOUBLE PRECISION NOT NULL,
  fspl_db               DOUBLE PRECISION NOT NULL,
  metric_type           VARCHAR(24) NOT NULL DEFAULT 'ESTIMATE' CHECK (metric_type = 'ESTIMATE'),
  created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS pof1_odm_preorders (
  order_id              VARCHAR(32) PRIMARY KEY,
  sku                   VARCHAR(32) NOT NULL CHECK (sku IN ('POF1-EDGE-MINI', 'POF1-OMNI-PRO', 'POF1-CARRIER-10G')),
  quantity              INTEGER NOT NULL CHECK (quantity BETWEEN 1 AND 500),
  unit_price_zar        INTEGER NOT NULL CHECK (unit_price_zar > 0),
  total_zar             INTEGER NOT NULL CHECK (total_zar = unit_price_zar * quantity),
  http_status           INTEGER NOT NULL DEFAULT 402 CHECK (http_status = 402),
  gate_state            VARCHAR(24) NOT NULL DEFAULT 'ESCROW_HOLD' CHECK (gate_state IN ('ESCROW_HOLD', 'ESCROW_CLEARED', 'CANCELLED')),
  stock_status          VARCHAR(32) NOT NULL DEFAULT 'PRE_ORDER_NOT_IN_STOCK',
  jurisdiction_code     VARCHAR(8) NOT NULL REFERENCES pof1_regulatory_profiles(jurisdiction_code),
  customer_ref_sha256   VARCHAR(64),
  audit_hash            VARCHAR(64) NOT NULL,
  created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Seed baseline national regulators (never claiming pre-granted spectrum licences)
INSERT INTO pof1_regulatory_profiles
  (jurisdiction_code, regulator, region_label, band_60ghz_guidance, band_5ghz_guidance, max_eirp_dbm_60ghz)
VALUES
  ('ZA', 'ICASA', 'South Africa (Launch Pilot Priority)', '57-66 GHz subject to ICASA V-band regulations & type approval', '5.15-5.85 GHz licence-exempt limits; DFS/TPC where specified', 40),
  ('US', 'FCC', 'United States', '57-71 GHz governed by FCC Part 15.255', 'UNII-1/2/3/4 rules under Part 15.407', 40),
  ('GB', 'Ofcom', 'United Kingdom', '57-71 GHz under Ofcom IR 2030', 'Band A/B/C rules with DFS/TPC', 40),
  ('EU', 'ETSI', 'European Union / EEA', '57-71 GHz harmonized ETSI EN 302 567 / EN 303 722', 'ETSI EN 301 893 / EN 302 502', 40),
  ('AU', 'ACMA', 'Australia', '57-71 GHz under ACMA LIPD Class Licence', 'LIPD Class Licence indoor/outdoor EIRP rules', 40),
  ('CA', 'ISED', 'Canada', '57-71 GHz governed by ISED RSS-210 Annex J', 'ISED RSS-247 with DFS/TPC', 40),
  ('GLOBAL', 'REQUIRES_LOCAL_TYPE_APPROVAL', '195-Country Default', 'Verify national rules before transmitting', 'Verify national EIRP and DFS rules', NULL)
ON CONFLICT (jurisdiction_code) DO NOTHING;

-- ROLLBACK:
-- DROP TABLE IF EXISTS pof1_odm_preorders;
-- DROP TABLE IF EXISTS pof1_rf_link_plans;
-- DROP TABLE IF EXISTS pof1_regulatory_profiles;
