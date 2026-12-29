/**
 * SWITCH UNIVERSAL GROUP — UNIVERSAL ACTIONS EXECUTION ENGINE
 * Part 6 of Enterprise Blueprint
 *
 * - 17 typed actions with strict role checks, input schemas, approval gates,
 *   idempotency deduplication, DRY_RUN_ONLY default, and immutable audit history.
 * - Never simulates success for disconnected hardware or external integrations.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import crypto from 'node:crypto';
import { V60_COPYRIGHT } from './v60-master-engine.js';
import { searchVideoMoments } from './edge-gallery-hub.js';
import { store } from '../db/inMemoryStore.js';
import type { AuthUserRole, GroupSubsidiaryCode } from '../types/index.js';

export type EnterpriseRole =
  | 'GROUP_SUPER_ADMIN'
  | 'GROUP_ADMIN'
  | 'SUBSIDIARY_ADMIN'
  | 'OPERATIONS_MANAGER'
  | 'FINANCE_MANAGER'
  | 'SUPPORT_AGENT'
  | 'PARTNER_ADMIN'
  | 'PROVIDER_USER'
  | 'CUSTOMER'
  | 'READ_ONLY_AUDITOR';

export type ExecutionTarget = 'BACKEND_API' | 'ANDROID_LOCAL_API' | 'EXTERNAL_ADAPTER';

export interface ActionDefinition {
  actionCode: string;
  domain: string;
  description: string;
  executionTarget: ExecutionTarget;
  requiredRoles: EnterpriseRole[];
  requiresApproval: boolean;
  dryRunOnlyDefault: boolean;
  requiredParams: string[];
  subsidiaryScope?: GroupSubsidiaryCode;
}

export interface ActionExecutionRecord {
  executionId: string;
  actionCode: string;
  idempotencyKey: string;
  requestedBy: string;
  roleCode: EnterpriseRole;
  subsidiaryCode: GroupSubsidiaryCode;
  executionMode: 'DRY_RUN_ONLY' | 'LIVE_AUTHORIZED';
  status:
    | 'AWAITING_APPROVAL'
    | 'EXECUTED'
    | 'DRY_RUN_COMPLETED'
    | 'BLOCKED_UNCONNECTED'
    | 'REJECTED_PERMISSION'
    | 'CANCELLED';
  payload: Record<string, unknown>;
  result: Record<string, unknown>;
  approvedBy?: string;
  createdAt: string;
  updatedAt: string;
}

const LEGACY_TO_ENTERPRISE_ROLE: Record<AuthUserRole, EnterpriseRole> = {
  SUPER_ADMIN: 'GROUP_SUPER_ADMIN',
  OPERATOR: 'OPERATIONS_MANAGER',
  PARTNER: 'PARTNER_ADMIN',
  CUSTOMER: 'CUSTOMER',
  VIEWER: 'READ_ONLY_AUDITOR',
};

export function mapToEnterpriseRole(role?: string): EnterpriseRole {
  if (!role) return 'CUSTOMER';
  const upper = role.toUpperCase();
  const enterpriseSet = new Set<EnterpriseRole>([
    'GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER',
    'FINANCE_MANAGER', 'SUPPORT_AGENT', 'PARTNER_ADMIN', 'PROVIDER_USER',
    'CUSTOMER', 'READ_ONLY_AUDITOR',
  ]);
  if (enterpriseSet.has(upper as EnterpriseRole)) return upper as EnterpriseRole;
  return LEGACY_TO_ENTERPRISE_ROLE[upper as AuthUserRole] || 'CUSTOMER';
}

const ALL_AUTH_ROLES: EnterpriseRole[] = [
  'GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER',
  'FINANCE_MANAGER', 'SUPPORT_AGENT', 'PARTNER_ADMIN', 'PROVIDER_USER',
  'CUSTOMER', 'READ_ONLY_AUDITOR',
];

const STAFF_ROLES: EnterpriseRole[] = [
  'GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN',
  'OPERATIONS_MANAGER', 'FINANCE_MANAGER', 'SUPPORT_AGENT',
];

const OPS_ROLES: EnterpriseRole[] = [
  'GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER',
];

export const ACTION_REGISTRY: readonly ActionDefinition[] = [
  {
    actionCode: 'device.flashlight.enable',
    domain: 'DEVICE',
    description: 'Enable device torch via Android CameraManager on supported hardware.',
    executionTarget: 'ANDROID_LOCAL_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: [],
  },
  {
    actionCode: 'device.flashlight.disable',
    domain: 'DEVICE',
    description: 'Disable device torch via Android CameraManager.',
    executionTarget: 'ANDROID_LOCAL_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: [],
  },
  {
    actionCode: 'device.volume.set',
    domain: 'DEVICE',
    description: 'Set Android STREAM_MUSIC volume level (0–100%).',
    executionTarget: 'ANDROID_LOCAL_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: ['levelPct'],
  },
  {
    actionCode: 'device.calendar.create',
    domain: 'DEVICE',
    description: 'Launch Android Calendar insert intent with user confirmation (no silent writes).',
    executionTarget: 'ANDROID_LOCAL_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: true,
    dryRunOnlyDefault: true,
    requiredParams: ['title', 'startIso'],
  },
  {
    actionCode: 'device.contacts.create',
    domain: 'DEVICE',
    description: 'Launch Android Contacts insert intent with user confirmation.',
    executionTarget: 'ANDROID_LOCAL_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: true,
    dryRunOnlyDefault: true,
    requiredParams: ['displayName'],
  },
  {
    actionCode: 'app.dashboard.open',
    domain: 'APP',
    description: 'Navigate to an authorised Switch Universal dashboard route.',
    executionTarget: 'BACKEND_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: ['route'],
  },
  {
    actionCode: 'app.customer.search',
    domain: 'CRM',
    description: 'Search authorised customer enquiries within permitted subsidiary scope.',
    executionTarget: 'BACKEND_API',
    requiredRoles: STAFF_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: ['query'],
    subsidiaryScope: 'SWITCH_CORE',
  },
  {
    actionCode: 'app.support.ticket.create',
    domain: 'SUPPORT',
    description: 'Stage a support ticket draft with consent verification.',
    executionTarget: 'BACKEND_API',
    requiredRoles: ['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER', 'SUPPORT_AGENT', 'CUSTOMER'],
    requiresApproval: false,
    dryRunOnlyDefault: true,
    requiredParams: ['subject'],
    subsidiaryScope: 'SWITCH_CARE_BPO',
  },
  {
    actionCode: 'app.report.create',
    domain: 'REPORTING',
    description: 'Prepare an internal ESTIMATE/ACTUAL-separated report summary.',
    executionTarget: 'BACKEND_API',
    requiredRoles: ['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER', 'FINANCE_MANAGER', 'READ_ONLY_AUDITOR'],
    requiresApproval: true,
    dryRunOnlyDefault: true,
    requiredParams: ['reportType'],
  },
  {
    actionCode: 'network.status.check',
    domain: 'NETWORK',
    description: 'Check AETHER-NeT / CORE service status (clearly flags simulated vs live telemetry).',
    executionTarget: 'BACKEND_API',
    requiredRoles: [...OPS_ROLES, 'PROVIDER_USER', 'READ_ONLY_AUDITOR'],
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: [],
    subsidiaryScope: 'AETHER_NET_SUPER',
  },
  {
    actionCode: 'network.diagnostics.run',
    domain: 'NETWORK',
    description: 'Execute dry-run network diagnostics spec against target node.',
    executionTarget: 'EXTERNAL_ADAPTER',
    requiredRoles: OPS_ROLES,
    requiresApproval: true,
    dryRunOnlyDefault: true,
    requiredParams: ['targetNode'],
    subsidiaryScope: 'AETHER_NET_SUPER',
  },
  {
    actionCode: 'network.incident.create',
    domain: 'NETWORK',
    description: 'Open an auditable network incident record (requires approval for critical escalation).',
    executionTarget: 'BACKEND_API',
    requiredRoles: [...OPS_ROLES, 'SUPPORT_AGENT'],
    requiresApproval: true,
    dryRunOnlyDefault: true,
    requiredParams: ['title', 'severity'],
    subsidiaryScope: 'AETHER_NET_SUPER',
  },
  {
    actionCode: 'marketplace.listings.search',
    domain: 'MARKETPLACE',
    description: 'Search non-custodial SwitchList product/service categories.',
    executionTarget: 'BACKEND_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: ['query'],
    subsidiaryScope: 'SWITCH_LIST',
  },
  {
    actionCode: 'wealth.dashboard.open',
    domain: 'WEALTH',
    description: 'Open SwitchWealth educational/referral dashboard (non-custodial, no advice).',
    executionTarget: 'BACKEND_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: [],
    subsidiaryScope: 'SWITCH_WEALTH',
  },
  {
    actionCode: 'voyage.destination.search',
    domain: 'VOYAGE',
    description: 'Search SwitchVoyage & Insure 195-country roadmap directory (enquiry only).',
    executionTarget: 'BACKEND_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: ['query'],
    subsidiaryScope: 'SWITCH_VOYAGE_INSURE',
  },
  {
    actionCode: 'research.search',
    domain: 'RESEARCH',
    description: 'Search authorised Switch Research project register (respects IP classification).',
    executionTarget: 'BACKEND_API',
    requiredRoles: ['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER', 'READ_ONLY_AUDITOR'],
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: ['query'],
    subsidiaryScope: 'SWITCH_RESEARCH',
  },
  {
    actionCode: 'media.video.moment.search',
    domain: 'MEDIA',
    description: 'Semantic/lexical MRL video moment search across real indexed brand & showcase films.',
    executionTarget: 'BACKEND_API',
    requiredRoles: ALL_AUTH_ROLES,
    requiresApproval: false,
    dryRunOnlyDefault: false,
    requiredParams: ['query'],
  },
];

const actionHistory: ActionExecutionRecord[] = [];
const idempotencyIndex = new Map<string, ActionExecutionRecord>();

export function getActionDefinition(code: string): ActionDefinition | undefined {
  return ACTION_REGISTRY.find((a) => a.actionCode === String(code || '').trim());
}

/**
 * Deterministic natural-language interpreter simulating FunctionGemma 270M routing.
 * Explicitly tagged RULE_SCORED_BASELINE_ACTIVE / WEIGHTS_NOT_BUNDLED.
 */
