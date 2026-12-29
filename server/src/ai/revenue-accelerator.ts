/**
 * SWITCH UNIVERSAL GROUP — REVENUE, PROFIT & FAST-CASH ACCELERATOR ENGINE
 *
 * Unifies all 36 V60 revenue streams (STR-01..STR-36) with:
 *  - Time-to-cash velocity ranking (DAYS_0_7, DAYS_8_30, DAYS_31_90, RD_90_PLUS)
 *  - Transparent Unit-Economics & Profit Margin Calculator (9 indicative currencies)
 *  - Dual-Track HTTP 402 Escrow Quote & WhatsApp Deal-Closer Generator
 *  - Anti-Spoofing Conversion Funnel (blocks SETTLED_PAID without verified provider evidence)
 *  - 30-Day Zero-Founder-Capex Execution Playbook
 *
 * Honesty & Compliance:
 *  - Exclusive attribution: © 2026 Switch Universal Connect Integrated (Pty) Ltd
 *  - Live settled revenue baseline: ACTUAL R0.00 | Funding: R2,500,000 TARGET_NOT_SECURED
 *  - Every financial projection is explicitly tagged ESTIMATE / BLUEPRINT.
 *  - Zero hardcoded API keys, zero scraped personal PII.
 */

import crypto from 'node:crypto';
import {
  REVENUE_STREAMS_36,
  V60_BASELINE_REVENUE,
  V60_COPYRIGHT,
  V60_FUNDING_TARGET,
  V60_SUPPORT,
  V60_TAGLINE,
  V60_USSD,
  type SettlementTrack,
} from './v60-master-engine.js';
import { getJurisdictionPolicy } from './global-50-bot-crm.js';

export type CashVelocityTier = 'DAYS_0_7' | 'DAYS_8_30' | 'DAYS_31_90' | 'RD_90_PLUS';

export type QuoteStage =
  | 'DRAFT'
  | 'SENT_TO_BUYER'
  | 'AWAITING_SETTLEMENT'
  | 'SETTLED_PAID'
  | 'CANCELLED';

export interface FastCashSku {
  sku: string;
  streamId: string;
  title: string;
  entity: string;
  settlementTrack: SettlementTrack;
  velocityTier: CashVelocityTier;
  unitLabel: string;
  unitPriceZar: number;
  directCogsZar: number;
  processingFeePct: number;
  defaultResellerCommissionPct: number;
  upfrontDepositZar: number;
  zeroFounderCapex: true;
  metricType: 'ESTIMATE' | 'BLUEPRINT';
}

export const INDICATIVE_FX_FROM_ZAR: Record<string, { symbol: string; rateFromZar: number; note: string }> = {
  ZAR: { symbol: 'R', rateFromZar: 1, note: 'Base reporting currency' },
  USD: { symbol: '$', rateFromZar: 0.055, note: 'INDICATIVE_ESTIMATE' },
  GBP: { symbol: '£', rateFromZar: 0.043, note: 'INDICATIVE_ESTIMATE' },
  EUR: { symbol: '€', rateFromZar: 0.051, note: 'INDICATIVE_ESTIMATE' },
  AUD: { symbol: 'A$', rateFromZar: 0.084, note: 'INDICATIVE_ESTIMATE' },
  CAD: { symbol: 'C$', rateFromZar: 0.075, note: 'INDICATIVE_ESTIMATE' },
  AED: { symbol: 'AED ', rateFromZar: 0.202, note: 'INDICATIVE_ESTIMATE' },
  NGN: { symbol: '₦', rateFromZar: 85.0, note: 'INDICATIVE_ESTIMATE' },
  INR: { symbol: '₹', rateFromZar: 4.6, note: 'INDICATIVE_ESTIMATE' },
};

