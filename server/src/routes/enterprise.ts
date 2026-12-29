/**
 * SWITCH UNIVERSAL GROUP — ENTERPRISE FOUNDATION ROUTES
 * Covers: Organisations, 9 Subsidiaries, 10 RBAC Roles, Control Centre,
 * Scoped Knowledge RAG (/api/v1/intelligence/*), Media Intelligence (/api/v1/media/*),
 * Automation Kill-Switches (/api/v1/automation/*), International Readiness (/api/v1/international/*)
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { authenticate } from '../middleware/auth.js';
import {
  ENTERPRISE_ROLES,
  getControlCentreSummary,
  getMediaMomentsOverview,
  INTERNATIONAL_PRIORITY_COUNTRIES,
  listAutomationTasks,
  MEDIA_ASSETS,
  searchEnterpriseKnowledge,
  SUBSIDIARY_DIRECTORY,
  toggleAutomationKillSwitch,
} from '../ai/enterprise-foundation.js';
import { mapToEnterpriseRole } from '../ai/universal-actions.js';
import { evaluateDecisionLab } from '../ai/edge-gallery-hub.js';
import { V60_BASELINE_REVENUE, V60_COPYRIGHT } from '../ai/v60-master-engine.js';
import type { GroupSubsidiaryCode } from '../types/index.js';

export const enterpriseRoutes: FastifyPluginAsync = async (fastify) => {
  // Organisations & Subsidiaries
  fastify.get('/api/v1/organisations', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      count: 1,
      organisations: [
        {
          orgCode: 'SWITCH_UNIVERSAL_GROUP',
          legalName: 'Switch Universal Connect Integrated (Pty) Ltd',
          publicBrand: 'Switch Universal Group',
          hqCountryCode: 'ZA',
          plannedPrimaryRegion: 'af-south-1',
          nonCustodial: true,
        },
      ],
    });
  });

  fastify.get('/api/v1/subsidiaries', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      count: SUBSIDIARY_DIRECTORY.length,
      subsidiaries: SUBSIDIARY_DIRECTORY,
    });
  });

  fastify.get('/api/v1/roles', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      count: ENTERPRISE_ROLES.length,
      roles: ENTERPRISE_ROLES,
    });
  });

  fastify.get('/api/v1/permissions', async (_req, reply) => {
    const perms = Array.from(new Set(ENTERPRISE_ROLES.flatMap((r) => r.permissions))).sort();
    return reply.send({ copyright: V60_COPYRIGHT, count: perms.length, permissions: perms });
  });

  fastify.get(
    '/api/v1/group/control-centre/summary',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'VIEWER'])] },
    async (_req, reply) => {
      return reply.send(getControlCentreSummary());
    }
  );

  // Universal AI Knowledge RAG Engine (/api/v1/intelligence/*)
  fastify.post<{
    Body: { query?: string; subsidiaryCode?: GroupSubsidiaryCode; dim?: number };
  }>(
    '/api/v1/intelligence/search',
    { preHandler: [authenticate()] },
    async (req, reply) => {
      const roleCode = mapToEnterpriseRole(req.user?.role);
      return reply.send(
        searchEnterpriseKnowledge({
          query: req.body?.query || '',
          roleCode,
          subsidiaryCode: req.body?.subsidiaryCode,
          dim: req.body?.dim,
        })
      );
    }
  );

  fastify.post<{
    Body: { query?: string; subsidiaryCode?: GroupSubsidiaryCode; dim?: number };
  }>(
    '/api/v1/intelligence/answer',
    { preHandler: [authenticate()] },
    async (req, reply) => {
      const roleCode = mapToEnterpriseRole(req.user?.role);
      const search = searchEnterpriseKnowledge({
        query: req.body?.query || '',
        roleCode,
        subsidiaryCode: req.body?.subsidiaryCode,
        dim: req.body?.dim,
      });
      const top = search.results[0];
      return reply.send({
        copyright: V60_COPYRIGHT,
        generationMode: process.env.GEMINI_API_KEY
          ? 'GEMINI_ADAPTER_CONFIGURED'
          : 'GROUNDED_RETRIEVAL_ONLY_NO_GEMINI_KEY',
        weightsStatus: search.weightsStatus,
        answer: top
          ? `${top.excerpt} (Source: ${top.citationRef})`
          : 'No authorised knowledge records matched your query within your role scope.',
        citations: search.results.slice(0, 3).map((r) => ({
          id: r.id,
          title: r.title,
          subsidiaryCode: r.subsidiaryCode,
          classification: r.classification,
          citationRef: r.citationRef,
        })),
        totalBlockedByRbac: search.totalBlockedByRbac,
      });
    }
  );

  fastify.post<{
    Body: {
      schemaType?: 'BOOLEAN' | 'CHOICE' | 'SCORE';
      contextText?: string;
      options?: string[];
      hasHttpsPortal?: boolean;
      consentGiven?: boolean;
      escrowCleared?: boolean;
    };
  }>(
    '/api/v1/intelligence/decision',
    { preHandler: [authenticate()] },
    async (req, reply) => {
      const res = evaluateDecisionLab({
        schemaType: req.body?.schemaType || 'SCORE',
        contextText: req.body?.contextText || '',
        options: req.body?.options,
        hasHttpsPortal: req.body?.hasHttpsPortal,
        consentGiven: req.body?.consentGiven,
        escrowCleared: req.body?.escrowCleared,
      });
      if (!res.ok) return reply.status(res.statusCode).send({ error: res.error });
      return reply.send(res.result);
    }
  );

  fastify.post<{ Body: { goal?: string } }>(
    '/api/v1/intelligence/workflow',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (req, reply) => {
      const goal = String(req.body?.goal || '').trim();
      if (goal.length < 3) return reply.status(400).send({ error: 'goal must be at least 3 characters.' });
      return reply.send({
        copyright: V60_COPYRIGHT,
        executionMode: 'DRY_RUN_ONLY',
        goal,
        steps: [
          { step: 1, action: 'VERIFY_SUBSIDIARY_SCOPE', status: 'PLANNED' },
          { step: 2, action: 'CHECK_CONSENT_AND_OPT_OUT_GATE', status: 'PLANNED' },
          { step: 3, action: 'STAGE_ACTION_AWAITING_HUMAN_APPROVAL', status: 'PLANNED' },
        ],
      });
    }
  );

  // Media Intelligence (/api/v1/media/*)
  fastify.get('/api/v1/media/assets', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      uploadPipelineStatus: 'FFMPEG_UPLOAD_PIPELINE_PENDING_STORAGE',
      count: MEDIA_ASSETS.length,
      assets: MEDIA_ASSETS,
    });
  });

  fastify.get<{ Querystring: { q?: string; dim?: string } }>(
    '/api/v1/media/video/moments',
    async (req, reply) => {
      return reply.send(getMediaMomentsOverview(req.query?.q, Number(req.query?.dim) || 256));
    }
  );

  fastify.post<{ Body: { query?: string; dim?: number } }>(
    '/api/v1/media/search',
    async (req, reply) => {
      return reply.send(getMediaMomentsOverview(req.body?.query, req.body?.dim));
    }
  );

  fastify.post('/api/v1/media/upload', { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] }, async (_req, reply) => {
    return reply.status(503).send({
      copyright: V60_COPYRIGHT,
      status: 'BLOCKED_STORAGE_NOT_CONNECTED',
      message: 'Raw video upload and FFmpeg transcoding require encrypted object storage (AWS S3 af-south-1) and Redis worker queues.',
    });
  });

  // Automation & Kill Switches (/api/v1/automation/*)
  fastify.get(
    '/api/v1/automation/tasks',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'VIEWER'])] },
    async (_req, reply) => {
      return reply.send({
        copyright: V60_COPYRIGHT,
        defaultMode: 'DRY_RUN_ONLY',
        tasks: listAutomationTasks(),
      });
    }
  );

  fastify.post<{ Params: { taskCode: string }; Body: { killSwitchEnabled?: boolean } }>(
    '/api/v1/automation/tasks/:taskCode/toggle',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (req, reply) => {
      const roleCode = mapToEnterpriseRole(req.user?.role);
      const res = toggleAutomationKillSwitch(
        req.params.taskCode,
        Boolean(req.body?.killSwitchEnabled),
        roleCode
      );
      if (!res.ok) return reply.status(res.statusCode).send({ copyright: V60_COPYRIGHT, error: res.error });
      return reply.send({ copyright: V60_COPYRIGHT, task: res.task });
    }
  );

  // International Readiness (/api/v1/international/*)
  fastify.get('/api/v1/international/countries', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      roadmapCountriesTarget: 195,
      note: 'Targets are roadmap goals, not claims of active commercial availability.',
      priorityCountries: INTERNATIONAL_PRIORITY_COUNTRIES,
    });
  });

  fastify.get('/api/v1/international/currencies', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      roadmapCurrenciesTarget: 45,
      activeSettlementCurrencies: [],
      configuredIndicativeCurrencies: ['ZAR', 'USD', 'GBP', 'EUR', 'AED', 'AUD', 'NGN', 'INR', 'BRL', 'CAD'],
    });
  });
};
