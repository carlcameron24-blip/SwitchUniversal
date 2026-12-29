/**
 * SWITCH UNIVERSAL GROUP — ENTERPRISE BLUEPRINT TEST SUITE
 * Verifies 9 subsidiaries, 10 RBAC roles, 17 Universal Actions, idempotency,
 * cross-subsidiary RAG isolation, Media Intelligence, Automation kill switches,
 * and International priority launch flags.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

const ADMIN_TOKEN = 'su-live-admin-token-2026';
const OPS_TOKEN = 'su-live-ops-token-2026';
const PARTNER_TOKEN = 'su-live-partner-token-2026';

describe('Switch Universal Group — Enterprise Blueprint Foundation', () => {
  let app;

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  it('lists 1 organisation, 9 isolated subsidiaries, 10 enterprise roles, and ACTUAL R0.00', async () => {
    const orgRes = await app.inject({ method: 'GET', url: '/api/v1/organisations' });
    assert.equal(orgRes.statusCode, 200);
    assert.equal(orgRes.json().organisations[0].legalName, 'Switch Universal Connect Integrated (Pty) Ltd');

    const subRes = await app.inject({ method: 'GET', url: '/api/v1/subsidiaries' });
    assert.equal(subRes.statusCode, 200);
    const subBody = subRes.json();
    assert.equal(subBody.count, 9);
    assert.equal(subBody.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.ok(subBody.subsidiaries.every((s) => s.storefrontIsolated === true && s.nonCustodial === true));

    const roleRes = await app.inject({ method: 'GET', url: '/api/v1/roles' });
    assert.equal(roleRes.statusCode, 200);
    assert.equal(roleRes.json().count, 10);
  });

  it('exposes all 17 typed Universal Actions and enforces auth & RBAC', async () => {
    const reg = await app.inject({ method: 'GET', url: '/api/v1/actions/registry' });
    assert.equal(reg.statusCode, 200);
    assert.equal(reg.json().count, 17);

    // Unauthenticated execution must fail with 401
    const unauth = await app.inject({
      method: 'POST',
      url: '/api/v1/actions/execute',
      payload: { actionCode: 'media.video.moment.search', params: { query: 'five official' } },
    });
    assert.equal(unauth.statusCode, 401);

    // Partner cannot invoke restricted research.search (privilege escalation defense)
    const denied = await app.inject({
      method: 'POST',
      url: '/api/v1/actions/execute',
      headers: { Authorization: `Bearer ${PARTNER_TOKEN}` },
      payload: { actionCode: 'research.search', params: { query: 'lifi' } },
    });
    assert.equal(denied.statusCode, 403);
  });

  it('enforces idempotency, approval gating, and honest hardware blocks on actions', async () => {
    // Hardware action on backend must report BLOCKED_UNCONNECTED (never fake success)
    const hw = await app.inject({
      method: 'POST',
      url: '/api/v1/actions/execute',
      headers: { Authorization: `Bearer ${ADMIN_TOKEN}` },
      payload: { actionCode: 'device.flashlight.enable', idempotencyKey: 'idem-torch-1' },
    });
    assert.equal(hw.statusCode, 201);
    assert.equal(hw.json().execution.status, 'BLOCKED_UNCONNECTED');
    assert.equal(hw.json().execution.result.simulated, false);

    // Replay returns 200 with replayed=true
    const replay = await app.inject({
      method: 'POST',
      url: '/api/v1/actions/execute',
      headers: { Authorization: `Bearer ${ADMIN_TOKEN}` },
      payload: { actionCode: 'device.flashlight.enable', idempotencyKey: 'idem-torch-1' },
    });
    assert.equal(replay.statusCode, 200);
    assert.equal(replay.json().replayed, true);

    // Sensitive incident creation awaits explicit human approval
    const staged = await app.inject({
      method: 'POST',
      url: '/api/v1/actions/execute',
      headers: { Authorization: `Bearer ${OPS_TOKEN}` },
      payload: {
        actionCode: 'network.incident.create',
        params: { title: 'Test optical degradation', severity: 'HIGH' },
        idempotencyKey: 'idem-inc-1',
      },
    });
    assert.equal(staged.statusCode, 201);
    assert.equal(staged.json().execution.status, 'AWAITING_APPROVAL');
    const execId = staged.json().execution.executionId;

    // Admin confirms approval in DRY_RUN_ONLY mode
    const confirmed = await app.inject({
      method: 'POST',
      url: '/api/v1/actions/confirm',
      headers: { Authorization: `Bearer ${ADMIN_TOKEN}` },
      payload: { executionId: execId },
    });
    assert.equal(confirmed.statusCode, 200);
    assert.equal(confirmed.json().execution.status, 'DRY_RUN_COMPLETED');
  });

  it('scopes Universal AI Knowledge RAG results by RBAC role and cites internal records', async () => {
    // Partner should NOT see RESTRICTED_IP research doc KB-003
    const partnerSearch = await app.inject({
      method: 'POST',
      url: '/api/v1/intelligence/search',
      headers: { Authorization: `Bearer ${PARTNER_TOKEN}` },
      payload: { query: 'LiFi optical bench', subsidiaryCode: 'SWITCH_CORE' },
    });
    assert.equal(partnerSearch.statusCode, 200);
    const pBody = partnerSearch.json();
    assert.ok(pBody.totalBlockedByRbac > 0);
    assert.ok(pBody.results.every((d) => d.id !== 'KB-003'));

    // Admin sees cited answer
    const adminAns = await app.inject({
      method: 'POST',
      url: '/api/v1/intelligence/answer',
      headers: { Authorization: `Bearer ${ADMIN_TOKEN}` },
      payload: { query: 'non-custodial HTTP 402' },
    });
    assert.equal(adminAns.statusCode, 200);
    assert.ok(adminAns.json().citations.length > 0);
  });

  it('serves Media Intelligence assets, Automation kill switches, and non-live International countries', async () => {
    const media = await app.inject({ method: 'GET', url: '/api/v1/media/assets' });
    assert.equal(media.statusCode, 200);
    assert.equal(media.json().count, 2);
    assert.equal(media.json().uploadPipelineStatus, 'FFMPEG_UPLOAD_PIPELINE_PENDING_STORAGE');

    const upload = await app.inject({
      method: 'POST',
      url: '/api/v1/media/upload',
      headers: { Authorization: `Bearer ${ADMIN_TOKEN}` },
    });
    assert.equal(upload.statusCode, 503);

    const toggle = await app.inject({
      method: 'POST',
      url: '/api/v1/automation/tasks/AUTO-CRM-CONSENT-CHECK/toggle',
      headers: { Authorization: `Bearer ${OPS_TOKEN}` },
      payload: { killSwitchEnabled: true },
    });
    assert.equal(toggle.statusCode, 200);
    assert.equal(toggle.json().task.killSwitchEnabled, true);

    const ctrs = await app.inject({ method: 'GET', url: '/api/v1/international/countries' });
    assert.equal(ctrs.statusCode, 200);
    assert.equal(ctrs.json().priorityCountries.length, 5);
    assert.ok(ctrs.json().priorityCountries.every((c) => c.isCommerciallyLive === false));
  });

  it('enforces fail-closed payment webhook HMAC, partner tenant isolation, and MFA token gating', async () => {
    // 1. Missing signature on payment webhook must fail closed with 401
    const unsignedWebhook = await app.inject({
      method: 'POST',
      url: '/api/v1/switchlist/payments/webhook',
      payload: {
        transactionReference: 'TXN-UNSIGNED-AUDIT-001',
        amountZar: 999,
        status: 'COMPLETE',
        idempotencyKey: 'idem-unsigned-001',
      },
    });
    assert.equal(unsignedWebhook.statusCode, 401);

    // 2. Forged signature on payment webhook must fail closed with 401
    const forgedWebhook = await app.inject({
      method: 'POST',
      url: '/api/v1/switchlist/payments/webhook',
      headers: { 'x-switch-signature': '0'.repeat(64) },
      payload: {
        transactionReference: 'TXN-FORGED-AUDIT-002',
        amountZar: 999,
        status: 'COMPLETE',
        idempotencyKey: 'idem-forged-002',
      },
    });
    assert.equal(forgedWebhook.statusCode, 401);

    // 3. Unmatched PARTNER querying arbitrary partnerId receives empty list (no cross-tenant leak)
    const commRes = await app.inject({
      method: 'GET',
      url: '/api/v1/commercial/commissions?partnerId=PTR-OTHER-TENANT',
      headers: { Authorization: `Bearer ${PARTNER_TOKEN}` },
    });
    assert.equal(commRes.statusCode, 200);
    assert.equal(commRes.json().count, 0);

    // 4. Blind MFA verification without mfaToken fails closed with 401
    const blindMfa = await app.inject({
      method: 'POST',
      url: '/api/v1/auth/mfa/verify',
      payload: { userId: 'usr-admin-01', code: '123456' },
    });
    assert.equal(blindMfa.statusCode, 401);
  });
});
