/**
 * SWITCH UNIVERSAL CORE — FASTIFY APPLICATION SERVER
 * Version 1.1.0 — Live Integration & Deployment
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import Fastify, { FastifyInstance, FastifyError } from 'fastify';
import cors from '@fastify/cors';
import swagger from '@fastify/swagger';
import swaggerUi from '@fastify/swagger-ui';

import { healthRoutes } from './routes/health.js';
import { authRoutes } from './routes/auth.js';
import { providerRoutes } from './routes/providers.js';
import { crmRoutes } from './routes/crm.js';
import { partnerRoutes } from './routes/partners.js';
import { commercialRoutes } from './routes/commercial.js';
import { auditRoutes } from './routes/audit.js';
import { aiRoutes } from './routes/ai.js';
import { ordersRoutes } from './routes/orders.js';
import { bpoRoutes } from './routes/bpo.js';
import { switchGptRoutes } from './routes/switchgpt.js';
import { switchListRoutes } from './routes/switchlist.js';
import { wealthRoutes } from './routes/wealth.js';
import { voyageRoutes } from './routes/voyage.js';
import { groupRoutes } from './routes/group.js';
import { aetherNetRoutes } from './routes/aetherNet.js';
import { sovereignV6Routes } from './routes/sovereignV6.js';

export async function buildServer(): Promise<FastifyInstance> {
  const server = Fastify({
    logger: process.env.NODE_ENV !== 'test',
  });

  // Enable CORS for web clients & admin portals
  await server.register(cors, {
    origin: true,
    methods: ['GET', 'POST', 'PATCH', 'PUT', 'DELETE'],
    allowedHeaders: ['Content-Type', 'Authorization', 'X-API-KEY', 'X-Switch-Signature'],
  });

  // Register OpenAPI / Swagger Documentation
  await server.register(swagger, {
    openapi: {
      info: {
        title: 'Switch Universal Group — CORE API Platform',
        description:
          'Commercial multi-tenant API serving all 9 core entities: Switch Universal Core, Switch Care BPO, SwitchGPT, SwitchList, SwitchWealth, SwitchVoyage & Insure, Switch Research, AETHER-NeT SUPER (v6), and Illuminated-Connect (Sovereign Master OS v6.0). © 2026 Switch Universal Connect Integrated (Pty) Ltd.',
        version: '1.1.0',
        contact: {
          name: 'Switch Universal Connect Integrated (Pty) Ltd',
          email: 'governance@switchuniversal.com',
          url: 'https://switchuniversal.com',
        },
      },
      servers: [
        {
          url: 'https://api.switchuniversal.com',
          description: 'Production API Gateway (AWS af-south-1 Cape Town)',
        },
        {
          url: 'http://localhost:8080',
          description: 'Local Development Container',
        },
      ],
      components: {
        securitySchemes: {
          bearerAuth: {
            type: 'http',
            scheme: 'bearer',
            bearerFormat: 'JWT / Session Token',
          },
          apiKeyAuth: {
            type: 'apiKey',
            name: 'X-API-KEY',
            in: 'header',
          },
        },
      },
    },
  });

  await server.register(swaggerUi, {
    routePrefix: '/documentation',
    uiConfig: {
      docExpansion: 'list',
      deepLinking: true,
    },
    staticCSP: true,
  });

  // Global Error Handler
  server.setErrorHandler((error: FastifyError, request, reply) => {
    request.log.error(error);
    reply.status(error.statusCode || 500).send({
      error: error.name || 'Internal Server Error',
      message: error.message,
      statusCode: error.statusCode || 500,
    });
  });

  // Register all CORE and Multi-Company route modules
  await server.register(healthRoutes);
  await server.register(authRoutes);
  await server.register(providerRoutes);
  await server.register(crmRoutes);
  await server.register(partnerRoutes);
  await server.register(commercialRoutes);
  await server.register(auditRoutes);
  await server.register(aiRoutes);
  await server.register(ordersRoutes);
  await server.register(bpoRoutes);
  await server.register(switchGptRoutes);
  await server.register(switchListRoutes);
  await server.register(wealthRoutes);
  await server.register(voyageRoutes);
  await server.register(groupRoutes);
  await server.register(aetherNetRoutes);
  await server.register(sovereignV6Routes);

  return server;
}

// Start server if executed directly
if (import.meta.url.endsWith(process.argv[1]) || process.env.AUTO_START === 'true') {
  const PORT = parseInt(process.env.PORT || '8080', 10);
  const HOST = process.env.HOST || '0.0.0.0';

  buildServer()
    .then((app) => app.listen({ port: PORT, host: HOST }))
    .then((address) => {
      console.log(`[Switch Universal Core] API Server v1.1.0 listening at ${address}`);
      console.log(`[Switch Universal Core] OpenAPI Documentation available at ${address}/documentation`);
    })
    .catch((err) => {
      console.error('[Switch Universal Core] Startup Error:', err);
      process.exit(1);
    });
}
