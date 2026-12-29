/**
 * STOREFRONT 07 — GLOBAL 5-SECTOR CRM & 50-BOT COMMAND SUITE TESTS
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { describe, it, before, after } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';
import { resetGlobalCrmOverlayForTests } from '../dist/ai/global-50-bot-crm.js';

const COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
const OPT_OUT_WORDS = ['stop', 'unsubscribe', 'opt out', 'opt-out', 'pare', 'arreter', 'stopp'];

describe('Storefront 07 — Global 5-Sector CRM & 50-Bot Command Suite', () => {
  let server;

  before(async () => {
    process.env.NODE_ENV = 'test';
    resetGlobalCrmOverlayForTests();
    server = await buildServer();
    await server.ready();
  });

  after(async () => {
    resetGlobalCrmOverlayForTests();
    await server.close();
  });

  it('GET /api/v1/global-crm/summary reports 50 bots, 6 continents, 5 sectors, 10 jurisdictions, 7 opt-out words, and ACTUAL R0.00', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/global-crm/summary' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    assert.equal(body.copyright, COPYRIGHT);
    assert.equal(body.totalBots, 50);
    assert.equal(body.totalContinents, 6);
    assert.equal(body.totalSectors, 5);
    assert.equal(body.totalJurisdictions, 10);
    assert.equal(body.fiveOfficialOs.length, 5);
    assert.deepEqual(body.optOutWords, OPT_OUT_WORDS);
    assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.equal(body.fundingStatus, 'TARGET_NOT_SECURED');
    assert.equal(body.fundingTargetZar, 2_500_000);
    assert.equal(body.compliance.scrapedPersonalData, false);
    assert.deepEqual(body.botsByContinent, {
      AFRICA: 10,
      EUROPE: 9,
      NORTH_AMERICA: 9,
      SOUTH_AMERICA: 7,
      ASIA: 9,
      OCEANIA: 6,
    });
  });

  it('GET /api/v1/global-crm/bots filters all 50 bots by continent and sector with zero scraping', async () => {
    const all = await server.inject({ method: 'GET', url: '/api/v1/global-crm/bots' });
    assert.equal(all.statusCode, 200);
    assert.equal(all.json().count, 50);
    assert.ok(all.json().bots.every((b) => b.scrapedPersonalData === false && b.autonomousDispatch === false));

    const govAf = await server.inject({ method: 'GET', url: '/api/v1/global-crm/bots?continent=AFRICA&sector=GOVERNMENT_TENDER' });
    assert.equal(govAf.statusCode, 200);
    assert.equal(govAf.json().count, 2);
  });

  it('GET /api/v1/global-crm/leads merges 5-sector and 9-sector leads with PENDING_CONSENT, 64-char SHA-256 hashes, and HTTPS portals', async () => {
    const res = await server.inject({ method: 'GET', url: '/api/v1/global-crm/leads' });
    assert.equal(res.statusCode, 200);
    const body = res.json();
    const leads = body.leads;
    assert.ok(leads.length >= 50, `Expected merged unique leads >= 50, got ${leads.length}`);
    assert.ok(body.leadsByOrigin.GLOBAL_5SECTOR_PORTAL >= 25);
    assert.ok(body.leadsByOrigin.GROUP_9SECTOR_SWARM >= 20);
    leads.forEach((l) => {
      assert.equal(l.consentGiven, false);
      assert.equal(l.consentStatus, 'PENDING_CONSENT');
      assert.equal(l.contactHashSha256.length, 64);
      assert.ok(l.portalUrl.startsWith('https://'));
      assert.equal(l.metricType, 'ESTIMATE');
    });

    const swarmOnly = await server.inject({ method: 'GET', url: '/api/v1/global-crm/leads?origin=GROUP_9SECTOR_SWARM' });
    assert.equal(swarmOnly.statusCode, 200);
    assert.equal(swarmOnly.json().count, body.leadsByOrigin.GROUP_9SECTOR_SWARM);

    const overview = await server.inject({ method: 'GET', url: '/api/v1/global-crm/leads/overview' });
    assert.equal(overview.statusCode, 200);
    const ov = overview.json();
    assert.equal(ov.settledRevenueBaseline, 'ACTUAL R0.00');
    assert.ok(ov.totalAllLeads >= leads.length);
    ov.customerEnquiries.forEach((e) => {
      assert.equal(e.email, undefined);
      assert.equal(e.telephone, undefined);
    });
  });

  it('enforces human approval, blocks dispatch without consent, and honors all 7 canonical opt-out words immediately', async () => {
    for (const w of OPT_OUT_WORDS) {
      const check = await server.inject({
        method: 'POST',
        url: '/api/v1/global-crm/opt-out-check',
        payload: { message: `please ${w} messaging` },
      });
      assert.equal(check.statusCode, 200);
      assert.equal(check.json().optedOut, true);
      assert.equal(check.json().matchedWord, w);
    }

    const blocked1 = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/dispatch-check',
      payload: { leadId: 'crm7-001' },
    });
    assert.equal(blocked1.statusCode, 403);
    assert.equal(blocked1.json().reason, 'HUMAN_APPROVAL_REQUIRED');

    const approved = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/leads/crm7-001/approve',
      payload: { approved: true },
    });
    assert.equal(approved.statusCode, 200);
    assert.equal(approved.json().lead.humanApproved, true);

    const blocked2 = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/dispatch-check',
      payload: { leadId: 'crm7-001' },
    });
    assert.equal(blocked2.statusCode, 403);
    assert.equal(blocked2.json().reason, 'PENDING_CONSENT_GATE');

    const optOut = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/opt-out-check',
      payload: { leadId: 'crm7-001', message: 'pare' },
    });
    assert.equal(optOut.statusCode, 200);
    assert.equal(optOut.json().optedOut, true);

    const reApprove = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/leads/crm7-001/approve',
      payload: { approved: true },
    });
    assert.equal(reApprove.statusCode, 409);

    const disc = await server.inject({ method: 'GET', url: '/api/v1/global-crm/disclosure/ZZ' });
    assert.equal(disc.statusCode, 200);
    assert.equal(disc.json().policy.code, 'GLOBAL');
    assert.equal(disc.json().supportedJurisdictions.length, 10);
  });

  it('POST /api/v1/global-crm/leads/import ingests 3,000 + 6,000 real-schema rows safely with pagination and zero PII', async () => {
    resetGlobalCrmOverlayForTests();
    const makeBatch = (prefix, count) =>
      Array.from({ length: count }, (_, i) => ({
        organization: `${prefix} Org ${i + 1}`,
        country: 'South Africa',
        continent: 'AFRICA',
        sector: 'COMMERCIAL',
        jurisdictionCode: 'ZA',
        portalUrl: `https://${prefix.toLowerCase()}-${i + 1}.example.org/`,
        estimatedValueZar: 1000,
      }));

    const batch3k = makeBatch('Batch3K', 3000);
    batch3k.push({ organization: 'Invalid HTTP', portalUrl: 'http://insecure.example.org/' });
    batch3k.push({ organization: 'Duplicate Ref', portalUrl: 'https://batch3k-1.example.org/' });

    const r1 = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/leads/import',
      payload: { leads: batch3k },
    });
    assert.equal(r1.statusCode, 201);
    assert.equal(r1.json().imported, 3000);
    assert.equal(r1.json().skippedDuplicates, 1);
    assert.equal(r1.json().rejectedInvalid, 1);
    assert.equal(r1.json().consentDefault, 'PENDING_CONSENT');
    assert.equal(r1.json().scrapedPersonalData, false);

    const r2 = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/leads/import',
      payload: { leads: makeBatch('Batch6K', 6000) },
    });
    assert.equal(r2.statusCode, 201);
    assert.equal(r2.json().imported, 6000);
    assert.equal(r2.json().totalImportedLeads, 9000);

    const paged = await server.inject({
      method: 'GET',
      url: '/api/v1/global-crm/leads?origin=BULK_IMPORTED&limit=50&offset=8950',
    });
    assert.equal(paged.statusCode, 200);
    const pb = paged.json();
    assert.equal(pb.totalFiltered, 9000);
    assert.equal(pb.count, 50);
    assert.equal(pb.fbotBlueprintTargetCapacity, 7500);
    assert.equal(pb.leads[0].consentStatus, 'PENDING_CONSENT');
    assert.equal(pb.leads[0].contactHashSha256.length, 64);

    // Enforce 10,000 cap
    const overCap = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/leads/import',
      payload: { leads: makeBatch('Overflow', 1001) },
    });
    assert.equal(overCap.statusCode, 413);
    resetGlobalCrmOverlayForTests();
  });

  it('supports authorised contact enrichment, honest 3,000 + 6,000 blueprint capacity status, and CSV template export', async () => {
    resetGlobalCrmOverlayForTests();
    const badEmail = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/leads/crm7-001/enrich',
      payload: { publicEmail: 'not-an-email' },
    });
    assert.equal(badEmail.statusCode, 400);

    const badUrl = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/leads/crm7-001/enrich',
      payload: { website: 'http://insecure.example.org/' },
    });
    assert.equal(badUrl.statusCode, 400);

    const ok = await server.inject({
      method: 'POST',
      url: '/api/v1/global-crm/leads/crm7-001/enrich',
      payload: {
        publicEmail: 'tenders@example.gov.za',
        publicPhone: '+27 12 315 5111',
        contactSourceUrl: 'https://www.etenders.gov.za/',
      },
    });
    assert.equal(ok.statusCode, 200);
    const enriched = ok.json().lead;
    assert.equal(enriched.publicEmail, 'tenders@example.gov.za');
    assert.equal(enriched.publicPhone, '+27 12 315 5111');
    assert.equal(enriched.contactVerificationStatus, 'VERIFIED_CORPORATE_CHANNEL');
    assert.equal(enriched.consentStatus, 'PENDING_CONSENT');

    const status = await server.inject({ method: 'GET', url: '/api/v1/global-crm/leads/enrichment-status' });
    assert.equal(status.statusCode, 200);
    const st = status.json();
    assert.equal(st.withPublicEmail, 1);
    assert.equal(st.withPublicPhone, 1);
    assert.equal(st.blueprintTargetCapacity.commercialTargetSlots, 3000);
    assert.equal(st.blueprintTargetCapacity.funderAndPartnerTargetSlots, 6000);
    assert.equal(st.blueprintTargetCapacity.totalBlueprintTargetSlots, 9000);

    const tpl = await server.inject({ method: 'GET', url: '/api/v1/global-crm/leads/template.csv' });
    assert.equal(tpl.statusCode, 200);
    assert.ok(tpl.body.includes('publicEmail,publicPhone,contactSourceUrl'));
    assert.ok(tpl.body.includes('tenders@example.gov.za'));
    resetGlobalCrmOverlayForTests();
  });
});
