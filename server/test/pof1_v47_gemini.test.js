/**
 * POF-1 V47 GEMINI ORCHESTRATOR & TOOL TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

describe('Switch Universal POF-1 V47 Gemini Gateway', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    delete process.env.GEMINI_API_KEY;
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('POST /api/v1/pof1/v47/parse-actions extracts and strips [[ACTION:KEY=VALUE]] directives', async () => {
    const res = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/v47/parse-actions',
      payload: { text: 'Staging POF-1 order [[ACTION:ORDER_SKU=POF1-EDGE-MINI]] [[ACTION:ROUTE=pof1]] now.' },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.cleanText, 'Staging POF-1 order now.');
    assert.deepEqual(body.actions, [
      { type: 'ORDER_SKU', value: 'POF1-EDGE-MINI' },
      { type: 'ROUTE', value: 'pof1' },
    ]);
  });

  it('POST /api/v1/pof1/v47/rf-link returns ESTIMATE slant distance, azimuth, elevation, FSPL, and ITU fallback', async () => {
    const za = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/v47/rf-link',
      payload: { lat1: -29.7014, lon1: 31.011, alt1M: 95, lat2: -29.7267, lon2: 31.0844, alt2M: 65, freqGhz: 5.8, countryCode: 'ZA' },
    });
    assert.equal(za.statusCode, 200);
    const zaBody = za.json();
    assert.equal(zaBody.classification, 'ESTIMATE');
    assert.match(zaBody.regulatoryProfile, /ICASA/);
    assert.ok(zaBody.distanceKm >= 7.0 && zaBody.distanceKm <= 8.5);
    assert.ok(zaBody.freeSpacePathLossDb > 120);
    assert.ok(zaBody.reverseAzimuthDeg >= 0 && zaBody.reverseAzimuthDeg < 360);
    assert.ok(zaBody.fresnelF1MidpointMeters > 8);
    assert.ok(zaBody.earthBulgeMidpointMeters >= 0);
    assert.ok(zaBody.rainFadeMarginEstimateDb >= 2);

    const unknown = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/v47/rf-link',
      payload: { lat1: 0, lon1: 0, alt1M: 10, lat2: 0.01, lon2: 0.01, alt2M: 20, countryCode: 'ZZ' },
    });
    assert.equal(unknown.statusCode, 200);
    assert.match(unknown.json().regulatoryProfile, /ITU-R Conservative Baseline/);

    const bad = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/v47/rf-link',
      payload: { lat1: 120, lon1: 0, alt1M: 10, lat2: 0, lon2: 0, alt2M: 10 },
    });
    assert.equal(bad.statusCode, 400);
  });

  it('POST /api/v1/pof1/v47/escrow-order returns HTTP 402 with valid WhatsApp URL for POF1_FABRIC and AETHER_NET LPA host', async () => {
    const pof = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/v47/escrow-order',
      payload: { storefront: 'POF1_FABRIC', sku: 'POF1-OMNI-PRO', currency: 'ZAR', jurisdiction: 'ZA', partnerRef: 'PHOENIX-4068' },
    });
    assert.equal(pof.statusCode, 402);
    const pofBody = pof.json();
    assert.equal(pofBody.gateState, 'ESCROW_HOLD');
    assert.match(pofBody.orderId, /^SU-V47-\d{6}$/);
    assert.match(pofBody.lpaActivationString, /^LPA:1\$rsp\.universalconnect\.group\$SU-V47-/);
    assert.match(pofBody.offlineUssdPin, /^\*120\*789\*\d{6}#$/);
    assert.match(pofBody.whatsappSupport, /^https:\/\/wa\.me\/27733777093\?text=/);
    assert.equal(pofBody.partnerRefHashSha256.length, 64);
    assert.equal(pofBody.auditHash.length, 32);

    const aether = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/v47/escrow-order',
      payload: { storefront: 'AETHER_NET', sku: 'ESIM-GLOBAL', currency: 'USD' },
    });
    assert.equal(aether.statusCode, 402);
    assert.match(aether.json().lpaActivationString, /^LPA:1\$rsp\.aether-net\.super\$SU-V47-/);

    const bad = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/v47/escrow-order',
      payload: { storefront: 'UNKNOWN', sku: 'X', currency: 'ZAR' },
    });
    assert.equal(bad.statusCode, 400);
  });

  it('POST /api/v1/pof1/v47/assistant honors all 7 opt-out words with localized AI disclosure and returns 503 without key', async () => {
    for (const word of ['stop', 'unsubscribe', 'opt out', 'opt-out', 'pare', 'arreter', 'stopp']) {
      const res = await server.inject({
        method: 'POST',
        url: '/api/v1/pof1/v47/assistant',
        payload: { prompt: word, jurisdiction: 'EU' },
      });
      assert.equal(res.statusCode, 200);
      const body = res.json();
      assert.equal(body.modelUsed, 'POLICY_ENGINE_IMMEDIATE');
      assert.equal(body.jurisdictionCode, 'EU');
      assert.match(body.aiDisclosure, /EU AI Act Art\. 50|AI Act Art\. 50/);
      assert.deepEqual(body.actions, [{ type: 'OPT_OUT', value: word }]);
    }

    const noKey = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/v47/assistant',
      payload: { prompt: 'Plan a 5.8 GHz link in Phoenix 4068', jurisdiction: 'ZA' },
    });
    assert.equal(noKey.statusCode, 503);
  });

  it('GET /api/v1/pof1/v47/health-matrix reports 6 storefronts, 9 entities, 10 jurisdictions, and honest baselines', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/pof1/v47/health-matrix' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.standaloneStorefronts, 6);
    assert.equal(body.operatingEntities, 9);
    assert.equal(body.jurisdictionsSupported.length, 10);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.fundingStatus, 'TARGET_NOT_SECURED');
    assert.equal(body.fundingTargetZar, 2_500_000);
    assert.equal(body.fundingReceivedZar, 0);
  });
});
