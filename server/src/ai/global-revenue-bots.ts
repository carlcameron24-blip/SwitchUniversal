/**
 * SWITCH UNIVERSAL GROUP — GLOBAL OMNI-INDUSTRY REVENUE BOT ENGINE v4.0
 *
 * Orchestrates all 42 lawful, precision-scored bot roles (30 squad bots + 12 cross-industry
 * penetration specialists) across all 9 operating entities, all 18 global industries,
 * and all 196 regional nodes (195 UN countries + Antarctica) across 7 continents.
 *
 * STRICT GOVERNANCE & HONESTY GUARDRAILS:
 * - Lawful corporate partner portals, RFPs/tenders, wholesale IXPs & opted-in channels ONLY.
 * - Zero unsolicited spam, zero scraped personal emails/phones, zero fake traffic/clicks.
 * - Every mission enters as PENDING_CONSENT (consentGiven = false, humanApprovalRequired = true).
 * - AUTONOMOUS_FINANCIAL_ACTIONS = BLOCKED. Every quote routes through HTTP 402 ESCROW_HOLD.
 * - Every revenue figure is strictly ESTIMATE / CONCEPTUAL R&D; settled baseline stays ACTUAL R0.00.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */

import crypto from 'node:crypto';
import {
  CONTINENT_HUBS,
  WORLDWIDE_ISP_NODES,
  type ContinentCode,
  type WorldwideIspNode,
} from '../data/worldwideIspDirectory.js';
import { BOT_COPYRIGHT, GROUP_SECTORS } from './group-lead-bots.js';

export const GLOBAL_BOT_TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';

export const OPT_OUT_KEYWORDS_7_LANG = [
  'stop',
  'unsubscribe',
  'opt out',
  'opt-out',
  'pare',
  'arreter',
  'stopp',
] as const;

export type RealizationMode = 'CONSERVATIVE' | 'BALANCED' | 'GROWTH';

const REALIZATION_RATES: Record<RealizationMode, { conversionRate: number; label: string; opCostRatio: number }> = {
  CONSERVATIVE: { conversionRate: 0.05, label: 'Conservative (5% funnel ESTIMATE)', opCostRatio: 0.34 },
  BALANCED: { conversionRate: 0.12, label: 'Balanced (12% funnel ESTIMATE)', opCostRatio: 0.28 },
  GROWTH: { conversionRate: 0.25, label: 'Growth Target (25% funnel ESTIMATE)', opCostRatio: 0.24 },
};

export interface GlobalBotRole {
  id: string;
  name: string;
  squadNumber: number;
  group: 'SQUAD_SPECIALIST' | 'CROSS_INDUSTRY_PENETRATION';
  specialty: string;
}