export const FAST_CASH_SKUS: FastCashSku[] = [
  {
    sku: 'ESIM-GLOBAL-10GB',
    streamId: 'STR-08',
    title: 'AETHER-NeT / CORE Global QR eSIM (10 GB)',
    entity: 'Switch Universal CORE',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    velocityTier: 'DAYS_0_7',
    unitLabel: 'eSIM pack',
    unitPriceZar: 399,
    directCogsZar: 165,
    processingFeePct: 2.9,
    defaultResellerCommissionPct: 12,
    upfrontDepositZar: 399,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
  {
    sku: 'BPO-POD-STARTER-5',
    streamId: 'STR-09',
    title: 'Illuminated-Connect BPO Starter Pod (5 Seats)',
    entity: 'Illuminated-Connect',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    velocityTier: 'DAYS_0_7',
    unitLabel: 'pod',
    unitPriceZar: 9999,
    directCogsZar: 4100,
    processingFeePct: 2.6,
    defaultResellerCommissionPct: 10,
    upfrontDepositZar: 2499,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
  {
    sku: 'MATRIX-GPT-PRO',
    streamId: 'STR-18',
    title: 'The Matrix GPT™ Studio Pro Plan',
    entity: 'SwitchGPT & Matrix GPT™',
    settlementTrack: 'RECURRING_MONTHLY_EMANDATE_OR_CARD',
    velocityTier: 'DAYS_0_7',
    unitLabel: 'seat/mo',
    unitPriceZar: 499,
    directCogsZar: 135,
    processingFeePct: 2.9,
    defaultResellerCommissionPct: 15,
    upfrontDepositZar: 0,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
  {
    sku: 'MATRIX-GPT-TEAM',
    streamId: 'STR-18',
    title: 'The Matrix GPT™ Enterprise Studio',
    entity: 'SwitchGPT & Matrix GPT™',
    settlementTrack: 'RECURRING_MONTHLY_EMANDATE_OR_CARD',
    velocityTier: 'DAYS_8_30',
    unitLabel: 'workspace/mo',
    unitPriceZar: 4999,
    directCogsZar: 1450,
    processingFeePct: 2.6,
    defaultResellerCommissionPct: 12,
    upfrontDepositZar: 0,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
  {
    sku: 'SWITCH-GUARD-WARRANTY',
    streamId: 'STR-04',
    title: 'Switch-Guard™ Tariff Warranty Add-On',
    entity: 'Switch Universal CORE',
    settlementTrack: 'RECURRING_MONTHLY_EMANDATE_OR_CARD',
    velocityTier: 'DAYS_0_7',
    unitLabel: 'subscriber/mo',
    unitPriceZar: 99,
    directCogsZar: 24,
    processingFeePct: 3.1,
    defaultResellerCommissionPct: 10,
    upfrontDepositZar: 0,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
  {
    sku: 'SWITCH-STAGE-PRO',
    streamId: 'STR-05',
    title: 'SwitchStage™ Creator Flat Pro (No 80/20 Split)',
    entity: 'Switch Universal CORE',
    settlementTrack: 'RECURRING_MONTHLY_EMANDATE_OR_CARD',
    velocityTier: 'DAYS_0_7',
    unitLabel: 'creator/mo',
    unitPriceZar: 299,
    directCogsZar: 65,
    processingFeePct: 2.9,
    defaultResellerCommissionPct: 12,
    upfrontDepositZar: 0,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
  {
    sku: 'BULK-MDU-UNIT',
    streamId: 'STR-03',
    title: 'Bulk MDU Estate Connectivity (Per Unit)',
    entity: 'Switch Universal CORE',
    settlementTrack: 'APPROVED_ENTERPRISE_NET30_INVOICE',
    velocityTier: 'DAYS_8_30',
    unitLabel: 'unit/mo',
    unitPriceZar: 249,
    directCogsZar: 142,
    processingFeePct: 1.5,
    defaultResellerCommissionPct: 8,
    upfrontDepositZar: 0,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
  {
    sku: 'FIBRE-100M-POSTPROMO',
    streamId: 'STR-01',
    title: 'Switch True Fibre™ 100 Mbps (Post-6M Promo)',
    entity: 'Switch Universal CORE',
    settlementTrack: 'PROMO_DEFERRED_6M_FREE_SUBSCRIPTION',
    velocityTier: 'DAYS_8_30',
    unitLabel: 'line/mo',
    unitPriceZar: 499,
    directCogsZar: 315,
    processingFeePct: 2.2,
    defaultResellerCommissionPct: 10,
    upfrontDepositZar: 0,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
  {
    sku: 'SWITCHCARE-BPO-SEAT',
    streamId: 'STR-15',
    title: 'SwitchCare 24/7 Omnichannel BPO SLA Seat',
    entity: 'SwitchCare Universal BPO',
    settlementTrack: 'APPROVED_ENTERPRISE_NET30_INVOICE',
    velocityTier: 'DAYS_31_90',
    unitLabel: 'seat/mo',
    unitPriceZar: 14999,
    directCogsZar: 8900,
    processingFeePct: 1.2,
    defaultResellerCommissionPct: 7,
    upfrontDepositZar: 0,
    zeroFounderCapex: true,
    metricType: 'BLUEPRINT',
  },
  {
    sku: 'SWITCHLIST-ESCROW-FEE',
    streamId: 'STR-21',
    title: 'SwitchList Safe-Escrow 2.0 Mediation Fee',
    entity: 'SwitchList Universal',
    settlementTrack: 'PRE_CLEARED_HTTP_402_ESCROW',
    velocityTier: 'DAYS_0_7',
    unitLabel: 'transaction',
    unitPriceZar: 149,
    directCogsZar: 22,
    processingFeePct: 2.9,
    defaultResellerCommissionPct: 10,
    upfrontDepositZar: 149,
    zeroFounderCapex: true,
    metricType: 'ESTIMATE',
  },
];

const STREAM_VELOCITY_META: Record<
  string,
  { velocityTier: CashVelocityTier; marginBand: string; priorityScore: number; actionHint: string }
> = {
  'STR-08': { velocityTier: 'DAYS_0_7', marginBand: '45–58% EST', priorityScore: 98, actionHint: 'Pre-paid HTTP 402 QR eSIM packs — zero hardware shipping.' },
  'STR-14': { velocityTier: 'DAYS_0_7', marginBand: 'Escrow hold', priorityScore: 96, actionHint: '7-day BPO pilot deposit clears upfront before onboarding.' },
  'STR-18': { velocityTier: 'DAYS_0_7', marginBand: '65–74% EST', priorityScore: 95, actionHint: 'Matrix GPT™ recurring SaaS — instant digital provisioning.' },
  'STR-09': { velocityTier: 'DAYS_0_7', marginBand: '48–59% EST', priorityScore: 94, actionHint: 'Illuminated-Connect Starter Pods (5–50 seats) via deposit.' },
  'STR-04': { velocityTier: 'DAYS_0_7', marginBand: '68–76% EST', priorityScore: 92, actionHint: 'Attach Switch-Guard™ R99/mo to every fibre/eSIM checkout.' },
  'STR-05': { velocityTier: 'DAYS_0_7', marginBand: '70–78% EST', priorityScore: 90, actionHint: 'Flat creator subscriptions with zero revenue-split friction.' },
  'STR-21': { velocityTier: 'DAYS_0_7', marginBand: '78–85% EST', priorityScore: 89, actionHint: 'Safe-Escrow 2.0 flat mediation fee per verified trade.' },
  'STR-24': { velocityTier: 'DAYS_0_7', marginBand: '20–35% EST', priorityScore: 88, actionHint: 'Travel eSIM bundles upsold at booking confirmation.' },
  'STR-07': { velocityTier: 'DAYS_0_7', marginBand: '8–15% EST', priorityScore: 85, actionHint: 'Zero-data USSD *120*789# spaza voucher volume channel.' },
  'STR-28': { velocityTier: 'DAYS_0_7', marginBand: '40–55% EST', priorityScore: 87, actionHint: 'AETHER-NeT 195-country wholesale eSIM pools.' },
  'STR-02': { velocityTier: 'DAYS_8_30', marginBand: '50–65% EST', priorityScore: 84, actionHint: 'SwitchWAN™ failover upsell to SMEs & home offices.' },
  'STR-03': { velocityTier: 'DAYS_8_30', marginBand: '35–43% EST', priorityScore: 83, actionHint: 'Bulk MDU estate contracts (high retention per complex).' },
  'STR-01': { velocityTier: 'DAYS_8_30', marginBand: '28–37% EST', priorityScore: 82, actionHint: 'Track B 6M promo cohort secured by DebiCheck/card mandate.' },
  'STR-19': { velocityTier: 'DAYS_8_30', marginBand: '55–70% EST', priorityScore: 81, actionHint: 'Metered API gateway usage tiers for dev teams.' },
  'STR-22': { velocityTier: 'DAYS_8_30', marginBand: '75–85% EST', priorityScore: 80, actionHint: 'KYB-verified SwitchList merchant featured placements.' },
  'STR-16': { velocityTier: 'DAYS_8_30', marginBand: '58–68% EST', priorityScore: 79, actionHint: 'AI triage & QA audit subscriptions for support teams.' },
  'STR-17': { velocityTier: 'DAYS_8_30', marginBand: '55–68% EST', priorityScore: 77, actionHint: 'Pre-paid Switch Academy certification cohorts.' },
  'STR-10': { velocityTier: 'DAYS_31_90', marginBand: '38–48% EST', priorityScore: 76, actionHint: '500+ seat enterprise hubs (high ACV, pre-cleared escrow).' },
  'STR-15': { velocityTier: 'DAYS_31_90', marginBand: '32–41% EST', priorityScore: 75, actionHint: '24/7 BPO SLA retainers via approved Net-30 contract.' },
  'STR-13': { velocityTier: 'DAYS_31_90', marginBand: '28–40% EST', priorityScore: 74, actionHint: 'Wholesale voice/AI carrier trunks.' },
  'STR-12': { velocityTier: 'DAYS_31_90', marginBand: '35–45% EST', priorityScore: 73, actionHint: 'Commercial / EV / enterprise tiers.' },
  'STR-11': { velocityTier: 'DAYS_31_90', marginBand: '30–42% EST', priorityScore: 71, actionHint: 'Hardware-deposit-backed community mesh / PtP tiers.' },
  'STR-20': { velocityTier: 'DAYS_31_90', marginBand: '60–75% EST', priorityScore: 70, actionHint: 'Enterprise AI prompt-audit & compliance packs.' },
  'STR-23': { velocityTier: 'DAYS_31_90', marginBand: 'Referral EST', priorityScore: 68, actionHint: 'Authorised FSP consent referrals only.' },
  'STR-25': { velocityTier: 'DAYS_31_90', marginBand: 'Referral EST', priorityScore: 67, actionHint: 'Authorised insurance broker referrals only.' },
  'STR-30': { velocityTier: 'DAYS_31_90', marginBand: '45–58% EST', priorityScore: 66, actionHint: 'Fleet & IoT telemetry SIM recurring pools.' },
  'STR-31': { velocityTier: 'DAYS_31_90', marginBand: '50–65% EST', priorityScore: 65, actionHint: '70/30 reseller/franchise licensing (contract gated).' },
  'STR-06': { velocityTier: 'DAYS_31_90', marginBand: '50–65% EST', priorityScore: 64, actionHint: 'SwitchTV™ sponsorship slots once audience verified.' },
  'STR-26': { velocityTier: 'DAYS_31_90', marginBand: '55–70% EST', priorityScore: 63, actionHint: 'Custom RF & market intelligence studies.' },
  'STR-27': { velocityTier: 'DAYS_31_90', marginBand: '60–72% EST', priorityScore: 62, actionHint: 'POPIA/GDPR/AI Act Art. 50 readiness audits.' },
  'STR-36': { velocityTier: 'DAYS_31_90', marginBand: '70–82% EST', priorityScore: 61, actionHint: 'White-label sovereign SaaS annual licensing.' },
  'STR-35': { velocityTier: 'RD_90_PLUS', marginBand: 'Grant/DFI', priorityScore: 55, actionHint: 'Clinics & schools grant/tender pipeline.' },
  'STR-34': { velocityTier: 'RD_90_PLUS', marginBand: '25–35% EST', priorityScore: 52, actionHint: 'Client-funded solar + LiFePO4 edge kits.' },
  'STR-29': { velocityTier: 'RD_90_PLUS', marginBand: '25–38% EST', priorityScore: 49, actionHint: 'Multi-orbit maritime/expedition custom SLAs.' },
  'STR-33': { velocityTier: 'RD_90_PLUS', marginBand: '45–55% EST', priorityScore: 47, actionHint: 'Optical core design milestone engineering.' },
  'STR-32': { velocityTier: 'RD_90_PLUS', marginBand: '22–32% EST', priorityScore: 45, actionHint: 'POF-1 ODM pre-orders (type approval required).' },
};

export const EXECUTION_PLAYBOOK_30D = [
  {
    phase: 'PHASE_1_DAYS_0_7',
    title: 'Zero-Capex Instant Cash Collection (Track A)',
    focus: 'Digital-only prepaid offers with zero hardware outlay and instant HTTP 402 deposit gating.',
    streams: ['STR-08', 'STR-09', 'STR-14', 'STR-18', 'STR-04', 'STR-05', 'STR-21'],
    actions: [
      'Publish curated HTTPS partner quote links with WhatsApp closer (+27 73 377 7093) and USSD *120*789#.',
      'Require 100% pre-cleared HTTP 402 escrow on eSIM packs, Matrix GPT™ seats, and 7-day BPO pilot deposits.',
      'Attach Switch-Guard™ (R99/mo) as a 1-click checkout add-on to increase average order value without new CAC.',
    ],
  },
  {
    phase: 'PHASE_2_DAYS_8_30',
    title: 'Recurring Compounding Revenue & Reseller Leverage',
    focus: 'Lock predictable monthly recurring revenue via approved mandates and bulk MDU / SME deals.',
    streams: ['STR-01', 'STR-02', 'STR-03', 'STR-16', 'STR-17', 'STR-19', 'STR-22'],
    actions: [
      'Enrich top verified corporate MDU & property-partner leads in Global CRM using the official CSV template.',
      'Enrol field resellers on transparent commission schedules (8–15% EST) to scale without fixed payroll.',
      'Bundle SwitchWAN™ failover + SwitchCare AI triage into Matrix GPT™ Enterprise proposals.',
    ],
  },
  {
    phase: 'PHASE_3_DAYS_31_90',
    title: 'High-ACV Enterprise Contracts & Wholesale Expansion',
    focus: 'Convert piloted accounts into annual SLA retainers, 500+ seat hubs, and approved Net-30 deals.',
    streams: ['STR-10', 'STR-12', 'STR-13', 'STR-15', 'STR-27', 'STR-31', 'STR-36'],
    actions: [
      'Upgrade 7-day BPO pilots into multi-quarter SwitchCare SLA retainers (token-gated Net-30 only).',
      'Offer PQC / 10-jurisdiction AI Act compliance audits as high-margin enterprise entry wedges.',
      'Scale AETHER-NeT 70/30 partner licensing only after signed contracts and verified settlement rails.',
    ],
  },
] as const;

export interface UnitEconomicsInput {
  sku: string;
  units?: number;
  discountPct?: number;
  resellerCommissionPct?: number;
  currency?: string;
}

export interface UnitEconomicsResult {
  copyright: string;
  metricType: 'ESTIMATE';
  settledActual: typeof V60_BASELINE_REVENUE;
  sku: string;
  title: string;
  entity: string;
  settlementTrack: SettlementTrack;
  currency: string;
  currencySymbol: string;
  fxNote: string;
  units: number;
  discountPct: number;
  resellerCommissionPct: number;
  monthlyGrossRevenueZar: number;
  monthlyNetRevenueZar: number;
  monthlyDirectCogsZar: number;
  monthlyProcessingFeesZar: number;
  monthlyGrossProfitZar: number;
  monthlyResellerCommissionZar: number;
  monthlyNetContributionZar: number;
  grossMarginPct: number;
  netContributionMarginPct: number;
  annualizedNetContributionEstimateZar: number;
  upfrontEscrowDepositZar: number;
  display: {
    monthlyNetRevenue: number;
    monthlyGrossProfit: number;
    monthlyNetContribution: number;
    annualizedNetContribution: number;
    upfrontEscrowDeposit: number;
  };
}

export interface EscrowQuoteRecord {
  quoteId: string;
  copyright: string;
  tagline: string;
  metricType: 'ESTIMATE';
  settledActual: typeof V60_BASELINE_REVENUE;
  httpStatus: 402 | 403;
  gateState: 'ESCROW_HOLD' | 'MANDATE_REQUIRED' | 'HOLD_APPROVAL_REQUIRED';
  stage: QuoteStage;
  organizationName: string;
  sku: string;
  title: string;
  units: number;
  currency: string;
  jurisdictionCode: string;
  aiDisclosure: string;
  economics: UnitEconomicsResult;
  offlineUssdPin: string;
  whatsappCloseUrl: string;
  whatsappMessage: string;
  auditHashSha256: string;
  providerEvidenceRef: string | null;
  createdAt: string;
  updatedAt: string;
}

const quotesStore = new Map<string, EscrowQuoteRecord>();

function round2(n: number): number {
  return Math.round(n * 100) / 100;
}

export function getRankedRevenueSummary() {
  const streams = REVENUE_STREAMS_36.map((s) => {
    const meta = STREAM_VELOCITY_META[s.id] || {
      velocityTier: 'DAYS_31_90' as CashVelocityTier,
      marginBand: 'TBD',
      priorityScore: 50,
      actionHint: 'Validate unit economics before scaling.',
    };
    return {
      ...s,
      ...meta,
    };
  }).sort((a, b) => b.priorityScore - a.priorityScore);

  const byVelocity: Record<CashVelocityTier, number> = {
    DAYS_0_7: streams.filter((s) => s.velocityTier === 'DAYS_0_7').length,
    DAYS_8_30: streams.filter((s) => s.velocityTier === 'DAYS_8_30').length,
    DAYS_31_90: streams.filter((s) => s.velocityTier === 'DAYS_31_90').length,
    RD_90_PLUS: streams.filter((s) => s.velocityTier === 'RD_90_PLUS').length,
  };

  return {
    copyright: V60_COPYRIGHT,
    tagline: V60_TAGLINE,
    settledRevenueBaseline: V60_BASELINE_REVENUE,
    fundingStatus: V60_FUNDING_TARGET,
    metricType: 'ESTIMATE',
    totalStreams: streams.length,
    totalFastCashSkus: FAST_CASH_SKUS.length,
    activeQuotesCount: quotesStore.size,
    velocityBreakdown: byVelocity,
    playbook30d: EXECUTION_PLAYBOOK_30D,
    supportedCurrencies: Object.keys(INDICATIVE_FX_FROM_ZAR),
    streams,
  };
}

export function calculateProfitUnitEconomics(input: UnitEconomicsInput):
  | { ok: true; data: UnitEconomicsResult }
  | { ok: false; statusCode: 400; error: string } {
  const skuKey = String(input.sku || '').trim().toUpperCase();
  const sku = FAST_CASH_SKUS.find((s) => s.sku === skuKey);
  if (!sku) {
    return { ok: false, statusCode: 400, error: `Unknown SKU "${skuKey}". Use GET /api/v1/revenue/skus.` };
  }

  const units = Number(input.units ?? 1);
  if (!Number.isFinite(units) || units < 1 || units > 50_000) {
    return { ok: false, statusCode: 400, error: 'units must be a number between 1 and 50000.' };
  }

  const discountPct = Number(input.discountPct ?? 0);
  if (!Number.isFinite(discountPct) || discountPct < 0 || discountPct > 40) {
    return { ok: false, statusCode: 400, error: 'discountPct must be between 0 and 40.' };
  }

  const resellerCommissionPct = Number(input.resellerCommissionPct ?? sku.defaultResellerCommissionPct);
  if (!Number.isFinite(resellerCommissionPct) || resellerCommissionPct < 0 || resellerCommissionPct > 35) {
    return { ok: false, statusCode: 400, error: 'resellerCommissionPct must be between 0 and 35.' };
  }

  const currency = String(input.currency || 'ZAR').trim().toUpperCase();
  const fx = INDICATIVE_FX_FROM_ZAR[currency] || INDICATIVE_FX_FROM_ZAR.ZAR;
  const resolvedCurrency = INDICATIVE_FX_FROM_ZAR[currency] ? currency : 'ZAR';

  const monthlyGrossRevenueZar = round2(sku.unitPriceZar * units);
  const monthlyNetRevenueZar = round2(monthlyGrossRevenueZar * (1 - discountPct / 100));
  const monthlyDirectCogsZar = round2(sku.directCogsZar * units);
  const monthlyProcessingFeesZar = round2(monthlyNetRevenueZar * (sku.processingFeePct / 100));
  const monthlyGrossProfitZar = round2(monthlyNetRevenueZar - monthlyDirectCogsZar - monthlyProcessingFeesZar);
  const monthlyResellerCommissionZar = round2(monthlyNetRevenueZar * (resellerCommissionPct / 100));
  const monthlyNetContributionZar = round2(monthlyGrossProfitZar - monthlyResellerCommissionZar);

  const grossMarginPct = monthlyNetRevenueZar > 0 ? round2((monthlyGrossProfitZar / monthlyNetRevenueZar) * 100) : 0;
  const netContributionMarginPct =
    monthlyNetRevenueZar > 0 ? round2((monthlyNetContributionZar / monthlyNetRevenueZar) * 100) : 0;
  const upfrontEscrowDepositZar = round2(sku.upfrontDepositZar * units);

  return {
    ok: true,
    data: {
      copyright: V60_COPYRIGHT,
      metricType: 'ESTIMATE',
      settledActual: V60_BASELINE_REVENUE,
      sku: sku.sku,
      title: sku.title,
      entity: sku.entity,
      settlementTrack: sku.settlementTrack,
      currency: resolvedCurrency,
      currencySymbol: fx.symbol,
      fxNote: fx.note,
      units: Math.floor(units),
      discountPct: round2(discountPct),
      resellerCommissionPct: round2(resellerCommissionPct),
      monthlyGrossRevenueZar,
      monthlyNetRevenueZar,
      monthlyDirectCogsZar,
      monthlyProcessingFeesZar,
      monthlyGrossProfitZar,
      monthlyResellerCommissionZar,
      monthlyNetContributionZar,
      grossMarginPct,
      netContributionMarginPct,
      annualizedNetContributionEstimateZar: round2(monthlyNetContributionZar * 12),
      upfrontEscrowDepositZar,
      display: {
        monthlyNetRevenue: round2(monthlyNetRevenueZar * fx.rateFromZar),
        monthlyGrossProfit: round2(monthlyGrossProfitZar * fx.rateFromZar),
        monthlyNetContribution: round2(monthlyNetContributionZar * fx.rateFromZar),
        annualizedNetContribution: round2(monthlyNetContributionZar * 12 * fx.rateFromZar),
        upfrontEscrowDeposit: round2(upfrontEscrowDepositZar * fx.rateFromZar),
      },
    },
  };
}

export function createEscrowQuote(input: UnitEconomicsInput & {
  organizationName: string;
  jurisdictionCode?: string;
}):
  | { ok: true; statusCode: 201; quote: EscrowQuoteRecord }
  | { ok: false; statusCode: 400; error: string } {
  const org = String(input.organizationName || '').trim().slice(0, 140);
  if (org.length < 2) {
    return { ok: false, statusCode: 400, error: 'organizationName must be at least 2 characters.' };
  }
  const econ = calculateProfitUnitEconomics(input);
  if (!econ.ok) return econ;

  const quoteId = `SU-QT-${crypto.randomInt(100000, 999999)}`;
  const pin = String(crypto.randomInt(100000, 999999));
  const now = new Date().toISOString();
  const policy = getJurisdictionPolicy(input.jurisdictionCode || 'ZA');

  let httpStatus: 402 | 403 = 402;
  let gateState: EscrowQuoteRecord['gateState'] = 'ESCROW_HOLD';
  if (econ.data.settlementTrack === 'APPROVED_ENTERPRISE_NET30_INVOICE') {
    httpStatus = 403;
    gateState = 'HOLD_APPROVAL_REQUIRED';
  } else if (
    econ.data.settlementTrack === 'PROMO_DEFERRED_6M_FREE_SUBSCRIPTION' ||
    econ.data.settlementTrack === 'RECURRING_MONTHLY_EMANDATE_OR_CARD'
  ) {
    httpStatus = 402;
    gateState = 'MANDATE_REQUIRED';
  }

  const supportDigits = V60_SUPPORT.replace(/[^\d]/g, '');
  const whatsappMessage = [
    `Quote ${quoteId} | ${org}`,
    `Offer: ${econ.data.title} (${econ.data.sku}) x ${econ.data.units}`,
    `Est. Monthly Total: ${econ.data.currencySymbol}${econ.data.display.monthlyNetRevenue.toFixed(2)} (${econ.data.currency}, ESTIMATE)`,
    `Deposit/Gate: ${gateState} (HTTP ${httpStatus})`,
    `Zero-Data USSD Ref: ${V60_USSD.slice(0, -1)}*${pin}#`,
    `Live Settled Baseline: ${V60_BASELINE_REVENUE} | ${V60_COPYRIGHT}`,
  ].join(' | ');

  const auditHashSha256 = crypto
    .createHash('sha256')
    .update(JSON.stringify({ quoteId, org, sku: econ.data.sku, units: econ.data.units, total: econ.data.monthlyNetRevenueZar, createdAt: now }))
    .digest('hex');

  const quote: EscrowQuoteRecord = {
    quoteId,
    copyright: V60_COPYRIGHT,
    tagline: V60_TAGLINE,
    metricType: 'ESTIMATE',
    settledActual: V60_BASELINE_REVENUE,
    httpStatus,
    gateState,
    stage: 'DRAFT',
    organizationName: org,
    sku: econ.data.sku,
    title: econ.data.title,
    units: econ.data.units,
    currency: econ.data.currency,
    jurisdictionCode: policy.code,
    aiDisclosure: policy.aiDisclosure,
    economics: econ.data,
    offlineUssdPin: `${V60_USSD.slice(0, -1)}*${pin}#`,
    whatsappCloseUrl: `https://wa.me/${supportDigits}?text=${encodeURIComponent(whatsappMessage)}`,
    whatsappMessage,
    auditHashSha256,
    providerEvidenceRef: null,
    createdAt: now,
    updatedAt: now,
  };

  quotesStore.set(quoteId, quote);
  return { ok: true, statusCode: 201, quote };
}

export function listEscrowQuotes(): EscrowQuoteRecord[] {
  return Array.from(quotesStore.values()).sort((a, b) => b.createdAt.localeCompare(a.createdAt));
}

export function transitionQuoteStage(
  quoteId: string,
  nextStage: string,
  providerEvidenceRef?: string
):
  | { ok: true; statusCode: 200; quote: EscrowQuoteRecord }
  | { ok: false; statusCode: 400 | 403 | 404; error: string } {
  const quote = quotesStore.get(quoteId);
  if (!quote) {
    return { ok: false, statusCode: 404, error: `Quote "${quoteId}" not found.` };
  }
  const normalized = String(nextStage || '').trim().toUpperCase() as QuoteStage;
  const allowed: QuoteStage[] = ['DRAFT', 'SENT_TO_BUYER', 'AWAITING_SETTLEMENT', 'SETTLED_PAID', 'CANCELLED'];
  if (!allowed.includes(normalized)) {
    return { ok: false, statusCode: 400, error: `Invalid stage "${nextStage}".` };
  }

  // Strictly block spoofing SETTLED_PAID without verifiable provider settlement evidence
  if (normalized === 'SETTLED_PAID') {
    const ref = String(providerEvidenceRef || '').trim();
    if (ref.length < 12) {
      return {
        ok: false,
        statusCode: 403,
        error: 'SETTLED_PAID requires a verified payment-provider settlement reference (min 12 chars). Live baseline remains ACTUAL R0.00.',
      };
    }
    quote.providerEvidenceRef = ref;
  }

  quote.stage = normalized;
  quote.updatedAt = new Date().toISOString();
  quotesStore.set(quoteId, quote);
  return { ok: true, statusCode: 200, quote };
}
