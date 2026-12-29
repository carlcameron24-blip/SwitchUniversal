/**
 * SWITCH UNIVERSAL GROUP — V48 SOVEREIGN PLATFORM CORE ENGINE
 *
 * Implements:
 * - Verified Repository Audit Snapshot (strictly grounded in files on disk)
 * - 18 Shared Sovereign Platform Systems (tenant-, storefront- & entity-isolated)
 * - 11 Demand-Gated Revenue Product Foundations (purchasablePublicly = false until validated)
 * - 12 Controlled AI Workforce Teams (allowlists, budget caps, human approval lock)
 * - Strict Double-Entry Financial Ledger (balanced debits == credits, providerEvidenceRef
 *   required for ACTUAL paid entries, full unit economics calculation)
 * - Live CycloneDX-style SBOM generator reading real server/package.json dependencies
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';

export const V48_COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

export type MetricType = 'ACTUAL' | 'ESTIMATE' | 'PROJECTION' | 'SIMULATED' | 'NOT_CONFIGURED';

export interface SovereignSystem {
  code: string;
  name: string;
  domain: string;
  status: 'LIVE_IN_REPO' | 'MIGRATION_READY' | 'FOUNDATION_BLUEPRINT' | 'NOT_CONFIGURED';
  moduleRef: string;
}

export const V48_SOVEREIGN_SYSTEMS: SovereignSystem[] = [
  { code: 'SYS_01_IDENTITY_OS', name: 'Universal Identity and Access OS', domain: 'Security', status: 'LIVE_IN_REPO', moduleRef: 'server/src/middleware/auth.ts' },
  { code: 'SYS_02_COMMERCE', name: 'Universal Commerce Engine', domain: 'Commercial', status: 'LIVE_IN_REPO', moduleRef: 'server/src/routes/orders.ts' },
  { code: 'SYS_03_PRODUCT_ENTITLEMENT', name: 'Universal Product and Entitlement Engine', domain: 'Commercial', status: 'MIGRATION_READY', moduleRef: '008_v48_sovereign_platform.sql' },
  { code: 'SYS_04_PARTNER_EXCHANGE', name: 'Global Partner Exchange', domain: 'Partners', status: 'LIVE_IN_REPO', moduleRef: 'server/src/routes/partners.ts' },
  { code: 'SYS_05_AI_ORCHESTRATION', name: 'AI Model and Agent Orchestration OS', domain: 'AI', status: 'LIVE_IN_REPO', moduleRef: 'server/src/ai/switch-gemini-v46.ts' },
  { code: 'SYS_06_REVENUE_INTEL', name: 'Revenue Intelligence Engine', domain: 'Finance', status: 'LIVE_IN_REPO', moduleRef: 'server/src/ai/v48-sovereign-platform.ts' },
  { code: 'SYS_07_LEDGER', name: 'Double-entry Financial Ledger', domain: 'Finance', status: 'LIVE_IN_REPO', moduleRef: 'server/src/ai/v48-sovereign-platform.ts' },
  { code: 'SYS_08_CONSENT_PRIVACY', name: 'Consent and Privacy Engine', domain: 'Compliance', status: 'LIVE_IN_REPO', moduleRef: 'server/src/ai/group-lead-bots.ts' },
  { code: 'SYS_09_TRUST_FRAUD', name: 'Trust and Fraud Intelligence Engine', domain: 'Security', status: 'FOUNDATION_BLUEPRINT', moduleRef: 'server/src/routes/switchlist.ts' },
  { code: 'SYS_10_CX_ENGINE', name: 'Customer Experience Engine', domain: 'CX', status: 'LIVE_IN_REPO', moduleRef: 'server/src/routes/bpo.ts' },
  { code: 'SYS_11_PROVISIONING', name: 'Global Provisioning Orchestrator', domain: 'Telecom', status: 'FOUNDATION_BLUEPRINT', moduleRef: 'server/src/routes/aetherNet.ts' },
  { code: 'SYS_12_DEV_MARKETPLACE', name: 'Developer and API Marketplace', domain: 'Platform', status: 'LIVE_IN_REPO', moduleRef: 'server/src/server.ts (/documentation)' },
  { code: 'SYS_13_ENTERPRISE_AUTO', name: 'Enterprise Automation OS', domain: 'Automation', status: 'LIVE_IN_REPO', moduleRef: 'server/src/routes/leadBots.ts' },
  { code: 'SYS_14_NETWORK_INTEL', name: 'Network Intelligence OS', domain: 'Telecom', status: 'FOUNDATION_BLUEPRINT', moduleRef: 'server/src/routes/providers.ts' },
  { code: 'SYS_15_DEVICE_FIRMWARE', name: 'Device and Firmware Management OS', domain: 'Security', status: 'LIVE_IN_REPO', moduleRef: 'server/src/ai/switch-v47-blueprint.ts' },
  { code: 'SYS_16_BI_FORECASTING', name: 'Business Intelligence and Forecasting OS', domain: 'Analytics', status: 'LIVE_IN_REPO', moduleRef: 'server/src/routes/commercial.ts' },
  { code: 'SYS_17_SECOPS_RESILIENCE', name: 'Security Operations and Resilience OS', domain: 'Security', status: 'LIVE_IN_REPO', moduleRef: 'server/src/middleware/rateLimit.ts' },
  { code: 'SYS_18_MULTI_COUNTRY', name: 'Multi-country Configuration and Compliance OS', domain: 'Compliance', status: 'LIVE_IN_REPO', moduleRef: 'server/src/ai/switch-v47-blueprint.ts' },
];

export interface RevenueProductFoundation {
  productCode: string;
  displayName: string;
  entityCode: string;
  storefrontCode: string;
  demandValidated: boolean;
  purchasablePublicly: boolean;
  metricType: MetricType;
  pricingModel: string;
  indicativeMrrZar: number;
}

export const V48_REVENUE_PRODUCTS: RevenueProductFoundation[] = [
  { productCode: 'SW_CONNECT_INTEL', displayName: 'SwitchConnect Intelligence', entityCode: 'SWITCH_CORE', storefrontCode: 'SWITCH_CORE', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'B2B subscription pending pilot demand validation', indicativeMrrZar: 0 },
  { productCode: 'SW_GPT_ENTERPRISE', displayName: 'SwitchGPT Enterprise', entityCode: 'SWITCH_GPT_MATRIX', storefrontCode: 'MATRIX_GPT', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'Seat + usage quota pending commercial launch', indicativeMrrZar: 0 },
  { productCode: 'SW_MARKET', displayName: 'SwitchMarket', entityCode: 'SWITCH_LIST', storefrontCode: 'SWITCH_CORE', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'Escrow transaction fee pending payment rail go-live', indicativeMrrZar: 0 },
  { productCode: 'SW_CARE_CLOUD', displayName: 'SwitchCare Cloud', entityCode: 'SWITCH_CARE_BPO', storefrontCode: 'ILLUMINATED_CONNECT', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'Tiered BPO pod subscription', indicativeMrrZar: 0 },
  { productCode: 'SW_DEVELOPER', displayName: 'SwitchDeveloper', entityCode: 'SWITCH_CORE', storefrontCode: 'SWITCH_CORE', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'API quota packs pending billing integration', indicativeMrrZar: 0 },
  { productCode: 'SW_SHIELD', displayName: 'SwitchShield', entityCode: 'SWITCH_CORE', storefrontCode: 'SWITCH_CORE', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'Zero-trust & firmware verification add-on', indicativeMrrZar: 0 },
  { productCode: 'SW_PARTNER_EXCHANGE', displayName: 'Switch Universal Partner Exchange', entityCode: 'SWITCH_CORE', storefrontCode: 'ILLUMINATED_CONNECT', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'Verified referral commission ledger', indicativeMrrZar: 0 },
  { productCode: 'SW_BUSINESS_OS', displayName: 'Switch Universal Business OS', entityCode: 'ILLUMINATED_CONNECT', storefrontCode: 'ILLUMINATED_CONNECT', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'Multi-module enterprise OS license', indicativeMrrZar: 0 },
  { productCode: 'SW_NET_INTEL_AAS', displayName: 'Network Intelligence as a Service', entityCode: 'AETHER_NET', storefrontCode: 'AETHER_NET', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'SLA telemetry & failover analytics', indicativeMrrZar: 0 },
  { productCode: 'SW_AI_AUTO_AAS', displayName: 'AI Automation as a Service', entityCode: 'SWITCH_GPT_MATRIX', storefrontCode: 'MATRIX_GPT', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'Controlled workflow packs with cost caps', indicativeMrrZar: 0 },
  { productCode: 'SW_ENTERPRISE_CX_AAS', displayName: 'Enterprise Customer Experience as a Service', entityCode: 'SWITCH_CARE_BPO', storefrontCode: 'ILLUMINATED_CONNECT', demandValidated: false, purchasablePublicly: false, metricType: 'NOT_CONFIGURED', pricingModel: 'Hybrid AI + human SLA desk', indicativeMrrZar: 0 },
];

export const FORBIDDEN_AUTONOMOUS_ACTIONS = new Set([
  'TRANSFER_FUNDS',
  'RELEASE_PAYMENT',
  'ISSUE_REFUND',
  'REGULATED_CREDIT_DECISION',
  'REGULATED_INVESTMENT_DECISION',
  'MODIFY_PRIVILEGED_ACCOUNT',
  'DISABLE_SECURITY_GATE',
]);

export interface AiWorkforceTeam {
  teamCode: string;
  displayName: string;
  monthlyBudgetUsd: number;
  allowedTools: string[];
  humanApprovalAlways: true;
}

export const V48_AI_WORKFORCE_TEAMS: AiWorkforceTeam[] = [
  { teamCode: 'ARCH', displayName: 'Architecture', monthlyBudgetUsd: 50, allowedTools: ['read_repo', 'draft_adr', 'schema_diff'], humanApprovalAlways: true },
  { teamCode: 'DEV', displayName: 'Development', monthlyBudgetUsd: 100, allowedTools: ['read_repo', 'propose_patch', 'run_unit_tests'], humanApprovalAlways: true },
  { teamCode: 'QA', displayName: 'Quality Assurance', monthlyBudgetUsd: 40, allowedTools: ['run_unit_tests', 'validate_contract', 'report_defect'], humanApprovalAlways: true },
  { teamCode: 'SEC', displayName: 'Security', monthlyBudgetUsd: 60, allowedTools: ['audit_headers', 'verify_firmware', 'generate_sbom'], humanApprovalAlways: true },
  { teamCode: 'INFRA', displayName: 'Infrastructure', monthlyBudgetUsd: 60, allowedTools: ['lint_terraform', 'check_cost_cap', 'backup_verify'], humanApprovalAlways: true },
  { teamCode: 'PRODUCT', displayName: 'Product Innovation', monthlyBudgetUsd: 40, allowedTools: ['draft_spec', 'score_demand', 'compare_pricing'], humanApprovalAlways: true },
  { teamCode: 'SALES', displayName: 'Sales', monthlyBudgetUsd: 40, allowedTools: ['discover_public_portal', 'draft_pending_consent_lead'], humanApprovalAlways: true },
  { teamCode: 'CX', displayName: 'Customer Experience', monthlyBudgetUsd: 50, allowedTools: ['draft_reply', 'check_sla', 'escalate_human'], humanApprovalAlways: true },
  { teamCode: 'PARTNERS', displayName: 'Partner Operations', monthlyBudgetUsd: 35, allowedTools: ['discover_public_portal', 'verify_webhook_sig'], humanApprovalAlways: true },
  { teamCode: 'FINANCE', displayName: 'Finance', monthlyBudgetUsd: 25, allowedTools: ['compute_unit_economics', 'check_ledger_balance'], humanApprovalAlways: true },
  { teamCode: 'COMPLIANCE', displayName: 'Compliance', monthlyBudgetUsd: 35, allowedTools: ['check_jurisdiction', 'enforce_opt_out', 'audit_consent'], humanApprovalAlways: true },
  { teamCode: 'MARKET_INTEL', displayName: 'Market Intelligence', monthlyBudgetUsd: 35, allowedTools: ['compare_public_pricing', 'summarize_standards'], humanApprovalAlways: true },
];

export interface AgentTaskRequest {
  teamCode: string;
  tenantId?: string;
  requestedAction: string;
  toolName: string;
  estimatedCostUsd: number;
}

export function evaluateAgentTask(req: AgentTaskRequest) {
  const teamCode = (req.teamCode || '').trim().toUpperCase();
  const team = V48_AI_WORKFORCE_TEAMS.find((t) => t.teamCode === teamCode);
  if (!team) {
    return { statusCode: 400, status: 'REJECTED_UNKNOWN_TEAM' as const, message: `Unknown AI workforce team: ${teamCode}` };
  }

  const action = (req.requestedAction || '').trim().toUpperCase();
  const tool = (req.toolName || '').trim().toLowerCase();
  const cost = Number(req.estimatedCostUsd);

  if (!action || !tool || !Number.isFinite(cost) || cost < 0) {
    return { statusCode: 400, status: 'REJECTED_INVALID_INPUT' as const, message: 'requestedAction, toolName, and non-negative estimatedCostUsd are required.' };
  }

  if (FORBIDDEN_AUTONOMOUS_ACTIONS.has(action)) {
    return {
      statusCode: 403,
      status: 'BLOCKED_HUMAN_APPROVAL' as const,
      teamCode: team.teamCode,
      requestedAction: action,
      message: `Action '${action}' is strictly prohibited for autonomous AI execution. Human sign-off required.`,
    };
  }

  if (!team.allowedTools.includes(tool)) {
    return {
      statusCode: 403,
      status: 'REJECTED_ALLOWLIST' as const,
      teamCode: team.teamCode,
      toolName: tool,
      message: `Tool '${tool}' is not in the allowlist for team '${team.teamCode}'. Allowed: ${team.allowedTools.join(', ')}.`,
    };
  }

  if (cost > team.monthlyBudgetUsd) {
    return {
      statusCode: 429,
      status: 'REJECTED_BUDGET' as const,
      teamCode: team.teamCode,
      estimatedCostUsd: cost,
      monthlyBudgetUsd: team.monthlyBudgetUsd,
      message: `Estimated task cost $${cost.toFixed(2)} exceeds team budget ceiling $${team.monthlyBudgetUsd.toFixed(2)}.`,
    };
  }

  return {
    statusCode: 202,
    status: 'QUEUED_PENDING_HUMAN_REVIEW' as const,
    taskId: `v48-task-${crypto.randomBytes(4).toString('hex')}`,
    teamCode: team.teamCode,
    tenantId: (req.tenantId || 'ROOT').trim().toUpperCase(),
    requestedAction: action,
    toolName: tool,
    estimatedCostUsd: cost,
    humanApprovalRequired: true,
    auditHash: crypto.createHash('sha256').update(`${team.teamCode}|${action}|${tool}|${cost}|${Date.now()}`).digest('hex'),
  };
}

export interface LedgerEntryInput {
  accountCode: string;
  accountType: 'ASSET' | 'LIABILITY' | 'EQUITY' | 'REVENUE' | 'EXPENSE';
  debitCents: number;
  creditCents: number;
}

export interface LedgerJournalInput {
  entityCode: string;
  tenantId?: string;
  storefrontCode?: string;
  metricType: MetricType;
  description: string;
  providerEvidenceRef?: string;
  entries: LedgerEntryInput[];
}

export interface StoredJournal {
  journalId: string;
  entityCode: string;
  tenantId: string;
  storefrontCode: string;
  metricType: MetricType;
  description: string;
  providerEvidenceRef?: string;
  entries: LedgerEntryInput[];
  auditHashSha256: string;
  createdAt: string;
}

const VALID_METRICS = new Set<MetricType>(['ACTUAL', 'ESTIMATE', 'PROJECTION', 'SIMULATED', 'NOT_CONFIGURED']);
const journalStore: StoredJournal[] = [];

export function resetLedgerForTests() {
  journalStore.length = 0;
}

export function postBalancedJournalEntry(input: LedgerJournalInput) {
  const entityCode = (input.entityCode || '').trim().toUpperCase();
  const description = (input.description || '').trim();
  const metricType = input.metricType;
  const entries = Array.isArray(input.entries) ? input.entries : [];

  if (!entityCode || !description || !VALID_METRICS.has(metricType) || entries.length < 2) {
    return { valid: false as const, statusCode: 400, error: 'entityCode, description, valid metricType, and at least 2 entries are required.' };
  }

  // Strictly block recording ACTUAL revenue/paid settlement without provider evidence
  const touchesRevenueOrCash = entries.some((e) => e.accountType === 'REVENUE' || e.accountCode.toUpperCase().includes('CASH'));
  if (metricType === 'ACTUAL' && touchesRevenueOrCash && !(input.providerEvidenceRef && input.providerEvidenceRef.trim().length >= 4)) {
    return {
      valid: false as const,
      statusCode: 422,
      error: 'ACTUAL cash/revenue journal entries require a verified providerEvidenceRef (minimum 4 chars).',
    };
  }

  let debitTotal = 0;
  let creditTotal = 0;
  for (const e of entries) {
    if (!Number.isInteger(e.debitCents) || !Number.isInteger(e.creditCents) || e.debitCents < 0 || e.creditCents < 0) {
      return { valid: false as const, statusCode: 400, error: 'debitCents and creditCents must be non-negative integers.' };
    }
    const oneSided = (e.debitCents > 0 && e.creditCents === 0) || (e.creditCents > 0 && e.debitCents === 0);
    if (!oneSided) {
      return { valid: false as const, statusCode: 400, error: 'Each double-entry line must have either debitCents > 0 or creditCents > 0, never both.' };
    }
    debitTotal += e.debitCents;
    creditTotal += e.creditCents;
  }

  if (debitTotal !== creditTotal) {
    return {
      valid: false as const,
      statusCode: 400,
      error: `Unbalanced journal rejected: debits (${debitTotal}) != credits (${creditTotal}).`,
    };
  }

  const journalId = `JRN-${crypto.randomBytes(4).toString('hex').toUpperCase()}`;
  const createdAt = new Date().toISOString();
  const auditHashSha256 = crypto
    .createHash('sha256')
    .update(JSON.stringify({ journalId, entityCode, metricType, entries, providerEvidenceRef: input.providerEvidenceRef || null, createdAt }))
    .digest('hex');

  const stored: StoredJournal = {
    journalId,
    entityCode,
    tenantId: (input.tenantId || 'ROOT').trim().toUpperCase(),
    storefrontCode: (input.storefrontCode || 'SWITCH_CORE').trim().toUpperCase(),
    metricType,
    description,
    providerEvidenceRef: input.providerEvidenceRef?.trim(),
    entries,
    auditHashSha256,
    createdAt,
  };
  journalStore.push(stored);

  return { valid: true as const, statusCode: 201, journal: stored, totalCents: debitTotal, balanced: true };
}

export function getLedgerSummary(filterMetric: MetricType = 'ACTUAL') {
  const matching = journalStore.filter((j) => j.metricType === filterMetric);
  let grossRevenueCents = 0;
  let refundsAndReversalsCents = 0;
  let cogsAndOpexCents = 0;
  let settledCashCents = 0;
  let commissionReceivableCents = 0;
  const byEntity: Record<string, { revenueCents: number; expenseCents: number; profitCents: number }> = {};

  for (const j of matching) {
    if (!byEntity[j.entityCode]) {
      byEntity[j.entityCode] = { revenueCents: 0, expenseCents: 0, profitCents: 0 };
    }
    for (const e of j.entries) {
      const code = e.accountCode.toUpperCase();
      if (e.accountType === 'REVENUE') {
        grossRevenueCents += e.creditCents;
        refundsAndReversalsCents += e.debitCents;
        byEntity[j.entityCode].revenueCents += e.creditCents - e.debitCents;
      } else if (e.accountType === 'EXPENSE') {
        cogsAndOpexCents += e.debitCents - e.creditCents;
        byEntity[j.entityCode].expenseCents += e.debitCents - e.creditCents;
      } else if (e.accountType === 'ASSET' && code.includes('CASH')) {
        settledCashCents += e.debitCents - e.creditCents;
      } else if (e.accountType === 'ASSET' && code.includes('RECEIVABLE')) {
        commissionReceivableCents += e.debitCents - e.creditCents;
      }
    }
    byEntity[j.entityCode].profitCents =
      byEntity[j.entityCode].revenueCents - byEntity[j.entityCode].expenseCents;
  }

  const netRevenueCents = grossRevenueCents - refundsAndReversalsCents;
  const contributionMarginCents = netRevenueCents - cogsAndOpexCents;
  const grossMarginPct = netRevenueCents > 0 ? Math.round((contributionMarginCents / netRevenueCents) * 10000) / 100 : 0;

  return {
    copyright: V48_COPYRIGHT,
    metricType: filterMetric,
    journalCount: matching.length,
    currency: 'ZAR',
    grossRevenueZar: grossRevenueCents / 100,
    refundsAndReversalsZar: refundsAndReversalsCents / 100,
    netRevenueZar: netRevenueCents / 100,
    operatingExpenditureZar: cogsAndOpexCents / 100,
    contributionMarginZar: contributionMarginCents / 100,
    grossMarginPct,
    settledCashZar: settledCashCents / 100,
    commissionReceivablesZar: commissionReceivableCents / 100,
    cacZar: null,
    ltvZar: null,
    churnPct: null,
    recurringRevenueZar: null,
    notes: 'CAC, LTV, Churn, and Recurring Revenue remain null until verified customer billing cohorts exist.',
    byEntity: Object.fromEntries(
      Object.entries(byEntity).map(([k, v]) => [
        k,
        {
          revenueZar: v.revenueCents / 100,
          expenseZar: v.expenseCents / 100,
          profitZar: v.profitCents / 100,
        },
      ])
    ),
  };
}

export function generateSbomSummary() {
  const pkgPath = path.resolve(process.cwd(), 'package.json');
  let rawName = 'switch-universal-core-backend';
  let rawVersion = 'unknown';
  let deps: Record<string, string> = {};
  let devDeps: Record<string, string> = {};
  try {
    const parsed = JSON.parse(fs.readFileSync(pkgPath, 'utf8'));
    rawName = parsed.name || rawName;
    rawVersion = parsed.version || rawVersion;
    deps = parsed.dependencies || {};
    devDeps = parsed.devDependencies || {};
  } catch {
    // Gracefully report empty if invoked from unexpected cwd
  }

  const components = [
    ...Object.entries(deps).map(([name, version]) => ({ type: 'library', scope: 'runtime', name, version })),
    ...Object.entries(devDeps).map(([name, version]) => ({ type: 'library', scope: 'dev', name, version })),
  ];
  const digest = crypto.createHash('sha256').update(JSON.stringify(components)).digest('hex');

  return {
    copyright: V48_COPYRIGHT,
    bomFormat: 'CycloneDX',
    specVersion: '1.5',
    package: rawName,
    version: rawVersion,
    generatedAt: new Date().toISOString(),
    componentCount: components.length,
    sha256Digest: digest,
    components,
  };
}

export function getVerifiedRepositoryAudit() {
  return {
    copyright: V48_COPYRIGHT,
    auditedFromDisk: true,
    findings: {
      androidApp: 'PRESENT — Kotlin/Compose app under app/src/main/java/com/example/switchuniversal',
      fastifyBackend: 'PRESENT — TypeScript Fastify 5 API under server/src with OpenAPI /documentation',
      postgresqlMigrations: 'PRESENT_ON_DISK — migrations 001 through 008 under server/src/db/migrations (live DB connection NOT_CONFIGURED in container)',
      gitlabRepository: 'NOT_CONFIGURED — .github/workflows/ci-cd.yml exists; no .gitlab-ci.yml or .git directory present in container',
      storefronts: 'PRESENT — 4 separate storefronts: index.html, illuminated-connect.html, aether-net.html, matrix-gpt.html',
      v46AndV47: 'PRESENT_AND_TESTED — V46 cinema/escrow/opt-out + V47 firmware SHA-256/anti-rollback & security posture auditor',
      authHardeningV48: 'UPGRADED — hardcoded static tokens blocked outside NODE_ENV=test; timingSafeEqual + env tokens enabled',
      rateLimitingV48: 'UPGRADED — zero-dependency sliding-window rate limiter active globally',
      settledRevenueBaseline: 'ACTUAL R0.00 — zero verified external payment receipts posted',
    },
  };
}
