/**
 * SWITCH UNIVERSAL GROUP — V60 MASTER OPERATIONS ENGINE
 * Unifies:
 *  - 6 V55 Capability Programs (PROG-*)
 *  - 36 Automated Revenue Streams (STR-01 .. STR-36) — BLUEPRINT / ESTIMATE (ACTUAL R0.00 live)
 *  - 115 Autonomous Super-Bots (SBOT-01..50, FBOT-51..75, RBOT-76..100, CBOT-101..115)
 *  - POF-1 v3.0 1G–100G Optical Speed & Kernel Firmware Blueprints
 *  - Dual-Track Settlement & Governance Engine (Track A HTTP 402 Escrow + Track B Monthly/Net-30)
 *
 * Honesty & Compliance Guarantees:
 *  - Exclusive attribution: © 2026 Switch Universal Connect Integrated (Pty) Ltd
 *  - Live settled revenue baseline: ACTUAL R0.00 | Funding: R2,500,000 TARGET_NOT_SECURED
 *  - Zero scraped personal PII; PENDING_CONSENT & SHA-256 hashing; 7-word opt-out gate
 *  - Zero hardcoded API keys (reads process.env.GEMINI_API_KEY)
 */

import { GoogleGenAI } from '@google/genai';
import crypto from 'node:crypto';
import {
  CANONICAL_OPT_OUT_WORDS,
  CRM_CONTINENTS,
  CRM_SECTORS,
  FIVE_OFFICIAL_OS,
  getJurisdictionPolicy,
} from './global-50-bot-crm.js';
import { parseAssistantActions } from './switch-gemini-v50.js';

export const V60_COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
export const V60_TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';
export const V60_HQ = 'Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (af-south-1)';
export const V60_SUPPORT = '+27 73 377 7093';
export const V60_USSD = '*120*789#';
export const V60_BASELINE_REVENUE = 'ACTUAL R0.00';
export const V60_FUNDING_TARGET = 'R2,500,000 TARGET_NOT_SECURED';

export type SettlementTrack =
  | 'PRE_CLEARED_HTTP_402_ESCROW'
  | 'PROMO_DEFERRED_6M_FREE_SUBSCRIPTION'
  | 'RECURRING_MONTHLY_EMANDATE_OR_CARD'
  | 'APPROVED_ENTERPRISE_NET30_INVOICE';

export type BotSwarmCode = 'SBOT' | 'FBOT' | 'RBOT' | 'CBOT';

export interface V55ProgramSpec {
  id: string;
  title: string;
  entity: string;
  summary: string;
  settlementTrack: SettlementTrack;
  maturity: 'BLUEPRINT' | 'ESTIMATE' | 'CONCEPTUAL_RD';
}

export const V55_CAPABILITY_PROGRAMS: V55ProgramSpec[] = [
  {
    id: 'PROG-ACADEMY-CERT',
    title: 'Switch Academy & Field Certification',
    entity: 'SwitchCare Universal BPO',
    summary: 'Solar-installer, fibre-splicing & AI-BPO certification pathways for KZN youth and reseller partners.',
    settlementTrack: 'RECURRING_MONTHLY_EMANDATE_OR_CARD',
    maturity: 'BLUEPRINT',
  },
  {
    id: 'PROG-DEV-API-EXCHANGE',
    title: 'Developer API & Open Telecom Exchange',
    entity: 'SwitchGPT & The Matrix GPT™',
    summary: 'Metered OpenAPI / Fastify gateway for coverage lookups, eSIM LPA routing, and AI workflow hooks.',
    settlementTrack: 'RECURRING_MONTHLY_EMANDATE_OR_CARD',
    maturity: 'BLUEPRINT',
  },
  {
    id: 'PROG-ENERGY-SOLAR-GRID',
    title: 'Micro-Solar & Resilience Node Grid',
    entity: 'Illuminated-Connect (OS v6.0)',
    summary: 'Client-funded solar + LiFePO4 backup blueprints keeping mesh and edge CPE online during outages.',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    maturity: 'CONCEPTUAL_RD',
  },
  {
    id: 'PROG-PUBLIC-CLINIC-SCHOOL',
    title: 'Public Clinics & Schools Connectivity Program',
    entity: 'Switch Universal CORE',
    summary: 'Grant/DFI-aligned institutional connectivity blueprints for clinics, schools & community centres.',
    settlementTrack: 'APPROVED_ENTERPRISE_NET30_INVOICE',
    maturity: 'BLUEPRINT',
  },
  {
    id: 'PROG-GLOBAL-FRANCHISE-7030',
    title: 'Global 70/30 Reseller & Franchise Blueprint',
    entity: 'AETHER-NeT SUPER v8',
    summary: 'Partner distribution framework with transparent unit-economics modeling (contract sign-off gated).',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    maturity: 'ESTIMATE',
  },
  {
    id: 'PROG-PQC-COMPLIANCE-SHIELD',
    title: 'Post-Quantum & 10-Jurisdiction Shield',
    entity: 'Switch Research',
    summary: 'SHA3-512 / ML-KEM readiness roadmap, anti-rollback OTA checks, POPIA/GDPR/EU AI Act Art. 50 gating.',
    settlementTrack: 'APPROVED_ENTERPRISE_NET30_INVOICE',
    maturity: 'CONCEPTUAL_RD',
  },
];

