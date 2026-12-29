/**
 * SWITCH UNIVERSAL GROUP — V46 GEMINI ORCHESTRATOR & CINEMA ROUTES
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import {
  getCinemaChapterPrompt,
  issueV46EscrowOrder,
  parseAssistantActions,
  runGoogleAIStudioV46,
  type V46Storefront,
} from '../ai/switch-gemini-v46.js';
import { SYSTEM_INSTRUCTIONS } from '../ai/google-ai-studio-sio-v2.js';

const VALID_STOREFRONTS = new Set<V46Storefront>([
  'SWITCH_CORE',
  'ILLUMINATED_CONNECT',
  'AETHER_NET',
  'MATRIX_GPT',
]);

export const v46Routes: FastifyPluginAsync = async (fastify) => {
  fastify.post<{
    Body: { text?: string };
  }>('/api/v1/v46/parse-actions', async (req, reply) => {
    const raw = req.body?.text ?? '';
    return reply.send({
      copyright: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
      ...parseAssistantActions(raw),
    });
  });

  fastify.post<{
    Body: {
      storefront?: string;
      sku?: string;
      currency?: string;
      jurisdiction?: string;
      partnerRef?: string;
    };
  }>('/api/v1/v46/escrow-order', async (req, reply) => {
    const storefront = (req.body?.storefront || '').trim().toUpperCase() as V46Storefront;
    const sku = (req.body?.sku || '').trim();
    const currency = (req.body?.currency || '').trim();

    if (!VALID_STOREFRONTS.has(storefront) || !sku || !currency) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'storefront (SWITCH_CORE | ILLUMINATED_CONNECT | AETHER_NET | MATRIX_GPT), sku, and currency are required.',
      });
    }

    const ticket = issueV46EscrowOrder({
      storefront,
      sku,
      currency,
      jurisdiction: req.body?.jurisdiction,
      partnerRef: req.body?.partnerRef,
    });

    return reply.status(402).send(ticket);
  });

  fastify.get<{ Params: { chapter: string } }>(
    '/api/v1/v46/cinema-chapters/:chapter',
    async (req, reply) => {
      const chapterNumber = Number.parseInt(req.params.chapter, 10) || 1;
      return reply.send(getCinemaChapterPrompt({ chapterNumber }));
    }
  );

  fastify.post<{
    Body: { prompt?: string; systemInstruction?: string };
  }>('/api/v1/v46/assistant', async (req, reply) => {
    const prompt = (req.body?.prompt || '').trim();
    if (!prompt) {
      return reply.status(400).send({ error: 'Bad Request', message: 'prompt is required.' });
    }
    try {
      const result = await runGoogleAIStudioV46(
        prompt,
        req.body?.systemInstruction || SYSTEM_INSTRUCTIONS
      );
      return reply.send(result);
    } catch (err) {
      const message = err instanceof Error ? err.message : 'V46 assistant unavailable';
      const statusCode = message.includes('GEMINI_API_KEY') ? 503 : 502;
      return reply.status(statusCode).send({ error: 'Service Unavailable', message, statusCode });
    }
  });
};