export const GLOBAL_BOT_ROLES_42: GlobalBotRole[] = [
  // Squad 1 (Carrier & Core Connectivity — 5)
  { id: 'bot-01', name: 'Apex-Carrier', squadNumber: 1, group: 'SQUAD_SPECIALIST', specialty: 'Wholesale ISP & Fibre Peering' },
  { id: 'bot-02', name: 'Relay-Prime', squadNumber: 1, group: 'SQUAD_SPECIALIST', specialty: '60 GHz & PtP Backhaul' },
  { id: 'bot-03', name: 'Trunk-Core', squadNumber: 1, group: 'SQUAD_SPECIALIST', specialty: 'IXP Interconnect & Transit' },
  { id: 'bot-04', name: 'Orbit-Link', squadNumber: 1, group: 'SQUAD_SPECIALIST', specialty: 'Hybrid WAN & Multi-Path Failover' },
  { id: 'bot-05', name: 'Fiber-Vanguard', squadNumber: 1, group: 'SQUAD_SPECIALIST', specialty: 'FTTH & Open-Access Reseller' },
  // Squad 2 (Commerce, Escrow & FinTech — 5)
  { id: 'bot-06', name: 'Escrow-Scout', squadNumber: 2, group: 'SQUAD_SPECIALIST', specialty: 'HTTP 402 & Safe-Escrow 2.0' },
  { id: 'bot-07', name: 'Merchant-Pulse', squadNumber: 2, group: 'SQUAD_SPECIALIST', specialty: 'E-Commerce & Marketplace Partners' },
  { id: 'bot-08', name: 'Rail-Sync', squadNumber: 2, group: 'SQUAD_SPECIALIST', specialty: '45-Currency Payment Rails' },
  { id: 'bot-09', name: 'Trade-Guard', squadNumber: 2, group: 'SQUAD_SPECIALIST', specialty: 'AML/FSP Compliance Referral' },
  { id: 'bot-10', name: 'MDU-Bridge', squadNumber: 2, group: 'SQUAD_SPECIALIST', specialty: 'Bulk MDU & Estate Billing' },
  // Squad 3 (AI, Cloud & Matrix GPT — 5)
  { id: 'bot-11', name: 'Matrix-Node', squadNumber: 3, group: 'SQUAD_SPECIALIST', specialty: 'Enterprise AI Studio Licensing' },
  { id: 'bot-12', name: 'Model-Router', squadNumber: 3, group: 'SQUAD_SPECIALIST', specialty: 'Multi-Model API Distribution' },
  { id: 'bot-13', name: 'Edge-Synth', squadNumber: 3, group: 'SQUAD_SPECIALIST', specialty: 'Edge Compute & Workers AI' },
  { id: 'bot-14', name: 'Cloud-Bridge', squadNumber: 3, group: 'SQUAD_SPECIALIST', specialty: 'Hyperscaler Co-Sell Programs' },
  { id: 'bot-15', name: 'Prompt-Guard', squadNumber: 3, group: 'SQUAD_SPECIALIST', specialty: 'AI Safety & Compliance Gate' },
  // Squad 4 (Global Mobility, Sat & Travel — 5)
  { id: 'bot-16', name: 'Voyage-Sync', squadNumber: 4, group: 'SQUAD_SPECIALIST', specialty: 'Travel API & Hospitality Bundles' },
  { id: 'bot-17', name: 'ESIM-Pilot', squadNumber: 4, group: 'SQUAD_SPECIALIST', specialty: 'GSMA SGP.22 eSIM Distribution' },
  { id: 'bot-18', name: 'Orbit-Scout', squadNumber: 4, group: 'SQUAD_SPECIALIST', specialty: 'Multi-Orbit LEO/MEO Partnerships' },
  { id: 'bot-19', name: 'Aero-Link', squadNumber: 4, group: 'SQUAD_SPECIALIST', specialty: 'Aviation Connectivity Referrals' },
  { id: 'bot-20', name: 'Maritime-Hub', squadNumber: 4, group: 'SQUAD_SPECIALIST', specialty: 'Maritime & Port Comms' },
  // Squad 5 (BPO, CX & SLA Operations — 5)
  { id: 'bot-21', name: 'Care-Sentinel', squadNumber: 5, group: 'SQUAD_SPECIALIST', specialty: '24/7 Omnichannel Support Pods' },
  { id: 'bot-22', name: 'SLA-Pilot', squadNumber: 5, group: 'SQUAD_SPECIALIST', specialty: 'Enterprise SLA & BPO Export' },
  { id: 'bot-23', name: 'CX-Vector', squadNumber: 5, group: 'SQUAD_SPECIALIST', specialty: 'Contact Centre Transformation' },
  { id: 'bot-24', name: 'QA-Beacon', squadNumber: 5, group: 'SQUAD_SPECIALIST', specialty: 'Human-in-the-Loop QA Audits' },
  { id: 'bot-25', name: 'Desk-Prime', squadNumber: 5, group: 'SQUAD_SPECIALIST', specialty: 'ITSM & Tier-2 Escalation Desks' },
  // Squad 6 (Energy, Smart Infra & R&D — 5)
  { id: 'bot-26', name: 'Shield-Grid', squadNumber: 6, group: 'SQUAD_SPECIALIST', specialty: 'Zero-Trust & Anti-Rollback Audits' },
  { id: 'bot-27', name: 'Mesh-Architect', squadNumber: 6, group: 'SQUAD_SPECIALIST', specialty: 'Solar Community Mesh Design' },
  { id: 'bot-28', name: 'LiFi-Lab', squadNumber: 6, group: 'SQUAD_SPECIALIST', specialty: 'IEEE 802.11bb Indoor Optical' },
  { id: 'bot-29', name: 'Photon-Relay', squadNumber: 6, group: 'SQUAD_SPECIALIST', specialty: 'FSO & Optical Research Alliances' },
  { id: 'bot-30', name: 'Microgrid-Ops', squadNumber: 6, group: 'SQUAD_SPECIALIST', specialty: 'Solar Microgrid & Inverter Ops' },
  // Cross-Industry Precision Penetration Specialists (12)
  { id: 'bot-31', name: 'Gov-Tender-Scanner', squadNumber: 1, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Public RFP & Municipal Broadband Portals' },
  { id: 'bot-32', name: 'Health-Link-Lead', squadNumber: 6, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Telemedicine & RF-Quiet Clinic LiFi' },
  { id: 'bot-33', name: 'Edu-Campus-Bridge', squadNumber: 6, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'NREN, Schools & Campus Wi-Fi' },
  { id: 'bot-34', name: 'Mining-IoT-Ranger', squadNumber: 4, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Industrial, Mining & Remote Site WAN' },
  { id: 'bot-35', name: 'Agri-Solar-Mesh', squadNumber: 6, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'AgriTech, Water & Off-Grid Farm Mesh' },
  { id: 'bot-36', name: 'Media-Stage-Scout', squadNumber: 3, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Streaming, Creators & Event Uplinks' },
  { id: 'bot-37', name: 'Retail-Branch-Sync', squadNumber: 1, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Multi-Site Retail & Franchise Failover' },
  { id: 'bot-38', name: 'Hospitality-Pass', squadNumber: 4, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Hotels, Guest Wi-Fi & Travel eSIM' },
  { id: 'bot-39', name: 'Insure-Broker-Gate', squadNumber: 2, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Authorised Embedded Insurance Referrals' },
  { id: 'bot-40', name: 'FX-Compliance-Desk', squadNumber: 2, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Cross-Border Settlement & Reconciliation' },
  { id: 'bot-41', name: 'Treaty-Polar-Ops', squadNumber: 4, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Antarctic Treaty & Research Satcom' },
  { id: 'bot-42', name: 'Revenue-QA-Auditor', squadNumber: 5, group: 'CROSS_INDUSTRY_PENETRATION', specialty: 'Consent, Opt-Out & Double-Entry Verification' },
];

export interface IndustryVertical {
  code: string;
  name: string;
  primaryEntity: string;
  coSellEntities: number;
  leadBotName: string;
  squadNumber: number;
  baseDealZar: number;
  grossMarginPct: number;
  lawfulChannelMethod: string;
  preferredGeographies: string[];
  offerBlueprint: string;
}

export const GLOBAL_INDUSTRIES_18: IndustryVertical[] = [
  { code: 'TELECOM_ISP', name: 'Telecoms, Wholesale ISPs & MVNOs', primaryEntity: 'SWITCH_CORE', coSellEntities: 4, leadBotName: 'Apex-Carrier', squadNumber: 1, baseDealZar: 55_000, grossMarginPct: 68, lawfulChannelMethod: 'Official carrier peering & wholesale partner portal', preferredGeographies: ['COASTAL_HUB', 'URBAN_FIBRE'], offerBlueprint: 'POF-1 Omni-Bond Wholesale + AS329000 eSIM Transit' },
  { code: 'SMART_ESTATES_MDU', name: 'Enterprise Fibre, 60 GHz & MDUs', primaryEntity: 'ILLUMINATED_CONNECT', coSellEntities: 3, leadBotName: 'MDU-Bridge', squadNumber: 2, baseDealZar: 42_000, grossMarginPct: 62, lawfulChannelMethod: 'Body-corporate / HOA & estate developer tender desk', preferredGeographies: ['URBAN_FIBRE', 'COASTAL_HUB'], offerBlueprint: 'Bulk MDU Fibre + 60 GHz Relay + Switch-Guard™' },
  { code: 'GLOBAL_BPO_CX', name: 'Global BPO, Call Centres & CX', primaryEntity: 'SWITCH_CARE_BPO', coSellEntities: 4, leadBotName: 'SLA-Pilot', squadNumber: 5, baseDealZar: 79_999, grossMarginPct: 58, lawfulChannelMethod: 'Industry association (BPESA/GBS) & CX partner program', preferredGeographies: ['COASTAL_HUB', 'URBAN_FIBRE'], offerBlueprint: '24/7 Hybrid AI + Human BPO Export Pod (Zero-Downtime WAN)' },
  { code: 'CLOUD_AI_DEV', name: 'Cloud, Hyperscalers & AI Studios', primaryEntity: 'SWITCH_GPT_MATRIX', coSellEntities: 4, leadBotName: 'Cloud-Bridge', squadNumber: 3, baseDealZar: 65_000, grossMarginPct: 78, lawfulChannelMethod: 'Official cloud marketplace & ISV co-sell listing', preferredGeographies: ['URBAN_FIBRE', 'COASTAL_HUB'], offerBlueprint: 'Matrix GPT™ Enterprise Multi-Model API & Edge Gateway' },
  { code: 'FINTECH_PAYMENTS', name: 'Banking, FinTech & Payment Rails', primaryEntity: 'SWITCH_WEALTH', coSellEntities: 3, leadBotName: 'Rail-Sync', squadNumber: 2, baseDealZar: 48_000, grossMarginPct: 74, lawfulChannelMethod: 'Authorised FSP & payment-gateway partner onboarding', preferredGeographies: ['URBAN_FIBRE', 'COASTAL_HUB'], offerBlueprint: '45-Currency Checkout Referral + HTTP 402 Escrow Rail' },
  { code: 'ECOMMERCE_LOGISTICS', name: 'E-Commerce, Marketplaces & Couriers', primaryEntity: 'SWITCH_LIST', coSellEntities: 4, leadBotName: 'Merchant-Pulse', squadNumber: 2, baseDealZar: 32_000, grossMarginPct: 72, lawfulChannelMethod: 'App-store partner directory & developer API portal', preferredGeographies: ['URBAN_FIBRE', 'COASTAL_HUB'], offerBlueprint: 'Safe-Escrow 2.0 + Proof-of-Delivery Release Hook' },
  { code: 'TRAVEL_AVIATION_MARITIME', name: 'Travel, Aviation & Maritime', primaryEntity: 'SWITCH_VOYAGE_INSURE', coSellEntities: 4, leadBotName: 'Voyage-Sync', squadNumber: 4, baseDealZar: 75_000, grossMarginPct: 66, lawfulChannelMethod: 'Official GDS/affiliate API & maritime reseller desk', preferredGeographies: ['COASTAL_HUB', 'ISLAND_ARCHIPELAGO'], offerBlueprint: '195-Country eSIM Pass + Multi-Orbit Mobility Pack' },
  { code: 'INSURANCE_REFERRAL', name: 'Insurance (Authorised Brokers Only)', primaryEntity: 'SWITCH_VOYAGE_INSURE', coSellEntities: 2, leadBotName: 'Insure-Broker-Gate', squadNumber: 2, baseDealZar: 45_000, grossMarginPct: 80, lawfulChannelMethod: 'Licensed broker API & affirmative-consent referral', preferredGeographies: ['URBAN_FIBRE', 'COASTAL_HUB'], offerBlueprint: 'Embedded Device & Travel Protection Referral Engine' },
  { code: 'ENERGY_SOLAR_MICROGRID', name: 'Energy, Solar Microgrids & Inverters', primaryEntity: 'ILLUMINATED_CONNECT', coSellEntities: 3, leadBotName: 'Microgrid-Ops', squadNumber: 6, baseDealZar: 55_000, grossMarginPct: 54, lawfulChannelMethod: 'OEM distributor & EcoXpert installer partner portal', preferredGeographies: ['INLAND_MESH', 'ISLAND_ARCHIPELAGO', 'COASTAL_HUB'], offerBlueprint: 'Solar-Backed Mesh Power + Telemetry Automation' },
  { code: 'SMART_BUILDINGS_IOT', name: 'Smart Buildings, PropTech & IoT', primaryEntity: 'ILLUMINATED_CONNECT', coSellEntities: 4, leadBotName: 'Mesh-Architect', squadNumber: 6, baseDealZar: 49_000, grossMarginPct: 60, lawfulChannelMethod: 'Systems-integrator & facility-management RFP portal', preferredGeographies: ['URBAN_FIBRE', 'COASTAL_HUB'], offerBlueprint: 'SIO-ENERGY-GRID + Multi-WAN Building Resilience' },
  { code: 'HEALTHCARE_TELEMED', name: 'Healthcare, Clinics & Telemedicine', primaryEntity: 'SWITCH_RESEARCH', coSellEntities: 3, leadBotName: 'Health-Link-Lead', squadNumber: 6, baseDealZar: 38_000, grossMarginPct: 64, lawfulChannelMethod: 'Hospital procurement & accredited health-tech registry', preferredGeographies: ['URBAN_FIBRE', 'INLAND_MESH'], offerBlueprint: 'RF-Quiet SwitchLiFi™ + Zero-Drop Telemed WAN' },
  { code: 'EDUCATION_RESEARCH', name: 'Education, Universities & NRENs', primaryEntity: 'SWITCH_RESEARCH', coSellEntities: 3, leadBotName: 'Edu-Campus-Bridge', squadNumber: 6, baseDealZar: 40_000, grossMarginPct: 61, lawfulChannelMethod: 'Public research backbone & university grant portal', preferredGeographies: ['URBAN_FIBRE', 'INLAND_MESH'], offerBlueprint: 'Campus Bonded Mesh + Optical/LiFi Lab Alliance' },
  { code: 'GOVERNMENT_MUNICIPAL', name: 'Government & Municipal Inclusion', primaryEntity: 'SWITCH_CORE', coSellEntities: 5, leadBotName: 'Gov-Tender-Scanner', squadNumber: 1, baseDealZar: 90_000, grossMarginPct: 52, lawfulChannelMethod: 'Official public e-tender & municipal RFP portals', preferredGeographies: ['COASTAL_HUB', 'INLAND_MESH', 'ISLAND_ARCHIPELAGO'], offerBlueprint: 'Solar Community Mesh + Sovereign Audit Dashboard' },
  { code: 'MINING_MANUFACTURING', name: 'Mining, Manufacturing & Industry 4.0', primaryEntity: 'AETHER_NET', coSellEntities: 4, leadBotName: 'Mining-IoT-Ranger', squadNumber: 4, baseDealZar: 85_000, grossMarginPct: 59, lawfulChannelMethod: 'Enterprise vendor registration & EPC partner desk', preferredGeographies: ['INLAND_MESH', 'COASTAL_HUB'], offerBlueprint: 'Private Multi-Orbit + 5.8 GHz Rugged Site WAN' },
  { code: 'MEDIA_CREATORS_EVENTS', name: 'Media, Streaming & Live Events', primaryEntity: 'SWITCH_CORE', coSellEntities: 3, leadBotName: 'Media-Stage-Scout', squadNumber: 3, baseDealZar: 28_000, grossMarginPct: 76, lawfulChannelMethod: 'Creator program, broadcast guild & event organizer hub', preferredGeographies: ['URBAN_FIBRE', 'COASTAL_HUB'], offerBlueprint: 'SwitchStage™ Subscriptions + Bonded Live Uplink' },
  { code: 'AGRITECH_WATER_RURAL', name: 'AgriTech, Water & Off-Grid Farms', primaryEntity: 'ILLUMINATED_CONNECT', coSellEntities: 3, leadBotName: 'Agri-Solar-Mesh', squadNumber: 6, baseDealZar: 26_000, grossMarginPct: 57, lawfulChannelMethod: 'Agricultural co-op & rural solar distributor network', preferredGeographies: ['INLAND_MESH', 'ISLAND_ARCHIPELAGO'], offerBlueprint: '5.8 GHz Solar Mesh + Telemetry + USSD Alerts' },
  { code: 'RETAIL_HOSPITALITY_SME', name: 'Retail, Franchises & Hospitality', primaryEntity: 'SWITCH_CORE', coSellEntities: 4, leadBotName: 'Retail-Branch-Sync', squadNumber: 1, baseDealZar: 24_000, grossMarginPct: 69, lawfulChannelMethod: 'Franchise association & POS reseller onboarding', preferredGeographies: ['URBAN_FIBRE', 'COASTAL_HUB', 'ISLAND_ARCHIPELAGO'], offerBlueprint: 'Multi-Site Failover + Guest Wi-Fi + eSIM Upsell' },
  { code: 'AEROSPACE_POLAR_SAT', name: 'Satellite, Aerospace & Polar Treaty', primaryEntity: 'AETHER_NET', coSellEntities: 3, leadBotName: 'Treaty-Polar-Ops', squadNumber: 4, baseDealZar: 95_000, grossMarginPct: 63, lawfulChannelMethod: 'Authorised satellite consortium & research treaty desk', preferredGeographies: ['POLAR_RESEARCH', 'ISLAND_ARCHIPELAGO', 'INLAND_MESH'], offerBlueprint: 'AETHER-NeT Polar LEO + Solar Autonomous Backup' },
];

const WAVE_SCORE_BONUS: Record<string, number> = {
  WAVE_1_PILOT: 18,
  WAVE_2_EXPANSION: 12,
  WAVE_3_GLOBAL: 6,
  WAVE_4_TREATY_RESEARCH: 10,
};

function clamp(v: number, lo: number, hi: number): number {
  return Math.max(lo, Math.min(hi, v));
}

function roundZar(v: number): number {
  return Math.round(v);
}

export function scoreGlobalBotOpportunity(input: {
  iso2: string;
  industryCode: string;
  mode?: string;
}) {
  const iso = String(input.iso2 || '').trim().toUpperCase();
  const node = WORLDWIDE_ISP_NODES.find((n) => n.iso2 === iso);
  if (!node) {
    return { valid: false as const, statusCode: 404, error: `Unknown ISO-2 country/zone code: '${iso}'.` };
  }
  const indCode = String(input.industryCode || '').trim().toUpperCase();
  const industry = GLOBAL_INDUSTRIES_18.find((i) => i.code === indCode);
  if (!industry) {
    return {
      valid: false as const,
      statusCode: 400,
      error: `Unknown industryCode '${indCode}'. Valid codes: ${GLOBAL_INDUSTRIES_18.map((i) => i.code).join(', ')}.`,
    };
  }

  const modeKey = String(input.mode || 'BALANCED').trim().toUpperCase() as RealizationMode;
  const mode: RealizationMode = Object.prototype.hasOwnProperty.call(REALIZATION_RATES, modeKey) ? modeKey : 'BALANCED';
  const rCfg = REALIZATION_RATES[mode];

  // Precision Fit Score (0–100 deterministic model)
  const geoFit = industry.preferredGeographies.includes(node.geography) ? 24 : 12;
  const regFit = node.regulator !== 'REQUIRES_LOCAL_TYPE_APPROVAL' ? 20 : 9;
  const waveFit = WAVE_SCORE_BONUS[node.wave] ?? 6;
  const bearerFit = Math.min(20, node.recommendedBearers.length * 3);
  const crossSellFit = Math.min(18, industry.coSellEntities * 4);
  const precisionScore = clamp(geoFit + regFit + waveFit + bearerFit + crossSellFit, 0, 100);

  // Deal & Funnel Math (Strictly labeled ESTIMATE)
  const scoreMultiplier = 0.65 + (precisionScore / 100) * 0.7;
  const grossPipelineEstZar = roundZar(industry.baseDealZar * scoreMultiplier);
  const demandAdjustedEstZar = roundZar(grossPipelineEstZar * rCfg.conversionRate);
  const grossProfitEstZar = roundZar(demandAdjustedEstZar * (industry.grossMarginPct / 100));
  const operatingCostEstZar = roundZar(demandAdjustedEstZar * rCfg.opCostRatio * 0.55);
  const netContributionEstZar = grossProfitEstZar - operatingCostEstZar;

  const entity = GROUP_SECTORS.find((s) => s.code === industry.primaryEntity);
  const digest = crypto
    .createHash('sha256')
    .update(`${node.iso2}|${industry.code}|${mode}|${precisionScore}|${demandAdjustedEstZar}|PENDING_CONSENT`)
    .digest('hex')
    .slice(0, 32);

  return {
    valid: true as const,
    statusCode: 200,
    copyright: BOT_COPYRIGHT,
    tagline: GLOBAL_BOT_TAGLINE,
    missionId: `MIS-${node.iso2}-${industry.code.slice(0, 5)}-${digest.slice(0, 6).toUpperCase()}`,
    metricType: 'ESTIMATE' as const,
    classification: 'CONCEPTUAL R&D' as const,
    settledRevenueBaseline: 'ACTUAL R0.00',
    mode,
    modeLabel: rCfg.label,
    precisionScore,
    scoreBreakdown: { geoFit, regFit, waveFit, bearerFit, crossSellFit },
    country: {
      iso2: node.iso2,
      name: node.name,
      continentCode: node.continentCode,
      continentName: node.continentName,
      currency: node.currency,
      regulator: node.regulator,
      wave: node.wave,
      geography: node.geography,
      bearerCount: node.recommendedBearers.length,
    },
    industry: {
      code: industry.code,
      name: industry.name,
      primaryEntity: industry.primaryEntity,
      primaryEntityName: entity?.displayName || industry.primaryEntity,
      coSellEntities: industry.coSellEntities,
      offerBlueprint: industry.offerBlueprint,
      lawfulChannelMethod: industry.lawfulChannelMethod,
    },
    assignedBot: {
      name: industry.leadBotName,
      squadNumber: industry.squadNumber,
    },
    economicsEstimate: {
      grossPipelineEstZar,
      funnelConversionPct: Math.round(rCfg.conversionRate * 100),
      demandAdjustedMonthlyEstZar: demandAdjustedEstZar,
      grossMarginEstPct: industry.grossMarginPct,
      grossProfitEstZar,
      operatingCostEstZar,
      netContributionEstZar,
      localCurrencyCode: node.currency,
      note: 'ESTIMATE only — realized revenue posts strictly as ACTUAL R0.00 until cleared provider settlement receipts verify.',
    },
    governance: {
      consentGiven: false,
      consentStatus: 'PENDING_CONSENT' as const,
      humanApprovalRequired: true,
      autonomousFinancialActions: 'BLOCKED' as const,
      escrowGate: 'HTTP_402_ESCROW_HOLD' as const,
      typeApprovalRequired: true,
      preLicensedClaim: false,
      scrapedPersonalData: false,
      optOutKeywords: [...OPT_OUT_KEYWORDS_7_LANG],
      auditDigestSha256: digest,
    },
  };
}

export function getGlobalBotCatalog() {
  return {
    copyright: BOT_COPYRIGHT,
    tagline: GLOBAL_BOT_TAGLINE,
    engineName: 'Switch Universal Group — Global Omni-Industry Revenue Bot Engine v4.0',
    metricType: 'ESTIMATE' as const,
    classification: 'CONCEPTUAL R&D' as const,
    settledRevenueBaseline: 'ACTUAL R0.00',
    fundingStatus: 'TARGET_NOT_SECURED',
    fundingTargetZar: 2_500_000,
    totalBotRoles: GLOBAL_BOT_ROLES_42.length,
    squadSpecialistCount: GLOBAL_BOT_ROLES_42.filter((b) => b.group === 'SQUAD_SPECIALIST').length,
    crossIndustryAgentCount: GLOBAL_BOT_ROLES_42.filter((b) => b.group === 'CROSS_INDUSTRY_PENETRATION').length,
    totalOperatingEntities: GROUP_SECTORS.length,
    totalIndustries: GLOBAL_INDUSTRIES_18.length,
    totalContinents: CONTINENT_HUBS.length,
    totalRegionalNodes: WORLDWIDE_ISP_NODES.length,
    botRoles: GLOBAL_BOT_ROLES_42,
    industries: GLOBAL_INDUSTRIES_18,
    guardrails: {
      consentDefault: 'PENDING_CONSENT',
      humanApprovalRequired: true,
      autonomousFinancialActions: 'BLOCKED',
      escrowGate: 'HTTP_402_ESCROW_HOLD',
      scrapedPersonalData: false,
      optOutKeywords: [...OPT_OUT_KEYWORDS_7_LANG],
    },
  };
}

export function computeContinentRevenueMatrix(modeInput?: string) {
  const modeKey = String(modeInput || 'BALANCED').trim().toUpperCase() as RealizationMode;
  const mode: RealizationMode = Object.prototype.hasOwnProperty.call(REALIZATION_RATES, modeKey) ? modeKey : 'BALANCED';

  const continents = CONTINENT_HUBS.map((hub) => {
    const nodes = WORLDWIDE_ISP_NODES.filter((n) => n.continentCode === hub.code);
    let grossPipelineZar = 0;
    let demandAdjZar = 0;
    let netContributionZar = 0;
    const indTotals = new Map<string, number>();

    // Evaluate every node across its top-3 best-fit industries for an honest portfolio ESTIMATE
    for (const node of nodes) {
      const candidates = GLOBAL_INDUSTRIES_18
        .map((ind) => scoreGlobalBotOpportunity({ iso2: node.iso2, industryCode: ind.code, mode }))
        .filter((r): r is Extract<ReturnType<typeof scoreGlobalBotOpportunity>, { valid: true }> => r.valid)
        .sort((a, b) => b.precisionScore - a.precisionScore)
        .slice(0, 3);

      for (const c of candidates) {
        grossPipelineZar += c.economicsEstimate.grossPipelineEstZar;
        demandAdjZar += c.economicsEstimate.demandAdjustedMonthlyEstZar;
        netContributionZar += c.economicsEstimate.netContributionEstZar;
        indTotals.set(c.industry.code, (indTotals.get(c.industry.code) || 0) + c.economicsEstimate.demandAdjustedMonthlyEstZar);
      }
    }

    const topIndustries = Array.from(indTotals.entries())
      .sort((a, b) => b[1] - a[1])
      .slice(0, 3)
      .map(([code, estZar]) => ({ code, estZar }));

    return {
      continentCode: hub.code,
      continentName: hub.name,
      regionalNodes: nodes.length,
      missionsModeled: nodes.length * 3,
      grossPipelineEstZar: grossPipelineZar,
      demandAdjustedMonthlyEstZar: demandAdjZar,
      netContributionEstZar: netContributionZar,
      topIndustries,
      status: 'BLUEPRINT_PENDING_LOCAL_APPROVAL' as const,
    };
  });

  const totals = continents.reduce(
    (acc, c) => ({
      regionalNodes: acc.regionalNodes + c.regionalNodes,
      missionsModeled: acc.missionsModeled + c.missionsModeled,
      grossPipelineEstZar: acc.grossPipelineEstZar + c.grossPipelineEstZar,
      demandAdjustedMonthlyEstZar: acc.demandAdjustedMonthlyEstZar + c.demandAdjustedMonthlyEstZar,
      netContributionEstZar: acc.netContributionEstZar + c.netContributionEstZar,
    }),
    { regionalNodes: 0, missionsModeled: 0, grossPipelineEstZar: 0, demandAdjustedMonthlyEstZar: 0, netContributionEstZar: 0 }
  );

  return {
    copyright: BOT_COPYRIGHT,
    tagline: GLOBAL_BOT_TAGLINE,
    metricType: 'ESTIMATE' as const,
    classification: 'CONCEPTUAL R&D' as const,
    mode,
    modeLabel: REALIZATION_RATES[mode].label,
    settledRevenueBaseline: 'ACTUAL R0.00',
    totals,
    continents,
    disclaimer:
      'Portfolio funnel ESTIMATE modeling top-3 best-fit lawful industry channels per country/zone. Not guaranteed or settled revenue. Settled baseline remains ACTUAL R0.00.',
  };
}

export function deployGlobalBotCampaign(input: {
  continent?: string;
  industry?: string;
  mode?: string;
  maxMissions?: number;
}) {
  const cont = String(input.continent || 'ALL').trim().toUpperCase();
  const ind = String(input.industry || 'ALL').trim().toUpperCase();
  const modeKey = String(input.mode || 'BALANCED').trim().toUpperCase() as RealizationMode;
  const mode: RealizationMode = Object.prototype.hasOwnProperty.call(REALIZATION_RATES, modeKey) ? modeKey : 'BALANCED';
  const maxMissions = clamp(Math.floor(Number(input.maxMissions) || 24), 1, 60);

  const validContinents = new Set(['ALL', ...CONTINENT_HUBS.map((h) => h.code)]);
  if (!validContinents.has(cont)) {
    return { valid: false as const, statusCode: 400, error: `Unknown continent '${cont}'. Use ALL or AF/AS/EU/NA/OC/SA/AQ.` };
  }
  const validIndustries = new Set(['ALL', ...GLOBAL_INDUSTRIES_18.map((i) => i.code)]);
  if (!validIndustries.has(ind)) {
    return { valid: false as const, statusCode: 400, error: `Unknown industry '${ind}'.` };
  }

  const targetNodes: WorldwideIspNode[] = cont === 'ALL'
    ? WORLDWIDE_ISP_NODES
    : WORLDWIDE_ISP_NODES.filter((n) => n.continentCode === (cont as ContinentCode));

  const targetIndustries = ind === 'ALL'
    ? GLOBAL_INDUSTRIES_18
    : GLOBAL_INDUSTRIES_18.filter((i) => i.code === ind);

  // Pick highest-wave priority nodes per continent so ALL selected continents appear cleanly
  const prioritizedNodes = [...targetNodes].sort((a, b) => {
    const wa = WAVE_SCORE_BONUS[a.wave] ?? 0;
    const wb = WAVE_SCORE_BONUS[b.wave] ?? 0;
    return wb - wa;
  });

  const sampleCap = cont === 'ALL' ? 42 : prioritizedNodes.length;
  const workingNodes = prioritizedNodes.slice(0, sampleCap);
  const scored: Array<Extract<ReturnType<typeof scoreGlobalBotOpportunity>, { valid: true }>> = [];

  for (const node of workingNodes) {
    const perNode = ind === 'ALL'
      ? targetIndustries.slice(0, 2) // broad coverage without explosion
      : targetIndustries;
    for (const industry of perNode) {
      const s = scoreGlobalBotOpportunity({ iso2: node.iso2, industryCode: industry.code, mode });
      if (s.valid) scored.push(s);
    }
  }

  scored.sort((a, b) => b.precisionScore - a.precisionScore || b.economicsEstimate.netContributionEstZar - a.economicsEstimate.netContributionEstZar);

  // Round-robin diversify by continent when ALL selected so all 7 continents get represented
  let chosen = scored.slice(0, maxMissions);
  if (cont === 'ALL' && scored.length > maxMissions) {
    const buckets = new Map<string, typeof scored>();
    for (const m of scored) {
      const list = buckets.get(m.country.continentCode) || [];
      list.push(m);
      buckets.set(m.country.continentCode, list);
    }
    const lists = Array.from(buckets.values());
    const result: typeof scored = [];
    let round = 0;
    while (result.length < maxMissions) {
      let added = false;
      for (const l of lists) {
        if (round < l.length && result.length < maxMissions) {
          result.push(l[round]);
          added = true;
        }
      }
      if (!added) break;
      round++;
    }
    chosen = result;
  }

  const totalGrossPipelineEstZar = chosen.reduce((a, m) => a + m.economicsEstimate.grossPipelineEstZar, 0);
  const totalDemandAdjEstZar = chosen.reduce((a, m) => a + m.economicsEstimate.demandAdjustedMonthlyEstZar, 0);
  const totalNetEstZar = chosen.reduce((a, m) => a + m.economicsEstimate.netContributionEstZar, 0);

  return {
    valid: true as const,
    statusCode: 200,
    schema: 'switch-global-revenue-bots/v4',
    copyright: BOT_COPYRIGHT,
    tagline: GLOBAL_BOT_TAGLINE,
    batchId: `gbot-${crypto.randomBytes(4).toString('hex')}`,
    metricType: 'ESTIMATE' as const,
    classification: 'CONCEPTUAL R&D' as const,
    settledRevenueBaseline: 'ACTUAL R0.00',
    mode,
    continentFilter: cont,
    industryFilter: ind,
    missionCount: chosen.length,
    continentsCovered: Array.from(new Set(chosen.map((m) => m.country.continentCode))),
    totalGrossPipelineEstZar,
    totalDemandAdjustedMonthlyEstZar: totalDemandAdjEstZar,
    totalNetContributionEstZar: totalNetEstZar,
    guardrails: {
      consentDefault: 'PENDING_CONSENT',
      humanApprovalRequired: true,
      autonomousFinancialActions: 'BLOCKED',
      escrowGate: 'HTTP_402_ESCROW_HOLD',
      scrapedPersonalData: false,
    },
    missions: chosen,
  };
}
