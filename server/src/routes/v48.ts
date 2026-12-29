/**
 * SWITCH UNIVERSAL GROUP — V48 SOVEREIGN PLATFORM API ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  evaluateAgentTask,
  FORBIDDEN_AUTONOMOUS_ACTIONS,
  generateSbomSummary,
  getLedgerSummary,
  getVerifiedRepositoryAudit,
  postBalancedJournalEntry,
  V48_AI_WORKFORCE_TEAMS,
  V48_COPYRIGHT,
  V48_REVENUE_PRODUCTS,
  V48_SOVEREIGN_SYSTEMS,
  type AgentTaskRequest,
  type LedgerJournalInput,
  type MetricType,
} from '../ai/v48-sovereign-platform.js';

export const v48Routes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/v48/audit', async (_req, reply) => {
    return reply.send(getVerifiedRepositoryAudit());
  });

  fastify.get('/api/v1/v48/systems', async (_req, reply) => {
    return reply.send({
      copyright: V48_COPYRIGHT,
      totalSystems: V48_SOVEREIGN_SYSTEMS.length,
      systems: V48_SOVEREIGN_SYSTEMS,
    });
  });

  fastify.get('/api/v1/v48/products', async (_req, reply) => {
    return reply.send({
      copyright: V48_COPYRIGHT,
      totalProducts: V48_REVENUE_PRODUCTS.length,
      note: 'All new commercial products remain non-purchasable until demand validation clears.',
      products: V48_REVENUE_PRODUCTS,
    });
  });

  fastify.get('/api/v1/v48/workforce', async (_req, reply) => {
    return reply.send({
      copyright: V48_COPYRIGHT,
      totalTeams: V48_AI_WORKFORCE_TEAMS.length,
      forbiddenAutonomousActions: Array.from(FORBIDDEN_AUTONOMOUS_ACTIONS),
      teams: V48_AI_WORKFORCE_TEAMS,
    });
  });

  fastify.post<{ Body: AgentTaskRequest }>('/api/v1/v48/workforce/tasks', async (req, reply) => {
    const result = evaluateAgentTask(req.body ?? ({} as AgentTaskRequest));
    return reply.status(result.statusCode).send(result);
  });

  fastify.post<{ Body: LedgerJournalInput }>('/api/v1/v48/ledger/journal', async (req, reply) => {
    const result = postBalancedJournalEntry(req.body ?? ({} as LedgerJournalInput));
    return reply.status(result.statusCode).send(result);
  });

  fastify.get<{ Querystring: { metricType?: string } }>('/api/v1/v48/ledger/summary', async (req, reply) => {
    const raw = (req.query?.metricType || 'ACTUAL').trim().toUpperCase();
    const allowed: MetricType[] = ['ACTUAL', 'ESTIMATE', 'PROJECTION', 'SIMULATED', 'NOT_CONFIGURED'];
    const metricType = (allowed.includes(raw as MetricType) ? raw : 'ACTUAL') as MetricType;
    return reply.send(getLedgerSummary(metricType));
  });

  fastify.get('/api/v1/v48/sbom', async (_req, reply) => {
    return reply.send(generateSbomSummary());
  });
};
