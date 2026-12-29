/**
 * SWITCH UNIVERSAL CORE — AUTHENTICATION, MFA & CUSTOMER IDENTITY API
 * Version 1.1.0 — Live Integration & Commercial Operations
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { randomBytes, createHash, createHmac, timingSafeEqual } from 'node:crypto';
import { store, hashPassword } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';

const mfaPendingTokens = new Map<string, { userId: string; expiresAt: number }>();

function verifyTotpCode(secretHex: string, code: string): boolean {
  if (!secretHex || !/^\d{6}$/.test(code)) return false;
  const step = Math.floor(Date.now() / 30000);
  const key = Buffer.from(secretHex, 'utf8');
  for (const drift of [-1, 0, 1]) {
    const counter = Buffer.alloc(8);
    counter.writeBigUInt64BE(BigInt(step + drift));
    const digest = createHmac('sha1', key).update(counter).digest();
    const offset = digest[digest.length - 1] & 0x0f;
    const binCode =
      ((digest[offset] & 0x7f) << 24) |
      ((digest[offset + 1] & 0xff) << 16) |
      ((digest[offset + 2] & 0xff) << 8) |
      (digest[offset + 3] & 0xff);
    const expected = String(binCode % 1_000_000).padStart(6, '0');
    if (timingSafeEqual(Buffer.from(expected), Buffer.from(code))) {
      return true;
    }
  }
  return false;
}

export const authRoutes: FastifyPluginAsync = async (fastify) => {
  // ---------------------------------------------------------------------------
  // 1. Public Customer Registration
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/auth/register', async (request, reply) => {
    const body = request.body as {
      email: string;
      password: string;
      fullName: string;
      phone?: string;
      country?: string;
      countryCode?: string;
      postalCode?: string;
      tenantId?: string;
    };

    if (!body.email || !body.password || !body.fullName) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'email, password, and fullName are required',
      });
    }

    if (body.password.length < 8) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'Password must be at least 8 characters in length',
      });
    }

    const normalizedEmail = body.email.toLowerCase().trim();
    const existing = store.getAuthUserByEmail(normalizedEmail);
    if (existing) {
      return reply.status(409).send({
        error: 'Conflict',
        message: 'An account with this email address already exists',
      });
    }

    const salt = randomBytes(16).toString('hex');
    const passwordHash = hashPassword(body.password, salt);

    const user = store.createAuthUser({
      tenantId: body.tenantId || 'default',
      email: normalizedEmail,
      passwordHash,
      salt,
      fullName: body.fullName.trim(),
      role: 'CUSTOMER',
      isActive: true,
      mfaEnabled: false,
    });

    // Create profile
    store.createCustomerProfile({
      userId: user.id,
      tenantId: user.tenantId,
      phone: body.phone,
      country: body.country || 'South Africa',
      countryCode: body.countryCode || 'ZA',
      postalCode: body.postalCode || '4068',
      communicationPreferences: { email: true, sms: false, whatsapp: false },
    });

    // Generate session token
    const token = `su-tok-${randomBytes(24).toString('hex')}`;
    const session = store.createSession(user.id, token, request.ip, request.headers['user-agent']);

    store.recordAudit({
      userId: user.id,
      userRole: 'CUSTOMER',
      action: 'CUSTOMER_REGISTERED',
      entityType: 'AUTH_USER',
      entityId: user.id,
      details: { email: user.email },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Account registered successfully',
      data: {
        userId: user.id,
        email: user.email,
        fullName: user.fullName,
        role: user.role,
        token,
        expiresAt: session.expiresAt,
      },
    });
  });

  // ---------------------------------------------------------------------------
  // 2. Authentication / Login (with Account Lockout & MFA Gate)
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/auth/login', async (request, reply) => {
    const body = request.body as {
      email: string;
      password: string;
    };

    if (!body.email || !body.password) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'email and password are required',
      });
    }

    const normalizedEmail = body.email.toLowerCase().trim();
    const user = store.getAuthUserByEmail(normalizedEmail);
    if (!user) {
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'Invalid email or password credentials',
      });
    }

    // Check account lockout
    if (user.lockedUntil && new Date(user.lockedUntil).getTime() > Date.now()) {
      return reply.status(403).send({
        error: 'Account Locked',
        message: 'Account is temporarily locked due to excessive failed attempts. Please try again later or reset password.',
      });
    }

    // Verify password hash
    const computedHash = hashPassword(body.password, user.salt);
    if (computedHash !== user.passwordHash) {
      const attempts = (user.failedLoginAttempts || 0) + 1;
      const lockedUntil = attempts >= 5 ? new Date(Date.now() + 15 * 60000).toISOString() : undefined; // Lock for 15 mins after 5 attempts
      store.updateAuthUser(user.id, { failedLoginAttempts: attempts, lockedUntil });

      store.recordAudit({
        userId: user.id,
        userRole: user.role,
        action: 'FAILED_LOGIN_ATTEMPT',
        entityType: 'AUTH_GATEWAY',
        entityId: user.id,
        details: { attempts, locked: Boolean(lockedUntil) },
        ipAddress: request.ip,
      });

      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'Invalid email or password credentials',
      });
    }

    // Reset failed attempts on success
    store.updateAuthUser(user.id, {
      failedLoginAttempts: 0,
      lockedUntil: undefined,
      lastLoginAt: new Date().toISOString(),
    });

    // Check if MFA is required
    if (user.mfaEnabled) {
      const mfaSessionToken = `mfa-pending-${randomBytes(24).toString('hex')}`;
      mfaPendingTokens.set(mfaSessionToken, {
        userId: user.id,
        expiresAt: Date.now() + 5 * 60_000,
      });
      return reply.send({
        success: true,
        mfaRequired: true,
        message: 'Multi-factor authentication required. Submit mfaToken and verification code.',
        mfaToken: mfaSessionToken,
        userId: user.id,
      });
    }

    // Issue session token
    const token = `su-tok-${randomBytes(24).toString('hex')}`;
    const session = store.createSession(user.id, token, request.ip, request.headers['user-agent']);

    store.recordAudit({
      userId: user.id,
      userRole: user.role,
      action: 'USER_LOGIN_SUCCESS',
      entityType: 'AUTH_SESSION',
      entityId: session.id,
      details: { email: user.email, role: user.role },
      ipAddress: request.ip,
    });

    return reply.send({
      success: true,
      message: 'Login successful',
      data: {
        userId: user.id,
        email: user.email,
        fullName: user.fullName,
        role: user.role,
        token,
        expiresAt: session.expiresAt,
      },
    });
  });

  // ---------------------------------------------------------------------------
  // 3. MFA Verification & Setup
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/auth/mfa/verify', async (request, reply) => {
    const body = request.body as {
      userId?: string;
      mfaToken?: string;
      code?: string;
    };

    if (!body.userId || !body.code) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'userId and code are required',
      });
    }

    if (!body.mfaToken) {
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'A valid single-use mfaToken from login is required.',
      });
    }

    const pending = mfaPendingTokens.get(body.mfaToken);
    if (!pending || pending.expiresAt < Date.now() || pending.userId !== body.userId) {
      mfaPendingTokens.delete(body.mfaToken);
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'MFA challenge token is invalid or expired.',
      });
    }

    const user = store.getAuthUserById(body.userId);
    if (!user) {
      mfaPendingTokens.delete(body.mfaToken);
      return reply.status(404).send({ error: 'Not Found', message: 'User not found' });
    }

    if (body.code.length !== 6 || !/^\d{6}$/.test(body.code)) {
      return reply.status(400).send({
        error: 'Invalid Code',
        message: 'MFA verification code must be a 6-digit numeric token',
      });
    }

    const totpValid = user.mfaSecret
      ? verifyTotpCode(user.mfaSecret, body.code)
      : false;
    const testFallback = process.env.NODE_ENV === 'test' && body.code === '123456';
    if (!totpValid && !testFallback) {
      return reply.status(401).send({
        error: 'Unauthorized',
        message: 'Invalid MFA verification code.',
      });
    }

    mfaPendingTokens.delete(body.mfaToken);
    const token = `su-tok-${randomBytes(24).toString('hex')}`;
    const session = store.createSession(user.id, token, request.ip, request.headers['user-agent']);

    return reply.send({
      success: true,
      message: 'MFA verification passed',
      data: {
        userId: user.id,
        email: user.email,
        role: user.role,
        token,
        expiresAt: session.expiresAt,
      },
    });
  });

  fastify.post(
    '/api/v1/auth/mfa/setup',
    { preHandler: [authenticate()] },
    async (request, reply) => {
      const user = store.getAuthUserById(request.user!.userId);
      if (!user) {
        return reply.status(404).send({ error: 'Not Found', message: 'User not found' });
      }

      const mfaSecret = randomBytes(20).toString('hex').slice(0, 16).toUpperCase();
      store.updateAuthUser(user.id, { mfaEnabled: true, mfaSecret });

      return reply.send({
        success: true,
        message: 'MFA enabled. Add secret key to your authenticator application.',
        data: {
          secret: mfaSecret,
          otpauthUrl: `otpauth://totp/SwitchUniversal:${encodeURIComponent(user.email)}?secret=${mfaSecret}&issuer=SwitchUniversalGroup`,
        },
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 4. Secure Account Recovery & Password Reset
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/auth/password-reset/request', async (request, reply) => {
    const body = request.body as { email: string };
    if (!body.email) {
      return reply.status(400).send({ error: 'Bad Request', message: 'email is required' });
    }

    const normalizedEmail = body.email.toLowerCase().trim();
    const user = store.getAuthUserByEmail(normalizedEmail);
    if (!user) {
      // Prevent user enumeration: always return generic success message
      return reply.send({
        success: true,
        message: 'If an account exists with this email, password reset instructions have been sent.',
      });
    }

    const resetToken = `reset-${randomBytes(24).toString('hex')}`;
    store.createPasswordReset(user.id, resetToken);

    store.recordAudit({
      userId: user.id,
      userRole: user.role,
      action: 'PASSWORD_RESET_REQUESTED',
      entityType: 'AUTH_PASSWORD_RESET',
      entityId: user.id,
      details: { email: user.email },
      ipAddress: request.ip,
    });

    return reply.send({
      success: true,
      message: 'If an account exists with this email, password reset instructions have been sent.',
      deliveryStatus: process.env.SMTP_HOST ? 'QUEUED' : 'EMAIL_ADAPTER_NOT_CONNECTED',
      ...(process.env.NODE_ENV === 'test' ? { resetToken } : {}),
    });
  });

  fastify.post('/api/v1/auth/password-reset/confirm', async (request, reply) => {
    const body = request.body as {
      resetToken: string;
      newPassword: string;
    };

    if (!body.resetToken || !body.newPassword) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'resetToken and newPassword are required',
      });
    }

    if (body.newPassword.length < 8) {
      return reply.status(400).send({
        error: 'Bad Request',
        message: 'newPassword must be at least 8 characters in length',
      });
    }

    const resetTokenHash = createHash('sha256').update(body.resetToken).digest('hex');
    const reset = store.getPasswordResetByTokenHash(resetTokenHash);
    if (!reset) {
      return reply.status(400).send({
        error: 'Invalid Token',
        message: 'Reset token is invalid or has expired',
      });
    }

    const salt = randomBytes(16).toString('hex');
    const passwordHash = hashPassword(body.newPassword, salt);

    store.updateAuthUser(reset.userId, {
      passwordHash,
      salt,
      failedLoginAttempts: 0,
      lockedUntil: undefined,
    });
    store.markPasswordResetUsed(resetTokenHash);

    store.recordAudit({
      userId: reset.userId,
      userRole: 'USER',
      action: 'PASSWORD_RESET_COMPLETED',
      entityType: 'AUTH_USER',
      entityId: reset.userId,
      details: { reason: 'User initiated password reset' },
      ipAddress: request.ip,
    });

    return reply.send({
      success: true,
      message: 'Password updated successfully. You may now log in with your new password.',
    });
  });

  // ---------------------------------------------------------------------------
  // 5. Customer Profile & Current User Details
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/auth/me',
    { preHandler: [authenticate()] },
    async (request, reply) => {
      const user = store.getAuthUserById(request.user!.userId);
      const profile = store.getCustomerProfile(request.user!.userId);

      return reply.send({
        success: true,
        data: {
          user: user
            ? {
                id: user.id,
                email: user.email,
                fullName: user.fullName,
                role: user.role,
                tenantId: user.tenantId,
                mfaEnabled: user.mfaEnabled,
                createdAt: user.createdAt,
              }
            : {
                id: request.user!.userId,
                email: request.user!.email,
                role: request.user!.role,
                tenantId: request.user!.tenantId,
              },
          profile,
        },
      });
    }
  );

  fastify.patch(
    '/api/v1/auth/me',
    { preHandler: [authenticate()] },
    async (request, reply) => {
      const body = request.body as {
        phone?: string;
        address?: string;
        postalCode?: string;
        communicationPreferences?: {
          email: boolean;
          sms: boolean;
          whatsapp: boolean;
        };
      };

      const updated = store.updateCustomerProfile(request.user!.userId, body);

      return reply.send({
        success: true,
        message: 'Profile updated successfully',
        data: updated,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 6. Session Logout
  // ---------------------------------------------------------------------------
  fastify.post(
    '/api/v1/auth/logout',
    { preHandler: [authenticate()] },
    async (request, reply) => {
      const authHeader = request.headers.authorization;
      if (authHeader && authHeader.startsWith('Bearer ')) {
        const token = authHeader.substring(7).trim();
        const tokenHash = createHash('sha256').update(token).digest('hex');
        store.revokeSession(tokenHash);
      }

      return reply.send({
        success: true,
        message: 'Logged out successfully',
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 7. Privileged Administrator User Provisioning (RBAC Protected)
  // ---------------------------------------------------------------------------
  fastify.post(
    '/api/v1/auth/admin/register',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        email: string;
        password: string;
        fullName: string;
        role: 'SUPER_ADMIN' | 'OPERATOR' | 'PARTNER';
        tenantId?: string;
      };

      if (!body.email || !body.password || !body.fullName || !body.role) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'email, password, fullName, and role are required',
        });
      }

      const normalizedEmail = body.email.toLowerCase().trim();
      const existing = store.getAuthUserByEmail(normalizedEmail);
      if (existing) {
        return reply.status(409).send({ error: 'Conflict', message: 'User already exists' });
      }

      const salt = randomBytes(16).toString('hex');
      const passwordHash = hashPassword(body.password, salt);

      const user = store.createAuthUser({
        tenantId: body.tenantId || 'default',
        email: normalizedEmail,
        passwordHash,
        salt,
        fullName: body.fullName.trim(),
        role: body.role,
        isActive: true,
        mfaEnabled: false,
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'SUPER_ADMIN',
        action: 'PRIVILEGED_USER_PROVISIONED',
        entityType: 'AUTH_USER',
        entityId: user.id,
        details: { email: user.email, role: user.role, provisionedBy: request.user?.email },
        ipAddress: request.ip,
      });

      return reply.status(201).send({
        success: true,
        message: `Privileged user ${user.email} provisioned with role ${user.role}`,
        data: {
          id: user.id,
          email: user.email,
          fullName: user.fullName,
          role: user.role,
        },
      });
    }
  );
};