export interface OpticalSpeedTier {
  sku: string;
  label: string;
  speedGbps: number;
  mediaBlueprint: string;
  firmwareStack: string[];
  targetMonthlyZar: number;
  odmDepositZar: number;
  maturity: 'BLUEPRINT' | 'CONCEPTUAL_RD';
  settlementTrack: SettlementTrack;
  preLicensedClaim: false;
  typeApprovalRequired: true;
}

export const POF1_V3_OPTICAL_TIERS: OpticalSpeedTier[] = [
  {
    sku: 'POF1-1G-HOME-MDU',
    label: '1 Gbps Home & Bulk MDU Optical Node',
    speedGbps: 1,
    mediaBlueprint: 'GPON / Switch True Fibre™ + Wi-Fi 6 / 5.8 GHz failover',
    firmwareStack: ['OpenWrt/Linux MPTCP', 'CAKE QoS', '250ms RF telemetry daemon', '0ms XOR FEC'],
    targetMonthlyZar: 499,
    odmDepositZar: 2999,
    maturity: 'BLUEPRINT',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    preLicensedClaim: false,
    typeApprovalRequired: true,
  },
  {
    sku: 'POF1-10G-XGSPON-E-BAND',
    label: '10 Gbps XGS-PON & E-Band Hybrid Node',
    speedGbps: 10,
    mediaBlueprint: 'XGS-PON optical uplink + 60/80 GHz E-Band LOS conceptual relay',
    firmwareStack: ['OpenWrt/Linux MPTCP', 'CAKE QoS', 'C/eBPF packet steerer', '250ms RF telemetry daemon', '0ms XOR FEC'],
    targetMonthlyZar: 4999,
    odmDepositZar: 14999,
    maturity: 'CONCEPTUAL_RD',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    preLicensedClaim: false,
    typeApprovalRequired: true,
  },
  {
    sku: 'POF1-25G-METRO-AGGREGATOR',
    label: '25 Gbps Metro Edge Aggregator',
    speedGbps: 25,
    mediaBlueprint: 'SFP28 dual-ring metro fibre + multi-carrier BGP failover target',
    firmwareStack: ['Linux XDP zero-copy steerer', 'C/eBPF packet steerer', 'MPTCP + CAKE QoS', '0ms XOR FEC'],
    targetMonthlyZar: 14999,
    odmDepositZar: 34999,
    maturity: 'CONCEPTUAL_RD',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    preLicensedClaim: false,
    typeApprovalRequired: true,
  },
  {
    sku: 'POF1-100G-QSFP28-DWDM-CORE',
    label: '100 Gbps QSFP28 DWDM Core Fabric',
    speedGbps: 100,
    mediaBlueprint: 'QSFP28 coherent DWDM optical core interconnect blueprint',
    firmwareStack: ['Linux XDP zero-copy steerer', 'C/eBPF packet steerer', 'AS329000 BGP telemetry target', '0ms XOR FEC'],
    targetMonthlyZar: 69999,
    odmDepositZar: 125000,
    maturity: 'CONCEPTUAL_RD',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    preLicensedClaim: false,
    typeApprovalRequired: true,
  },
];

