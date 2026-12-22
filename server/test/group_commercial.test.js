/**
 * SWITCH UNIVERSAL GROUP — VERSION 0.7.0 COMMERCIAL ACTIVATION TEST SUITE
 * Uses Node.js native test runner (node --test)
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { test, describe, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { createHmac } from 'node:crypto';
import { buildServer } from '../dist/server.js';

describe('Switch Universal Group — Version 0.7.0 Commercial Activation & Multi-Company Integration', async () => {
  let app;
  const adminToken = 'Bearer su-live-admin-token-2026';
  const opsToken = 'Bearer su-live-ops-token-2026';
  const partnerToken = 'Bearer su-live-partner-token-2026';

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  // ===========================================================================
  // 1. Group Overview & Financial Summaries
  // ===========================================================================
  test('GET /api/v1/group/overview returns 6 operational subsidiaries and financial metrics', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/group/overview',
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.equal(body.data.groupName, 'Switch Universal Group');
    assert.equal(body.data.corporateEntity, 'Switch Universal Connect Integrated (Pty) Ltd');
    assert.equal(body.data.activeOperatingCompanies, 7);
    assert.equal(body.data.subsidiaries.length, 9); // 6 operating + 1 research + AETHER-NeT SUPER + Illuminated-Connect
    assert.ok(body.data.subsidiaries.some((s) => s.code === 'ILLUMINATED_CONNECT'));
    assert.ok(body.data.commercialMetrics.totalRevenueActualZar > 0);
  });

  test('GET /api/v1/group/financial-summaries strictly labels metrics as ACTUAL, ESTIMATE, or PROJECTION', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/group/financial-summaries',
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.ok(body.data.length >= 7);

    // Verify all records conform to strict labeling
    for (const item of body.data) {
      assert.ok(['ACTUAL', 'ESTIMATE', 'PROJECTION'].includes(item.metricType));
      assert.ok(item.grossRevenueZar >= 0);
    }

    const coreSummary = body.data.find((s) => s.subsidiaryCode === 'SWITCH_CORE');
    assert.equal(coreSummary?.metricType, 'ACTUAL');

    const gptSummary = body.data.find((s) => s.subsidiaryCode === 'SWITCH_GPT');
    assert.equal(gptSummary?.metricType, 'ESTIMATE');
  });

  // ===========================================================================
  // 2. Switch Care Universal / BPO Commercial Workflow
  // ===========================================================================
  let createdClientId;
  let createdPackageId;
  let createdContractId;
  let createdTicketId;

  test('POST /api/v1/bpo/clients onboards new enterprise BPO client into qualification pipeline', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/bpo/clients',
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        companyName: 'Umhlanga Financial Advisory Partners',
        tradingName: 'Umhlanga Wealth',
        industry: 'Wealth & Asset Management',
        primaryContactName: 'Dhiren Maharaj',
        primaryContactEmail: 'dhiren@umhlangawealth.co.za',
        primaryContactPhone: '+27 31 561 8800',
        billingAddress: '100 Chartwell Drive, Umhlanga Rocks, 4319',
        slaTier: 'ENTERPRISE_247',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.equal(body.data.status, 'QUALIFIED');
    createdClientId = body.data.id;
  });

  test('GET /api/v1/bpo/packages returns BPO service tiers', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/bpo/packages',
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.ok(body.data.length >= 2);
    createdPackageId = body.data[0].id;
  });

  test('POST /api/v1/bpo/contracts drafts BPO contract in PENDING_HUMAN_APPROVAL status', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/bpo/contracts',
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        clientId: createdClientId,
        packageId: createdPackageId,
        contractStartDate: '2026-03-01',
        contractEndDate: '2027-02-28',
        monthlyBillingZar: 20000.0,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'PENDING_HUMAN_APPROVAL');
    assert.ok(body.data.contractReference.startsWith('CTR-BPO-2026-'));
    createdContractId = body.data.id;
  });

  test('PATCH /api/v1/bpo/contracts/:id/approve applies human approval gate and activates client', async () => {
    const contractsRes = await app.inject({
      method: 'GET',
      url: '/api/v1/bpo/contracts',
      headers: { authorization: opsToken },
    });
    const contracts = JSON.parse(contractsRes.payload).data;
    const contract = contracts.find((c) => c.status === 'PENDING_HUMAN_APPROVAL') || contracts[0];

    const res = await app.inject({
      method: 'PATCH',
      url: `/api/v1/bpo/contracts/${contract.id}/approve`,
      headers: { authorization: adminToken, 'content-type': 'application/json' },
      payload: {
        approvalNotes: 'Executive board reviewed financial and SLA terms. Approved.',
      },
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'APPROVED');
    assert.ok(body.data.approvedBy);

    // Verify client status also transitioned to ACTIVE
    const clientRes = await app.inject({
      method: 'GET',
      url: `/api/v1/bpo/clients/${contract.clientId}`,
      headers: { authorization: opsToken },
    });
    const clientBody = JSON.parse(clientRes.payload);
    assert.equal(clientBody.data.client.status, 'ACTIVE');
  });

  test('POST /api/v1/bpo/tickets registers ticket and assigns to agent', async () => {
    const clientsRes = await app.inject({
      method: 'GET',
      url: '/api/v1/bpo/clients',
      headers: { authorization: opsToken },
    });
    const clients = JSON.parse(clientsRes.payload).data;
    const client = clients[0];

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/bpo/tickets',
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        clientId: client.id,
        customerIdentifier: 'cust_umhlanga_001',
        customerChannel: 'EMAIL',
        subject: 'VPN IPsec Tunnel Gateway Config Request',
        description: 'Customer requests secondary redundant BGP tunnel configuration.',
        priority: 'HIGH',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'ASSIGNED');
    assert.ok(body.data.ticketReference.startsWith('TCK-2026-'));
  });

  test('PATCH /api/v1/bpo/tickets/:id/resolve resolves ticket with resolution notes', async () => {
    const ticketsRes = await app.inject({
      method: 'GET',
      url: '/api/v1/bpo/tickets',
      headers: { authorization: opsToken },
    });
    const tickets = JSON.parse(ticketsRes.payload).data;
    const ticket = tickets[0];

    const res = await app.inject({
      method: 'PATCH',
      url: `/api/v1/bpo/tickets/${ticket.id}/resolve`,
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        resolutionNotes: 'BGP peering sessions established on AS329000. Ping latency tested 1.7ms.',
      },
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'RESOLVED');
  });

  test('POST /api/v1/bpo/quality-reviews scores customer interaction for QA compliance', async () => {
    const ticketsRes = await app.inject({
      method: 'GET',
      url: '/api/v1/bpo/tickets',
      headers: { authorization: opsToken },
    });
    const tickets = JSON.parse(ticketsRes.payload).data;
    const ticket = tickets[0];

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/bpo/quality-reviews',
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        ticketId: ticket.id,
        reviewerName: 'Thandeka Mthembu',
        communicationScore: 95,
        processComplianceScore: 98,
        accuracyScore: 100,
        feedbackNotes: 'Exemplary resolution within guaranteed 5-minute SLA.',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.overallScore, 98);
  });

  test('GET /api/v1/bpo/adapters reports status of telephony, WhatsApp, USSD and email adapters', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/bpo/adapters',
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.ok(body.data.length >= 4);

    const telephony = body.data.find((a) => a.channel === 'TELEPHONY');
    assert.equal(telephony?.status, 'BLOCKED_CREDENTIALS_REQUIRED');

    const ussd = body.data.find((a) => a.channel === 'ZERO_DATA_USSD');
    assert.equal(ussd?.status, 'CONNECTED');
  });

  // ===========================================================================
  // 3. SwitchGPT Enterprise Gateway, Quota Enforcement & Token Accounting
  // ===========================================================================
  test('POST /api/v1/switchgpt/plans/assign configures plan quotas for customer', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/switchgpt/plans/assign',
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        customerId: 'cust_test_researcher',
        customerName: 'Durban Data Science Labs',
        planTier: 'PRO_RESEARCHER',
        dailyRequestLimit: 50,
        monthlyAllowanceTokens: 1000000,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.planTier, 'PRO_RESEARCHER');
    assert.equal(body.data.dailyRequestLimit, 50);
  });

  test('POST /api/v1/switchgpt/gateway/chat enforces quotas and logs token consumption with ESTIMATE label', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/switchgpt/gateway/chat',
      headers: { 'content-type': 'application/json' },
      payload: {
        customerId: 'cust_test_researcher',
        prompt: 'Generate an audit analysis of SwitchFibre AS329000 BGP route convergence times.',
        model: 'gemini-2.5-flash',
      },
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.ok(body.data.usage.totalTokens > 0);
    assert.equal(body.data.usage.costLabel, 'ESTIMATE');
    assert.ok(body.data.usage.estimatedCostZar >= 0);
    assert.ok(body.data.quotaRemaining.requestsToday >= 1);
  });

  test('POST /api/v1/switchgpt/gateway/chat rejects request with 429 when quota is exceeded', async () => {
    // Create customer with 0 daily quota limit
    await app.inject({
      method: 'POST',
      url: '/api/v1/switchgpt/plans/assign',
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        customerId: 'cust_quota_exceeded',
        customerName: 'Rate Limited Customer',
        planTier: 'COMMUNITY_FREE',
        dailyRequestLimit: 0, // Exceeded immediately
        monthlyAllowanceTokens: 0,
      },
    });

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/switchgpt/gateway/chat',
      headers: { 'content-type': 'application/json' },
      payload: {
        customerId: 'cust_quota_exceeded',
        prompt: 'Should fail immediately due to zero quota',
      },
    });

    assert.equal(res.statusCode, 429);
    const body = JSON.parse(res.payload);
    assert.equal(body.error, 'Too Many Requests');
    assert.ok(body.message.includes('quota'));
  });

  test('GET /api/v1/switchgpt/usage returns aggregate token consumption report', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/switchgpt/usage',
      headers: { authorization: opsToken },
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.ok(body.summary.totalTokens > 0);
    assert.equal(body.summary.costType, 'ESTIMATE');
  });

  // ===========================================================================
  // 4. SwitchList Universal (Marketplace & Non-Custodial Order-Intents)
  // ===========================================================================
  let createdMerchantId;
  let createdOrderIntentId;

  test('POST /api/v1/switchlist/merchants registers merchant in review', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/switchlist/merchants',
      headers: { 'content-type': 'application/json' },
      payload: {
        businessName: 'Durban Optical Core Hardware',
        tradingName: 'Durban Optics',
        contactEmail: 'orders@durbanoptics.co.za',
        contactPhone: '+27 31 400 1234',
        storeCategory: 'Fibre Patch Leads, SFP+ Transceivers, ODFs',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.verificationStatus, 'PENDING_KYB');
    createdMerchantId = body.data.id;
  });

  test('PATCH /api/v1/switchlist/merchants/:id/verify verifies merchant KYB', async () => {
    const merchantsRes = await app.inject({ method: 'GET', url: '/api/v1/switchlist/merchants' });
    const merchants = JSON.parse(merchantsRes.payload).data;
    const merchant = merchants.find((m) => m.verificationStatus === 'PENDING_KYB') || merchants[0];

    const res = await app.inject({
      method: 'PATCH',
      url: `/api/v1/switchlist/merchants/${merchant.id}/verify`,
      headers: { authorization: adminToken, 'content-type': 'application/json' },
      payload: { status: 'VERIFIED', payoutBankAccountVerified: true },
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.verificationStatus, 'VERIFIED');
  });

  test('POST /api/v1/switchlist/order-intents registers non-custodial buyer intent', async () => {
    const merchantsRes = await app.inject({ method: 'GET', url: '/api/v1/switchlist/merchants' });
    const merchants = JSON.parse(merchantsRes.payload).data;
    const merchant = merchants[0];

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/switchlist/order-intents',
      headers: { 'content-type': 'application/json' },
      payload: {
        merchantId: merchant.id,
        buyerName: 'Jason Moodley',
        buyerEmail: 'jason.m@phoenix.co.za',
        buyerPhone: '+27 73 999 1122',
        buyerDeliveryAddress: '88 Canehaven Drive, Phoenix, 4068',
        listingItemTitle: '10G LC-LC Duplex Single-Mode Fibre Patch Lead (5m)',
        listingSku: 'SKU-FIBRE-LC-5M',
        quantity: 4,
        unitPriceZar: 149.0,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'INTENT_CREATED');
    assert.equal(body.data.totalAmountZar, 596.0);
  });

  test('POST /api/v1/switchlist/payments/webhook verifies HMAC signature and updates intent to PAYMENT_CLEARED', async () => {
    const intentsRes = await app.inject({
      method: 'GET',
      url: '/api/v1/switchlist/order-intents',
      headers: { authorization: opsToken },
    });
    const intents = JSON.parse(intentsRes.payload).data;
    const targetIntent = intents[0];

    const payload = {
      transactionReference: `TXN-OZOW-2026-${Math.floor(10000 + Math.random() * 90000)}`,
      orderIntentId: targetIntent.id,
      amountZar: targetIntent.totalAmountZar,
      currency: 'ZAR',
      status: 'COMPLETE',
      idempotencyKey: `IDEMP-WEBHOOK-${Math.floor(10000 + Math.random() * 90000)}`,
    };

    const secret = 'switch-universal-webhook-secret-2026';
    const signature = createHmac('sha256', secret)
      .update(JSON.stringify(payload))
      .digest('hex');

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/switchlist/payments/webhook',
      headers: {
        'content-type': 'application/json',
        'x-switch-signature': signature,
      },
      payload,
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'CLEARED');
    assert.equal(body.data.webhookSignatureVerified, true);
  });

  // ===========================================================================
  // 5. SwitchWealth & SwitchVoyage/Insure (Consent-Based Referrals)
  // ===========================================================================
  test('POST /api/v1/group/referrals rejects submission when customer consent is false', async () => {
    const partnersRes = await app.inject({
      method: 'GET',
      url: '/api/v1/partners',
      headers: { authorization: opsToken },
    });
    const partners = JSON.parse(partnersRes.payload).data;

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/group/referrals',
      headers: { 'content-type': 'application/json' },
      payload: {
        subsidiaryCode: 'SWITCH_WEALTH',
        partnerId: partners[0].id,
        customerName: 'No Consent Customer',
        customerEmail: 'noconsent@example.com',
        customerPhone: '+27 82 000 0000',
        serviceInterest: 'Offshore Wealth Structuring',
        consentRecorded: false,
      },
    });

    assert.equal(res.statusCode, 400);
    const body = JSON.parse(res.payload);
    assert.equal(body.error, 'Consent Required');
  });

  test('POST /api/v1/group/referrals records referral with affirmative consent and compliance notice', async () => {
    const partnersRes = await app.inject({
      method: 'GET',
      url: '/api/v1/partners',
      headers: { authorization: opsToken },
    });
    const partners = JSON.parse(partnersRes.payload).data;

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/group/referrals',
      headers: { 'content-type': 'application/json' },
      payload: {
        subsidiaryCode: 'SWITCH_WEALTH',
        partnerId: partners[0].id,
        customerName: 'Pravin Naidoo',
        customerEmail: 'pravin.n@durbanadvisory.co.za',
        customerPhone: '+27 83 555 7788',
        serviceInterest: 'Authorized Retirement & RA Portfolio Analysis',
        consentRecorded: true,
        referralFeePayableZar: 250.0,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.ok(body.complianceNotice.includes('Non-custodial'));
  });

  test('POST /api/v1/group/commercial/reconciliation-batches stages commission payout batch', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/group/commercial/reconciliation-batches',
      headers: { authorization: adminToken, 'content-type': 'application/json' },
      payload: {
        subsidiaryCode: 'SWITCH_WEALTH',
        totalCommissionPayableZar: 12500.0,
        totalRecordsCount: 50,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'RECONCILED_AWAITING_PAYOUT');
  });

  // ===========================================================================
  // 6. Switch Research Universal (R&D Projects & Deliverables)
  // ===========================================================================
  test('POST /api/v1/group/research/deliverables records prototype milestone', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/group/research/deliverables',
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        projectCode: 'RES-LIFI-10G',
        projectName: 'Solar-Powered Optical Free-Space LiFi Mesh Interconnect',
        deliverableTitle: 'Field Testbed Pilot Results: Durban Harbour Maritime Terminal',
        deliverableCategory: 'FIELD_TRIAL_DATA',
        ipClassification: 'CONFIDENTIAL_PROPRIETARY',
        completionPercentage: 100,
        reviewNotes: 'Achieved 99.999% SLA across 48-hour marine salt-fog conditions.',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'VERIFIED_COMPLETED');
  });

  // ===========================================================================
  // 7. Shared Group CRM (Accounts & Opportunities)
  // ===========================================================================
  test('POST /api/v1/group/crm/opportunities calculates probability-weighted pipeline value', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/group/crm/opportunities',
      headers: { authorization: opsToken, 'content-type': 'application/json' },
      payload: {
        subsidiaryCode: 'SWITCH_CARE_BPO',
        opportunityName: 'National Health Insurer 100-Seat 24/7 BPO Proposal',
        stage: 'PROPOSAL_VALUE_PROPOSITION',
        estimatedDealValueZar: 1200000.0,
        probabilityPct: 60,
        expectedCloseDate: '2026-06-30',
        dealOwner: 'Enterprise Commercial Director',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.estimatedDealValueZar, 1200000.0);
    assert.equal(body.data.weightedValueZar, 720000.0); // 1.2M * 60% = 720k
  });
});
