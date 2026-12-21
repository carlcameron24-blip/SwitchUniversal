/**
 * SWITCH UNIVERSAL CORE — GOOGLE AI STUDIO SIO v2 ROUTE PLUGIN
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  issueGlobalActivation,
  postSwitchLedgerJournal,
  runGoogleAIStudioAgent,
  SUPER_LANGUAGE_MODELS,
} from '../ai/google-ai-studio-sio-v2.js';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';

export const aiRoutes: FastifyPluginAsync = async (fastify) => {
  // Super Language Models catalog endpoint
  fastify.get('/api/v1/ai/models', async () => {
    return {
      success: true,
      data: SUPER_LANGUAGE_MODELS,
    };
  });

  // Public or operator global activation issue
  fastify.post('/api/v1/ai/activation', async (request, reply) => {
    const body = request.body as {
      sku: string;
      countryCode: string;
      postcode: string;
      currency: string;
      paymentRail: string;
    };

    if (!body.sku || !body.countryCode || !body.postcode || !body.currency || !body.paymentRail) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'sku, countryCode, postcode, currency, and paymentRail are required',
      });
    }

    const ticket = issueGlobalActivation(body);

    store.recordAudit({
      userId: 'SIO_V2_OPERATIONS',
      userRole: 'INTELLIGENCE_BOT',
      action: 'GLOBAL_ACTIVATION_TICKET_ISSUED',
      entityType: 'ORDER_ACTIVATION',
      entityId: ticket.orderRef,
      details: { sku: ticket.sku, countryCode: ticket.countryCode, auditHash: ticket.auditHash },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      data: ticket,
    });
  });

  // SwitchLedger Balanced Double-Entry Journal Posting
  fastify.post(
    '/api/v1/ai/ledger',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        companyCode: string;
        reference: string;
        description: string;
        currency: string;
        lines: Array<{ accountCode: string; debit: number; credit: number }>;
      };

      if (!body.companyCode || !body.reference || !body.lines || !Array.isArray(body.lines)) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'companyCode, reference, and valid lines array are required',
        });
      }

      const result = postSwitchLedgerJournal(body);

      if (result.status === 'REJECTED_UNBALANCED') {
        return reply.status(422).send({
          error: 'Unbalanced Journal Rejected',
          message: `Total debits (${result.totalDebit}) must equal total credits (${result.totalCredit}) and be greater than 0`,
          data: result,
        });
      }

      store.recordAudit({
        userId: request.user?.userId || 'SIO_V2',
        userRole: request.user?.role || 'OPERATOR',
        action: 'SWITCH_LEDGER_JOURNAL_POSTED',
        entityType: 'DOUBLE_ENTRY_JOURNAL',
        entityId: result.reference,
        details: { companyCode: result.companyCode, totalDebit: result.totalDebit, auditHash: result.auditHash },
        ipAddress: request.ip,
      });

      return reply.status(201).send({
        success: true,
        data: result,
      });
    }
  );

  // Google AI Studio Agent Endpoint
  fastify.post(
    '/api/v1/ai/agent',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as { prompt: string; model?: string };
      if (!body.prompt) {
        return reply.status(400).send({ error: 'Bad Request', message: 'prompt is required' });
      }

      if (!process.env.GEMINI_API_KEY) {
        return reply.status(503).send({
          error: 'Service Unavailable',
          message: 'GEMINI_API_KEY is not configured in server environment variables.',
        });
      }

      try {
        const response = await runGoogleAIStudioAgent(body.prompt, body.model);
        return reply.send({ success: true, data: response });
      } catch (err: any) {
        request.log.error(err);
        return reply.status(500).send({
          error: 'AI Agent Error',
          message: err.message || 'Execution error during agent content generation',
        });
      }
    }
  );
};
