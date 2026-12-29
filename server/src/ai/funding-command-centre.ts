/**
 * SWITCH UNIVERSAL GROUP — INTERNATIONAL FUNDING & INVESTMENT COMMAND CENTRE
 * Target: R2,500,000 (TARGET_NOT_SECURED — R0.00 received until verified)
 *
 * Parity with FundingCommandCentre.kt & public/funding.html
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */

import crypto from 'node:crypto';

export const FUNDING_COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
export const FUNDING_TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';

export type FundingReadinessState =
  | 'NOT_STARTED'
  | 'IN_PROGRESS'
  | 'EVIDENCE_REQUIRED'
  | 'UNDER_REVIEW'
  | 'VERIFIED'
  | 'NOT_ELIGIBLE'
  | 'REQUIRES_SEDFA_CONFIRMATION';

export type InvestorPipelineStage =
  | 'DISCOVERED'
  | 'QUALIFIED'
  | 'CONTACT_READY'
  | 'OUTREACH_PREPARED'
  | 'CONTACTED'
  | 'RESPONSE_RECEIVED'
  | 'MEETING_REQUESTED'
  | 'MEETING_COMPLETED'
  | 'DUE_DILIGENCE'
  | 'TERM_SHEET'
  | 'APPROVED'
  | 'DECLINED'
  | 'CLOSED';

export type ForecastScenario = 'CONSERVATIVE' | 'BASE' | 'UPSIDE';

export const READINESS_STATES: FundingReadinessState[] = [
  'NOT_STARTED',
  'IN_PROGRESS',
  'EVIDENCE_REQUIRED',
  'UNDER_REVIEW',
  'VERIFIED',
  'NOT_ELIGIBLE',
  'REQUIRES_SEDFA_CONFIRMATION',
];

export const INVESTOR_PIPELINE_STAGES: InvestorPipelineStage[] = [
  'DISCOVERED',
  'QUALIFIED',
  'CONTACT_READY',
  'OUTREACH_PREPARED',
  'CONTACTED',
  'RESPONSE_RECEIVED',
  'MEETING_REQUESTED',
  'MEETING_COMPLETED',
  'DUE_DILIGENCE',
  'TERM_SHEET',
  'APPROVED',
  'DECLINED',
  'CLOSED',
];

export const FUNDING_TARGET_SUMMARY = {
  copyright: FUNDING_COPYRIGHT,
  tagline: FUNDING_TAGLINE,
  fundingStatus: 'TARGET_NOT_SECURED' as const,
  totalTargetZar: 2_500_000,
  totalReceivedZar: 0,
  launchPriorityMarkets: ['ZA (Phoenix 4068 & Newlands East pilot)', 'US', 'GB', 'AU', 'CA'],
  tranches: [
    {
      code: 'SEDFA_BLENDED',
      label: 'SEDFA / Eligible Blended Finance Target',
      targetZar: 2_000_000,
      receivedZar: 0,
      status: 'TARGET_NOT_SECURED' as const,
      readinessState: 'REQUIRES_SEDFA_CONFIRMATION' as FundingReadinessState,
    },
    {
      code: 'PRIVATE_INVESTMENT',
      label: 'Private Investment Target',
      targetZar: 300_000,
      receivedZar: 0,
      status: 'TARGET_NOT_SECURED' as const,
      readinessState: 'NOT_STARTED' as FundingReadinessState,
    },
    {
      code: 'EQUIPMENT_SPONSORSHIP',
      label: 'Equipment & Technology Sponsorship Target',
      targetZar: 200_000,
      receivedZar: 0,
      status: 'TARGET_NOT_SECURED' as const,
      readinessState: 'NOT_STARTED' as FundingReadinessState,
    },
  ],
};

export interface ReadinessCheckItem {
  itemId: string;
  agency: 'SEDFA' | 'NYDA' | 'TIA';
  requirement: string;
  state: FundingReadinessState;
  evidenceRef: string | null;
}