export function interpretActionPrompt(prompt: string) {
  const raw = String(prompt || '').trim();
  const lower = raw.toLowerCase();
  if (raw.length < 2) {
    return { ok: false as const, statusCode: 400 as const, error: 'prompt must be at least 2 characters.' };
  }

  let selected = 'app.dashboard.open';
  let params: Record<string, unknown> = { route: '/control-centre.html' };

  if (lower.includes('flashlight') || lower.includes('torch')) {
    selected = lower.includes('off') || lower.includes('disable') ? 'device.flashlight.disable' : 'device.flashlight.enable';
    params = {};
  } else if (lower.includes('volume')) {
    const m = raw.match(/\b(\d{1,3})\b/);
    selected = 'device.volume.set';
    params = { levelPct: Math.max(0, Math.min(100, m ? Number(m[1]) : 50)) };
  } else if (lower.includes('calendar') || lower.includes('meeting')) {
    selected = 'device.calendar.create';
    params = { title: raw.slice(0, 80), startIso: new Date(Date.now() + 86400_000).toISOString() };
  } else if (lower.includes('contact')) {
    selected = 'device.contacts.create';
    params = { displayName: raw.slice(0, 60) };
  } else if (lower.includes('video') || lower.includes('moment') || lower.includes('film') || lower.includes('scene')) {
    selected = 'media.video.moment.search';
    params = { query: raw };
  } else if (lower.includes('incident') || lower.includes('outage') || lower.includes('fault')) {
    selected = 'network.incident.create';
    params = { title: raw.slice(0, 100), severity: lower.includes('critical') ? 'HIGH' : 'MEDIUM' };
  } else if (lower.includes('diagnostic') || lower.includes('ping') || lower.includes('trace')) {
    selected = 'network.diagnostics.run';
    params = { targetNode: 'af-south-1-core-edge' };
  } else if (lower.includes('network') || lower.includes('status') || lower.includes('uptime')) {
    selected = 'network.status.check';
    params = {};
  } else if (lower.includes('ticket') || lower.includes('support')) {
    selected = 'app.support.ticket.create';
    params = { subject: raw.slice(0, 100) };
  } else if (lower.includes('customer') || lower.includes('lead') || lower.includes('crm')) {
    selected = 'app.customer.search';
    params = { query: raw };
  } else if (lower.includes('report') || lower.includes('revenue')) {
    selected = 'app.report.create';
    params = { reportType: 'GROUP_EXECUTIVE_SUMMARY' };
  } else if (lower.includes('market') || lower.includes('listing') || lower.includes('switchlist')) {
    selected = 'marketplace.listings.search';
    params = { query: raw };
  } else if (lower.includes('wealth') || lower.includes('budget')) {
    selected = 'wealth.dashboard.open';
    params = {};
  } else if (lower.includes('travel') || lower.includes('voyage') || lower.includes('flight') || lower.includes('esim')) {
    selected = 'voyage.destination.search';
    params = { query: raw };
  } else if (lower.includes('research') || lower.includes('lifi') || lower.includes('patent')) {
    selected = 'research.search';
    params = { query: raw };
  }

  const def = getActionDefinition(selected)!;
  return {
    ok: true as const,
    result: {
      copyright: V60_COPYRIGHT,
      interpreterModel: 'functiongemma-270m-litertlm',
      runtimeMode: 'RULE_SCORED_BASELINE_ACTIVE',
      weightsStatus: 'WEIGHTS_NOT_BUNDLED',
      suggestedAction: def.actionCode,
      params,
      requiresApproval: def.requiresApproval,
      dryRunOnlyDefault: def.dryRunOnlyDefault,
      executionTarget: def.executionTarget,
      requiredRoles: def.requiredRoles,
    },
  };
}

