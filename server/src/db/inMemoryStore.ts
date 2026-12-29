/**
 * SWITCH UNIVERSAL GROUP — DATA STORE & IN-MEMORY ENGINE
 * Version 0.7.0 — Group Commercial Activation & Multi-Company Integration
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import { randomUUID, randomBytes, scryptSync, createHash } from 'node:crypto';

export function hashPassword(password: string, salt: string): string {
  return scryptSync(password, salt, 64).toString('hex');
}

import type {
  Provider,
  ProviderVerificationStatus,
  ProviderOffer,
  CustomerEnquiry,
  Partner,
  CommissionRecord,
  AuditLog,
  CustomerOrder,
  OrderPaymentStatus,
  ProviderApplication,
  ProviderVerificationCheck,
  BpoClient,
  BpoServicePackage,
  BpoContract,
  BpoAgent,
  BpoAgentSkill,
  BpoAgentCapacity,
  BpoTicketAssignment,
  BpoQualityReview,
  BpoAdapterStatus,
  AiCustomerPlan,
  AiUsageEvent,
  AiBillingPeriod,
  AiProviderConfig,
  CrmAccount,
  CrmContact,
  CrmOpportunity,
  CrmActivity,
  LeadConversionEvent,
  MerchantAccount,
  MarketplaceOrderIntent,
  PaymentAttemptRecord,
  PartnerReferralEvent,
  CommissionReconciliationBatch,
  SubsidiaryFinancialSummary,
  ResearchDeliverable,
  ResearchProject,
  GroupSubsidiaryCode,
  FinancialMetricType,
  AuthUser,
  AuthUserRole,
  AuthSession,
  AuthPasswordReset,
  CustomerProfile,
  SwitchGptProviderHealthCheck,
  BpoKnowledgeBaseArticle,
  BpoChatSession,
  BpoCoachingRecord,
  SwitchListCategory,
  SwitchListDispute,
  WealthServiceCatalogItem,
  VoyageServiceCatalogItem,
  FinancialReconciliationLedger,
  GroupFinancialVarianceReport,
  AetherNetUtilityOrder,
  AetherNetBotSession,
  AetherNetReferralAttribution,
  AetherNetLineCode,
  AetherNetAutopilotPlaybook,
  AetherNetSimulationInput,
  AetherNetSimulationResult,
  AetherNetRevenueCategory,
} from '../types/index.js';
import {
  AETHER_NET_POPS,
  AETHER_NET_PLANS,
  AETHER_NET_UTILITY_PROVIDERS,
  AETHER_NET_AI_SPECIALISTS,
  AETHER_NET_SUPER_OS_STACK,
  AETHER_NET_ACCESS_LAYERS,
  buildAetherNetAutomationAdapters,
} from '../data/aetherNetSeed.js';
import {
  buildAetherNetRevenueStreams,
  createDefaultAutopilotPlaybooks,
  simulateAetherNetRevenue,
  forecastAetherNet12Months,
  buildAetherNetReadinessReport,
  exportAetherNetStreamsCsv,
} from '../data/aetherAutopilotEngine.js';
import { computeAetherNetPnl } from '../data/aetherPnlEngine.js';
import type { AetherNetPnlInput } from '../types/index.js';
import {
  createInitialGlobalProspects,
  exportProspectsCsv,
  type GlobalCorporateProspect,
  type GlobalProspectCategory,
  type GlobalProspectRegion,
  type GlobalProspectStage,
} from '../data/globalProspectDirectory.js';

class InMemoryStore {
  // 1. Core Providers, Offers, Baseline CRM & Partners
  private providers: Map<string, Provider> = new Map();
  private offers: Map<string, ProviderOffer> = new Map();
  private enquiries: Map<string, CustomerEnquiry> = new Map();
  private partners: Map<string, Partner> = new Map();
  private commissions: Map<string, CommissionRecord> = new Map();
  private orders: Map<string, CustomerOrder> = new Map();
  private auditLogs: AuditLog[] = [];
  private providerApplications: Map<string, ProviderApplication> = new Map();
  private providerChecks: ProviderVerificationCheck[] = [];

  // v1.1.0 Identity, Auth, MFA & Profiles
  private authUsers: Map<string, AuthUser> = new Map();
  private authSessions: Map<string, AuthSession> = new Map();
  private authPasswordResets: Map<string, AuthPasswordReset> = new Map();
  private customerProfiles: Map<string, CustomerProfile> = new Map();

  // v1.1.0 SwitchGPT Provider Health Checks
  private providerHealthChecks: SwitchGptProviderHealthCheck[] = [];

  // v1.1.0 BPO Realtime, Knowledge Base & Coaching
  private bpoKnowledgeBase: Map<string, BpoKnowledgeBaseArticle> = new Map();
  private bpoChatSessions: Map<string, BpoChatSession> = new Map();
  private bpoCoachingRecords: BpoCoachingRecord[] = [];

  // v1.1.0 SwitchList Categories & Disputes
  private switchListCategories: Map<string, SwitchListCategory> = new Map();
  private switchListDisputes: Map<string, SwitchListDispute> = new Map();

  // v1.1.0 Wealth & Voyage Catalogs
  private wealthCatalog: Map<string, WealthServiceCatalogItem> = new Map();
  private voyageCatalog: Map<string, VoyageServiceCatalogItem> = new Map();

  // v1.1.0 Financial Operations & Variance
  private reconciliationLedgers: Map<string, FinancialReconciliationLedger> = new Map();
  private varianceReports: GroupFinancialVarianceReport[] = [];


  // 2. Switch Care Universal / BPO
  private bpoClients: Map<string, BpoClient> = new Map();
  private bpoPackages: Map<string, BpoServicePackage> = new Map();
  private bpoContracts: Map<string, BpoContract> = new Map();
  private bpoAgents: Map<string, BpoAgent> = new Map();
  private bpoSkills: BpoAgentSkill[] = [];
  private bpoCapacity: Map<string, BpoAgentCapacity> = new Map();
  private bpoTickets: Map<string, BpoTicketAssignment> = new Map();
  private bpoQualityReviews: BpoQualityReview[] = [];

  // 3. SwitchGPT Enterprise Gateway
  private aiPlans: Map<string, AiCustomerPlan> = new Map();
  private aiUsageEvents: AiUsageEvent[] = [];
  private aiBillingPeriods: Map<string, AiBillingPeriod> = new Map();
  private aiProviderConfigs: Map<string, AiProviderConfig> = new Map();

  // 4. Shared Group CRM & Sales Pipeline
  private crmAccounts: Map<string, CrmAccount> = new Map();
  private crmContacts: Map<string, CrmContact> = new Map();
  private crmOpportunities: Map<string, CrmOpportunity> = new Map();
  private crmActivities: CrmActivity[] = [];
  private leadConversions: LeadConversionEvent[] = [];

  // 5. SwitchList Universal (Marketplace & Merchants)
  private merchantAccounts: Map<string, MerchantAccount> = new Map();
  private orderIntents: Map<string, MarketplaceOrderIntent> = new Map();
  private paymentAttempts: Map<string, PaymentAttemptRecord> = new Map();

  // 6. SwitchWealth & SwitchVoyage/Insure (Referrals & Reconciliation)
  private referralEvents: PartnerReferralEvent[] = [];
  private reconciliationBatches: Map<string, CommissionReconciliationBatch> = new Map();

  // 7. Subsidiary Financial Summaries
  private financialSummaries: SubsidiaryFinancialSummary[] = [];

  // 8. Switch Research Universal
  private researchProjects: Map<string, ResearchProject> = new Map();
  private researchDeliverables: ResearchDeliverable[] = [];

  // 9. AETHER-NeT SUPER (v7) Standalone Group Product + Autopilot Revenue Engine
  private aetherUtilityOrders: Map<string, AetherNetUtilityOrder> = new Map();
  private aetherBotSessions: AetherNetBotSession[] = [];
  private aetherReferrals: Map<string, AetherNetReferralAttribution> = new Map();
  private aetherPlaybooks: AetherNetAutopilotPlaybook[] = createDefaultAutopilotPlaybooks();
  private aetherYieldSnapshots: AetherNetSimulationResult[] = [];
  private aetherGlobalProspects: GlobalCorporateProspect[] = createInitialGlobalProspects();

  constructor() {
    this.seedInitialData();
  }

  private seedInitialData(): void {
    const now = new Date().toISOString();

    // -------------------------------------------------------------------------
    // 1. Core Providers
    // -------------------------------------------------------------------------
    const telkom: Provider = {
      id: randomUUID(),
      companyName: 'Telkom Openserve',
      tradingName: 'Openserve Wholesale & Retail',
      registrationNumber: '1991/005476/06',
      country: 'South Africa',
      countryCode: 'ZA',
      serviceCategories: 'Fibre, DSL, 5G Home, LiFi',
      websiteUrl: 'https://openserve.co.za',
      contactEmail: 'connect@openserve.co.za',
      contactPhone: '+27 12 311 4111',
      coverageAreas: 'Gauteng, Western Cape, KZN, Eastern Cape',
      verificationStatus: 'VERIFIED',
      verificationEvidence: 'ICASA ECNS & ECS Licences verified',
      reviewHistoryNotes: 'Full compliance verified on Tier-1 wholesale network',
      lastVerifiedAt: now,
      isPartner: true,
      createdAt: now,
      updatedAt: now,
    };

    const vuma: Provider = {
      id: randomUUID(),
      companyName: 'Vumatel (Pty) Ltd',
      tradingName: 'Vuma Fibre',
      registrationNumber: '2014/156789/07',
      country: 'South Africa',
      countryCode: 'ZA',
      serviceCategories: 'Fibre, Managed Wi-Fi',
      websiteUrl: 'https://vumatel.co.za',
      contactEmail: 'partnerships@vumatel.co.za',
      contactPhone: '+27 86 100 8862',
      coverageAreas: 'National Metro & Suburban Coverage',
      verificationStatus: 'VERIFIED',
      verificationEvidence: 'Open-access wholesale verified',
      reviewHistoryNotes: 'FTTH / FTTB network verified',
      lastVerifiedAt: now,
      isPartner: true,
      createdAt: now,
      updatedAt: now,
    };

    const switchFibre: Provider = {
      id: randomUUID(),
      companyName: 'SwitchFibre™ Networks (AS329000)',
      tradingName: 'Switch Universal Connect Integrated (Pty) Ltd',
      registrationNumber: '2026/099182/07',
      country: 'South Africa',
      countryCode: 'ZA',
      serviceCategories: '10G Fibre, Carrier Ethernet, LiFi, Satellite',
      websiteUrl: 'https://switchfibre.net',
      contactEmail: 'noc@switchuniversal.co.za',
      contactPhone: '+27 73 377 7093',
      coverageAreas: 'National KZN Metro Rings (Phoenix, Durban, Umhlanga) & Global Roaming',
      verificationStatus: 'VERIFIED',
      verificationEvidence: 'Autonomous System AS329000 & 10G Symmetrical Core Interconnect',
      reviewHistoryNotes: 'Tier-1 BGP peering & hitless failover certified',
      lastVerifiedAt: now,
      isPartner: true,
      createdAt: now,
      updatedAt: now,
    };

    this.providers.set(telkom.id, telkom);
    this.providers.set(vuma.id, vuma);
    this.providers.set(switchFibre.id, switchFibre);

    // Offers
    const offer10G: ProviderOffer = {
      id: randomUUID(),
      providerId: switchFibre.id,
      providerName: switchFibre.companyName,
      title: 'SwitchFibre™ 10 Gbps Symmetrical Supreme Flagship',
      category: 'SwitchFibre™',
      monthlyPriceZar: 2499.0,
      setupFeeZar: 0.0,
      cancellationFeeZar: 0.0,
      speedOrAllowance: '10 Gbps Symmetrical Ultra-Low Latency',
      unlimitedData: true,
      contractLengthMonths: 0,
      status: 'ACTIVE',
      verificationBadge: 'VERIFIED_OFFER',
      lastPriceUpdatedAt: now,
      createdAt: now,
      updatedAt: now,
    };
    this.offers.set(offer10G.id, offer10G);

    // Baseline Approved Partner for Commercial operations
    const partner1: Partner = {
      id: randomUUID(),
      businessName: 'KZN Fibre Connect Solutions',
      partnerType: 'REFERRAL',
      country: 'South Africa',
      contactPerson: 'Sipho Zulu',
      contactEmail: 'sipho@kznconnect.co.za',
      contactPhone: '+27 31 555 9876',
      agreementStatus: 'APPROVED',
      contractReference: 'CTR-PTN-2026-001',
      agreedCommissionRatePct: 15.0,
      referralCode: 'REF-KZN-001',
      totalReferralsCount: 8,
      approvedBy: 'Commercial Director',
      approvedAt: now,
      createdAt: now,
      updatedAt: now,
    };
    this.partners.set(partner1.id, partner1);

    // -------------------------------------------------------------------------
    // 2. Switch Care Universal / BPO Baseline
    // -------------------------------------------------------------------------
    const bpoPkgStandard: BpoServicePackage = {
      id: randomUUID(),
      tenantId: 'switch-care-za',
      packageName: 'Omni-Channel Customer Care — Growth Tier',
      code: 'BPO-PKG-GROWTH-01',
      tier: 'TIER_1_STANDARD',
      channelSupport: 'Email, Web Chat, Zero-Data USSD, WhatsApp Sandbox',
      includedHoursPerMonth: 160,
      hourlyRateZar: 125.0,
      monthlyRetainerZar: 20000.0,
      guaranteedFirstResponseMinutes: 15,
      guaranteedResolutionHours: 24,
      dedicatedAgentsCount: 2,
      isActive: true,
      createdAt: now,
      updatedAt: now,
    };

    const bpoPkgEnterprise: BpoServicePackage = {
      id: randomUUID(),
      tenantId: 'switch-care-za',
      packageName: '24/7 Enterprise Mission-Critical NOC & Care',
      code: 'BPO-PKG-ENT-247',
      tier: 'TIER_2_TECHNICAL',
      channelSupport: '24/7 Voice, Live Chat, WhatsApp, USSD, Ticketing API',
      includedHoursPerMonth: 720,
      hourlyRateZar: 165.0,
      monthlyRetainerZar: 118800.0,
      guaranteedFirstResponseMinutes: 5,
      guaranteedResolutionHours: 4,
      dedicatedAgentsCount: 6,
      isActive: true,
      createdAt: now,
      updatedAt: now,
    };

    this.bpoPackages.set(bpoPkgStandard.id, bpoPkgStandard);
    this.bpoPackages.set(bpoPkgEnterprise.id, bpoPkgEnterprise);

    const client1: BpoClient = {
      id: randomUUID(),
      tenantId: 'switch-care-za',
      companyName: 'Apex Logistics Southern Africa',
      tradingName: 'Apex Courier Express',
      registrationNumber: '2019/332145/07',
      industry: 'Freight, Logistics & Supply Chain',
      country: 'South Africa',
      countryCode: 'ZA',
      primaryContactName: 'Bongani Khumalo',
      primaryContactEmail: 'b.khumalo@apexlogistics.co.za',
      primaryContactPhone: '+27 31 566 2200',
      billingAddress: '44 Mahogany Ridge, Pinetown, Durban, 3610',
      status: 'ACTIVE',
      onboardingStage: 'SERVICE_DELIVERY_ACTIVE',
      slaTier: 'ENTERPRISE_247',
      notes: 'Pilot completed with 99.4% CSAT. Contract live.',
      createdAt: now,
      updatedAt: now,
    };
    this.bpoClients.set(client1.id, client1);

    const contract1: BpoContract = {
      id: randomUUID(),
      tenantId: 'switch-care-za',
      clientId: client1.id,
      clientCompanyName: client1.companyName,
      packageId: bpoPkgEnterprise.id,
      packageName: bpoPkgEnterprise.packageName,
      contractReference: 'CTR-BPO-2026-001',
      monthlyBillingZar: 118800.0,
      setupFeeZar: 15000.0,
      contractStartDate: '2026-01-01',
      contractEndDate: '2026-12-31',
      autoRenew: true,
      status: 'ACTIVE',
      slaFirstResponseMin: 5,
      slaResolutionHrs: 4,
      preparedBy: 'Operations Director',
      approvedBy: 'Group Commercial Review Board',
      approvedAt: now,
      approvalNotes: 'Fully approved with SLA guarantees and signed master service agreement',
      signatureEvidence: 'MSA-Apex-2026-Executed.pdf',
      createdAt: now,
      updatedAt: now,
    };
    this.bpoContracts.set(contract1.id, contract1);

    const agent1: BpoAgent = {
      id: randomUUID(),
      tenantId: 'switch-care-za',
      agentCode: 'AGT-ZA-001',
      fullName: 'Nandi Sithole',
      email: 'nandi.s@switchcare.co.za',
      phone: '+27 73 111 2233',
      role: 'TIER_1_SUPPORT',
      assignedClientId: client1.id,
      languagesSpoken: 'English, isiZulu, Afrikaans',
      shiftPattern: '07:00-15:30 SAST',
      isActive: true,
      createdAt: now,
      updatedAt: now,
    };
    this.bpoAgents.set(agent1.id, agent1);

    const ticket1: BpoTicketAssignment = {
      id: randomUUID(),
      tenantId: 'switch-care-za',
      ticketReference: 'TCK-2026-88190',
      clientId: client1.id,
      clientCompanyName: client1.companyName,
      assignedAgentId: agent1.id,
      assignedAgentName: agent1.fullName,
      customerIdentifier: 'cargo-tracking-9921',
      customerChannel: 'WHATSAPP',
      subject: 'Shipment Waybill #9921 Waypoint Delay Enquiry',
      description: 'Customer requests real-time status of refrigerated Durban-JHB container transit.',
      priority: 'HIGH',
      status: 'RESOLVED',
      firstRespondedAt: new Date(Date.now() - 3600000).toISOString(),
      firstResponseSlaBreached: false,
      resolutionSlaBreached: false,
      resolvedAt: now,
      resolutionNotes: 'Telemetry verified: Container arrived at Harrismith waypoint. Cleared with customer.',
      aiAssistanceUsed: true,
      aiSuggestedReply: 'Good day. We confirmed through IoT telematics that Container #9921 passed Harrismith safely.',
      createdAt: new Date(Date.now() - 7200000).toISOString(),
      updatedAt: now,
    };
    this.bpoTickets.set(ticket1.id, ticket1);

    // -------------------------------------------------------------------------
    // 3. SwitchGPT Enterprise Gateway Baseline
    // -------------------------------------------------------------------------
    const planEnterprise: AiCustomerPlan = {
      id: randomUUID(),
      tenantId: 'default',
      customerId: 'cust_apex_01',
      customerName: 'Apex Logistics Southern Africa',
      planTier: 'ENTERPRISE_CORE',
      monthlyAllowanceTokens: 50000000,
      dailyRequestLimit: 5000,
      monthlyRateZar: 4500.0,
      tokensConsumedThisPeriod: 1420500,
      requestsCountToday: 84,
      periodStartDate: '2026-03-01',
      periodEndDate: '2026-03-31',
      isActive: true,
      createdAt: now,
      updatedAt: now,
    };
    this.aiPlans.set(`${planEnterprise.tenantId}:${planEnterprise.customerId}`, planEnterprise);

    const geminiConfig: AiProviderConfig = {
      id: randomUUID(),
      providerName: 'Google Gemini (Vertex / AI Studio)',
      isEnabled: true,
      secretEnvVarName: 'GEMINI_API_KEY',
      modelsSupported: ['gemini-4-hydrogen', 'gemini-3.5-flash-lite', 'gemini-2.5-pro', 'gemini-2.5-flash', 'gemini-2.5-flash-thinking'],
      rpmLimit: 120,
      tpmLimit: 1000000,
      costPerMillionInputUsd: 0.15,
      costPerMillionOutputUsd: 0.60,
      configuredBy: 'CTO / System Architect',
      lastVerifiedAt: now,
      updatedAt: now,
    };
    this.aiProviderConfigs.set(geminiConfig.providerName, geminiConfig);

    const openWeightConfig: AiProviderConfig = {
      id: randomUUID(),
      providerName: 'Open-Weight Engine (vLLM / HuggingFace)',
      isEnabled: true,
      secretEnvVarName: 'OPENWEIGHT_API_KEY',
      modelsSupported: ['llama-3.3-70b-instruct', 'llama-3.1-8b-instruct', 'mistral-large-2407', 'deepseek-v3'],
      rpmLimit: 200,
      tpmLimit: 1500000,
      costPerMillionInputUsd: 0.20,
      costPerMillionOutputUsd: 0.70,
      configuredBy: 'CTO / System Architect',
      lastVerifiedAt: now,
      updatedAt: now,
    };
    this.aiProviderConfigs.set(openWeightConfig.providerName, openWeightConfig);

    // -------------------------------------------------------------------------
    // 4. Shared Group CRM Baseline
    // -------------------------------------------------------------------------
    const account1: CrmAccount = {
      id: randomUUID(),
      tenantId: 'default',
      subsidiaryCode: 'SWITCH_CORE',
      accountName: 'Phoenix Industrial Tech Park',
      industry: 'Light Manufacturing & Logistics',
      country: 'South Africa',
      countryCode: 'ZA',
      postalCode: '4068',
      annualRevenueEstimateZar: 15000000.0,
      createdAt: now,
      updatedAt: now,
    };
    this.crmAccounts.set(account1.id, account1);

    const opp1: CrmOpportunity = {
      id: randomUUID(),
      accountId: account1.id,
      tenantId: 'default',
      subsidiaryCode: 'SWITCH_CORE',
      opportunityName: '10 Gbps Metro Ring & BPO Interconnect Deployment',
      stage: 'NEGOTIATION_REVIEW',
      estimatedDealValueZar: 420000.0,
      probabilityPct: 80,
      weightedValueZar: 336000.0,
      expectedCloseDate: '2026-04-15',
      dealOwner: 'Regional Commercial Director',
      leadSource: 'Phoenix Community Fibre Drive',
      createdAt: now,
      updatedAt: now,
    };
    this.crmOpportunities.set(opp1.id, opp1);

    // -------------------------------------------------------------------------
    // 5. SwitchList Universal (Marketplace & Merchants) Baseline
    // -------------------------------------------------------------------------
    const merchant1: MerchantAccount = {
      id: randomUUID(),
      tenantId: 'switch-list',
      businessName: 'KZN Optical & Wireless Supplies',
      tradingName: 'KZN OpticDirect',
      registrationNumber: '2021/449102/07',
      country: 'South Africa',
      countryCode: 'ZA',
      taxNumber: '4990182741',
      contactEmail: 'sales@kznopticdirect.co.za',
      contactPhone: '+27 31 500 9000',
      storeCategory: 'Networking, SFP+ Modules & Micro-Solar',
      verificationStatus: 'VERIFIED',
      commissionRatePct: 8.5,
      subscriptionPlan: 'PROFESSIONAL_MERCHANT',
      payoutBankAccountVerified: true,
      approvedBy: 'Head of Marketplace Operations',
      createdAt: now,
      updatedAt: now,
    };
    this.merchantAccounts.set(merchant1.id, merchant1);

    const intent1: MarketplaceOrderIntent = {
      id: randomUUID(),
      tenantId: 'switch-list',
      merchantId: merchant1.id,
      merchantName: merchant1.businessName,
      buyerName: 'Devan Pillay',
      buyerEmail: 'devan.p@mountedgecombe.co.za',
      buyerPhone: '+27 82 444 8899',
      buyerDeliveryAddress: '15 Broadlands, Mount Edgecombe Estate, 4300',
      listingItemTitle: '10G SFP+ BiDi Optical Transceiver Pair (10km Single-Mode LC)',
      listingSku: 'SKU-SFP-10G-BIDI-10KM',
      quantity: 2,
      unitPriceZar: 899.0,
      totalAmountZar: 1798.0,
      status: 'PAYMENT_CLEARED',
      paymentReference: 'PAY-OZOW-2026-9921',
      idempotencyKey: 'IDEMP-ORD-INT-2026-001',
      sellerNotes: 'Pre-inspected. Dispatched via DHL Express Africa.',
      createdAt: now,
      updatedAt: now,
    };
    this.orderIntents.set(intent1.id, intent1);

    // -------------------------------------------------------------------------
    // 6. Subsidiary Financial Summaries Baseline (ACTUAL & ESTIMATE)
    // -------------------------------------------------------------------------
    const finSummaries: SubsidiaryFinancialSummary[] = [
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_CORE',
        subsidiaryName: 'Switch Universal Core (Connectivity & Infrastructure)',
        financialPeriod: '2026-Q1',
        metricType: 'ACTUAL',
        grossRevenueZar: 845000.0,
        costOfSalesZar: 320000.0,
        operatingExpensesZar: 195000.0,
        netOperatingProfitZar: 330000.0,
        reconciliationNotes: 'Audited wholesale connectivity and 10G access revenue',
        reportedAt: now,
      },
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_CARE_BPO',
        subsidiaryName: 'Switch Care Universal / BPO Services',
        financialPeriod: '2026-Q1',
        metricType: 'ACTUAL',
        grossRevenueZar: 356400.0,
        costOfSalesZar: 142000.0,
        operatingExpensesZar: 68000.0,
        netOperatingProfitZar: 146400.0,
        reconciliationNotes: 'Contract retainer clearances across enterprise client portfolio',
        reportedAt: now,
      },
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_GPT',
        subsidiaryName: 'SwitchGPT AI Gateway & Solutions',
        financialPeriod: '2026-Q1',
        metricType: 'ESTIMATE',
        grossRevenueZar: 112500.0,
        costOfSalesZar: 34000.0,
        operatingExpensesZar: 22000.0,
        netOperatingProfitZar: 56500.0,
        reconciliationNotes: 'Estimated token usage allocation and monthly plan fees',
        reportedAt: now,
      },
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_LIST',
        subsidiaryName: 'SwitchList Universal Marketplace',
        financialPeriod: '2026-Q1',
        metricType: 'ESTIMATE',
        grossRevenueZar: 68900.0,
        costOfSalesZar: 12000.0,
        operatingExpensesZar: 18500.0,
        netOperatingProfitZar: 38400.0,
        reconciliationNotes: 'Marketplace merchant commissions and order-intent fees',
        reportedAt: now,
      },
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_WEALTH',
        subsidiaryName: 'SwitchWealth Universal (Authorized Financial Partners)',
        financialPeriod: '2026-Q1',
        metricType: 'ESTIMATE',
        grossRevenueZar: 45000.0,
        costOfSalesZar: 5000.0,
        operatingExpensesZar: 12000.0,
        netOperatingProfitZar: 28000.0,
        reconciliationNotes: 'Consent-based qualified financial advisory referral fees (non-custodial)',
        reportedAt: now,
      },
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_VOYAGE_INSURE',
        subsidiaryName: 'SwitchVoyage & Insure Universal',
        financialPeriod: '2026-Q1',
        metricType: 'ESTIMATE',
        grossRevenueZar: 38200.0,
        costOfSalesZar: 4200.0,
        operatingExpensesZar: 9500.0,
        netOperatingProfitZar: 24500.0,
        reconciliationNotes: 'Travel roaming eSIM commissions and partner referral fees',
        reportedAt: now,
      },
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_RESEARCH',
        subsidiaryName: 'Switch Research Universal (R&D & Prototypes)',
        financialPeriod: '2026-Q1',
        metricType: 'PROJECTION',
        grossRevenueZar: 180000.0,
        costOfSalesZar: 75000.0,
        operatingExpensesZar: 45000.0,
        netOperatingProfitZar: 60000.0,
        reconciliationNotes: 'Client-commissioned quantum networking and LiFi protocol specs',
        reportedAt: now,
      },
    ];
    this.financialSummaries.push(...finSummaries);

    // -------------------------------------------------------------------------
    // 7. Switch Research Universal Baseline
    // -------------------------------------------------------------------------
    const project1: ResearchProject = {
      id: randomUUID(),
      projectCode: 'RES-LIFI-10G',
      title: 'Solar-Powered Optical Free-Space LiFi Mesh Interconnect',
      leadResearcher: 'Switch Advanced Networking Lab (af-south-1)',
      researchFocus: 'Wireless Optical Communications & RF-Free Indoor Mesh',
      prototypeStage: 'LAB_BENCH_TESTING',
      openSourceComponent: true,
      budgetAllocatedZar: 250000.0,
      milestonesCount: 5,
      createdAt: now,
      updatedAt: now,
    };
    this.researchProjects.set(project1.projectCode, project1);

    const deliverable1: ResearchDeliverable = {
      id: randomUUID(),
      projectCode: project1.projectCode,
      projectName: project1.title,
      leadResearcher: project1.leadResearcher,
      deliverableTitle: 'Hardware Prototype Circuit Diagram & Photodiode Receiver Specs',
      deliverableCategory: 'PROTOTYPE_SPECIFICATION',
      ipClassification: 'CONFIDENTIAL_PROPRIETARY',
      status: 'VERIFIED_COMPLETED',
      completionPercentage: 100,
      reviewNotes: 'Verified 1.2 Gbps optical transmission achieved over 15m line of sight in Durban testbed.',
      publishedDate: '2026-02-28',
      createdAt: now,
      updatedAt: now,
    };
    this.researchDeliverables.push(deliverable1);

    // -------------------------------------------------------------------------
    // 8. v1.1.0 Identity, Auth Users & Customer Profiles
    // -------------------------------------------------------------------------
    const adminSalt = randomBytes(16).toString('hex');
    const adminUser: AuthUser = {
      id: randomUUID(),
      tenantId: 'default',
      email: 'admin@switchuniversal.com',
      passwordHash: hashPassword('SwitchCoreAdmin2026Secure!', adminSalt),
      salt: adminSalt,
      fullName: 'Switch Universal Executive Administrator',
      role: 'SUPER_ADMIN',
      isActive: true,
      mfaEnabled: true,
      mfaSecret: 'JBSWY3DPEHPK3PXP',
      failedLoginAttempts: 0,
      createdAt: now,
      updatedAt: now,
    };
    this.authUsers.set(adminUser.id, adminUser);

    const opsSalt = randomBytes(16).toString('hex');
    const opsUser: AuthUser = {
      id: randomUUID(),
      tenantId: 'default',
      email: 'ops@switchuniversal.com',
      passwordHash: hashPassword('SwitchOps2026Secure!', opsSalt),
      salt: opsSalt,
      fullName: 'Operations Desk Lead',
      role: 'OPERATOR',
      isActive: true,
      mfaEnabled: false,
      failedLoginAttempts: 0,
      createdAt: now,
      updatedAt: now,
    };
    this.authUsers.set(opsUser.id, opsUser);

    const custSalt = randomBytes(16).toString('hex');
    const customerUser: AuthUser = {
      id: randomUUID(),
      tenantId: 'default',
      email: 'carlcameron24@gmail.com',
      passwordHash: hashPassword('Customer2026Secure!', custSalt),
      salt: custSalt,
      fullName: 'Carl Cameron',
      role: 'CUSTOMER',
      isActive: true,
      mfaEnabled: false,
      failedLoginAttempts: 0,
      createdAt: now,
      updatedAt: now,
    };
    this.authUsers.set(customerUser.id, customerUser);

    const customerProfile: CustomerProfile = {
      id: randomUUID(),
      userId: customerUser.id,
      tenantId: 'default',
      phone: '+27 73 377 7093',
      address: 'Mount Edgecombe, eThekwini, KwaZulu-Natal',
      country: 'South Africa',
      countryCode: 'ZA',
      postalCode: '4300',
      communicationPreferences: {
        email: true,
        sms: true,
        whatsapp: true,
      },
      createdAt: now,
      updatedAt: now,
    };
    this.customerProfiles.set(customerProfile.userId, customerProfile);

    // -------------------------------------------------------------------------
    // 9. v1.1.0 SwitchList Categories & Disputes
    // -------------------------------------------------------------------------
    const cat1: SwitchListCategory = { id: randomUUID(), categoryName: 'Networking & Optical Hardware', slug: 'networking-optical', isActive: true };
    const cat2: SwitchListCategory = { id: randomUUID(), categoryName: 'SFP+ & BiDi Transceivers', slug: 'sfp-transceivers', parentId: cat1.id, isActive: true };
    const cat3: SwitchListCategory = { id: randomUUID(), categoryName: 'Micro-Solar & Uninterruptible Power', slug: 'micro-solar-ups', isActive: true };
    const cat4: SwitchListCategory = { id: randomUUID(), categoryName: 'Satellite & IoT Equipment', slug: 'satellite-iot', isActive: true };
    this.switchListCategories.set(cat1.id, cat1);
    this.switchListCategories.set(cat2.id, cat2);
    this.switchListCategories.set(cat3.id, cat3);
    this.switchListCategories.set(cat4.id, cat4);

    const dispute1: SwitchListDispute = {
      id: randomUUID(),
      orderIntentId: intent1.id,
      buyerEmail: intent1.buyerEmail,
      reason: 'Courier transit tracking verification inquiry',
      status: 'OPEN',
      resolutionNotes: 'Tracking assigned: DHL-AF-8892110; in transit to Mount Edgecombe.',
      createdAt: now,
    };
    this.switchListDisputes.set(dispute1.id, dispute1);

    // -------------------------------------------------------------------------
    // 10. v1.1.0 Wealth & Voyage Service Catalogs
    // -------------------------------------------------------------------------
    const wealth1: WealthServiceCatalogItem = {
      id: randomUUID(),
      title: 'Commercial Treasury & Institutional FX Hedging',
      category: 'Foreign Exchange & Treasury',
      authorizedFspName: 'Standard Bank Corporate & Investment Banking',
      fspLicenseNumber: 'FSP 11287',
      description: 'Authorized wholesale spot and forward foreign exchange facilities with automated settlement pipelines.',
      isActive: true,
      createdAt: now,
    };
    const wealth2: WealthServiceCatalogItem = {
      id: randomUUID(),
      title: 'Private Wealth Management & Liquidity Management',
      category: 'Wealth Management',
      authorizedFspName: 'Investec Wealth & Investment (Pty) Ltd',
      fspLicenseNumber: 'FSP 15886',
      description: 'Custom discretionary wealth portfolios and cross-border currency structuring under verified regulatory oversight.',
      isActive: true,
      createdAt: now,
    };
    this.wealthCatalog.set(wealth1.id, wealth1);
    this.wealthCatalog.set(wealth2.id, wealth2);

    const voyage1: VoyageServiceCatalogItem = {
      id: randomUUID(),
      title: 'SwitchVoyage 195-Country Global Multi-IMSI Roaming eSIM Pass',
      category: 'International Connectivity',
      destinationCountries: ['South Africa', 'United Kingdom', 'United States', 'UAE', 'Singapore', 'European Union', 'Kenya', 'Mauritius'],
      providerName: 'Switch Universal Carrier Alliance (AS329000)',
      pricingEstimateZar: 499.0,
      isActive: true,
      createdAt: now,
    };
    const voyage2: VoyageServiceCatalogItem = {
      id: randomUUID(),
      title: 'Executive International Travel Protection & Medical Evacuation Referral',
      category: 'Travel Insurance Referral',
      destinationCountries: ['Worldwide'],
      providerName: 'Sanlam International Travel Guard FSP 2759',
      pricingEstimateZar: 250.0,
      isActive: true,
      createdAt: now,
    };
    this.voyageCatalog.set(voyage1.id, voyage1);
    this.voyageCatalog.set(voyage2.id, voyage2);

    // -------------------------------------------------------------------------
    // 11. v1.1.0 BPO Knowledge Base & Coaching
    // -------------------------------------------------------------------------
    const kb1: BpoKnowledgeBaseArticle = {
      id: randomUUID(),
      tenantId: 'default',
      title: 'SLA Escalation Matrix & Severity Tier Protocols',
      category: 'Operations',
      content: 'Tier 1 response guaranteed within 15 minutes. Severity 1 (total outage) escalates to Tier 2 and NOC lead within 30 minutes.',
      tags: ['SLA', 'Escalations', 'Incident Management'],
      isPublished: true,
      createdBy: 'Governance Desk',
      createdAt: now,
      updatedAt: now,
    };
    const kb2: BpoKnowledgeBaseArticle = {
      id: randomUUID(),
      tenantId: 'default',
      title: 'Fiber ONT Hitless Failover & Dual-BGP Peering Diagnostic Steps',
      category: 'Technical Support',
      content: 'Standard operating procedure for switching customer circuits from Primary Openserve/Vuma to AS329000 backup microwave.',
      tags: ['Fiber', 'BGP', 'ONT', 'Diagnostics'],
      isPublished: true,
      createdBy: 'NOC Lead Engineer',
      createdAt: now,
      updatedAt: now,
    };
    const kb3: BpoKnowledgeBaseArticle = {
      id: randomUUID(),
      tenantId: 'default',
      title: 'POPIA & GDPR Customer Data Protection Protocol',
      category: 'Compliance',
      content: 'Support agents must obtain verbal or written affirmative consent before querying customer circuit details or billing history.',
      tags: ['POPIA', 'Privacy', 'Compliance', 'Security'],
      isPublished: true,
      createdBy: 'Legal & Compliance Officer',
      createdAt: now,
      updatedAt: now,
    };
    this.bpoKnowledgeBase.set(kb1.id, kb1);
    this.bpoKnowledgeBase.set(kb2.id, kb2);
    this.bpoKnowledgeBase.set(kb3.id, kb3);

    const coaching1: BpoCoachingRecord = {
      id: randomUUID(),
      tenantId: 'default',
      agentId: agent1.id,
      supervisorId: opsUser.id,
      reviewPeriod: '2026-W10',
      performanceScore: 94.5,
      strengths: 'Excellent first-response latency (average 6.2 mins) and professional compliance adherence.',
      areasForImprovement: 'Expand knowledge of SFP+ 10G transceiver wavelength compatibility.',
      createdAt: now,
    };
    this.bpoCoachingRecords.push(coaching1);

    // -------------------------------------------------------------------------
    // 12. v1.1.0 SwitchGPT Provider Health Checks
    // -------------------------------------------------------------------------
    this.providerHealthChecks.push(
      {
        id: randomUUID(),
        providerName: 'gemini',
        status: process.env.GEMINI_API_KEY ? 'OPERATIONAL' : 'BLOCKED_CREDENTIALS_REQUIRED',
        responseLatencyMs: 118,
        checkedAt: now,
      },
      {
        id: randomUUID(),
        providerName: 'openai',
        status: process.env.OPENAI_API_KEY ? 'OPERATIONAL' : 'BLOCKED_CREDENTIALS_REQUIRED',
        responseLatencyMs: 142,
        checkedAt: now,
      },
      {
        id: randomUUID(),
        providerName: 'anthropic',
        status: process.env.ANTHROPIC_API_KEY ? 'OPERATIONAL' : 'BLOCKED_CREDENTIALS_REQUIRED',
        responseLatencyMs: 165,
        checkedAt: now,
      }
    );

    // -------------------------------------------------------------------------
    // 13. v1.1.0 Financial Reconciliation Ledgers & Variance Reports
    // -------------------------------------------------------------------------
    const ledger1: FinancialReconciliationLedger = {
      id: randomUUID(),
      subsidiaryCode: 'SWITCH_CORE',
      ledgerPeriod: '2026-Q1',
      totalClearedRevenueZar: 845000.0,
      totalCostsZar: 515000.0,
      settledProfitZar: 330000.0,
      status: 'RECONCILED',
      approvedBy: 'Chief Financial Officer',
      createdAt: now,
    };
    const ledger2: FinancialReconciliationLedger = {
      id: randomUUID(),
      subsidiaryCode: 'SWITCH_CARE_BPO',
      ledgerPeriod: '2026-Q1',
      totalClearedRevenueZar: 356400.0,
      totalCostsZar: 210000.0,
      settledProfitZar: 146400.0,
      status: 'RECONCILED',
      approvedBy: 'Chief Financial Officer',
      createdAt: now,
    };
    this.reconciliationLedgers.set(ledger1.id, ledger1);
    this.reconciliationLedgers.set(ledger2.id, ledger2);

    this.varianceReports.push(
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_CORE',
        financialPeriod: '2026-Q1',
        actualRevenueZar: 845000.0,
        projectedRevenueZar: 820000.0,
        variancePercentage: 3.05,
        varianceAnalysis: 'Higher than projected adoption of 10G Symmetrical Flagship enterprise circuits in eThekwini Metro.',
        createdAt: now,
      },
      {
        id: randomUUID(),
        subsidiaryCode: 'SWITCH_CARE_BPO',
        financialPeriod: '2026-Q1',
        actualRevenueZar: 356400.0,
        projectedRevenueZar: 350000.0,
        variancePercentage: 1.83,
        varianceAnalysis: 'Onboarding of 2 additional enterprise SLA contracts accelerated recurring monthly retainer baseline.',
        createdAt: now,
      }
    );
  }


  // ===========================================================================
  // 1. CORE PROVIDERS & OFFERS
  // ===========================================================================
  getProviders(country?: string, status?: ProviderVerificationStatus): Provider[] {
    let list = Array.from(this.providers.values());
    if (country) {
      list = list.filter((p) => p.country.toLowerCase() === country.toLowerCase() || p.countryCode.toLowerCase() === country.toLowerCase());
    }
    if (status) {
      list = list.filter((p) => p.verificationStatus === status);
    }
    return list;
  }

  getProvider(id: string): Provider | undefined {
    return this.providers.get(id);
  }

  createProvider(data: Omit<Provider, 'id' | 'createdAt' | 'updatedAt'>): Provider {
    const id = randomUUID();
    const now = new Date().toISOString();
    const provider: Provider = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.providers.set(id, provider);
    return provider;
  }

  updateProvider(id: string, updates: Partial<Provider>): Provider | undefined {
    const existing = this.providers.get(id);
    if (!existing) return undefined;
    const updated: Provider = {
      ...existing,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.providers.set(id, updated);
    return updated;
  }

  deleteProvider(id: string): boolean {
    return this.providers.delete(id);
  }

  getOffers(providerId?: string, category?: string): ProviderOffer[] {
    let list = Array.from(this.offers.values());
    if (providerId) {
      list = list.filter((o) => o.providerId === providerId);
    }
    if (category) {
      list = list.filter((o) => o.category.toLowerCase().includes(category.toLowerCase()));
    }
    return list;
  }

  createOffer(data: Omit<ProviderOffer, 'id' | 'createdAt' | 'updatedAt' | 'lastPriceUpdatedAt'>): ProviderOffer {
    const id = randomUUID();
    const now = new Date().toISOString();
    const offer: ProviderOffer = {
      ...data,
      id,
      lastPriceUpdatedAt: now,
      createdAt: now,
      updatedAt: now,
    };
    this.offers.set(id, offer);
    return offer;
  }

  deleteOffer(id: string): boolean {
    return this.offers.delete(id);
  }

  // ===========================================================================
  // 2. CUSTOMER CRM & ENQUIRIES
  // ===========================================================================
  getEnquiries(stageOrEmail?: string, search?: string): CustomerEnquiry[] {
    let list = Array.from(this.enquiries.values()).filter((e) => !e.isDeleted);
    if (stageOrEmail) {
      list = list.filter(
        (e) =>
          e.pipelineStage === stageOrEmail ||
          e.email.toLowerCase() === stageOrEmail.toLowerCase()
      );
    }
    if (search) {
      const q = search.toLowerCase();
      list = list.filter(
        (e) =>
          e.customerName.toLowerCase().includes(q) ||
          e.email.toLowerCase().includes(q) ||
          e.telephone.includes(q) ||
          (e.customerRequirements && e.customerRequirements.toLowerCase().includes(q))
      );
    }
    return list;
  }

  getEnquiry(id: string): CustomerEnquiry | undefined {
    const enquiry = this.enquiries.get(id);
    if (!enquiry || enquiry.isDeleted) return undefined;
    return enquiry;
  }

  createEnquiry(data: Omit<CustomerEnquiry, 'id' | 'createdAt' | 'updatedAt' | 'isDeleted'> & { consentTimestamp?: string }): CustomerEnquiry {
    const id = randomUUID();
    const now = new Date().toISOString();
    const enquiry: CustomerEnquiry = {
      ...data,
      id,
      consentTimestamp: data.consentTimestamp || now,
      isDeleted: false,
      createdAt: now,
      updatedAt: now,
    };
    this.enquiries.set(id, enquiry);
    return enquiry;
  }

  updateEnquiry(id: string, updates: Partial<CustomerEnquiry>): CustomerEnquiry | undefined {
    const existing = this.enquiries.get(id);
    if (!existing || existing.isDeleted) return undefined;
    const updated: CustomerEnquiry = {
      ...existing,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.enquiries.set(id, updated);
    return updated;
  }

  deleteEnquiry(id: string): boolean {
    const existing = this.enquiries.get(id);
    if (!existing) return false;
    existing.isDeleted = true;
    existing.updatedAt = new Date().toISOString();
    return true;
  }

  softDeleteEnquiry(id: string): boolean {
    return this.deleteEnquiry(id);
  }

  // ===========================================================================
  // 3. PARTNERS & COMMISSIONS
  // ===========================================================================
  getPartners(status?: string): Partner[] {
    const list = Array.from(this.partners.values());
    if (!status) return list;
    return list.filter((p) => p.agreementStatus === status);
  }

  getPartner(id: string): Partner | undefined {
    return this.partners.get(id);
  }

  createPartner(data: Omit<Partner, 'id' | 'createdAt' | 'updatedAt' | 'totalReferralsCount'>): Partner {
    const id = randomUUID();
    const now = new Date().toISOString();
    const partner: Partner = {
      ...data,
      id,
      totalReferralsCount: 0,
      createdAt: now,
      updatedAt: now,
    };
    this.partners.set(id, partner);
    return partner;
  }

  updatePartner(id: string, updates: Partial<Partner>): Partner | undefined {
    const existing = this.partners.get(id);
    if (!existing) return undefined;
    const updated: Partner = {
      ...existing,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.partners.set(id, updated);
    return updated;
  }

  deletePartner(id: string): boolean {
    return this.partners.delete(id);
  }

  getCommissions(status?: string, partnerId?: string): CommissionRecord[] {
    let list = Array.from(this.commissions.values());
    if (status) {
      list = list.filter((c) => c.status === status);
    }
    if (partnerId) {
      list = list.filter((c) => c.partnerId === partnerId);
    }
    return list;
  }

  getCommission(id: string): CommissionRecord | undefined {
    return this.commissions.get(id);
  }

  createCommission(
    data: Omit<CommissionRecord, 'id' | 'createdAt' | 'updatedAt' | 'calculatedCommissionZar'> & {
      calculatedCommissionZar?: number;
    }
  ): CommissionRecord {
    const id = randomUUID();
    const now = new Date().toISOString();
    const calculated =
      data.calculatedCommissionZar !== undefined
        ? data.calculatedCommissionZar
        : Number(((data.dealGrossAmountZar * data.agreedCommissionRatePct) / 100).toFixed(2));

    const comm: CommissionRecord = {
      ...data,
      id,
      calculatedCommissionZar: calculated,
      createdAt: now,
      updatedAt: now,
    };
    this.commissions.set(id, comm);
    return comm;
  }

  updateCommission(id: string, updates: Partial<CommissionRecord>): CommissionRecord | undefined {
    const existing = this.commissions.get(id);
    if (!existing) return undefined;
    const updated: CommissionRecord = {
      ...existing,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.commissions.set(id, updated);
    return updated;
  }

  deleteCommission(id: string): boolean {
    return this.commissions.delete(id);
  }

  getCommercialSummary(): Record<string, unknown> {
    const list = Array.from(this.commissions.values());
    const totalCommissionsEarnedZar = list.reduce((sum, c) => sum + c.calculatedCommissionZar, 0);
    const approvedAndPayableZar = list
      .filter((c) => c.status === 'APPROVED' || c.status === 'PAYABLE')
      .reduce((sum, c) => sum + c.calculatedCommissionZar, 0);
    const paidCommissionsZar = list
      .filter((c) => c.status === 'PAID')
      .reduce((sum, c) => sum + c.calculatedCommissionZar, 0);
    const activePartnersCount = Array.from(this.partners.values()).filter(
      (p) => p.agreementStatus === 'APPROVED'
    ).length;

    return {
      totalCommissionsEarnedZar: Number(totalCommissionsEarnedZar.toFixed(2)),
      approvedAndPayableZar: Number(approvedAndPayableZar.toFixed(2)),
      paidCommissionsZar: Number(paidCommissionsZar.toFixed(2)),
      activePartnersCount,
      totalCommissionRecords: list.length,
    };
  }

  // ===========================================================================
  // 4. WORLDWIDE CUSTOMER ORDERS & PURCHASES
  // ===========================================================================
  createOrder(orderData: Omit<CustomerOrder, 'id' | 'createdAt' | 'updatedAt'>): CustomerOrder {
    const id = `SU-ORD-2026-${Math.floor(100000 + Math.random() * 900000)}`;
    const now = new Date().toISOString();
    const order: CustomerOrder = {
      ...orderData,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.orders.set(order.id, order);
    return order;
  }

  getOrders(email?: string): CustomerOrder[] {
    const all = Array.from(this.orders.values()).sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );
    if (!email) return all;
    return all.filter((o) => o.email.toLowerCase() === email.toLowerCase());
  }

  getOrder(id: string): CustomerOrder | undefined {
    return this.orders.get(id);
  }

  updateOrderStatus(id: string, status: OrderPaymentStatus): CustomerOrder | undefined {
    const existing = this.orders.get(id);
    if (!existing) return undefined;
    const updated: CustomerOrder = {
      ...existing,
      paymentStatus: status,
      updatedAt: new Date().toISOString(),
    };
    this.orders.set(id, updated);
    return updated;
  }

  // ===========================================================================
  // 5. AUDIT LOGS
  // ===========================================================================
  recordAudit(entry: Omit<AuditLog, 'id' | 'createdAt'>): AuditLog {
    const log: AuditLog = {
      ...entry,
      id: randomUUID(),
      createdAt: new Date().toISOString(),
    };
    this.auditLogs.unshift(log);
    if (this.auditLogs.length > 500) {
      this.auditLogs.pop();
    }
    return log;
  }

  getAuditLogs(limit = 100): AuditLog[] {
    return this.auditLogs.slice(0, limit);
  }

  // ===========================================================================
  // 6. SWITCH CARE UNIVERSAL / SWITCH CARE BPO
  // ===========================================================================
  createBpoClient(data: Omit<BpoClient, 'id' | 'createdAt' | 'updatedAt'>): BpoClient {
    const id = randomUUID();
    const now = new Date().toISOString();
    const client: BpoClient = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.bpoClients.set(id, client);
    return client;
  }

  getBpoClients(tenantId?: string): BpoClient[] {
    const list = Array.from(this.bpoClients.values());
    if (!tenantId) return list;
    return list.filter((c) => c.tenantId === tenantId);
  }

  getBpoClient(id: string): BpoClient | undefined {
    return this.bpoClients.get(id);
  }

  updateBpoClient(id: string, updates: Partial<BpoClient>): BpoClient | undefined {
    const existing = this.bpoClients.get(id);
    if (!existing) return undefined;
    const updated: BpoClient = {
      ...existing,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.bpoClients.set(id, updated);
    return updated;
  }

  getBpoPackages(): BpoServicePackage[] {
    return Array.from(this.bpoPackages.values());
  }

  createBpoPackage(data: Omit<BpoServicePackage, 'id' | 'createdAt' | 'updatedAt'>): BpoServicePackage {
    const id = randomUUID();
    const now = new Date().toISOString();
    const pkg: BpoServicePackage = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.bpoPackages.set(id, pkg);
    return pkg;
  }

  createBpoContract(data: Omit<BpoContract, 'id' | 'createdAt' | 'updatedAt'>): BpoContract {
    const id = randomUUID();
    const now = new Date().toISOString();
    const contract: BpoContract = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.bpoContracts.set(id, contract);
    return contract;
  }

  getBpoContracts(clientId?: string): BpoContract[] {
    const list = Array.from(this.bpoContracts.values());
    if (!clientId) return list;
    return list.filter((c) => c.clientId === clientId);
  }

  getBpoContract(id: string): BpoContract | undefined {
    return this.bpoContracts.get(id);
  }

  approveBpoContract(id: string, approvedBy: string, notes?: string): BpoContract | undefined {
    const contract = this.bpoContracts.get(id);
    if (!contract) return undefined;
    contract.status = 'APPROVED';
    contract.approvedBy = approvedBy;
    contract.approvedAt = new Date().toISOString();
    contract.approvalNotes = notes || 'Contract verified and approved by authorized manager';
    contract.updatedAt = new Date().toISOString();
    return contract;
  }

  createBpoAgent(data: Omit<BpoAgent, 'id' | 'createdAt' | 'updatedAt'>): BpoAgent {
    const id = randomUUID();
    const now = new Date().toISOString();
    const agent: BpoAgent = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.bpoAgents.set(id, agent);
    return agent;
  }

  getBpoAgents(clientId?: string): BpoAgent[] {
    const list = Array.from(this.bpoAgents.values());
    if (!clientId) return list;
    return list.filter((a) => a.assignedClientId === clientId);
  }

  createBpoTicket(data: Omit<BpoTicketAssignment, 'id' | 'createdAt' | 'updatedAt'>): BpoTicketAssignment {
    const id = randomUUID();
    const now = new Date().toISOString();
    const ticket: BpoTicketAssignment = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.bpoTickets.set(id, ticket);
    return ticket;
  }

  getBpoTickets(clientId?: string): BpoTicketAssignment[] {
    const list = Array.from(this.bpoTickets.values()).sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );
    if (!clientId) return list;
    return list.filter((t) => t.clientId === clientId);
  }

  getBpoTicket(id: string): BpoTicketAssignment | undefined {
    return this.bpoTickets.get(id);
  }

  updateBpoTicket(id: string, updates: Partial<BpoTicketAssignment>): BpoTicketAssignment | undefined {
    const ticket = this.bpoTickets.get(id);
    if (!ticket) return undefined;
    const updated: BpoTicketAssignment = {
      ...ticket,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.bpoTickets.set(id, updated);
    return updated;
  }

  createBpoQualityReview(review: Omit<BpoQualityReview, 'id' | 'createdAt'>): BpoQualityReview {
    const id = randomUUID();
    const now = new Date().toISOString();
    const record: BpoQualityReview = {
      ...review,
      id,
      createdAt: now,
    };
    this.bpoQualityReviews.push(record);
    return record;
  }

  getBpoQualityReviews(ticketId?: string): BpoQualityReview[] {
    if (!ticketId) return this.bpoQualityReviews;
    return this.bpoQualityReviews.filter((r) => r.ticketId === ticketId);
  }

  getBpoAdaptersStatus(): BpoAdapterStatus[] {
    const now = new Date().toISOString();
    return [
      {
        channel: 'ZERO_DATA_USSD',
        providerName: 'Switch Universal Telco Aggregator (*120*789#)',
        status: 'CONNECTED',
        endpoint: 'https://ussd.switchuniversal.global/gateway',
        configurationRequirement: 'Production Gateway active with national MNO reverse-billing SLA',
        lastHealthCheck: now,
      },
      {
        channel: 'EMAIL',
        providerName: 'SwitchCare Direct SMTP / IMAP',
        status: 'CONNECTED',
        endpoint: 'smtp.switchcare.co.za:587',
        configurationRequirement: 'DKIM, SPF & DMARC 100% pass on AS329000 mail relays',
        lastHealthCheck: now,
      },
      {
        channel: 'WHATSAPP',
        providerName: 'Meta Business Cloud API / Infobip Adapter',
        status: 'SANDBOX_READY',
        endpoint: 'https://graph.facebook.com/v21.0/switch-care-bpo',
        configurationRequirement: 'WHATSAPP_BUSINESS_API_TOKEN environment variable configured in sandbox mode',
        lastHealthCheck: now,
      },
      {
        channel: 'TELEPHONY',
        providerName: 'Twilio / Telkom Hosted SIP Trunk',
        status: 'BLOCKED_CREDENTIALS_REQUIRED',
        endpoint: 'sip:trunk.switchcare.co.za:5060',
        configurationRequirement: 'Requires LIVE_SIP_TRUNK_URI and SIP_AUTH_PASSWORD in production secrets',
        lastHealthCheck: now,
      },
    ];
  }

  // ===========================================================================
  // 7. SWITCHGPT ENTERPRISE AI GATEWAY & USAGE ACCOUNTING
  // ===========================================================================
  getAiPlan(tenantId: string, customerId: string): AiCustomerPlan | undefined {
    return this.aiPlans.get(`${tenantId}:${customerId}`);
  }

  assignAiPlan(plan: Omit<AiCustomerPlan, 'id' | 'createdAt' | 'updatedAt' | 'tokensConsumedThisPeriod' | 'requestsCountToday'>): AiCustomerPlan {
    const id = randomUUID();
    const now = new Date().toISOString();
    const fullPlan: AiCustomerPlan = {
      ...plan,
      id,
      tokensConsumedThisPeriod: 0,
      requestsCountToday: 0,
      createdAt: now,
      updatedAt: now,
    };
    this.aiPlans.set(`${plan.tenantId}:${plan.customerId}`, fullPlan);
    return fullPlan;
  }

  getAiCustomerPlans(): AiCustomerPlan[] {
    return Array.from(this.aiPlans.values());
  }

  reserveAiQuota(tenantId: string, customerId: string, estimatedTokens = 1000): { allowed: boolean; reason?: string; plan?: AiCustomerPlan } {
    let plan = this.aiPlans.get(`${tenantId}:${customerId}`);
    if (!plan) {
      // Default to community free plan if not explicitly configured
      plan = this.assignAiPlan({
        tenantId,
        customerId,
        customerName: customerId,
        planTier: 'COMMUNITY_FREE',
        monthlyAllowanceTokens: 500000,
        dailyRequestLimit: 100,
        monthlyRateZar: 0.0,
        periodStartDate: new Date().toISOString().slice(0, 10),
        periodEndDate: new Date(Date.now() + 30 * 86400000).toISOString().slice(0, 10),
        isActive: true,
      });
    }

    if (!plan.isActive) {
      return { allowed: false, reason: 'AI Plan is suspended or expired for this tenant/customer' };
    }

    if (plan.requestsCountToday >= plan.dailyRequestLimit) {
      return { allowed: false, reason: `Daily request quota of ${plan.dailyRequestLimit} reached for today. Resets at midnight UTC.` };
    }

    if (plan.tokensConsumedThisPeriod + estimatedTokens > plan.monthlyAllowanceTokens) {
      return { allowed: false, reason: `Monthly allowance of ${plan.monthlyAllowanceTokens.toLocaleString()} tokens exceeded. Please upgrade plan.` };
    }

    return { allowed: true, plan };
  }

  recordAiUsage(eventData: Omit<AiUsageEvent, 'id' | 'createdAt'>): AiUsageEvent {
    const id = randomUUID();
    const now = new Date().toISOString();
    const event: AiUsageEvent = {
      ...eventData,
      id,
      createdAt: now,
    };
    this.aiUsageEvents.unshift(event);

    // Update customer plan consumption atomically
    const planKey = `${event.tenantId}:${event.customerId}`;
    const plan = this.aiPlans.get(planKey);
    if (plan) {
      plan.tokensConsumedThisPeriod += event.totalTokens;
      plan.requestsCountToday += 1;
      plan.updatedAt = now;
    }

    return event;
  }

  getAiUsageEvents(customerId?: string): AiUsageEvent[] {
    if (!customerId) return this.aiUsageEvents;
    return this.aiUsageEvents.filter((e) => e.customerId === customerId);
  }

  getAiProviderConfigs(): AiProviderConfig[] {
    return Array.from(this.aiProviderConfigs.values());
  }

  updateAiProviderConfig(providerName: string, updates: Partial<AiProviderConfig>): AiProviderConfig | undefined {
    const existing = this.aiProviderConfigs.get(providerName);
    if (!existing) return undefined;
    const updated: AiProviderConfig = {
      ...existing,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.aiProviderConfigs.set(providerName, updated);
    return updated;
  }

  createAiBillingPeriod(data: Omit<AiBillingPeriod, 'id' | 'createdAt'>): AiBillingPeriod {
    const period: AiBillingPeriod = {
      id: randomUUID(),
      ...data,
      createdAt: new Date().toISOString(),
    };
    this.aiBillingPeriods.set(period.id, period);
    return period;
  }

  getAiBillingPeriods(customerId?: string): AiBillingPeriod[] {
    let list = Array.from(this.aiBillingPeriods.values());
    if (customerId) {
      list = list.filter((p) => p.customerId === customerId);
    }
    return list;
  }

  // ===========================================================================

  // 8. SHARED GROUP CRM (ACCOUNTS, OPPORTUNITIES, CONTACTS)
  // ===========================================================================
  createCrmAccount(data: Omit<CrmAccount, 'id' | 'createdAt' | 'updatedAt'>): CrmAccount {
    const id = randomUUID();
    const now = new Date().toISOString();
    const account: CrmAccount = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.crmAccounts.set(id, account);
    return account;
  }

  getCrmAccounts(subsidiaryCode?: GroupSubsidiaryCode): CrmAccount[] {
    const list = Array.from(this.crmAccounts.values());
    if (!subsidiaryCode) return list;
    return list.filter((a) => a.subsidiaryCode === subsidiaryCode);
  }

  createCrmOpportunity(data: Omit<CrmOpportunity, 'id' | 'createdAt' | 'updatedAt' | 'weightedValueZar'>): CrmOpportunity {
    const id = randomUUID();
    const now = new Date().toISOString();
    const weighted = Number(((data.estimatedDealValueZar * data.probabilityPct) / 100).toFixed(2));
    const opp: CrmOpportunity = {
      ...data,
      id,
      weightedValueZar: weighted,
      createdAt: now,
      updatedAt: now,
    };
    this.crmOpportunities.set(id, opp);
    return opp;
  }

  getCrmOpportunities(subsidiaryCode?: GroupSubsidiaryCode): CrmOpportunity[] {
    const list = Array.from(this.crmOpportunities.values());
    if (!subsidiaryCode) return list;
    return list.filter((o) => o.subsidiaryCode === subsidiaryCode);
  }

  createCrmContact(data: Omit<CrmContact, 'id' | 'createdAt' | 'updatedAt' | 'consentTimestamp'>): CrmContact {
    const id = randomUUID();
    const now = new Date().toISOString();
    const contact: CrmContact = {
      ...data,
      id,
      consentTimestamp: now,
      createdAt: now,
      updatedAt: now,
    };
    this.crmContacts.set(id, contact);
    return contact;
  }

  getCrmContacts(accountId?: string): CrmContact[] {
    const list = Array.from(this.crmContacts.values());
    if (!accountId) return list;
    return list.filter((c) => c.accountId === accountId);
  }

  recordLeadConversion(data: Omit<LeadConversionEvent, 'id' | 'createdAt'>): LeadConversionEvent {
    const id = randomUUID();
    const record: LeadConversionEvent = {
      ...data,
      id,
      createdAt: new Date().toISOString(),
    };
    this.leadConversions.unshift(record);
    return record;
  }

  getLeadConversions(): LeadConversionEvent[] {
    return this.leadConversions;
  }

  // ===========================================================================
  // 9. SWITCHLIST UNIVERSAL (MARKETPLACE & MERCHANTS)
  // ===========================================================================
  createMerchant(data: Omit<MerchantAccount, 'id' | 'createdAt' | 'updatedAt'>): MerchantAccount {
    const id = randomUUID();
    const now = new Date().toISOString();
    const merchant: MerchantAccount = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.merchantAccounts.set(id, merchant);
    return merchant;
  }

  getMerchants(): MerchantAccount[] {
    return Array.from(this.merchantAccounts.values());
  }

  getMerchant(id: string): MerchantAccount | undefined {
    return this.merchantAccounts.get(id);
  }

  updateMerchant(id: string, updates: Partial<MerchantAccount>): MerchantAccount | undefined {
    const merchant = this.merchantAccounts.get(id);
    if (!merchant) return undefined;
    const updated: MerchantAccount = {
      ...merchant,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.merchantAccounts.set(id, updated);
    return updated;
  }

  createOrderIntent(data: Omit<MarketplaceOrderIntent, 'id' | 'createdAt' | 'updatedAt'>): MarketplaceOrderIntent {
    const id = randomUUID();
    const now = new Date().toISOString();
    const intent: MarketplaceOrderIntent = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.orderIntents.set(id, intent);
    return intent;
  }

  getOrderIntents(merchantId?: string): MarketplaceOrderIntent[] {
    const list = Array.from(this.orderIntents.values()).sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );
    if (!merchantId) return list;
    return list.filter((i) => i.merchantId === merchantId);
  }

  getOrderIntent(id: string): MarketplaceOrderIntent | undefined {
    return this.orderIntents.get(id);
  }

  updateOrderIntent(id: string, updates: Partial<MarketplaceOrderIntent>): MarketplaceOrderIntent | undefined {
    const intent = this.orderIntents.get(id);
    if (!intent) return undefined;
    const updated: MarketplaceOrderIntent = {
      ...intent,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.orderIntents.set(id, updated);
    return updated;
  }

  recordPaymentAttempt(data: Omit<PaymentAttemptRecord, 'id' | 'createdAt'>): PaymentAttemptRecord {
    const id = randomUUID();
    const record: PaymentAttemptRecord = {
      ...data,
      id,
      createdAt: new Date().toISOString(),
    };
    this.paymentAttempts.set(record.transactionReference, record);
    return record;
  }

  getPaymentAttempt(transactionReference: string): PaymentAttemptRecord | undefined {
    return this.paymentAttempts.get(transactionReference);
  }

  // ===========================================================================
  // 10. SWITCHWEALTH & SWITCHVOYAGE/INSURE (CONSENT-BASED REFERRALS)
  // ===========================================================================
  recordPartnerReferral(data: Omit<PartnerReferralEvent, 'id' | 'createdAt' | 'consentTimestamp'>): PartnerReferralEvent {
    const id = randomUUID();
    const now = new Date().toISOString();
    const event: PartnerReferralEvent = {
      ...data,
      id,
      consentTimestamp: now,
      createdAt: now,
    };
    this.referralEvents.unshift(event);
    return event;
  }

  getPartnerReferrals(subsidiaryCode?: GroupSubsidiaryCode): PartnerReferralEvent[] {
    if (!subsidiaryCode) return this.referralEvents;
    return this.referralEvents.filter((r) => r.subsidiaryCode === subsidiaryCode);
  }

  createReconciliationBatch(data: Omit<CommissionReconciliationBatch, 'id' | 'createdAt'>): CommissionReconciliationBatch {
    const id = randomUUID();
    const now = new Date().toISOString();
    const batch: CommissionReconciliationBatch = {
      ...data,
      id,
      createdAt: now,
    };
    this.reconciliationBatches.set(id, batch);
    return batch;
  }

  getReconciliationBatches(): CommissionReconciliationBatch[] {
    return Array.from(this.reconciliationBatches.values());
  }

  // ===========================================================================
  // 11. SUBSIDIARY FINANCIAL SUMMARIES
  // ===========================================================================
  getSubsidiaryFinancialSummaries(subsidiaryCode?: GroupSubsidiaryCode): SubsidiaryFinancialSummary[] {
    if (!subsidiaryCode) return this.financialSummaries;
    return this.financialSummaries.filter((f) => f.subsidiaryCode === subsidiaryCode);
  }

  recordFinancialSummary(summary: Omit<SubsidiaryFinancialSummary, 'id' | 'reportedAt'>): SubsidiaryFinancialSummary {
    const id = randomUUID();
    const record: SubsidiaryFinancialSummary = {
      ...summary,
      id,
      reportedAt: new Date().toISOString(),
    };
    this.financialSummaries.push(record);
    return record;
  }

  // ===========================================================================
  // 12. SWITCH RESEARCH UNIVERSAL
  // ===========================================================================
  createResearchProject(project: Omit<ResearchProject, 'id' | 'createdAt' | 'updatedAt'>): ResearchProject {
    const id = randomUUID();
    const now = new Date().toISOString();
    const record: ResearchProject = {
      ...project,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.researchProjects.set(record.projectCode, record);
    return record;
  }

  getResearchProjects(): ResearchProject[] {
    return Array.from(this.researchProjects.values());
  }

  createResearchDeliverable(data: Omit<ResearchDeliverable, 'id' | 'createdAt' | 'updatedAt'>): ResearchDeliverable {
    const id = randomUUID();
    const now = new Date().toISOString();
    const deliverable: ResearchDeliverable = {
      ...data,
      id,
      createdAt: now,
      updatedAt: now,
    };
    this.researchDeliverables.unshift(deliverable);
    return deliverable;
  }

  getResearchDeliverables(projectCode?: string): ResearchDeliverable[] {
    if (!projectCode) return this.researchDeliverables;
    return this.researchDeliverables.filter((d) => d.projectCode === projectCode);
  }

  // ===========================================================================
  // 13. CONSOLIDATED GROUP OVERVIEW
  // ===========================================================================
  getGroupOverview(): Record<string, unknown> {
    const totalRevenueActualZar = this.financialSummaries
      .filter((f) => f.metricType === 'ACTUAL')
      .reduce((sum, f) => sum + f.grossRevenueZar, 0);

    const totalRevenueEstimateZar = this.financialSummaries
      .filter((f) => f.metricType === 'ESTIMATE')
      .reduce((sum, f) => sum + f.grossRevenueZar, 0);

    const totalOpportunitiesZar = Array.from(this.crmOpportunities.values()).reduce(
      (sum, o) => sum + o.estimatedDealValueZar,
      0
    );

    const weightedPipelineZar = Array.from(this.crmOpportunities.values()).reduce(
      (sum, o) => sum + o.weightedValueZar,
      0
    );

    return {
      groupName: 'Switch Universal Group',
      corporateEntity: 'Switch Universal Connect Integrated (Pty) Ltd',
      governanceRegion: 'af-south-1 (South Africa) & Worldwide Rover Footprint',
      activeOperatingCompanies: 7,
      researchDivision: 'Switch Research Universal',
      commercialMetrics: {
        totalRevenueActualZar: Number(totalRevenueActualZar.toFixed(2)),
        totalRevenueEstimateZar: Number(totalRevenueEstimateZar.toFixed(2)),
        currency: 'ZAR',
        crmTotalPipelineZar: Number(totalOpportunitiesZar.toFixed(2)),
        crmWeightedPipelineZar: Number(weightedPipelineZar.toFixed(2)),
      },
      subsidiaries: [
        {
          code: 'SWITCH_CORE',
          name: 'Switch Universal Core',
          status: 'OPERATIONAL',
          primaryOffering: 'Autonomous AS329000 Connectivity, 10G Fibre & eSIM Roaming',
          activeProvidersCount: this.providers.size,
          activeOffersCount: this.offers.size,
        },
        {
          code: 'SWITCH_CARE_BPO',
          name: 'Switch Care Universal / BPO',
          status: 'OPERATIONAL',
          primaryOffering: 'Business Client Acquisition, SLA Support & Agent Operations',
          activeClientsCount: this.bpoClients.size,
          activeContractsCount: this.bpoContracts.size,
          activeTicketsCount: this.bpoTickets.size,
        },
        {
          code: 'SWITCH_GPT',
          name: 'SwitchGPT Enterprise AI',
          status: 'OPERATIONAL',
          primaryOffering: 'Tenant Quota Enforced AI Gateway & Multi-Model Inference',
          activePlansCount: this.aiPlans.size,
          usageEventsLogged: this.aiUsageEvents.length,
        },
        {
          code: 'SWITCH_LIST',
          name: 'SwitchList Universal',
          status: 'OPERATIONAL',
          primaryOffering: 'Hardware, SFP+ Optics & Micro-Solar Marketplace (Non-Custodial)',
          merchantsCount: this.merchantAccounts.size,
          orderIntentsCount: this.orderIntents.size,
        },
        {
          code: 'SWITCH_WEALTH',
          name: 'SwitchWealth Universal',
          status: 'OPERATIONAL',
          primaryOffering: 'Authorized Financial Partner Directory & Consent Referrals (Non-Deposit)',
          referralEventsCount: this.referralEvents.filter((r) => r.subsidiaryCode === 'SWITCH_WEALTH').length,
        },
        {
          code: 'SWITCH_VOYAGE_INSURE',
          name: 'SwitchVoyage & Insure Universal',
          status: 'OPERATIONAL',
          primaryOffering: 'Worldwide Travel Roaming & Authorized Insurance Partner Referrals',
          referralEventsCount: this.referralEvents.filter((r) => r.subsidiaryCode === 'SWITCH_VOYAGE_INSURE').length,
        },
        {
          code: 'SWITCH_RESEARCH',
          name: 'Switch Research Universal',
          status: 'OPERATIONAL',
          primaryOffering: 'LiFi, Quantum Networking & Prototype Specifications',
          activeProjectsCount: this.researchProjects.size,
          deliverablesCount: this.researchDeliverables.length,
        },
        {
          code: 'AETHER_NET_SUPER',
          name: 'AETHER-NeT SUPER (v6)',
          status: 'ARCHITECTURE_SPEC',
          primaryOffering: 'Global VNO (SUPER-OS), Quad-Play Plans, 7-Continent Utility Hub & 15 AI Specialists',
          popsCount: AETHER_NET_POPS.length,
          plansCount: AETHER_NET_PLANS.length,
          aiSpecialistsCount: AETHER_NET_AI_SPECIALISTS.length,
          utilityProvidersCount: AETHER_NET_UTILITY_PROVIDERS.length,
          referralsCount: this.aetherReferrals.size,
        },
        {
          code: 'ILLUMINATED_CONNECT',
          name: 'Illuminated-Connect (v6.0)',
          status: 'OPERATIONAL',
          primaryOffering: 'Zero-R0 Paid AI-First BPO, Wholesale Call Centre Core, Omni-Medium Connectivity, 17 SKUs, 60 AI Specialists & 10-Jurisdiction Compliance Engine',
          skuCount: 17,
          aiSpecialistsCount: 60,
          policyJurisdictionsCount: 10,
          escrowGate: 'HTTP_402_ESCROW_HOLD',
        },
      ],
      systemHealth: 'HEALTHY',
    };
  }

  // ===========================================================================
  // 14. v1.1.0 AUTHENTICATION, MFA & SESSIONS
  // ===========================================================================

  createAuthUser(data: Omit<AuthUser, 'id' | 'createdAt' | 'updatedAt' | 'failedLoginAttempts'>): AuthUser {
    const user: AuthUser = {
      id: randomUUID(),
      ...data,
      failedLoginAttempts: 0,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };
    this.authUsers.set(user.id, user);
    return user;
  }

  getAuthUserByEmail(email: string): AuthUser | undefined {
    const normalized = email.toLowerCase().trim();
    return Array.from(this.authUsers.values()).find((u) => u.email.toLowerCase() === normalized);
  }

  getAuthUserById(id: string): AuthUser | undefined {
    return this.authUsers.get(id);
  }

  updateAuthUser(id: string, updates: Partial<AuthUser>): AuthUser | undefined {
    const user = this.authUsers.get(id);
    if (!user) return undefined;
    const updated: AuthUser = {
      ...user,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.authUsers.set(id, updated);
    return updated;
  }

  listAuthUsers(): AuthUser[] {
    return Array.from(this.authUsers.values());
  }

  createSession(userId: string, token: string, ipAddress?: string, userAgent?: string): AuthSession {
    const tokenHash = createHash('sha256').update(token).digest('hex');
    const session: AuthSession = {
      id: randomUUID(),
      userId,
      token,
      tokenHash,
      expiresAt: new Date(Date.now() + 7 * 86400000).toISOString(),
      ipAddress,
      userAgent,
      isRevoked: false,
      createdAt: new Date().toISOString(),
    };
    this.authSessions.set(tokenHash, session);
    return session;
  }

  getSessionByTokenHash(tokenHash: string): AuthSession | undefined {
    const session = this.authSessions.get(tokenHash);
    if (!session || session.isRevoked) return undefined;
    if (new Date(session.expiresAt).getTime() < Date.now()) {
      return undefined;
    }
    return session;
  }

  revokeSession(tokenHash: string): boolean {
    const session = this.authSessions.get(tokenHash);
    if (!session) return false;
    session.isRevoked = true;
    return true;
  }

  createPasswordReset(userId: string, resetToken: string): AuthPasswordReset {
    const resetTokenHash = createHash('sha256').update(resetToken).digest('hex');
    const reset: AuthPasswordReset = {
      id: randomUUID(),
      userId,
      resetTokenHash,
      expiresAt: new Date(Date.now() + 3600000).toISOString(), // 1 hour
      isUsed: false,
      createdAt: new Date().toISOString(),
    };
    this.authPasswordResets.set(resetTokenHash, reset);
    return reset;
  }

  getPasswordResetByTokenHash(resetTokenHash: string): AuthPasswordReset | undefined {
    const reset = this.authPasswordResets.get(resetTokenHash);
    if (!reset || reset.isUsed) return undefined;
    if (new Date(reset.expiresAt).getTime() < Date.now()) return undefined;
    return reset;
  }

  markPasswordResetUsed(resetTokenHash: string): void {
    const reset = this.authPasswordResets.get(resetTokenHash);
    if (reset) {
      reset.isUsed = true;
    }
  }

  // Customer Profiles
  createCustomerProfile(profile: Omit<CustomerProfile, 'id' | 'createdAt' | 'updatedAt'>): CustomerProfile {
    const created: CustomerProfile = {
      id: randomUUID(),
      ...profile,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };
    this.customerProfiles.set(created.userId, created);
    return created;
  }

  getCustomerProfile(userId: string): CustomerProfile | undefined {
    return this.customerProfiles.get(userId);
  }

  updateCustomerProfile(userId: string, updates: Partial<CustomerProfile>): CustomerProfile | undefined {
    let profile = this.customerProfiles.get(userId);
    if (!profile) {
      profile = {
        id: randomUUID(),
        userId,
        tenantId: 'default',
        country: 'South Africa',
        countryCode: 'ZA',
        communicationPreferences: { email: true, sms: false, whatsapp: false },
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      };
    }
    const updated: CustomerProfile = {
      ...profile,
      ...updates,
      updatedAt: new Date().toISOString(),
    };
    this.customerProfiles.set(userId, updated);
    return updated;
  }

  // ===========================================================================
  // 15. v1.1.0 SWITCHGPT HEALTH CHECKS
  // ===========================================================================
  recordProviderHealthCheck(check: Omit<SwitchGptProviderHealthCheck, 'id' | 'checkedAt'>): SwitchGptProviderHealthCheck {
    const recorded: SwitchGptProviderHealthCheck = {
      id: randomUUID(),
      ...check,
      checkedAt: new Date().toISOString(),
    };
    this.providerHealthChecks.unshift(recorded);
    return recorded;
  }

  getProviderHealthChecks(providerName?: string): SwitchGptProviderHealthCheck[] {
    if (providerName) {
      return this.providerHealthChecks.filter((h) => h.providerName.toLowerCase() === providerName.toLowerCase());
    }
    return this.providerHealthChecks;
  }

  // ===========================================================================
  // 16. v1.1.0 BPO KNOWLEDGE BASE, CHAT & COACHING
  // ===========================================================================
  createBpoKnowledgeArticle(article: Omit<BpoKnowledgeBaseArticle, 'id' | 'createdAt' | 'updatedAt'>): BpoKnowledgeBaseArticle {
    const created: BpoKnowledgeBaseArticle = {
      id: randomUUID(),
      ...article,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };
    this.bpoKnowledgeBase.set(created.id, created);
    return created;
  }

  getBpoKnowledgeArticles(category?: string, search?: string): BpoKnowledgeBaseArticle[] {
    let list = Array.from(this.bpoKnowledgeBase.values());
    if (category) {
      list = list.filter((a) => a.category.toLowerCase() === category.toLowerCase());
    }
    if (search) {
      const q = search.toLowerCase();
      list = list.filter((a) => a.title.toLowerCase().includes(q) || a.content.toLowerCase().includes(q));
    }
    return list;
  }

  getBpoKnowledgeArticle(id: string): BpoKnowledgeBaseArticle | undefined {
    return this.bpoKnowledgeBase.get(id);
  }

  createBpoChatSession(data: Omit<BpoChatSession, 'id' | 'transcript' | 'createdAt'>): BpoChatSession {
    const session: BpoChatSession = {
      id: randomUUID(),
      ...data,
      transcript: [],
      createdAt: new Date().toISOString(),
    };
    this.bpoChatSessions.set(session.id, session);
    return session;
  }

  getBpoChatSession(id: string): BpoChatSession | undefined {
    return this.bpoChatSessions.get(id);
  }

  getBpoChatSessions(clientId?: string): BpoChatSession[] {
    let list = Array.from(this.bpoChatSessions.values());
    if (clientId) {
      list = list.filter((s) => s.clientId === clientId);
    }
    return list;
  }

  updateBpoChatSession(id: string, updates: Partial<BpoChatSession>): BpoChatSession | undefined {
    const session = this.bpoChatSessions.get(id);
    if (!session) return undefined;
    const updated: BpoChatSession = { ...session, ...updates };
    this.bpoChatSessions.set(id, updated);
    return updated;
  }

  createBpoCoachingRecord(data: Omit<BpoCoachingRecord, 'id' | 'createdAt'>): BpoCoachingRecord {
    const record: BpoCoachingRecord = {
      id: randomUUID(),
      ...data,
      createdAt: new Date().toISOString(),
    };
    this.bpoCoachingRecords.unshift(record);
    return record;
  }

  getBpoCoachingRecords(agentId?: string): BpoCoachingRecord[] {
    if (agentId) {
      return this.bpoCoachingRecords.filter((r) => r.agentId === agentId);
    }
    return this.bpoCoachingRecords;
  }

  // ===========================================================================
  // 17. v1.1.0 SWITCHLIST CATEGORIES & DISPUTES
  // ===========================================================================
  getCategories(): SwitchListCategory[] {
    return Array.from(this.switchListCategories.values()).filter((c) => c.isActive);
  }

  createCategory(data: Omit<SwitchListCategory, 'id'>): SwitchListCategory {
    const cat: SwitchListCategory = { id: randomUUID(), ...data };
    this.switchListCategories.set(cat.id, cat);
    return cat;
  }

  createDispute(data: Omit<SwitchListDispute, 'id' | 'createdAt'>): SwitchListDispute {
    const dispute: SwitchListDispute = {
      id: randomUUID(),
      ...data,
      createdAt: new Date().toISOString(),
    };
    this.switchListDisputes.set(dispute.id, dispute);
    return dispute;
  }

  getDisputes(orderIntentId?: string): SwitchListDispute[] {
    let list = Array.from(this.switchListDisputes.values());
    if (orderIntentId) {
      list = list.filter((d) => d.orderIntentId === orderIntentId);
    }
    return list;
  }

  updateDispute(id: string, updates: Partial<SwitchListDispute>): SwitchListDispute | undefined {
    const dispute = this.switchListDisputes.get(id);
    if (!dispute) return undefined;
    const updated: SwitchListDispute = {
      ...dispute,
      ...updates,
      resolvedAt: updates.status === 'RESOLVED_REFUNDED' || updates.status === 'DISMISSED' ? new Date().toISOString() : dispute.resolvedAt,
    };
    this.switchListDisputes.set(id, updated);
    return updated;
  }

  // ===========================================================================
  // 18. v1.1.0 WEALTH & VOYAGE SERVICE CATALOGUES
  // ===========================================================================
  getWealthCatalog(category?: string): WealthServiceCatalogItem[] {
    let list = Array.from(this.wealthCatalog.values()).filter((w) => w.isActive);
    if (category) {
      list = list.filter((w) => w.category.toLowerCase() === category.toLowerCase());
    }
    return list;
  }

  createWealthCatalogItem(item: Omit<WealthServiceCatalogItem, 'id' | 'createdAt'>): WealthServiceCatalogItem {
    const created: WealthServiceCatalogItem = {
      id: randomUUID(),
      ...item,
      createdAt: new Date().toISOString(),
    };
    this.wealthCatalog.set(created.id, created);
    return created;
  }

  getVoyageCatalog(category?: string): VoyageServiceCatalogItem[] {
    let list = Array.from(this.voyageCatalog.values()).filter((v) => v.isActive);
    if (category) {
      list = list.filter((v) => v.category.toLowerCase() === category.toLowerCase());
    }
    return list;
  }

  createVoyageCatalogItem(item: Omit<VoyageServiceCatalogItem, 'id' | 'createdAt'>): VoyageServiceCatalogItem {
    const created: VoyageServiceCatalogItem = {
      id: randomUUID(),
      ...item,
      createdAt: new Date().toISOString(),
    };
    this.voyageCatalog.set(created.id, created);
    return created;
  }

  // ===========================================================================
  // 19. v1.1.0 GROUP FINANCIAL OPERATIONS & VARIANCE REPORTS
  // ===========================================================================
  createReconciliationLedger(ledger: Omit<FinancialReconciliationLedger, 'id' | 'createdAt'>): FinancialReconciliationLedger {
    const created: FinancialReconciliationLedger = {
      id: randomUUID(),
      ...ledger,
      createdAt: new Date().toISOString(),
    };
    this.reconciliationLedgers.set(created.id, created);
    return created;
  }

  getReconciliationLedgers(subsidiaryCode?: GroupSubsidiaryCode): FinancialReconciliationLedger[] {
    let list = Array.from(this.reconciliationLedgers.values());
    if (subsidiaryCode) {
      list = list.filter((l) => l.subsidiaryCode === subsidiaryCode);
    }
    return list;
  }

  createVarianceReport(report: Omit<GroupFinancialVarianceReport, 'id' | 'createdAt'>): GroupFinancialVarianceReport {
    const created: GroupFinancialVarianceReport = {
      id: randomUUID(),
      ...report,
      createdAt: new Date().toISOString(),
    };
    this.varianceReports.unshift(created);
    return created;
  }

  getVarianceReports(subsidiaryCode?: GroupSubsidiaryCode): GroupFinancialVarianceReport[] {
    if (subsidiaryCode) {
      return this.varianceReports.filter((r) => r.subsidiaryCode === subsidiaryCode);
    }
    return this.varianceReports;
  }

  // ===========================================================================
  // 20. AETHER-NeT SUPER (v6) — GLOBAL VNO, UTILITY HUB, 15 AI SPECIALISTS & REFERRALS
  // ===========================================================================
  getAetherNetOverview(): Record<string, unknown> {
    return {
      productCode: 'AETHER_NET_SUPER',
      productName: 'AETHER-NeT SUPER',
      version: 'v6',
      parentGroup: 'Switch Universal Group',
      corporateEntity: 'Switch Universal Connect Integrated (Pty) Ltd',
      launchHub: 'uMhlanga / KwaZulu-Natal, South Africa (ZAR)',
      footprint: '195+ countries across 7 continents (ZAR / USD / GBP)',
      superOsStack: AETHER_NET_SUPER_OS_STACK,
      accessLayers: AETHER_NET_ACCESS_LAYERS,
      popsCount: AETHER_NET_POPS.length,
      plansCount: AETHER_NET_PLANS.length,
      utilityProvidersCount: AETHER_NET_UTILITY_PROVIDERS.length,
      aiSpecialistsCount: AETHER_NET_AI_SPECIALISTS.length,
      targetFailoverMs: 10,
      failoverMetricLabel: 'PROJECTION',
      utilityCustomerFeePct: 0,
      targetUtilityRebatePct: 2.5,
      utilityRebateMetricLabel: 'PROJECTION',
      activeUtilityOrdersCount: this.aetherUtilityOrders.size,
      activeBotSessionsCount: this.aetherBotSessions.length,
      activeReferralsCount: this.aetherReferrals.size,
      status: 'ARCHITECTURE_SPEC_AND_ADAPTER_READY',
    };
  }

  getAetherNetPops() {
    return AETHER_NET_POPS;
  }

  getAetherNetPlans() {
    return AETHER_NET_PLANS;
  }

  getAetherNetUtilityProviders(continent?: string) {
    if (!continent) return AETHER_NET_UTILITY_PROVIDERS;
    const q = continent.toLowerCase();
    return AETHER_NET_UTILITY_PROVIDERS.filter((p) => p.continent.toLowerCase() === q);
  }

  createAetherNetUtilityOrder(
    data: Omit<AetherNetUtilityOrder, 'id' | 'createdAt'>
  ): AetherNetUtilityOrder {
    const order: AetherNetUtilityOrder = {
      id: randomUUID(),
      ...data,
      createdAt: new Date().toISOString(),
    };
    this.aetherUtilityOrders.set(order.id, order);
    return order;
  }

  getAetherNetUtilityOrders(): AetherNetUtilityOrder[] {
    return Array.from(this.aetherUtilityOrders.values());
  }

  getAetherNetSpecialists(lineCode?: AetherNetLineCode) {
    if (!lineCode) return AETHER_NET_AI_SPECIALISTS;
    return AETHER_NET_AI_SPECIALISTS.filter((s) => s.lineCode === lineCode);
  }

  recordAetherNetBotSession(
    data: Omit<AetherNetBotSession, 'id' | 'createdAt'>
  ): AetherNetBotSession {
    const session: AetherNetBotSession = {
      id: randomUUID(),
      ...data,
      createdAt: new Date().toISOString(),
    };
    this.aetherBotSessions.unshift(session);
    return session;
  }

  getAetherNetBotSessions(): AetherNetBotSession[] {
    return this.aetherBotSessions.slice(0, 100);
  }

  recordAetherNetReferral(
    data: Omit<AetherNetReferralAttribution, 'id' | 'createdAt'>
  ): AetherNetReferralAttribution {
    const ref: AetherNetReferralAttribution = {
      id: randomUUID(),
      ...data,
      createdAt: new Date().toISOString(),
    };
    this.aetherReferrals.set(ref.id, ref);
    return ref;
  }

  getAetherNetReferrals(refCode?: string): AetherNetReferralAttribution[] {
    const list = Array.from(this.aetherReferrals.values());
    if (!refCode) return list;
    return list.filter((r) => r.refCode.toLowerCase() === refCode.toLowerCase());
  }

  cancelAetherNetReferralsByCustomer(customerIdentifier: string): number {
    let cleaned = 0;
    const norm = customerIdentifier.toLowerCase().trim();
    for (const ref of this.aetherReferrals.values()) {
      if (ref.customerIdentifier.toLowerCase() === norm && ref.status !== 'CANCELLED_CLEANUP') {
        ref.status = 'CANCELLED_CLEANUP';
        cleaned++;
      }
    }
    return cleaned;
  }

  getAetherNetAutomationAdapters() {
    return buildAetherNetAutomationAdapters();
  }

  getAetherNetRevenueStreams(category?: AetherNetRevenueCategory) {
    const streams = buildAetherNetRevenueStreams();
    if (!category) return streams;
    return streams.filter((s) => s.category === category);
  }

  runAetherNetRevenueSimulation(input: Partial<AetherNetSimulationInput>): AetherNetSimulationResult {
    const result = simulateAetherNetRevenue(input);
    this.aetherYieldSnapshots.unshift(result);
    if (this.aetherYieldSnapshots.length > 50) {
      this.aetherYieldSnapshots.pop();
    }
    return result;
  }

  getAetherNetYieldSnapshots(): AetherNetSimulationResult[] {
    return this.aetherYieldSnapshots;
  }

  getAetherNet12MonthForecast(input: Partial<AetherNetSimulationInput>) {
    return forecastAetherNet12Months(input);
  }

  getAetherNetReadinessReport() {
    return buildAetherNetReadinessReport(this.aetherPlaybooks);
  }

  exportAetherNetRevenueCsv(input: Partial<AetherNetSimulationInput>): string {
    return exportAetherNetStreamsCsv(input);
  }

  getAetherNetPnl(input: AetherNetPnlInput) {
    return computeAetherNetPnl(input, {
      verifiedUtilityIntents: this.aetherUtilityOrders.size,
      verifiedReferrals: this.aetherReferrals.size,
      verifiedBotSessions: this.aetherBotSessions.length,
    });
  }

  getAetherGlobalProspects(region?: GlobalProspectRegion, category?: GlobalProspectCategory) {
    return this.aetherGlobalProspects.filter((p) => {
      if (region && p.region !== region) return false;
      if (category && p.category !== category) return false;
      return true;
    });
  }

  addAetherGlobalProspect(data: {
    organization: string;
    country: string;
    region: GlobalProspectRegion;
    category: GlobalProspectCategory;
    officialWebsite: string;
    partnerPortalNote: string;
    revenueStreamFit: string;
  }): GlobalCorporateProspect {
    const rec: GlobalCorporateProspect = {
      id: `gp-${randomUUID().slice(0, 8)}`,
      organization: data.organization.trim(),
      country: data.country.trim(),
      region: data.region,
      category: data.category,
      officialWebsite: data.officialWebsite.trim(),
      partnerPortalNote: data.partnerPortalNote.trim(),
      revenueStreamFit: data.revenueStreamFit.trim(),
      sourceType: 'PUBLIC_CORPORATE_PORTAL',
      contactChannel: 'OFFICIAL_PORTAL_APPLICATION',
      consentStatus: 'PENDING_PORTAL_OR_OPT_IN',
      outreachStatus: 'OUTREACH_NOT_SENT',
      stage: 'RESEARCHED_UNCONTACTED',
      verifiedDate: new Date().toISOString().slice(0, 10),
    };
    this.aetherGlobalProspects.unshift(rec);
    return rec;
  }

  updateAetherGlobalProspectStage(
    id: string,
    stage: GlobalProspectStage
  ): GlobalCorporateProspect | undefined {
    const rec = this.aetherGlobalProspects.find((p) => p.id === id);
    if (!rec) return undefined;
    rec.stage = stage;
    rec.outreachStatus =
      stage === 'RESEARCHED_UNCONTACTED'
        ? 'OUTREACH_NOT_SENT'
        : stage === 'PORTAL_APPLICATION_SUBMITTED'
        ? 'APPLICATION_LOGGED'
        : 'OPTED_IN';
    return rec;
  }

  exportAetherGlobalProspectsCsv(): string {
    return exportProspectsCsv(this.aetherGlobalProspects);
  }

  getAetherNetPlaybooks(): AetherNetAutopilotPlaybook[] {
    return this.aetherPlaybooks;
  }

  toggleAetherNetPlaybook(id: string, isEnabled?: boolean): AetherNetAutopilotPlaybook | undefined {
    const pb = this.aetherPlaybooks.find((p) => p.id === id || p.playbookCode === id);
    if (!pb) return undefined;
    pb.isEnabled = typeof isEnabled === 'boolean' ? isEnabled : !pb.isEnabled;
    return pb;
  }

  evaluateAetherNetPlaybooks(telemetry: {
    freeTierUsageGb?: number;
    subscriptionCancelled?: boolean;
    daysSinceLastUtilityToken?: number;
    wanLinkFlaps7d?: number;
    partnerPaidSubs90d?: number;
    switchGptQuotaPct?: number;
    upcomingTripDays?: number;
    blockedTrackers7d?: number;
    monthlyEgressGb?: number;
  }) {
    const triggered: Array<{
      playbookCode: string;
      name: string;
      aiSpecialistCode: string;
      proposedAction: string;
      executionMode: 'DRY_RUN_ONLY';
      executionStatus: string;
    }> = [];

    for (const pb of this.aetherPlaybooks) {
      if (!pb.isEnabled) continue;
      let match = false;
      if (pb.playbookCode === 'FREE_TO_PAID_UPSELL' && (telemetry.freeTierUsageGb ?? 0) >= 40) match = true;
      if (pb.playbookCode === 'CHURN_WINBACK_30' && telemetry.subscriptionCancelled) match = true;
      if (pb.playbookCode === 'UTILITY_REPEAT_REMINDER' && (telemetry.daysSinceLastUtilityToken ?? 0) >= 25) match = true;
      if (pb.playbookCode === 'BGP_FAILOVER_ENTERPRISE_LEAD' && (telemetry.wanLinkFlaps7d ?? 0) >= 2) match = true;
      if (pb.playbookCode === 'PARTNER_TIER_ACCELERATOR' && (telemetry.partnerPaidSubs90d ?? 0) >= 10) match = true;
      if (pb.playbookCode === 'QUOTA_OVERAGE_UPGRADE' && (telemetry.switchGptQuotaPct ?? 0) >= 80) match = true;
      if (pb.playbookCode === 'TRAVEL_ESIM_ROAMING_NUDGE' && telemetry.upcomingTripDays !== undefined && telemetry.upcomingTripDays <= 3) match = true;
      if (pb.playbookCode === 'DNS_SHIELD_BUNDLE_UPSELL' && (telemetry.blockedTrackers7d ?? 0) >= 250) match = true;
      if (pb.playbookCode === 'EDGE_CDN_TENANT_OFFER' && (telemetry.monthlyEgressGb ?? 0) >= 800) match = true;

      if (match) {
        pb.dryRunCount += 1;
        triggered.push({
          playbookCode: pb.playbookCode,
          name: pb.name,
          aiSpecialistCode: pb.aiSpecialistCode,
          proposedAction: pb.automatedAction,
          executionMode: 'DRY_RUN_ONLY',
          executionStatus: pb.executionStatus,
        });
      }
    }
    return triggered;
  }
}

export const store = new InMemoryStore();

