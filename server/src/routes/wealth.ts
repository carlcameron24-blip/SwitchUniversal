/**
 * SWITCHWEALTH UNIVERSAL — FINANCIAL DISCOVERY & AUTHORIZED FSP REFERRALS API
 * Version 1.1.0 — Live Integration & Commercial Operations
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';

export const wealthRoutes: FastifyPluginAsync = async (fastify) => {
  const REGULATORY_DISCLOSURE =
    'Non-custodial directory: SwitchWealth Universal does not accept customer deposits, issue financial products, or conduct unlicensed financial advice. All regulated financial activities are provided solely by authorized Financial Services Providers (FSPs).';

  // ---------------------------------------------------------------------------
  // 1. Financial Services Catalog
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/wealth/catalog', async (request, reply) => {
    const { category } = request.query as { category?: string };
    const items = store.getWealthCatalog(category);
    return reply.send({
      success: true,
      governanceNotice: REGULATORY_DISCLOSURE,
      count: items.length,
      data: items,
    });
  });

  fastify.post(
    '/api/v1/wealth/catalog',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        title: string;
        category: string;
        authorizedFspName: string;
        fspLicenseNumber: string;
        description: string;
      };

      if (!body.title || !body.category || !body.authorizedFspName || !body.fspLicenseNumber) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'title, category, authorizedFspName, and fspLicenseNumber are required',
        });
      }

      const item = store.createWealthCatalogItem({
        title: body.title.trim(),
        category: body.category.trim(),
        authorizedFspName: body.authorizedFspName.trim(),
        fspLicenseNumber: body.fspLicenseNumber.trim(),
        description: body.description || '',
        isActive: true,
      });

      return reply.status(201).send({
        success: true,
        data: item,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 2. Authorized FSP Partner Directory
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/wealth/providers', async (request, reply) => {
    const partners = store.getPartners();
    return reply.send({
      success: true,
      governanceNotice: REGULATORY_DISCLOSURE,
      count: partners.length,
      data: partners,
    });
  });

  // ---------------------------------------------------------------------------
  // 3. Affirmative Consent Customer Referral
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/wealth/referrals', async (request, reply) => {
    const body = request.body as {
      partnerId: string;
      customerName: string;
      customerEmail: string;
      customerPhone: string;
      serviceInterest: string;
      consentRecorded: boolean;
    };

    if (!body.partnerId || !body.customerName || !body.customerEmail) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'partnerId, customerName, and customerEmail are required',
      });
    }

    if (!body.consentRecorded) {
      return reply.status(400).send({
        error: 'Consent Required',
        message: 'Explicit affirmative customer consent is legally required under POPIA/FAIS before transferring lead data to an FSP.',
      });
    }

    const partner = store.getPartner(body.partnerId);
    if (!partner) {
      return reply.status(404).send({ error: 'Not Found', message: `Partner ${body.partnerId} not found` });
    }

    const event = store.recordPartnerReferral({
      tenantId: 'default',
      subsidiaryCode: 'SWITCH_WEALTH',
      partnerId: partner.id,
      partnerName: partner.businessName,
      customerName: body.customerName.trim(),
      customerEmail: body.customerEmail.toLowerCase().trim(),
      customerPhone: body.customerPhone.trim(),
      serviceInterest: body.serviceInterest || 'Wealth Management & FX Facilities',
      consentRecorded: true,
      referralStatus: 'FSP_DISPATCHED',
      referralFeePayableZar: 250.0,
      partnerAcknowledgedAt: new Date().toISOString(),
    });

    store.recordAudit({
      userId: body.customerEmail,
      userRole: 'CUSTOMER',
      action: 'WEALTH_FSP_REFERRAL_DISPATCHED',
      entityType: 'PARTNER_REFERRAL_EVENT',
      entityId: event.id,
      details: { fsp: partner.businessName, interest: body.serviceInterest },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Referral dispatched with recorded customer consent to authorized FSP.',
      governanceNotice: REGULATORY_DISCLOSURE,
      data: event,
    });
  });

  // ---------------------------------------------------------------------------
  // 4. FX Rate Comparison Architecture (Indicative Market Data)
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/wealth/fx-rates', async (request, reply) => {
    const rates = [
      { pair: 'USD/ZAR', indicativeBid: 17.45, indicativeAsk: 17.52, spreadPct: 0.4, metricType: 'ESTIMATE' },
      { pair: 'EUR/ZAR', indicativeBid: 19.12, indicativeAsk: 19.20, spreadPct: 0.42, metricType: 'ESTIMATE' },
      { pair: 'GBP/ZAR', indicativeBid: 22.35, indicativeAsk: 22.45, spreadPct: 0.45, metricType: 'ESTIMATE' },
      { pair: 'AED/ZAR', indicativeBid: 4.75, indicativeAsk: 4.77, spreadPct: 0.42, metricType: 'ESTIMATE' },
    ];

    return reply.send({
      success: true,
      baseCurrency: 'ZAR',
      metricType: 'ESTIMATE',
      disclaimer: 'Indicative benchmark rates for comparison only. Live settlement rates are locked upon execution by authorized treasury banking partners.',
      data: rates,
    });
  });
};
