/**
 * AETHER-NeT SUPER (v6) — Integration Test Suite
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { test, describe, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { createHmac } from 'node:crypto';
import { buildServer } from '../dist/server.js';

describe('AETHER-NeT SUPER (v6) — Standalone Group Product API', () => {
  let app;

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  test('GET /api/v1/group/overview includes AETHER_NET_SUPER as 7th operating entity', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/group/overview' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.data.activeOperatingCompanies, 7);
    const codes = body.data.subsidiaries.map((s) => s.code);
    assert.ok(codes.includes('AETHER_NET_SUPER'));
  });

  test('GET /api/v1/aether-net/overview returns SUPER-OS architecture and launch metadata', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/aether-net/overview' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.data.productCode, 'AETHER_NET_SUPER');
    assert.equal(body.data.version, 'v6');
    assert.equal(body.data.popsCount, 4);
    assert.equal(body.data.plansCount, 5);
    assert.equal(body.data.aiSpecialistsCount, 15);
    assert.equal(body.data.utilityRebateMetricLabel, 'PROJECTION');
  });

  test('GET /api/v1/aether-net/pops returns JNB-01, LHR-01, NYC-01, SIN-01', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/aether-net/pops' });
    assert.equal(res.statusCode, 200);
    const codes = res.json().data.map((p) => p.popCode);
    assert.deepEqual(codes, ['JNB-01', 'LHR-01', 'NYC-01', 'SIN-01']);
  });

  test('GET /api/v1/aether-net/plans returns all 5 zero-contract tiered plans', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/aether-net/plans' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.count, 5);
    assert.equal(body.contractPolicy, 'ZERO_CONTRACTS');
    assert.ok(body.data.every((p) => p.contractMonths === 0));
  });

  test('GET /api/utilities alias serves 7-continent Utility Hub providers', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/utilities' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    const continents = new Set(body.data.map((u) => u.continent));
    assert.equal(continents.size, 7);
    assert.equal(body.rebateMetricLabel, 'PROJECTION');
  });

  test('POST /api/utilities enforces HTTP 402 gate when unpaid and computes projected 2.5% rebate', async () => {
    const unpaidRes = await app.inject({
      method: 'POST',
      url: '/api/utilities',
      payload: {
        providerCode: 'ESKOM_ZA',
        meterNumber: '04123456789',
        amount: 400,
        currency: 'ZAR',
        customerEmail: 'buyer@example.co.za',
        paymentConfirmed: false,
      },
    });
    assert.equal(unpaidRes.statusCode, 402);
    const unpaidBody = unpaidRes.json();
    assert.equal(unpaidBody.data.customerFee, 0);
    assert.equal(unpaidBody.data.projectedMerchantRebate, 10);
    assert.equal(unpaidBody.data.rebateMetricLabel, 'PROJECTION');

    const paidRes = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/utilities/order',
      payload: {
        providerCode: 'OCTOPUS_UK',
        meterNumber: 'UK99887766',
        amount: 100,
        currency: 'GBP',
        customerEmail: 'uk@example.co.uk',
        paymentConfirmed: true,
      },
    });
    assert.equal(paidRes.statusCode, 201);
    assert.equal(paidRes.json().data.paymentStatus, 'CONFIRMED_PENDING_AGGREGATOR');
  });

  test('GET /api/v1/aether-net/specialists lists all 15 AI specialists across 4 lines', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/aether-net/specialists' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.count, 15);
    assert.ok(body.data.every((s) => s.isAiPersona === true));

    const custRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/specialists?lineCode=CUST-100' });
    assert.equal(custRes.json().count, 6);
    const clntRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/specialists?lineCode=CLNT-200' });
    assert.equal(clntRes.json().count, 3);
    const partRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/specialists?lineCode=PART-300' });
    assert.equal(partRes.json().count, 2);
    const omniRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/specialists?lineCode=OMNI' });
    assert.equal(omniRes.json().count, 4);
  });

  test('POST /api/super-bot alias creates disclosed AI chat & WebRTC signaling session', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/super-bot',
      payload: {
        prompt: 'Compare SUPER Fibre 1 Gbps Quad-Play vs 10 Gbps Hyper-Fibre',
        specialistId: 'sp-thabo',
        mode: 'WEBRTC_VOICE',
        customerIdentifier: 'alice@example.co.za',
      },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.data.isAiGenerated, true);
    assert.equal(body.data.lineCode, 'CUST-100');
    assert.ok(body.data.webrtcSignalingRef.startsWith('aether-rtc-'));
  });

  test('POST /api/v1/aether-net/referrals/track records 90-day attribution & Stripe cleanup works with HMAC', async () => {
    const refRes = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/referrals/track',
      payload: {
        refCode: 'PARTNER-KZN-01',
        customerIdentifier: 'churn@example.co.za',
        planId: 'aether-fibre-1g-quad',
        commissionRatePct: 20,
      },
    });
    assert.equal(refRes.statusCode, 201);
    assert.equal(refRes.json().data.attributionWindowDays, 90);
    assert.equal(refRes.json().data.estimatedMonthlyCommissionZar, 279.8);

    // Without secret configured -> 503 BLOCKED_CREDENTIALS_REQUIRED
    const blockedRes = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/webhooks/stripe',
      payload: { type: 'customer.subscription.deleted' },
    });
    assert.equal(blockedRes.statusCode, 503);

    // With secret & valid HMAC -> 200 and cleans up referral
    const prevSecret = process.env.STRIPE_WEBHOOK_SECRET;
    process.env.STRIPE_WEBHOOK_SECRET = 'test_aether_stripe_secret';
    try {
      const payload = {
        type: 'customer.subscription.deleted',
        data: { customerEmail: 'churn@example.co.za' },
      };
      const sig = createHmac('sha256', 'test_aether_stripe_secret')
        .update(JSON.stringify(payload))
        .digest('hex');

      const webhookRes = await app.inject({
        method: 'POST',
        url: '/api/v1/aether-net/webhooks/stripe',
        headers: { 'stripe-signature': sig },
        payload,
      });
      assert.equal(webhookRes.statusCode, 200);
      assert.equal(webhookRes.json().referralsCleaned, 1);
    } finally {
      if (prevSecret === undefined) delete process.env.STRIPE_WEBHOOK_SECRET;
      else process.env.STRIPE_WEBHOOK_SECRET = prevSecret;
    }
  });

  test('GET /api/v1/aether-net/automation/status reports honest adapter readiness', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/aether-net/automation/status' });
    assert.equal(res.statusCode, 200);
    assert.equal(res.json().count, 6);
  });

  test('GET /api/v1/aether-net/revenue/streams lists 18 PROJECTION streams with R0 ACTUAL', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/aether-net/revenue/streams' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.count, 18);
    assert.equal(body.actualSettledZar, 0);
    assert.equal(body.actualMetricLabel, 'ACTUAL');
    assert.equal(body.metricLabel, 'PROJECTION');
    assert.ok(body.data.every((s) => s.metricLabel === 'PROJECTION'));

    const entRes = await app.inject({
      method: 'GET',
      url: '/api/v1/aether-net/revenue/streams?category=ENTERPRISE',
    });
    assert.ok(entRes.json().count >= 4);
  });

  test('POST /api/v1/aether-net/revenue/simulate computes multi-currency MRR, ARR & blended ARPU', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/revenue/simulate',
      payload: {
        activeSubscribers: 10000,
        avgUtilitySpendZar: 1500,
        b2bTenants: 25,
        activePartners: 120,
        fastTvDailyHours: 2.5,
        currency: 'USD',
      },
    });
    assert.equal(res.statusCode, 200);
    const data = res.json().data;
    assert.equal(data.currency, 'USD');
    assert.equal(data.actualSettledZar, 0);
    assert.equal(data.projectionMetricLabel, 'PROJECTION');
    assert.equal(data.streams.length, 18);
    assert.ok(data.projectedMrrZar > 1000000);
    assert.equal(Number((data.projectedMrrZar * 12).toFixed(2)), data.projectedArrZar);
    assert.ok(data.projectedMrrDisplay < data.projectedMrrZar); // USD numeric < ZAR numeric

    const snapRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/revenue/snapshots' });
    assert.equal(snapRes.statusCode, 200);
    assert.ok(snapRes.json().count >= 1);
  });

  test('POST /api/v1/aether-net/revenue/forecast-12m computes compounding Conservative/Base/Hypergrowth curves', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/revenue/forecast-12m',
      payload: { activeSubscribers: 2500, b2bTenants: 12, currency: 'GBP' },
    });
    assert.equal(res.statusCode, 200);
    const data = res.json().data;
    assert.equal(data.currency, 'GBP');
    assert.equal(data.actualSettledZar, 0);
    assert.equal(data.scenarios.length, 3);
    const [cons, base, hyper] = data.scenarios;
    assert.equal(cons.points.length, 12);
    assert.ok(hyper.month12MrrZar > base.month12MrrZar);
    assert.ok(base.month12MrrZar > cons.month12MrrZar);
  });

  test('GET /api/v1/aether-net/revenue/export returns CSV projection table & readiness reports missing keys honestly', async () => {
    const csvRes = await app.inject({
      method: 'GET',
      url: '/api/v1/aether-net/revenue/export?activeSubscribers=5000&currency=ZAR',
    });
    assert.equal(csvRes.statusCode, 200);
    assert.ok(csvRes.headers['content-type'].includes('text/csv'));
    const lines = csvRes.body.trim().split('\n');
    assert.equal(lines.length, 19); // header + 18 streams
    assert.ok(lines[0].includes('actual_settled_zar'));

    const readyRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/autopilot/readiness' });
    assert.equal(readyRes.statusCode, 200);
    const report = readyRes.json().data;
    assert.equal(report.totalStreams, 18);
    assert.equal(report.totalPlaybooksCount, 9);
    assert.equal(report.actualSettledZar, 0);
    assert.ok(report.readinessScorePct >= 0 && report.readinessScorePct <= 100);
  });

  test('Autopilot playbooks list, toggle, and execute DRY_RUN_ONLY evaluation safely', async () => {
    const listRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/autopilot/playbooks' });
    assert.equal(listRes.statusCode, 200);
    assert.equal(listRes.json().count, 9);

    await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/autopilot/playbooks/pb-quota-upgrade/toggle',
      payload: { isEnabled: true },
    });
    const toggleEdge = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/autopilot/playbooks/pb-edge-cdn/toggle',
      payload: { isEnabled: true },
    });
    assert.equal(toggleEdge.statusCode, 200);
    assert.equal(toggleEdge.json().data.isEnabled, true);

    const evalRes = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/autopilot/evaluate',
      payload: {
        freeTierUsageGb: 55,
        subscriptionCancelled: true,
        daysSinceLastUtilityToken: 29,
        wanLinkFlaps7d: 3,
        partnerPaidSubs90d: 14,
        switchGptQuotaPct: 88,
        upcomingTripDays: 2,
        blockedTrackers7d: 400,
        monthlyEgressGb: 1200,
      },
    });
    assert.equal(evalRes.statusCode, 200);
    const evalBody = evalRes.json();
    assert.equal(evalBody.executionMode, 'DRY_RUN_ONLY');
    assert.equal(evalBody.triggeredCount, 9);
  });

  test('POST /api/v1/aether-net/revenue/pnl models demand realization, marketing CAC/LTV & regulatory costs honestly', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/revenue/pnl',
      payload: {
        activeSubscribers: 2500,
        avgUtilitySpendZar: 1200,
        b2bTenants: 12,
        activePartners: 60,
        fastTvDailyHours: 2.2,
        currency: 'ZAR',
        demandRealizationPct: 65,
        monthlyMarketingSpendZar: 180000,
        blendedCacZar: 420,
        monthlyChurnPct: 2.5,
        includeGlobalRegReserve: true,
      },
    });
    assert.equal(res.statusCode, 200);
    const data = res.json().data;
    assert.equal(data.actualSettledZar, 0);
    assert.equal(data.liveDemandTelemetry.metricLabel, 'ACTUAL');
    assert.equal(data.costMetricLabel, 'ESTIMATE');
    assert.equal(data.projectionMetricLabel, 'PROJECTION');
    assert.ok(data.demandAdjustedMrrZar < data.grossCapacityMrrZar);
    assert.ok(data.totalRegulatoryComplianceZar > 70000);
    assert.ok(data.totalInfraOpsZar > 50000);
    assert.equal(data.costLines.length, 9);
    assert.ok(data.ltvToCacRatio > 0);
    assert.ok(data.breakEvenSubscribers > 0);
  });

  test('Global corporate partner portals list, validate https, update stage, and export CSV safely', async () => {
    const listRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/prospects' });
    assert.equal(listRes.statusCode, 200);
    const body = listRes.json();
    assert.equal(body.count, 18);
    assert.ok(body.data.every((p) => p.sourceType === 'PUBLIC_CORPORATE_PORTAL'));
    assert.ok(body.data.every((p) => p.outreachStatus === 'OUTREACH_NOT_SENT'));

    const africaRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/prospects?region=Africa' });
    assert.equal(africaRes.json().count, 5);

    const badRes = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/prospects',
      payload: { organization: 'Test ISP', country: 'SA', officialWebsite: 'http://insecure.example' },
    });
    assert.equal(badRes.statusCode, 400);

    const addRes = await app.inject({
      method: 'POST',
      url: '/api/v1/aether-net/prospects',
      payload: {
        organization: 'Example Fibre Partner',
        country: 'Kenya',
        region: 'Africa',
        category: 'WHOLESALE_FIBRE_ISP',
        officialWebsite: 'https://www.example.co.ke/',
      },
    });
    assert.equal(addRes.statusCode, 201);
    const createdId = addRes.json().data.id;

    const patchRes = await app.inject({
      method: 'PATCH',
      url: `/api/v1/aether-net/prospects/${createdId}/status`,
      payload: { stage: 'PORTAL_APPLICATION_SUBMITTED' },
    });
    assert.equal(patchRes.statusCode, 200);
    assert.equal(patchRes.json().data.outreachStatus, 'APPLICATION_LOGGED');

    const csvRes = await app.inject({ method: 'GET', url: '/api/v1/aether-net/prospects/export' });
    assert.equal(csvRes.statusCode, 200);
    assert.ok(csvRes.headers['content-type'].includes('text/csv'));
    assert.ok(csvRes.body.includes('https://za.liquid.tech/'));
  });
});