export interface ExpenseAllocation {
  expenseLineId: string;
  description: string;
  sourceTranche: 'SEDFA_BLENDED' | 'PRIVATE_INVESTMENT' | 'EQUIPMENT_SPONSORSHIP';
  amountZar: number;
  recordedAt: string;
}

const readinessItems = new Map<string, ReadinessCheckItem>([
  ['sedfa-cipc', { itemId: 'sedfa-cipc', agency: 'SEDFA', requirement: 'Verified CIPC registration & beneficial ownership certificate', state: 'EVIDENCE_REQUIRED', evidenceRef: null }],
  ['sedfa-tax', { itemId: 'sedfa-tax', agency: 'SEDFA', requirement: 'SARS tax compliance PIN / verification', state: 'EVIDENCE_REQUIRED', evidenceRef: null }],
  ['sedfa-eligibility', { itemId: 'sedfa-eligibility', agency: 'SEDFA', requirement: 'Formal blended-finance programme eligibility confirmation', state: 'REQUIRES_SEDFA_CONFIRMATION', evidenceRef: null }],
  ['nyda-profile', { itemId: 'nyda-profile', agency: 'NYDA', requirement: 'Applicant profile & supporting documentation check', state: 'NOT_STARTED', evidenceRef: null }],
  ['tia-rd', { itemId: 'tia-rd', agency: 'TIA', requirement: 'Technology innovation technical validation dossier', state: 'IN_PROGRESS', evidenceRef: null }],
]);

const allocations = new Map<string, ExpenseAllocation>();
const investorLeads: Array<{
  leadId: string;
  organization: string;
  stage: InvestorPipelineStage;
  targetTranche: 'SEDFA_BLENDED' | 'PRIVATE_INVESTMENT' | 'EQUIPMENT_SPONSORSHIP';
  verbalInterestOnly: boolean;
  committedZar: number;
  notes: string;
}> = [];

export function resetFundingStoreForTests() {
  allocations.clear();
  investorLeads.length = 0;
  readinessItems.set('sedfa-cipc', { itemId: 'sedfa-cipc', agency: 'SEDFA', requirement: 'Verified CIPC registration & beneficial ownership certificate', state: 'EVIDENCE_REQUIRED', evidenceRef: null });
}

export function listReadinessItems() {
  return Array.from(readinessItems.values());
}

export function updateReadinessItem(itemId: string, state: FundingReadinessState, evidenceRef?: string | null) {
  const existing = readinessItems.get(itemId);
  if (!existing) {
    return { valid: false as const, statusCode: 404, error: `Unknown readiness item '${itemId}'.` };
  }
  if (!READINESS_STATES.includes(state)) {
    return { valid: false as const, statusCode: 400, error: `Invalid readiness state '${state}'.` };
  }
  const cleanRef = evidenceRef?.trim() || null;
  // A checkbox is NOT proof of eligibility: VERIFIED requires an evidence document reference.
  if (state === 'VERIFIED' && (!cleanRef || cleanRef.length < 4)) {
    return {
      valid: false as const,
      statusCode: 422,
      error: 'Readiness state VERIFIED requires an evidenceRef document identifier (a checkbox is not proof of eligibility).',
    };
  }
  const updated: ReadinessCheckItem = { ...existing, state, evidenceRef: cleanRef ?? existing.evidenceRef };
  readinessItems.set(itemId, updated);
  return { valid: true as const, statusCode: 200, item: updated };
}

