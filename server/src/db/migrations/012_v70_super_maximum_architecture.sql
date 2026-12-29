-- =============================================================================
-- SWITCH UNIVERSAL GROUP — MIGRATION 012: V70 SUPER-MAXIMUM ARCHITECTURE
-- © 2026 Switch Universal Connect Integrated (Pty) Ltd
--
-- Scope (Strictly Additive over Migrations 001..011):
--   1. v70_firmware_blueprints   — 6 hardened firmware layers (Boot, XDP, MPTCP, 10Hz, A/B OTA, OS)
--   2. v70_firmware_manifests    — SHA3-512 digest & monotonic anti-rollback verification ledger
--   3. v70_software_planes       — 6 hyper-capacity cloud/AI/ledger/PWA/IAM/swarm planes
--   4. v70_hardware_platforms    — 6 hardware tiers (1G..400G DWDM + Solar Micro-DC + LiFi)
--   5. v70_subsidiary_upgrades   — Independent 9-subsidiary V70 stack & envelope mapping
--   6. v70_capacity_evaluations  — Immutable audit log of ESTIMATE/CONCEPTUAL_RD sizing runs
--
-- Honesty & Safety Guarantees:
--   - All hardware tiers enforce stock_status = 'PRE_ORDER_NOT_IN_STOCK' & type_approval_required = TRUE
--   - All capacity evaluations enforce DRY_RUN_ONLY & founder_out_of_pocket_capex_zar = 0
--   - Zero live revenue or customer records fabricated
-- =============================================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 1. FIRMWARE BLUEPRINTS
CREATE TABLE IF NOT EXISTS v70_firmware_blueprints (
  id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  blueprint_code        TEXT NOT NULL UNIQUE,
  name                  TEXT NOT NULL,
  layer                 TEXT NOT NULL CHECK (layer IN ('BOOT', 'KERNEL_DATAPLANE', 'TRANSPORT', 'TELEMETRY', 'OTA', 'OS_IMAGE')),
  target_hardware       TEXT NOT NULL,
  crypto_profile        TEXT NOT NULL,
  rollback_protection   BOOLEAN NOT NULL DEFAULT TRUE,
  sbom_required         BOOLEAN NOT NULL DEFAULT TRUE,
  certification_status  TEXT NOT NULL DEFAULT 'LAB_CERTIFICATION_REQUIRED',
  maturity              TEXT NOT NULL CHECK (maturity IN ('BLUEPRINT', 'ESTIMATE', 'CONCEPTUAL_RD', 'LIVE_IN_REPO')),
  created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 2. SIGNED FIRMWARE MANIFEST VERIFICATION LEDGER
CREATE TABLE IF NOT EXISTS v70_firmware_manifests (
  id                       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  blueprint_code           TEXT NOT NULL REFERENCES v70_firmware_blueprints(blueprint_code) ON DELETE RESTRICT,
  firmware_version         TEXT NOT NULL,
  minimum_allowed_version  TEXT NOT NULL,
  signature_scheme         TEXT NOT NULL DEFAULT 'ECDSA-P384+ML-DSA-87-ROADMAP',
  sha3_512_digest          CHAR(128) NOT NULL,
  digest_verified          BOOLEAN NOT NULL DEFAULT FALSE,
  anti_rollback_passed     BOOLEAN NOT NULL DEFAULT FALSE,
  gate_state               TEXT NOT NULL CHECK (gate_state IN ('MANIFEST_INTEGRITY_VERIFIED_DRY_RUN', 'REJECTED_SECURITY_GATE')),
  execution_mode           TEXT NOT NULL CHECK (execution_mode IN ('DRY_RUN_ONLY')) DEFAULT 'DRY_RUN_ONLY',
  verified_by              TEXT NOT NULL,
  created_at               TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_v70_fw_manifests_bp ON v70_firmware_manifests(blueprint_code, created_at DESC);

-- 3. SOFTWARE PLANES
CREATE TABLE IF NOT EXISTS v70_software_planes (
  id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  plane_code            TEXT NOT NULL UNIQUE,
  name                  TEXT NOT NULL,
  domain                TEXT NOT NULL,
  scale_target          TEXT NOT NULL,
  repo_status           TEXT NOT NULL CHECK (repo_status IN ('BLUEPRINT', 'ESTIMATE', 'CONCEPTUAL_RD', 'LIVE_IN_REPO')),
  module_ref            TEXT NOT NULL,
  controls_json         JSONB NOT NULL DEFAULT '[]'::jsonb,
  dependencies_json     JSONB NOT NULL DEFAULT '[]'::jsonb,
  created_at            TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at            TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 4. HARDWARE PLATFORM TIERS (STRICT PRE-ORDER & TYPE-APPROVAL LOCK)
CREATE TABLE IF NOT EXISTS v70_hardware_platforms (
  id                         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  sku                        TEXT NOT NULL UNIQUE,
  name                       TEXT NOT NULL,
  fabric_tier_gbps           INTEGER NOT NULL CHECK (fabric_tier_gbps > 0),
  form_factor                TEXT NOT NULL,
  compute_spec               TEXT NOT NULL,
  uplink_interfaces          TEXT NOT NULL,
  estimated_power_watts      NUMERIC(8, 2) NOT NULL CHECK (estimated_power_watts >= 0),
  estimated_backup_kwh       NUMERIC(8, 2) NOT NULL CHECK (estimated_backup_kwh >= 0),
  odm_deposit_zar            NUMERIC(14, 2) NOT NULL CHECK (odm_deposit_zar >= 0),
  target_monthly_zar         NUMERIC(14, 2) NOT NULL CHECK (target_monthly_zar >= 0),
  stock_status               TEXT NOT NULL CHECK (stock_status = 'PRE_ORDER_NOT_IN_STOCK') DEFAULT 'PRE_ORDER_NOT_IN_STOCK',
  pre_licensed_claim         BOOLEAN NOT NULL CHECK (pre_licensed_claim = FALSE) DEFAULT FALSE,
  type_approval_required     BOOLEAN NOT NULL CHECK (type_approval_required = TRUE) DEFAULT TRUE,
  settlement_track           TEXT NOT NULL CHECK (settlement_track = 'PRE_CLEARED_HTTP_402_ESCROW') DEFAULT 'PRE_CLEARED_HTTP_402_ESCROW',
  maturity                   TEXT NOT NULL CHECK (maturity IN ('BLUEPRINT', 'ESTIMATE', 'CONCEPTUAL_RD', 'LIVE_IN_REPO')),
  created_at                 TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  updated_at                 TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 5. SUBSIDIARY V70 UPGRADE PROFILES
CREATE TABLE IF NOT EXISTS v70_subsidiary_upgrades (
  subsidiary_code         TEXT PRIMARY KEY REFERENCES subsidiaries(subsidiary_code) ON DELETE RESTRICT,
  storefront_isolated     BOOLEAN NOT NULL CHECK (storefront_isolated = TRUE) DEFAULT TRUE,
  non_custodial           BOOLEAN NOT NULL CHECK (non_custodial = TRUE) DEFAULT TRUE,
  firmware_stack_json     JSONB NOT NULL DEFAULT '[]'::jsonb,
  software_stack_json     JSONB NOT NULL DEFAULT '[]'::jsonb,
  hardware_targets_json   JSONB NOT NULL DEFAULT '[]'::jsonb,
  capacity_envelope_label TEXT NOT NULL,
  metric_classification   TEXT NOT NULL CHECK (metric_classification = 'CAPACITY_ENVELOPE_TARGET') DEFAULT 'CAPACITY_ENVELOPE_TARGET',
  updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 6. CAPACITY EVALUATION AUDIT LOG
CREATE TABLE IF NOT EXISTS v70_capacity_evaluations (
  id                              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  hardware_sku                    TEXT NOT NULL REFERENCES v70_hardware_platforms(sku) ON DELETE RESTRICT,
  node_count                      INTEGER NOT NULL CHECK (node_count BETWEEN 1 AND 10000),
  uplink_redundancy               INTEGER NOT NULL CHECK (uplink_redundancy BETWEEN 1 AND 5),
  solar_backup_hours              NUMERIC(6, 2) NOT NULL CHECK (solar_backup_hours BETWEEN 0 AND 168),
  region_count                    INTEGER NOT NULL CHECK (region_count BETWEEN 1 AND 5),
  effective_bonded_gbps           NUMERIC(14, 2) NOT NULL CHECK (effective_bonded_gbps >= 0),
  target_availability_pct         NUMERIC(7, 4) NOT NULL,
  required_battery_kwh            NUMERIC(14, 2) NOT NULL CHECK (required_battery_kwh >= 0),
  odm_escrow_deposit_zar          NUMERIC(16, 2) NOT NULL CHECK (odm_escrow_deposit_zar >= 0),
  founder_out_of_pocket_capex_zar NUMERIC(12, 2) NOT NULL CHECK (founder_out_of_pocket_capex_zar = 0) DEFAULT 0,
  metric_type                     TEXT NOT NULL CHECK (metric_type = 'ESTIMATE') DEFAULT 'ESTIMATE',
  execution_mode                  TEXT NOT NULL CHECK (execution_mode = 'DRY_RUN_ONLY') DEFAULT 'DRY_RUN_ONLY',
  audit_hash                      CHAR(32) NOT NULL,
  evaluated_at                    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Seed 6 Firmware Blueprints (Idempotent)
INSERT INTO v70_firmware_blueprints (blueprint_code, name, layer, target_hardware, crypto_profile, maturity) VALUES
  ('FW-01-SECUREBOOT-PQC', 'Hybrid PQC Secure Boot & TPM 2.0 Root-of-Trust', 'BOOT', 'ARM64 / x86_64 Edge & Core', 'SHA3-512 + ECDSA-P384 (ML-DSA-87 roadmap)', 'CONCEPTUAL_RD'),
  ('FW-02-EBPF-XDP-CORE', 'Zero-Copy C/eBPF + AF_XDP Fast-Path Steerer', 'KERNEL_DATAPLANE', 'Linux 6.x+ Edge & Core', 'Signed BPF manifest (SHA3-512)', 'CONCEPTUAL_RD'),
  ('FW-03-MPTCP-CAKE-FEC', 'MPTCP v1 + CAKE AQM + Adaptive 0ms XOR / RS FEC', 'TRANSPORT', 'POF-1 1G–400G Nodes', 'ChaCha20-Poly1305 / AES-256-GCM', 'BLUEPRINT'),
  ('FW-04-TELEMETRY-100MS', '10 Hz (100ms) RF, Optical DOM & Solar BMS Daemon', 'TELEMETRY', 'All POF-1 & Solar Micro-DC', 'mTLS 1.3 + SHA-256 frame digest', 'BLUEPRINT'),
  ('FW-05-OTA-AB-ROLLBACK', 'Atomic A/B Dual-Partition Signed OTA Updater', 'OTA', 'OpenWrt / Embedded Linux', 'SHA3-512 + detached Ed25519/P-384', 'BLUEPRINT'),
  ('FW-06-OPENWRT-HARDENED', 'Hardened Reproducible Embedded OS Image Profile', 'OS_IMAGE', 'Residential / MDU / BPO CPE', 'dm-verity Merkle root SHA-256', 'BLUEPRINT')
ON CONFLICT (blueprint_code) DO NOTHING;

-- Seed 6 Software Planes (Idempotent)
INSERT INTO v70_software_planes (plane_code, name, domain, scale_target, repo_status, module_ref) VALUES
  ('SW-01-CELLULAR-MULTIREGION', 'Active-Active Multi-Region Cellular Architecture', 'Cloud & Data Infrastructure', '5 target regions (af-south-1 primary)', 'BLUEPRINT', 'infra/terraform/main.tf'),
  ('SW-02-AI-ORCHESTRATOR-V7', 'Multi-Model Sovereign AI Mesh & RBAC-Scoped RAG', 'AI & Decision Intelligence', 'Server Gemini cascade + optional local slots', 'LIVE_IN_REPO', 'server/src/ai/enterprise-foundation.ts'),
  ('SW-03-EVENT-FABRIC-LEDGER', 'Idempotent Event Fabric & Hash-Chained Ledger', 'Finance & Settlement', 'Non-custodial Track A/B • DRY_RUN_ONLY', 'LIVE_IN_REPO', 'server/src/ai/v48-sovereign-platform.ts'),
  ('SW-04-UNIVERSAL-PWA-NATIVE', 'Zero-Lock-In Cross-Platform Client Stack', 'Web, Desktop & Mobile UX', '20 HTML storefronts + PWA + Android Kotlin', 'LIVE_IN_REPO', 'public/pwa.js'),
  ('SW-05-ZERO-TRUST-IAM-PQC', 'Zero-Trust 10-Role IAM & 7-Word Opt-Out', 'Security & Compliance', '10 RBAC roles + 10 jurisdictions + 17 actions', 'LIVE_IN_REPO', 'server/src/middleware/auth.ts'),
  ('SW-06-AUTONOMOUS-SWARM-150', 'V70 Controlled 150-Bot Blueprint Swarm Spec', 'Automation & Operations', '115 V60 + 35 V70 blueprint bots', 'BLUEPRINT', 'server/src/ai/v70-super-maximum-architecture.ts')
ON CONFLICT (plane_code) DO NOTHING;

-- Seed 6 Hardware Platform Tiers (Idempotent)
INSERT INTO v70_hardware_platforms (sku, name, fabric_tier_gbps, form_factor, compute_spec, uplink_interfaces, estimated_power_watts, estimated_backup_kwh, odm_deposit_zar, target_monthly_zar, maturity) VALUES
  ('POF1-HOME-1G-V7', 'Switch POF-1 Home & MDU Node (1G)', 1, 'Desktop / Wall-Mount Fanless CPE', 'ARM64 Quad-Core 2.0 GHz • 2 GB RAM • TPM 2.0', 'GPON/2.5GbE + Wi-Fi 7 + Dual-SIM', 18, 0.45, 2999, 499, 'BLUEPRINT'),
  ('POF1-METRO-10G-V7', 'Switch POF-1 Metro & E-Band Hybrid Node (10G)', 10, 'IP67 Mast / 1U Half-Rack', 'ARM64 Octa-Core 2.4 GHz • 8 GB ECC • eBPF NIC', 'Dual 10G SFP+ XGS-PON + 60/80 GHz LOS', 65, 1.80, 14999, 4999, 'CONCEPTUAL_RD'),
  ('POF1-AGG-100G-V7', 'Switch POF-1 Metro Edge Aggregator (100G)', 100, '1U Carrier-Grade Rackmount', 'Server-Class • 64 GB ECC • PTP/SyncE + BMC', '4x 100G QSFP28 + 16x 25G SFP28', 380, 10.50, 125000, 69999, 'CONCEPTUAL_RD'),
  ('POF1-CORE-400G-DWDM', 'Switch POF-1 Coherent Core Switch (400G)', 400, '2U Carrier Core Chassis', 'Programmable ASIC • Dual Supervisors • HSM', '8x 400G QSFP-DD Coherent DWDM', 950, 26.00, 385000, 195000, 'CONCEPTUAL_RD'),
  ('SOLAR-MICRODC-72H', 'Off-Grid Solar & LiFePO4 Micro-Edge Rack', 25, 'IP65 Outdoor Cabinet', 'MPPT + 48V LiFePO4 BMS + Edge Shelf', 'Dual SFP28 + 5.8 GHz + LEO pass-through', 220, 16.00, 68500, 12999, 'CONCEPTUAL_RD'),
  ('LIFI-OPTICAL-ARRAY-V7', 'SwitchLiFi™ Indoor Optical Wireless Array', 2, 'Flush Ceiling Optical Transceiver', 'LED/IR optical DSP + PoE+ backhaul', '2.5GbE PoE+ + IEEE 802.11bb optical cell', 24, 0.60, 4999, 899, 'CONCEPTUAL_RD')
ON CONFLICT (sku) DO NOTHING;
