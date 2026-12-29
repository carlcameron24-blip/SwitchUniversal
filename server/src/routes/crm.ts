/**
 * SWITCH UNIVERSAL CORE — CUSTOMER CRM & ENQUIRIES API
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';
import type { CrmPipelineStage } from '../types/index.js';

function csvCell(value: unknown): string {
  let text = String(value ?? '');
  if (/^[=+\-@\t\r]/.test(text)) text = `'${text}`;
  return `"${text.replace(/"/g, '""')}"`;
}

export const crmRoutes: FastifyPluginAsync = async (fastify) => {
  // Public or lead capture enquiry submission (requires explicit user consent)
  fastify.post('/api/v1/crm/enquiries', async (request, reply) => {
    const body = request.body as {
      customerName: string;
      email: string;
      telephone: string;
      country?: string;
      postalCode: string;
      serviceCategory: string;
      currentProvider?: string;
      budgetMonthlyZar: number;
      customerRequirements?: string;
      selectedOfferId?: string;
      selectedOfferTitle?: string;
      leadSource?: string;
      referralPartnerId?: string;
      consentGiven: boolean;
    };

    if (!body.customerName || !body.email || !body.telephone || !body.postalCode) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'customerName, email, telephone, and postalCode are required',
      });
    }

    if (!body.consentGiven) {
      return reply.status(400).send({
        error: 'Consent Required',
        message: 'Explicit customer consent is required under privacy and regulatory standards to process enquiries',
      });
    }

    const enquiry = store.createEnquiry({
      customerName: body.customerName,
      email: body.email,
      telephone: body.telephone,
      country: body.country || 'South Africa',
      postalCode: body.postalCode,
      serviceCategory: body.serviceCategory || 'Internet',
      currentProvider: body.currentProvider,
      budgetMonthlyZar: body.budgetMonthlyZar || 0.0,
      customerRequirements: body.customerRequirements,
      selectedOfferId: body.selectedOfferId,
      selectedOfferTitle: body.selectedOfferTitle,
      leadSource: body.leadSource || 'Switch Universal Web Comparison',
      referralPartnerId: body.referralPartnerId,
      pipelineStage: 'NEW',
      consentGiven: true,
      consentTimestamp: new Date().toISOString(),
      consentIpAddress: request.ip,
    });

    store.recordAudit({
      userId: 'ANONYMOUS_WEB',
      userRole: 'CUSTOMER',
      action: 'ENQUIRY_CAPTURED',
      entityType: 'CUSTOMER_ENQUIRY',
      entityId: enquiry.id,
      details: { serviceCategory: enquiry.serviceCategory, postalCode: enquiry.postalCode },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Enquiry submitted successfully. A specialist will follow up.',
      data: {
        enquiryId: enquiry.id,
        stage: enquiry.pipelineStage,
        consentTimestamp: enquiry.consentTimestamp,
      },
    });
  });

  // Protected: List enquiries in CRM pipeline
  fastify.get(
    '/api/v1/crm/enquiries',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'PARTNER'])] },
    async (request, reply) => {
      const { stage, search } = request.query as {
        stage?: CrmPipelineStage;
        search?: string;
      };

      const enquiries = store.getEnquiries(stage, search);
      return reply.send({
        success: true,
        count: enquiries.length,
        data: enquiries,
      });
    }
  );

  // Protected: Pipeline stage progression & customer notes
  fastify.patch(
    '/api/v1/crm/enquiries/:id',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as {
        pipelineStage?: CrmPipelineStage;
        notes?: string;
        nextFollowUpAt?: string;
        assignedAgentId?: string;
      };

      const existing = store.getEnquiry(id);
      if (!existing) {
        return reply.status(404).send({ error: 'Not Found', message: `Enquiry ${id} not found` });
      }

      const updated = store.updateEnquiry(id, body);

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: body.pipelineStage ? `CRM_STAGE_CHANGED_TO_${body.pipelineStage}` : 'CRM_ENQUIRY_UPDATED',
        entityType: 'CUSTOMER_ENQUIRY',
        entityId: id,
        details: { previousStage: existing.pipelineStage, newStage: body.pipelineStage, notes: body.notes },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: 'Enquiry updated successfully',
        data: updated,
      });
    }
  );

  // Protected: CSV Export for reporting & CRM synchronization
  fastify.get(
    '/api/v1/crm/export-csv',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const enquiries = store.getEnquiries();

      const headers = [
        'ID',
        'Customer Name',
        'Email',
        'Phone',
        'Country',
        'Postal Code',
        'Category',
        'Budget (ZAR)',
        'Stage',
        'Selected Offer',
        'Lead Source',
        'Consent Date',
        'Created Date',
      ];

      const rows = enquiries.map((e) => [
        csvCell(e.id),
        csvCell(e.customerName),
        csvCell(e.email),
        csvCell(e.telephone),
        csvCell(e.country),
        csvCell(e.postalCode),
        csvCell(e.serviceCategory),
        csvCell(e.budgetMonthlyZar.toFixed(2)),
        csvCell(e.pipelineStage),
        csvCell(e.selectedOfferTitle || 'None'),
        csvCell(e.leadSource),
        csvCell(e.consentTimestamp),
        csvCell(e.createdAt),
      ]);

      const csvContent = [headers.join(','), ...rows.map((r) => r.join(','))].join('\n');

      reply.header('Content-Type', 'text/csv');
      reply.header('Content-Disposition', 'attachment; filename="switch_universal_crm_enquiries.csv"');
      return reply.send(csvContent);
    }
  );

  // Protected: Soft delete / GDPR / POPIA data retention
  fastify.delete(
    '/api/v1/crm/enquiries/:id',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const success = store.softDeleteEnquiry(id);
      if (!success) {
        return reply.status(404).send({ error: 'Not Found', message: `Enquiry ${id} not found` });
      }

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'SUPER_ADMIN',
        action: 'CRM_ENQUIRY_SOFT_DELETED',
        entityType: 'CUSTOMER_ENQUIRY',
        entityId: id,
        details: { reason: 'Data privacy / retention policy' },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: `Enquiry ${id} archived per privacy policy`,
      });
    }
  );
};