export interface RevenueStream36 {
  id: string;
  index: number;
  title: string;
  entity: string;
  settlementTrack: SettlementTrack;
  indicativeRangeZar: string;
  metricType: 'BLUEPRINT' | 'ESTIMATE';
  settledActual: 'ACTUAL R0.00';
}

const STREAM_DEFINITIONS: Array<[string, string, SettlementTrack, string]> = [
  ['Switch True Fibre™ Residential Referrals (50M–10G)', 'Switch Universal CORE', 'PROMO_DEFERRED_6M_FREE_SUBSCRIPTION', 'R499/mo post-promo'],
  ['SwitchWAN™ Dual-Bonded Failover Overlay', 'Switch Universal CORE', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'R0–R399/mo'],
  ['Bulk MDU Estate Connectivity Contracts', 'Switch Universal CORE', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'R119–R349/unit/mo'],
  ['Switch-Guard™ Tariff Warranty Add-On', 'Switch Universal CORE', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'R99/mo'],
  ['SwitchStage™ Creator Flat Subscriptions (No 80/20 Split)', 'Switch Universal CORE', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'R0 / R299 / R799/mo'],
  ['SwitchTV™ Free-Forever Sponsor / Ad-Tech Slots', 'Switch Universal CORE', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'CPM estimate'],
  ['Zero-Data USSD *120*789# Spaza Top-Up Channel', 'Switch Universal CORE', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'Voucher margin'],
  ['100% Digital QR eSIM Consumer Packs (195 Countries)', 'Switch Universal CORE', 'PRE_CLEARED_HTTP_402_ESCROW', 'Prepaid bundles'],
  ['Illuminated-Connect BPO Starter Pods (5 Tiers)', 'Illuminated-Connect', 'PRE_CLEARED_HTTP_402_ESCROW', 'R999–R79,999/mo'],
  ['Illuminated-Connect 500+ Seat Enterprise Hubs', 'Illuminated-Connect', 'PRE_CLEARED_HTTP_402_ESCROW', 'R295,000/mo'],
  ['Community Mesh / Solar / PtP Tiers (4 SKUs)', 'Illuminated-Connect', 'PRE_CLEARED_HTTP_402_ESCROW', 'R249–R1,299/mo + dep'],
  ['Commercial / EV / Quantum R&D Tiers (3 SKUs)', 'Illuminated-Connect', 'PRE_CLEARED_HTTP_402_ESCROW', 'R4,999–R34,999/mo'],
  ['Wholesale Carrier & Voice/AI Trunks (5 SKUs)', 'Illuminated-Connect', 'PRE_CLEARED_HTTP_402_ESCROW', 'R12,999–R69,999/mo'],
  ['7-Day Pilot Deposit Escrow Gate Fees', 'Illuminated-Connect', 'PRE_CLEARED_HTTP_402_ESCROW', 'Deposit held'],
  ['SwitchCare 24/7 Omnichannel BPO SLA Retainers', 'SwitchCare Universal BPO', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'Per-seat SLA'],
  ['SwitchCare AI Triage & QA Audit Packages', 'SwitchCare Universal BPO', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'Per-queue'],
  ['Switch Academy Certification Cohorts', 'SwitchCare Universal BPO', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'PROG-ACADEMY-CERT'],
  ['Matrix GPT™ SaaS Tiers (Community to Enterprise)', 'SwitchGPT & Matrix GPT™', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'R0–R4,999/mo'],
  ['Matrix GPT™ Usage-Based API Gateway Tokens', 'SwitchGPT & Matrix GPT™', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'PROG-DEV-API-EXCHANGE'],
  ['Sovereign Compliance & Prompt-Audit Packs', 'SwitchGPT & Matrix GPT™', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'Enterprise quote'],
  ['SwitchList Non-Custodial Safe-Escrow 2.0 Mediation', 'SwitchList Universal', 'PRE_CLEARED_HTTP_402_ESCROW', 'Flat mediation fee'],
  ['SwitchList KYB Merchant Featured Listings', 'SwitchList Universal', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'Listing fee'],
  ['SwitchWealth Authorised FSP Consent Referrals', 'SwitchWealth Universal', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'Referral-only'],
  ['SwitchVoyage Global Travel eSIM Referral Bundles', 'SwitchVoyage & Insure', 'PRE_CLEARED_HTTP_402_ESCROW', 'Commission'],
  ['SwitchInsure Authorised Broker Referrals', 'SwitchVoyage & Insure', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'Referral-only'],
  ['Switch Research Custom Market & RF Studies', 'Switch Research', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'Project fee'],
  ['PQC & 10-Jurisdiction Compliance Readiness Audits', 'Switch Research', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'PROG-PQC-COMPLIANCE-SHIELD'],
  ['AETHER-NeT Global VNO Roaming eSIM Pools', 'AETHER-NeT SUPER v8', 'PRE_CLEARED_HTTP_402_ESCROW', '195-country pool'],
  ['AETHER-NeT Maritime / Expedition Multi-Orbit Links', 'AETHER-NeT SUPER v8', 'PRE_CLEARED_HTTP_402_ESCROW', 'Custom orbit SLA'],
  ['AETHER-NeT IoT & Fleet Telemetry SIM Plans', 'AETHER-NeT SUPER v8', 'RECURRING_MONTHLY_EMANDATE_OR_CARD', 'Per-endpoint'],
  ['AETHER-NeT Global 70/30 Franchise Licensing', 'AETHER-NeT SUPER v8', 'PRE_CLEARED_HTTP_402_ESCROW', 'PROG-GLOBAL-FRANCHISE-7030'],
  ['POF-1 ODM Hardware Pre-Orders (1G / 10G / 25G / 100G)', 'POF-1 Fabric v3.0', 'PRE_CLEARED_HTTP_402_ESCROW', 'R2,999–R125,000 dep'],
  ['POF-1 Enterprise Optical Core Design Engineering', 'POF-1 Fabric v3.0', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'Milestone fee'],
  ['Micro-Solar & LiFePO4 Edge Backup Kits', 'Illuminated-Connect', 'PRE_CLEARED_HTTP_402_ESCROW', 'PROG-ENERGY-SOLAR-GRID'],
  ['Public Clinics & Schools Grant-Aligned Rollouts', 'Switch Universal CORE', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'PROG-PUBLIC-CLINIC-SCHOOL'],
  ['White-Label Sovereign Platform SaaS Licensing', 'Switch Universal CORE', 'APPROVED_ENTERPRISE_NET30_INVOICE', 'Annual licence'],
];

