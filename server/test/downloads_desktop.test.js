/**
 * SWITCH UNIVERSAL GROUP — UNIVERSAL PC & DEVICE DOWNLOADS TEST SUITE
 * Verifies:
 *  - All 6 downloadable packages (Windows .bat, legacy .url, macOS .command, Linux .sh, .desktop, Legacy HTML)
 *  - Real SHA-256 checksum match between manifest and downloaded attachment bytes
 *  - Strict origin sanitization (prevents shell/batch/URL command injection)
 *  - Honest disclosure of native compiled binary CI & EV code-signing status
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import crypto from 'node:crypto';
import { buildServer } from '../dist/server.js';

describe('Switch Universal Group — Universal PC & Device Downloads', () => {
  let app;

  before(async () => {
    app = await buildServer();
    await app.ready();
  });

  after(async () => {
    await app.close();
  });

  it('serves downloads manifest with 6 packages, compatibility matrix, ACTUAL R0.00, and CI signing notice', async () => {
    const res = await app.inject({ method: 'GET', url: '/api/v1/downloads/manifest' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.packageCount, 6);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.executionMode, 'DRY_RUN_ONLY');
    assert.equal(body.nativeBinaryStatus, 'BLUEPRINT_REQUIRES_CODE_SIGNING_CI');
    assert.ok(body.compatibilityMatrix.length >= 7);
    assert.ok(body.packages.every((p) => /^[a-f0-9]{64}$/.test(p.sha256) && p.sizeBytes > 0));
  });

  it('downloads every package with attachment headers and exact matching SHA-256 checksum', async () => {
    const manifestRes = await app.inject({ method: 'GET', url: '/api/v1/downloads/manifest?origin=https://switchuniversal.com' });
    const manifest = manifestRes.json();

    for (const pkg of manifest.packages) {
      const res = await app.inject({
        method: 'GET',
        url: `/api/v1/downloads/package/${pkg.id}?origin=https://switchuniversal.com`,
      });
      assert.equal(res.statusCode, 200, `Failed downloading ${pkg.id}`);
      assert.match(res.headers['content-disposition'] || '', new RegExp(`attachment; filename="${pkg.filename.replace('.', '\\.')}"`));
      assert.equal(res.headers['x-content-type-options'], 'nosniff');
      const computed = crypto.createHash('sha256').update(res.rawPayload).digest('hex');
      assert.equal(computed, pkg.sha256, `Checksum mismatch for ${pkg.id}`);
      assert.equal(res.headers['x-switch-sha256'], computed);
    }
  });

  it('blocks OS command injection via malicious origin query parameter and 404s unknown IDs', async () => {
    const evilOrigin = encodeURIComponent('https://evil.example"&whoami|calc');
    const winRes = await app.inject({
      method: 'GET',
      url: `/api/v1/downloads/package/windows-app-launcher?origin=${evilOrigin}`,
    });
    assert.equal(winRes.statusCode, 200);
    assert.ok(!winRes.body.includes('whoami'));
    assert.ok(!winRes.body.includes('evil.example'));
    assert.ok(winRes.body.includes('https://switchuniversal.com/index.html'));

    const macRes = await app.inject({
      method: 'GET',
      url: `/api/v1/downloads/package/macos-app-launcher?origin=${encodeURIComponent('https://x.com/$(id)')}`,
    });
    assert.equal(macRes.statusCode, 200);
    assert.ok(!macRes.body.includes('$(id)'));

    const missing = await app.inject({ method: 'GET', url: '/api/v1/downloads/package/fake-exe-installer' });
    assert.equal(missing.statusCode, 404);
  });

  it('serves downloads.html via static PWA router with zero innerHTML', async () => {
    const page = await app.inject({ method: 'GET', url: '/downloads.html' });
    assert.equal(page.statusCode, 200);
    assert.ok(page.body.includes('PC PROGRAM'));
    assert.ok(!page.body.includes('innerHTML'));
  });

  it('gates GET /api/v1/downloads/source-archive behind SUPER_ADMIN/OPERATOR RBAC and serves valid ZIP', async () => {
    const unauth = await app.inject({ method: 'GET', url: '/api/v1/downloads/source-archive' });
    assert.equal(unauth.statusCode, 401);

    const partnerDenied = await app.inject({
      method: 'GET',
      url: '/api/v1/downloads/source-archive',
      headers: { Authorization: 'Bearer su-live-partner-token-2026' },
    });
    assert.equal(partnerDenied.statusCode, 403);

    const ok = await app.inject({
      method: 'GET',
      url: '/api/v1/downloads/source-archive',
      headers: { Authorization: 'Bearer su-live-admin-token-2026' },
    });
    assert.equal(ok.statusCode, 200);
    assert.equal(ok.headers['content-type'], 'application/zip');
    assert.match(ok.headers['content-disposition'] || '', /attachment; filename="switch_universal_chatgpt_source\.zip"/);
    const sha = crypto.createHash('sha256').update(ok.rawPayload).digest('hex');
    assert.equal(ok.headers['x-switch-sha256'], sha);
    assert.ok(ok.rawPayload.length > 1_000_000);
  });
});
