/**
 * STOREFRONT 07 — GLOBAL 5-SECTOR CRM & 50-BOT COMMAND SUITE ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  buildCrmTemplateCsv,
  buildGlobalCrmLeads,
  CANONICAL_OPT_OUT_WORDS,
  detectOptOutWord,
  enrichLeadContact,
  evaluateOutboundDispatchGate,
  FIFTY_AUTONOMOUS_BOTS,
  getEnrichmentStatusSummary,
  getGlobalCrmSummary,
  getJurisdictionPolicy,
  importBulkCrmLeads,
  MAX_BULK_IMPORT_ROWS,
  S7_COPYRIGHT,
  S7_TAGLINE,
  setLeadHumanApproval,
  suppressLeadByOptOut,
  TEN_JURISDICTION_POLICIES,
  type BulkImportLeadInput,
  type CrmContinent,
  type CrmSector,
  type LeadContactEnrichmentInput,
} from '../ai/global-50-bot-crm.js';
import {
  generatePrecisionOutboundLead,
  ingestAndRouteGlobalCrmLead,
  issueV50EscrowOrder,
  parseAssistantActions,
  runGoogleAIStudioV50,
  type OutboundMarketTarget,
  type V50LeadOriginType,
  type V50Storefront,
} from '../ai/switch-gemini-v50.js';
import { SYSTEM_INSTRUCTIONS } from '../ai/google-ai-studio-sio-v2.js';
import { listInvestorLeads } from '../ai/funding-command-centre.js';
import { store } from '../db/inMemoryStore.js';

export const globalCrm50Routes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/global-crm/summary', async (_req, reply) => {
    return reply.send(getGlobalCrmSummary());
  });

  fastify.get<{ Querystring: { continent?: string; sector?: string } }>(
    '/api/v1/global-crm/bots',
    async (req, reply) => {
      const c = String(req.query?.continent || '').trim().toUpperCase();
      const s = String(req.query?.sector || '').trim().toUpperCase();
      const bots = FIFTY_AUTONOMOUS_BOTS.filter((b) => {
        if (c && c !== 'ALL' && b.continent !== c) return false;
        if (s && s !== 'ALL' && b.sector !== s) return false;
        return true;
      });
      return reply.send({
        copyright: S7_COPYRIGHT,
        tagline: S7_TAGLINE,
        count: bots.length,
        totalBots: FIFTY_AUTONOMOUS_BOTS.length,
        bots,
      });
    }
  );

  fastify.get<{
    Querystring: {
      continent?: string;
      sector?: string;
      jurisdiction?: string;
      origin?: string;
      q?: string;
      limit?: string;
      offset?: string;
    };
  }>('/api/v1/global-crm/leads', async (req, reply) => {
    const c = String(req.query?.continent || '').trim().toUpperCase();
    const s = String(req.query?.sector || '').trim().toUpperCase();
    const j = String(req.query?.jurisdiction || '').trim().toUpperCase();
    const o = String(req.query?.origin || '').trim().toUpperCase();
    const q = String(req.query?.q || '').trim().toLowerCase();
    const allLeads = buildGlobalCrmLeads();
    const filtered = allLeads.filter((l) => {
      if (c && c !== 'ALL' && l.continent !== c) return false;
      if (s && s !== 'ALL' && l.sector !== s) return false;
      if (j && j !== 'ALL' && l.jurisdictionCode !== j) return false;
      if (o && o !== 'ALL' && l.leadOrigin !== o) return false;
      if (
        q &&
        !`${l.organization} ${l.country} ${l.sector} ${l.jurisdictionCode} ${l.assignedBotId} ${l.sectorEntityCode || ''} ${l.leadOrigin}`
          .toLowerCase()
          .includes(q)
      ) {
        return false;
      }
      return true;
    });
    const rawOffset = Number(req.query?.offset);
    const offset = Number.isFinite(rawOffset) && rawOffset >= 0 ? Math.floor(rawOffset) : 0;
    const rawLimit = req.query?.limit !== undefined ? Number(req.query.limit) : undefined;
    const limit =
      rawLimit !== undefined && Number.isFinite(rawLimit) && rawLimit > 0
        ? Math.min(1000, Math.floor(rawLimit))
        : undefined;
    const leads = limit !== undefined ? filtered.slice(offset, offset + limit) : filtered.slice(offset);
    return reply.send({
      copyright: S7_COPYRIGHT,
      tagline: S7_TAGLINE,
      count: leads.length,
      totalFiltered: filtered.length,
      totalAvailable: allLeads.length,
      offset,
      limit: limit ?? null,
      leadsByOrigin: {
        GLOBAL_5SECTOR_PORTAL: allLeads.filter((l) => l.leadOrigin === 'GLOBAL_5SECTOR_PORTAL').length,
        GROUP_9SECTOR_SWARM: allLeads.filter((l) => l.leadOrigin === 'GROUP_9SECTOR_SWARM').length,
        BULK_IMPORTED: allLeads.filter((l) => l.leadOrigin === 'BULK_IMPORTED').length,
      },
      maxBulkImportRows: MAX_BULK_IMPORT_ROWS,
      fbotBlueprintTargetCapacity: 7500,
      fbotBlueprintTargetNote: 'TARGET_CAPACITY_BLUEPRINT — NOT live scraped leads',
      metricType: 'ESTIMATE',
      settledRevenueBaseline: 'ACTUAL R0.00',
      leads,
    });
  });

  fastify.post<{ Body: { leads?: BulkImportLeadInput[] } }>(
    '/api/v1/global-crm/leads/import',
    { bodyLimit: 12 * 1024 * 1024 },
    async (req, reply) => {
      const result = importBulkCrmLeads(req.body?.leads || []);
      return reply.status(result.statusCode).send(result);
    }
  );

  fastify.get('/api/v1/global-crm/leads/overview', async (_req, reply) => {
    const portalLeads = buildGlobalCrmLeads();
    const customerEnquiries = store.getEnquiries().map((e) => ({
      id: e.id,
      displayLabel: e.customerName,
      country: e.country,
      serviceCategory: e.serviceCategory,
      pipelineStage: e.pipelineStage,
      budgetMonthlyZar: e.budgetMonthlyZar,
      leadSource: e.leadSource,
      consentStatus: e.consentGiven ? 'CONSENT_LOGGED' : 'PENDING_CONSENT',
      leadOrigin: 'CUSTOMER_ENQUIRY',
    }));
    const investorLeads = listInvestorLeads().map((inv) => ({
      id: inv.leadId,
      organization: inv.organization,
      stage: inv.stage,
      targetTranche: inv.targetTranche,
      verbalInterestOnly: inv.verbalInterestOnly,
      committedZar: inv.committedZar,
      leadOrigin: 'INVESTOR_PIPELINE',
    }));
    return reply.send({
      copyright: S7_COPYRIGHT,
      tagline: S7_TAGLINE,
      settledRevenueBaseline: 'ACTUAL R0.00',
      fundingStatus: 'TARGET_NOT_SECURED',
      totalAllLeads: portalLeads.length + customerEnquiries.length + investorLeads.length,
      fbotBlueprintTargetCapacity: 7500,
      fbotBlueprintTargetNote: 'TARGET_CAPACITY_BLUEPRINT — NOT live scraped leads',
      sourceBreakdown: {
        GLOBAL_5SECTOR_PORTAL: portalLeads.filter((l) => l.leadOrigin === 'GLOBAL_5SECTOR_PORTAL').length,
        GROUP_9SECTOR_SWARM: portalLeads.filter((l) => l.leadOrigin === 'GROUP_9SECTOR_SWARM').length,
        BULK_IMPORTED: portalLeads.filter((l) => l.leadOrigin === 'BULK_IMPORTED').length,
        CUSTOMER_ENQUIRY: customerEnquiries.length,
        INVESTOR_PIPELINE: investorLeads.length,
      },
      portalLeadsCount: portalLeads.length,
      customerEnquiries,
      investorLeads,
    });
  });

  fastify.get('/api/v1/global-crm/leads/enrichment-status', async (_req, reply) => {
    return reply.send(getEnrichmentStatusSummary());
  });

  fastify.get('/api/v1/global-crm/leads/template.csv', async (_req, reply) => {
    reply.header('Content-Type', 'text/csv; charset=utf-8');
    reply.header('Content-Disposition', 'attachment; filename="switch_universal_crm_enrichment_template.csv"');
    return reply.send(buildCrmTemplateCsv());
  });

  fastify.post<{ Params: { id: string }; Body: LeadContactEnrichmentInput }>(
    '/api/v1/global-crm/leads/:id/enrich',
    async (req, reply) => {
      const result = enrichLeadContact(req.params.id, req.body || {});
      return reply.status(result.statusCode).send(result);
    }
  );

  fastify.post<{ Params: { id: string }; Body: { approved?: boolean } }>(
    '/api/v1/global-crm/leads/:id/approve',
    async (req, reply) => {
      const result = setLeadHumanApproval(req.params.id, Boolean(req.body?.approved));
      return reply.status(result.statusCode).send(result);
    }
  );

  fastify.post<{ Body: { leadId?: string; message?: string } }>(
    '/api/v1/global-crm/opt-out-check',
    async (req, reply) => {
      const message = req.body?.message || '';
      if (req.body?.leadId) {
        const res = suppressLeadByOptOut(req.body.leadId, message);
        return reply.status(res.statusCode).send({ copyright: S7_COPYRIGHT, ...res });
      }
      const matchedWord = detectOptOutWord(message);
      return reply.send({
        copyright: S7_COPYRIGHT,
        optedOut: Boolean(matchedWord),
        matchedWord,
        optOutWords: [...CANONICAL_OPT_OUT_WORDS],
      });
    }
  );

  fastify.post<{ Body: { leadId?: string } }>(
    '/api/v1/global-crm/dispatch-check',
    async (req, reply) => {
      const res = evaluateOutboundDispatchGate(req.body?.leadId || '');
      return reply.status(res.statusCode).send({ copyright: S7_COPYRIGHT, ...res });
    }
  );

  fastify.get<{ Params: { jurisdiction: string } }>(
    '/api/v1/global-crm/disclosure/:jurisdiction',
    async (req, reply) => {
      const policy = getJurisdictionPolicy(req.params.jurisdiction);
      return reply.send({
        copyright: S7_COPYRIGHT,
        tagline: S7_TAGLINE,
        policy,
        supportedJurisdictions: Object.keys(TEN_JURISDICTION_POLICIES),
        optOutWords: [...CANONICAL_OPT_OUT_WORDS],
      });
    }
  );

  // --- V50 Gemini Function-Calling Gateway Routes ---
  fastify.post<{ Body: { text?: string } }>('/api/v1/v50/parse-actions', async (req, reply) => {
    return reply.send({
      copyright: S7_COPYRIGHT,
      ...parseAssistantActions(req.body?.text ?? ''),
    });
  });

  fastify.post<{
    Body: {
      storefront?: string;
      sku?: string;
      currency?: string;
      jurisdiction?: string;
      partnerRef?: string;
    };
  }>('/api/v1/v50/escrow-order', async (req, reply) => {
    try {
      const order = issueV50EscrowOrder({
        storefront: (req.body?.storefront || '') as V50Storefront,
        sku: req.body?.sku || '',
        currency: req.body?.currency || '',
        jurisdiction: req.body?.jurisdiction,
        partnerRef: req.body?.partnerRef,
      });
      return reply.status(402).send(order);
    } catch (err) {
      return reply.status(400).send({ error: 'Bad Request', message: (err as Error).message });
    }
  });

  fastify.post<{ Body: Partial<OutboundMarketTarget> }>('/api/v1/v50/outbound-lead', async (req, reply) => {
    try {
      const lead = generatePrecisionOutboundLead(req.body as OutboundMarketTarget);
      return reply.send(lead);
    } catch (err) {
      return reply.status(400).send({ error: 'Bad Request', message: (err as Error).message });
    }
  });

  fastify.post<{
    Body: {
      continent?: string;
      countryCode?: string;
      jurisdiction?: string;
      sector?: string;
      originType?: string;
      organizationOrName?: string;
      contactOrPortalUrl?: string;
    };
  }>('/api/v1/v50/route-crm-lead', async (req, reply) => {
    try {
      const routed = ingestAndRouteGlobalCrmLead({
        continent: (req.body?.continent || '') as CrmContinent,
        countryCode: req.body?.countryCode || '',
        jurisdiction: req.body?.jurisdiction || '',
        sector: (req.body?.sector || '') as CrmSector,
        originType: (req.body?.originType || 'PUBLIC_CORPORATE_PORTAL') as V50LeadOriginType,
        organizationOrName: req.body?.organizationOrName || '',
        contactOrPortalUrl: req.body?.contactOrPortalUrl || '',
      });
      return reply.send(routed);
    } catch (err) {
      return reply.status(400).send({ error: 'Bad Request', message: (err as Error).message });
    }
  });

  fastify.post<{ Body: { prompt?: string; systemInstruction?: string } }>(
    '/api/v1/v50/assistant',
    async (req, reply) => {
      const prompt = (req.body?.prompt || '').trim();
      if (!prompt) {
        return reply.status(400).send({ error: 'Bad Request', message: 'prompt is required.' });
      }
      try {
        const result = await runGoogleAIStudioV50(prompt, req.body?.systemInstruction || SYSTEM_INSTRUCTIONS);
        return reply.send(result);
      } catch (err) {
        const msg = (err as Error).message || 'V50 AI Gateway error';
        const status = msg.includes('GEMINI_API_KEY') ? 503 : 502;
        return reply.status(status).send({
          error: status === 503 ? 'Service Unavailable' : 'Bad Gateway',
          message: msg,
        });
      }
    }
  );
};