export function allocateExpenseLine(input: {
  expenseLineId: string;
  description: string;
  sourceTranche: 'SEDFA_BLENDED' | 'PRIVATE_INVESTMENT' | 'EQUIPMENT_SPONSORSHIP';
  amountZar: number;
}) {
  const expenseLineId = (input.expenseLineId || '').trim().toUpperCase();
  const description = (input.description || '').trim();
  const amountZar = Number(input.amountZar);
  const validTranches = new Set(['SEDFA_BLENDED', 'PRIVATE_INVESTMENT', 'EQUIPMENT_SPONSORSHIP']);

  if (!expenseLineId || !description || !validTranches.has(input.sourceTranche) || !Number.isFinite(amountZar) || amountZar <= 0) {
    return { valid: false as const, statusCode: 400, error: 'Valid expenseLineId, description, sourceTranche, and positive amountZar are required.' };
  }

  // Strictly block double-funding the same expense line item
  if (allocations.has(expenseLineId)) {
    const prev = allocations.get(expenseLineId)!;
    return {
      valid: false as const,
      statusCode: 409,
      error: `DOUBLE_FUNDING_BLOCKED: Expense line '${expenseLineId}' is already allocated to ${prev.sourceTranche} (R${prev.amountZar}).`,
    };
  }

  const trancheCap = FUNDING_TARGET_SUMMARY.tranches.find((t) => t.code === input.sourceTranche)!.targetZar;
  const currentTrancheSum = Array.from(allocations.values())
    .filter((a) => a.sourceTranche === input.sourceTranche)
    .reduce((sum, a) => sum + a.amountZar, 0);

  if (currentTrancheSum + amountZar > trancheCap) {
    return {
      valid: false as const,
      statusCode: 422,
      error: `Tranche cap exceeded for ${input.sourceTranche}: R${currentTrancheSum + amountZar} > R${trancheCap}.`,
    };
  }

  const record: ExpenseAllocation = {
    expenseLineId,
    description,
    sourceTranche: input.sourceTranche,
    amountZar,
    recordedAt: new Date().toISOString(),
  };
  allocations.set(expenseLineId, record);
  return { valid: true as const, statusCode: 201, allocation: record, totalAllocatedZar: getTotalAllocatedZar() };
}

export function listExpenseAllocations() {
  return Array.from(allocations.values());
}

export function getTotalAllocatedZar() {
  return Array.from(allocations.values()).reduce((sum, a) => sum + a.amountZar, 0);
}

export function addInvestorLead(input: {
  organization: string;
  stage?: InvestorPipelineStage;
  targetTranche?: 'SEDFA_BLENDED' | 'PRIVATE_INVESTMENT' | 'EQUIPMENT_SPONSORSHIP';
  verbalInterestOnly?: boolean;
  committedZar?: number;
  notes?: string;
}) {
  const organization = (input.organization || '').trim();
  const stage = input.stage || 'DISCOVERED';
  if (!organization || !INVESTOR_PIPELINE_STAGES.includes(stage)) {
    return { valid: false as const, statusCode: 400, error: 'organization and valid 13-stage InvestorPipelineStage are required.' };
  }
  const verbalOnly = input.verbalInterestOnly ?? true;
  const committedZar = Number(input.committedZar || 0);
  // Never classify verbal interest as committed investment
  if (verbalOnly && committedZar > 0) {
    return {
      valid: false as const,
      statusCode: 422,
      error: 'Verbal interest cannot be recorded as committed investment. committedZar must remain 0 until signed approval.',
    };
  }
  if (committedZar > 0 && stage !== 'APPROVED' && stage !== 'CLOSED') {
    return {
      valid: false as const,
      statusCode: 422,
      error: `Committed investment requires stage APPROVED or CLOSED (received '${stage}').`,
    };
  }

  const lead = {
    leadId: `INV-${crypto.randomBytes(3).toString('hex').toUpperCase()}`,
    organization,
    stage,
    targetTranche: input.targetTranche || 'PRIVATE_INVESTMENT',
    verbalInterestOnly: verbalOnly,
    committedZar,
    notes: (input.notes || '').trim(),
  };
  investorLeads.push(lead);
  return { valid: true as const, statusCode: 201, lead };
}

export function listInvestorLeads() {
  return investorLeads;
}

