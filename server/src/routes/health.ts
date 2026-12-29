/**
 * SWITCH UNIVERSAL CORE — HEALTH & SYSTEM STATUS API
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';

export const healthRoutes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/health', async (_request, reply) => {
    const startedAt = process.uptime();
    return reply.send({
      status: 'UP',
      state: 'live',
      service: 'Switch Universal Core API',
      version: '2.0.0',
      uptimeSeconds: Math.round(startedAt),
      timestamp: new Date().toISOString(),
      governance: 'Switch Universal Connect Integrated (Pty) Ltd',
    });
  });

  fastify.get('/health/live', async (_request, reply) => {
    return reply.send({
      status: 'UP',
      state: 'live',
      timestamp: new Date().toISOString(),
    });
  });

  fastify.get('/health/ready', async (_request, reply) => {
    return reply.send({
      status: 'UP',
      state: 'ready',
      checks: {
        http: 'UP',
        inMemoryStore: 'UP',
      },
      timestamp: new Date().toISOString(),
    });
  });
};
