import { describe, it } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

describe('Switch Universal Revenue, Profit & Fast-Cash Accelerator', () => {
  it('GET /api/v1/revenue/summary ranks all 36 streams with velocity tiers and ACTUAL R0.00', async () => {
    const app = await buildServer();
    try {
      const res = await app.inject({ method: 'GET', url: '/api/v1/revenue/summary' });
      assert.equal(res.statusCode, 200);
      const body = res.json();
      assert.equal(body.copyright, '© 2026 Switch Universal Connect Integrated (Pty) Ltd');
      assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
      assert.equal(body.fundingStatus, 'R2,500,000 TARGET_NOT_SECURED');
      assert.equal(body.totalStreams, 36);
      assert.equal(body.totalFastCashSkus, 10);
      assert.equal(body.streams[0].priorityScore >= body.streams[35].priorityScore, true);
      assert.equal(body.playbook30d.length, 3);
      assert.equal(
        body.velocityBreakdown.DAYS_0_7 +
          body.velocityBreakdown.DAYS_8_30 +
          body.velocityBreakdown.DAYS_31_90 +
          body.velocityBreakdown.RD_90_PLUS,
        36
      );
    } finally {
      await app.close();
    }
  });

  it('POST /api/v1/revenue/unit-economics computes exact profit margins and validates inputs', async () => {
    const app = await buildServer();
    try {
      const bad = await app.inject({
        method: 'POST',
        url: '/api/v1/revenue/unit-economics',
        payload: { sku: 'UNKNOWN-SKU', units: 1 },
      });
      assert.equal(bad.statusCode, 400);

      const badDisc = await app.inject({
        method: 'POST',
        url: '/api/v1/revenue/unit-economics',
        payload: { sku: 'BPO-POD-STARTER-5', units: 2, discountPct: 90 },
      });
      assert.equal(badDisc.statusCode, 400);

      const ok = await app.inject({
        method: 'POST',
        url: '/api/v1/revenue/unit-economics',
        payload: { sku: 'BPO-POD-STARTER-5', units: 2, discountPct: 10, resellerCommissionPct: 10, currency: 'USD' },
      });
      assert.equal(ok.statusCode, 200);
      const b = ok.json();
      assert.equal(b.metricType, 'ESTIMATE');
      assert.equal(b.settledActual, 'ACTUAL R0.00');
      assert.equal(b.monthlyGrossRevenueZar, 19998);
      assert.equal(b.monthlyNetRevenueZar, 17998.2);
      assert.equal(b.monthlyDirectCogsZar, 8200);
      assert.equal(b.currency, 'USD');
      assert.equal(b.monthlyNetContributionZar > 0, true);
      assert.equal(b.upfrontEscrowDepositZar, 4998);
    } finally {
      await app.close();
    }
  });

  it('POST /api/v1/revenue/quote issues HTTP 402 escrow quote and blocks spoofed SETTLED_PAID', async () => {
    const app = await buildServer();
    try {
      const created = await app.inject({
        method: 'POST',
        url: '/api/v1/revenue/quote',
        payload: {
          organizationName: 'KZN Logistics Group',
          sku: 'ESIM-GLOBAL-10GB',
          units: 10,
          currency: 'ZAR',
          jurisdictionCode: 'ZA',
        },
      });
      assert.equal(created.statusCode, 201);
      const q = created.json();
      assert.equal(q.httpStatus, 402);
      assert.equal(q.gateState, 'ESCROW_HOLD');
      assert.equal(q.settledActual, 'ACTUAL R0.00');
      assert.equal(q.auditHashSha256.length, 64);
      assert.ok(q.whatsappCloseUrl.startsWith('https://wa.me/'));
      assert.ok(q.offlineUssdPin.startsWith('*120*789*'));

      const spoof = await app.inject({
        method: 'PATCH',
        url: `/api/v1/revenue/quotes/${q.quoteId}/stage`,
        payload: { stage: 'SETTLED_PAID' },
      });
      assert.equal(spoof.statusCode, 403);

      const sent = await app.inject({
        method: 'PATCH',
        url: `/api/v1/revenue/quotes/${q.quoteId}/stage`,
        payload: { stage: 'SENT_TO_BUYER' },
      });
      assert.equal(sent.statusCode, 200);
      assert.equal(sent.json().stage, 'SENT_TO_BUYER');

      const settled = await app.inject({
        method: 'PATCH',
        url: `/api/v1/revenue/quotes/${q.quoteId}/stage`,
        payload: { stage: 'SETTLED_PAID', providerEvidenceRef: 'PAYSTACK_TRX_9928172635' },
      });
      assert.equal(settled.statusCode, 200);
      assert.equal(settled.json().stage, 'SETTLED_PAID');
      assert.equal(settled.json().providerEvidenceRef, 'PAYSTACK_TRX_9928172635');
    } finally {
      await app.close();
    }
  });
});