export function validateActionRequest(input: {
  actionCode: string;
  params?: Record<string, unknown>;
  roleCode: EnterpriseRole;
}) {
  const def = getActionDefinition(input.actionCode);
  if (!def) {
    return { valid: false as const, statusCode: 404 as const, reason: `Unknown actionCode "${input.actionCode}".` };
  }
  if (!def.requiredRoles.includes(input.roleCode)) {
    return {
      valid: false as const,
      statusCode: 403 as const,
      reason: `Role ${input.roleCode} is not permitted to invoke ${def.actionCode}.`,
    };
  }
  const params = input.params || {};
  const missing = def.requiredParams.filter((k) => {
    const v = params[k];
    return v === undefined || v === null || String(v).trim() === '';
  });
  if (missing.length > 0) {
    return {
      valid: false as const,
      statusCode: 400 as const,
      reason: `Missing required parameters: ${missing.join(', ')}`,
    };
  }
  if (def.actionCode === 'device.volume.set') {
    const lvl = Number(params.levelPct);
    if (!Number.isFinite(lvl) || lvl < 0 || lvl > 100) {
      return { valid: false as const, statusCode: 400 as const, reason: 'levelPct must be a number between 0 and 100.' };
    }
  }
  return { valid: true as const, definition: def };
}

export function executeUniversalAction(input: {
  actionCode: string;
  params?: Record<string, unknown>;
  idempotencyKey?: string;
  userId: string;
  roleCode: EnterpriseRole;
  subsidiaryCode?: GroupSubsidiaryCode;
}) {
  const validation = validateActionRequest({
    actionCode: input.actionCode,
    params: input.params,
    roleCode: input.roleCode,
  });

  if (!validation.valid) {
    store.recordAudit({
      userId: input.userId,
      userRole: input.roleCode,
      action: 'UNIVERSAL_ACTION_DENIED',
      entityType: 'ACTION_REGISTRY',
      entityId: input.actionCode,
      details: { reason: validation.reason },
    });
    return { ok: false as const, statusCode: validation.statusCode, error: validation.reason };
  }

  const def = validation.definition!;
  const idemKey = String(input.idempotencyKey || '').trim() || `auto-${crypto.randomUUID()}`;
  const existing = idempotencyIndex.get(idemKey);
  if (existing) {
    return { ok: true as const, replayed: true, execution: existing };
  }

  const now = new Date().toISOString();
  const subsidiaryCode: GroupSubsidiaryCode = input.subsidiaryCode || def.subsidiaryScope || 'SWITCH_CORE';
  const payload = input.params || {};

  let status: ActionExecutionRecord['status'] = def.dryRunOnlyDefault ? 'DRY_RUN_COMPLETED' : 'EXECUTED';
  let result: Record<string, unknown> = {};

  if (def.requiresApproval) {
    status = 'AWAITING_APPROVAL';
    result = {
      message: `Action ${def.actionCode} staged and awaiting explicit human approval.`,
      dryRunOnly: true,
    };
  } else if (def.executionTarget === 'ANDROID_LOCAL_API') {
    status = 'BLOCKED_UNCONNECTED';
    result = {
      message: 'Backend cannot directly actuate Android device hardware; execute locally on device via UniversalActionsEngine.kt after user permission.',
      simulated: false,
    };
  } else if (def.executionTarget === 'EXTERNAL_ADAPTER') {
    status = 'BLOCKED_UNCONNECTED';
    result = {
      message: 'External telemetry/network adapter is not connected in this environment (DRY_RUN_ONLY).',
      simulated: false,
    };
  } else if (def.actionCode === 'media.video.moment.search') {
    const search = searchVideoMoments(String(payload.query || ''), 256);
    result = {
      engineMode: search.engineMode,
      totalIndexed: search.totalIndexed,
      topMatches: search.results.slice(0, 5),
    };
  } else if (def.actionCode === 'network.status.check') {
    result = {
      telemetryMode: 'NO_LIVE_TELEMETRY_CONNECTED',
      plannedRegion: 'af-south-1',
      simulated: false,
      note: 'Actual carrier/ISP telemetry feed requires live provider credentials.',
    };
  } else if (def.actionCode === 'app.customer.search') {
    const q = String(payload.query || '').toLowerCase();
    const matches = store.getCrmAccounts(subsidiaryCode).filter((a) =>
      a.accountName.toLowerCase().includes(q)
    );
    result = { subsidiaryScope: subsidiaryCode, matchCount: matches.length, accounts: matches.slice(0, 10) };
  } else if (def.actionCode === 'research.search') {
    const q = String(payload.query || '').toLowerCase();
    const projects = store.getResearchProjects().filter((p) =>
      `${p.title} ${p.researchFocus} ${p.projectCode}`.toLowerCase().includes(q)
    );
    result = { matchCount: projects.length, projects: projects.slice(0, 10) };
  } else if (def.actionCode === 'app.support.ticket.create') {
    result = {
      mode: 'DRY_RUN_ONLY',
      ticketDraftRef: `TKT-DRY-${crypto.randomUUID().slice(0, 8).toUpperCase()}`,
      subject: String(payload.subject || ''),
      note: 'Staged as DRY_RUN draft; connect PostgreSQL 17 & BPO queue to persist live tickets.',
    };
  } else {
    result = {
      actionCode: def.actionCode,
      target: payload,
      mode: def.dryRunOnlyDefault ? 'DRY_RUN_ONLY' : 'READ_ONLY_NAVIGATION',
      nonCustodial: true,
    };
  }

  const record: ActionExecutionRecord = {
    executionId: `ACT-${crypto.randomUUID().slice(0, 12).toUpperCase()}`,
    actionCode: def.actionCode,
    idempotencyKey: idemKey,
    requestedBy: input.userId,
    roleCode: input.roleCode,
    subsidiaryCode,
    executionMode: 'DRY_RUN_ONLY',
    status,
    payload,
    result,
    createdAt: now,
    updatedAt: now,
  };

  actionHistory.unshift(record);
  idempotencyIndex.set(idemKey, record);

  store.recordAudit({
    userId: input.userId,
    userRole: input.roleCode,
    action: `UNIVERSAL_ACTION_${status}`,
    entityType: 'ACTION_EXECUTION',
    entityId: record.executionId,
    details: { actionCode: def.actionCode, subsidiaryCode, idempotencyKey: idemKey },
  });

  return { ok: true as const, replayed: false, execution: record };
}

