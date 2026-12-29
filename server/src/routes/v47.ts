/**
 * SWITCH UNIVERSAL GROUP — V47 SOVEREIGN SHIELD, FIRMWARE & BLUEPRINT ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  auditSecurityPosture,
  estimateHouseholdSavings,
  getJurisdictionProfile,
  V47_BASELINE_ACTUAL_REVENUE,
  V47_COPYRIGHT,
  V47_SECTOR_BLUEPRINTS,
  verifyFirmwareManifest,
  type FirmwareManifestInput,
  type SecurityPostureInput,
} from '../ai/switch-v47-blueprint.js';

export const v47Routes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/v47/blueprints', async (_req, reply) => {
    return reply.send({
      copyright: V47_COPYRIGHT,
      baselineActualRevenue: V47_BASELINE_ACTUAL_REVENUE,
      totalSectors: V47_SECTOR_BLUEPRINTS.length,
      blueprints: V47_SECTOR_BLUEPRINTS,
    });
  });

  fastify.post<{ Body: Partial<FirmwareManifestInput> }>(
    '/api/v1/v47/firmware/verify',
    async (req, reply) => {
      const result = verifyFirmwareManifest({
        deviceFamily: req.body?.deviceFamily ?? '',
        version: req.body?.version ?? '',
        versionCode: Number(req.body?.versionCode),
        minAntiRollbackCode: Number(req.body?.minAntiRollbackCode),
        payloadSha256Hex: req.body?.payloadSha256Hex ?? '',
        expectedManifestSha256Hex: req.body?.expectedManifestSha256Hex,
      });
      if (!result.validInput) {
        return reply.status(400).send({ error: 'Bad Request', message: result.error, statusCode: 400 });
      }
      return reply.status(result.statusCode).send(result);
    }
  );

  fastify.post<{ Body: SecurityPostureInput }>(
    '/api/v1/v47/security/audit',
    async (req, reply) => {
      return reply.send(auditSecurityPosture(req.body ?? {}));
    }
  );

  fastify.post<{ Body: { currentMonthlySpendZar?: number; includeSwitchGuard?: boolean } }>(
    '/api/v1/v47/savings-estimate',
    async (req, reply) => {
      const raw = Number(req.body?.currentMonthlySpendZar);
      if (!Number.isFinite(raw) || raw < 0) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'currentMonthlySpendZar must be a non-negative number.',
          statusCode: 400,
        });
      }
      return reply.send(estimateHouseholdSavings(raw, req.body?.includeSwitchGuard ?? true));
    }
  );

  fastify.get<{ Params: { code: string } }>(
    '/api/v1/v47/jurisdictions/:code',
    async (req, reply) => {
      return reply.send({
        copyright: V47_COPYRIGHT,
        profile: getJurisdictionProfile(req.params.code),
      });
    }
  );
};
