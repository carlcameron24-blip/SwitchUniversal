/**
 * SWITCHVOYAGE & INSURE UNIVERSAL — TRAVEL PASSES & INSURANCE REFERRALS API
 * Version 1.1.0 — Live Integration & Commercial Operations
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';

export const voyageRoutes: FastifyPluginAsync = async (fastify) => {
  const REGULATORY_DISCLOSURE =
    'SwitchVoyage & Insure Universal operates strictly as a worldwide travel connectivity engine (AS329000 roaming) and authorized insurance referral directory. Switch Universal does not underwrite insurance policies or act as an unlicensed insurance broker.';

  // ---------------------------------------------------------------------------
  // 1. Travel Catalogue & Packages
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/voyage/catalog', async (request, reply) => {
    const { category } = request.query as { category?: string };
    const items = store.getVoyageCatalog(category);
    return reply.send({
      success: true,
      governanceNotice: REGULATORY_DISCLOSURE,
      count: items.length,
      data: items,
    });
  });

  fastify.post(
    '/api/v1/voyage/catalog',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        title: string;
        category: string;
        destinationCountries?: string[];
        providerName: string;
        pricingEstimateZar: number;
      };

      if (!body.title || !body.category || !body.providerName || !body.pricingEstimateZar) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'title, category, providerName, and pricingEstimateZar are required',
        });
      }

      const item = store.createVoyageCatalogItem({
        title: body.title.trim(),
        category: body.category.trim(),
        destinationCountries: body.destinationCountries || ['Global 195 Countries'],
        providerName: body.providerName.trim(),
        pricingEstimateZar: body.pricingEstimateZar,
        isActive: true,
      });

      return reply.status(201).send({
        success: true,
        data: item,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 2. Global Coverage Countries Directory (195 Countries)
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/voyage/coverage-countries', async (request, reply) => {
    const regions = [
      {
        region: 'Southern Africa (SADC)',
        countriesCount: 16,
        primaryNetworks: ['Vodacom', 'MTN', 'Econet', 'Airtel'],
        carrierPeering: 'AS329000 Direct Peering at NAPAfrica & JINX',
      },
      {
        region: 'Europe & United Kingdom',
        countriesCount: 44,
        primaryNetworks: ['Vodafone', 'EE', 'Orange', 'Telefónica'],
        carrierPeering: 'London LINX & Frankfurt DE-CIX Interconnects',
      },
      {
        region: 'North & South America',
        countriesCount: 35,
        primaryNetworks: ['AT&T', 'T-Mobile', 'Verizon', 'Claro'],
        carrierPeering: 'Equinix Ashburn & Miami Americas Gateway',
      },
      {
        region: 'Middle East & Asia Pacific',
        countriesCount: 52,
        primaryNetworks: ['e& (Etisalat)', 'Singtel', 'Telstra', 'NTT'],
        carrierPeering: 'Singapore Equinix & Dubai UAE-IX Peering',
      },
      {
        region: 'Rest of World / Islands',
        countriesCount: 48,
        primaryNetworks: ['Multi-IMSI Roaming Consortium Partners'],
        carrierPeering: 'Global Tier-1 Transit (IPXO, BICS, Tata)',
      },
    ];

    return reply.send({
      success: true,
      totalCountriesCovered: 195,
      autonomousSystem: 'AS329000',
      data: regions,
    });
  });

  // ---------------------------------------------------------------------------
  // 3. Affirmative Consent Insurance & Travel Referral
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/voyage/referrals', async (request, reply) => {
    const body = request.body as {
      partnerId: string;
      customerName: string;
      customerEmail: string;
      customerPhone: string;
      serviceInterest: string;
      destinationCountry?: string;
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
        message: 'Customer affirmative consent is legally required before submitting travel insurance partner referrals.',
      });
    }

    const partner = store.getPartner(body.partnerId);
    if (!partner) {
      return reply.status(404).send({ error: 'Not Found', message: `Partner ${body.partnerId} not found` });
    }

    const event = store.recordPartnerReferral({
      tenantId: 'default',
      subsidiaryCode: 'SWITCH_VOYAGE_INSURE',
      partnerId: partner.id,
      partnerName: partner.businessName,
      customerName: body.customerName.trim(),
      customerEmail: body.customerEmail.toLowerCase().trim(),
      customerPhone: body.customerPhone.trim(),
      serviceInterest: body.serviceInterest || `Travel Protection for ${body.destinationCountry || 'International'}`,
      consentRecorded: true,
      referralStatus: 'BROKER_DISPATCHED',
      referralFeePayableZar: 180.0,
      partnerAcknowledgedAt: new Date().toISOString(),
    });

    store.recordAudit({
      userId: body.customerEmail,
      userRole: 'CUSTOMER',
      action: 'VOYAGE_INSURANCE_REFERRAL_DISPATCHED',
      entityType: 'PARTNER_REFERRAL_EVENT',
      entityId: event.id,
      details: { broker: partner.businessName, destination: body.destinationCountry },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Referral dispatched with recorded customer consent to authorized insurance broker.',
      governanceNotice: REGULATORY_DISCLOSURE,
      data: event,
    });
  });
};
