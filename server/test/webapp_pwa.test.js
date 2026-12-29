/**
 * SWITCH UNIVERSAL GROUP — CROSS-PLATFORM WEB APP & PWA TEST SUITE
 * Verifies Web App Manifest, Service Worker, Offline Fallback, Static Storefronts,
 * HTTP 206 Byte-Range MP4 Streaming, Path-Traversal Defense, and API Non-Shadowing.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

describe('Switch Universal Group — Cross-Platform Web App & PWA Server', () => {
  let app;

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  it('GET /api/v1/webapp/status reports cross-platform PWA readiness and ACTUAL R0.00', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/webapp/status' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.appType, 'CROSS_PLATFORM_PROGRESSIVE_WEB_APP');
    assert.equal(body.installable, true);
    assert.equal(body.offlineShell, true);
    assert.equal(body.byteRangeStreaming, true);
    assert.equal(body.portalCount, 20);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.ok(body.supportedPlatforms.some((p) => p.includes('Windows')));
    assert.ok(body.supportedPlatforms.some((p) => p.includes('macOS')));
    assert.ok(body.supportedPlatforms.some((p) => p.includes('Linux')));
    assert.ok(body.supportedPlatforms.some((p) => p.includes('iOS')));
    assert.ok(body.supportedPlatforms.some((p) => p.includes('Android')));
  });

  it('GET / serves index.html with PWA manifest, Apple icon, and pwa.js', async () => {
    const res = await app.inject({ method: 'GET', url: '/' });
    assert.equal(res.statusCode, 200);
    assert.match(res.headers['content-type'] || '', /text\/html/);
    assert.ok(res.body.includes('manifest.webmanifest'));
    assert.ok(res.body.includes('apple-touch-icon'));
    assert.ok(res.body.includes('pwa.js'));
    assert.ok(res.body.includes('Open &amp; Install on Any Device Worldwide'));
    assert.ok(res.body.includes('customer-enquiry'));
    assert.ok(res.body.includes('customerEnquiryForm'));
  });

  it('customer portal enquiry is captured with consent and returned as a CRM lead', async () => {
    const res = await app.inject({
      method: 'POST',
      url: '/api/v1/crm/enquiries',
      headers: { 'content-type': 'application/json' },
      payload: {
        customerName: 'Public Portal Test',
        email: 'portal@example.com',
        telephone: '+27 73 000 0000',
        country: 'South Africa',
        postalCode: '4068',
        serviceCategory: 'Connectivity',
        budgetMonthlyZar: 899,
        customerRequirements: 'SME fibre coverage request',
        leadSource: 'Switch Universal Public Portal',
        consentGiven: true,
      },
    });

    assert.equal(res.statusCode, 201);
    assert.equal(res.json().success, true);
    assert.match(res.json().data.enquiryId, /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/);

    const listRes = await app.inject({
      method: 'GET',
      url: '/api/v1/crm/enquiries',
      headers: { authorization: 'Bearer su-live-admin-token-2026' },
    });
    assert.equal(listRes.statusCode, 200);
    const captured = listRes.json().data.find((item) => item.id === res.json().data.enquiryId);
    assert.ok(captured);
    assert.equal(captured.customerName, 'Public Portal Test');
    assert.equal(captured.email, 'portal@example.com');
    assert.equal(captured.country, 'South Africa');
    assert.equal(captured.serviceCategory, 'Connectivity');
    assert.equal(captured.customerRequirements, 'SME fibre coverage request');
    assert.equal(captured.leadSource, 'Switch Universal Public Portal');
    assert.equal(captured.pipelineStage, 'NEW');
    assert.equal(captured.consentGiven, true);
  });

  it('serves manifest.webmanifest, sw.js, offline.html, and cross-platform icons with proper headers', async () => {
    const manifest = await app.inject({ method: 'GET', url: '/manifest.webmanifest' });
    assert.equal(manifest.statusCode, 200);
    assert.match(manifest.headers['content-type'] || '', /manifest\+json/);
    const json = manifest.json();
    assert.equal(json.display, 'standalone');
    assert.ok(Array.isArray(json.icons) && json.icons.length >= 3);
    assert.ok(Array.isArray(json.shortcuts) && json.shortcuts.length >= 4);

    const sw = await app.inject({ method: 'GET', url: '/sw.js' });
    assert.equal(sw.statusCode, 200);
    assert.match(sw.headers['content-type'] || '', /javascript/);
    assert.match(sw.headers['cache-control'] || '', /no-cache/);
    assert.equal(sw.headers['service-worker-allowed'], '/');

    const offline = await app.inject({ method: 'GET', url: '/offline.html' });
    assert.equal(offline.statusCode, 200);
    assert.ok(offline.body.includes('You are currently offline'));

    const icon192 = await app.inject({ method: 'GET', url: '/icons/icon-192.png' });
    assert.equal(icon192.statusCode, 200);
    assert.equal(icon192.headers['content-type'], 'image/png');
    assert.ok(icon192.rawPayload.length > 1000);

    const appleIcon = await app.inject({ method: 'GET', url: '/icons/apple-touch-icon-180.png' });
    assert.equal(appleIcon.statusCode, 200);
    assert.equal(appleIcon.headers['content-type'], 'image/png');
  });

  it('supports HTTP 206 byte-range video streaming for Safari/iOS/macOS/Chrome/Edge/Firefox/Linux', async () => {
    const res = await app.inject({
      method: 'GET',
      url: '/switch_universal_showcase_film.mp4',
      headers: { range: 'bytes=0-1023' },
    });
    assert.equal(res.statusCode, 206);
    assert.equal(res.headers['content-type'], 'video/mp4');
    assert.equal(res.headers['accept-ranges'], 'bytes');
    assert.match(res.headers['content-range'] || '', /^bytes 0-1023\/\d+$/);
    assert.equal(res.rawPayload.length, 1024);
  });

  it('blocks path traversal, dotfiles, and _headers, and never shadows unknown /api/* routes', async () => {
    for (const badPath of ['/../server/package.json', '/%2e%2e/package.json', '/.assetsignore', '/_headers']) {
      const res = await app.inject({ method: 'GET', url: badPath });
      assert.ok(res.statusCode === 400 || res.statusCode === 403 || res.statusCode === 404, `Unexpected ${res.statusCode} for ${badPath}`);
    }

    const apiMiss = await app.inject({ method: 'GET', url: '/api/v1/does-not-exist' });
    assert.equal(apiMiss.statusCode, 404);
    assert.match(apiMiss.headers['content-type'] || '', /application\/json/);
  });
});
