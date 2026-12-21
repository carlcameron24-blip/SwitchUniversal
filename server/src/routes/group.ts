/**
 * SWITCH UNIVERSAL GROUP — CONSOLIDATED SUBSIDIARIES, CRM & REFERRAL ROUTES
 * Version 0.7.0 — Group Commercial Activation
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { randomUUID } from 'node:crypto';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';
import type { GroupSubsidiaryCode, CrmOpportunityStage, FinancialMetricType } from '../types/index.js';

export const groupRoutes: FastifyPluginAsync = async (fastify) => {
  // ---------------------------------------------------------------------------
  // 1. Group Overview & Consolidated Financials
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/group/overview', async (request, reply) => {
    const overview = store.getGroupOverview();
    return reply.send({
      success: true,
      data: overview,
    });
  });

  fastify.get('/api/v1/group/financial-summaries', async (request, reply) => {
    const { subsidiaryCode } = request.query as { subsidiaryCode?: GroupSubsidiaryCode };
    const summaries = store.getSubsidiaryFinancialSummaries(subsidiaryCode);

    return reply.send({
      success: true,
      governanceNotice: 'All financial figures are strictly classified: ACTUAL (audited/cleared), ESTIMATE (modeled usage/fees), or PROJECTION (forward pipeline).',
      count: summaries.length,
      data: summaries,
    });
  });

  // ---------------------------------------------------------------------------
  // 2. Shared Group CRM (Accounts, Opportunities, Contacts)
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/group/crm/accounts',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'PARTNER'])] },
    async (request, reply) => {
      const { subsidiaryCode } = request.query as { subsidiaryCode?: GroupSubsidiaryCode };
      const accounts = store.getCrmAccounts(subsidiaryCode);
      return reply.send({
        success: true,
        count: accounts.length,
        data: accounts,
      });
    }
  );

  fastify.post(
    '/api/v1/group/crm/accounts',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        subsidiaryCode?: GroupSubsidiaryCode;
        accountName: string;
        industry?: string;
        country?: string;
        countryCode?: string;
        postalCode?: string;
        annualRevenueEstimateZar?: number;
      };

      if (!body.accountName) {
        return reply.status(400).send({ error: 'Bad Request', message: 'accountName is required' });
      }

      const account = store.createCrmAccount({
        tenantId: request.user?.tenantId || 'default',
        subsidiaryCode: body.subsidiaryCode || 'SWITCH_CORE',
        accountName: body.accountName.trim(),
        industry: body.industry,
        country: body.country || 'South Africa',
        countryCode: body.countryCode || 'ZA',
        postalCode: body.postalCode || '4068',
        annualRevenueEstimateZar: body.annualRevenueEstimateZar,
      });

      return reply.status(201).send({
        success: true,
        data: account,
      });
    }
  );

  fastify.get(
    '/api/v1/group/crm/opportunities',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'PARTNER'])] },
    async (request, reply) => {
      const { subsidiaryCode } = request.query as { subsidiaryCode?: GroupSubsidiaryCode };
      const opps = store.getCrmOpportunities(subsidiaryCode);
      const totalEstimatedZar = opps.reduce((sum, o) => sum + o.estimatedDealValueZar, 0);
      const totalWeightedZar = opps.reduce((sum, o) => sum + o.weightedValueZar, 0);

      return reply.send({
        success: true,
        count: opps.length,
        pipelineMetrics: {
          totalPipelineZar: totalEstimatedZar,
          weightedPipelineZar: totalWeightedZar,
          metricLabel: 'ESTIMATE',
        },
        data: opps,
      });
    }
  );

  fastify.post(
    '/api/v1/group/crm/opportunities',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        accountId?: string;
        subsidiaryCode?: GroupSubsidiaryCode;
        opportunityName: string;
        stage?: CrmOpportunityStage;
        estimatedDealValueZar: number;
        probabilityPct?: number;
        expectedCloseDate: string;
        dealOwner?: string;
        leadSource?: string;
      };

      if (!body.opportunityName || !body.estimatedDealValueZar || !body.expectedCloseDate) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'opportunityName, estimatedDealValueZar, and expectedCloseDate are required',
        });
      }

      const opp = store.createCrmOpportunity({
        tenantId: request.user?.tenantId || 'default',
        accountId: body.accountId,
        subsidiaryCode: body.subsidiaryCode || 'SWITCH_CORE',
        opportunityName: body.opportunityName.trim(),
        stage: body.stage || 'DISCOVERY',
        estimatedDealValueZar: body.estimatedDealValueZar,
        probabilityPct: body.probabilityPct !== undefined ? body.probabilityPct : 20,
        expectedCloseDate: body.expectedCloseDate,
        dealOwner: body.dealOwner || request.user?.email || 'Commercial Lead',
        leadSource: body.leadSource || 'Customer Portal Enquiry',
      });

      return reply.status(201).send({
        success: true,
        data: opp,
      });
    }
  );

  fastify.post(
    '/api/v1/group/crm/contacts',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        accountId?: string;
        subsidiaryCode?: GroupSubsidiaryCode;
        firstName: string;
        lastName: string;
        email: string;
        phone: string;
        jobTitle?: string;
        consentGiven: boolean;
      };

      if (!body.firstName || !body.lastName || !body.email || !body.phone) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'firstName, lastName, email, and phone are required',
        });
      }

      if (!body.consentGiven) {
        return reply.status(400).send({
          error: 'Consent Required',
          message: 'Customer consent must be affirmatively captured under POPIA/GDPR regulations',
        });
      }

      const contact = store.createCrmContact({
        tenantId: request.user?.tenantId || 'default',
        accountId: body.accountId,
        subsidiaryCode: body.subsidiaryCode || 'SWITCH_CORE',
        firstName: body.firstName.trim(),
        lastName: body.lastName.trim(),
        email: body.email.toLowerCase().trim(),
        phone: body.phone.trim(),
        jobTitle: body.jobTitle,
        consentGiven: true,
      });

      return reply.status(201).send({
        success: true,
        data: contact,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 3. SwitchWealth & SwitchVoyage/Insure (Consent-Based Referrals)
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/group/referrals', async (request, reply) => {
    const body = request.body as {
      subsidiaryCode: 'SWITCH_WEALTH' | 'SWITCH_VOYAGE_INSURE';
      partnerId: string;
      customerName: string;
      customerEmail: string;
      customerPhone: string;
      serviceInterest: string;
      consentRecorded: boolean;
      referralFeePayableZar?: number;
    };

    if (!body.subsidiaryCode || !body.partnerId || !body.customerName || !body.customerEmail) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'subsidiaryCode, partnerId, customerName, and customerEmail are required',
      });
    }

    if (!body.consentRecorded) {
      return reply.status(400).send({
        error: 'Consent Required',
        message: 'Referrals to third-party financial or travel partners strictly require recorded customer consent.',
      });
    }

    const partner = store.getPartner(body.partnerId);
    if (!partner) {
      return reply.status(404).send({ error: 'Not Found', message: `Partner ${body.partnerId} not found` });
    }

    const event = store.recordPartnerReferral({
      tenantId: 'default',
      subsidiaryCode: body.subsidiaryCode,
      partnerId: partner.id,
      partnerName: partner.businessName,
      customerName: body.customerName.trim(),
      customerEmail: body.customerEmail.toLowerCase().trim(),
      customerPhone: body.customerPhone.trim(),
      serviceInterest: body.serviceInterest,
      consentRecorded: true,
      referralStatus: 'HANDOVER_COMPLETED',
      referralFeePayableZar: body.referralFeePayableZar || 150.0,
      partnerAcknowledgedAt: new Date().toISOString(),
    });

    store.recordAudit({
      userId: body.customerEmail,
      userRole: 'CUSTOMER',
      action: 'CONSENT_REFERRAL_DISPATCHED',
      entityType: 'PARTNER_REFERRAL_EVENT',
      entityId: event.id,
      details: { subsidiary: body.subsidiaryCode, partner: partner.businessName },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Referral dispatched with recorded consent to authorized partner.',
      complianceNotice: 'Non-custodial referral only: Switch Universal does not give financial advice or issue insurance policies directly.',
      data: event,
    });
  });

  fastify.get(
    '/api/v1/group/referrals',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'PARTNER'])] },
    async (request, reply) => {
      const { subsidiaryCode } = request.query as { subsidiaryCode?: GroupSubsidiaryCode };
      const referrals = store.getPartnerReferrals(subsidiaryCode);
      return reply.send({
        success: true,
        count: referrals.length,
        data: referrals,
      });
    }
  );

  fastify.post(
    '/api/v1/group/commercial/reconciliation-batches',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        subsidiaryCode: GroupSubsidiaryCode;
        totalCommissionPayableZar: number;
        totalRecordsCount: number;
      };

      const randomNum = Math.floor(1000 + Math.random() * 9000);
      const batch = store.createReconciliationBatch({
        batchReference: `REC-${body.subsidiaryCode}-2026-${randomNum}`,
        subsidiaryCode: body.subsidiaryCode,
        totalCommissionPayableZar: body.totalCommissionPayableZar,
        totalRecordsCount: body.totalRecordsCount,
        status: 'RECONCILED_AWAITING_PAYOUT',
        reconciledBy: request.user?.email || 'Commercial Finance Lead',
      });

      return reply.status(201).send({
        success: true,
        message: 'Reconciliation batch approved and staged for payout settlement',
        data: batch,
      });
    }
  );

  fastify.get(
    '/api/v1/group/commercial/reconciliation-batches',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const batches = store.getReconciliationBatches();
      return reply.send({
        success: true,
        count: batches.length,
        data: batches,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 4. Switch Research Universal (R&D Projects & Deliverables)
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/group/research/projects', async (request, reply) => {
    const projects = store.getResearchProjects();
    return reply.send({
      success: true,
      count: projects.length,
      data: projects,
    });
  });

  fastify.post(
    '/api/v1/group/research/projects',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        projectCode: string;
        title: string;
        leadResearcher?: string;
        researchFocus: string;
        prototypeStage?: string;
        openSourceComponent?: boolean;
        budgetAllocatedZar?: number;
        milestonesCount?: number;
      };

      const project = store.createResearchProject({
        projectCode: body.projectCode,
        title: body.title,
        leadResearcher: body.leadResearcher || 'Switch Advanced Networking Lab (af-south-1)',
        researchFocus: body.researchFocus,
        prototypeStage: body.prototypeStage || 'SPECIFICATION_DRAFT',
        openSourceComponent: body.openSourceComponent ?? true,
        budgetAllocatedZar: body.budgetAllocatedZar || 100000.0,
        milestonesCount: body.milestonesCount || 4,
      });

      return reply.status(201).send({
        success: true,
        data: project,
      });
    }
  );

  fastify.get('/api/v1/group/research/deliverables', async (request, reply) => {
    const { projectCode } = request.query as { projectCode?: string };
    const deliverables = store.getResearchDeliverables(projectCode);
    return reply.send({
      success: true,
      count: deliverables.length,
      data: deliverables,
    });
  });

  fastify.post(
    '/api/v1/group/research/deliverables',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        projectCode: string;
        projectName: string;
        deliverableTitle: string;
        deliverableCategory?: string;
        ipClassification?: string;
        completionPercentage?: number;
        reviewNotes?: string;
      };

      const deliverable = store.createResearchDeliverable({
        projectCode: body.projectCode,
        projectName: body.projectName,
        leadResearcher: request.user?.email || 'Lead Architect',
        deliverableTitle: body.deliverableTitle,
        deliverableCategory: body.deliverableCategory || 'PROTOTYPE_SPECIFICATION',
        ipClassification: body.ipClassification || 'CONFIDENTIAL_PROPRIETARY',
        status: (body.completionPercentage || 0) >= 100 ? 'VERIFIED_COMPLETED' : 'IN_PROGRESS',
        completionPercentage: body.completionPercentage || 0,
        reviewNotes: body.reviewNotes,
      });

      return reply.status(201).send({
        success: true,
        data: deliverable,
      });
    }
  );
};