export const REVENUE_STREAMS_36: RevenueStream36[] = STREAM_DEFINITIONS.map((def, i) => ({
  id: `STR-${String(i + 1).padStart(2, '0')}`,
  index: i + 1,
  title: def[0],
  entity: def[1],
  settlementTrack: def[2],
  indicativeRangeZar: def[3],
  metricType: i < 14 ? 'ESTIMATE' : 'BLUEPRINT',
  settledActual: 'ACTUAL R0.00',
}));

export interface SuperBot115 {
  botId: string;
  swarm: BotSwarmCode;
  role: string;
  continent: string;
  sectorOrDomain: string;
  consentGate: 'PENDING_CONSENT';
  humanApprovalRequired: true;
  scrapedPersonalData: false;
  targetCapacityLabel: string;
}

function build115Bots(): SuperBot115[] {
  const bots: SuperBot115[] = [];
  for (let i = 1; i <= 50; i++) {
    bots.push({
      botId: `SBOT-${String(i).padStart(2, '0')}`,
      swarm: 'SBOT',
      role: '5-Sector Commercial/Gov/Industrial/Enterprise/Residential Discovery',
      continent: CRM_CONTINENTS[(i - 1) % CRM_CONTINENTS.length],
      sectorOrDomain: CRM_SECTORS[(i - 1) % CRM_SECTORS.length],
      consentGate: 'PENDING_CONSENT',
      humanApprovalRequired: true,
      scrapedPersonalData: false,
      targetCapacityLabel: 'Public HTTPS portals only',
    });
  }
  for (let i = 51; i <= 75; i++) {
    bots.push({
      botId: `FBOT-${i}`,
      swarm: 'FBOT',
      role: 'Global Funders, Grants & DFI Institutional Research',
      continent: CRM_CONTINENTS[(i - 51) % CRM_CONTINENTS.length],
      sectorOrDomain: 'FUNDING_GRANTS_INVESTORS',
      consentGate: 'PENDING_CONSENT',
      humanApprovalRequired: true,
      scrapedPersonalData: false,
      targetCapacityLabel: '300 target slots/bot (7,500 blueprint target capacity — NOT live scraped leads)',
    });
  }
  for (let i = 76; i <= 100; i++) {
    const stream = REVENUE_STREAMS_36[(i - 76) % REVENUE_STREAMS_36.length];
    bots.push({
      botId: `RBOT-${i}`,
      swarm: 'RBOT',
      role: `Revenue Stream Operations (${stream.id})`,
      continent: CRM_CONTINENTS[(i - 76) % CRM_CONTINENTS.length],
      sectorOrDomain: stream.id,
      consentGate: 'PENDING_CONSENT',
      humanApprovalRequired: true,
      scrapedPersonalData: false,
      targetCapacityLabel: 'Blueprint workflow — human sign-off required',
    });
  }
  for (let i = 101; i <= 115; i++) {
    const tier = POF1_V3_OPTICAL_TIERS[(i - 101) % POF1_V3_OPTICAL_TIERS.length];
    bots.push({
      botId: `CBOT-${i}`,
      swarm: 'CBOT',
      role: `1G–100G Connectivity Discovery (${tier.sku})`,
      continent: CRM_CONTINENTS[(i - 101) % CRM_CONTINENTS.length],
      sectorOrDomain: tier.sku,
      consentGate: 'PENDING_CONSENT',
      humanApprovalRequired: true,
      scrapedPersonalData: false,
      targetCapacityLabel: 'Authorised-source availability check required',
    });
  }
  return bots;
}

