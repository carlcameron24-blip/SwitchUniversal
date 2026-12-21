/**
 * SWITCH UNIVERSAL CORE — HEALTH & SYSTEM STATUS API
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';

export const healthRoutes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/health', async (_request, reply) => {
    return reply.send({
      status: 'UP',
      service: 'Switch Universal Core API',
      version: '2.0.0',
      timestamp: new Date().toISOString(),
      governance: 'Switch Universal Connect Integrated (Pty) Ltd',
    });
  });
};
