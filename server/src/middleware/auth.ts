/**
 * SWITCH UNIVERSAL CORE — AUTHENTICATION, RBAC & AUDIT LOGGING
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyRequest, FastifyReply } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import type { UserSession } from '../types/index.js';

// Pre-configured valid API tokens with role assignment for secure service-to-service & operator access
const AUTHORIZED_CREDENTIALS: Record<string, UserSession> = {
  // Production / Operator Token
  'su-live-admin-token-2026': {
    userId: 'usr-admin-01',
    role: 'SUPER_ADMIN',
    email: 'governance@switchuniversal.com',
  },
  'su-live-ops-token-2026': {
    userId: 'usr-ops-02',
    role: 'OPERATOR',
    email: 'ops@switchuniversal.com',
  },
  'su-live-partner-token-2026': {
    userId: 'usr-partner-03',
    role: 'PARTNER',
    email: 'david@apexbrokers.co.za',
    tenantId: 'APEX-SWITCH-ZA',
  },
};

declare module 'fastify' {
  interface FastifyRequest {
    user?: UserSession;
  }
}

import { createHash } from 'node:crypto';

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

    // 1. Check static authorized credentials (for backward compatibility and service-to-service access)
    let session: UserSession | undefined = AUTHORIZED_CREDENTIALS[token];

    // 2. If not found in static list, check dynamic session store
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

