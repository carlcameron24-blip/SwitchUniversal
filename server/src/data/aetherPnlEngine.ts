/**
 * AETHER-NeT SUPER (v8) — Demand-Adjusted Net P&L, Marketing Spend & Regulatory Cost Engine
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 *
 * GOVERNANCE INVARIANT:
 * - Never fabricates live customer demand: liveDemandTelemetry reflects actual store records only.
 * - Demand realization %, CAC/LTV, and net EBITDA are strictly PROJECTION.
 * - Regulatory, licensing, compliance, and infrastructure reserves are strictly ESTIMATE.
 * - actualSettledZar remains 0 until live billing/aggregator webhooks settle.
 */

import type {
  AetherNetCostLineItem,
  AetherNetPnlInput,
  AetherNetPnlResult,
} from '../types/index.js';
import { simulateAetherNetRevenue } from './aetherAutopilotEngine.js';

export function computeAetherNetPnl(
  rawInput: AetherNetPnlInput,
  telemetryCounts: {
    verifiedUtilityIntents: number;
    verifiedReferrals: number;
    verifiedBotSessions: number;
  } = { verifiedUtilityIntents: 0, verifiedReferrals: 0, verifiedBotSessions: 0 }
): AetherNetPnlResult {
  const sim = simulateAetherNetRevenue(rawInput);
  const subs = sim.inputs.activeSubscribers;
  const b2b = sim.inputs.b2bTenants;
  const currency = sim.currency;
  const rate = sim.exchangeRateFromZar;

  const demandRealizationPct = Math.max(10, Math.min(150, Number(rawInput.demandRealizationPct ?? 65)));
  const monthlyChurnPct = Math.max(0.5, Math.min(20, Number(rawInput.monthlyChurnPct ?? 2.5)));
  const blendedCacZar = Math.max(50, Math.min(5000, Number(rawInput.blendedCacZar ?? 420)));
  const includeGlobalRegReserve = rawInput.includeGlobalRegReserve ?? subs >= 500;

  const defaultMarketingBudget =
    subs <= 500 ? 25000 : subs <= 3500 ? 180000 : subs <= 15000 ? 650000 : 2800000;
  const monthlyMarketingSpendZar = Math.max(
    0,
    Math.min(25_000_000, Number(rawInput.monthlyMarketingSpendZar ?? defaultMarketingBudget))
  );

  const demandFactor = demandRealizationPct / 100;
  const grossCapacityMrrZar = sim.projectedMrrZar;
  const demandAdjustedMrrZar = Number((grossCapacityMrrZar * demandFactor).toFixed(2));
  const demandAdjustedGrossProfitZar = Number(
    (sim.projectedGrossProfitMonthlyZar * demandFactor).toFixed(2)
  );
  const blendedGrossMarginPct = sim.blendedGrossMarginPct;
  const demandAdjustedArpuZar =
    subs > 0 ? Number((demandAdjustedMrrZar / subs).toFixed(2)) : 0;

  // Licensed telecom revenue basis for ICASA USAF (0.2% of ECS/ECNS licensed revenue)
  const licensedTelecomRevZar = sim.streams
    .filter((s) =>
      ['QUAD_PLAY_SUBS', 'GLOBAL_VOICE_DID', 'ANYCAST_IP_DDOS', 'CHURN_WINBACK_AUTO'].includes(
        s.streamCode
      )
    )
    .reduce((sum, s) => sum + s.monthlyZar * demandFactor, 0);

  const globalRegZar = !includeGlobalRegReserve
    ? 0
    : subs < 10000
    ? 22000
    : 85000;

  const rawLines: Array<{
    code: string;
    name: string;
    category: AetherNetCostLineItem['category'];
    monthlyZar: number;
    basisNote: string;
  }> = [
    {
      code: 'MARKETING_PAID_PARTNER',
      name: 'Customer Acquisition & Partner Marketing Spend',
      category: 'MARKETING',
      monthlyZar: monthlyMarketingSpendZar,
      basisNote: `Target blended CAC R${blendedCacZar.toFixed(0)} across paid digital & ?ref= campaigns`,
    },
    {
      code: 'ICASA_ECNS_ECS',
      name: 'ICASA ECS / ECNS Licence Renewal Reserve (SA)',
      category: 'REGULATORY_LICENSING',
      monthlyZar: 18500,
      basisNote: 'Amortized SA telecom licensing, annual compliance filings & legal upkeep',
    },
    {
      code: 'USAF_SPECTRUM_NUM',
      name: 'ICASA USAF Levy (0.2%) & Numbering Fee Reserve',
      category: 'REGULATORY_LICENSING',
      monthlyZar: 4500 + licensedTelecomRevZar * 0.002,
      basisNote: '0.2% of licensed telecom revenue + numbering allocation reserve',
    },
    {
      code: 'OFCOM_FCC_GLOBAL',
      name: 'Global Regulatory Reserve (Ofcom / FCC / EU / IMDA)',
      category: 'REGULATORY_LICENSING',
      monthlyZar: globalRegZar,
      basisNote: includeGlobalRegReserve
        ? 'Cross-border filing, local representative & telecom registration reserve'
        : 'Disabled (domestic SA footprint only)',
    },
    {
      code: 'POPIA_GDPR_DPO',
      name: 'POPIA / GDPR Data Protection Officer & Audits',
      category: 'COMPLIANCE_SECURITY',
      monthlyZar: 14000 + subs * 1.2,
      basisNote: 'Information Officer, consent audit trail, privacy counsel (R14k + R1.20/sub)',
    },
    {
      code: 'FICA_PCI_KYC',
      name: 'KYC / AML / PCI-DSS & Payment Processing Rail Fees',
      category: 'COMPLIANCE_SECURITY',
      monthlyZar: 8500 + demandAdjustedMrrZar * 0.018,
      basisNote: 'Non-custodial card/EFT gateway fee (~1.8% blended) + KYC/fraud checks',
    },
    {
      code: 'CYBER_PI_INSURANCE',
      name: 'Cyber Liability & Professional Indemnity Insurance',
      category: 'COMPLIANCE_SECURITY',
      monthlyZar: 12000 + subs * 0.9,
      basisNote: 'Enterprise SLA & consumer protection reserve (R12k + R0.90/sub)',
    },
    {
      code: 'LEGAL_TAX_AUDIT',
      name: 'External Audit, VAT/Tax Reconciliation & Legal Retainer',
      category: 'COMPLIANCE_SECURITY',
      monthlyZar: 16000 + b2b * 650,
      basisNote: 'Statutory audit, multi-currency tax filings & B2B MSAs (R16k + R650/B2B)',
    },
    {
      code: 'AWS_NOC_SUPPORT',
      name: 'AWS af-south-1 Infra, Transit & 24/7 NOC Reserve',
      category: 'INFRA_OPS',
      monthlyZar: 24000 + subs * 18 + b2b * 1100,
      basisNote: 'ECS Fargate, RDS PG17, Redis 7, PoP monitoring & support escalation (R24k + R18/sub)',
    },
  ];

  const costLines: AetherNetCostLineItem[] = rawLines.map((l) => ({
    code: l.code,
    name: l.name,
    category: l.category,
    monthlyZar: Number(l.monthlyZar.toFixed(2)),
    monthlyDisplay: Number((l.monthlyZar * rate).toFixed(2)),
    basisNote: l.basisNote,
    metricLabel: 'ESTIMATE',
  }));

  const totalMarketingSpendZar = Number(monthlyMarketingSpendZar.toFixed(2));
  const totalRegulatoryComplianceZar = Number(
    costLines
      .filter((l) => l.category === 'REGULATORY_LICENSING' || l.category === 'COMPLIANCE_SECURITY')
      .reduce((s, l) => s + l.monthlyZar, 0)
      .toFixed(2)
  );
  const totalInfraOpsZar = Number(
    costLines
      .filter((l) => l.category === 'INFRA_OPS')
      .reduce((s, l) => s + l.monthlyZar, 0)
      .toFixed(2)
  );

  const netOperatingProfitZar = Number(
    (
      demandAdjustedGrossProfitZar -
      totalMarketingSpendZar -
      totalRegulatoryComplianceZar -
      totalInfraOpsZar
    ).toFixed(2)
  );
  const netOperatingMarginPct =
    demandAdjustedMrrZar > 0
      ? Number(((netOperatingProfitZar / demandAdjustedMrrZar) * 100).toFixed(1))
      : 0;

  const impliedMonthlyNewAdds =
    blendedCacZar > 0 ? Math.floor(monthlyMarketingSpendZar / blendedCacZar) : 0;

  const monthlyGrossProfitPerSub =
    subs > 0 ? demandAdjustedGrossProfitZar / subs : 0;
  const ltvZar = Number((monthlyGrossProfitPerSub / (monthlyChurnPct / 100)).toFixed(2));
  const ltvToCacRatio =
    blendedCacZar > 0 ? Number((ltvZar / blendedCacZar).toFixed(2)) : 0;
  const cacPaybackMonths =
    monthlyGrossProfitPerSub > 0
      ? Number((blendedCacZar / monthlyGrossProfitPerSub).toFixed(1))
      : 0;

  // Approximate contribution margin per subscriber after variable compliance/rail/infra (~R20.10 + 2% rev)
  const fixedCostsZar =
    monthlyMarketingSpendZar + 18500 + 4500 + globalRegZar + 14000 + 8500 + 12000 + 16000 + 24000 + b2b * 1750;
  const netVarContributionPerSub = Math.max(
    1,
    monthlyGrossProfitPerSub - (1.2 + 0.9 + 18 + demandAdjustedArpuZar * 0.02)
  );
  const breakEvenSubscribers = Math.ceil(fixedCostsZar / netVarContributionPerSub);

  return {
    currency,
    exchangeRateFromZar: sim.exchangeRateFromZar,
    inputs: {
      activeSubscribers: subs,
      avgUtilitySpendZar: sim.inputs.avgUtilitySpendZar,
      b2bTenants: b2b,
      activePartners: sim.inputs.activePartners,
      fastTvDailyHours: sim.inputs.fastTvDailyHours,
      demandRealizationPct,
      monthlyMarketingSpendZar,
      blendedCacZar,
      monthlyChurnPct,
      includeGlobalRegReserve,
    },
    liveDemandTelemetry: {
      verifiedUtilityIntents: telemetryCounts.verifiedUtilityIntents,
      verifiedReferrals: telemetryCounts.verifiedReferrals,
      verifiedBotSessions: telemetryCounts.verifiedBotSessions,
      actualSettledZar: 0,
      source: 'LIVE_STORE_RECORDS_ONLY',
      metricLabel: 'ACTUAL',
    },
    grossCapacityMrrZar,
    grossCapacityMrrDisplay: Number((grossCapacityMrrZar * rate).toFixed(2)),
    demandAdjustedMrrZar,
    demandAdjustedMrrDisplay: Number((demandAdjustedMrrZar * rate).toFixed(2)),
    demandAdjustedGrossProfitZar,
    demandAdjustedGrossProfitDisplay: Number((demandAdjustedGrossProfitZar * rate).toFixed(2)),
    blendedGrossMarginPct,
    demandAdjustedArpuZar,
    demandAdjustedArpuDisplay: Number((demandAdjustedArpuZar * rate).toFixed(2)),
    totalMarketingSpendZar,
    totalMarketingSpendDisplay: Number((totalMarketingSpendZar * rate).toFixed(2)),
    totalRegulatoryComplianceZar,
    totalRegulatoryComplianceDisplay: Number((totalRegulatoryComplianceZar * rate).toFixed(2)),
    totalInfraOpsZar,
    totalInfraOpsDisplay: Number((totalInfraOpsZar * rate).toFixed(2)),
    netOperatingProfitZar,
    netOperatingProfitDisplay: Number((netOperatingProfitZar * rate).toFixed(2)),
    netOperatingMarginPct,
    impliedMonthlyNewAdds,
    ltvZar,
    ltvToCacRatio,
    cacPaybackMonths,
    breakEvenSubscribers,
    costLines,
    actualSettledZar: 0,
    actualMetricLabel: 'ACTUAL',
    projectionMetricLabel: 'PROJECTION',
    costMetricLabel: 'ESTIMATE',
    complianceNotice:
      'Net P&L reflects PROJECTION demand realization and ESTIMATE marketing, regulatory/licensing, and cloud/NOC reserves. ACTUAL settled revenue remains R0.00 until live webhooks clear.',
    generatedAt: new Date().toISOString(),
  };
}
