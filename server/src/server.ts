/**
 * SWITCH UNIVERSAL CORE — FASTIFY APPLICATION SERVER
 * Version 1.1.0 — Live Integration & Deployment
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import Fastify, { FastifyInstance, FastifyError } from 'fastify';
import { randomUUID } from 'node:crypto';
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
import { v46Routes } from './routes/v46.js';
import { v47Routes } from './routes/v47.js';
import { leadBotRoutes } from './routes/leadBots.js';
import { v48Routes } from './routes/v48.js';
import { fundingRoutes } from './routes/funding.js';
import { pof1Routes } from './routes/pof1.js';
import { globalCrm50Routes } from './routes/globalCrm50.js';
import { v60MasterRoutes } from './routes/v60Master.js';
import { revenueAcceleratorRoutes } from './routes/revenueAccelerator.js';
import { edgeGalleryRoutes } from './routes/edgeGallery.js';
import { actionRoutes } from './routes/actions.js';
import { enterpriseRoutes } from './routes/enterprise.js';
import { webAppRoutes } from './routes/webApp.js';
import { v70ArchitectureRoutes } from './routes/v70Architecture.js';
import { downloadsRoutes } from './routes/downloads.js';
import { commerceRoutes } from './routes/commerce.js';
import { createRateLimiter } from './middleware/rateLimit.js';

export async function buildServer(): Promise<FastifyInstance> {
  const server = Fastify({
    logger: process.env.NODE_ENV !== 'test',
    bodyLimit: Number(process.env.REQUEST_BODY_LIMIT_BYTES || 1_048_576),
    requestIdHeader: 'x-request-id',
    genReqId: (request) => {
      const suppliedId = request.headers['x-request-id'];
      if (typeof suppliedId === 'string' && suppliedId.trim().length > 0 && suppliedId.length <= 128) {
        return suppliedId.trim();
      }
      return randomUUID();
    },
  });

  // Enable CORS with strict allowlist in production
  const allowedOrigins = (process.env.CORS_ALLOWED_ORIGINS || '')
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean);
  await server.register(cors, {
    origin: (origin, cb) => {
      if (!origin) return cb(null, true);
      if (process.env.NODE_ENV !== 'production') return cb(null, true);
      return cb(null, allowedOrigins.includes(origin));
    },
    methods: ['GET', 'POST', 'PATCH', 'PUT', 'DELETE'],
    allowedHeaders: ['Content-Type', 'Authorization', 'X-API-KEY', 'X-Switch-Signature', 'Idempotency-Key'],
  });

  // Global Zero-Trust HTTP Security Headers (V47 Hardening)
  server.addHook('onSend', async (_req, reply, payload) => {
    reply.header('X-Content-Type-Options', 'nosniff');
    reply.header('X-Frame-Options', 'SAMEORIGIN');
    reply.header('Referrer-Policy', 'strict-origin-when-cross-origin');
    reply.header('Permissions-Policy', 'camera=(), microphone=(), geolocation=()');
    reply.header('X-XSS-Protection', '0');
    reply.header('X-Request-ID', _req.id);
    if (process.env.NODE_ENV === 'production') {
      reply.header('Strict-Transport-Security', 'max-age=31536000; includeSubDomains');
    }
    return payload;
  });

  // Global Zero-Dependency Sliding-Window Rate Limiter (V48 Hardening)
  server.addHook('onRequest', createRateLimiter());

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
    const statusCode = error.statusCode || 500;
    const safeMessage =
      statusCode >= 500 && process.env.NODE_ENV === 'production'
        ? 'An internal server error occurred.'
        : error.message;
    reply.status(statusCode).send({
      error: error.name || 'Internal Server Error',
      message: safeMessage,
      statusCode,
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
  await server.register(v46Routes);
  await server.register(v47Routes);
  await server.register(leadBotRoutes);
  await server.register(v48Routes);
  await server.register(fundingRoutes);
  await server.register(pof1Routes);
  await server.register(globalCrm50Routes);
  await server.register(v60MasterRoutes);
  await server.register(revenueAcceleratorRoutes);
  await server.register(edgeGalleryRoutes);
  await server.register(actionRoutes);
  await server.register(enterpriseRoutes);
  await server.register(webAppRoutes);
  await server.register(v70ArchitectureRoutes);
  await server.register(downloadsRoutes);
  await server.register(commerceRoutes);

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
