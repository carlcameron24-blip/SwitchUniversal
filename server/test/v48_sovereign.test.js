/**
 * V48 SOVEREIGN PLATFORM, SECURITY HARDENING, RATE LIMIT, LEDGER & SBOM TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';
import { resetLedgerForTests } from '../dist/ai/v48-sovereign-platform.js';
import { resetRateLimiterForTests } from '../dist/middleware/rateLimit.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

describe('Switch Universal V48 Sovereign Platform & Security Hardening', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    resetLedgerForTests();
    resetRateLimiterForTests();
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('GET /api/v1/v48/audit emits verified repo findings and rate-limit headers', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/v48/audit' });
    assert.equal(res.statusCode, 200);
    assert.ok(res.headers['x-ratelimit-limit']);
    assert.ok(res.headers['x-ratelimit-remaining']);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.auditedFromDisk, true);
    assert.match(body.findings.gitlabRepository, /NOT_CONFIGURED/);
    assert.match(body.findings.settledRevenueBaseline, /ACTUAL R0\.00/);
  });

  it('registers 18 shared systems, 11 demand-gated products, and 12 controlled AI teams', async () => {
    const sys = (await server.inject({ method: 'GET', url: '/api/v1/v48/systems' })).json();
    assert.equal(sys.totalSystems, 18);

    const prods = (await server.inject({ method: 'GET', url: '/api/v1/v48/products' })).json();
    assert.equal(prods.totalProducts, 11);
    prods.products.forEach((p) => assert.equal(p.purchasablePublicly, false));

    const wf = (await server.inject({ method: 'GET', url: '/api/v1/v48/workforce' })).json();
    assert.equal(wf.totalTeams, 12);
    assert.ok(wf.forbiddenAutonomousActions.includes('TRANSFER_FUNDS'));
    assert.ok(wf.forbiddenAutonomousActions.includes('ISSUE_REFUND'));
  });

  it('POST /api/v1/v48/workforce/tasks blocks autonomous financial actions, disallowed tools, and budget overruns', async () => {
    const blockedFin = await server.inject({
      method: 'POST',
      url: '/api/v1/v48/workforce/tasks',
      payload: { teamCode: 'FINANCE', requestedAction: 'TRANSFER_FUNDS', toolName: 'check_ledger_balance', estimatedCostUsd: 1 },
    });
    assert.equal(blockedFin.statusCode, 403);
    assert.equal(blockedFin.json().status, 'BLOCKED_HUMAN_APPROVAL');

    const badTool = await server.inject({
      method: 'POST',
      url: '/api/v1/v48/workforce/tasks',
      payload: { teamCode: 'SALES', requestedAction: 'CHECK_FW', toolName: 'verify_firmware', estimatedCostUsd: 1 },
    });
    assert.equal(badTool.statusCode, 403);
    assert.equal(badTool.json().status, 'REJECTED_ALLOWLIST');

    const overBudget = await server.inject({
      method: 'POST',
      url: '/api/v1/v48/workforce/tasks',
      payload: { teamCode: 'FINANCE', requestedAction: 'CHECK_MARGIN', toolName: 'compute_unit_economics', estimatedCostUsd: 500 },
    });
    assert.equal(overBudget.statusCode, 429);
    assert.equal(overBudget.json().status, 'REJECTED_BUDGET');

    const ok = await server.inject({
      method: 'POST',
      url: '/api/v1/v48/workforce/tasks',
      payload: { teamCode: 'SEC', requestedAction: 'GENERATE_SBOM', toolName: 'generate_sbom', estimatedCostUsd: 2.5 },
    });
    assert.equal(ok.statusCode, 202);
    assert.equal(ok.json().humanApprovalRequired, true);
  });

  it('double-entry ledger blocks unbalanced journals, rejects ACTUAL without provider evidence, and computes exact summary', async () => {
    const noProof = await server.inject({
      method: 'POST',
      url: '/api/v1/v48/ledger/journal',
      payload: {
        entityCode: 'SWITCH_CORE',
        metricType: 'ACTUAL',
        description: 'Unverified order claim',
        entries: [
          { accountCode: 'ASSET_CASH_ZAR', accountType: 'ASSET', debitCents: 49900, creditCents: 0 },
          { accountCode: 'REV_FIBRE', accountType: 'REVENUE', debitCents: 0, creditCents: 49900 },
        ],
      },
    });
    assert.equal(noProof.statusCode, 422);

    const unbalanced = await server.inject({
      method: 'POST',
      url: '/api/v1/v48/ledger/journal',
      payload: {
        entityCode: 'SWITCH_CORE',
        metricType: 'SIMULATED',
        description: 'Broken math',
        entries: [
          { accountCode: 'ASSET_CASH_ZAR', accountType: 'ASSET', debitCents: 50000, creditCents: 0 },
          { accountCode: 'REV_FIBRE', accountType: 'REVENUE', debitCents: 0, creditCents: 49900 },
        ],
      },
    });
    assert.equal(unbalanced.statusCode, 400);

    const simPosted = await server.inject({
      method: 'POST',
      url: '/api/v1/v48/ledger/journal',
      payload: {
        entityCode: 'SWITCH_CORE',
        metricType: 'SIMULATED',
        description: 'Simulated fibre revenue & cost test',
        entries: [
          { accountCode: 'ASSET_CASH_ZAR', accountType: 'ASSET', debitCents: 100000, creditCents: 0 },
          { accountCode: 'REV_FIBRE', accountType: 'REVENUE', debitCents: 0, creditCents: 100000 },
          { accountCode: 'EXP_TRANSIT', accountType: 'EXPENSE', debitCents: 40000, creditCents: 0 },
          { accountCode: 'ASSET_CASH_ZAR', accountType: 'ASSET', debitCents: 0, creditCents: 40000 },
        ],
      },
    });
    assert.equal(simPosted.statusCode, 201);

    // ACTUAL summary MUST stay zero because only SIMULATED was posted
    const actualSummary = (await server.inject({ method: 'GET', url: '/api/v1/v48/ledger/summary?metricType=ACTUAL' })).json();
    assert.equal(actualSummary.grossRevenueZar, 0);
    assert.equal(actualSummary.settledCashZar, 0);

    const simSummary = (await server.inject({ method: 'GET', url: '/api/v1/v48/ledger/summary?metricType=SIMULATED' })).json();
    assert.equal(simSummary.grossRevenueZar, 1000);
    assert.equal(simSummary.operatingExpenditureZar, 400);
    assert.equal(simSummary.contributionMarginZar, 600);
    assert.equal(simSummary.settledCashZar, 600);
    assert.equal(simSummary.grossMarginPct, 60);
  });

  it('auth middleware blocks legacy static fixture token when NODE_ENV=production', async () => {
    const prevEnv = process.env.NODE_ENV;
    process.env.NODE_ENV = 'production';
    try {
      const res = await server.inject({
        method: 'GET',
        url: '/api/v1/audit/logs',
        headers: { authorization: 'Bearer su-live-admin-token-2026' },
      });
      assert.equal(res.statusCode, 403);
    } finally {
      process.env.NODE_ENV = prevEnv;
    }
  });

  it('GET /api/v1/v48/sbom returns real CycloneDX 1.5 dependency inventory and SHA-256 digest', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/v48/sbom' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.bomFormat, 'CycloneDX');
    assert.ok(body.componentCount >= 7);
    assert.equal(body.sha256Digest.length, 64);
  });
});
