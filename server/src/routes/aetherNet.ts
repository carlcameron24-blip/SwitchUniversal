/**
 * AETHER-NeT SUPER (v6) — FASTIFY API ROUTES
 * Standalone Product of Switch Universal Group
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 *
 * Non-custodial governance:
 * - Zero custody of customer funds; Utility Hub routes to authorized aggregators only.
 * - Projected rebates (2.5%) and <10ms failover targets are labeled PROJECTION.
 * - All 15 AI Specialists disclose isAiGenerated: true.
 * - Live Stripe/Resend/STS/WebRTC keys remain strictly server-side.
 */

import type { FastifyPluginAsync } from 'fastify';
import { createHmac, timingSafeEqual } from 'node:crypto';
import { store } from '../db/inMemoryStore.js';
import type { AetherNetLineCode } from '../types/index.js';

export const aetherNetRoutes: FastifyPluginAsync = async (fastify) => {
  // 1. Product Overview & SUPER-OS Architecture
  fastify.get('/api/v1/aether-net/overview', async (_request, reply) => {
    return reply.send({
      success: true,
      data: store.getAetherNetOverview(),
    });
  });

  // 2. Regional PoPs (JNB-01, LHR-01, NYC-01, SIN-01)
  fastify.get('/api/v1/aether-net/pops', async (_request, reply) => {
    const pops = store.getAetherNetPops();
    return reply.send({
      success: true,
      count: pops.length,
      metricLabel: 'PROJECTION',
      data: pops,
    });
  });

  // 3. Tiered Zero-Contract Plans (ZAR / USD / GBP)
  fastify.get('/api/v1/aether-net/plans', async (_request, reply) => {
    const plans = store.getAetherNetPlans();
    return reply.send({
      success: true,
      count: plans.length,
      contractPolicy: 'ZERO_CONTRACTS',
      currencies: ['ZAR', 'USD', 'GBP'],
      data: plans,
    });
  });

  // 4. 7-Continent Utility Hub (/api/v1/aether-net/utilities & /api/utilities alias)
  const listUtilitiesHandler = async (
    request: { query: unknown },
    reply: { send: (payload: unknown) => unknown }
  ) => {
    const { continent } = (request.query || {}) as { continent?: string };
    const providers = store.getAetherNetUtilityProviders(continent);
    return reply.send({
      success: true,
      count: providers.length,
      customerFeePolicy: '0% customer fee (non-custodial authorized-aggregator routing)',
      rebateMetricLabel: 'PROJECTION',
      data: providers,
    });
  };

  fastify.get('/api/v1/aether-net/utilities', listUtilitiesHandler);
  fastify.get('/api/utilities', listUtilitiesHandler);

  const createUtilityOrderHandler = async (
    request: { body: unknown; ip: string },
    reply: { status: (code: number) => { send: (payload: unknown) => unknown }; send: (payload: unknown) => unknown }
  ) => {
    const body = (request.body || {}) as {
      providerCode?: string;
      meterNumber?: string;
      amount?: number;
      currency?: 'ZAR' | 'USD' | 'GBP';
      customerEmail?: string;
      paymentConfirmed?: boolean;
    };

    if (!body.providerCode || !body.meterNumber || !body.amount || !body.customerEmail) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'providerCode, meterNumber, amount, and customerEmail are required.',
      });
    }

    if (typeof body.amount !== 'number' || body.amount <= 0) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'amount must be a positive number.',
      });
    }

    const currency = body.currency && ['ZAR', 'USD', 'GBP'].includes(body.currency)
      ? body.currency
      : 'ZAR';

    const provider = store
      .getAetherNetUtilityProviders()
      .find((p) => p.code.toLowerCase() === body.providerCode!.toLowerCase());

    if (!provider) {
      return reply.status(404).send({
        error: 'Not Found',
        message: `Utility provider ${body.providerCode} not found in 7-continent directory.`,
      });
    }

    const projectedRebate = Number(((body.amount * provider.targetMerchantRebatePct) / 100).toFixed(2));
    const order = store.createAetherNetUtilityOrder({
      providerCode: provider.code,
      providerName: provider.name,
      meterNumber: body.meterNumber.trim(),
      amount: body.amount,
      currency,
      customerEmail: body.customerEmail.toLowerCase().trim(),
      customerFee: 0,
      projectedMerchantRebate: projectedRebate,
      rebateMetricLabel: 'PROJECTION',
      paymentStatus: body.paymentConfirmed ? 'CONFIRMED_PENDING_AGGREGATOR' : 'AWAITING_PAYMENT',
      custodyNotice:
        'Non-custodial utility orchestration only: Switch Universal does not hold customer funds or issue STS tokens directly without an authorized aggregator.',
    });

    store.recordAudit({
      userId: order.customerEmail,
      userRole: 'CUSTOMER',
      action: 'AETHER_NET_UTILITY_INTENT_CREATED',
      entityType: 'AETHER_NET_UTILITY_ORDER',
      entityId: order.id,
      details: {
        providerCode: order.providerCode,
        amount: order.amount,
        currency: order.currency,
        paymentStatus: order.paymentStatus,
      },
      ipAddress: request.ip,
    });

    if (!body.paymentConfirmed) {
      return reply.status(402).send({
        error: 'Payment Required',
        statusCode: 402,
        message: 'Clear payment via an authorized aggregator rail before STS token fulfillment.',
        data: order,
      });
    }

    return reply.status(201).send({
      success: true,
      message: 'Utility intent recorded pending authorized STS aggregator execution.',
      data: order,
    });
  };

  fastify.post('/api/v1/aether-net/utilities/order', createUtilityOrderHandler);
  fastify.post('/api/utilities', createUtilityOrderHandler);

  // 5. 15 Humanized 24/7 AI Specialists + SuperBot & WebRTC Signaling
  fastify.get('/api/v1/aether-net/specialists', async (request, reply) => {
    const { lineCode } = (request.query || {}) as { lineCode?: AetherNetLineCode };
    const specialists = store.getAetherNetSpecialists(lineCode);
    return reply.send({
      success: true,
      count: specialists.length,
      lines: ['CUST-100', 'CLNT-200', 'PART-300', 'OMNI'],
      aiDisclosure:
        'All 15 AETHER-NeT SUPER specialists are disclosed AI personas supporting 24/7 triage and routing.',
      data: specialists,
    });
  });

  const superBotHandler = async (
    request: { body: unknown; ip: string },
    reply: { status: (code: number) => { send: (payload: unknown) => unknown }; send: (payload: unknown) => unknown }
  ) => {
    const body = (request.body || {}) as {
      prompt?: string;
      specialistId?: string;
      lineCode?: AetherNetLineCode;
      customerIdentifier?: string;
      mode?: 'CHAT' | 'WEBRTC_VOICE';
    };

    if (!body.prompt || body.prompt.trim().length === 0) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'prompt is required and cannot be empty.',
      });
    }

    const allSpecialists = store.getAetherNetSpecialists();
    const specialist =
      allSpecialists.find((s) => s.id === body.specialistId || s.codeName === body.specialistId) ||
      allSpecialists.find((s) => body.lineCode && s.lineCode === body.lineCode) ||
      allSpecialists[0];

    const mode: 'CHAT' | 'WEBRTC_VOICE' = body.mode === 'WEBRTC_VOICE' ? 'WEBRTC_VOICE' : 'CHAT';
    const webrtcSignalingRef =
      mode === 'WEBRTC_VOICE' ? `aether-rtc-${Date.now().toString(36)}` : undefined;
    const voiceStatus = process.env.AETHER_NET_WEBRTC_STUN_URL
      ? 'ADAPTER_READY'
      : 'BLOCKED_CREDENTIALS_REQUIRED';

    const responseText = `[AETHER-NeT SUPER • ${specialist.displayName} (${specialist.codeName} / ${specialist.lineCode})]
Request received: "${body.prompt.trim().slice(0, 140)}"

Architectural routing summary:
• Specialty: ${specialist.specialty}
• Core stack: OpenWrt + MPTCP + WireGuard + CAKE SQM + BIRD2 BGP Anycast
• Active PoPs (Spec): JNB-01, LHR-01, NYC-01, SIN-01
${webrtcSignalingRef ? `• WebRTC Signaling Ref: ${webrtcSignalingRef} (${voiceStatus} — no simulated live PSTN call)` : '• Channel: Text session (WebRTC voice signaling available)'}
• Disclosure: AI-generated response — © 2026 Switch Universal Connect Integrated (Pty) Ltd`;

    const session = store.recordAetherNetBotSession({
      specialistId: specialist.id,
      specialistName: `${specialist.displayName} (${specialist.codeName})`,
      lineCode: specialist.lineCode,
      customerIdentifier: body.customerIdentifier || 'anonymous_visitor',
      mode,
      webrtcSignalingRef,
      voiceStatus,
      isAiGenerated: true,
      aiDisclosure: specialist.disclosureText,
      lastPrompt: body.prompt.trim(),
      lastResponse: responseText,
    });

    return reply.send({
      success: true,
      data: session,
    });
  };

  fastify.post('/api/v1/aether-net/super-bot', superBotHandler);
  fastify.post('/api/super-bot', superBotHandler);

  // 6. 90-Day ?ref= Partner Attribution & Recurring Commissions
  fastify.post('/api/v1/aether-net/referrals/track', async (request, reply) => {
    const body = (request.body || {}) as {
      refCode?: string;
      partnerId?: string;
      customerIdentifier?: string;
      planId?: string;
      commissionRatePct?: number;
    };

    if (!body.refCode || !body.customerIdentifier || !body.planId) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'refCode, customerIdentifier, and planId are required.',
      });
    }

    const plan = store.getAetherNetPlans().find((p) => p.id === body.planId || p.sku === body.planId);
    if (!plan) {
      return reply.status(404).send({
        error: 'Not Found',
        message: `AETHER-NeT SUPER plan ${body.planId} not found.`,
      });
    }

    const ratePct =
      typeof body.commissionRatePct === 'number' && body.commissionRatePct >= 0 && body.commissionRatePct <= 50
        ? body.commissionRatePct
        : 15;
    const attributionWindowDays = 90;
    const expiresAt = new Date(Date.now() + attributionWindowDays * 86400000).toISOString();
    const estimatedMonthlyCommissionZar = Number(((plan.monthlyZar * ratePct) / 100).toFixed(2));

    const referral = store.recordAetherNetReferral({
      refCode: body.refCode.trim(),
      partnerId: body.partnerId,
      customerIdentifier: body.customerIdentifier.trim(),
      planId: plan.id,
      attributionWindowDays,
      expiresAt,
      recurringCommissionRatePct: ratePct,
      estimatedMonthlyCommissionZar,
      metricLabel: 'ESTIMATE',
      status: 'ATTRIBUTED_PENDING_PAYMENT',
    });

    store.recordAudit({
      userId: referral.customerIdentifier,
      userRole: 'PARTNER',
      action: 'AETHER_NET_REFERRAL_ATTRIBUTED',
      entityType: 'AETHER_NET_REFERRAL',
      entityId: referral.id,
      details: { refCode: referral.refCode, planId: plan.id, windowDays: 90 },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: '90-day partner referral attribution recorded.',
      data: referral,
    });
  });

  fastify.get('/api/v1/aether-net/referrals', async (request, reply) => {
    const { refCode } = (request.query || {}) as { refCode?: string };
    const referrals = store.getAetherNetReferrals(refCode);
    return reply.send({
      success: true,
      count: referrals.length,
      data: referrals,
    });
  });

  // 7. Automation Adapters Status & Stripe Webhook Gate
  fastify.get('/api/v1/aether-net/automation/status', async (_request, reply) => {
    const adapters = store.getAetherNetAutomationAdapters();
    return reply.send({
      success: true,
      count: adapters.length,
      governanceNotice:
        'Adapters requiring external credentials remain flagged BLOCKED_CREDENTIALS_REQUIRED until server secrets are configured.',
      data: adapters,
    });
  });

  fastify.post('/api/v1/aether-net/webhooks/stripe', async (request, reply) => {
    const webhookSecret = process.env.STRIPE_WEBHOOK_SECRET;
    if (!webhookSecret) {
      return reply.status(503).send({
        error: 'Service Unavailable',
        status: 'BLOCKED_CREDENTIALS_REQUIRED',
        message: 'STRIPE_WEBHOOK_SECRET is not configured on the server.',
      });
    }

    const signatureHeader = request.headers['stripe-signature'];
    const rawBody = JSON.stringify(request.body || {});
    if (typeof signatureHeader !== 'string' || signatureHeader.length === 0) {
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'Missing stripe-signature header.',
      });
    }

    const expected = createHmac('sha256', webhookSecret).update(rawBody).digest('hex');
    const providedBuf = Buffer.from(signatureHeader, 'utf8');
    const expectedBuf = Buffer.from(expected, 'utf8');
    if (providedBuf.length !== expectedBuf.length || !timingSafeEqual(providedBuf, expectedBuf)) {
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'Invalid Stripe webhook HMAC signature.',
      });
    }

    const event = (request.body || {}) as {
      type?: string;
      data?: { customerEmail?: string; planId?: string };
    };

    if (event.type === 'customer.subscription.deleted' && event.data?.customerEmail) {
      const cleaned = store.cancelAetherNetReferralsByCustomer(event.data.customerEmail);
      return reply.send({
        success: true,
        handledEvent: event.type,
        referralsCleaned: cleaned,
      });
    }

    return reply.send({
      success: true,
      handledEvent: event.type || 'unknown',
      provisioningStatus: 'QUEUED_PENDING_WIREGUARD_CTRL',
    });
  });

  // 8. v7 Autopilot Revenue Streams (12 Streams) & Unit-Economics Simulator
  fastify.get('/api/v1/aether-net/revenue/streams', async (request, reply) => {
    const { category } = (request.query || {}) as { category?: string };
    const allowed = [
      'SUBSCRIPTIONS',
      'UTILITIES',
      'ADS_AND_MESH',
      'ENTERPRISE',
      'AI_AND_API',
      'COMMERCE_REFERRALS',
    ];
    const validCat = category && allowed.includes(category.toUpperCase())
      ? (category.toUpperCase() as
          | 'SUBSCRIPTIONS'
          | 'UTILITIES'
          | 'ADS_AND_MESH'
          | 'ENTERPRISE'
          | 'AI_AND_API'
          | 'COMMERCE_REFERRALS')
      : undefined;

    const streams = store.getAetherNetRevenueStreams(validCat);
    return reply.send({
      success: true,
      count: streams.length,
      metricLabel: 'PROJECTION',
      actualSettledZar: 0,
      actualMetricLabel: 'ACTUAL',
      data: streams,
    });
  });

  fastify.post('/api/v1/aether-net/revenue/simulate', async (request, reply) => {
    const body = (request.body || {}) as {
      activeSubscribers?: number;
      avgUtilitySpendZar?: number;
      b2bTenants?: number;
      activePartners?: number;
      fastTvDailyHours?: number;
      currency?: 'ZAR' | 'USD' | 'GBP';
    };

    const result = store.runAetherNetRevenueSimulation(body);
    return reply.send({
      success: true,
      data: result,
    });
  });

  fastify.get('/api/v1/aether-net/autopilot/playbooks', async (_request, reply) => {
    const playbooks = store.getAetherNetPlaybooks();
    return reply.send({
      success: true,
      count: playbooks.length,
      executionMode: 'DRY_RUN_UNTIL_CREDENTIALS_VERIFIED',
      data: playbooks,
    });
  });

  fastify.post('/api/v1/aether-net/autopilot/playbooks/:id/toggle', async (request, reply) => {
    const { id } = request.params as { id: string };
    const body = (request.body || {}) as { isEnabled?: boolean };
    const updated = store.toggleAetherNetPlaybook(id, body.isEnabled);
    if (!updated) {
      return reply.status(404).send({
        error: 'Not Found',
        message: `Autopilot playbook ${id} not found.`,
      });
    }

    store.recordAudit({
      userRole: 'OPERATOR',
      action: 'AETHER_NET_PLAYBOOK_TOGGLED',
      entityType: 'AETHER_NET_PLAYBOOK',
      entityId: updated.id,
      details: { playbookCode: updated.playbookCode, isEnabled: updated.isEnabled },
      ipAddress: request.ip,
    });

    return reply.send({
      success: true,
      data: updated,
    });
  });

  fastify.get('/api/v1/aether-net/revenue/snapshots', async (_request, reply) => {
    const snapshots = store.getAetherNetYieldSnapshots();
    return reply.send({
      success: true,
      count: snapshots.length,
      metricLabel: 'PROJECTION',
      actualSettledZar: 0,
      data: snapshots,
    });
  });

  fastify.post('/api/v1/aether-net/revenue/forecast-12m', async (request, reply) => {
    const body = (request.body || {}) as {
      activeSubscribers?: number;
      avgUtilitySpendZar?: number;
      b2bTenants?: number;
      activePartners?: number;
      fastTvDailyHours?: number;
      currency?: 'ZAR' | 'USD' | 'GBP';
    };

    const forecast = store.getAetherNet12MonthForecast(body);
    return reply.send({
      success: true,
      data: forecast,
    });
  });

  fastify.get('/api/v1/aether-net/revenue/export', async (request, reply) => {
    const q = (request.query || {}) as {
      activeSubscribers?: string;
      avgUtilitySpendZar?: string;
      b2bTenants?: string;
      activePartners?: string;
      fastTvDailyHours?: string;
      currency?: 'ZAR' | 'USD' | 'GBP';
    };
    const csv = store.exportAetherNetRevenueCsv({
      activeSubscribers: q.activeSubscribers ? Number(q.activeSubscribers) : undefined,
      avgUtilitySpendZar: q.avgUtilitySpendZar ? Number(q.avgUtilitySpendZar) : undefined,
      b2bTenants: q.b2bTenants ? Number(q.b2bTenants) : undefined,
      activePartners: q.activePartners ? Number(q.activePartners) : undefined,
      fastTvDailyHours: q.fastTvDailyHours ? Number(q.fastTvDailyHours) : undefined,
      currency: q.currency,
    });
    return reply
      .header('Content-Type', 'text/csv; charset=utf-8')
      .header('Content-Disposition', 'attachment; filename="aether-net-autopilot-projections.csv"')
      .send(csv);
  });

  fastify.post('/api/v1/aether-net/revenue/pnl', async (request, reply) => {
    const body = (request.body || {}) as {
      activeSubscribers?: number;
      avgUtilitySpendZar?: number;
      b2bTenants?: number;
      activePartners?: number;
      fastTvDailyHours?: number;
      currency?: 'ZAR' | 'USD' | 'GBP';
      demandRealizationPct?: number;
      monthlyMarketingSpendZar?: number;
      blendedCacZar?: number;
      monthlyChurnPct?: number;
      includeGlobalRegReserve?: boolean;
    };

    const pnl = store.getAetherNetPnl(body);
    return reply.send({
      success: true,
      data: pnl,
    });
  });

  fastify.get('/api/v1/aether-net/autopilot/readiness', async (_request, reply) => {
    const report = store.getAetherNetReadinessReport();
    return reply.send({
      success: true,
      data: report,
    });
  });

  fastify.post('/api/v1/aether-net/autopilot/evaluate', async (request, reply) => {
    const body = (request.body || {}) as {
      freeTierUsageGb?: number;
      subscriptionCancelled?: boolean;
      daysSinceLastUtilityToken?: number;
      wanLinkFlaps7d?: number;
      partnerPaidSubs90d?: number;
      switchGptQuotaPct?: number;
      upcomingTripDays?: number;
      blockedTrackers7d?: number;
      monthlyEgressGb?: number;
    };

    const triggered = store.evaluateAetherNetPlaybooks(body);
    return reply.send({
      success: true,
      executionMode: 'DRY_RUN_ONLY',
      governanceNotice: 'Dry-run evaluation never sends live emails, charges cards, or mutates carrier routes.',
      triggeredCount: triggered.length,
      data: triggered,
    });
  });

  // 9. Global Verified Public Corporate Partner Portal Directory (POPIA/GDPR Safe)
  fastify.get('/api/v1/aether-net/prospects', async (request, reply) => {
    const { region, category } = (request.query || {}) as {
      region?: string;
      category?: string;
    };
    const list = store.getAetherGlobalProspects(
      region as
        | 'Africa'
        | 'Europe'
        | 'North America'
        | 'Latin America'
        | 'Middle East'
        | 'Asia-Pacific'
        | 'Global'
        | undefined,
      category as
        | 'WHOLESALE_FIBRE_ISP'
        | 'GLOBAL_ESIM_MVNO'
        | 'STS_UTILITY_AGGREGATOR'
        | 'TIER1_CARRIER'
        | undefined
    );
    return reply.send({
      success: true,
      count: list.length,
      sourcePolicy: 'PUBLIC_CORPORATE_PORTAL_ONLY_NO_SCRAPED_PERSONAL_EMAILS',
      complianceNotice:
        'All entries are official public corporate portals starting RESEARCHED_UNCONTACTED. Submit partner applications directly or obtain affirmative B2B consent.',
      data: list,
    });
  });

  fastify.post('/api/v1/aether-net/prospects', async (request, reply) => {
    const body = (request.body || {}) as {
      organization?: string;
      country?: string;
      region?: string;
      category?: string;
      officialWebsite?: string;
      partnerPortalNote?: string;
      revenueStreamFit?: string;
    };

    if (!body.organization || !body.country || !body.officialWebsite) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'organization, country, and officialWebsite are required.',
      });
    }

    if (!/^https:\/\/[a-zA-Z0-9.-]+/.test(body.officialWebsite.trim())) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'officialWebsite must be a valid https:// corporate URL.',
      });
    }

    const allowedRegions = [
      'Africa',
      'Europe',
      'North America',
      'Latin America',
      'Middle East',
      'Asia-Pacific',
      'Global',
    ];
    const allowedCategories = [
      'WHOLESALE_FIBRE_ISP',
      'GLOBAL_ESIM_MVNO',
      'STS_UTILITY_AGGREGATOR',
      'TIER1_CARRIER',
    ];
    const region = allowedRegions.includes(body.region || '')
      ? (body.region as
          | 'Africa'
          | 'Europe'
          | 'North America'
          | 'Latin America'
          | 'Middle East'
          | 'Asia-Pacific'
          | 'Global')
      : 'Global';
    const category = allowedCategories.includes(body.category || '')
      ? (body.category as
          | 'WHOLESALE_FIBRE_ISP'
          | 'GLOBAL_ESIM_MVNO'
          | 'STS_UTILITY_AGGREGATOR'
          | 'TIER1_CARRIER')
      : 'WHOLESALE_FIBRE_ISP';

    const rec = store.addAetherGlobalProspect({
      organization: body.organization,
      country: body.country,
      region,
      category,
      officialWebsite: body.officialWebsite,
      partnerPortalNote: body.partnerPortalNote || 'Official corporate partner website',
      revenueStreamFit: body.revenueStreamFit || 'VNO_WHITE_LABEL_LIC',
    });

    store.recordAudit({
      userRole: 'OPERATOR',
      action: 'AETHER_GLOBAL_PROSPECT_ADDED',
      entityType: 'GLOBAL_PROSPECT',
      entityId: rec.id,
      details: { organization: rec.organization, country: rec.country, website: rec.officialWebsite },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      data: rec,
    });
  });

  fastify.patch('/api/v1/aether-net/prospects/:id/status', async (request, reply) => {
    const { id } = request.params as { id: string };
    const body = (request.body || {}) as { stage?: string };
    const allowedStages = [
      'RESEARCHED_UNCONTACTED',
      'PORTAL_APPLICATION_SUBMITTED',
      'ENGAGED_OPTED_IN',
      'PARTNER_VERIFIED',
    ];
    if (!body.stage || !allowedStages.includes(body.stage)) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: `stage must be one of: ${allowedStages.join(', ')}`,
      });
    }

    const updated = store.updateAetherGlobalProspectStage(
      id,
      body.stage as
        | 'RESEARCHED_UNCONTACTED'
        | 'PORTAL_APPLICATION_SUBMITTED'
        | 'ENGAGED_OPTED_IN'
        | 'PARTNER_VERIFIED'
    );
    if (!updated) {
      return reply.status(404).send({
        error: 'Not Found',
        message: `Global prospect ${id} not found.`,
      });
    }

    return reply.send({
      success: true,
      data: updated,
    });
  });

  fastify.get('/api/v1/aether-net/prospects/export', async (_request, reply) => {
    const csv = store.exportAetherGlobalProspectsCsv();
    return reply
      .header('Content-Type', 'text/csv; charset=utf-8')
      .header('Content-Disposition', 'attachment; filename="switch-universal-global-partner-portals.csv"')
      .send(csv);
  });
};

