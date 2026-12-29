/**
 * SWITCH SIGNATURE INTERNET™ — WORLDWIDE ISP GRID (195 COUNTRIES • 7 CONTINENTS) TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
const TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';

describe('Switch Signature Internet™ — Worldwide ISP Grid (195 Countries • 7 Continents)', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('GET /api/v1/pof1/worldwide-isp/summary reports 195 sovereign countries, 7 continents, Antarctica, and ACTUAL R0.00', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/pof1/worldwide-isp/summary' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.tagline, TAGLINE);
    assert.equal(body.totalContinents, 7);
    assert.equal(body.sovereignCountries, 195);
    assert.equal(body.specialTreatyZones, 1);
    assert.equal(body.totalRegionalNodes, 196);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.fundingStatus, 'TARGET_NOT_SECURED');
    assert.equal(body.typeApprovalRequired, true);
    assert.equal(body.preLicensedClaim, false);
    assert.equal(body.waves.WAVE_1_PILOT, 5);
    assert.equal(body.waves.WAVE_4_TREATY_RESEARCH, 1);
  });

  it('GET /api/v1/pof1/worldwide-isp/countries contains 196 unique ISO-2 nodes with exact continent counts', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/pof1/worldwide-isp/countries' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.count, 196);
    const seen = new Set(body.nodes.map((n) => n.iso2));
    assert.equal(seen.size, 196);
    const counts = body.nodes.reduce((acc, n) => {
      acc[n.continentCode] = (acc[n.continentCode] || 0) + 1;
      return acc;
    }, {});
    assert.deepEqual(counts, { AF: 54, AS: 48, EU: 44, NA: 23, OC: 14, SA: 12, AQ: 1 });
    assert.ok(body.nodes.every((n) => n.typeApprovalRequired === true && n.preLicensedClaim === false));

    const af = await server.inject({ method: 'GET', url: '/api/v1/pof1/worldwide-isp/countries?continent=AF&q=ICASA' });
    assert.equal(af.statusCode, 200);
    assert.equal(af.json().count, 1);
    assert.equal(af.json().nodes[0].iso2, 'ZA');
  });

  it('GET /api/v1/pof1/worldwide-isp/countries/:iso2 returns live Omni-Bond blueprint for ZA and AQ, 404 for unknown', async () => {
    const za = await server.inject({ method: 'GET', url: '/api/v1/pof1/worldwide-isp/countries/ZA?scenario=CLEAR_SKY' });
    assert.equal(za.statusCode, 200);
    const zaBody = za.json();
    assert.equal(zaBody.node.regulator, 'ICASA');
    assert.equal(zaBody.compliance.preLicensedClaim, false);
    assert.equal(zaBody.signatureOmniBond.bearers.reduce((a, b) => a + b.steeringWeightPct, 0), 100);

    const aq = await server.inject({ method: 'GET', url: '/api/v1/pof1/worldwide-isp/countries/AQ' });
    assert.equal(aq.statusCode, 200);
    const aqBody = aq.json();
    assert.equal(aqBody.node.sovereign, false);
    assert.equal(aqBody.node.status, 'TREATY_RESEARCH_BLUEPRINT');
    assert.equal(aqBody.node.regulator, 'ANTARCTIC_TREATY_SYSTEM');
    assert.equal(aqBody.signatureOmniBond.bearers.length, 3);
    assert.equal(aqBody.signatureOmniBond.bearers.reduce((a, b) => a + b.steeringWeightPct, 0), 100);

    const miss = await server.inject({ method: 'GET', url: '/api/v1/pof1/worldwide-isp/countries/ZZ' });
    assert.equal(miss.statusCode, 404);
  });

  it('POST /api/v1/pof1/worldwide-isp/countries/:iso2/provision-blueprint enforces HTTP 402 ESCROW_HOLD and validates inputs', async () => {
    const staged = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/worldwide-isp/countries/KE/provision-blueprint',
      payload: { partnerName: 'Nairobi Partner Test', targetSites: 3 },
    });
    assert.equal(staged.statusCode, 402);
    const body = staged.json();
    assert.equal(body.gateState, 'ESCROW_HOLD');
    assert.equal(body.country.regulator, 'CAK');
    assert.equal(body.estimatedEquipmentEscrowZar, 19497);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.typeApprovalRequired, true);
    assert.equal(body.preLicensedClaim, false);
    assert.equal(body.auditHashSha256.length, 32);

    const badSites = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/worldwide-isp/countries/KE/provision-blueprint',
      payload: { targetSites: 0 },
    });
    assert.equal(badSites.statusCode, 400);

    const badCode = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/worldwide-isp/countries/XX/provision-blueprint',
      payload: { targetSites: 1 },
    });
    assert.equal(badCode.statusCode, 404);
  });
});
