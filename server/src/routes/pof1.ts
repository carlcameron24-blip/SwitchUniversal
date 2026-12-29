/**
 * POF-1 PLANETARY OMNI-FABRIC v2.0 — API ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  computeSignatureOmniBond,
  createOdmPreOrderEscrow,
  lookupRegulatoryGeofence,
  planRfLink,
  POF1_ARCHITECTURE_BLUEPRINTS,
  POF1_COPYRIGHT,
  POF1_ODM_CATALOG,
  POF1_REGULATORY_PROFILES,
  POF1_TAGLINE,
  SIGNATURE_BEARERS,
  SIGNATURE_BUILT_IN_TOOLS,
} from '../ai/pof1-fabric.js';
import {
  issueV47EscrowOrder,
  parseAssistantActions,
  planPof1RfLink,
  runGoogleAIStudioV47,
  type V47Storefront,
  JURISDICTION_AI_DISCLOSURES,
} from '../ai/switch-gemini-pof1-v47.js';
import { SYSTEM_INSTRUCTIONS } from '../ai/google-ai-studio-sio-v2.js';
import {
  filterWorldwideIspNodes,
  getWorldwideIspCountryBlueprint,
  getWorldwideIspSummary,
  stageWorldwideIspProvisionBlueprint,
} from '../data/worldwideIspDirectory.js';

export const pof1Routes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/pof1/summary', async (_req, reply) => {
    return reply.send({
      copyright: POF1_COPYRIGHT,
      tagline: POF1_TAGLINE,
      storefront: 'pof1-fabric.html',
      settledRevenueBaseline: 'ACTUAL R0.00',
      coverageArchitectureCountries: 195,
      odmCatalog: POF1_ODM_CATALOG,
      regulatoryProfiles: Object.values(POF1_REGULATORY_PROFILES),
      architectureBlueprints: POF1_ARCHITECTURE_BLUEPRINTS,
    });
  });

  fastify.get('/api/v1/pof1/signature-bearers', async (_req, reply) => {
    return reply.send({
      copyright: POF1_COPYRIGHT,
      tagline: POF1_TAGLINE,
      signatureName: 'Switch Signature Internet™ — POF-1 Omni-Bond v3.0',
      metricType: 'ESTIMATE',
      bearers: SIGNATURE_BEARERS,
      builtInTools: SIGNATURE_BUILT_IN_TOOLS,
    });
  });

  fastify.post<{
    Body: { bearerIds?: string[]; mode?: string; scenario?: string; countryCode?: string };
  }>('/api/v1/pof1/signature-bond', async (req, reply) => {
    const result = computeSignatureOmniBond(req.body || {});
    return reply.status(result.statusCode).send(result);
  });

  // --- Switch Signature Internet™ — Worldwide ISP Grid (195 Countries • 7 Continents) ---
  fastify.get('/api/v1/pof1/worldwide-isp/summary', async (_req, reply) => {
    return reply.send(getWorldwideIspSummary());
  });

  fastify.get<{
    Querystring: { continent?: string; wave?: string; q?: string };
  }>('/api/v1/pof1/worldwide-isp/countries', async (req, reply) => {
    const nodes = filterWorldwideIspNodes({
      continent: req.query?.continent,
      wave: req.query?.wave,
      q: req.query?.q,
    });
    return reply.send({
      copyright: POF1_COPYRIGHT,
      tagline: POF1_TAGLINE,
      metricType: 'BLUEPRINT',
      count: nodes.length,
      settledRevenueBaseline: 'ACTUAL R0.00',
      nodes,
    });
  });

  fastify.get<{
    Params: { iso2: string };
    Querystring: { mode?: string; scenario?: string };
  }>('/api/v1/pof1/worldwide-isp/countries/:iso2', async (req, reply) => {
    const blueprint = getWorldwideIspCountryBlueprint(req.params.iso2, {
      mode: req.query?.mode,
      scenario: req.query?.scenario,
    });
    if (!blueprint) {
      return reply.status(404).send({
        error: 'Not Found',
        message: `No ISP blueprint node found for code '${req.params.iso2}'.`,
      });
    }
    return reply.send(blueprint);
  });

  fastify.post<{
    Params: { iso2: string };
    Body: { partnerName?: string; targetSites?: number };
  }>('/api/v1/pof1/worldwide-isp/countries/:iso2/provision-blueprint', async (req, reply) => {
    const staged = stageWorldwideIspProvisionBlueprint({
      iso2: req.params.iso2,
      partnerName: req.body?.partnerName,
      targetSites: req.body?.targetSites,
    });
    if (!staged.valid) {
      return reply.status(staged.statusCode).send(staged);
    }
    return reply.status(402).send(staged.ticket);
  });

  fastify.post<{
    Body: {
      latA: number;
      lonA: number;
      elevAMeters?: number;
      latB: number;
      lonB: number;
      elevBMeters?: number;
      frequencyGhz?: number;
    };
  }>('/api/v1/pof1/rf-plan', async (req, reply) => {
    const result = planRfLink(req.body || ({} as any));
    return reply.status(result.statusCode).send(result);
  });

  fastify.get<{ Params: { countryCode: string } }>(
    '/api/v1/pof1/regulatory/:countryCode',
    async (req, reply) => {
      return reply.send(lookupRegulatoryGeofence(req.params.countryCode));
    }
  );

  fastify.post<{
    Body: { sku: string; quantity?: number; countryCode?: string; customerRef?: string };
  }>('/api/v1/pof1/preorders', async (req, reply) => {
    const result = createOdmPreOrderEscrow(req.body || ({} as any));
    if (!result.valid) {
      return reply.status(result.statusCode).send(result);
    }
    return reply.status(402).send(result.order);
  });

  // --- V47 POF-1 Gemini Function-Calling Gateway Routes ---
  fastify.post<{ Body: { text?: string } }>('/api/v1/pof1/v47/parse-actions', async (req, reply) => {
    return reply.send({
      copyright: POF1_COPYRIGHT,
      ...parseAssistantActions(req.body?.text ?? ''),
    });
  });

  fastify.post<{
    Body: {
      lat1: number;
      lon1: number;
      alt1M: number;
      lat2: number;
      lon2: number;
      alt2M: number;
      freqGhz?: number;
      countryCode?: string;
    };
  }>('/api/v1/pof1/v47/rf-link', async (req, reply) => {
    try {
      return reply.send(planPof1RfLink(req.body || ({} as any)));
    } catch (err) {
      return reply.status(400).send({ error: 'Bad Request', message: (err as Error).message });
    }
  });

  fastify.post<{
    Body: {
      storefront?: string;
      sku?: string;
      currency?: string;
      jurisdiction?: string;
      partnerRef?: string;
    };
  }>('/api/v1/pof1/v47/escrow-order', async (req, reply) => {
    try {
      const ticket = issueV47EscrowOrder({
        storefront: (req.body?.storefront || '') as V47Storefront,
        sku: req.body?.sku || '',
        currency: req.body?.currency || '',
        jurisdiction: req.body?.jurisdiction,
        partnerRef: req.body?.partnerRef,
      });
      return reply.status(402).send(ticket);
    } catch (err) {
      return reply.status(400).send({ error: 'Bad Request', message: (err as Error).message });
    }
  });

  fastify.get('/api/v1/pof1/v47/health-matrix', async (_req, reply) => {
    return reply.send({
      copyright: POF1_COPYRIGHT,
      tagline: POF1_TAGLINE,
      architecture: 'SEPARATE_STOREFRONTS_UNIFIED_SIO_V2_POF1_V2',
      standaloneStorefronts: 6,
      operatingEntities: 9,
      jurisdictionsSupported: Object.keys(JURISDICTION_AI_DISCLOSURES),
      launchPriorityMarkets: ['ZA (Phoenix 4068 & Newlands East pilot)', 'US', 'GB', 'AU', 'CA'],
      settledRevenueBaseline: 'ACTUAL R0.00',
      fundingStatus: 'TARGET_NOT_SECURED',
      fundingTargetZar: 2_500_000,
      fundingReceivedZar: 0,
    });
  });

  fastify.post<{ Body: { prompt?: string; systemInstruction?: string; jurisdiction?: string } }>(
    '/api/v1/pof1/v47/assistant',
    async (req, reply) => {
      const prompt = (req.body?.prompt || '').trim();
      if (!prompt) {
        return reply.status(400).send({ error: 'Bad Request', message: 'prompt is required.' });
      }
      try {
        const result = await runGoogleAIStudioV47(
          prompt,
          req.body?.systemInstruction || SYSTEM_INSTRUCTIONS,
          req.body?.jurisdiction || 'GLOBAL'
        );
        return reply.send(result);
      } catch (err) {
        const msg = (err as Error).message || 'AI Gateway error';
        const status = msg.includes('GEMINI_API_KEY') ? 503 : 502;
        return reply.status(status).send({ error: status === 503 ? 'Service Unavailable' : 'Bad Gateway', message: msg });
      }
    }
  );
};
