/**
 * SWITCHLIST UNIVERSAL — MARKETPLACE, MERCHANTS & NON-CUSTODIAL ORDER-INTENTS
 * Version 0.7.0 — Group Commercial Activation
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { createHmac, timingSafeEqual } from 'node:crypto';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';
import type { MerchantVerificationStatus, OrderIntentStatus } from '../types/index.js';

export const switchListRoutes: FastifyPluginAsync = async (fastify) => {
  // ---------------------------------------------------------------------------
  // 1. Merchant Onboarding & Verification
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/switchlist/merchants', async (request, reply) => {
    const merchants = store.getMerchants();
    return reply.send({
      success: true,
      count: merchants.length,
      data: merchants,
    });
  });

  fastify.post('/api/v1/switchlist/merchants', async (request, reply) => {
    const body = request.body as {
      businessName: string;
      tradingName?: string;
      registrationNumber?: string;
      country?: string;
      countryCode?: string;
      taxNumber?: string;
      contactEmail: string;
      contactPhone: string;
      storeCategory?: string;
      subscriptionPlan?: string;
    };

    if (!body.businessName || !body.contactEmail || !body.contactPhone) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'businessName, contactEmail, and contactPhone are required',
      });
    }

    const merchant = store.createMerchant({
      tenantId: 'switch-list',
      businessName: body.businessName.trim(),
      tradingName: body.tradingName?.trim(),
      registrationNumber: body.registrationNumber?.trim(),
      country: body.country || 'South Africa',
      countryCode: body.countryCode || 'ZA',
      taxNumber: body.taxNumber?.trim(),
      contactEmail: body.contactEmail.toLowerCase().trim(),
      contactPhone: body.contactPhone.trim(),
      storeCategory: body.storeCategory || 'Networking, Optics & Hardware',
      verificationStatus: 'PENDING_KYB',
      commissionRatePct: 8.5,
      subscriptionPlan: body.subscriptionPlan || 'STARTER_MERCHANT',
      payoutBankAccountVerified: false,
    });

    store.recordAudit({
      userId: body.contactEmail,
      userRole: 'MERCHANT',
      action: 'MERCHANT_REGISTERED',
      entityType: 'MERCHANT_ACCOUNT',
      entityId: merchant.id,
      details: { businessName: merchant.businessName, category: merchant.storeCategory },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Merchant application submitted. Awaiting compliance review.',
      data: merchant,
    });
  });

  fastify.patch(
    '/api/v1/switchlist/merchants/:id/verify',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as {
        status: MerchantVerificationStatus;
        payoutBankAccountVerified?: boolean;
      };

      const updated = store.updateMerchant(id, {
        verificationStatus: body.status,
        payoutBankAccountVerified: body.payoutBankAccountVerified ?? true,
        approvedBy: request.user?.email || 'Compliance Officer',
      });

      if (!updated) {
        return reply.status(404).send({ error: 'Not Found', message: `Merchant ${id} not found` });
      }

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'SUPER_ADMIN',
        action: 'MERCHANT_VERIFIED',
        entityType: 'MERCHANT_ACCOUNT',
        entityId: id,
        details: { status: updated.verificationStatus, verifiedBy: updated.approvedBy },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: `Merchant status updated to ${updated.verificationStatus}`,
        data: updated,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 2. Non-Custodial Order-Intents
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/switchlist/order-intents',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR', 'PARTNER'])] },
    async (request, reply) => {
      const { merchantId } = request.query as { merchantId?: string };
      const intents = store.getOrderIntents(merchantId);
      return reply.send({
        success: true,
        count: intents.length,
        governance: 'Non-custodial: SwitchList Universal facilitates direct buyer-seller order matching without holding customer funds.',
        data: intents,
      });
    }
  );

  fastify.post('/api/v1/switchlist/order-intents', async (request, reply) => {
    const body = request.body as {
      merchantId: string;
      buyerName: string;
      buyerEmail: string;
      buyerPhone: string;
      buyerDeliveryAddress: string;
      listingItemTitle: string;
      listingSku: string;
      quantity?: number;
      unitPriceZar: number;
      idempotencyKey?: string;
    };

    if (!body.merchantId || !body.buyerName || !body.buyerEmail || !body.listingItemTitle || !body.unitPriceZar) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'merchantId, buyerName, buyerEmail, listingItemTitle, and unitPriceZar are required',
      });
    }

    const merchant = store.getMerchant(body.merchantId);
    if (!merchant) {
      return reply.status(404).send({ error: 'Not Found', message: `Merchant ${body.merchantId} not found` });
    }

    const quantity = body.quantity && body.quantity > 0 ? body.quantity : 1;
    const totalAmountZar = Number((body.unitPriceZar * quantity).toFixed(2));
    const randomNum = Math.floor(10000 + Math.random() * 90000);
    const paymentRef = `PAY-OZOW-2026-${randomNum}`;

    const intent = store.createOrderIntent({
      tenantId: 'switch-list',
      merchantId: merchant.id,
      merchantName: merchant.businessName,
      buyerName: body.buyerName.trim(),
      buyerEmail: body.buyerEmail.toLowerCase().trim(),
      buyerPhone: body.buyerPhone.trim(),
      buyerDeliveryAddress: body.buyerDeliveryAddress.trim(),
      listingItemTitle: body.listingItemTitle.trim(),
      listingSku: body.listingSku || `SKU-${randomNum}`,
      quantity,
      unitPriceZar: body.unitPriceZar,
      totalAmountZar,
      status: 'INTENT_CREATED',
      paymentReference: paymentRef,
      idempotencyKey: body.idempotencyKey,
    });

    store.recordAudit({
      userId: body.buyerEmail,
      userRole: 'CUSTOMER',
      action: 'ORDER_INTENT_CREATED',
      entityType: 'ORDER_INTENT',
      entityId: intent.id,
      details: { sku: intent.listingSku, totalZar: intent.totalAmountZar, merchantName: merchant.businessName },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Order intent registered. Settle directly through verified payment rail.',
      data: intent,
    });
  });

  fastify.patch(
    '/api/v1/switchlist/order-intents/:id/status',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as { status: OrderIntentStatus; sellerNotes?: string };

      const updated = store.updateOrderIntent(id, {
        status: body.status,
        sellerNotes: body.sellerNotes,
      });

      if (!updated) {
        return reply.status(404).send({ error: 'Not Found', message: `Order intent ${id} not found` });
      }

      return reply.send({
        success: true,
        data: updated,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 3. Signed Payment Webhook with HMAC Verification & Idempotency
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/switchlist/payments/webhook', async (request, reply) => {
    const signature = request.headers['x-switch-signature'] as string | undefined;
    const body = request.body as {
      transactionReference: string;
      orderIntentId?: string;
      amountZar: number;
      currency?: string;
      status: string;
      idempotencyKey: string;
    };

    if (!body.transactionReference || !body.idempotencyKey) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'transactionReference and idempotencyKey are required',
      });
    }

    // Idempotency check: if transaction already processed, return existing status safely
    const existingPayment = store.getPaymentAttempt(body.transactionReference);
    if (existingPayment) {
      return reply.send({
        success: true,
        message: 'Payment webhook already processed (Idempotent response)',
        data: existingPayment,
      });
    }

    // Webhook HMAC signature verification (fail-closed)
    const secret =
      process.env.PAYMENT_WEBHOOK_SECRET ||
      (process.env.NODE_ENV === 'test' ? 'switch-universal-webhook-secret-2026' : '');
    if (!secret) {
      return reply.status(503).send({
        error: 'Service Unavailable',
        message: 'PAYMENT_WEBHOOK_SECRET is not configured on this server.',
      });
    }
    if (!signature || !/^[0-9a-f]{64}$/i.test(signature)) {
      store.recordAudit({
        userId: 'PAYMENT_GATEWAY',
        userRole: 'GATEWAY_SERVICE',
        action: 'PAYMENT_WEBHOOK_REJECTED_MISSING_SIGNATURE',
        entityType: 'PAYMENT_RECORD',
        details: { ref: body.transactionReference },
        ipAddress: request.ip,
      });
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'Missing or malformed x-switch-signature HMAC-SHA256 header.',
      });
    }

    const computedSignature = createHmac('sha256', secret)
      .update(JSON.stringify(body))
      .digest('hex');

    const providedBuf = Buffer.from(signature.toLowerCase(), 'hex');
    const computedBuf = Buffer.from(computedSignature.toLowerCase(), 'hex');
    const isValidSignature =
      providedBuf.length === computedBuf.length && timingSafeEqual(providedBuf, computedBuf);

    if (!isValidSignature) {
      store.recordAudit({
        userId: 'PAYMENT_GATEWAY',
        userRole: 'GATEWAY_SERVICE',
        action: 'PAYMENT_WEBHOOK_REJECTED_INVALID_SIGNATURE',
        entityType: 'PAYMENT_RECORD',
        details: { ref: body.transactionReference },
        ipAddress: request.ip,
      });
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'Invalid payment webhook HMAC signature.',
      });
    }

    const paymentRecord = store.recordPaymentAttempt({
      orderIntentId: body.orderIntentId,
      transactionReference: body.transactionReference,
      paymentRail: 'OZOW_EFT',
      amountZar: body.amountZar,
      currency: body.currency || 'ZAR',
      status: body.status === 'COMPLETE' ? 'CLEARED' : body.status,
      webhookSignatureVerified: true,
      gatewayPayloadHash: computedSignature.slice(0, 32),
      idempotencyKey: body.idempotencyKey,
      clearedAt: body.status === 'COMPLETE' ? new Date().toISOString() : undefined,
    });

    if (body.orderIntentId && body.status === 'COMPLETE') {
      store.updateOrderIntent(body.orderIntentId, {
        status: 'PAYMENT_CLEARED',
      });
    }

    store.recordAudit({
      userId: 'PAYMENT_GATEWAY',
      userRole: 'GATEWAY_SERVICE',
      action: 'PAYMENT_WEBHOOK_VERIFIED',
      entityType: 'PAYMENT_RECORD',
      entityId: paymentRecord.id,
      details: { ref: body.transactionReference, amount: body.amountZar, verified: isValidSignature },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Payment attempt verified and cleared with merchant direct settlement',
      data: paymentRecord,
    });
  });

  // ---------------------------------------------------------------------------
  // 4. Marketplace Categories
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/switchlist/categories', async (request, reply) => {
    const categories = store.getCategories();
    return reply.send({
      success: true,
      count: categories.length,
      data: categories,
    });
  });

  fastify.post(
    '/api/v1/switchlist/categories',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        categoryName: string;
        slug: string;
        parentId?: string;
      };

      if (!body.categoryName || !body.slug) {
        return reply.status(400).send({ error: 'Bad Request', message: 'categoryName and slug are required' });
      }

      const cat = store.createCategory({
        categoryName: body.categoryName.trim(),
        slug: body.slug.trim(),
        parentId: body.parentId,
        isActive: true,
      });

      return reply.status(201).send({ success: true, data: cat });
    }
  );

  // ---------------------------------------------------------------------------
  // 5. Customer Disputes & Resolution Records
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/switchlist/disputes', async (request, reply) => {
    const body = request.body as {
      orderIntentId: string;
      buyerEmail: string;
      reason: string;
    };

    if (!body.orderIntentId || !body.buyerEmail || !body.reason) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'orderIntentId, buyerEmail, and reason are required',
      });
    }

    const dispute = store.createDispute({
      orderIntentId: body.orderIntentId,
      buyerEmail: body.buyerEmail.toLowerCase().trim(),
      reason: body.reason.trim(),
      status: 'OPEN',
    });

    store.recordAudit({
      userId: body.buyerEmail,
      userRole: 'CUSTOMER',
      action: 'ORDER_DISPUTE_FILED',
      entityType: 'SWITCHLIST_DISPUTE',
      entityId: dispute.id,
      details: { orderIntentId: body.orderIntentId, reason: body.reason },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Dispute recorded and flagged for merchant/operator mediation',
      data: dispute,
    });
  });

  fastify.get(
    '/api/v1/switchlist/disputes',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { orderIntentId } = request.query as { orderIntentId?: string };
      const disputes = store.getDisputes(orderIntentId);
      return reply.send({
        success: true,
        count: disputes.length,
        data: disputes,
      });
    }
  );

  fastify.patch(
    '/api/v1/switchlist/disputes/:id',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as {
        status: 'OPEN' | 'UNDER_INVESTIGATION' | 'RESOLVED_REFUNDED' | 'DISMISSED';
        resolutionNotes?: string;
      };

      const updated = store.updateDispute(id, body);
      if (!updated) {
        return reply.status(404).send({ error: 'Not Found', message: `Dispute ${id} not found` });
      }

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'DISPUTE_STATUS_UPDATED',
        entityType: 'SWITCHLIST_DISPUTE',
        entityId: id,
        details: { status: updated.status, resolutionNotes: updated.resolutionNotes },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: `Dispute status updated to ${updated.status}`,
        data: updated,
      });
    }
  );
};

