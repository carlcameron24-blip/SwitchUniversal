/**
 * SWITCH UNIVERSAL GROUP — V70 SUPER-MAXIMUM ARCHITECTURE TEST SUITE
 * Verifies:
 *  - Overview metrics, 6 Firmware, 6 Software, 6 Hardware (1G..400G), 9 isolated subsidiaries
 *  - 150 controlled bot blueprints (115 V60 preserved + 35 V70 extension)
 *  - Deterministic capacity & resilience calculator (ESTIMATE, HTTP 402 escrow, zero founder capex)
 *  - Fail-closed SHA3-512 & monotonic anti-rollback firmware manifest verifier + RBAC enforcement
 *  - Auth-gated runtime diagnostics snapshot (boolean flags only, zero secret values leaked)
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import crypto from 'node:crypto';
import { buildServer } from '../dist/server.js';

const ADMIN_TOKEN = 'su-live-admin-token-2026';
const OPS_TOKEN = 'su-live-ops-token-2026';
const PARTNER_TOKEN = 'su-live-partner-token-2026';

describe('Switch Universal Group — V70 Super-Maximum Architecture', () => {
  let app;

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  it('serves overview with 9 subsidiaries, 6 FW/SW/HW layers, 150 bots, and ACTUAL R0.00', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/v70/overview' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.version, 'V70_SUPER_MAXIMUM');
    assert.equal(body.executionMode, 'DRY_RUN_ONLY');
    assert.equal(body.nonCustodial, true);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.fundingTarget, 'R2,500,000 TARGET_NOT_SECURED');
    assert.equal(body.counts.subsidiaries, 9);
    assert.equal(body.counts.firmwareBlueprints, 6);
    assert.equal(body.counts.softwarePlanes, 6);
    assert.equal(body.counts.hardwarePlatforms, 6);
    assert.equal(body.counts.v60BotsPreserved, 115);
    assert.equal(body.counts.v70ExtensionBots, 35);
    assert.equal(body.counts.totalControlledBotBlueprints, 150);
    assert.equal(body.counts.maxOpticalTierGbps, 400);
  });

  it('keeps all 9 subsidiaries isolated, non-custodial, and all hardware tiers pre-order gated', async () => {
    const subsRes = await app.inject({ method: 'GET', url: '/api/v1/v70/subsidiaries' });
    assert.equal(subsRes.statusCode, 200);
    const subs = subsRes.json();
    assert.equal(subs.count, 9);
    assert.equal(subs.allStorefrontsIsolated, true);
    assert.equal(subs.allNonCustodial, true);
    assert.ok(subs.subsidiaries.every((s) => s.liveRevenueActual === 'ACTUAL R0.00'));

    const hwRes = await app.inject({ method: 'GET', url: '/api/v1/v70/hardware' });
    assert.equal(hwRes.statusCode, 200);
    const hw = hwRes.json();
    assert.equal(hw.count, 6);
    assert.ok(hw.platforms.every((p) => p.stockStatus === 'PRE_ORDER_NOT_IN_STOCK'));
    assert.ok(hw.platforms.every((p) => p.preLicensedClaim === false));
    assert.ok(hw.platforms.every((p) => p.typeApprovalRequired === true));
  });

  it('filters the 35 V70 extension bots cleanly while preserving DRY_RUN_ONLY & PENDING_CONSENT', async () => {
    const allRes = await app.inject({ method: 'GET', url: '/api/v1/v70/swarm' });
    assert.equal(allRes.statusCode, 200);
    assert.equal(allRes.json().totalControlledBlueprints, 150);
    assert.equal(allRes.json().v70ExtensionCount, 35);

    const fwRes = await app.inject({ method: 'GET', url: '/api/v1/v70/swarm?swarm=V70_FW' });
    assert.equal(fwRes.statusCode, 200);
    assert.equal(fwRes.json().filteredExtensionBots, 9);
    assert.ok(fwRes.json().extensionBots.every((b) => b.consentGate === 'PENDING_CONSENT' && b.humanApprovalRequired === true));
  });

  it('computes honest capacity & resilience estimates and rejects invalid inputs', async () => {
    const okRes = await app.inject({
      method: 'POST',
      url: '/api/v1/v70/capacity/evaluate',
      payload: {
        hardwareSku: 'POF1-CORE-400G-DWDM',
        nodeCount: 4,
        uplinkRedundancy: 3,
        solarBackupHours: 48,
        regionCount: 3,
      },
    });
    assert.equal(okRes.statusCode, 200);
    const body = okRes.json();
    assert.equal(body.metricType, 'ESTIMATE');
    assert.equal(body.classification, 'CONCEPTUAL_RD');
    assert.equal(body.envelope.rawFabricGbps, 1600);
    assert.equal(body.envelope.effectiveBondedGbps, 1344);
    assert.equal(body.envelope.founderOutOfPocketCapexZar, 0);
    assert.equal(body.envelope.odmEscrowDepositZar, 1540000);
    assert.equal(body.envelope.telemetryEventsPerSec, 240);
    assert.equal(body.envelope.stockStatus, 'PRE_ORDER_NOT_IN_STOCK');

    const badRes = await app.inject({
      method: 'POST',
      url: '/api/v1/v70/capacity/evaluate',
      payload: { hardwareSku: 'UNKNOWN-SKU', nodeCount: 2 },
    });
    assert.equal(badRes.statusCode, 400);
  });

  it('enforces RBAC, SHA3-512 integrity, and anti-rollback downgrade blocking on firmware manifests', async () => {
    const payload = 'switch-universal-pof1-v7.0.1-image-manifest';
    const digest = crypto.createHash('sha3-512').update(payload, 'utf8').digest('hex');

    // Unauthenticated rejected (401)
    const unauth = await app.inject({
      method: 'POST',
      url: '/api/v1/v70/firmware/verify-manifest',
      payload: { blueprintCode: 'FW-05-OTA-AB-ROLLBACK', firmwareVersion: '7.0.1', minimumAllowedVersion: '7.0.0', payloadContent: payload, expectedSha3_512: digest },
    });
    assert.equal(unauth.statusCode, 401);

    // Partner role denied (403)
    const denied = await app.inject({
      method: 'POST',
      url: '/api/v1/v70/firmware/verify-manifest',
      headers: { Authorization: `Bearer ${PARTNER_TOKEN}` },
      payload: { blueprintCode: 'FW-05-OTA-AB-ROLLBACK', firmwareVersion: '7.0.1', minimumAllowedVersion: '7.0.0', payloadContent: payload, expectedSha3_512: digest },
    });
    assert.equal(denied.statusCode, 403);

    // Valid manifest verified (200)
    const valid = await app.inject({
      method: 'POST',
      url: '/api/v1/v70/firmware/verify-manifest',
      headers: { Authorization: `Bearer ${OPS_TOKEN}` },
      payload: { blueprintCode: 'FW-05-OTA-AB-ROLLBACK', firmwareVersion: '7.0.1', minimumAllowedVersion: '7.0.0', payloadContent: payload, expectedSha3_512: digest },
    });
    assert.equal(valid.statusCode, 200);
    assert.equal(valid.json().gateState, 'MANIFEST_INTEGRITY_VERIFIED_DRY_RUN');
    assert.equal(valid.json().digestMatches, true);
    assert.equal(valid.json().antiRollbackPassed, true);

    // Tampered payload rejected (403)
    const tampered = await app.inject({
      method: 'POST',
      url: '/api/v1/v70/firmware/verify-manifest',
      headers: { Authorization: `Bearer ${ADMIN_TOKEN}` },
      payload: { blueprintCode: 'FW-05-OTA-AB-ROLLBACK', firmwareVersion: '7.0.1', minimumAllowedVersion: '7.0.0', payloadContent: `${payload}-tampered`, expectedSha3_512: digest },
    });
    assert.equal(tampered.statusCode, 403);
    assert.equal(tampered.json().digestMatches, false);

    // Version downgrade blocked (403)
    const downgrade = await app.inject({
      method: 'POST',
      url: '/api/v1/v70/firmware/verify-manifest',
      headers: { Authorization: `Bearer ${ADMIN_TOKEN}` },
      payload: { blueprintCode: 'FW-05-OTA-AB-ROLLBACK', firmwareVersion: '6.9.9', minimumAllowedVersion: '7.0.0', payloadContent: payload, expectedSha3_512: digest },
    });
    assert.equal(downgrade.statusCode, 403);
    assert.equal(downgrade.json().antiRollbackPassed, false);
  });

  it('serves auth-gated runtime diagnostics with boolean credential flags only', async () => {
    const unauth = await app.inject({ method: 'GET', url: '/api/v1/v70/diagnostics' });
    assert.equal(unauth.statusCode, 401);

    const res = await app.inject({
      method: 'GET',
      url: '/api/v1/v70/diagnostics',
      headers: { Authorization: `Bearer ${ADMIN_TOKEN}` },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.runtime.executionMode, 'DRY_RUN_ONLY');
    assert.ok(body.repositoryInventory.sqlMigrations >= 12);
    assert.ok(body.repositoryInventory.webStorefrontsHtml >= 20);
    assert.equal(typeof body.externalCredentialFlags.geminiApiKeyConfigured, 'boolean');
    assert.equal(typeof body.externalCredentialFlags.databaseUrlConfigured, 'boolean');
  });
});