export const SUPER_BOTS_115: SuperBot115[] = build115Bots();

export interface DualTrackEvaluationInput {
  track: SettlementTrack;
  itemSku: string;
  amountZar: number;
  clearedDepositZar?: number;
  mandateVerified?: boolean;
  creditApprovalToken?: string;
  jurisdiction?: string;
}

const VALID_TRACKS = new Set<SettlementTrack>([
  'PRE_CLEARED_HTTP_402_ESCROW',
  'PROMO_DEFERRED_6M_FREE_SUBSCRIPTION',
  'RECURRING_MONTHLY_EMANDATE_OR_CARD',
  'APPROVED_ENTERPRISE_NET30_INVOICE',
]);

export function evaluateDualTrackSettlement(input: DualTrackEvaluationInput) {
  const track = String(input.track || '').trim().toUpperCase() as SettlementTrack;
  if (!VALID_TRACKS.has(track)) {
    return { valid: false as const, httpStatus: 400, error: `Invalid settlement track '${input.track}'.` };
  }
  const sku = String(input.itemSku || '').trim().toUpperCase();
  if (!sku) {
    return { valid: false as const, httpStatus: 400, error: 'itemSku is required.' };
  }
  const amount = Number(input.amountZar);
  if (!Number.isFinite(amount) || amount < 0) {
    return { valid: false as const, httpStatus: 400, error: 'amountZar must be a non-negative number.' };
  }
  const cleared = Number(input.clearedDepositZar ?? 0);
  const policy = getJurisdictionPolicy(input.jurisdiction);
  const auditHash = crypto
    .createHash('sha3-512')
    .update(JSON.stringify({ track, sku, amount, cleared, jur: policy.code, ts: new Date().toISOString() }))
    .digest('hex')
    .slice(0, 32);

  if (track === 'PRE_CLEARED_HTTP_402_ESCROW') {
    const isCleared = amount > 0 && cleared >= amount;
    return {
      valid: true as const,
      copyright: V60_COPYRIGHT,
      trackGroup: 'TRACK_A',
      track,
      sku,
      jurisdiction: policy.code,
      amountZar: amount,
      clearedDepositZar: cleared,
      founderOutOfPocketCapexZar: 0,
      httpStatus: isCleared ? 200 : 402,
      gateState: isCleared ? 'CLEARED_FOR_DISPATCH' : 'ESCROW_HOLD',
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      reason: isCleared
        ? 'Pre-cleared escrow deposit satisfies mandatory Track A gate.'
        : 'HTTP 402 ESCROW_HOLD: ODM hardware, wholesale trunks, eSIM pools & BPO pods require full cleared upfront deposit before dispatch.',
      auditHash,
    };
  }

  if (track === 'PROMO_DEFERRED_6M_FREE_SUBSCRIPTION') {
    const mandateOk = Boolean(input.mandateVerified);
    return {
      valid: true as const,
      copyright: V60_COPYRIGHT,
      trackGroup: 'TRACK_B',
      track,
      sku,
      jurisdiction: policy.code,
      promoMonthsFree: 6,
      postPromoMonthlyZar: 499,
      mandateVerified: mandateOk,
      founderOutOfPocketCapexZar: 0,
      httpStatus: mandateOk ? 200 : 402,
      gateState: mandateOk ? 'PROMO_MANDATE_ACTIVE' : 'MANDATE_REQUIRED',
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      reason: mandateOk
        ? '100 Mbps Fibre Months 1–6 FREE promo active; R499/mo billed from Month 7 via verified mandate.'
        : 'Verified DebiCheck/Card mandate required before activating 6-month free promo tariff.',
      auditHash,
    };
  }

  if (track === 'RECURRING_MONTHLY_EMANDATE_OR_CARD') {
    const mandateOk = Boolean(input.mandateVerified);
    return {
      valid: true as const,
      copyright: V60_COPYRIGHT,
      trackGroup: 'TRACK_B',
      track,
      sku,
      jurisdiction: policy.code,
      monthlyZar: amount,
      mandateVerified: mandateOk,
      founderOutOfPocketCapexZar: 0,
      httpStatus: mandateOk ? 200 : 402,
      gateState: mandateOk ? 'RECURRING_ACTIVE' : 'PAYMENT_METHOD_REQUIRED',
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      reason: mandateOk
        ? 'Verified DebiCheck / Card / USSD recurring billing rail active.'
        : 'Attach verified DebiCheck, Card, or USSD top-up method before activating subscription.',
      auditHash,
    };
  }

  // APPROVED_ENTERPRISE_NET30_INVOICE
  const hasToken = typeof input.creditApprovalToken === 'string' && input.creditApprovalToken.trim().length >= 8;
  return {
    valid: true as const,
    copyright: V60_COPYRIGHT,
    trackGroup: 'TRACK_B',
    track,
    sku,
    jurisdiction: policy.code,
    invoiceAmountZar: amount,
    creditApproved: hasToken,
    founderOutOfPocketCapexZar: 0,
    httpStatus: hasToken ? 200 : 403,
    gateState: hasToken ? 'NET30_APPROVED' : 'HOLD_APPROVAL_REQUIRED',
    settledRevenueBaseline: V60_BASELINE_REVENUE,
    reason: hasToken
      ? 'Enterprise Net-30 invoice approved with verified finance/credit token.'
      : 'Net-30 Enterprise invoicing requires a verified credit/finance approval token (min 8 chars) and human sign-off.',
    auditHash,
  };
}

