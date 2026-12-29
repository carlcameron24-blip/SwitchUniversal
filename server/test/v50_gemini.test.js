/**
 * V50 GEMINI FUNCTION-CALLING GATEWAY TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

describe('Switch Universal V50 Gemini Function-Calling Gateway', () => {
  let server;
  let savedKey;

  before(async () => {
    savedKey = process.env.GEMINI_API_KEY;
    delete process.env.GEMINI_API_KEY;
    process.env.NODE_ENV = 'test';
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    if (savedKey !== undefined) process.env.GEMINI_API_KEY = savedKey;
    await server.close();
  });

  it('POST /api/v1/v50/parse-actions extracts and strips [[ACTION:KEY=VALUE]] directives', async () => {
    const res = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/parse-actions',
      payload: { text: 'Order staged [[ACTION:ESCROW=POF1-OMNI-PRO]] ready [[ACTION:JUR=ZA]] now.' },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.cleanText, 'Order staged ready now.');
    assert.deepEqual(body.actions, [
      { type: 'ESCROW', value: 'POF1-OMNI-PRO' },
      { type: 'JUR', value: 'ZA' },
    ]);
  });

  it('POST /api/v1/v50/escrow-order returns HTTP 402 with valid WhatsApp URL, SHA3-512 hash, LPA & USSD PIN', async () => {
    const aether = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/escrow-order',
      payload: { storefront: 'AETHER_NET', sku: 'aether-esim-10g', currency: 'usd', jurisdiction: 'US', partnerRef: 'LAX-01' },
    });
    assert.equal(aether.statusCode, 402);
    const body = aether.json();
    assert.equal(body.gateState, 'ESCROW_HOLD');
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.ok(body.lpaActivationString.startsWith('LPA:1$rsp.aether-net.super$SU-V50-'));
    assert.ok(body.offlineUssdPin.startsWith('*120*789*') && body.offlineUssdPin.endsWith('#'));
    assert.ok(body.whatsappSupport.startsWith('https://wa.me/27733777093?text='));
    assert.equal(body.auditHash.length, 32);

    const other = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/escrow-order',
      payload: { storefront: 'POF1_FABRIC', sku: 'POF1-OMNI-PRO', currency: 'ZAR', jurisdiction: 'ZA' },
    });
    assert.equal(other.statusCode, 402);
    assert.ok(other.json().lpaActivationString.startsWith('LPA:1$rsp.universalconnect.group$SU-V50-'));

    const bad = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/escrow-order',
      payload: { storefront: 'UNKNOWN', sku: 'X', currency: 'ZAR' },
    });
    assert.equal(bad.statusCode, 400);
  });

  it('POST /api/v1/v50/outbound-lead and /route-crm-lead enforce HTTPS portals, SHA-256 hashes, PENDING_CONSENT & bot routing', async () => {
    const out = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/outbound-lead',
      payload: {
        marketCode: 'ZA',
        continent: 'AFRICA',
        jurisdiction: 'ZA',
        currency: 'ZAR',
        sector: 'GOVERNMENT_TENDER',
        organizationName: 'SA National Treasury eTenders',
        publicHttpsPortalUrl: 'https://www.etenders.gov.za/',
        recommendedSku: 'POF1-CARRIER-10G',
        assignedBotId: 'BOT-05',
      },
    });
    assert.equal(out.statusCode, 200);
    const o = out.json();
    assert.equal(o.consentGiven, false);
    assert.equal(o.consentStatus, 'PENDING_CONSENT');
    assert.equal(o.scrapedPersonalData, false);
    assert.equal(o.contactHashSha256.length, 64);
    assert.equal(o.assignedBotId, 'BOT-05');

    const insecure = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/outbound-lead',
      payload: {
        marketCode: 'ZA',
        continent: 'AFRICA',
        jurisdiction: 'ZA',
        currency: 'ZAR',
        sector: 'COMMERCIAL',
        organizationName: 'Insecure Test',
        publicHttpsPortalUrl: 'http://example.com',
        recommendedSku: 'POF1-EDGE-MINI',
        assignedBotId: 'BOT-02',
      },
    });
    assert.equal(insecure.statusCode, 400);

    const crm = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/route-crm-lead',
      payload: {
        continent: 'EUROPE',
        countryCode: 'DE',
        jurisdiction: 'EU',
        sector: 'INDUSTRIAL',
        originType: 'PUBLIC_CORPORATE_PORTAL',
        organizationOrName: 'DE-CIX Industrial Partner',
        contactOrPortalUrl: 'https://www.de-cix.net/',
      },
    });
    assert.equal(crm.statusCode, 200);
    assert.equal(crm.json().consentStatus, 'PENDING_CONSENT');
    assert.equal(crm.json().contactHashSha256.length, 64);
    assert.ok(crm.json().aiDisclosure.includes('EU GDPR'));
  });

  it('POST /api/v1/v50/assistant honors all 7 opt-out words without GEMINI_API_KEY and returns 503 otherwise', async () => {
    for (const w of ['stop', 'unsubscribe', 'opt out', 'opt-out', 'pare', 'arreter', 'stopp']) {
      const res = await server.inject({
        method: 'POST',
        url: '/api/v1/v50/assistant',
        payload: { prompt: w },
      });
      assert.equal(res.statusCode, 200);
      assert.equal(res.json().modelUsed, 'POLICY_ENGINE_IMMEDIATE');
      assert.deepEqual(res.json().actions, [{ type: 'OPT_OUT', value: w }]);
    }

    const empty = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/assistant',
      payload: { prompt: '   ' },
    });
    assert.equal(empty.statusCode, 400);

    const noKey = await server.inject({
      method: 'POST',
      url: '/api/v1/v50/assistant',
      payload: { prompt: 'Generate a POF-1 quote for ZA' },
    });
    assert.equal(noKey.statusCode, 503);
  });
});
