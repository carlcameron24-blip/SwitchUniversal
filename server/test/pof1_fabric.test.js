/**
 * POF-1 PLANETARY OMNI-FABRIC v2.0 API TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
const TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';

describe('Switch Universal POF-1 Planetary Omni-Fabric v2.0', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('GET /api/v1/pof1/summary returns 3 ODM SKUs, 4 blueprints, 195-country architecture, and ACTUAL R0.00 baseline', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/pof1/summary' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.tagline, TAGLINE);
    assert.equal(body.coverageArchitectureCountries, 195);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.odmCatalog.length, 3);
    assert.equal(body.architectureBlueprints.length, 4);
    assert.equal(body.odmCatalog.find((s) => s.sku === 'POF1-EDGE-MINI').priceZar, 2999);
    assert.equal(body.odmCatalog.find((s) => s.sku === 'POF1-OMNI-PRO').priceZar, 6499);
    assert.equal(body.odmCatalog.find((s) => s.sku === 'POF1-CARRIER-10G').priceZar, 14999);
  });

  it('POST /api/v1/pof1/rf-plan computes Phoenix-to-uMhlanga RF ESTIMATE and validates WGS84 inputs', async () => {
    const ok = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/rf-plan',
      payload: {
        latA: -29.7014,
        lonA: 31.0110,
        elevAMeters: 95,
        latB: -29.7267,
        lonB: 31.0844,
        elevBMeters: 65,
        frequencyGhz: 60,
      },
    });
    assert.equal(ok.statusCode, 200);
    const body = ok.json();
    assert.equal(body.metricType, 'ESTIMATE');
    assert.equal(body.classification, 'CONCEPTUAL R&D');
    assert.ok(body.metrics.distanceKm >= 7.0 && body.metrics.distanceKm <= 8.5);
    assert.ok(body.metrics.fsplDb > 140);

    const bad = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/rf-plan',
      payload: { latA: 99, lonA: 31, latB: -29, lonB: 31 },
    });
    assert.equal(bad.statusCode, 400);
  });

  it('GET /api/v1/pof1/regulatory/:countryCode resolves 6 regulators and safe GLOBAL fallback', async () => {
    const checks = [
      ['ZA', 'ICASA'],
      ['US', 'FCC'],
      ['GB', 'Ofcom'],
      ['EU', 'ETSI'],
      ['AU', 'ACMA'],
      ['CA', 'ISED'],
      ['ZZ', 'REQUIRES_LOCAL_TYPE_APPROVAL'],
    ];
    for (const [code, expected] of checks) {
      const res = await server.inject({ method: 'GET', url: `/api/v1/pof1/regulatory/${code}` });
      assert.equal(res.statusCode, 200);
      const body = res.json();
      assert.equal(body.regulator, expected);
      assert.equal(body.preLicensedClaim, false);
      assert.equal(body.typeApprovalRequired, true);
    }
  });

  it('POST /api/v1/pof1/preorders gates ODM hardware behind HTTP 402 ESCROW_HOLD and rejects bad SKUs', async () => {
    const order = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/preorders',
      payload: { sku: 'POF1-CARRIER-10G', quantity: 2, countryCode: 'ZA', customerRef: 'pilot@example.com' },
    });
    assert.equal(order.statusCode, 402);
    const body = order.json();
    assert.equal(body.gateState, 'ESCROW_HOLD');
    assert.equal(body.totalZar, 29998);
    assert.equal(body.stockStatus, 'PRE_ORDER_NOT_IN_STOCK');
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.regulatoryCheck.regulator, 'ICASA');
    assert.equal(body.customerRefHashSha256.length, 64);

    const bad = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/preorders',
      payload: { sku: 'INVALID', quantity: 1 },
    });
    assert.equal(bad.statusCode, 400);
  });
});
