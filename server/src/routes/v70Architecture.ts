/**
 * SWITCH UNIVERSAL GROUP — V70 SUPER-MAXIMUM ARCHITECTURE API ROUTES
 * Exposes Firmware, Software, Hardware, 9-Subsidiary Upgrades, 150-Bot Swarm Spec,
 * Real SHA3-512 Firmware Manifest Verifier, Deterministic Capacity Calculator,
 * and Auth-Gated Runtime Self-Diagnostics.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyInstance } from 'fastify';
import { authenticate } from '../middleware/auth.js';
import {
  evaluateV70CapacityProfile,
  getV70ArchitectureOverview,
  getV70SubsidiaryMatrix,
  getV70SystemHealthSnapshot,
  V70_EXTENSION_BOTS_35,
  V70_FIRMWARE_BLUEPRINTS,
  V70_HARDWARE_PLATFORMS,
  V70_SOFTWARE_PLANES,
  V70_VERSION,
  verifyFirmwareManifest,
  type FirmwareManifestVerificationInput,
  type V70CapacityInput,
} from '../ai/v70-super-maximum-architecture.js';
import { SUPER_BOTS_115, V60_BASELINE_REVENUE, V60_COPYRIGHT } from '../ai/v60-master-engine.js';

export async function v70ArchitectureRoutes(server: FastifyInstance) {
  server.get('/api/v1/v70/overview', async () => getV70ArchitectureOverview());

  server.get('/api/v1/v70/firmware', async () => ({
    copyright: V60_COPYRIGHT,
    version: V70_VERSION,
    count: V70_FIRMWARE_BLUEPRINTS.length,
    certificationNotice: 'All firmware blueprints require HSM signing & lab certification prior to live field flashing.',
    blueprints: V70_FIRMWARE_BLUEPRINTS,
  }));

  server.get('/api/v1/v70/software', async () => ({
    copyright: V60_COPYRIGHT,
    version: V70_VERSION,
    count: V70_SOFTWARE_PLANES.length,
    planes: V70_SOFTWARE_PLANES,
  }));

  server.get('/api/v1/v70/hardware', async () => ({
    copyright: V60_COPYRIGHT,
    version: V70_VERSION,
    count: V70_HARDWARE_PLATFORMS.length,
    settledRevenueBaseline: V60_BASELINE_REVENUE,
    stockNotice: 'All hardware tiers are PRE_ORDER_NOT_IN_STOCK blueprints gated behind HTTP 402 escrow & local type approval.',
    platforms: V70_HARDWARE_PLATFORMS,
  }));

  server.get('/api/v1/v70/subsidiaries', async () => {
    const matrix = getV70SubsidiaryMatrix();
    return {
      copyright: V60_COPYRIGHT,
      version: V70_VERSION,
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      count: matrix.length,
      allStorefrontsIsolated: matrix.every((s) => s.storefrontIsolated),
      allNonCustodial: matrix.every((s) => s.nonCustodial),
      subsidiaries: matrix,
    };
  });

  server.get('/api/v1/v70/swarm', async (request) => {
    const query = request.query as { swarm?: string };
    const filter = String(query.swarm || '').trim().toUpperCase();
    const ext = filter ? V70_EXTENSION_BOTS_35.filter((b) => b.swarm === filter) : V70_EXTENSION_BOTS_35;
    return {
      copyright: V60_COPYRIGHT,
      version: V70_VERSION,
      v60BotsPreserved: SUPER_BOTS_115.length,
      v70ExtensionCount: V70_EXTENSION_BOTS_35.length,
      totalControlledBlueprints: SUPER_BOTS_115.length + V70_EXTENSION_BOTS_35.length,
      filteredExtensionBots: ext.length,
      honestNote: 'All 150 bot specs operate strictly in DRY_RUN_ONLY with PENDING_CONSENT & human-approval gating.',
      extensionBots: ext,
    };
  });

  server.post('/api/v1/v70/capacity/evaluate', async (request, reply) => {
    const body = (request.body || {}) as V70CapacityInput;
    const result = evaluateV70CapacityProfile(body);
    return reply.status(result.httpStatus).send(result);
  });

  server.post(
    '/api/v1/v70/firmware/verify-manifest',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = (request.body || {}) as FirmwareManifestVerificationInput;
      const result = verifyFirmwareManifest(body);
      return reply.status(result.httpStatus).send(result);
    }
  );

  server.get(
    '/api/v1/v70/diagnostics',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'VIEWER'])] },
    async () => getV70SystemHealthSnapshot()
  );
}
