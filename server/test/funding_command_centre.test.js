/**
 * INTERNATIONAL FUNDING & INVESTMENT COMMAND CENTRE API TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';
import { resetFundingStoreForTests } from '../dist/ai/funding-command-centre.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
const TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';

describe('Switch Universal Funding & Investment Command Centre', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    resetFundingStoreForTests();
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('GET /api/v1/funding/summary reports R2.5M TARGET_NOT_SECURED, R0 received, 7 states, and 13 stages', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/funding/summary' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.tagline, TAGLINE);
    assert.equal(body.fundingStatus, 'TARGET_NOT_SECURED');
    assert.equal(body.totalTargetZar, 2_500_000);
    assert.equal(body.totalReceivedZar, 0);
    assert.equal(body.readinessStates.length, 7);
    assert.equal(body.investorPipelineStages.length, 13);
    assert.equal(body.tranches.reduce((s, t) => s + t.targetZar, 0), 2_500_000);
  });

  it('PATCH /api/v1/funding/readiness/:itemId blocks VERIFIED without evidenceRef (422) and accepts with ref (200)', async () => {
    const blocked = await server.inject({
      method: 'PATCH',
      url: '/api/v1/funding/readiness/sedfa-cipc',
      payload: { state: 'VERIFIED' },
    });
    assert.equal(blocked.statusCode, 422);

    const ok = await server.inject({
      method: 'PATCH',
      url: '/api/v1/funding/readiness/sedfa-cipc',
      payload: { state: 'VERIFIED', evidenceRef: 'CIPC-COR14-2026-001' },
    });
    assert.equal(ok.statusCode, 200);
    assert.equal(ok.json().item.state, 'VERIFIED');
    assert.equal(ok.json().item.evidenceRef, 'CIPC-COR14-2026-001');
  });

  it('POST /api/v1/funding/allocations blocks double-funding (409) and enforces tranche caps (422)', async () => {
    const first = await server.inject({
      method: 'POST',
      url: '/api/v1/funding/allocations',
      payload: {
        expenseLineId: 'EXP-PILOT-001',
        description: 'Phoenix 4068 Pilot CPE Batch',
        sourceTranche: 'EQUIPMENT_SPONSORSHIP',
        amountZar: 150_000,
      },
    });
    assert.equal(first.statusCode, 201);

    const dup = await server.inject({
      method: 'POST',
      url: '/api/v1/funding/allocations',
      payload: {
        expenseLineId: 'exp-pilot-001',
        description: 'Duplicate claim attempt',
        sourceTranche: 'PRIVATE_INVESTMENT',
        amountZar: 20_000,
      },
    });
    assert.equal(dup.statusCode, 409);
    assert.match(dup.json().error, /DOUBLE_FUNDING_BLOCKED/);

    const overCap = await server.inject({
      method: 'POST',
      url: '/api/v1/funding/allocations',
      payload: {
        expenseLineId: 'EXP-PILOT-002',
        description: 'Exceeds equipment sponsorship cap',
        sourceTranche: 'EQUIPMENT_SPONSORSHIP',
        amountZar: 75_000,
      },
    });
    assert.equal(overCap.statusCode, 422);
  });

  it('POST /api/v1/funding/investors blocks verbal interest with committedZar > 0 (422) and unapproved commits', async () => {
    const verbal = await server.inject({
      method: 'POST',
      url: '/api/v1/funding/investors',
      payload: {
        organization: 'KZN Angel Circle',
        stage: 'MEETING_COMPLETED',
        verbalInterestOnly: true,
        committedZar: 50_000,
      },
    });
    assert.equal(verbal.statusCode, 422);

    const unapproved = await server.inject({
      method: 'POST',
      url: '/api/v1/funding/investors',
      payload: {
        organization: 'KZN Angel Circle',
        stage: 'DUE_DILIGENCE',
        verbalInterestOnly: false,
        committedZar: 50_000,
      },
    });
    assert.equal(unapproved.statusCode, 422);

    const ok = await server.inject({
      method: 'POST',
      url: '/api/v1/funding/investors',
      payload: {
        organization: 'KZN Angel Circle',
        stage: 'MEETING_COMPLETED',
        verbalInterestOnly: true,
        committedZar: 0,
      },
    });
    assert.equal(ok.statusCode, 201);
  });

  it('GET /api/v1/funding/model-18m returns CONSERVATIVE, BASE, and UPSIDE PROJECTION curves', async () => {
    const cons = (await server.inject({ method: 'GET', url: '/api/v1/funding/model-18m?scenario=CONSERVATIVE' })).json();
    const base = (await server.inject({ method: 'GET', url: '/api/v1/funding/model-18m?scenario=BASE' })).json();
    const upside = (await server.inject({ method: 'GET', url: '/api/v1/funding/model-18m?scenario=UPSIDE' })).json();
    assert.equal(base.copyright, COPYRIGHT);
    assert.equal(base.metricType, 'PROJECTION');
    assert.equal(base.fundingStatus, 'TARGET_NOT_SECURED');
    assert.equal(base.months.length, 18);
    assert.ok(cons.months[17].projectedRevenueZar < base.months[17].projectedRevenueZar);
    assert.ok(base.months[17].projectedRevenueZar < upside.months[17].projectedRevenueZar);
  });
});