export function build18MonthModel(params: {
  scenario?: ForecastScenario;
  startingMonthlyBurnZar?: number;
  monthlyNewCustomers?: number;
  arpuZar?: number;
}) {
  const scenario: ForecastScenario = params.scenario || 'BASE';
  const scenarioMult = scenario === 'CONSERVATIVE' ? 0.65 : scenario === 'UPSIDE' ? 1.45 : 1.0;
  const burn = Math.max(0, Number.isFinite(params.startingMonthlyBurnZar) ? Number(params.startingMonthlyBurnZar) : 95_000);
  const baseAdds = Math.max(0, Number.isFinite(params.monthlyNewCustomers) ? Number(params.monthlyNewCustomers) : 30);
  const arpu = Math.max(0, Number.isFinite(params.arpuZar) ? Number(params.arpuZar) : 499);

  let activeCustomers = 0;
  let cumulativeCashZar = 0; // Starts at ACTUAL R0.00 (target funding not secured!)
  const months = [];

  for (let m = 1; m <= 18; m++) {
    const adds = Math.round(baseAdds * scenarioMult * (1 + (m - 1) * 0.08));
    activeCustomers = Math.max(0, Math.round(activeCustomers * 0.97) + adds);
    const revenueZar = Math.round(activeCustomers * arpu * 100) / 100;
    const netZar = Math.round((revenueZar - burn) * 100) / 100;
    cumulativeCashZar = Math.round((cumulativeCashZar + netZar) * 100) / 100;
    months.push({ month: m, activeCustomers, projectedRevenueZar: revenueZar, projectedBurnZar: burn, projectedNetZar: netZar, cumulativeCashZar });
  }

  return {
    copyright: FUNDING_COPYRIGHT,
    metricType: 'PROJECTION' as const,
    fundingStatus: 'TARGET_NOT_SECURED' as const,
    scenario,
    assumptions: { startingMonthlyBurnZar: burn, monthlyNewCustomers: baseAdds, arpuZar: arpu, monthlyChurnAssumptionPct: 3 },
    disclaimer: 'Editable 18-month PROJECTION model starting from ACTUAL R0.00 received funding and R0.00 settled revenue.',
    months,
  };
}

export interface Month1ConcurrentTrack {
  trackId: string;
  orderIndex: number;
  name: string;
  storefrontCode: string;
  cashMechanism: string;
  timeToFirstCash: string;
  upfrontCashPerUnitZar: number;
  recurringMrrPerUnitZar: number;
  baseMonth1Units: number;
  weeklyCompoundingFactor: number;
  complianceGate: string;
}

