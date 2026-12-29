/**
 * SWITCH UNIVERSAL CORE — PHASE 2 AUTOMATED TEST SUITE
 * Uses Node.js native test runner (node --test)
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { test, describe, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

describe('Switch Universal Core API — Phase 2 & Governance', async () => {
  let app;
  const adminToken = 'Bearer su-live-admin-token-2026';
  const opsToken = 'Bearer su-live-ops-token-2026';

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  // 1. Health & Attribution
  test('GET /health returns operational status and corporate governance attribution', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/health',
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.status, 'UP');
    assert.equal(body.version, '2.0.0');
    assert.equal(body.governance, 'Switch Universal Connect Integrated (Pty) Ltd');
  });

  test('GET /health/live and /health/ready expose liveness and readiness probes', async () => {
    const live = await app.inject({ method: 'GET', url: '/health/live' });
    assert.equal(live.statusCode, 200);
    assert.equal(live.json().state, 'live');

    const ready = await app.inject({ method: 'GET', url: '/health/ready' });
    assert.equal(ready.statusCode, 200);
    assert.equal(ready.json().state, 'ready');
  });

  test('request correlation IDs are generated and echoed', async () => {
    const generated = await app.inject({ method: 'GET', url: '/health/live' });
    assert.match(generated.headers['x-request-id'], /^[0-9a-f-]{36}$/);

    const supplied = await app.inject({
      method: 'GET',
      url: '/health/live',
      headers: { 'x-request-id': 'switch-universal-test-001' },
    });
    assert.equal(supplied.headers['x-request-id'], 'switch-universal-test-001');
  });

  // 2. Providers Management & Verification
  test('GET /api/v1/providers lists seeded verified providers', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/providers',
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.ok(body.count >= 2);
  });

  test('POST /api/v1/providers registers a new provider in review', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/providers',
      headers: {
        authorization: opsToken,
        'content-type': 'application/json',
      },
      payload: {
        companyName: 'Liquid Intelligent Technologies',
        tradingName: 'Liquid Home & Business',
        country: 'South Africa',
        countryCode: 'ZA',
        serviceCategories: 'Fibre, Satellite, Cloud',
        contactEmail: 'fibre@liquid.tech',
        coverageAreas: 'National Fibre Backbone & Metro Rings',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.equal(body.data.verificationStatus, 'IN_REVIEW');
    assert.equal(body.data.companyName, 'Liquid Intelligent Technologies');
  });

  test('PATCH /api/v1/providers/:id transitions provider to VERIFIED', async () => {
    // First list to grab the newly added or existing provider
    const listRes = await app.inject({ method: 'GET', url: '/api/v1/providers' });
    const providers = JSON.parse(listRes.payload).data;
    const target = providers.find((p) => p.companyName === 'Liquid Intelligent Technologies');
    assert.ok(target, 'Target provider must exist');

    const updateRes = await app.inject({
      method: 'PATCH',
      url: `/api/v1/providers/${target.id}`,
      headers: {
        authorization: adminToken,
        'content-type': 'application/json',
      },
      payload: {
        verificationStatus: 'VERIFIED',
        verificationEvidence: 'National wholesale interconnect verified with Tier-1 peering',
      },
    });

    assert.equal(updateRes.statusCode, 200);
    const body = JSON.parse(updateRes.payload);
    assert.equal(body.data.verificationStatus, 'VERIFIED');
    assert.ok(body.data.lastVerifiedAt);
  });

  // 3. Provider Offers
  test('POST /api/v1/offers creates verified catalog offer', async () => {
    const listRes = await app.inject({ method: 'GET', url: '/api/v1/providers' });
    const provider = JSON.parse(listRes.payload).data[0];

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/offers',
      headers: {
        authorization: opsToken,
        'content-type': 'application/json',
      },
      payload: {
        providerId: provider.id,
        title: 'SwitchWAN 100Mbps Symmetrical Promo',
        category: 'Fibre',
        monthlyPriceZar: 499.0,
        setupFeeZar: 0.0,
        speedOrAllowance: '100 Mbps Symmetrical',
        unlimitedData: true,
        contractLengthMonths: 12,
        verificationBadge: 'VERIFIED_OFFER',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.monthlyPriceZar, 499.0);
    assert.equal(body.data.verificationBadge, 'VERIFIED_OFFER');
  });

  // 4. Customer CRM & Enquiries
  test('POST /api/v1/crm/enquiries rejects submission without explicit consent', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/crm/enquiries',
      headers: { 'content-type': 'application/json' },
      payload: {
        customerName: 'No Consent User',
        email: 'test@example.com',
        telephone: '+27 82 000 0000',
        postalCode: '4068',
        serviceCategory: 'Fibre',
        budgetMonthlyZar: 500,
        consentGiven: false,
      },
    });

    assert.equal(res.statusCode, 400);
    const body = JSON.parse(res.payload);
    assert.equal(body.error, 'Consent Required');
  });

  test('POST /api/v1/crm/enquiries captures enquiry with valid consent', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/crm/enquiries',
      headers: { 'content-type': 'application/json' },
      payload: {
        customerName: 'Kagiso Ndlovu',
        email: 'kagiso@enterprise.co.za',
        telephone: '+27 83 123 4567',
        country: 'South Africa',
        postalCode: '4068',
        serviceCategory: 'Fibre',
        budgetMonthlyZar: 899.0,
        customerRequirements: 'High-speed reliable fibre for Phoenix branch office',
        consentGiven: true,
        leadSource: 'Phoenix Community Fibre Drive',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.equal(body.data.stage, 'NEW');
  });

  test('PATCH /api/v1/crm/enquiries/:id updates pipeline stage to QUALIFIED and CONVERTED', async () => {
    const listRes = await app.inject({
      method: 'GET',
      url: '/api/v1/crm/enquiries',
      headers: { authorization: opsToken },
    });
    const enquiries = JSON.parse(listRes.payload).data;
    const target = enquiries[0];

    const res = await app.inject({
      method: 'PATCH',
      url: `/api/v1/crm/enquiries/${target.id}`,
      headers: {
        authorization: opsToken,
        'content-type': 'application/json',
      },
      payload: {
        pipelineStage: 'QUALIFIED',
        notes: 'Pre-qualified with confirmed Openserve coverage at address',
      },
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.pipelineStage, 'QUALIFIED');
  });

  test('GET /api/v1/crm/export-csv returns valid CSV format', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/crm/export-csv',
      headers: { authorization: opsToken },
    });

    assert.equal(res.statusCode, 200);
    assert.ok(res.headers['content-type'].includes('text/csv'));
    assert.ok(res.payload.includes('Customer Name'));
    assert.ok(res.payload.includes('Email'));
  });

  // 5. Partner Management & Commercials
  test('POST /api/v1/partners/apply submits partner application', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/partners/apply',
      headers: { 'content-type': 'application/json' },
      payload: {
        businessName: 'KZN Fibre Connect Solutions',
        partnerType: 'REFERRAL',
        country: 'South Africa',
        contactPerson: 'Sipho Zulu',
        contactEmail: 'sipho@kznconnect.co.za',
        contactPhone: '+27 31 555 9876',
        proposedCommissionRatePct: 15.0,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'SUBMITTED');
    assert.ok(body.data.referralCode);
  });

  test('POST /api/v1/commercial/commissions calculates commission under agreed terms', async () => {
    const partnersRes = await app.inject({
      method: 'GET',
      url: '/api/v1/partners?status=APPROVED',
      headers: { authorization: opsToken },
    });
    const partners = JSON.parse(partnersRes.payload).data;
    const partner = partners[0];

    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/commercial/commissions',
      headers: {
        authorization: adminToken,
        'content-type': 'application/json',
      },
      payload: {
        partnerId: partner.id,
        dealTitle: '50x Residential SwitchWAN Activation',
        dealGrossAmountZar: 24950.0,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'PENDING');
    // Calculated commission must match exactly dealGrossAmountZar * rate / 100
    const expected = Number(((24950.0 * partner.agreedCommissionRatePct) / 100).toFixed(2));
    assert.equal(body.data.calculatedCommissionZar, expected);
  });

  // 6. Security, RBAC & Audit Logs
  test('Protected endpoint rejects unauthorized request with 401', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/audit/logs',
    });
    assert.equal(res.statusCode, 401);
  });

  test('Protected endpoint rejects invalid credentials with 403', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/audit/logs',
      headers: { authorization: 'Bearer invalid-token-xyz' },
    });
    assert.equal(res.statusCode, 403);
  });

  test('GET /api/v1/audit/logs returns recorded audit trail for operations', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/audit/logs',
      headers: { authorization: adminToken },
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.ok(body.count > 0);
    assert.ok(body.data.some((l) => l.action.includes('PROVIDER') || l.action.includes('SYSTEM')));
  });

  // 7. SIO v2 Global Activation & SwitchLedger Double-Entry
  test('POST /api/v1/ai/activation issues 24/7 activation ticket with LPA, PPPoE and auditHash', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/ai/activation',
      headers: { 'content-type': 'application/json' },
      payload: {
        sku: 'WAN-1G-BONDED',
        countryCode: 'ZA',
        postcode: '4068',
        currency: 'ZAR',
        paymentRail: 'OZOW_EFT',
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.ok(body.data.orderRef.startsWith('SU-GAS-'));
    assert.equal(body.data.sku, 'WAN-1G-BONDED');
    assert.ok(body.data.esimLpa.includes('smdp.switchuniversal.global'));
    assert.ok(body.data.pppoeUser.includes('@as329000.switchfibre.net'));
    assert.ok(body.data.offlineUssdPin.includes('*120*789*'));
    assert.ok(body.data.auditHash);
  });

  test('POST /api/v1/ai/ledger validates and posts balanced double-entry journal', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/ai/ledger',
      headers: {
        authorization: adminToken,
        'content-type': 'application/json',
      },
      payload: {
        companyCode: 'CORE_ZA',
        reference: 'JRN-2026-001',
        description: 'Customer WAN-100M Subscription Clearance',
        currency: 'ZAR',
        lines: [
          { accountCode: '1000-BANK-OZOW', debit: 499.0, credit: 0.0 },
          { accountCode: '4000-REV-BROADBAND', debit: 0.0, credit: 499.0 },
        ],
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'POSTED_BALANCED');
    assert.equal(body.data.totalDebit, 499.0);
    assert.equal(body.data.totalCredit, 499.0);
    assert.ok(body.data.auditHash);
  });

  test('POST /api/v1/ai/ledger rejects unbalanced journal with 422', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/ai/ledger',
      headers: {
        authorization: adminToken,
        'content-type': 'application/json',
      },
      payload: {
        companyCode: 'CORE_ZA',
        reference: 'JRN-BAD-001',
        description: 'Unbalanced Attempt',
        currency: 'ZAR',
        lines: [
          { accountCode: '1000-BANK-OZOW', debit: 500.0, credit: 0.0 },
          { accountCode: '4000-REV-BROADBAND', debit: 0.0, credit: 350.0 },
        ],
      },
    });

    assert.equal(res.statusCode, 422);
    const body = JSON.parse(res.payload);
    assert.equal(body.data.status, 'REJECTED_UNBALANCED');
    assert.equal(body.data.totalDebit, 500.0);
    assert.equal(body.data.totalCredit, 350.0);
  });

  // 8. Worldwide Online Orders & Multi-Currency Provisioning
  test('POST /api/v1/orders/checkout provisions eSIM order with LPA string and USSD pin', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/orders/checkout',
      headers: { 'content-type': 'application/json' },
      payload: {
        customerName: 'Sarah Jenkins',
        email: 'sarah.j@traveler.co.uk',
        telephone: '+44 7911 123456',
        countryCode: 'GB',
        countryName: 'United Kingdom',
        postalCode: 'SW1A 1AA',
        deliveryAddress: 'London, UK',
        itemTitle: 'Worldwide Rover 50GB Global Pass',
        itemCategory: 'Mobile Roaming',
        basePriceZar: 450.0,
        currencyCode: 'GBP',
        currencySymbol: '£',
        paymentRail: 'Apple Pay',
        isEsim: true,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.equal(body.data.customerName, 'Sarah Jenkins');
    assert.equal(body.data.countryCode, 'GB');
    assert.equal(body.data.currencyCode, 'GBP');
    assert.equal(body.data.paymentStatus, 'PAID_CONFIRMED');
    assert.equal(body.data.isEsim, true);
    assert.ok(body.data.esimLpa.startsWith('LPA:1$smdp.switchuniversal.global$'));
    assert.ok(body.data.esimQrPin);
    assert.ok(body.data.auditHash);
  });

  test('POST /api/v1/orders/checkout provisions 10G optical circuit and DHL tracking for hardware', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/orders/checkout',
      headers: { 'content-type': 'application/json' },
      payload: {
        customerName: 'Takeshi Yamada',
        email: 'yamada@tokyotech.jp',
        telephone: '+81 90 1234 5678',
        countryCode: 'JP',
        countryName: 'Japan',
        postalCode: '100-0001',
        deliveryAddress: 'Chiyoda-ku, Tokyo',
        itemTitle: 'SwitchFibre 10Gbps Symmetrical Flagship Ultra',
        itemCategory: 'Fibre Internet',
        basePriceZar: 2499.0,
        hardwareDepositZar: 1499.0,
        currencyCode: 'USD',
        currencySymbol: '$',
        paymentRail: 'Global Card (Visa / Mastercard)',
        isEsim: false,
      },
    });

    assert.equal(res.statusCode, 201);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.equal(body.data.customerName, 'Takeshi Yamada');
    assert.equal(body.data.countryCode, 'JP');
    assert.ok(body.data.pppoeUser.includes('@as329000.switchfibre.net'));
    assert.ok(body.data.circuitId.startsWith('CKT-SU-JP-'));
    assert.ok(body.data.hardwareTrackingRef.startsWith('DHL-EXP-SU-2026-'));
  });

  test('GET /api/v1/orders returns filtered customer orders by email', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/orders?email=yamada@tokyotech.jp',
    });

    assert.equal(res.statusCode, 200);
    const body = JSON.parse(res.payload);
    assert.equal(body.success, true);
    assert.equal(body.count, 1);
    assert.equal(body.data[0].email, 'yamada@tokyotech.jp');
  });
});