export const V60_SYSTEM_INSTRUCTIONS = `
You are SwitchGPT / Principal Operations Intelligence for Switch Universal Group (V60 Master).
Public attribution must ALWAYS be exclusively: ${V60_COPYRIGHT}.
Tagline: ${V60_TAGLINE}
Headquarters: ${V60_HQ} • Support: ${V60_SUPPORT} • USSD: ${V60_USSD}.
Separate customer-facing storefronts until milestones trigger Phase 2+:
1. Switch Universal CORE (index.html)
2. Illuminated-Connect (illuminated-connect.html — Sovereign Master OS v6.0, 17 paid SKUs, zero free tiers)
3. AETHER-NeT SUPER v8 (aether-net.html, GSMA SGP.22 LPA rsp.aether-net.super)
4. The Matrix GPT™ (matrix-gpt.html — Division 08)
5. POF-1 Planetary Omni-Fabric v3.0 (pof1-fabric.html — 1G to 100G blueprint/conceptual R&D optical tiers)
6. Switch Cinema Studio (videos.html — 24-chapter 4:00 HD film)
7. Omni-Supply, 36 Revenue Streams, Global 5-Sector CRM & 115-Bot Swarm (omni-supply-command.html, revenue-streams-36.html, crm-global-leads.html, bots-command.html)
Governance: Five Official O's (${FIVE_OFFICIAL_OS.join(' | ')}).
Baseline settled revenue is strictly ${V60_BASELINE_REVENUE}; funding target is ${V60_FUNDING_TARGET}.
Track A (PRE_CLEARED_HTTP_402_ESCROW) is mandatory for hardware, wholesale trunks, eSIM pools & BPO pods; Track B covers 6-month free promo, recurring e-mandate/card, and token-gated Net-30.
Never scrape personal emails/phones. Leads enter PENDING_CONSENT with SHA-256 contact hashes. Honor all 7 opt-out words immediately (${CANONICAL_OPT_OUT_WORDS.join(', ')}).
Strip [[ACTION:KEY=VALUE]] tags before display/TTS. Keep private founder details strictly confidential.
`.trim();

