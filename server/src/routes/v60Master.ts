/**
 * SWITCH UNIVERSAL GROUP — V60 MASTER API ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyInstance } from 'fastify';
import {
  evaluateDualTrackSettlement,
  getV60Summary,
  POF1_V3_OPTICAL_TIERS,
  REVENUE_STREAMS_36,
  runV60Assistant,
  SUPER_BOTS_115,
  V55_CAPABILITY_PROGRAMS,
  V60_COPYRIGHT,
  type BotSwarmCode,
  type DualTrackEvaluationInput,
} from '../ai/v60-master-engine.js';

export async function v60MasterRoutes(server: FastifyInstance) {
  server.get('/api/v1/v60/summary', async () => getV60Summary());

  server.get('/api/v1/v60/programs', async () => ({
    copyright: V60_COPYRIGHT,
    count: V55_CAPABILITY_PROGRAMS.length,
    programs: V55_CAPABILITY_PROGRAMS,
  }));

  server.get('/api/v1/v60/revenue-streams', async (request) => {
    const query = request.query as { entity?: string; track?: string };
    let streams = REVENUE_STREAMS_36;
    if (query.entity) {
      const target = query.entity.trim().toLowerCase();
      streams = streams.filter((s) => s.entity.toLowerCase().includes(target));
    }
    if (query.track) {
      const t = query.track.trim().toUpperCase();
      streams = streams.filter((s) => s.settlementTrack === t);
    }
    return {
      copyright: V60_COPYRIGHT,
      settledRevenueBaseline: 'ACTUAL R0.00',
      count: streams.length,
      streams,
    };
  });

  server.get('/api/v1/v60/bots', async (request) => {
    const query = request.query as { swarm?: string };
    const swarm = (query.swarm || '').trim().toUpperCase() as BotSwarmCode;
    const bots = swarm ? SUPER_BOTS_115.filter((b) => b.swarm === swarm) : SUPER_BOTS_115;
    return {
      copyright: V60_COPYRIGHT,
      totalSwarmSize: SUPER_BOTS_115.length,
      filteredCount: bots.length,
      fbotBlueprintTargetCapacity: 7500,
      honestNote: 'All 115 bots operate strictly on curated public HTTPS portals with PENDING_CONSENT and human approval gates.',
      bots,
    };
  });

  server.get('/api/v1/v60/optical-tiers', async () => ({
    copyright: V60_COPYRIGHT,
    count: POF1_V3_OPTICAL_TIERS.length,
    tiers: POF1_V3_OPTICAL_TIERS,
  }));

  server.post('/api/v1/v60/settlement/evaluate', async (request, reply) => {
    const body = (request.body || {}) as DualTrackEvaluationInput;
    const result = evaluateDualTrackSettlement(body);
    return reply.status(result.httpStatus).send(result);
  });

  server.post('/api/v1/v60/assistant', async (request, reply) => {
    const body = (request.body || {}) as { prompt?: string };
    const res = await runV60Assistant(body.prompt || '');
    return reply.status(res.statusCode).send(res.payload);
  });
}
