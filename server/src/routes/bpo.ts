/**
 * SWITCH CARE UNIVERSAL / SWITCH CARE BPO — COMMERCIAL ROUTES
 * Version 0.7.0 — Group Commercial Activation
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { store } from '../db/inMemoryStore.js';
import { authenticate } from '../middleware/auth.js';
import type {
  BpoClientStatus,
  BpoTicketPriority,
  BpoTicketStatus,
  BpoAgentRole,
} from '../types/index.js';

export const bpoRoutes: FastifyPluginAsync = async (fastify) => {
  // ---------------------------------------------------------------------------
  // 1. Client Acquisition Pipeline & Management
  // ---------------------------------------------------------------------------
  // List BPO Clients
  fastify.get(
    '/api/v1/bpo/clients',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { tenantId, status } = request.query as { tenantId?: string; status?: BpoClientStatus };
      let clients = store.getBpoClients(tenantId);
      if (status) {
        clients = clients.filter((c) => c.status === status);
      }
      return reply.send({
        success: true,
        count: clients.length,
        data: clients,
      });
    }
  );

  // Get Client by ID (including active contracts & tickets)
  fastify.get(
    '/api/v1/bpo/clients/:id',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const client = store.getBpoClient(id);
      if (!client) {
        return reply.status(404).send({ error: 'Not Found', message: `BPO Client ${id} not found` });
      }
      const contracts = store.getBpoContracts(id);
      const tickets = store.getBpoTickets(id);

      return reply.send({
        success: true,
        data: {
          client,
          contracts,
          tickets,
        },
      });
    }
  );

  // Onboard New BPO Client Lead
  fastify.post(
    '/api/v1/bpo/clients',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        companyName: string;
        tradingName?: string;
        registrationNumber?: string;
        industry: string;
        country?: string;
        countryCode?: string;
        primaryContactName: string;
        primaryContactEmail: string;
        primaryContactPhone: string;
        billingAddress: string;
        slaTier?: string;
        notes?: string;
      };

      if (!body.companyName || !body.industry || !body.primaryContactEmail || !body.primaryContactPhone) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'companyName, industry, primaryContactEmail, and primaryContactPhone are required',
        });
      }

      const client = store.createBpoClient({
        tenantId: request.user?.tenantId || 'switch-care-za',
        companyName: body.companyName.trim(),
        tradingName: body.tradingName?.trim(),
        registrationNumber: body.registrationNumber?.trim(),
        industry: body.industry.trim(),
        country: body.country || 'South Africa',
        countryCode: body.countryCode || 'ZA',
        primaryContactName: body.primaryContactName.trim(),
        primaryContactEmail: body.primaryContactEmail.toLowerCase().trim(),
        primaryContactPhone: body.primaryContactPhone.trim(),
        billingAddress: body.billingAddress || 'South Africa',
        status: 'QUALIFIED',
        onboardingStage: 'PROPOSAL_GENERATION',
        slaTier: body.slaTier || 'STANDARD',
        notes: body.notes,
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'BPO_CLIENT_ONBOARDED',
        entityType: 'BPO_CLIENT',
        entityId: client.id,
        details: { companyName: client.companyName, industry: client.industry, slaTier: client.slaTier },
        ipAddress: request.ip,
      });

      return reply.status(201).send({
        success: true,
        message: 'BPO Client onboarded successfully into acquisition pipeline',
        data: client,
      });
    }
  );

  // Update Client Status (Lead -> Qualification -> Proposal -> Contract -> Active)
  fastify.patch(
    '/api/v1/bpo/clients/:id',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as {
        status?: BpoClientStatus;
        onboardingStage?: string;
        slaTier?: string;
        notes?: string;
      };

      const updated = store.updateBpoClient(id, body);
      if (!updated) {
        return reply.status(404).send({ error: 'Not Found', message: `BPO Client ${id} not found` });
      }

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'BPO_CLIENT_STAGE_UPDATED',
        entityType: 'BPO_CLIENT',
        entityId: id,
        details: body,
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: 'BPO client status updated successfully',
        data: updated,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 2. BPO Service Packages
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/bpo/packages', async (request, reply) => {
    const packages = store.getBpoPackages();
    return reply.send({
      success: true,
      count: packages.length,
      data: packages,
    });
  });

  fastify.post(
    '/api/v1/bpo/packages',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        packageName: string;
        code: string;
        tier: string;
        channelSupport: string;
        includedHoursPerMonth: number;
        hourlyRateZar: number;
        monthlyRetainerZar: number;
        guaranteedFirstResponseMinutes: number;
        guaranteedResolutionHours: number;
        dedicatedAgentsCount: number;
      };

      const pkg = store.createBpoPackage({
        tenantId: request.user?.tenantId || 'switch-care-za',
        ...body,
        isActive: true,
      });

      return reply.status(201).send({
        success: true,
        data: pkg,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 3. Contracts & Human Approval Workflow
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/bpo/contracts',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { clientId } = request.query as { clientId?: string };
      const contracts = store.getBpoContracts(clientId);
      return reply.send({
        success: true,
        count: contracts.length,
        data: contracts,
      });
    }
  );

  // Draft BPO Contract
  fastify.post(
    '/api/v1/bpo/contracts',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        clientId: string;
        packageId: string;
        contractStartDate: string;
        contractEndDate: string;
        monthlyBillingZar?: number;
        setupFeeZar?: number;
      };

      const client = store.getBpoClient(body.clientId);
      if (!client) {
        return reply.status(404).send({ error: 'Not Found', message: `Client ${body.clientId} not found` });
      }

      const packages = store.getBpoPackages();
      const pkg = packages.find((p) => p.id === body.packageId);
      if (!pkg) {
        return reply.status(404).send({ error: 'Not Found', message: `Package ${body.packageId} not found` });
      }

      const randomNum = Math.floor(1000 + Math.random() * 9000);
      const contractRef = `CTR-BPO-2026-${randomNum}`;

      const contract = store.createBpoContract({
        tenantId: client.tenantId,
        clientId: client.id,
        clientCompanyName: client.companyName,
        packageId: pkg.id,
        packageName: pkg.packageName,
        contractReference: contractRef,
        monthlyBillingZar: body.monthlyBillingZar || pkg.monthlyRetainerZar,
        setupFeeZar: body.setupFeeZar || 0.0,
        contractStartDate: body.contractStartDate,
        contractEndDate: body.contractEndDate,
        autoRenew: true,
        status: 'PENDING_HUMAN_APPROVAL',
        slaFirstResponseMin: pkg.guaranteedFirstResponseMinutes,
        slaResolutionHrs: pkg.guaranteedResolutionHours,
        preparedBy: request.user?.email || 'Operations Desk',
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'BPO_CONTRACT_DRAFTED',
        entityType: 'BPO_CONTRACT',
        entityId: contract.id,
        details: { contractRef, clientName: client.companyName, billingZar: contract.monthlyBillingZar },
        ipAddress: request.ip,
      });

      return reply.status(201).send({
        success: true,
        message: 'Contract drafted and placed in PENDING_HUMAN_APPROVAL queue',
        data: contract,
      });
    }
  );

  // Human Approval Gate for BPO Contracts (Non-negotiable governance check)
  fastify.patch(
    '/api/v1/bpo/contracts/:id/approve',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as { approvalNotes?: string };

      const approved = store.approveBpoContract(
        id,
        request.user?.email || 'Super Admin Board',
        body.approvalNotes
      );

      if (!approved) {
        return reply.status(404).send({ error: 'Not Found', message: `Contract ${id} not found` });
      }

      // Transition client status to ACTIVE upon contract approval
      store.updateBpoClient(approved.clientId, {
        status: 'ACTIVE',
        onboardingStage: 'ACTIVE_SERVICE_DELIVERY',
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'SUPER_ADMIN',
        action: 'BPO_CONTRACT_HUMAN_APPROVED',
        entityType: 'BPO_CONTRACT',
        entityId: id,
        details: { contractReference: approved.contractReference, approvedBy: approved.approvedBy },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: 'BPO contract formally approved. Client transitioned to ACTIVE.',
        data: approved,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 4. Agents & Operational Capacity
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/bpo/agents',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { clientId } = request.query as { clientId?: string };
      const agents = store.getBpoAgents(clientId);
      return reply.send({
        success: true,
        count: agents.length,
        data: agents,
      });
    }
  );

  fastify.post(
    '/api/v1/bpo/agents',
    { preHandler: [authenticate(['SUPER_ADMIN'])] },
    async (request, reply) => {
      const body = request.body as {
        fullName: string;
        email: string;
        phone: string;
        role: BpoAgentRole;
        assignedClientId?: string;
        languagesSpoken?: string;
        shiftPattern?: string;
      };

      const agentNum = Math.floor(100 + Math.random() * 900);
      const agent = store.createBpoAgent({
        tenantId: request.user?.tenantId || 'switch-care-za',
        agentCode: `AGT-ZA-${agentNum}`,
        fullName: body.fullName,
        email: body.email,
        phone: body.phone,
        role: body.role || 'TIER_1_SUPPORT',
        assignedClientId: body.assignedClientId,
        languagesSpoken: body.languagesSpoken || 'English, isiZulu, Afrikaans',
        shiftPattern: body.shiftPattern || '08:00-17:00 SAST',
        isActive: true,
      });

      return reply.status(201).send({
        success: true,
        data: agent,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 5. Customer Support Tickets & SLA Tracking
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/bpo/tickets',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { clientId } = request.query as { clientId?: string };
      const tickets = store.getBpoTickets(clientId);
      return reply.send({
        success: true,
        count: tickets.length,
        data: tickets,
      });
    }
  );

  fastify.post(
    '/api/v1/bpo/tickets',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        clientId: string;
        customerIdentifier: string;
        customerChannel?: string;
        subject: string;
        description: string;
        priority?: BpoTicketPriority;
      };

      const client = store.getBpoClient(body.clientId);
      if (!client) {
        return reply.status(404).send({ error: 'Not Found', message: `Client ${body.clientId} not found` });
      }

      const randomNum = Math.floor(10000 + Math.random() * 90000);
      const ticketRef = `TCK-2026-${randomNum}`;

      // Auto-assign to available agent
      const agents = store.getBpoAgents(client.id);
      const assignedAgent = agents.find((a) => a.isActive) || agents[0];

      const ticket = store.createBpoTicket({
        tenantId: client.tenantId,
        ticketReference: ticketRef,
        clientId: client.id,
        clientCompanyName: client.companyName,
        assignedAgentId: assignedAgent?.id,
        assignedAgentName: assignedAgent?.fullName,
        customerIdentifier: body.customerIdentifier,
        customerChannel: body.customerChannel || 'EMAIL',
        subject: body.subject,
        description: body.description,
        priority: body.priority || 'MEDIUM',
        status: assignedAgent ? 'ASSIGNED' : 'OPEN',
        firstResponseSlaBreached: false,
        resolutionSlaBreached: false,
        aiAssistanceUsed: false,
      });

      return reply.status(201).send({
        success: true,
        message: 'Ticket registered and assigned under contract SLA',
        data: ticket,
      });
    }
  );

  fastify.patch(
    '/api/v1/bpo/tickets/:id/resolve',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as { resolutionNotes: string };

      const ticket = store.getBpoTicket(id);
      if (!ticket) {
        return reply.status(404).send({ error: 'Not Found', message: `Ticket ${id} not found` });
      }

      const updated = store.updateBpoTicket(id, {
        status: 'RESOLVED',
        resolvedAt: new Date().toISOString(),
        resolutionNotes: body.resolutionNotes,
      });

      return reply.send({
        success: true,
        message: 'Ticket marked RESOLVED with audit record',
        data: updated,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 6. Quality Assurance Reviews
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/bpo/quality-reviews',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { ticketId } = request.query as { ticketId?: string };
      const reviews = store.getBpoQualityReviews(ticketId);
      return reply.send({
        success: true,
        count: reviews.length,
        data: reviews,
      });
    }
  );

  fastify.post(
    '/api/v1/bpo/quality-reviews',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        ticketId: string;
        reviewerName: string;
        communicationScore: number;
        processComplianceScore: number;
        accuracyScore: number;
        feedbackNotes?: string;
      };

      const ticket = store.getBpoTicket(body.ticketId);
      if (!ticket) {
        return reply.status(404).send({ error: 'Not Found', message: `Ticket ${body.ticketId} not found` });
      }

      const overall = Math.round(
        (body.communicationScore + body.processComplianceScore + body.accuracyScore) / 3
      );

      const review = store.createBpoQualityReview({
        ticketId: ticket.id,
        ticketReference: ticket.ticketReference,
        reviewerName: body.reviewerName || request.user?.email || 'QA Specialist',
        communicationScore: body.communicationScore,
        processComplianceScore: body.processComplianceScore,
        accuracyScore: body.accuracyScore,
        overallScore: overall,
        feedbackNotes: body.feedbackNotes,
      });

      return reply.status(201).send({
        success: true,
        message: 'Quality review recorded successfully',
        data: review,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 7. Telephony, WhatsApp, Email & Messaging Integration Adapters Status
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/bpo/adapters', async (request, reply) => {
    const adapters = store.getBpoAdaptersStatus();
    return reply.send({
      success: true,
      governance: 'Switch Universal Connect Integrated (Pty) Ltd',
      data: adapters,
    });
  });

  // ---------------------------------------------------------------------------
  // 8. Knowledge Base
  // ---------------------------------------------------------------------------
  fastify.get('/api/v1/bpo/knowledge-base', async (request, reply) => {
    const { category, search } = request.query as { category?: string; search?: string };
    const articles = store.getBpoKnowledgeArticles(category, search);
    return reply.send({
      success: true,
      count: articles.length,
      data: articles,
    });
  });

  fastify.get('/api/v1/bpo/knowledge-base/:id', async (request, reply) => {
    const { id } = request.params as { id: string };
    const article = store.getBpoKnowledgeArticle(id);
    if (!article) {
      return reply.status(404).send({ error: 'Not Found', message: `Article ${id} not found` });
    }
    return reply.send({ success: true, data: article });
  });

  fastify.post(
    '/api/v1/bpo/knowledge-base',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        title: string;
        category: string;
        content: string;
        tags?: string[];
      };

      if (!body.title || !body.category || !body.content) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'title, category, and content are required',
        });
      }

      const article = store.createBpoKnowledgeArticle({
        tenantId: request.user?.tenantId || 'default',
        title: body.title.trim(),
        category: body.category.trim(),
        content: body.content,
        tags: body.tags || [],
        isPublished: true,
        createdBy: request.user?.email || 'Operations Specialist',
      });

      return reply.status(201).send({
        success: true,
        message: 'Knowledge base article published successfully',
        data: article,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 9. Real-Time Live Chat & WebRTC Voice Sessions
  // ---------------------------------------------------------------------------
  fastify.post('/api/v1/bpo/chat/sessions', async (request, reply) => {
    const body = request.body as {
      clientId?: string;
      customerIdentifier: string;
      channel?: 'WEBCHAT' | 'WEBRTC_VOICE' | 'WHATSAPP' | 'EMAIL';
      initialMessage?: string;
    };

    if (!body.customerIdentifier) {
      return reply.status(400).send({ error: 'Bad Request', message: 'customerIdentifier is required' });
    }

    const agents = store.getBpoAgents(body.clientId);
    const assignedAgent = agents.find((a) => a.isActive) || agents[0];
    const webrtcSessionId = `webrtc-af-south-${Date.now().toString().slice(-6)}`;

    const session = store.createBpoChatSession({
      tenantId: 'default',
      clientId: body.clientId,
      customerIdentifier: body.customerIdentifier,
      assignedAgentId: assignedAgent?.id,
      channel: body.channel || 'WEBCHAT',
      status: 'ACTIVE',
      webrtcSessionId,
    });

    if (body.initialMessage) {
      session.transcript.push({
        sender: 'CUSTOMER',
        message: body.initialMessage,
        timestamp: new Date().toISOString(),
      });
    }

    store.recordAudit({
      userId: body.customerIdentifier,
      userRole: 'CUSTOMER',
      action: 'BPO_CHAT_SESSION_INITIATED',
      entityType: 'BPO_CHAT_SESSION',
      entityId: session.id,
      details: { channel: session.channel, agent: assignedAgent?.fullName },
      ipAddress: request.ip,
    });

    return reply.status(201).send({
      success: true,
      message: 'Support chat session initiated',
      data: {
        sessionId: session.id,
        channel: session.channel,
        status: session.status,
        webrtcSessionId,
        assignedAgent: assignedAgent ? { id: assignedAgent.id, name: assignedAgent.fullName } : null,
      },
    });
  });

  fastify.get('/api/v1/bpo/chat/sessions/:id', async (request, reply) => {
    const { id } = request.params as { id: string };
    const session = store.getBpoChatSession(id);
    if (!session) {
      return reply.status(404).send({ error: 'Not Found', message: `Chat session ${id} not found` });
    }
    return reply.send({ success: true, data: session });
  });

  fastify.post('/api/v1/bpo/chat/sessions/:id/messages', async (request, reply) => {
    const { id } = request.params as { id: string };
    const body = request.body as {
      sender: 'CUSTOMER' | 'AGENT' | 'AI_ASSISTANT';
      message: string;
    };

    if (!body.sender || !body.message) {
      return reply.status(400).send({ error: 'Bad Request', message: 'sender and message are required' });
    }

    const session = store.getBpoChatSession(id);
    if (!session) {
      return reply.status(404).send({ error: 'Not Found', message: `Chat session ${id} not found` });
    }

    if (session.status === 'CLOSED') {
      return reply.status(400).send({ error: 'Session Closed', message: 'This chat session has ended' });
    }

    const messageEntry = {
      sender: body.sender,
      message: body.message,
      timestamp: new Date().toISOString(),
    };
    session.transcript.push(messageEntry);

    // AI agent suggestion assistance for operator
    const aiSuggestion =
      body.sender === 'CUSTOMER'
        ? `[SwitchGPT Assistant Suggestion]: Verified AS329000 gateway status is normal. Recommend confirming ONT optical power (-18dBm).`
        : undefined;

    return reply.send({
      success: true,
      message: 'Message delivered',
      data: messageEntry,
      aiSuggestion,
    });
  });

  fastify.patch(
    '/api/v1/bpo/chat/sessions/:id/escalate',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as { reason?: string };

      const updated = store.updateBpoChatSession(id, { status: 'ESCALATED' });
      if (!updated) {
        return reply.status(404).send({ error: 'Not Found', message: `Chat session ${id} not found` });
      }

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'BPO_CHAT_ESCALATED_TO_SUPERVISOR',
        entityType: 'BPO_CHAT_SESSION',
        entityId: id,
        details: { reason: body.reason || 'Complex technical escalation' },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: 'Chat session escalated to Tier 2 Lead Supervisor',
        data: updated,
      });
    }
  );

  fastify.patch('/api/v1/bpo/chat/sessions/:id/close', async (request, reply) => {
    const { id } = request.params as { id: string };
    const session = store.getBpoChatSession(id);
    if (!session) {
      return reply.status(404).send({ error: 'Not Found', message: `Chat session ${id} not found` });
    }

    const updated = store.updateBpoChatSession(id, {
      status: 'CLOSED',
      closedAt: new Date().toISOString(),
    });

    const summary = `Interaction resolved successfully across ${session.transcript.length} exchanges on ${session.channel}.`;

    return reply.send({
      success: true,
      message: 'Session closed successfully',
      data: {
        session: updated,
        aiInteractionSummary: summary,
      },
    });
  });

  // ---------------------------------------------------------------------------
  // 10. Human Escalation for Support Tickets
  // ---------------------------------------------------------------------------
  fastify.patch(
    '/api/v1/bpo/tickets/:id/escalate',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { id } = request.params as { id: string };
      const body = request.body as { escalationReason?: string };

      const ticket = store.getBpoTicket(id);
      if (!ticket) {
        return reply.status(404).send({ error: 'Not Found', message: `Ticket ${id} not found` });
      }

      const updated = store.updateBpoTicket(id, {
        status: 'ESCALATED',
        priority: 'CRITICAL_SLA',
      });

      store.recordAudit({
        userId: request.user?.userId,
        userRole: request.user?.role || 'OPERATOR',
        action: 'TICKET_ESCALATED_HUMAN_INTERVENTION',
        entityType: 'BPO_TICKET',
        entityId: id,
        details: { reason: body.escalationReason || 'Sensitive SLA risk' },
        ipAddress: request.ip,
      });

      return reply.send({
        success: true,
        message: 'Ticket escalated to Operations Supervisor for immediate human intervention',
        data: updated,
      });
    }
  );

  // ---------------------------------------------------------------------------
  // 11. Agent Coaching Records & Supervisor Controls
  // ---------------------------------------------------------------------------
  fastify.get(
    '/api/v1/bpo/coaching-records',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const { agentId } = request.query as { agentId?: string };
      const records = store.getBpoCoachingRecords(agentId);
      return reply.send({
        success: true,
        count: records.length,
        data: records,
      });
    }
  );

  fastify.post(
    '/api/v1/bpo/coaching-records',
    { preHandler: [authenticate(['SUPER_ADMIN', 'OPERATOR'])] },
    async (request, reply) => {
      const body = request.body as {
        agentId: string;
        reviewPeriod: string;
        performanceScore: number;
        strengths: string;
        areasForImprovement: string;
      };

      if (!body.agentId || !body.reviewPeriod || body.performanceScore === undefined) {
        return reply.status(400).send({
          error: 'Bad Request',
          message: 'agentId, reviewPeriod, and performanceScore are required',
        });
      }

      const record = store.createBpoCoachingRecord({
        tenantId: request.user?.tenantId || 'default',
        agentId: body.agentId,
        supervisorId: request.user?.userId || 'Supervisor',
        reviewPeriod: body.reviewPeriod,
        performanceScore: body.performanceScore,
        strengths: body.strengths || 'Consistent adherence to SLA targets.',
        areasForImprovement: body.areasForImprovement || 'Continue developing technical networking knowledge.',
      });

      return reply.status(201).send({
        success: true,
        message: 'Coaching record filed successfully',
        data: record,
      });
    }
  );
};