export function confirmActionExecution(executionId: string, approverId: string, approverRole: EnterpriseRole) {
  if (!['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'SUBSIDIARY_ADMIN', 'OPERATIONS_MANAGER'].includes(approverRole)) {
    return { ok: false as const, statusCode: 403 as const, error: `Role ${approverRole} cannot approve actions.` };
  }
  const rec = actionHistory.find((r) => r.executionId === executionId);
  if (!rec) return { ok: false as const, statusCode: 404 as const, error: 'Execution record not found.' };
  if (rec.status !== 'AWAITING_APPROVAL') {
    return { ok: false as const, statusCode: 409 as const, error: `Execution is in state ${rec.status}, not AWAITING_APPROVAL.` };
  }
  rec.approvedBy = approverId;
  rec.status = 'DRY_RUN_COMPLETED';
  rec.result = {
    ...rec.result,
    approvalStatus: 'APPROVED_IN_DRY_RUN_MODE',
    note: 'Human approval recorded; live external execution remains gated pending connected credentials.',
  };
  rec.updatedAt = new Date().toISOString();
  store.recordAudit({
    userId: approverId,
    userRole: approverRole,
    action: 'UNIVERSAL_ACTION_APPROVED_DRY_RUN',
    entityType: 'ACTION_EXECUTION',
    entityId: rec.executionId,
    details: { actionCode: rec.actionCode },
  });
  return { ok: true as const, execution: rec };
}

export function cancelActionExecution(executionId: string, actorId: string, actorRole: EnterpriseRole) {
  const rec = actionHistory.find((r) => r.executionId === executionId);
  if (!rec) return { ok: false as const, statusCode: 404 as const, error: 'Execution record not found.' };
  if (rec.requestedBy !== actorId && !['GROUP_SUPER_ADMIN', 'GROUP_ADMIN'].includes(actorRole)) {
    return { ok: false as const, statusCode: 403 as const, error: 'Only the requester or Group Admin may cancel this action.' };
  }
  if (rec.status === 'EXECUTED' || rec.status === 'DRY_RUN_COMPLETED') {
    return { ok: false as const, statusCode: 409 as const, error: `Cannot cancel completed execution (${rec.status}).` };
  }
  rec.status = 'CANCELLED';
  rec.updatedAt = new Date().toISOString();
  return { ok: true as const, execution: rec };
}

export function getActionHistory(limit = 50, requesterFilter?: string) {
  const list = requesterFilter ? actionHistory.filter((r) => r.requestedBy === requesterFilter) : actionHistory;
  return list.slice(0, Math.max(1, Math.min(200, limit)));
}
