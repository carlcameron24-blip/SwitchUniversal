/**
 * SWITCH UNIVERSAL CORE — PROVIDER MANAGEMENT API
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';
import type { ProviderVerificationStatus, OfferVerificationBadge, OfferStatus } from '../types/index.js';

export const providerRoutes: FastifyPluginAsync = async (fastify) => {
  // Public directory or authenticated listing
  fastify.get('/api/v1/providers', async (request, reply) => {
    const { country, status } = request.query as {
      country?: string;
      status?: ProviderVerificationStatus;
    };
    const providers = store.getProviders(country, status);
    return reply.send({
      success: true,
      count: providers.length,
      data: providers,
    });
  });

  fastify.get('/api/v1/providers/:id', async (request, reply) => {
    const { id } = request.params as { id: string };
    const provider = store.getProvider(id);
    if (!provider) {
      return reply.status(404).send({ error: 'Not Found', message: `Provider ${id} not found` });
    }
    const offers = store.getOffers(id);
    return reply.send({
      success: true,
      data: {
        ...provider,
        offers,
      },
    });
  });

  // Protected: Create provider
  fastify.post(
    '/api/v1/providers',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        companyName: string;
        tradingName?: string;
        registrationNumber?: string;
        country: string;
        countryCode: string;
        serviceCategories: string;
        websiteUrl?: string;
        contactEmail: string;
        contactPhone?: string;
        coverageAreas: string;
        verificationStatus?: ProviderVerificationStatus;
        verificationEvidence?: string;
        isPartner?: boolean;
      };

      if (!body.companyName || !body.contactEmail || !body.coverageAreas) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'companyName, contactEmail, and coverageAreas are required fields',
        });
      }

      const provider = store.createProvider({
        companyName: body.companyName,
        tradingName: body.tradingName,
        registrationNumber: body.registrationNumber,
        country: body.country || 'South Africa',
        countryCode: body.countryCode || 'ZA',
        serviceCategories: body.serviceCategories || 'Internet',
        websiteUrl: body.websiteUrl,
        contactEmail: body.contactEmail,
        contactPhone: body.contactPhone,
        coverageAreas: body.coverageAreas,
        verificationStatus: body.verificationStatus || 'IN_REVIEW',
        verificationEvidence: body.verificationEvidence,
        isPartner: body.isPartner ?? false,
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'PROVIDER_CREATED',
        entityType: 'PROVIDER',
        entityId: provider.id,
        details: { companyName: provider.companyName, country: provider.country },
        ipAddress: request.ip,
      });

      return reply.status(201).send({
        success: true,
        message: 'Provider registered successfully',
        data: provider,
      });
    }
  );

  // Protected: Verification workflow and updates
  fastify.patch(
    '/api/v1/providers/:id',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as {
        verificationStatus?: ProviderVerificationStatus;
        verificationEvidence?: string;
        reviewHistoryNotes?: string;
        coverageAreas?: string;
        serviceCategories?: string;
        isPartner?: boolean;
      };

      const existing = store.getProvider(id);
      if (!existing) {
        return reply.status(404).send({ error: 'Not Found', message: `Provider ${id} not found` });
      }

      const updates: Record<string, unknown> = { ...body };
      if (body.verificationStatus === 'VERIFIED') {
        updates.lastVerifiedAt = new Date().toISOString();
        updates.verifiedBy = request.user?.userId;
      }

      const updated = store.updateProvider(id, updates);

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: body.verificationStatus ? `PROVIDER_VERIFICATION_${body.verificationStatus}` : 'PROVIDER_UPDATED',
        entityType: 'PROVIDER',
        entityId: id,
        details: { previousStatus: existing.verificationStatus, newStatus: body.verificationStatus, updates },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: 'Provider updated successfully',
        data: updated,
      });
    }
  );

  // Offers Listing
  fastify.get('/api/v1/offers', async (request, reply) => {
    const { category, providerId } = request.query as { category?: string; providerId?: string };
    const offers = store.getOffers(providerId, category);
    return reply.send({
      success: true,
      count: offers.length,
      data: offers,
    });
  });

  // Create Provider Offer
  fastify.post(
    '/api/v1/offers',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        providerId: string;
        title: string;
        category: string;
        monthlyPriceZar: number;
        setupFeeZar?: number;
        cancellationFeeZar?: number;
        speedOrAllowance: string;
        unlimitedData?: boolean;
        contractLengthMonths?: number;
        verificationBadge?: OfferVerificationBadge;
        status?: OfferStatus;
      };

      if (!body.providerId || !body.title || body.monthlyPriceZar == null) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'providerId, title, and monthlyPriceZar are required',
        });
      }

      const offer = store.createOffer({
        providerId: body.providerId,
        title: body.title,
        category: body.category || 'Fibre',
        monthlyPriceZar: body.monthlyPriceZar,
        setupFeeZar: body.setupFeeZar ?? 0.0,
        cancellationFeeZar: body.cancellationFeeZar ?? 0.0,
        speedOrAllowance: body.speedOrAllowance || 'Standard Speed',
        unlimitedData: body.unlimitedData ?? true,
        contractLengthMonths: body.contractLengthMonths ?? 0,
        status: body.status || 'ACTIVE',
        verificationBadge: body.verificationBadge || 'VERIFIED_OFFER',
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'OFFER_CREATED',
        entityType: 'PROVIDER_OFFER',
        entityId: offer.id,
        details: { title: offer.title, monthlyPriceZar: offer.monthlyPriceZar },
        ipAddress: request.ip,
      });

      return reply.status(201).send({
        success: true,
        message: 'Offer created successfully',
        data: offer,
      });
    }
  );
};