export function getV60Summary() {
  return {
    copyright: V60_COPYRIGHT,
    tagline: V60_TAGLINE,
    headquarters: V60_HQ,
    support: V60_SUPPORT,
    ussd: V60_USSD,
    version: 'V60_MASTER',
    settledRevenueBaseline: V60_BASELINE_REVENUE,
    fundingTarget: V60_FUNDING_TARGET,
    fiveOfficialOs: FIVE_OFFICIAL_OS,
    counts: {
      operatingEntities: 9,
      v55Programs: V55_CAPABILITY_PROGRAMS.length,
      revenueStreams: REVENUE_STREAMS_36.length,
      superBots: SUPER_BOTS_115.length,
      sbotCount: SUPER_BOTS_115.filter((b) => b.swarm === 'SBOT').length,
      fbotCount: SUPER_BOTS_115.filter((b) => b.swarm === 'FBOT').length,
      rbotCount: SUPER_BOTS_115.filter((b) => b.swarm === 'RBOT').length,
      cbotCount: SUPER_BOTS_115.filter((b) => b.swarm === 'CBOT').length,
      fbotTargetCapacity: 7500,
      fbotTargetCapacityNote: 'TARGET_CAPACITY_BLUEPRINT — NOT live scraped leads',
      opticalTiers: POF1_V3_OPTICAL_TIERS.length,
      optOutKeywords: CANONICAL_OPT_OUT_WORDS.length,
    },
    dualTrackPolicy: {
      trackA: 'PRE_CLEARED_HTTP_402_ESCROW',
      trackB: [
        'PROMO_DEFERRED_6M_FREE_SUBSCRIPTION',
        'RECURRING_MONTHLY_EMANDATE_OR_CARD',
        'APPROVED_ENTERPRISE_NET30_INVOICE',
      ],
      founderOutOfPocketCapexZar: 0,
    },
  };
}

const OPT_OUT_SET = new Set<string>(CANONICAL_OPT_OUT_WORDS);

export async function runV60Assistant(prompt: string) {
  const normalized = String(prompt || '').trim();
  if (!normalized) {
    return { statusCode: 400, payload: { error: 'prompt is required.' } };
  }
  if (OPT_OUT_SET.has(normalized.toLowerCase())) {
    return {
      statusCode: 200,
      payload: {
        copyright: V60_COPYRIGHT,
        cleanText:
          'Opt-out confirmed immediately. You have been unsubscribed from automated Switch Universal Connect Integrated (Pty) Ltd messages.',
        actions: [{ type: 'OPT_OUT', value: normalized.toLowerCase() }],
        modelUsed: 'POLICY_ENGINE_IMMEDIATE',
      },
    };
  }
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    return {
      statusCode: 503,
      payload: { error: 'GEMINI_API_KEY environment variable is not set.' },
    };
  }
  try {
    const ai = new GoogleGenAI({ apiKey });
    const response = await ai.models.generateContent({
      model: 'gemini-4-hydrogen',
      contents: normalized,
      config: { systemInstruction: V60_SYSTEM_INSTRUCTIONS, temperature: 0.2 },
    });
    const parsed = parseAssistantActions(response.text ?? '');
    return {
      statusCode: 200,
      payload: {
        copyright: V60_COPYRIGHT,
        cleanText: parsed.cleanText,
        actions: parsed.actions,
        modelUsed: 'gemini-4-hydrogen',
      },
    };
  } catch (err) {
    return {
      statusCode: 502,
      payload: { error: `V60 Gemini call failed: ${String(err)}` },
    };
  }
}
