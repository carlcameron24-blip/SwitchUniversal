/**
 * SWITCH UNIVERSAL GROUP — V46 GEMINI ORCHESTRATOR & CINEMA TEST SUITE
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

describe('Switch Universal V46 Gemini & Cinema Routes', () => {
  let app;

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  it('POST /api/v1/v46/parse-actions extracts and strips [[ACTION:KEY=VALUE]] directives', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/v46/parse-actions',
      payload: {
        text: 'Order queued [[ ACTION : STOREFRONT = AETHER_NET ]] cleanly [[ACTION:SKU=ESIM-GLOBAL]].',
      },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.actions.length, 2);
    assert.deepEqual(body.actions[0], { type: 'STOREFRONT', value: 'AETHER_NET' });
    assert.deepEqual(body.actions[1], { type: 'SKU', value: 'ESIM-GLOBAL' });
    assert.equal(body.cleanText.includes('ACTION'), false);
    assert.equal(body.copyright, '© 2026 Switch Universal Connect Integrated (Pty) Ltd');
  });

  it('POST /api/v1/v46/escrow-order returns HTTP 402 with AETHER_NET LPA host and valid WhatsApp URL', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/v46/escrow-order',
      payload: {
        storefront: 'AETHER_NET',
        sku: 'esim-global-10g',
        currency: 'usd',
        jurisdiction: 'eu',
        partnerRef: 'EU-NOC-01',
      },
    });
    assert.equal(res.statusCode, 402);
    const body = res.json();
    assert.equal(body.gateState, 'ESCROW_HOLD');
    assert.equal(body.httpStatus, 402);
    assert.ok(body.lpaActivationString.startsWith('LPA:1$rsp.aether-net.super$SU-V46-'));
    assert.ok(body.whatsappSupport.startsWith('https://wa.me/27733777093?text='));
    assert.ok(body.offlineUssdPin.startsWith('*120*789*'));
    assert.equal(body.auditHash.length, 32);
  });

  it('POST /api/v1/v46/escrow-order uses rsp.universalconnect.group for other storefronts', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/v46/escrow-order',
      payload: {
        storefront: 'ILLUMINATED_CONNECT',
        sku: 'STARTUP_BPO_POD',
        currency: 'ZAR',
      },
    });
    assert.equal(res.statusCode, 402);
    const body = res.json();
    assert.ok(body.lpaActivationString.startsWith('LPA:1$rsp.universalconnect.group$SU-V46-'));
  });

  it('GET /api/v1/v46/cinema-chapters/5 returns Matrix GPT chapter prompt and falls back cleanly', async () => {
    const ch5 = await app.inject({ method: 'GET', url: '/api/v1/v46/cinema-chapters/5' });
    assert.equal(ch5.statusCode, 200);
    assert.ok(ch5.json().title.includes('Matrix GPT'));
    assert.ok(ch5.json().storefrontUrl.endsWith('/matrix-gpt.html'));

    const invalid = await app.inject({ method: 'GET', url: '/api/v1/v46/cinema-chapters/99' });
    assert.equal(invalid.statusCode, 200);
    assert.equal(invalid.json().chapterNumber, 1);
  });

  it('POST /api/v1/v46/assistant immediately honors all 7 multi-language opt-out keywords without calling Gemini', async () => {
    for (const word of ['stop', 'unsubscribe', 'opt out', 'opt-out', 'pare', 'arreter', 'stopp']) {
      const res = await app.inject({
        method: 'POST',
        url: '/api/v1/v46/assistant',
        payload: { prompt: `  ${word.toUpperCase()}  ` },
      });
      assert.equal(res.statusCode, 200);
      const body = res.json();
      assert.equal(body.modelUsed, 'POLICY_ENGINE_IMMEDIATE');
      assert.deepEqual(body.actions, [{ type: 'OPT_OUT', value: word }]);
    }
  });

  it('POST /api/v1/v46/escrow-order rejects invalid storefront or missing SKU with HTTP 400', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/v46/escrow-order',
      payload: { storefront: 'UNKNOWN_STORE', sku: '', currency: 'ZAR' },
    });
    assert.equal(res.statusCode, 400);
  });

  it('POST /api/v1/v46/assistant rejects empty prompt with HTTP 400 and returns 503 when GEMINI_API_KEY is unset', async () => {
    const emptyRes = await app.inject({
      method: 'POST',
      url: '/api/v1/v46/assistant',
      payload: { prompt: '   ' },
    });
    assert.equal(emptyRes.statusCode, 400);

    const prevKey = process.env.GEMINI_API_KEY;
    delete process.env.GEMINI_API_KEY;
    try {
      const noKeyRes = await app.inject({
        method: 'POST',
        url: '/api/v1/v46/assistant',
        payload: { prompt: 'Explain Switch Universal CORE fibre tiers.' },
      });
      assert.equal(noKeyRes.statusCode, 503);
      assert.ok(noKeyRes.json().message.includes('GEMINI_API_KEY'));
    } finally {
      if (prevKey !== undefined) process.env.GEMINI_API_KEY = prevKey;
    }
  });

  it('GET /api/v1/v46/cinema-chapters returns all 5 chapters with exclusive copyright', async () => {
    for (let ch = 1; ch <= 5; ch++) {
      const res = await app.inject({ method: 'GET', url: `/api/v1/v46/cinema-chapters/${ch}` });
      assert.equal(res.statusCode, 200);
      const body = res.json();
      assert.equal(body.chapterNumber, ch);
      assert.equal(body.copyright, '© 2026 Switch Universal Connect Integrated (Pty) Ltd');
      assert.ok(body.veosoraPrompt.length > 20);
    }
  });
});
