/**
 * SWITCH UNIVERSAL CORE — COMMERCIAL MANAGEMENT & COMMISSIONS API
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';
import type { CommissionStatus } from '../types/index.js';

export const commercialRoutes: FastifyPluginAsync = async (fastify) => {
  // Protected: Summary dashboard & conversion performance
  fastify.get(
    '/api/v1/commercial/summary',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const summary = store.getCommercialSummary();
      return reply.send({
        success: true,
        data: summary,
      });
    }
  );

  // Protected: List commission records
  fastify.get(
    '/api/v1/commercial/commissions',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'PARTNER'])] },
    async (request, reply) => {
      const { status, partnerId } = request.query as {
        status?: CommissionStatus;
        partnerId?: string;
      };

      // Tenant separation: If role is PARTNER, restrict strictly to their own partnerId
      let targetPartnerId = partnerId;
      if (request.user?.role === 'PARTNER') {
        const partners = store.getPartners();
        const matched = partners.find((p) => p.contactEmail === request.user?.email);
        if (!matched) {
          return reply.send({
            success: true,
            count: 0,
            data: [],
          });
        }
        targetPartnerId = matched.id;
      }

      const commissions = store.getCommissions(status, targetPartnerId);
      return reply.send({
        success: true,
        count: commissions.length,
        data: commissions,
      });
    }
  );

  // Protected: Create commission deal based strictly on agreed contract terms
  fastify.post(
    '/api/v1/commercial/commissions',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        partnerId: string;
        enquiryId?: string;
        dealTitle: string;
        dealGrossAmountZar: number;
        agreedCommissionRatePct?: number;
      };

      if (!body.partnerId || !body.dealTitle || body.dealGrossAmountZar == null) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'partnerId, dealTitle, and dealGrossAmountZar are required',
        });
      }

      const partner = store.getPartner(body.partnerId);
      if (!partner) {
        return reply.status(404).send({ error: 'Not Found', message: `Partner ${body.partnerId} not found` });
      }

      if (partner.agreementStatus !== 'APPROVED') {
        return reply.status(400).send({
          error: 'Unapproved Partner',
          message: `Cannot record commissions for partner with status: ${partner.agreementStatus}. Partner agreement must be approved first.`,
        });
      }

      // Agreed commission rate is inherited directly from approved partner agreement terms
      const agreedRate = partner.agreedCommissionRatePct;

      const commission = store.createCommission({
        partnerId: partner.id,
        enquiryId: body.enquiryId,
        dealTitle: body.dealTitle,
        dealGrossAmountZar: body.dealGrossAmountZar,
        agreedCommissionRatePct: agreedRate,
        status: 'PENDING',
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'COMMISSION_RECORDED',
        entityType: 'COMMISSION',
        entityId: commission.id,
        details: {
          partnerId: partner.id,
          gross: commission.dealGrossAmountZar,
          commission: commission.calculatedCommissionZar,
          ratePct: agreedRate,
        },
        ipAddress: request.ip,
      });

      return reply.status(201).send({
        success: true,
        message: 'Commission deal recorded under agreed contract terms',
        data: commission,
      });
    }
  );

  // Protected: Commission approval workflow (PENDING -> APPROVED -> PAYABLE -> PAID / REVERSED)
  fastify.patch(
    '/api/v1/commercial/commissions/:id',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as {
        status: CommissionStatus;
        payoutReference?: string;
        reversalReason?: string;
      };

      const existing = store.getCommission(id);
      if (!existing) {
        return reply.status(404).send({ error: 'Not Found', message: `Commission ${id} not found` });
      }

      const updates: Record<string, unknown> = { status: body.status };
      if (body.status === 'APPROVED') {
        updates.approvedBy = request.user?.email || 'Finance Board';
        updates.approvedAt = new Date().toISOString();
      } else if (body.status === 'PAID') {
        updates.payoutDate = new Date().toISOString();
        updates.payoutReference = body.payoutReference || `PAY-${Math.floor(100000 + Math.random() * 900000)}`;
      } else if (body.status === 'REVERSED') {
        updates.reversalReason = body.reversalReason || 'Deal cancelled or reversed within governance audit period';
      }

      const updated = store.updateCommission(id, updates);

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'SUPER_ADMIN',
        action: `COMMISSION_${body.status}`,
        entityType: 'COMMISSION',
        entityId: id,
        details: { previousStatus: existing.status, newStatus: body.status, updates },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: `Commission status updated to ${body.status}`,
        data: updated,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 5. Reconciled Financial Ledgers (ACTUAL Settled Revenue & Costs)
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/commercial/ledgers',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { subsidiaryCode } = request.query as { subsidiaryCode?: any };
      const ledgers = store.getReconciliationLedgers(subsidiaryCode);
      return reply.send({
        success: true,
        count: ledgers.length,
        governanceNotice: 'Settled double-entry audit records. Strictly reflects cleared funds.',
        data: ledgers,
      });
    }
  );

  fastify.post(
    '/api/v1/commercial/ledgers',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        subsidiaryCode: any;
        ledgerPeriod: string;
        totalClearedRevenueZar: number;
        totalCostsZar: number;
      };

      if (!body.subsidiaryCode || !body.ledgerPeriod || body.totalClearedRevenueZar == null || body.totalCostsZar == null) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'subsidiaryCode, ledgerPeriod, totalClearedRevenueZar, and totalCostsZar are required',
        });
      }

      const profit = Number((body.totalClearedRevenueZar - body.totalCostsZar).toFixed(2));
      const ledger = store.createReconciliationLedger({
        subsidiaryCode: body.subsidiaryCode,
        ledgerPeriod: body.ledgerPeriod,
        totalClearedRevenueZar: body.totalClearedRevenueZar,
        totalCostsZar: body.totalCostsZar,
        settledProfitZar: profit,
        status: 'RECONCILED',
        approvedBy: request.user?.email || 'Chief Financial Officer',
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'SUPER_ADMIN',
        action: 'FINANCIAL_LEDGER_RECONCILED',
        entityType: 'RECONCILIATION_LEDGER',
        entityId: ledger.id,
        details: { subsidiary: ledger.subsidiaryCode, revenue: ledger.totalClearedRevenueZar, profit: ledger.settledProfitZar },
        ipAddress: request.ip,
      });

      return reply.status(201).send({
        success: true,
        message: 'Financial ledger reconciled and posted to corporate accounts',
        data: ledger,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 6. Group Financial Variance Reports (ACTUAL vs PROJECTION)
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/commercial/variance-reports',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { subsidiaryCode } = request.query as { subsidiaryCode?: any };
      const reports = store.getVarianceReports(subsidiaryCode);
      return reply.send({
        success: true,
        count: reports.length,
        disclaimer: 'Variance analysis comparing settled ACTUAL revenue against model PROJECTION.',
        data: reports,
      });
    }
  );

  fastify.post(
    '/api/v1/commercial/variance-reports',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        subsidiaryCode: any;
        financialPeriod: string;
        actualRevenueZar: number;
        projectedRevenueZar: number;
        varianceAnalysis: string;
      };

      if (!body.subsidiaryCode || !body.financialPeriod || body.actualRevenueZar == null || body.projectedRevenueZar == null) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'subsidiaryCode, financialPeriod, actualRevenueZar, and projectedRevenueZar are required',
        });
      }

      const variancePct = body.projectedRevenueZar > 0
        ? Number((((body.actualRevenueZar - body.projectedRevenueZar) / body.projectedRevenueZar) * 100).toFixed(2))
        : 0.0;

      const report = store.createVarianceReport({
        subsidiaryCode: body.subsidiaryCode,
        financialPeriod: body.financialPeriod,
        actualRevenueZar: body.actualRevenueZar,
        projectedRevenueZar: body.projectedRevenueZar,
        variancePercentage: variancePct,
        varianceAnalysis: body.varianceAnalysis || 'Periodic financial reconciliation review completed.',
      });

      return reply.status(201).send({
        success: true,
        message: 'Financial variance report filed successfully',
        data: report,
      });
    }
  );
};

