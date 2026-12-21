/**
 * SWITCH UNIVERSAL CORE — AUDIT & GOVERNANCE API
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';

export const auditRoutes: FastifyPluginAsync = async (fastify) => {
  // Protected: Audit trail retrieval
  fastify.get(
    '/api/v1/audit/logs',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { limit } = request.query as { limit?: string };
      const max = limit ? parseInt(limit, 10) : 100;
      const logs = store.getAuditLogs(max);

      return reply.send({
        success: true,
        count: logs.length,
        data: logs,
      });
    }
  );
};
