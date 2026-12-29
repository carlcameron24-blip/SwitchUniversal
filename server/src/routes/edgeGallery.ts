/**
 * SWITCH UNIVERSAL GROUP — GOOGLE AI EDGE GALLERY & EMBEDDINGGEMMA 2 ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  checkBiomedSafety,
  DECISION_LAB_PRESETS,
  EDGE_MODEL_SPECS,
  evaluateDecisionLab,
  getEdgeGallerySummary,
  indexCustomVideoMoment,
  routeFunctionCall,
  runAgentSkill,
  searchVideoMoments,
  type DecisionLabInput,
} from '../ai/edge-gallery-hub.js';
import { V60_BASELINE_REVENUE, V60_COPYRIGHT } from '../ai/v60-master-engine.js';

export const edgeGalleryRoutes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/edge-gallery/summary', async (_req, reply) => {
    return reply.send(getEdgeGallerySummary());
  });

  fastify.get('/api/v1/edge-gallery/models', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      count: EDGE_MODEL_SPECS.length,
      models: EDGE_MODEL_SPECS,
    });
  });

  fastify.get<{ Querystring: { q?: string; dim?: string } }>(
    '/api/v1/edge-gallery/video-moments',
    async (req, reply) => {
      return reply.send(searchVideoMoments(req.query?.q || '', req.query?.dim || 256));
    }
  );

  fastify.post<{
    Body: {
      videoId?: string;
      videoTitle?: string;
      chapterLabel?: string;
      headline?: string;
      summary?: string;
      entityTags?: string[];
      startSec?: number;
      endSec?: number;
    };
  }>('/api/v1/edge-gallery/video-moments/index', async (req, reply) => {
    const res = indexCustomVideoMoment(req.body || {});
    if (!res.ok) return reply.status(res.statusCode).send({ error: res.error });
    return reply.status(201).send({ copyright: V60_COPYRIGHT, moment: res.moment });
  });

  fastify.post<{ Body: { query?: string; dim?: number } }>(
    '/api/v1/edge-gallery/embed-search',
    async (req, reply) => {
      return reply.send(searchVideoMoments(req.body?.query || '', req.body?.dim || 256));
    }
  );

  fastify.post<{ Body: DecisionLabInput }>(
    '/api/v1/edge-gallery/decision-lab/evaluate',
    async (req, reply) => {
      const res = evaluateDecisionLab(req.body || { schemaType: 'BOOLEAN', contextText: '' });
      if (!res.ok) return reply.status(res.statusCode).send({ error: res.error });
      return reply.send(res.result);
    }
  );

  fastify.post<{ Body: { skillId?: string; query?: string; jurisdiction?: string; itemCount?: number } }>(
    '/api/v1/edge-gallery/agent-skills/run',
    async (req, reply) => {
      const res = runAgentSkill(req.body?.skillId || '', {
        query: req.body?.query,
        jurisdiction: req.body?.jurisdiction,
        itemCount: req.body?.itemCount,
      });
      if (!res.ok) return reply.status(res.statusCode).send({ error: res.error });
      return reply.send({ copyright: V60_COPYRIGHT, ...res.output });
    }
  );

  fastify.get('/api/v1/edge-gallery/decision-lab/presets', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      count: DECISION_LAB_PRESETS.length,
      presets: DECISION_LAB_PRESETS,
    });
  });

  fastify.post<{ Body: { prompt?: string } }>(
    '/api/v1/edge-gallery/function-router',
    async (req, reply) => {
      const res = routeFunctionCall(req.body?.prompt || '');
      if (!res.ok) return reply.status(res.statusCode).send({ error: res.error });
      return reply.send(res.result);
    }
  );

  fastify.post<{ Body: { query?: string } }>(
    '/api/v1/edge-gallery/biomed/triage-check',
    async (req, reply) => {
      return reply.send(checkBiomedSafety(req.body?.query || ''));
    }
  );
};
