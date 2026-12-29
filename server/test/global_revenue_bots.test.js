/**
 * GLOBAL OMNI-INDUSTRY REVENUE BOT ENGINE v4.0 API TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

describe('Switch Universal Global Omni-Industry Revenue Bot Engine v4.0', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('GET /api/v1/bots/global-engine/catalog exposes 42 bot roles, 18 industries, 7 continents, and strict guardrails', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/bots/global-engine/catalog' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.totalBotRoles, 42);
    assert.equal(body.squadSpecialistCount, 30);
    assert.equal(body.crossIndustryAgentCount, 12);
    assert.equal(body.totalIndustries, 18);
    assert.equal(body.totalContinents, 7);
    assert.equal(body.totalRegionalNodes, 196);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.guardrails.consentDefault, 'PENDING_CONSENT');
    assert.equal(body.guardrails.autonomousFinancialActions, 'BLOCKED');
    assert.equal(body.guardrails.scrapedPersonalData, false);
    assert.equal(body.guardrails.optOutKeywords.length, 7);
  });

  it('GET /api/v1/bots/global-engine/continent-matrix aggregates all 7 continents / 196 nodes under ESTIMATE modes', async () => {
    const cons = await server.inject({ method: 'GET', url: '/api/v1/bots/global-engine/continent-matrix?mode=CONSERVATIVE' });
    const grow = await server.inject({ method: 'GET', url: '/api/v1/bots/global-engine/continent-matrix?mode=GROWTH' });
    assert.equal(cons.statusCode, 200);
    assert.equal(grow.statusCode, 200);
    const cBody = cons.json();
    const gBody = grow.json();
    assert.equal(cBody.continents.length, 7);
    assert.equal(cBody.totals.regionalNodes, 196);
    assert.equal(cBody.metricType, 'ESTIMATE');
    assert.equal(cBody.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.ok(gBody.totals.demandAdjustedMonthlyEstZar > cBody.totals.demandAdjustedMonthlyEstZar);
  });

  it('POST /api/v1/bots/global-engine/score scores ZA telecom and AQ polar treaty, rejecting invalid inputs', async () => {
    const za = await server.inject({
      method: 'POST',
      url: '/api/v1/bots/global-engine/score',
      payload: { iso2: 'ZA', industryCode: 'TELECOM_ISP', mode: 'BALANCED' },
    });
    assert.equal(za.statusCode, 200);
    const z = za.json();
    assert.ok(z.precisionScore >= 80 && z.precisionScore <= 100);
    assert.equal(z.governance.consentGiven, false);
    assert.equal(z.governance.autonomousFinancialActions, 'BLOCKED');
    assert.equal(z.governance.escrowGate, 'HTTP_402_ESCROW_HOLD');
    assert.equal(z.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(z.governance.auditDigestSha256.length, 32);

    const aq = await server.inject({
      method: 'POST',
      url: '/api/v1/bots/global-engine/score',
      payload: { iso2: 'AQ', industryCode: 'AEROSPACE_POLAR_SAT', mode: 'CONSERVATIVE' },
    });
    assert.equal(aq.statusCode, 200);
    assert.equal(aq.json().assignedBot.name, 'Treaty-Polar-Ops');

    const badIso = await server.inject({
      method: 'POST',
      url: '/api/v1/bots/global-engine/score',
      payload: { iso2: 'ZZ', industryCode: 'TELECOM_ISP' },
    });
    assert.equal(badIso.statusCode, 404);

    const badInd = await server.inject({
      method: 'POST',
      url: '/api/v1/bots/global-engine/score',
      payload: { iso2: 'ZA', industryCode: 'SPAM_BOT' },
    });
    assert.equal(badInd.statusCode, 400);
  });

  it('POST /api/v1/bots/global-engine/deploy produces diversified multi-continent human-gated campaign', async () => {
    const res = await server.inject({
      method: 'POST',
      url: '/api/v1/bots/global-engine/deploy',
      payload: { continent: 'ALL', industry: 'ALL', mode: 'BALANCED', maxMissions: 21 },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.schema, 'switch-global-revenue-bots/v4');
    assert.equal(body.missionCount, 21);
    assert.ok(body.continentsCovered.length >= 5);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.guardrails.autonomousFinancialActions, 'BLOCKED');
    assert.ok(body.missions.every((m) => m.governance.consentGiven === false && m.governance.humanApprovalRequired === true));

    const bad = await server.inject({
      method: 'POST',
      url: '/api/v1/bots/global-engine/deploy',
      payload: { continent: 'MARS' },
    });
    assert.equal(bad.statusCode, 400);
  });
});
