/**
 * SWITCH SIGNATURE INTERNET™ — POF-1 OMNI-BOND v3.0 API TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
const TAGLINE = 'CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.';
const ALL_BEARERS = [
  'FIBRE',
  'MMWAVE_60GHZ',
  'SOLAR_MESH_5_8',
  'SWITCHWAN_5G',
  'AETHER_SAT_ESIM',
  'SWITCH_LIFI',
  'USSD_CONTROL',
];

describe('Switch Signature Internet™ — POF-1 Omni-Bond v3.0', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('GET /api/v1/pof1/signature-bearers exposes all 7 bearers and 6 built-in tools', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/pof1/signature-bearers' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.tagline, TAGLINE);
    assert.equal(body.metricType, 'ESTIMATE');
    assert.equal(body.bearers.length, 7);
    assert.equal(body.builtInTools.length, 6);
    assert.deepEqual(body.bearers.map((b) => b.id), ALL_BEARERS);
  });

  it('POST /api/v1/pof1/signature-bond balances all 7 bearers summing weights to 100% under CLEAR_SKY', async () => {
    const res = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/signature-bond',
      payload: { bearerIds: ALL_BEARERS, mode: 'BALANCED', scenario: 'CLEAR_SKY', countryCode: 'ZA' },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.metricType, 'ESTIMATE');
    assert.equal(body.classification, 'CONCEPTUAL R&D');
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.metrics.selectedBearers, 7);
    assert.equal(body.metrics.healthyDataBearers, 6);
    assert.equal(body.metrics.offlineUssdControl, '*120*789# REACHABLE');
    assert.equal(body.metrics.rawSumMbps, 2400);
    assert.ok(body.metrics.effectiveBondedMbps > 1800 && body.metrics.effectiveBondedMbps < 2000);
    assert.ok(body.metrics.parallelAvailabilityPct >= 99.99);
    const weightSum = body.bearers.reduce((acc, b) => acc + b.steeringWeightPct, 0);
    assert.equal(weightSum, 100);
    assert.equal(body.regulatoryCheck.regulator, 'ICASA');
    assert.equal(body.regulatoryCheck.typeApprovalRequired, true);
    assert.equal(body.regulatoryCheck.preLicensedClaim, false);
    assert.equal(body.blueprintProfile.profileDigestSha256.length, 32);
  });

  it('POST /api/v1/pof1/signature-bond fails over on FIBRE_CUT, HEAVY_RAIN_60GHZ, POWER_OUTAGE, MOBILE_CONGESTION', async () => {
    const fibreCut = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/signature-bond',
      payload: { bearerIds: ALL_BEARERS, mode: 'ZERO_DOWNTIME_BPO', scenario: 'FIBRE_CUT', countryCode: 'US' },
    });
    assert.equal(fibreCut.statusCode, 200);
    const fc = fibreCut.json();
    const fibre = fc.bearers.find((b) => b.id === 'FIBRE');
    assert.equal(fibre.status, 'OFFLINE');
    assert.equal(fibre.steeringWeightPct, 0);
    assert.equal(fc.bearers.reduce((a, b) => a + b.steeringWeightPct, 0), 100);
    assert.equal(fc.regulatoryCheck.regulator, 'FCC');

    const rain = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/signature-bond',
      payload: { bearerIds: ALL_BEARERS, mode: 'STORM_RESILIENCE', scenario: 'HEAVY_RAIN_60GHZ', countryCode: 'GB' },
    });
    assert.equal(rain.statusCode, 200);
    const rn = rain.json();
    const mmwave = rn.bearers.find((b) => b.id === 'MMWAVE_60GHZ');
    assert.equal(mmwave.status, 'DEGRADED');
    assert.equal(mmwave.effectiveMbps, 200);
    assert.equal(rn.metrics.xorFecOverheadPct, 16);

    const power = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/signature-bond',
      payload: { bearerIds: ALL_BEARERS, mode: 'OFF_GRID_SOLAR', scenario: 'POWER_OUTAGE', countryCode: 'ZA' },
    });
    assert.equal(power.statusCode, 200);
    const pw = power.json();
    assert.equal(pw.bearers.find((b) => b.id === 'FIBRE').status, 'OFFLINE');
    assert.equal(pw.bearers.find((b) => b.id === 'MMWAVE_60GHZ').status, 'OFFLINE');
    assert.equal(pw.bearers.find((b) => b.id === 'SWITCH_LIFI').status, 'OFFLINE');
    assert.equal(pw.bearers.find((b) => b.id === 'SOLAR_MESH_5_8').status, 'ACTIVE');
    assert.equal(pw.bearers.find((b) => b.id === 'AETHER_SAT_ESIM').status, 'ACTIVE');
    assert.equal(pw.bearers.find((b) => b.id === 'USSD_CONTROL').status, 'CONTROL_PLANE');
    assert.equal(pw.bearers.reduce((a, b) => a + b.steeringWeightPct, 0), 100);

    const cong = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/signature-bond',
      payload: { bearerIds: ALL_BEARERS, mode: 'LOW_LATENCY', scenario: 'MOBILE_CONGESTION', countryCode: 'ZZ' },
    });
    assert.equal(cong.statusCode, 200);
    const cg = cong.json();
    assert.equal(cg.bearers.find((b) => b.id === 'SWITCHWAN_5G').status, 'DEGRADED');
    assert.equal(cg.bearers.find((b) => b.id === 'SWITCHWAN_5G').effectiveRttMs, 68);
    assert.equal(cg.regulatoryCheck.typeApprovalRequired, true);
    assert.equal(cg.regulatoryCheck.preLicensedClaim, false);
  });

  it('POST /api/v1/pof1/signature-bond rejects empty or invalid bearerIds with HTTP 400', async () => {
    const empty = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/signature-bond',
      payload: { bearerIds: [] },
    });
    assert.equal(empty.statusCode, 400);
    assert.equal(empty.json().valid, false);

    const bad = await server.inject({
      method: 'POST',
      url: '/api/v1/pof1/signature-bond',
      payload: { bearerIds: ['UNKNOWN_RADIO'] },
    });
    assert.equal(bad.statusCode, 400);
  });
});
