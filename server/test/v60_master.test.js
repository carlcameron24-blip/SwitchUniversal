import { describe, it } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

describe('Switch Universal V60 Master Operations Engine', () => {
  it('GET /api/v1/v60/summary reports 6 programs, 36 streams, 115 bots, 4 optical tiers, and ACTUAL R0.00', async () => {
    const app = await buildServer();
    try {
      const res = await app.inject({ method: 'GET', url: '/api/v1/v60/summary' });
      assert.equal(res.statusCode, 200);
      const data = res.json();
      assert.equal(data.copyright, '© 2026 Switch Universal Connect Integrated (Pty) Ltd');
      assert.equal(data.settledRevenueBaseline, 'ACTUAL R0.00');
      assert.equal(data.fundingTarget, 'R2,500,000 TARGET_NOT_SECURED');
      assert.equal(data.counts.v55Programs, 6);
      assert.equal(data.counts.revenueStreams, 36);
      assert.equal(data.counts.superBots, 115);
      assert.equal(data.counts.sbotCount, 50);
      assert.equal(data.counts.fbotCount, 25);
      assert.equal(data.counts.rbotCount, 25);
      assert.equal(data.counts.cbotCount, 15);
      assert.equal(data.counts.opticalTiers, 4);
      assert.equal(data.dualTrackPolicy.founderOutOfPocketCapexZar, 0);
    } finally {
      await app.close();
    }
  });

  it('GET /api/v1/v60/bots, /programs, /revenue-streams, and /optical-tiers preserve compliance gates', async () => {
    const app = await buildServer();
    try {
      const prog = await app.inject({ method: 'GET', url: '/api/v1/v60/programs' });
      assert.equal(prog.json().programs.some((p) => p.id === 'PROG-ACADEMY-CERT'), true);
      assert.equal(prog.json().programs.some((p) => p.id === 'PROG-PQC-COMPLIANCE-SHIELD'), true);

      const streams = await app.inject({ method: 'GET', url: '/api/v1/v60/revenue-streams' });
      assert.equal(streams.json().count, 36);
      assert.equal(streams.json().streams[0].id, 'STR-01');
      assert.equal(streams.json().streams[35].id, 'STR-36');
      assert.equal(streams.json().streams.every((s) => s.settledActual === 'ACTUAL R0.00'), true);

      const cbot = await app.inject({ method: 'GET', url: '/api/v1/v60/bots?swarm=CBOT' });
      assert.equal(cbot.json().filteredCount, 15);
      assert.equal(cbot.json().bots.every((b) => b.consentGate === 'PENDING_CONSENT' && b.scrapedPersonalData === false), true);

      const opt = await app.inject({ method: 'GET', url: '/api/v1/v60/optical-tiers' });
      assert.equal(opt.json().count, 4);
      assert.equal(opt.json().tiers.some((t) => t.sku === 'POF1-100G-QSFP28-DWDM-CORE'), true);
      assert.equal(opt.json().tiers.every((t) => t.preLicensedClaim === false && t.typeApprovalRequired === true), true);
    } finally {
      await app.close();
    }
  });

  it('POST /api/v1/v60/settlement/evaluate enforces Track A HTTP 402 escrow and Track B mandate/token gates', async () => {
    const app = await buildServer();
    try {
      // Track A unpaid -> 402 ESCROW_HOLD
      const aHold = await app.inject({
        method: 'POST',
        url: '/api/v1/v60/settlement/evaluate',
        payload: { track: 'PRE_CLEARED_HTTP_402_ESCROW', itemSku: 'POF1-10G-XGSPON-E-BAND', amountZar: 14999, clearedDepositZar: 0 },
      });
      assert.equal(aHold.statusCode, 402);
      assert.equal(aHold.json().gateState, 'ESCROW_HOLD');

      // Track A cleared -> 200 CLEARED_FOR_DISPATCH
      const aOk = await app.inject({
        method: 'POST',
        url: '/api/v1/v60/settlement/evaluate',
        payload: { track: 'PRE_CLEARED_HTTP_402_ESCROW', itemSku: 'POF1-10G-XGSPON-E-BAND', amountZar: 14999, clearedDepositZar: 14999 },
      });
      assert.equal(aOk.statusCode, 200);
      assert.equal(aOk.json().gateState, 'CLEARED_FOR_DISPATCH');

      // Track B 6-month free promo without mandate -> 402
      const promoHold = await app.inject({
        method: 'POST',
        url: '/api/v1/v60/settlement/evaluate',
        payload: { track: 'PROMO_DEFERRED_6M_FREE_SUBSCRIPTION', itemSku: 'FIBRE-100M', amountZar: 499, mandateVerified: false },
      });
      assert.equal(promoHold.statusCode, 402);
      assert.equal(promoHold.json().postPromoMonthlyZar, 499);

      // Track B Net-30 without token -> 403 HOLD_APPROVAL_REQUIRED
      const netHold = await app.inject({
        method: 'POST',
        url: '/api/v1/v60/settlement/evaluate',
        payload: { track: 'APPROVED_ENTERPRISE_NET30_INVOICE', itemSku: 'BULK-MDU', amountZar: 35000 },
      });
      assert.equal(netHold.statusCode, 403);
      assert.equal(netHold.json().gateState, 'HOLD_APPROVAL_REQUIRED');

      // Track B Net-30 with token -> 200 NET30_APPROVED
      const netOk = await app.inject({
        method: 'POST',
        url: '/api/v1/v60/settlement/evaluate',
        payload: { track: 'APPROVED_ENTERPRISE_NET30_INVOICE', itemSku: 'BULK-MDU', amountZar: 35000, creditApprovalToken: 'FIN-APR-2026-01' },
      });
      assert.equal(netOk.statusCode, 200);
      assert.equal(netOk.json().gateState, 'NET30_APPROVED');
    } finally {
      await app.close();
    }
  });

  it('POST /api/v1/v60/assistant honors all 7 opt-out words and returns 503 when GEMINI_API_KEY is unset', async () => {
    const app = await buildServer();
    const prevKey = process.env.GEMINI_API_KEY;
    delete process.env.GEMINI_API_KEY;
    try {
      for (const word of ['stop', 'unsubscribe', 'opt out', 'opt-out', 'pare', 'arreter', 'stopp']) {
        const res = await app.inject({ method: 'POST', url: '/api/v1/v60/assistant', payload: { prompt: word } });
        assert.equal(res.statusCode, 200);
        assert.equal(res.json().modelUsed, 'POLICY_ENGINE_IMMEDIATE');
      }
      const noKey = await app.inject({ method: 'POST', url: '/api/v1/v60/assistant', payload: { prompt: 'Summarize V60' } });
      assert.equal(noKey.statusCode, 503);
    } finally {
      if (prevKey !== undefined) process.env.GEMINI_API_KEY = prevKey;
      await app.close();
    }
  });
});
