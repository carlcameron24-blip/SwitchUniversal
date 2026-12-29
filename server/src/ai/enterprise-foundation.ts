/**
 * SWITCH UNIVERSAL GROUP — ENTERPRISE FOUNDATION ENGINE
 * Covers Parts 4, 5, 7, 8, 10, 11, 16:
 *  - Organisations & 9 Independent Subsidiaries (truthful readiness matrix)
 *  - 10 Enterprise RBAC Roles & Permissions Matrix
 *  - Subsidiary-Scoped Universal AI Knowledge RAG Engine (citations + access rules)
 *  - Media Intelligence Asset Catalogue (real 5:21 HD vivid showcase + 2:13 HD brand film, hypnotic UK female voice)
 *  - Automation & Autopilot Registry (kill switches + DRY_RUN_ONLY default)
 *  - International Platform Settings (ZA, US, GB, AU, CA focus; 195+/45 roadmap)
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import crypto from 'node:crypto';
import { V60_BASELINE_REVENUE, V60_COPYRIGHT, V60_FUNDING_TARGET, V60_TAGLINE } from './v60-master-engine.js';
import { computeLocalMrlVector, cosineSimilarity, searchVideoMoments } from './edge-gallery-hub.js';
import type { EnterpriseRole } from './universal-actions.js';
import type { GroupSubsidiaryCode } from '../types/index.js';

export const ENTERPRISE_ROLES: ReadonlyArray<{
  roleCode: EnterpriseRole;
  description: string;
  permissions: string[];
  subsidiaryScoped: boolean;
}> = [
  { roleCode: 'GROUP_SUPER_ADMIN', description: 'Full group governance and emergency approval override', permissions: ['*'], subsidiaryScoped: false },
  { roleCode: 'GROUP_ADMIN', description: 'Group administration without audit log deletion', permissions: ['group:read', 'group:write', 'subsidiaries:read', 'users:manage', 'audit:read', 'actions:approve'], subsidiaryScoped: false },
  { roleCode: 'SUBSIDIARY_ADMIN', description: 'Scoped strictly to assigned subsidiary', permissions: ['subsidiary:read', 'subsidiary:write', 'knowledge:read', 'actions:execute', 'actions:approve'], subsidiaryScoped: true },
  { roleCode: 'OPERATIONS_MANAGER', description: 'Network, BPO, incident and automation operations', permissions: ['ops:read', 'ops:write', 'network:read', 'automation:toggle', 'knowledge:read', 'actions:execute'], subsidiaryScoped: true },
  { roleCode: 'FINANCE_MANAGER', description: 'Invoices, reconciliation and DRY_RUN_ONLY payout staging', permissions: ['finance:read', 'invoices:write', 'reconciliation:stage', 'knowledge:read', 'reports:read'], subsidiaryScoped: false },
  { roleCode: 'SUPPORT_AGENT', description: 'Customer ticket handling and consented interactions', permissions: ['tickets:read', 'tickets:write', 'knowledge:read', 'crm:read'], subsidiaryScoped: true },
  { roleCode: 'PARTNER_ADMIN', description: 'Own partner referrals, agreements and statements', permissions: ['partner:own:read', 'referrals:own:read', 'statements:own:read'], subsidiaryScoped: true },
  { roleCode: 'PROVIDER_USER', description: 'Own provider profile, catalogue and verified leads', permissions: ['provider:own:read', 'offers:own:write', 'leads:own:read'], subsidiaryScoped: true },
  { roleCode: 'CUSTOMER', description: 'Own account, consents, orders and support tickets', permissions: ['account:own:read', 'consents:own:write', 'tickets:own:write', 'media:search'], subsidiaryScoped: false },
  { roleCode: 'READ_ONLY_AUDITOR', description: 'Read-only access to reports and audit logs', permissions: ['audit:read', 'reports:read', 'group:read', 'knowledge:read'], subsidiaryScoped: false },
];

export const SUBSIDIARY_DIRECTORY: ReadonlyArray<{
  subsidiaryCode: GroupSubsidiaryCode;
  displayName: string;
  storefrontPath: string;
  storefrontIsolated: true;
  implemented: boolean;
  tested: boolean;
  connected: boolean;
  configured: boolean;
  deployed: boolean;
  commercialStatus: 'CONCEPTUAL' | 'DEVELOPMENT' | 'TESTED_INTERNAL' | 'PILOT_GATED' | 'LIVE_VERIFIED';
  nonCustodial: true;
  outstandingDependencies: string[];
}> = [
  { subsidiaryCode: 'SWITCH_CORE', displayName: 'Switch Universal Core', storefrontPath: '/index.html', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'TESTED_INTERNAL', nonCustodial: true, outstandingDependencies: ['PostgreSQL 17 RDS', 'Signed ISP/FNO contracts', 'Live coverage APIs'] },
  { subsidiaryCode: 'SWITCH_CARE_BPO', displayName: 'Switch Care BPO', storefrontPath: '/crm-global-leads.html', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'TESTED_INTERNAL', nonCustodial: true, outstandingDependencies: ['SIP trunk credentials (TELEPHONY_SIP_*)', 'TURN server'] },
  { subsidiaryCode: 'SWITCH_GPT', displayName: 'Switch GPT / Matrix GPT', storefrontPath: '/matrix-gpt.html', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'TESTED_INTERNAL', nonCustodial: true, outstandingDependencies: ['Server-side GEMINI_API_KEY', 'pgvector on RDS'] },
  { subsidiaryCode: 'SWITCH_LIST', displayName: 'SwitchList Universal', storefrontPath: '/index.html#marketplace', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'TESTED_INTERNAL', nonCustodial: true, outstandingDependencies: ['Authorised payment aggregator keys', 'KYB provider'] },
  { subsidiaryCode: 'SWITCH_WEALTH', displayName: 'SwitchWealth Universal', storefrontPath: '/funding.html', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'DEVELOPMENT', nonCustodial: true, outstandingDependencies: ['Legal review', 'Signed authorised FSP agreements'] },
  { subsidiaryCode: 'SWITCH_VOYAGE_INSURE', displayName: 'SwitchVoyage & Insure Universal', storefrontPath: '/worldwide-isp.html', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'DEVELOPMENT', nonCustodial: true, outstandingDependencies: ['Travel GDS APIs', 'Authorised insurer broker integration'] },
  { subsidiaryCode: 'SWITCH_RESEARCH', displayName: 'Switch Research Universal', storefrontPath: '/edge-gallery.html', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'TESTED_INTERNAL', nonCustodial: true, outstandingDependencies: ['Encrypted S3 bucket for IP artefacts'] },
  { subsidiaryCode: 'AETHER_NET_SUPER', displayName: 'AETHER-NeT SUPER', storefrontPath: '/aether-net.html', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'TESTED_INTERNAL', nonCustodial: true, outstandingDependencies: ['Live carrier telemetry', 'GSMA SGP.22 RSP credentials', 'STS aggregator'] },
  { subsidiaryCode: 'ILLUMINATED_CONNECT', displayName: 'Illuminated Connect', storefrontPath: '/illuminated-connect.html', storefrontIsolated: true, implemented: true, tested: true, connected: false, configured: false, deployed: false, commercialStatus: 'CONCEPTUAL', nonCustodial: true, outstandingDependencies: ['ODM hardware certification', 'ICASA/FCC/Ofcom/ETSI type approval'] },
];

export interface KnowledgeRecord {
  id: string;
  subsidiaryCode: GroupSubsidiaryCode;
  title: string;
  sourceType: 'PROCEDURE' | 'MANUAL' | 'PROVIDER_DOC' | 'MEDIA_METADATA';
  classification: 'PUBLIC' | 'INTERNAL' | 'CONFIDENTIAL' | 'RESTRICTED_IP';
  allowedRoles: EnterpriseRole[];
  excerpt: string;
  citationRef: string;
}

const KNOWLEDGE_CORPUS: readonly KnowledgeRecord[] = [
  {
    id: 'KB-001',
    subsidiaryCode: 'SWITCH_CORE',
    title: 'Provider Lifecycle Verification Policy',
    sourceType: 'PROCEDURE',
    classification: 'PUBLIC',
    allowedRoles: ENTERPRISE_ROLES.map((r) => r.roleCode),
    excerpt: 'Providers move strictly through PROSPECT, CONTACTED, ONBOARDING, CONTRACTED, INTEGRATION_PENDING, LIVE_VERIFIED, or SUSPENDED. No provider may be presented as live without verified evidence.',
    citationRef: 'docs/ARCHITECTURE.md#provider-lifecycle',
  },
  {
    id: 'KB-002',
    subsidiaryCode: 'SWITCH_CORE',
    title: 'Non-Custodial HTTP 402 Payment Gate',
    sourceType: 'PROCEDURE',
    classification: 'INTERNAL',
    allowedRoles: ['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER', 'FINANCE_MANAGER', 'READ_ONLY_AUDITOR'],
    excerpt: 'Actual settled revenue remains ACTUAL R0.00 until reconciled settlement records and supporting evidence exist. Customer funds are never held in custody.',
    citationRef: 'docs/SECURITY_BASELINE.md#non-custodial',
  },
  {
    id: 'KB-003',
    subsidiaryCode: 'SWITCH_RESEARCH',
    title: 'Confidential LiFi Optical Bench Protocol',
    sourceType: 'MANUAL',
    classification: 'RESTRICTED_IP',
    allowedRoles: ['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'READ_ONLY_AUDITOR'],
    excerpt: 'Internal laboratory test bench methodology for optical wireless links. IEEE 802.11bb compliance and commercial hardware availability require independent verification.',
    citationRef: 'research/internal/lifi-bench-v1',
  },
  {
    id: 'KB-004',
    subsidiaryCode: 'SWITCH_CARE_BPO',
    title: 'Call Consent & 7-Word Opt-Out Standard',
    sourceType: 'PROCEDURE',
    classification: 'PUBLIC',
    allowedRoles: ENTERPRISE_ROLES.map((r) => r.roleCode),
    excerpt: 'No secret call recording is permitted. Automated outreach immediately suppresses on: stop, unsubscribe, opt out, opt-out, pare, arreter, stopp.',
    citationRef: 'docs/SECURITY_BASELINE.md#opt-out',
  },
  {
    id: 'KB-005',
    subsidiaryCode: 'SWITCH_WEALTH',
    title: 'Authorised FSP Referral Compliance Guide',
    sourceType: 'PROCEDURE',
    classification: 'INTERNAL',
    allowedRoles: ['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'FINANCE_MANAGER', 'SUPPORT_AGENT', 'READ_ONLY_AUDITOR'],
    excerpt: 'SwitchWealth operates strictly as a financial education and consent-gated referral directory. No deposit-taking, guaranteed investment returns, or unlicensed advice.',
    citationRef: 'docs/PROJECT_INVENTORY.md#switch-wealth',
  },
  {
    id: 'KB-006',
    subsidiaryCode: 'AETHER_NET_SUPER',
    title: 'Telemetry Separation Standard',
    sourceType: 'MANUAL',
    classification: 'INTERNAL',
    allowedRoles: ['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER', 'PROVIDER_USER', 'READ_ONLY_AUDITOR'],
    excerpt: 'Actual network telemetry, simulated test data, and forecast performance must always remain labelled separately. Simulations are never live monitoring.',
    citationRef: 'docs/INTEGRATION_REGISTER.md#aether-net',
  },
  {
    id: 'KB-007',
    subsidiaryCode: 'SWITCH_GPT',
    title: 'Edge Model Honesty & Biomed Safety Policy',
    sourceType: 'PROCEDURE',
    classification: 'PUBLIC',
    allowedRoles: ENTERPRISE_ROLES.map((r) => r.roleCode),
    excerpt: 'Local .litertlm weights are WEIGHTS_NOT_BUNDLED. EmbeddingGemma-Biomed 270M enforces NOT_FOR_CLINICAL_DIAGNOSIS and supports non-clinical RAG metadata only.',
    citationRef: 'docs/INTEGRATION_REGISTER.md#edge-ai',
  },
];

export function searchEnterpriseKnowledge(input: {
  query: string;
  roleCode: EnterpriseRole;
  subsidiaryCode?: GroupSubsidiaryCode;
  dim?: number;
}) {
  const q = String(input.query || '').trim();
  const dim = input.dim === 128 || input.dim === 256 || input.dim === 512 || input.dim === 768 ? input.dim : 256;
  const permitted = KNOWLEDGE_CORPUS.filter((doc) => {
    const roleAllowed = doc.allowedRoles.includes(input.roleCode);
    const subAllowed =
      !input.subsidiaryCode ||
      input.roleCode === 'GROUP_SUPER_ADMIN' ||
      input.roleCode === 'GROUP_ADMIN' ||
      input.roleCode === 'READ_ONLY_AUDITOR' ||
      doc.classification === 'PUBLIC' ||
      doc.subsidiaryCode === input.subsidiaryCode;
    return roleAllowed && subAllowed;
  });

  const qVec = computeLocalMrlVector(q, dim);
  const scored = permitted
    .map((doc) => {
      const hay = `${doc.title} ${doc.excerpt} ${doc.subsidiaryCode}`;
      const sim = q ? cosineSimilarity(qVec, computeLocalMrlVector(hay, dim)) : 1;
      const boost = q && hay.toLowerCase().includes(q.toLowerCase()) ? 0.35 : 0;
      return { ...doc, similarity: Math.min(1, Math.round((sim + boost) * 10000) / 10000) };
    })
    .sort((a, b) => b.similarity - a.similarity);

  return {
    copyright: V60_COPYRIGHT,
    engineMode: 'LEXICAL_FALLBACK_NO_WEIGHTS' as const,
    weightsStatus: 'WEIGHTS_NOT_BUNDLED' as const,
    mrlDimension: dim,
    roleScoped: input.roleCode,
    subsidiaryScope: input.subsidiaryCode || 'ALL_PERMITTED',
    queryHashSha256: crypto.createHash('sha256').update(q).digest('hex'),
    totalPermittedDocs: permitted.length,
    totalBlockedByRbac: KNOWLEDGE_CORPUS.length - permitted.length,
    results: scored,
  };
}

export interface AutomationTaskRecord {
  taskCode: string;
  subsidiaryCode: GroupSubsidiaryCode;
  ownerTeam: string;
  triggerSpec: string;
  approvalPolicy: 'HUMAN_REQUIRED' | 'AUTO_READ_ONLY';
  executionMode: 'DRY_RUN_ONLY' | 'LIVE_AUTHORIZED';
  maxRetries: number;
  timeoutSeconds: number;
  killSwitchEnabled: boolean;
}

const automationTasks: AutomationTaskRecord[] = [
  { taskCode: 'AUTO-CRM-CONSENT-CHECK', subsidiaryCode: 'SWITCH_CORE', ownerTeam: 'Compliance Ops', triggerSpec: 'ON_LEAD_DRAFT', approvalPolicy: 'HUMAN_REQUIRED', executionMode: 'DRY_RUN_ONLY', maxRetries: 3, timeoutSeconds: 30, killSwitchEnabled: false },
  { taskCode: 'AUTO-REVENUE-DAILY-SUMMARY', subsidiaryCode: 'SWITCH_CORE', ownerTeam: 'Finance Ops', triggerSpec: 'CRON 0 6 * * *', approvalPolicy: 'AUTO_READ_ONLY', executionMode: 'DRY_RUN_ONLY', maxRetries: 2, timeoutSeconds: 60, killSwitchEnabled: false },
  { taskCode: 'AUTO-PARTNER-FOLLOWUP', subsidiaryCode: 'SWITCH_CARE_BPO', ownerTeam: 'Partner Success', triggerSpec: 'CRON 0 9 * * 1-5', approvalPolicy: 'HUMAN_REQUIRED', executionMode: 'DRY_RUN_ONLY', maxRetries: 3, timeoutSeconds: 45, killSwitchEnabled: false },
  { taskCode: 'AUTO-NET-ALERT-TRIAGE', subsidiaryCode: 'AETHER_NET_SUPER', ownerTeam: 'NOC Ops', triggerSpec: 'ON_INCIDENT_HIGH', approvalPolicy: 'HUMAN_REQUIRED', executionMode: 'DRY_RUN_ONLY', maxRetries: 5, timeoutSeconds: 20, killSwitchEnabled: false },
  { taskCode: 'AUTO-MEDIA-TRANSCRIPT-INDEX', subsidiaryCode: 'SWITCH_RESEARCH', ownerTeam: 'Media Intelligence', triggerSpec: 'ON_MEDIA_UPLOAD', approvalPolicy: 'HUMAN_REQUIRED', executionMode: 'DRY_RUN_ONLY', maxRetries: 3, timeoutSeconds: 300, killSwitchEnabled: false },
];

export function listAutomationTasks() {
  return automationTasks;
}

export function toggleAutomationKillSwitch(taskCode: string, enabled: boolean, actorRole: EnterpriseRole) {
  if (!['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'OPERATIONS_MANAGER', 'SUBSIDIARY_ADMIN'].includes(actorRole)) {
    return { ok: false as const, statusCode: 403 as const, error: `Role ${actorRole} cannot modify automation kill switches.` };
  }
  const task = automationTasks.find((t) => t.taskCode === taskCode);
  if (!task) return { ok: false as const, statusCode: 404 as const, error: `Unknown taskCode ${taskCode}.` };
  task.killSwitchEnabled = Boolean(enabled);
  return { ok: true as const, task };
}

export const MEDIA_ASSETS = [
  {
    assetCode: 'MEDIA-SHOWCASE-401S',
    title: 'Official Switch Universal Group Global Showcase Film (Maximum v7 • 29 Ch • 5:45 HD)',
    storageUri: '/switch_universal_showcase_film.mp4',
    androidRawRes: 'res/raw/switch_universal_showcase_film.mp4',
    mimeType: 'video/mp4',
    durationSec: 401.50,
    resolution: '1280x720',
    audioProfile: 'AAC 44.1 kHz Stereo • en-GB-SoniaNeural (British female) + harmonic stereo pad • EBU R128 • -19.6 dB mean / -1.6 dB peak',
    sizeWebMb: 47.7,
    sizeAndroidMb: 17.3,
    chaptersIndexed: 38,
    rightsHolder: V60_COPYRIGHT,
    retentionPolicy: 'RETAIN_ACTIVE_BRAND_ARCHIVE',
    pipelineStatus: 'INDEXED_LOCAL',
  },
  {
    assetCode: 'MEDIA-BRAND-134S',
    title: 'Switch Universal Group Whole Brand Film (Maximum v5 • UK Female Voice • 2:14 HD)',
    storageUri: '/switch_universal_group_film.mp4',
    androidRawRes: 'res/raw/switch_universal_group_film.mp4',
    mimeType: 'video/mp4',
    durationSec: 134.03,
    resolution: '1280x720',
    audioProfile: 'AAC 44.1 kHz Stereo • en-GB-SoniaNeural (British female) + harmonic stereo pad • EBU R128 • -19.9 dB mean / -3.2 dB peak',
    sizeWebMb: 19.2,
    sizeAndroidMb: 6.7,
    chaptersIndexed: 16,
    rightsHolder: V60_COPYRIGHT,
    retentionPolicy: 'RETAIN_ACTIVE_BRAND_ARCHIVE',
    pipelineStatus: 'INDEXED_LOCAL',
  },
] as const;

export function getMediaMomentsOverview(query?: string, dim?: number) {
  return {
    copyright: V60_COPYRIGHT,
    uploadPipelineStatus: 'FFMPEG_UPLOAD_PIPELINE_PENDING_STORAGE',
    assets: MEDIA_ASSETS,
    search: searchVideoMoments(query || '', dim || 256),
  };
}

export const INTERNATIONAL_PRIORITY_COUNTRIES = [
  { countryCode: 'ZA', name: 'South Africa', currency: 'ZAR', symbol: 'R', language: 'en-ZA / zu-ZA', timezone: 'Africa/Johannesburg', launchTier: 'PRIORITY_FOCUS', isCommerciallyLive: false, regulator: 'ICASA / POPIA' },
  { countryCode: 'US', name: 'United States', currency: 'USD', symbol: '$', language: 'en-US', timezone: 'America/New_York', launchTier: 'PRIORITY_FOCUS', isCommerciallyLive: false, regulator: 'FCC / TCPA / CCPA' },
  { countryCode: 'GB', name: 'United Kingdom', currency: 'GBP', symbol: '£', language: 'en-GB', timezone: 'Europe/London', launchTier: 'PRIORITY_FOCUS', isCommerciallyLive: false, regulator: 'Ofcom / UK GDPR / PECR' },
  { countryCode: 'AU', name: 'Australia', currency: 'AUD', symbol: 'A$', language: 'en-AU', timezone: 'Australia/Sydney', launchTier: 'PRIORITY_FOCUS', isCommerciallyLive: false, regulator: 'ACMA / APPs' },
  { countryCode: 'CA', name: 'Canada', currency: 'CAD', symbol: 'C$', language: 'en-CA / fr-CA', timezone: 'America/Toronto', launchTier: 'PRIORITY_FOCUS', isCommerciallyLive: false, regulator: 'ISED / PIPEDA' },
] as const;

export function getControlCentreSummary() {
  return {
    copyright: V60_COPYRIGHT,
    tagline: V60_TAGLINE,
    organisation: {
      orgCode: 'SWITCH_UNIVERSAL_GROUP',
      legalName: 'Switch Universal Connect Integrated (Pty) Ltd',
      plannedPrimaryRegion: 'af-south-1',
    },
    metricsGovernance: {
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      fundingTarget: V60_FUNDING_TARGET,
      classifications: ['ACTUAL', 'ESTIMATE', 'PROJECTION'],
      nonCustodial: true,
      financialAutomationDefault: 'DRY_RUN_ONLY',
    },
    counts: {
      subsidiaries: SUBSIDIARY_DIRECTORY.length,
      enterpriseRoles: ENTERPRISE_ROLES.length,
      universalActions: 17,
      knowledgeDocs: KNOWLEDGE_CORPUS.length,
      automationTasks: automationTasks.length,
      mediaAssets: MEDIA_ASSETS.length,
      priorityCountries: INTERNATIONAL_PRIORITY_COUNTRIES.length,
      roadmapCountriesTarget: 195,
      roadmapCurrenciesTarget: 45,
    },
    subsidiaries: SUBSIDIARY_DIRECTORY,
  };
}