export const MONTH1_CONCURRENT_TRACKS: Month1ConcurrentTrack[] = [
  {
    trackId: 'IC_BPO_DEPOSITS',
    orderIndex: 1,
    name: 'Illuminated-Connect Zero-R0 BPO & Wholesale Upfront Deposits',
    storefrontCode: 'ILLUMINATED_CONNECT',
    cashMechanism: '100% paid SKUs (GhostBridge R4,499+R1,499 deposit; Startup BPO R8,499+R1,499; Wholesale 40-Seat R12,999+R1,499) + 7-day escrow pilot',
    timeToFirstCash: '0–48 hours (HTTP 402 Escrow)',
    upfrontCashPerUnitZar: 1_499,
    recurringMrrPerUnitZar: 4_499,
    baseMonth1Units: 6,
    weeklyCompoundingFactor: 1.35,
    complianceGate: 'Zero R0 tiers + HTTP 402 ESCROW_HOLD prior to BPO pod spin-up',
  },
  {
    trackId: 'AETHER_QR_ESIM',
    orderIndex: 2,
    name: 'Zero-Logistics Digital QR eSIM Instant Activation',
    storefrontCode: 'AETHER_NET',
    cashMechanism: 'Instant GSMA SGP.22 LPA QR & USSD PIN issuance across 195 countries — zero hardware shipping or trenching lag',
    timeToFirstCash: '< 5 minutes (Instant Checkout)',
    upfrontCashPerUnitZar: 99,
    recurringMrrPerUnitZar: 299,
    baseMonth1Units: 85,
    weeklyCompoundingFactor: 1.42,
    complianceGate: 'Storefront-isolated LPA strings (rsp.aether-net.super / rsp.universalconnect.group)',
  },
  {
    trackId: 'POF1_CLIENT_ODM',
    orderIndex: 3,
    name: 'Client-Funded POF-1 White-Label ODM Hardware Escrow',
    storefrontCode: 'POF1_FABRIC',
    cashMechanism: '100% buyer-funded factory pre-orders (EDGE-MINI R2,999 / OMNI-PRO R6,499 / CARRIER-10G R14,999) — zero working-capital drain',
    timeToFirstCash: 'Day 1 Escrow Lock',
    upfrontCashPerUnitZar: 6_499,
    recurringMrrPerUnitZar: 399,
    baseMonth1Units: 8,
    weeklyCompoundingFactor: 1.28,
    complianceGate: 'HTTP 402 ESCROW_HOLD + typeApprovalRequired=true per ICASA/FCC/Ofcom/ETSI',
  },
  {
    trackId: 'MATRIX_AND_STAGE_SAAS',
    orderIndex: 4,
    name: 'Matrix GPT™ Commercial SaaS & SwitchStage™ Flat Creator Plans',
    storefrontCode: 'MATRIX_GPT',
    cashMechanism: 'Cloud-instant AI workspaces (R199–R4,999/mo) & SwitchStage™ flat creator plans (R299/R799/mo — NO 80/20 split)',
    timeToFirstCash: 'Instant Cloud Provisioning',
    upfrontCashPerUnitZar: 0,
    recurringMrrPerUnitZar: 449,
    baseMonth1Units: 42,
    weeklyCompoundingFactor: 1.38,
    complianceGate: 'Server-side env keys only; zero client secrets; 7-word opt-out gate',
  },
  {
    trackId: 'CORE_MDU_AND_GUARD',
    orderIndex: 5,
    name: 'CORE Verified Fibre Referrals, Bulk MDU & Switch-Guard™ Add-Ons',
    storefrontCode: 'SWITCH_CORE',
    cashMechanism: 'Verified address partner referral bounties + Bulk MDU multi-unit estate blocks (R149–R349/unit) + Switch-Guard™ (R99/mo)',
    timeToFirstCash: 'Day 1–7 Activation Window',
    upfrontCashPerUnitZar: 349,
    recurringMrrPerUnitZar: 249,
    baseMonth1Units: 34,
    weeklyCompoundingFactor: 1.32,
    complianceGate: 'Authorised provider address verification before claiming coverage',
  },
  {
    trackId: 'IC_PARTNER_RESELLERS',
    orderIndex: 6,
    name: 'Force-Multiplier Agency & WISP Reseller Channel (10–50 Downstream Seats)',
    storefrontCode: 'ILLUMINATED_CONNECT',
    cashMechanism: 'Week-1 onboarding of Agency-10 (R1,999 setup + R4,999/mo) & Reseller-50 (R4,500 setup + R14,999/mo) multiplying reach simultaneously',
    timeToFirstCash: 'Week 1 Onboarding Escrow',
    upfrontCashPerUnitZar: 1_999,
    recurringMrrPerUnitZar: 4_999,
    baseMonth1Units: 4,
    weeklyCompoundingFactor: 1.5,
    complianceGate: 'KYB check + HTTP 402 escrow + curated public HTTPS partner portals only',
  },
  {
    trackId: 'SWITCHLIST_SAFE_ESCROW',
    orderIndex: 7,
    name: 'SwitchList Safe-Escrow 2.0 Non-Custodial Hardware & Fibre Marketplace',
    storefrontCode: 'SWITCH_CORE',
    cashMechanism: 'Non-custodial mediated B2B/SME router, solar & CPE transactions generating platform facilitation fees per cleared order',
    timeToFirstCash: '24–72 hours per trade',
    upfrontCashPerUnitZar: 275,
    recurringMrrPerUnitZar: 0,
    baseMonth1Units: 26,
    weeklyCompoundingFactor: 1.3,
    complianceGate: 'Strictly non-custodial; blocks counterfeit/prohibited goods',
  },
  {
    trackId: 'BOT_SWARM_50_DISPATCH',
    orderIndex: 8,
    name: '50-Bot Global 6-Continent & 42-Role Omni-Industry Pipeline Swarm',
    storefrontCode: 'GLOBAL_CRM_50',
    cashMechanism: 'Concurrent public-HTTPS corporate & government tender ingestion across 6 continents & 5 sectors feeding Tracks 1–7 daily',
    timeToFirstCash: 'Continuous Hour-1 Pipeline Feed',
    upfrontCashPerUnitZar: 499,
    recurringMrrPerUnitZar: 1_299,
    baseMonth1Units: 14,
    weeklyCompoundingFactor: 1.48,
    complianceGate: 'PENDING_CONSENT (consentGiven=false), SHA-256 contact hashes, 10-jurisdiction AI disclosure & human approval gate',
  },
];

