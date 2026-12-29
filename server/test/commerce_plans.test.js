import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

describe('Switch Universal Group — Direct Internet Plan Commerce (Illuminated-Connect & AETHER-NeT)', () => {
  let app;

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  it('GET /api/v1/commerce/summary exposes 18 paid Illuminated-Connect and 12 AETHER-NeT plans with ACTUAL R0.00', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/commerce/summary' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, '© 2026 Switch Universal Connect Integrated (Pty) Ltd');
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.totalPlans, 30);
    assert.equal(body.brands.ILLUMINATED_CONNECT.total, 18);
    assert.equal(body.brands.ILLUMINATED_CONNECT.zeroFreeTiersEnforced, true);
    assert.equal(body.brands.AETHER_NET.total, 12);
    assert.equal(body.brands.AETHER_NET.customer, 6);
    assert.equal(body.brands.AETHER_NET.business, 6);
    assert.equal(body.currencies.length, 9);
  });

  it('GET /api/v1/commerce/plans filters by brand, segment, currency, and search query', async () => {
    const icCust = await app.inject({
      method: 'GET',
      url: '/api/v1/commerce/plans?brand=ILLUMINATED_CONNECT&segment=CUSTOMER&currency=USD',
    });
    assert.equal(icCust.statusCode, 200);
    assert.equal(icCust.json().count, 6);
    assert.ok(icCust.json().plans.every((p) => p.brand === 'ILLUMINATED_CONNECT' && p.segment === 'CUSTOMER' && p.monthlyZar > 0));
    assert.ok(icCust.json().plans.every((p) => p.monthlyFormatted.includes('$')));

    const aeBiz = await app.inject({
      method: 'GET',
      url: '/api/v1/commerce/plans?brand=AETHER_NET&segment=BUSINESS&currency=GBP',
    });
    assert.equal(aeBiz.statusCode, 200);
    assert.equal(aeBiz.json().count, 6);
    assert.ok(aeBiz.json().plans.every((p) => p.brand === 'AETHER_NET' && p.segment === 'BUSINESS'));

    const search = await app.inject({
      method: 'GET',
      url: '/api/v1/commerce/plans?q=maritime',
    });
    assert.equal(search.statusCode, 200);
    assert.equal(search.json().plans.some((p) => p.sku === 'AETHER-BIZ-MARITIME'), true);
  });

  it('POST /api/v1/commerce/orders enforces HTTP 402 escrow hold on paid plans and masks email on lookup', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/commerce/orders',
      payload: {
        sku: 'IC_HOME_SOLAR_LUMEN_500',
        buyerType: 'CUSTOMER',
        fullName: 'Thandi Mokoena',
        email: 'thandi.mokoena@example.co.za',
        phone: '+27731234567',
        installAddress: '45 Palm Blvd, uMhlanga',
        city: 'Durban',
        countryCode: 'ZA',
        currency: 'ZAR',
        billingCycle: 'MONTHLY',
        quantity: 2,
        consentGiven: true,
      },
    });
    assert.equal(res.statusCode, 402);
    const order = res.json().order;
    assert.equal(order.status, 'ESCROW_HOLD');
    assert.equal(order.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(order.recurringSubtotalZar, 998);
    assert.equal(order.upfrontDepositTotalZar, 3380);
    assert.equal(order.amountDueNowZar, 4378);
    assert.ok(order.orderRef.startsWith('SUC-IC-'));
    assert.ok(order.whatsAppCheckoutUrl.startsWith('https://wa.me/27733777093?text='));
    assert.equal(order.contactEmailMasked, 'th***@example.co.za');
    assert.equal(order.receiptHashSha256.length, 64);

    const lookup = await app.inject({ method: 'GET', url: `/api/v1/commerce/orders/${order.orderRef}` });
    assert.equal(lookup.statusCode, 200);
    assert.equal(lookup.json().order.contactEmailMasked, 'th***@example.co.za');
    assert.ok(!JSON.stringify(lookup.json()).includes('thandi.mokoena@example.co.za'));
  });

  it('POST /api/v1/commerce/orders supports annual 10% discount for business orders and 201 for AETHER-FREE-0', async () => {
    const biz = await app.inject({
      method: 'POST',
      url: '/api/v1/commerce/orders',
      payload: {
        sku: 'AETHER-BIZ-500',
        buyerType: 'BUSINESS',
        fullName: 'Sipho Ndlovu',
        companyName: 'Coastal Logistics (Pty) Ltd',
        email: 'ops@coastallogistics.co.za',
        phone: '+27820001122',
        installAddress: '12 Trade Park, Mount Edgecombe',
        city: 'Mount Edgecombe',
        countryCode: 'ZA',
        currency: 'USD',
        billingCycle: 'ANNUAL',
        quantity: 1,
        consentGiven: true,
      },
    });
    assert.equal(biz.statusCode, 402);
    const bizOrder = biz.json().order;
    assert.equal(bizOrder.annualDiscountPct, 10);
    assert.equal(bizOrder.recurringSubtotalZar, Math.round(2499 * 12 * 0.9));
    assert.equal(bizOrder.upfrontDepositTotalZar, 1499);
    assert.ok(bizOrder.amountDueNowEstimateConverted.includes('$'));

    const free = await app.inject({
      method: 'POST',
      url: '/api/v1/commerce/orders',
      payload: {
        sku: 'AETHER-FREE-0',
        buyerType: 'CUSTOMER',
        fullName: 'Lerato Khumalo',
        email: 'lerato@example.co.za',
        phone: '+27710002233',
        installAddress: '8 Oak Lane, Phoenix',
        city: 'Phoenix',
        countryCode: 'ZA',
        consentGiven: true,
      },
    });
    assert.equal(free.statusCode, 201);
    assert.equal(free.json().order.status, 'PENDING_ACTIVATION');
    assert.equal(free.json().order.amountDueNowZar, 0);
  });

  it('rejects missing consent, missing company name for business, opt-out keywords, and unknown SKUs', async () => {
    const noConsent = await app.inject({
      method: 'POST',
      url: '/api/v1/commerce/orders',
      payload: {
        sku: 'AETHER-F100',
        buyerType: 'CUSTOMER',
        fullName: 'Test User',
        email: 't@example.com',
        phone: '+27711112222',
        installAddress: '1 Main Rd',
        consentGiven: false,
      },
    });
    assert.equal(noConsent.statusCode, 400);

    const noCompany = await app.inject({
      method: 'POST',
      url: '/api/v1/commerce/orders',
      payload: {
        sku: 'AETHER-BIZ-200',
        buyerType: 'BUSINESS',
        fullName: 'Test User',
        email: 't@example.com',
        phone: '+27711112222',
        installAddress: '1 Main Rd',
        consentGiven: true,
      },
    });
    assert.equal(noCompany.statusCode, 400);

    const unknownSku = await app.inject({
      method: 'POST',
      url: '/api/v1/commerce/orders',
      payload: {
        sku: 'NON_EXISTENT_999',
        buyerType: 'CUSTOMER',
        fullName: 'Test User',
        email: 't@example.com',
        phone: '+27711112222',
        installAddress: '1 Main Rd',
        consentGiven: true,
      },
    });
    assert.equal(unknownSku.statusCode, 404);

    const optOut = await app.inject({
      method: 'POST',
      url: '/api/v1/commerce/orders',
      payload: {
        sku: 'AETHER-F100',
        buyerType: 'CUSTOMER',
        fullName: 'Please unsubscribe me',
        email: 't@example.com',
        phone: '+27711112222',
        installAddress: '1 Main Rd',
        consentGiven: true,
      },
    });
    assert.equal(optOut.statusCode, 400);
  });

  it('requires auth on GET /api/v1/commerce/orders ledger listing', async () => {
    const unauth = await app.inject({ method: 'GET', url: '/api/v1/commerce/orders' });
    assert.equal(unauth.statusCode, 401);
  });
});
