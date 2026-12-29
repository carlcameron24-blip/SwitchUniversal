/**
 * V47 SOVEREIGN SHIELD, FIRMWARE INTEGRITY, HEADERS & BLUEPRINT TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import crypto from 'node:crypto';
import { buildServer } from '../dist/server.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

describe('Switch Universal V47 Sovereign Shield & Hardening Routes', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('GET /api/v1/v47/blueprints returns 6 sectors, ACTUAL R0.00 baseline, and hardened HTTP security headers', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/v47/blueprints' });
    assert.equal(res.statusCode, 200);
    assert.equal(res.headers['x-content-type-options'], 'nosniff');
    assert.equal(res.headers['x-frame-options'], 'SAMEORIGIN');
    assert.equal(res.headers['referrer-policy'], 'strict-origin-when-cross-origin');
    assert.equal(res.headers['permissions-policy'], 'camera=(), microphone=(), geolocation=()');
    assert.equal(res.headers['x-xss-protection'], '0');

    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.baselineActualRevenue, 'ACTUAL R0.00');
    assert.equal(body.totalSectors, 6);
    assert.equal(body.blueprints.length, 6);
  });

  it('POST /api/v1/v47/firmware/verify accepts valid manifest and blocks rollback, tamper, and malformed inputs', async () => {
    const payloadHash = crypto.createHash('sha256').update('SWITCHOS-CPE-4.7.0').digest('hex');

    const okRes = await server.inject({
      method: 'POST',
      url: '/api/v1/v47/firmware/verify',
      payload: {
        deviceFamily: 'switchos_cpe_lifi',
        version: '4.7.0',
        versionCode: 4700,
        minAntiRollbackCode: 4600,
        payloadSha256Hex: payloadHash,
      },
    });
    assert.equal(okRes.statusCode, 200);
    const ok = okRes.json();
    assert.equal(ok.verified, true);
    assert.equal(ok.canonicalSha256.length, 64);
    assert.equal(ok.canonicalSha512Prefix.length, 32);

    const tamperRes = await server.inject({
      method: 'POST',
      url: '/api/v1/v47/firmware/verify',
      payload: {
        deviceFamily: 'SWITCHOS_CPE_LIFI',
        version: '4.7.0',
        versionCode: 4700,
        minAntiRollbackCode: 4600,
        payloadSha256Hex: payloadHash,
        expectedManifestSha256Hex: '0'.repeat(64),
      },
    });
    assert.equal(tamperRes.statusCode, 409);
    assert.equal(tamperRes.json().signatureDigestPassed, false);

    const rollbackRes = await server.inject({
      method: 'POST',
      url: '/api/v1/v47/firmware/verify',
      payload: {
        deviceFamily: 'SWITCHOS_CPE_LIFI',
        version: '4.5.0',
        versionCode: 4500,
        minAntiRollbackCode: 4600,
        payloadSha256Hex: payloadHash,
      },
    });
    assert.equal(rollbackRes.statusCode, 409);
    assert.equal(rollbackRes.json().antiRollbackPassed, false);

    const badRes = await server.inject({
      method: 'POST',
      url: '/api/v1/v47/firmware/verify',
      payload: {
        deviceFamily: 'SWITCHOS_CPE_LIFI',
        version: 'not-semver',
        versionCode: 1,
        minAntiRollbackCode: 0,
        payloadSha256Hex: 'short',
      },
    });
    assert.equal(badRes.statusCode, 400);
  });

  it('POST /api/v1/v47/security/audit scores full hardened posture at 100 and flags disabled controls', async () => {
    const fullRes = await server.inject({ method: 'POST', url: '/api/v1/v47/security/audit', payload: {} });
    assert.equal(fullRes.statusCode, 200);
    assert.equal(fullRes.json().score, 100);
    assert.equal(fullRes.json().grade, 'A+ HARDENED');

    const degradedRes = await server.inject({
      method: 'POST',
      url: '/api/v1/v47/security/audit',
      payload: { webhookSigningEnabled: false, zeroClientApiKeysEnforced: false, firmwareAntiRollbackEnabled: false },
    });
    assert.equal(degradedRes.statusCode, 200);
    assert.equal(degradedRes.json().score, 60);
    assert.equal(degradedRes.json().grade, 'C ACTION REQUIRED');
  });

  it('POST /api/v1/v47/savings-estimate returns transparent ESTIMATE and validates negative spend', async () => {
    const okRes = await server.inject({
      method: 'POST',
      url: '/api/v1/v47/savings-estimate',
      payload: { currentMonthlySpendZar: 1299, includeSwitchGuard: true },
    });
    assert.equal(okRes.statusCode, 200);
    const body = okRes.json();
    assert.equal(body.metricType, 'ESTIMATE');
    assert.equal(body.switchPostPromoMonthlyZar, 598);
    assert.equal(body.switchYearOneMonthlyAvgZar, 348.5);
    assert.equal(body.estimatedYearOneTotalSavingsZar, 11406);

    const badRes = await server.inject({
      method: 'POST',
      url: '/api/v1/v47/savings-estimate',
      payload: { currentMonthlySpendZar: -10 },
    });
    assert.equal(badRes.statusCode, 400);
  });

  it('GET /api/v1/v47/jurisdictions/:code returns ZA/EU profiles and falls back to GLOBAL', async () => {
    const za = (await server.inject({ method: 'GET', url: '/api/v1/v47/jurisdictions/za' })).json();
    assert.equal(za.profile.privacyLaw, 'POPIA Sec 69');

    const eu = (await server.inject({ method: 'GET', url: '/api/v1/v47/jurisdictions/eu' })).json();
    assert.match(eu.profile.telecomAndAiLaw, /EU AI Act/);

    const fallback = (await server.inject({ method: 'GET', url: '/api/v1/v47/jurisdictions/zz' })).json();
    assert.equal(fallback.profile.code, 'GLOBAL');
  });
});
