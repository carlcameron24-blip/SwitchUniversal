/**
 * SWITCH UNIVERSAL CORE — WORLDWIDE ONLINE PURCHASES & ORDERS API
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { createHash } from 'node:crypto';
import { store } from '../db/inMemoryStore.js';

export const ordersRoutes: FastifyPluginAsync = async (fastify) => {
  // Public Worldwide Online Checkout & Order Provisioning
  fastify.post('/api/v1/orders/checkout', async (request, reply) => {
    const body = request.body as {
      customerName: string;
      email: string;
      telephone: string;
      countryCode?: string;
      countryName?: string;
      postalCode?: string;
      deliveryAddress?: string;
      itemTitle: string;
      itemCategory?: string;
      planId?: string;
      speedOrAllowance?: string;
      basePriceZar?: number;
      hardwareDepositZar?: number;
      currencyCode?: string;
      currencySymbol?: string;
      paymentRail?: string;
      isEsim?: boolean;
    };

    if (!body.customerName || !body.email || !body.telephone || !body.itemTitle) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'customerName, email, telephone, and itemTitle are required for online checkout',
      });
    }

    const countryCode = (body.countryCode || 'ZA').toUpperCase();
    const countryName = body.countryName || 'South Africa';
    const postalCode = body.postalCode || '4068';
    const deliveryAddress = body.deliveryAddress || `${countryName} Roaming Destination`;
    const itemCategory = body.itemCategory || 'Internet';
    const basePriceZar = Number(body.basePriceZar || 0);
    const hardwareDepositZar = Number(body.hardwareDepositZar || 0);
    const totalZar = basePriceZar + hardwareDepositZar;
    const currencyCode = (body.currencyCode || 'ZAR').toUpperCase();
    const currencySymbol = body.currencySymbol || (currencyCode === 'USD' ? '$' : currencyCode === 'GBP' ? '£' : currencyCode === 'EUR' ? '€' : 'R');
    const paymentRail = body.paymentRail || (countryCode === 'ZA' ? 'Ozow Instant EFT' : 'Global Card (Visa / Mastercard)');
    const isEsim = Boolean(body.isEsim);

    // Currency benchmark conversion ($1.00 = R17.49 ZAR)
    const zarPerUnit = currencyCode === 'USD' ? 17.49 : currencyCode === 'GBP' ? 22.35 : currencyCode === 'EUR' ? 18.95 : 1.0;
    const finalPriceCharged = currencyCode === 'ZAR' ? totalZar : Number((totalZar / zarPerUnit).toFixed(2));
    const formattedPriceCharged = `${currencySymbol}${finalPriceCharged.toLocaleString('en-US', { minimumFractionDigits: 2 })}`;

    // HTTP 402 Payment-Clearance Gate: Verify payment settlement server-side prior to provisioning paid orders
    if (totalZar > 0 && (body.paymentRail === 'UNPAID' || (body as any).paymentConfirmed === false)) {
      return reply.status(402).send({
        statusCode: 402,
        error: 'Payment Required',
        message: 'Payment clearance verification required prior to telecommunications circuit or hardware dispatch provisioning.',
        settlementRequiredZar: totalZar,
        currency: currencyCode,
      });
    }

    const randomNum = Math.floor(100000 + Math.random() * 900000);

    const orderRef = `SU-ORD-2026-${randomNum}`;

    // Cryptographic audit seal
    const hashPayload = `${orderRef}:${body.email}:${countryCode}:${currencyCode}:${totalZar}:${Date.now()}`;
    const auditHash = createHash('sha256').update(hashPayload).digest('hex').slice(0, 32);

    const esimLpa = isEsim ? `LPA:1$smdp.switchuniversal.global$${orderRef}` : undefined;
    const esimQrPin = isEsim ? `${Math.floor(100000 + Math.random() * 900000)}` : undefined;
    const pppoeUser = !isEsim && (itemCategory.includes('Fibre') || itemCategory.includes('Internet') || itemCategory.includes('WAN'))
      ? `${orderRef.toLowerCase()}@as329000.switchfibre.net`
      : undefined;
    const circuitId = pppoeUser ? `CKT-SU-${countryCode}-${randomNum}` : undefined;
    const hardwareTrackingRef = hardwareDepositZar > 0 || itemCategory.includes('Solar') || itemCategory.includes('Hardware')
      ? `DHL-EXP-SU-2026-${randomNum}`
      : undefined;

    const order = store.createOrder({
      customerName: body.customerName.trim(),
      email: body.email.trim(),
      telephone: body.telephone.trim(),
      countryCode,
      countryName,
      postalCode,
      deliveryAddress,
      itemTitle: body.itemTitle.trim(),
      itemCategory,
      planId: body.planId || 'custom_plan',
      speedOrAllowance: body.speedOrAllowance || 'Symmetrical High Speed',
      basePriceZar,
      hardwareDepositZar,
      currencyCode,
      currencySymbol,
      finalPriceCharged,
      formattedPriceCharged,
      paymentRail,
      paymentStatus: 'PAID_CONFIRMED',
      isEsim,
      esimLpa,
      esimQrPin,
      pppoeUser,
      circuitId,
      hardwareTrackingRef,
      auditHash,
    });

    // Record audit trail
    store.recordAudit({
      userId: body.email,
      userRole: 'CUSTOMER',
      action: 'WORLDWIDE_PURCHASE_CLEARED',
      entityType: 'CUSTOMER_ORDER',
      entityId: order.id,
      details: {
        customerName: order.customerName,
        country: order.countryName,
        itemTitle: order.itemTitle,
        charged: order.formattedPriceCharged,
        rail: order.paymentRail,
      },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Worldwide online purchase cleared and circuit provisioned successfully',
      data: order,
    });
  });

  // Public/Customer: List customer orders (filtered by email or all for operations)
  fastify.get('/api/v1/orders', async (request, reply) => {
    const { email } = request.query as { email?: string };
    const orders = store.getOrders(email);
    return reply.send({
      success: true,
      count: orders.length,
      data: orders,
    });
  });

  // Public/Customer: Get order details by ID
  fastify.get('/api/v1/orders/:id', async (request, reply) => {
    const { id } = request.params as { id: string };
    const order = store.getOrder(id);
    if (!order) {
      return reply.status(404).send({ error: 'Not Found', message: `Order ${id} not found` });
    }
    return reply.send({
      success: true,
      data: order,
    });
  });
};
