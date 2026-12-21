/**
 * SWITCH UNIVERSAL CORE — PARTNER MANAGEMENT API
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { randomUUID } from 'node:crypto';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';
import type { PartnerType, PartnerAgreementStatus } from '../types/index.js';

export const partnerRoutes: FastifyPluginAsync = async (fastify) => {
  // Public or inbound partner registration application
  fastify.post('/api/v1/partners/apply', async (request, reply) => {
    const body = request.body as {
      businessName: string;
      partnerType: PartnerType;
      country?: string;
      contactPerson: string;
      contactEmail: string;
      contactPhone?: string;
      proposedCommissionRatePct?: number;
    };

    if (!body.businessName || !body.contactEmail || !body.contactPerson) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'businessName, contactPerson, and contactEmail are required',
      });
    }

    // Generate unique referral tracking code
    const baseCode = body.businessName.replace(/[^a-zA-Z0-9]/g, '').substring(0, 6).toUpperCase();
    const referralCode = `${baseCode}-${Math.floor(1000 + Math.random() * 9000)}`;

    const partner = store.createPartner({
      businessName: body.businessName,
      partnerType: body.partnerType || 'REFERRAL',
      country: body.country || 'South Africa',
      contactPerson: body.contactPerson,
      contactEmail: body.contactEmail,
      contactPhone: body.contactPhone,
      agreementStatus: 'SUBMITTED',
      agreedCommissionRatePct: body.proposedCommissionRatePct || 10.0,
      referralCode,
    });

    store.recordAudit({
      userId: 'PARTNER_PORTAL',
      userRole: 'APPLICANT',
      action: 'PARTNER_APPLICATION_SUBMITTED',
      entityType: 'PARTNER',
      entityId: partner.id,
      details: { businessName: partner.businessName, partnerType: partner.partnerType },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Partner application submitted for governance review',
      data: {
        partnerId: partner.id,
        referralCode: partner.referralCode,
        status: partner.agreementStatus,
      },
    });
  });

  // Protected: List partners
  fastify.get(
    '/api/v1/partners',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { status } = request.query as { status?: PartnerAgreementStatus };
      const partners = store.getPartners(status);
      return reply.send({
        success: true,
        count: partners.length,
        data: partners,
      });
    }
  );

  // Protected: Review & approval workflow
  fastify.patch(
    '/api/v1/partners/:id',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as {
        agreementStatus?: PartnerAgreementStatus;
        agreedCommissionRatePct?: number;
        contractReference?: string;
      };

      const existing = store.getPartner(id);
      if (!existing) {
        return reply.status(404).send({ error: 'Not Found', message: `Partner ${id} not found` });
      }

      const updates: Record<string, unknown> = { ...body };
      if (body.agreementStatus === 'APPROVED') {
        updates.approvedBy = request.user?.userId;
        updates.approvedAt = new Date().toISOString();
        if (!existing.contractReference && !body.contractReference) {
          updates.contractReference = `CTR-2026-${Math.floor(10000 + Math.random() * 90000)}`;
        }
      }

      const updated = store.updatePartner(id, updates);

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: body.agreementStatus ? `PARTNER_STATUS_${body.agreementStatus}` : 'PARTNER_UPDATED',
        entityType: 'PARTNER',
        entityId: id,
        details: { previousStatus: existing.agreementStatus, newStatus: body.agreementStatus, updates },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: 'Partner agreement updated successfully',
        data: updated,
      });
    }
  );
};
