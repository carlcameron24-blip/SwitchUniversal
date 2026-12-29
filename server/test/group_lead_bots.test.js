/**
 * ALL-9-SECTOR GROUP LEAD BOT SWARM ROUTE TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';

describe('Switch Universal 9-Sector AI Lead Bot Swarm Routes', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    await server.close();
  });

  it('GET /api/v1/bots/sectors lists all 9 entities and 36 public HTTPS portals', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/bots/sectors' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.totalSectors, 9);
    assert.equal(body.totalSectorPortals, 36);
    body.sectors.forEach((s) => assert.equal(s.portalCount, 4));
  });

  it('POST /api/v1/bots/generate runs round-robin swarm across all 9 entities with PENDING_CONSENT and zero personal data', async () => {
    const res = await server.inject({
      method: 'POST',
      url: '/api/v1/bots/generate',
      payload: { sector: 'ALL', region: 'All', maxLeads: 18 },
    });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.schema, 'switch-universal-group-swarm/v1');
    assert.equal(body.leadCount, 18);
    assert.equal(body.baselineActualRevenue, 'ACTUAL R0.00');
    assert.equal(Object.keys(body.sectorBreakdown).length, 9);
    body.leads.forEach((l) => {
      assert.equal(l.consentGiven, false);
      assert.equal(l.consentStatus, 'PENDING_CONSENT');
      assert.equal(l.metricType, 'ESTIMATE');
      assert.equal(l.email, '');
      assert.equal(l.phone, '');
      assert.ok(l.officialWebsite.startsWith('https://'));
    });
  });

  it('POST /api/v1/bots/generate deduplicates existing portals and rejects unknown sectors with HTTP 400', async () => {
    const first = (
      await server.inject({
        method: 'POST',
        url: '/api/v1/bots/generate',
        payload: { sector: 'AETHER_NET', maxLeads: 10 },
      })
    ).json();
    assert.equal(first.leadCount, 4);

    const second = (
      await server.inject({
        method: 'POST',
        url: '/api/v1/bots/generate',
        payload: {
          sector: 'AETHER_NET',
          maxLeads: 10,
          existingNames: first.leads.map((l) => l.organization),
          existingWebsites: first.leads.map((l) => l.officialWebsite),
        },
      })
    ).json();
    assert.equal(second.leadCount, 0);
    assert.equal(second.skippedDuplicates, 4);

    const bad = await server.inject({
      method: 'POST',
      url: '/api/v1/bots/generate',
      payload: { sector: 'UNKNOWN_DIV' },
    });
    assert.equal(bad.statusCode, 400);
  });
});
