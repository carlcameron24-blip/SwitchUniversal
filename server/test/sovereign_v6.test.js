/**
 * SWITCH UNIVERSAL GROUP — SOVEREIGN MASTER OS v6.0 API TEST SUITE
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

describe('Illuminated-Connect Sovereign Master OS v6.0 API', () => {
  let app;

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  it('GET /api/v1/sovereign/policies returns all 10 policies and opt-out keywords', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/sovereign/policies' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.count, 10);
    assert.ok(body.optOutWords.includes('pare'));
    assert.ok(body.optOutWords.includes('stopp'));
  });

  it('GET /api/v1/sovereign/policies/DE resolves EU GDPR & EU AI Act Art. 50', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/sovereign/policies/DE' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.policy.code, 'EU');
    assert.ok(body.policy.aiDisclosure.includes('EU AI Act'));
  });

  it('GET /api/v1/sovereign/catalog exposes 17 SKUs with zeroFreeTiers=true', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/sovereign/catalog' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.skuCount, 17);
    assert.equal(body.zeroFreeTiers, true);
  });

  it('POST /api/v1/sovereign/activate returns HTTP 402 ESCROW_HOLD when upfront is short', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/sovereign/activate',
      payload: {
        accountId: 'acc-test-1',
        businessName: 'Test Venue',
        countryCode: 'ZA',
        planSku: 'STARTUP_BPO_POD',
        settledUpfrontZar: 500,
      },
    });
    assert.equal(res.statusCode, 402);
    assert.equal(res.json().status, 'ESCROW_HOLD');
  });

  it('POST /api/v1/sovereign/activate succeeds when upfront deposit is cleared', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/sovereign/activate',
      payload: {
        accountId: 'acc-test-2',
        businessName: 'Umhlanga Test Desk',
        countryCode: 'ZA',
        planSku: 'IC_TESLA_DESK_VENUE',
        settledUpfrontZar: 550,
      },
    });
    assert.equal(res.statusCode, 200);
    assert.equal(res.json().activated, true);
    assert.equal(res.json().status, 'ACTIVATED');
  });

  it('POST /api/v1/sovereign/consent/check hashes contact and detects opt-out keywords', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/sovereign/consent/check',
      payload: {
        contact: 'consent-test@example.com',
        countryCode: 'BR',
        messageText: 'Favor pare agora',
      },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.contactHash.length, 64);
    assert.equal(body.optedOut, true);
    assert.equal(body.detectedOptOutKeyword, true);
    assert.ok(body.aiDisclosure.includes('LGPD'));
  });
});
