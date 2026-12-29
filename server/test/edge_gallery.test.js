import { describe, it } from 'node:test';
import assert from 'node:assert/strict';
import { buildServer } from '../dist/server.js';

describe('Switch Universal Google AI Edge Gallery & EmbeddingGemma 2 Hub', () => {
  it('GET /api/v1/edge-gallery/summary reports 8 tools, 3 unbundled models, 9 entities, and ACTUAL R0.00', async () => {
    const app = await buildServer();
    try {
      const res = await app.inject({ method: 'GET', url: '/api/v1/edge-gallery/summary' });
      assert.equal(res.statusCode, 200);
      const body = res.json();
      assert.equal(body.copyright, '© 2026 Switch Universal Connect Integrated (Pty) Ltd');
      assert.equal(body.settledRevenueBaseline, 'ACTUAL R0.00');
      assert.equal(body.totalTools, 8);
      assert.equal(body.totalModels, 6);
      assert.equal(body.totalDecisionPresets, 4);
      assert.equal(body.totalEntitiesCovered, 9);
      assert.equal(body.models.every((m) => m.weightsStatus === 'WEIGHTS_NOT_BUNDLED'), true);
      assert.ok(body.models.some((m) => m.id === 'embeddinggemma-biomed-270m'));
      assert.ok(body.models.some((m) => m.id === 'functiongemma-270m-litertlm'));
      assert.equal(body.totalIndexedVideoMoments >= 10, true);
    } finally {
      await app.close();
    }
  });

  it('Video Moment Finder searches v4 2:13 HD brand film scenes with MRL dims and indexes custom moments', async () => {
    const app = await buildServer();
    try {
      const search = await app.inject({
        method: 'GET',
        url: '/api/v1/edge-gallery/video-moments?q=five+official&dim=128',
      });
      assert.equal(search.statusCode, 200);
      const body = search.json();
      assert.equal(body.engineMode, 'LEXICAL_FALLBACK_NO_WEIGHTS');
      assert.equal(body.mrlDimension, 128);
      assert.equal(body.storageSavingsPct, 83);
      assert.equal(body.results[0].id, 'VM-D10');
      assert.equal(body.results.some((m) => m.id === 'VM-16'), true);

      const bad = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/video-moments/index',
        payload: { headline: 'x', summary: 'y', startSec: 10, endSec: 5 },
      });
      assert.equal(bad.statusCode, 400);

      const added = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/video-moments/index',
        payload: {
          videoTitle: 'BPO Training Call',
          chapterLabel: 'Escalation',
          headline: 'POPIA Consent Verification',
          summary: 'Agent confirms explicit opt-in before sharing fibre comparison quote.',
          entityTags: ['BPO', 'POPIA'],
          startSec: 42,
          endSec: 78,
        },
      });
      assert.equal(added.statusCode, 201);
      assert.equal(added.json().moment.durationSec, 36);
    } finally {
      await app.close();
    }
  });

  it('Decision Lab evaluates BOOLEAN/CHOICE/SCORE and Agent Skills enforce allowlist', async () => {
    const app = await buildServer();
    try {
      const blocked = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/decision-lab/evaluate',
        payload: { schemaType: 'BOOLEAN', contextText: 'stop contacting me please', hasHttpsPortal: true, consentGiven: true },
      });
      assert.equal(blocked.statusCode, 200);
      assert.equal(blocked.json().decision, false);
      assert.equal(blocked.json().optOutTriggered, true);

      const scoreRes = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/decision-lab/evaluate',
        payload: { schemaType: 'SCORE', contextText: 'Bulk MDU https://partner.example.org eSIM', hasHttpsPortal: true, consentGiven: true, escrowCleared: true },
      });
      assert.equal(scoreRes.statusCode, 200);
      assert.equal(scoreRes.json().band, 'PRIORITY_A');

      const skill = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/agent-skills/run',
        payload: { skillId: 'edge_mrl_dim_advisor', itemCount: 10000 },
      });
      assert.equal(skill.statusCode, 200);
      assert.equal(skill.json().comparison.length, 4);

      const badSkill = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/agent-skills/run',
        payload: { skillId: 'drop_database' },
      });
      assert.equal(badSkill.statusCode, 400);
    } finally {
      await app.close();
    }
  });

  it('Decision Lab presets, FunctionGemma 270M router, and Biomed 270M safety gate work cleanly', async () => {
    const app = await buildServer();
    try {
      const presets = await app.inject({ method: 'GET', url: '/api/v1/edge-gallery/decision-lab/presets' });
      assert.equal(presets.statusCode, 200);
      assert.equal(presets.json().count, 4);

      const routeCrm = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/function-router',
        payload: { prompt: 'Check CRM status for 3000 and 6000 target slots' },
      });
      assert.equal(routeCrm.statusCode, 200);
      assert.equal(routeCrm.json().routerModel, 'functiongemma-270m-litertlm');
      assert.equal(routeCrm.json().selectedTool, 'crm_blueprint_status');

      const bioBlocked = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/biomed/triage-check',
        payload: { query: 'Can you diagnose my chest pain and prescribe medication?' },
      });
      assert.equal(bioBlocked.statusCode, 200);
      assert.equal(bioBlocked.json().clinicalAdviceBlocked, true);
      assert.equal(bioBlocked.json().policy, 'NOT_FOR_CLINICAL_DIAGNOSIS');

      const bioOk = await app.inject({
        method: 'POST',
        url: '/api/v1/edge-gallery/biomed/triage-check',
        payload: { query: 'Provincial clinic fibre connectivity STR-35 grant checklist' },
      });
      assert.equal(bioOk.statusCode, 200);
      assert.equal(bioOk.json().clinicalAdviceBlocked, false);
    } finally {
      await app.close();
    }
  });
});
