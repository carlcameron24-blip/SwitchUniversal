/**
 * SWITCH UNIVERSAL GROUP — UNIFIED DIRECT INTERNET PLAN COMMERCE ROUTES
 * Allows customers and businesses to browse prices, filter tiers, and directly buy
 * Illuminated-Connect (18 paid plans) and AETHER-NeT SUPER v8 (12 zero-contract plans).
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyInstance } from 'fastify';
import { authenticate } from '../middleware/auth.js';
import {
  COMMERCE_CURRENCIES,
  createDirectPlanOrder,
  filterDirectPlans,
  findDirectPlanBySku,
  getDirectOrderByRef,
  getPlanCatalogSummary,
  listDirectOrders,
  type DirectPlanOrderInput,
} from '../ai/plan-catalog.js';
import { V60_COPYRIGHT } from '../ai/v60-master-engine.js';

export async function commerceRoutes(server: FastifyInstance) {
  server.get('/api/v1/commerce/summary', async () => getPlanCatalogSummary());

  server.get<{
    Querystring: {
      brand?: string;
      segment?: string;
      category?: string;
      currency?: string;
      q?: string;
    };
  }>('/api/v1/commerce/plans', async (request) => {
    const q = request.query || {};
    const plans = filterDirectPlans(q);
    return {
      copyright: V60_COPYRIGHT,
      settledRevenueBaseline: 'ACTUAL R0.00',
      pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
      count: plans.length,
      currencies: Object.values(COMMERCE_CURRENCIES),
      plans,
    };
  });

  server.get<{ Params: { sku: string } }>('/api/v1/commerce/plans/:sku', async (request, reply) => {
    const plan = findDirectPlanBySku(request.params.sku);
    if (!plan) {
      return reply.status(404).send({
        copyright: V60_COPYRIGHT,
        error: 'Not Found',
        message: `Internet plan SKU '${request.params.sku}' not found.`,
      });
    }
    return reply.send({
      copyright: V60_COPYRIGHT,
      settledRevenueBaseline: 'ACTUAL R0.00',
      plan,
    });
  });

  server.post<{ Body: DirectPlanOrderInput }>('/api/v1/commerce/orders', async (request, reply) => {
    const result = createDirectPlanOrder((request.body || {}) as DirectPlanOrderInput);
    if (!result.ok) {
      return reply.status(result.httpStatus).send({
        copyright: V60_COPYRIGHT,
        error: result.error,
        message: result.message,
      });
    }
    return reply.status(result.order.httpStatus).send({
      copyright: V60_COPYRIGHT,
      order: result.order,
    });
  });

  server.get<{ Params: { orderRef: string } }>('/api/v1/commerce/orders/:orderRef', async (request, reply) => {
    const order = getDirectOrderByRef(request.params.orderRef);
    if (!order) {
      return reply.status(404).send({
        copyright: V60_COPYRIGHT,
        error: 'Not Found',
        message: `Order reference '${request.params.orderRef}' not found.`,
      });
    }
    return reply.send({
      copyright: V60_COPYRIGHT,
      order,
    });
  });

  server.get(
    '/api/v1/commerce/orders',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'VIEWER'])] },
    async () => {
      const orders = listDirectOrders();
      return {
        copyright: V60_COPYRIGHT,
        settledRevenueBaseline: 'ACTUAL R0.00',
        count: orders.length,
        orders,
      };
    }
  );
}
