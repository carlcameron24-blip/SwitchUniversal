/**
 * SWITCH UNIVERSAL CORE — ZERO-DEPENDENCY SLIDING-WINDOW RATE LIMITER
 * Enforces API traffic caps and emits standard X-RateLimit-* headers.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyRequest, FastifyReply } from 'fastify';

interface RateBucket {
  count: number;
  resetAt: number;
}

const buckets = new Map<string, RateBucket>();
let lastCleanupAt = 0;

export function createRateLimiter(options?: { maxRequests?: number; windowMs?: number }) {
  const maxRequests = Math.max(10, options?.maxRequests ?? Number(process.env.RATE_LIMIT_MAX || 300));
  const windowMs = Math.max(1_000, options?.windowMs ?? Number(process.env.RATE_LIMIT_WINDOW_MS || 60_000));

  return async (request: FastifyRequest, reply: FastifyReply) => {
    if (process.env.DISABLE_RATE_LIMIT === 'true') return;
    const key = request.ip || 'unknown';
    const now = Date.now();
    if (now - lastCleanupAt >= windowMs) {
      for (const [bucketKey, bucket] of buckets) {
        if (now >= bucket.resetAt) buckets.delete(bucketKey);
      }
      lastCleanupAt = now;
    }
    let bucket = buckets.get(key);

    if (!bucket || now >= bucket.resetAt) {
      bucket = { count: 0, resetAt: now + windowMs };
      buckets.set(key, bucket);
    }

    bucket.count += 1;
    const remaining = Math.max(0, maxRequests - bucket.count);
    reply.header('X-RateLimit-Limit', String(maxRequests));
    reply.header('X-RateLimit-Remaining', String(remaining));
    reply.header('X-RateLimit-Reset', String(Math.ceil(bucket.resetAt / 1000)));

    if (bucket.count > maxRequests) {
      const retryAfterSec = Math.max(1, Math.ceil((bucket.resetAt - now) / 1000));
      reply.header('Retry-After', String(retryAfterSec));
      return reply.status(429).send({
        error: 'Too Many Requests',
        message: 'Rate limit exceeded. Retry after the current window resets.',
        statusCode: 429,
      });
    }
  };
}

export function resetRateLimiterForTests() {
  buckets.clear();
}
