/**
 * SWITCH UNIVERSAL GROUP — ALL-9-SECTOR LEAD BOT SWARM ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  ALL_SECTOR_PORTALS,
  BOT_COPYRIGHT,
  generateGroupLeadSwarm,
  GROUP_SECTORS,
} from '../ai/group-lead-bots.js';
import {
  computeContinentRevenueMatrix,
  deployGlobalBotCampaign,
  getGlobalBotCatalog,
  scoreGlobalBotOpportunity,
} from '../ai/global-revenue-bots.js';

export const leadBotRoutes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/bots/sectors', async (_req, reply) => {
    const counts: Record<string, number> = {};
    for (const p of ALL_SECTOR_PORTALS) {
      counts[p.sectorCode] = (counts[p.sectorCode] || 0) + 1;
    }
    return reply.send({
      copyright: BOT_COPYRIGHT,
      compliance: 'POPIA_GDPR_PUBLIC_PORTALS_ONLY_PENDING_CONSENT',
      totalSectors: GROUP_SECTORS.length,
      totalSectorPortals: ALL_SECTOR_PORTALS.length,
      sectors: GROUP_SECTORS.map((s) => ({
        ...s,
        portalCount: counts[s.code] || 0,
      })),
    });
  });

  fastify.post<{
    Body: {
      sector?: string;
      region?: string;
      maxLeads?: number;
      existingNames?: string[];
      existingWebsites?: string[];
    };
  }>('/api/v1/bots/generate', async (req, reply) => {
    const result = generateGroupLeadSwarm({
      sector: req.body?.sector,
      region: req.body?.region,
      maxLeads: req.body?.maxLeads,
      existingNames: req.body?.existingNames,
      existingWebsites: req.body?.existingWebsites,
    });
    if (!result.valid) {
      return reply.status(400).send({ error: 'Bad Request', message: result.error, statusCode: 400 });
    }
    return reply.send(result);
  });

  // --- Global Omni-Industry Revenue Bot Engine v4.0 (42 Roles • 18 Industries • 196 Nodes) ---
  fastify.get('/api/v1/bots/global-engine/catalog', async (_req, reply) => {
    return reply.send(getGlobalBotCatalog());
  });

  fastify.get<{ Querystring: { mode?: string } }>(
    '/api/v1/bots/global-engine/continent-matrix',
    async (req, reply) => {
      return reply.send(computeContinentRevenueMatrix(req.query?.mode));
    }
  );

  fastify.post<{
    Body: { iso2?: string; industryCode?: string; mode?: string };
  }>('/api/v1/bots/global-engine/score', async (req, reply) => {
    const result = scoreGlobalBotOpportunity({
      iso2: req.body?.iso2 || '',
      industryCode: req.body?.industryCode || '',
      mode: req.body?.mode,
    });
    return reply.status(result.statusCode).send(result);
  });

  fastify.post<{
    Body: { continent?: string; industry?: string; mode?: string; maxMissions?: number };
  }>('/api/v1/bots/global-engine/deploy', async (req, reply) => {
    const result = deployGlobalBotCampaign({
      continent: req.body?.continent,
      industry: req.body?.industry,
      mode: req.body?.mode,
      maxMissions: req.body?.maxMissions,
    });
    return reply.status(result.statusCode).send(result);
  });
};
