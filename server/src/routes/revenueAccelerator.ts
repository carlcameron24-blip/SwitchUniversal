/**
 * SWITCH UNIVERSAL GROUP — REVENUE, PROFIT & FAST-CASH ACCELERATOR ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  calculateProfitUnitEconomics,
  createEscrowQuote,
  FAST_CASH_SKUS,
  getRankedRevenueSummary,
  INDICATIVE_FX_FROM_ZAR,
  listEscrowQuotes,
  transitionQuoteStage,
  type UnitEconomicsInput,
} from '../ai/revenue-accelerator.js';
import { V60_BASELINE_REVENUE, V60_COPYRIGHT, V60_TAGLINE } from '../ai/v60-master-engine.js';

export const revenueAcceleratorRoutes: FastifyPluginAsync = async (fastify) => {
  fastify.get('/api/v1/revenue/summary', async (_req, reply) => {
    return reply.send(getRankedRevenueSummary());
  });

  fastify.get('/api/v1/revenue/skus', async (_req, reply) => {
    return reply.send({
      copyright: V60_COPYRIGHT,
      tagline: V60_TAGLINE,
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      metricType: 'ESTIMATE',
      count: FAST_CASH_SKUS.length,
      supportedCurrencies: INDICATIVE_FX_FROM_ZAR,
      skus: FAST_CASH_SKUS,
    });
  });

  fastify.post<{ Body: UnitEconomicsInput }>('/api/v1/revenue/unit-economics', async (req, reply) => {
    const result = calculateProfitUnitEconomics(req.body || { sku: '' });
    if (!result.ok) {
      return reply.status(result.statusCode).send({ error: result.error, settledRevenueBaseline: V60_BASELINE_REVENUE });
    }
    return reply.send(result.data);
  });

  fastify.get('/api/v1/revenue/quotes', async (_req, reply) => {
    const quotes = listEscrowQuotes();
    return reply.send({
      copyright: V60_COPYRIGHT,
      settledRevenueBaseline: V60_BASELINE_REVENUE,
      count: quotes.length,
      quotes,
    });
  });

  fastify.post<{ Body: UnitEconomicsInput & { organizationName?: string; jurisdictionCode?: string } }>(
    '/api/v1/revenue/quote',
    async (req, reply) => {
      const result = createEscrowQuote({
        sku: req.body?.sku || '',
        units: req.body?.units,
        discountPct: req.body?.discountPct,
        resellerCommissionPct: req.body?.resellerCommissionPct,
        currency: req.body?.currency,
        organizationName: req.body?.organizationName || '',
        jurisdictionCode: req.body?.jurisdictionCode,
      });
      if (!result.ok) {
        return reply.status(result.statusCode).send({ error: result.error, settledRevenueBaseline: V60_BASELINE_REVENUE });
      }
      return reply.status(result.statusCode).send(result.quote);
    }
  );

  fastify.patch<{ Params: { id: string }; Body: { stage?: string; providerEvidenceRef?: string } }>(
    '/api/v1/revenue/quotes/:id/stage',
    async (req, reply) => {
      const result = transitionQuoteStage(
        req.params.id,
        req.body?.stage || '',
        req.body?.providerEvidenceRef
      );
      if (!result.ok) {
        return reply.status(result.statusCode).send({ error: result.error, settledRevenueBaseline: V60_BASELINE_REVENUE });
      }
      return reply.send(result.quote);
    }
  );
};