export function buildMonth1SimultaneousPlan(params: {
  scenario?: ForecastScenario;
  monthlyBurnZar?: number;
  enabledTrackIds?: string[];
} = {}) {
  const scenario: ForecastScenario = params.scenario || 'BASE';
  const scenarioMult = scenario === 'CONSERVATIVE' ? 0.65 : scenario === 'UPSIDE' ? 1.45 : 1.0;
  const monthlyBurnZar = Math.max(
    0,
    Number.isFinite(params.monthlyBurnZar) ? Number(params.monthlyBurnZar) : 95_000
  );
  const enabledSet =
    params.enabledTrackIds && params.enabledTrackIds.length > 0
      ? new Set(params.enabledTrackIds.map((id) => id.trim().toUpperCase()))
      : null;

  const activeTracks = MONTH1_CONCURRENT_TRACKS.filter(
    (t) => !enabledSet || enabledSet.has(t.trackId)
  );

  // Wave weights share out 30 days with progressive parallel acceleration across Weeks 1..4
  const waveDefs = [
    { wave: 1, label: 'Wave 1 • Days 1–7 (Immediate Cash-First Launch)', startDay: 1, endDay: 7, velocityShare: 0.14 },
    { wave: 2, label: 'Wave 2 • Days 8–14 (Reseller + Bot Acceleration)', startDay: 8, endDay: 14, velocityShare: 0.21 },
    { wave: 3, label: 'Wave 3 • Days 15–21 (Parallel Scale & MDU Batch)', startDay: 15, endDay: 21, velocityShare: 0.28 },
    { wave: 4, label: 'Wave 4 • Days 22–30 (Compounded Run-Rate Exit)', startDay: 22, endDay: 30, velocityShare: 0.37 },
  ];

  const trackProjections = activeTracks.map((t) => {
    const projectedUnits = Math.max(1, Math.round(t.baseMonth1Units * scenarioMult));
    const projectedUpfrontCashZar = Math.round(projectedUnits * t.upfrontCashPerUnitZar * 100) / 100;
    const projectedMrrCashZar = Math.round(projectedUnits * t.recurringMrrPerUnitZar * 100) / 100;
    const projectedMonth1TotalZar = Math.round((projectedUpfrontCashZar + projectedMrrCashZar) * 100) / 100;
    return {
      ...t,
      projectedUnits,
      projectedUpfrontCashZar,
      projectedMrrCashZar,
      projectedMonth1TotalZar,
      metricType: 'PROJECTION' as const,
    };
  });

  const totalMonth1GrossZar =
    Math.round(trackProjections.reduce((s, t) => s + t.projectedMonth1TotalZar, 0) * 100) / 100;
  const totalUpfrontCashZar =
    Math.round(trackProjections.reduce((s, t) => s + t.projectedUpfrontCashZar, 0) * 100) / 100;
  const totalRecurringMrrZar =
    Math.round(trackProjections.reduce((s, t) => s + t.projectedMrrCashZar, 0) * 100) / 100;

  let runningCash = 0;
  const dailyBurn = monthlyBurnZar / 30;
  const dailyProgression: Array<{
    day: number;
    wave: number;
    activeTracksCount: number;
    projectedDailyCashZar: number;
    cumulativeGrossCashZar: number;
    cumulativeNetAfterBurnZar: number;
    metricType: 'PROJECTION';
  }> = [];

  const weeklyWaves = waveDefs.map((w) => {
    const daySpan = w.endDay - w.startDay + 1;
    const waveCash = Math.round(totalMonth1GrossZar * w.velocityShare * 100) / 100;
    const dailySlice = waveCash / daySpan;
    for (let d = w.startDay; d <= w.endDay; d++) {
      // Smooth intra-wave progression so every day advances strictly forward
      const intraSlope = 0.85 + 0.3 * ((d - w.startDay) / Math.max(1, daySpan - 1));
      const dayCash = Math.round(dailySlice * intraSlope * 100) / 100;
      runningCash = Math.round((runningCash + dayCash) * 100) / 100;
      dailyProgression.push({
        day: d,
        wave: w.wave,
        activeTracksCount: activeTracks.length,
        projectedDailyCashZar: dayCash,
        cumulativeGrossCashZar: runningCash,
        cumulativeNetAfterBurnZar: Math.round((runningCash - dailyBurn * d) * 100) / 100,
        metricType: 'PROJECTION',
      });
    }
    return {
      wave: w.wave,
      label: w.label,
      days: `${w.startDay}-${w.endDay}`,
      concurrentTracksRunning: activeTracks.length,
      projectedWaveCashZar: waveCash,
      projectedEndCumulativeZar: runningCash,
      metricType: 'PROJECTION' as const,
    };
  });

  const day30CumulativeGrossZar =
    dailyProgression.length > 0 ? dailyProgression[dailyProgression.length - 1].cumulativeGrossCashZar : 0;
  const projectedMonth1NetZar = Math.round((day30CumulativeGrossZar - monthlyBurnZar) * 100) / 100;

  return {
    copyright: FUNDING_COPYRIGHT,
    tagline: FUNDING_TAGLINE,
    architectureMode: 'SIMULTANEOUS_MONTH1_WAVE_PROGRESSION',
    metricType: 'PROJECTION' as const,
    fundingStatus: 'TARGET_NOT_SECURED' as const,
    settledActualBaseline: 'ACTUAL R0.00',
    scenario,
    monthlyBurnZar,
    activeTracksCount: activeTracks.length,
    totalAvailableTracks: MONTH1_CONCURRENT_TRACKS.length,
    projectedUpfrontCashZar: totalUpfrontCashZar,
    projectedRecurringMrrZar: totalRecurringMrrZar,
    projectedMonth1GrossZar: day30CumulativeGrossZar,
    projectedMonth1NetZar,
    breakEvenDay:
      dailyProgression.find((d) => d.cumulativeNetAfterBurnZar >= 0 && d.cumulativeGrossCashZar > 0)?.day ?? null,
    humanApprovalRequiredOnBots: true,
    tracks: trackProjections,
    weeklyWaves,
    dailyProgression,
    disclaimer:
      'Structural cash-first PROJECTION running all 8 revenue engines simultaneously from Day 1. Live settled revenue remains ACTUAL R0.00 until cleared HTTP 402 escrow receipts post.',
  };
}

