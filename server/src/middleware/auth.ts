/**
 * SWITCH UNIVERSAL CORE — AUTHENTICATION, RBAC & AUDIT LOGGING
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyRequest, FastifyReply } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import type { UserSession } from '../types/index.js';

import { createHash, timingSafeEqual } from 'node:crypto';

// Load service/operator tokens from environment variables.
// Legacy static fixture tokens are restricted STRICTLY to NODE_ENV === 'test'.
function resolveAuthorizedSession(presentedToken: string): UserSession | undefined {
  const candidates: Array<{ token: string; session: UserSession }> = [];

  if (process.env.ADMIN_API_TOKEN) {
    candidates.push({
      token: process.env.ADMIN_API_TOKEN,
      session: { userId: 'usr-admin-01', role: 'SUPER_ADMIN', email: 'governance@switchuniversal.com' },
    });
  }
  if (process.env.OPS_API_TOKEN) {
    candidates.push({
      token: process.env.OPS_API_TOKEN,
      session: { userId: 'usr-ops-02', role: 'OPERATOR', email: 'ops@switchuniversal.com' },
    });
  }
  if (process.env.PARTNER_API_TOKEN) {
    candidates.push({
      token: process.env.PARTNER_API_TOKEN,
      session: {
        userId: 'usr-partner-03',
        role: 'PARTNER',
        email: 'partner@switchuniversal.com',
        tenantId: process.env.PARTNER_TENANT_ID || 'APEX-SWITCH-ZA',
      },
    });
  }

  // Test-only fixtures (disabled in development and production unless explicitly in test mode)
  if (process.env.NODE_ENV === 'test') {
    candidates.push(
      {
        token: 'su-live-admin-token-2026',
        session: { userId: 'usr-admin-01', role: 'SUPER_ADMIN', email: 'governance@switchuniversal.com' },
      },
      {
        token: 'su-live-ops-token-2026',
        session: { userId: 'usr-ops-02', role: 'OPERATOR', email: 'ops@switchuniversal.com' },
      },
      {
        token: 'su-live-partner-token-2026',
        session: {
          userId: 'usr-partner-03',
          role: 'PARTNER',
          email: 'david@apexbrokers.co.za',
          tenantId: 'APEX-SWITCH-ZA',
        },
      }
    );
  }

  const presentedDigest = createHash('sha256').update(presentedToken).digest();
  for (const candidate of candidates) {
    const candidateDigest = createHash('sha256').update(candidate.token).digest();
    if (timingSafeEqual(presentedDigest, candidateDigest)) {
      return candidate.session;
    }
  }
  return undefined;
}

declare module 'fastify' {
  interface FastifyRequest {
    user?: UserSession;
  }
}

export function authenticate(requiredRoles?: Array<'SUPER_ADMIN' | 'OPERATOR' | 'PARTNER' | 'CUSTOMER' | 'VIEWER'>) {
  return async (request: FastifyRequest, reply: FastifyReply) => {
    const authHeader = request.headers.authorization;
    const apiKey = request.headers['x-api-key'] as string | undefined;

    let token = '';
    if (authHeader && authHeader.startsWith('Bearer ')) {
      token = authHeader.substring(7).trim();
    } else if (apiKey) {
      token = apiKey.trim();
    }

    if (!token) {
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'Missing Bearer token or X-API-KEY header',
        statusCode: 401,
      });
    }

    // 1. Check env-configured tokens (and test-only fixtures when NODE_ENV === 'test')
    let session: UserSession | undefined = resolveAuthorizedSession(token);

    // 2. If not found, check dynamic SHA-256 hashed session store
    if (!session) {
      const tokenHash = createHash('sha256').update(token).digest('hex');
      const dynamicSession = store.getSessionByTokenHash(tokenHash);
      if (dynamicSession) {
        const user = store.getAuthUserById(dynamicSession.userId);
        if (user && user.isActive) {
          session = {
            userId: user.id,
            role: user.role,
            email: user.email,
            tenantId: user.tenantId,
          };
        }
      }
    }

    if (!session) {
      // Record failed security attempt
      store.recordAudit({
        userId: 'ANONYMOUS',
        userRole: 'UNAUTHENTICATED',
        action: 'SECURITY_ACCESS_DENIED',
        entityType: 'AUTH_GATEWAY',
        details: { path: request.url, ip: request.ip },
        ipAddress: request.ip,
      });

      return reply.status(403).send({
        error: 'Forbidden',
        message: 'Invalid authorization credential',
        statusCode: 403,
      });
    }

    if (requiredRoles && requiredRoles.length > 0) {
      if (!requiredRoles.includes(session.role)) {
        store.recordAudit({
          userId: session.userId,
          userRole: session.role,
          action: 'RBAC_PERMISSION_DENIED',
          entityType: 'ENDPOINT',
          details: { required: requiredRoles, actual: session.role, path: request.url },
          ipAddress: request.ip,
        });

        return reply.status(403).send({
          error: 'Forbidden',
          message: `Role ${session.role} does not have required permissions: [${requiredRoles.join(', ')}]`,
          statusCode: 403,
        });
      }
    }

    request.user = session;
  };
}

