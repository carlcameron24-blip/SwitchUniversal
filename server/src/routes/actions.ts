/**
 * SWITCH UNIVERSAL GROUP — UNIVERSAL ACTIONS ROUTES (/api/v1/actions/*)
 * Part 6 of Enterprise Blueprint
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { authenticate } from '../middleware/auth.js';
import {
  ACTION_REGISTRY,
  cancelActionExecution,
  confirmActionExecution,
  executeUniversalAction,
  getActionHistory,
  interpretActionPrompt,
  mapToEnterpriseRole,
  validateActionRequest,
} from '../ai/universal-actions.js';
import { V60_COPYRIGHT } from '../ai/v60-master-engine.js';
import type { GroupSubsidiaryCode } from '../types/index.js';

export const actionRoutes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/actions/registry', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      count: ACTION_REGISTRY.length,
      executionPolicy: 'DRY_RUN_ONLY_BY_DEFAULT',
      actions: ACTION_REGISTRY,
    });
  });

  fastify.post<{ Body: { prompt?: string } }>(
    '/api/v1/actions/interpret',
    { preHandler: [authenticate()] },
    async (req, reply) => {
      const res = interpretActionPrompt(req.body?.prompt || '');
      if (!res.ok) return reply.status(res.statusCode).send({ error: res.error });
      return reply.send(res.result);
    }
  );

  fastify.post<{
    Body: { actionCode?: string; params?: Record<string, unknown> };
  }>(
    '/api/v1/actions/validate',
    { preHandler: [authenticate()] },
    async (req, reply) => {
      const roleCode = mapToEnterpriseRole(req.user?.role);
      const res = validateActionRequest({
        actionCode: req.body?.actionCode || '',
        params: req.body?.params,
        roleCode,
      });
      if (!res.valid) {
        return reply.status(res.statusCode).send({
          copyright: V60_COPYRIGHT,
          valid: false,
          roleCode,
          reason: res.reason,
        });
      }
      return reply.send({
        copyright: V60_COPYRIGHT,
        valid: true,
        roleCode,
        action: res.definition,
      });
    }
  );

  fastify.post<{
    Body: {
      actionCode?: string;
      params?: Record<string, unknown>;
      idempotencyKey?: string;
      subsidiaryCode?: GroupSubsidiaryCode;
    };
  }>(
    '/api/v1/actions/execute',
    { preHandler: [authenticate()] },
    async (req, reply) => {
      const roleCode = mapToEnterpriseRole(req.user?.role);
      const res = executeUniversalAction({
        actionCode: req.body?.actionCode || '',
        params: req.body?.params,
        idempotencyKey: req.body?.idempotencyKey,
        userId: req.user?.userId || 'UNKNOWN',
        roleCode,
        subsidiaryCode: req.body?.subsidiaryCode,
      });
      if (!res.ok) return reply.status(res.statusCode).send({ copyright: V60_COPYRIGHT, error: res.error });
      return reply.status(res.replayed ? 200 : 201).send({
        copyright: V60_COPYRIGHT,
        replayed: res.replayed,
        execution: res.execution,
      });
    }
  );

  fastify.post<{ Body: { executionId?: string } }>(
    '/api/v1/actions/confirm',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (req, reply) => {
      const roleCode = mapToEnterpriseRole(req.user?.role);
      const res = confirmActionExecution(
        req.body?.executionId || '',
        req.user?.userId || 'UNKNOWN',
        roleCode
      );
      if (!res.ok) return reply.status(res.statusCode).send({ copyright: V60_COPYRIGHT, error: res.error });
      return reply.send({ copyright: V60_COPYRIGHT, execution: res.execution });
    }
  );

  fastify.post<{ Body: { executionId?: string } }>(
    '/api/v1/actions/cancel',
    { preHandler: [authenticate()] },
    async (req, reply) => {
      const roleCode = mapToEnterpriseRole(req.user?.role);
      const res = cancelActionExecution(
        req.body?.executionId || '',
        req.user?.userId || 'UNKNOWN',
        roleCode
      );
      if (!res.ok) return reply.status(res.statusCode).send({ copyright: V60_COPYRIGHT, error: res.error });
      return reply.send({ copyright: V60_COPYRIGHT, execution: res.execution });
    }
  );

  fastify.get<{ Querystring: { limit?: string } }>(
    '/api/v1/actions/history',
    { preHandler: [authenticate()] },
    async (req, reply) => {
      const roleCode = mapToEnterpriseRole(req.user?.role);
      const limit = Number(req.query?.limit) || 50;
      const isGroupReader = ['GROUP_SUPER_ADMIN', 'GROUP_ADMIN', 'READ_ONLY_AUDITOR', 'OPERATIONS_MANAGER'].includes(roleCode);
      const history = getActionHistory(limit, isGroupReader ? undefined : req.user?.userId);
      return reply.send({
        copyright: V60_COPYRIGHT,
        count: history.length,
        scopedToUser: !isGroupReader,
        history,
      });
    }
  );
};
