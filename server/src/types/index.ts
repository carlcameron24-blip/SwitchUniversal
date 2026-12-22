/**
 * SWITCH UNIVERSAL GROUP — DATA MODELS & TYPES
 * Version 0.7.0 — Group Commercial Activation & Multi-Company Integration
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

// ============================================================================
// 0. SHARED TENANT & MULTI-COMPANY ENUMS
// ============================================================================
export type GroupSubsidiaryCode =
  | 'SWITCH_CORE'
  | 'SWITCH_CARE_BPO'
  | 'SWITCH_GPT'
  | 'SWITCH_LIST'
  | 'SWITCH_WEALTH'
  | 'SWITCH_VOYAGE_INSURE'
  | 'SWITCH_RESEARCH'
  | 'AETHER_NET_SUPER'
  | 'ILLUMINATED_CONNECT';

export type FinancialMetricType = 'ACTUAL' | 'ESTIMATE' | 'PROJECTION';

// ============================================================================
// 1. SWITCH UNIVERSAL CORE (PROVIDERS, OFFERS, CRM BASELINE, COMMISSIONS)
// ============================================================================
export type ProviderVerificationStatus =
  | 'UNVERIFIED'
  | 'IN_REVIEW'
  | 'VERIFIED'
  | 'REJECTED'
  | 'SUSPENDED';

export type OfferStatus = 'ACTIVE' | 'EXPIRED' | 'UPDATED' | 'SUSPENDED';

export type OfferVerificationBadge =
  | 'VERIFIED_OFFER'
  | 'PARTNER_OFFER'
  | 'ESTIMATE'
  | 'DEMO_DATA'
  | 'UNVERIFIED_LISTING';

export interface Provider {
  id: string;
  companyName: string;
  tradingName?: string;
  registrationNumber?: string;
  country: string;
  countryCode: string;
  serviceCategories: string;
  websiteUrl?: string;
  contactEmail: string;
  contactPhone?: string;
  coverageAreas: string;
  verificationStatus: ProviderVerificationStatus;
  verificationEvidence?: string;
  reviewHistoryNotes?: string;
  lastVerifiedAt?: string;
  verifiedBy?: string;
  isPartner: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ProviderOffer {
  id: string;
  providerId: string;
  providerName?: string;
  title: string;
  category: string;
  monthlyPriceZar: number;
  setupFeeZar: number;
  cancellationFeeZar: number;
  speedOrAllowance: string;
  unlimitedData: boolean;
  contractLengthMonths: number;
  status: OfferStatus;
  verificationBadge: OfferVerificationBadge;
  expiresAt?: string;
  lastPriceUpdatedAt: string;
  createdAt: string;
  updatedAt: string;
}

export type CrmPipelineStage =
  | 'NEW'
  | 'QUALIFIED'
  | 'CONTACTED'
  | 'OFFER_SENT'
  | 'FOLLOW_UP'
  | 'CONVERTED'
  | 'LOST';

export interface CustomerEnquiry {
  id: string;
  customerName: string;
  email: string;
  telephone: string;
  country: string;
  postalCode: string;
  serviceCategory: string;
  currentProvider?: string;
  budgetMonthlyZar: number;
  customerRequirements?: string;
  selectedOfferId?: string;
  selectedOfferTitle?: string;
  leadSource: string;
  referralPartnerId?: string;
  pipelineStage: CrmPipelineStage;
  consentGiven: boolean;
  consentTimestamp: string;
  consentIpAddress?: string;
  assignedAgentId?: string;
  notes?: string;
  nextFollowUpAt?: string;
  isDeleted: boolean;
  createdAt: string;
  updatedAt: string;
}

export type PartnerType =
  | 'REFERRAL'
  | 'RESELLER'
  | 'WHITE_LABEL'
  | 'WHOLESALE'
  | 'API';

export type PartnerAgreementStatus =
  | 'SUBMITTED'
  | 'UNDER_REVIEW'
  | 'APPROVED'
  | 'REJECTED'
  | 'SUSPENDED';

export interface Partner {
  id: string;
  businessName: string;
  partnerType: PartnerType;
  country: string;
  contactPerson: string;
  contactEmail: string;
  contactPhone?: string;
  agreementStatus: PartnerAgreementStatus;
  contractReference?: string;
  agreedCommissionRatePct: number;
  referralCode: string;
  apiKeyHash?: string;
  totalReferralsCount: number;
  approvedBy?: string;
  approvedAt?: string;
  createdAt: string;
  updatedAt: string;
}

export type CommissionStatus =
  | 'PENDING'
  | 'APPROVED'
  | 'PAYABLE'
  | 'PAID'
  | 'REVERSED';

export interface CommissionRecord {
  id: string;
  partnerId: string;
  partnerName?: string;
  enquiryId?: string;
  dealTitle: string;
  dealGrossAmountZar: number;
  agreedCommissionRatePct: number;
  calculatedCommissionZar: number;
  status: CommissionStatus;
  approvedBy?: string;
  approvedAt?: string;
  payoutReference?: string;
  payoutDate?: string;
  reversalReason?: string;
  createdAt: string;
  updatedAt: string;
}

export interface AuditLog {
  id: string;
  userId?: string;
  userRole: string;
  action: string;
  entityType: string;
  entityId?: string;
  details: Record<string, unknown>;
  ipAddress?: string;
  createdAt: string;
}

export interface UserSession {
  userId: string;
  role: 'SUPER_ADMIN' | 'OPERATOR' | 'PARTNER' | 'CUSTOMER' | 'VIEWER';
  email: string;
  tenantId?: string;
}

export type OrderPaymentStatus =
  | 'PAID_CONFIRMED'
  | 'CLEARING_PROCESSING'
  | 'PROVISIONED'
  | 'DISPATCHED'
  | 'REFUNDED';

export interface CustomerOrder {
  id: string;
  customerName: string;
  email: string;
  telephone: string;
  countryCode: string;
  countryName: string;
  postalCode: string;
  deliveryAddress: string;
  itemTitle: string;
  itemCategory: string;
  planId: string;
  speedOrAllowance: string;
  basePriceZar: number;
  hardwareDepositZar: number;
  currencyCode: string;
  currencySymbol: string;
  finalPriceCharged: number;
  formattedPriceCharged: string;
  paymentRail: string;
  paymentStatus: OrderPaymentStatus;
  isEsim: boolean;
  esimLpa?: string;
  esimQrPin?: string;
  pppoeUser?: string;
  circuitId?: string;
  hardwareTrackingRef?: string;
  auditHash: string;
  createdAt: string;
  updatedAt: string;
}

export interface ProviderApplication {
  id: string;
  providerId?: string;
  applicationRef: string;
  applicantName: string;
  applicantRole: string;
  complianceDocsSubmitted: boolean;
  icasaLicenceNumber?: string;
  wholesaleInterconnectEvidence?: string;
  networkSlaCommitment?: string;
  status: string;
  submittedAt: string;
}

export interface ProviderVerificationCheck {
  id: string;
  providerId: string;
  checkType: string;
  isPassed: boolean;
  verifiedBy: string;
  evidenceNotes: string;
  verifiedAt: string;
}

// ============================================================================
// 2. SWITCH CARE UNIVERSAL / SWITCH CARE BPO
// ============================================================================
export type BpoClientStatus =
  | 'LEAD'
  | 'QUALIFIED'
  | 'PROPOSAL_SENT'
  | 'CONTRACT_DRAFT'
  | 'PENDING_APPROVAL'
  | 'ACTIVE'
  | 'SUSPENDED'
  | 'TERMINATED';

export interface BpoClient {
  id: string;
  tenantId: string;
  companyName: string;
  tradingName?: string;
  registrationNumber?: string;
  industry: string;
  country: string;
  countryCode: string;
  primaryContactName: string;
  primaryContactEmail: string;
  primaryContactPhone: string;
  billingAddress: string;
  status: BpoClientStatus;
  onboardingStage: string;
  slaTier: string;
  accountManagerId?: string;
  approvedBy?: string;
  approvedAt?: string;
  notes?: string;
  createdAt: string;
  updatedAt: string;
}

export interface BpoServicePackage {
  id: string;
  tenantId: string;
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
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export type BpoContractStatus =
  | 'DRAFT'
  | 'PENDING_HUMAN_APPROVAL'
  | 'APPROVED'
  | 'ACTIVE'
  | 'EXPIRED'
  | 'RENEWAL_DUE'
  | 'TERMINATED';

export interface BpoContract {
  id: string;
  tenantId: string;
  clientId: string;
  clientCompanyName?: string;
  packageId: string;
  packageName?: string;
  contractReference: string;
  monthlyBillingZar: number;
  setupFeeZar: number;
  contractStartDate: string;
  contractEndDate: string;
  autoRenew: boolean;
  status: BpoContractStatus;
  slaFirstResponseMin: number;
  slaResolutionHrs: number;
  preparedBy: string;
  approvedBy?: string;
  approvedAt?: string;
  approvalNotes?: string;
  signatureEvidence?: string;
  createdAt: string;
  updatedAt: string;
}

export type BpoAgentRole =
  | 'TIER_1_SUPPORT'
  | 'TIER_2_TECHNICAL'
  | 'ESCALATIONS_LEAD'
  | 'QA_SPECIALIST'
  | 'TEAM_SUPERVISOR';

export interface BpoAgent {
  id: string;
  tenantId: string;
  agentCode: string;
  fullName: string;
  email: string;
  phone: string;
  role: BpoAgentRole;
  assignedClientId?: string;
  languagesSpoken: string;
  shiftPattern: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface BpoAgentSkill {
  id: string;
  agentId: string;
  skillCategory: string;
  skillName: string;
  proficiencyLevel: string;
  certifiedAt?: string;
  createdAt: string;
}

export interface BpoAgentCapacity {
  id: string;
  agentId: string;
  agentName?: string;
  shiftDate: string;
  scheduledHours: number;
  activeTicketConcurrencyLimit: number;
  currentActiveTickets: number;
  isAvailable: boolean;
  updatedAt: string;
}

export type BpoTicketStatus =
  | 'OPEN'
  | 'ASSIGNED'
  | 'IN_PROGRESS'
  | 'PENDING_CLIENT'
  | 'ESCALATED'
  | 'RESOLVED'
  | 'CLOSED';

export type BpoTicketPriority =
  | 'LOW'
  | 'MEDIUM'
  | 'HIGH'
  | 'CRITICAL_SLA';

export interface BpoTicketAssignment {
  id: string;
  tenantId: string;
  ticketReference: string;
  clientId: string;
  clientCompanyName?: string;
  assignedAgentId?: string;
  assignedAgentName?: string;
  customerIdentifier: string;
  customerChannel: string;
  subject: string;
  description: string;
  priority: BpoTicketPriority;
  status: BpoTicketStatus;
  firstRespondedAt?: string;
  firstResponseSlaBreached: boolean;
  resolutionSlaBreached: boolean;
  resolvedAt?: string;
  resolutionNotes?: string;
  aiAssistanceUsed: boolean;
  aiSuggestedReply?: string;
  createdAt: string;
  updatedAt: string;
}

export interface BpoQualityReview {
  id: string;
  ticketId: string;
  ticketReference?: string;
  reviewerName: string;
  communicationScore: number;
  processComplianceScore: number;
  accuracyScore: number;
  overallScore: number;
  feedbackNotes?: string;
  correctiveActions?: string;
  createdAt: string;
}

export interface BpoAdapterStatus {
  channel: 'TELEPHONY' | 'WHATSAPP' | 'EMAIL' | 'ZERO_DATA_USSD';
  providerName: string;
  status: 'CONNECTED' | 'SANDBOX_READY' | 'BLOCKED_CREDENTIALS_REQUIRED';
  endpoint: string;
  configurationRequirement: string;
  lastHealthCheck: string;
}

// ============================================================================
// 3. SWITCHGPT ENTERPRISE AI GATEWAY & USAGE ACCOUNTING
// ============================================================================
export type AiPlanTier =
  | 'COMMUNITY_FREE'
  | 'PRO_RESEARCHER'
  | 'ENTERPRISE_CORE'
  | 'GROUP_UNLIMITED';

export interface AiCustomerPlan {
  id: string;
  tenantId: string;
  customerId: string;
  customerName: string;
  planTier: AiPlanTier;
  monthlyAllowanceTokens: number;
  dailyRequestLimit: number;
  monthlyRateZar: number;
  tokensConsumedThisPeriod: number;
  requestsCountToday: number;
  periodStartDate: string;
  periodEndDate: string;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface AiUsageEvent {
  id: string;
  tenantId: string;
  customerId: string;
  sessionId?: string;
  modelName: string;
  promptTokens: number;
  completionTokens: number;
  totalTokens: number;
  latencyMs: number;
  estimatedCostUsd: number;
  estimatedCostZar: number;
  costMetricType: FinancialMetricType;
  actualProviderChargeZar?: number;
  status: string;
  errorCode?: string;
  idempotencyKey?: string;
  createdAt: string;
}

export interface AiBillingPeriod {
  id: string;
  tenantId: string;
  customerId: string;
  periodStart: string;
  periodEnd: string;
  totalRequests: number;
  totalTokens: number;
  estimatedCostZar: number;
  actualCostZar: number;
  invoiceReference?: string;
  paymentStatus: string;
  createdAt: string;
}

export interface AiProviderConfig {
  id: string;
  providerName: string;
  isEnabled: boolean;
  secretEnvVarName: string;
  modelsSupported: string[];
  rpmLimit: number;
  tpmLimit: number;
  costPerMillionInputUsd: number;
  costPerMillionOutputUsd: number;
  configuredBy?: string;
  lastVerifiedAt?: string;
  updatedAt: string;
}

// ============================================================================
// 4. SHARED GROUP CRM & SALES PIPELINE
// ============================================================================
export interface CrmAccount {
  id: string;
  tenantId: string;
  subsidiaryCode: GroupSubsidiaryCode;
  accountName: string;
  industry?: string;
  country: string;
  countryCode: string;
  postalCode: string;
  assignedOwnerId?: string;
  annualRevenueEstimateZar?: number;
  createdAt: string;
  updatedAt: string;
}

export interface CrmContact {
  id: string;
  accountId?: string;
  tenantId: string;
  subsidiaryCode: GroupSubsidiaryCode;
  firstName: string;
  lastName: string;
  email: string;
  phone: string;
  jobTitle?: string;
  consentGiven: boolean;
  consentTimestamp: string;
  createdAt: string;
  updatedAt: string;
}

export type CrmOpportunityStage =
  | 'DISCOVERY'
  | 'NEEDS_ANALYSIS'
  | 'PROPOSAL_VALUE_PROPOSITION'
  | 'DECISION_MAKERS_BOUGHT_IN'
  | 'NEGOTIATION_REVIEW'
  | 'CLOSED_WON'
  | 'CLOSED_LOST';

export interface CrmOpportunity {
  id: string;
  accountId?: string;
  tenantId: string;
  subsidiaryCode: GroupSubsidiaryCode;
  opportunityName: string;
  stage: CrmOpportunityStage;
  estimatedDealValueZar: number;
  probabilityPct: number;
  weightedValueZar: number;
  expectedCloseDate: string;
  dealOwner: string;
  leadSource: string;
  createdAt: string;
  updatedAt: string;
}

export interface CrmActivity {
  id: string;
  opportunityId?: string;
  contactId?: string;
  activityType: string;
  subject: string;
  activitySummary: string;
  activityDate: string;
  performedBy: string;
}

export interface LeadConversionEvent {
  id: string;
  tenantId: string;
  enquiryId?: string;
  convertedAccountId?: string;
  dealValueZar: number;
  conversionSpeedHours?: number;
  convertedBy: string;
  createdAt: string;
}

// ============================================================================
// 5. SWITCHLIST UNIVERSAL (MARKETPLACE & MERCHANT WORKFLOW)
// ============================================================================
export type MerchantVerificationStatus =
  | 'PENDING_KYB'
  | 'VERIFIED'
  | 'REJECTED'
  | 'SUSPENDED';

export interface MerchantAccount {
  id: string;
  tenantId: string;
  businessName: string;
  tradingName?: string;
  registrationNumber?: string;
  country: string;
  countryCode: string;
  taxNumber?: string;
  contactEmail: string;
  contactPhone: string;
  storeCategory: string;
  verificationStatus: MerchantVerificationStatus;
  commissionRatePct: number;
  subscriptionPlan: string;
  payoutBankAccountVerified: boolean;
  approvedBy?: string;
  createdAt: string;
  updatedAt: string;
}

export type OrderIntentStatus =
  | 'INTENT_CREATED'
  | 'SELLER_NOTIFIED'
  | 'PAYMENT_PENDING'
  | 'PAYMENT_CLEARED'
  | 'DISPATCHED'
  | 'DELIVERED'
  | 'CANCELLED';

export interface MarketplaceOrderIntent {
  id: string;
  tenantId: string;
  merchantId: string;
  merchantName?: string;
  buyerName: string;
  buyerEmail: string;
  buyerPhone: string;
  buyerDeliveryAddress: string;
  listingItemTitle: string;
  listingSku: string;
  quantity: number;
  unitPriceZar: number;
  totalAmountZar: number;
  status: OrderIntentStatus;
  paymentReference?: string;
  idempotencyKey?: string;
  sellerNotes?: string;
  createdAt: string;
  updatedAt: string;
}

export interface PaymentAttemptRecord {
  id: string;
  orderIntentId?: string;
  transactionReference: string;
  paymentRail: string;
  amountZar: number;
  currency: string;
  status: string;
  webhookSignatureVerified: boolean;
  gatewayPayloadHash?: string;
  errorMessage?: string;
  idempotencyKey?: string;
  clearedAt?: string;
  createdAt: string;
}

// ============================================================================
// 6. SWITCHWEALTH & SWITCHVOYAGE/INSURE (CONSENT-BASED REFERRALS)
// ============================================================================
export interface PartnerReferralEvent {
  id: string;
  tenantId: string;
  subsidiaryCode: GroupSubsidiaryCode;
  partnerId: string;
  partnerName?: string;
  customerName: string;
  customerEmail: string;
  customerPhone: string;
  serviceInterest: string;
  consentRecorded: boolean;
  consentTimestamp: string;
  referralStatus: string;
  referralFeePayableZar: number;
  partnerAcknowledgedAt?: string;
  reconciliationBatchId?: string;
  createdAt: string;
}

export interface CommissionReconciliationBatch {
  id: string;
  batchReference: string;
  subsidiaryCode: GroupSubsidiaryCode;
  totalCommissionPayableZar: number;
  totalRecordsCount: number;
  status: string;
  reconciledBy: string;
  paymentApprovalDate?: string;
  settlementReference?: string;
  createdAt: string;
}

// ============================================================================
// 7. SUBSIDIARY FINANCIAL SUMMARIES (ACTUAL, ESTIMATE, PROJECTION)
// ============================================================================
export interface SubsidiaryFinancialSummary {
  id: string;
  subsidiaryCode: GroupSubsidiaryCode;
  subsidiaryName: string;
  financialPeriod: string;
  metricType: FinancialMetricType;
  grossRevenueZar: number;
  costOfSalesZar: number;
  operatingExpensesZar: number;
  netOperatingProfitZar: number;
  reconciliationNotes: string;
  reportedAt: string;
}

// ============================================================================
// 8. SWITCH RESEARCH UNIVERSAL
// ============================================================================
export interface ResearchDeliverable {
  id: string;
  projectCode: string;
  projectName: string;
  leadResearcher: string;
  deliverableTitle: string;
  deliverableCategory: string;
  ipClassification: string;
  status: string;
  completionPercentage: number;
  reviewNotes?: string;
  publishedDate?: string;
  createdAt: string;
  updatedAt: string;
}

export interface ResearchProject {
  id: string;
  projectCode: string;
  title: string;
  leadResearcher: string;
  researchFocus: string;
  prototypeStage: string;
  openSourceComponent: boolean;
  budgetAllocatedZar: number;
  milestonesCount: number;
  createdAt: string;
  updatedAt: string;
}

// ============================================================================
// 9. CORE v1.1.0 AUTHENTICATION, MFA & SESSIONS
// ============================================================================
export type AuthUserRole = 'SUPER_ADMIN' | 'OPERATOR' | 'PARTNER' | 'CUSTOMER' | 'VIEWER';

export interface AuthUser {
  id: string;
  tenantId: string;
  email: string;
  passwordHash: string;
  salt: string;
  fullName: string;
  role: AuthUserRole;
  isActive: boolean;
  mfaEnabled: boolean;
  mfaSecret?: string;
  failedLoginAttempts: number;
  lockedUntil?: string;
  lastLoginAt?: string;
  createdAt: string;
  updatedAt: string;
}

export interface AuthSession {
  id: string;
  userId: string;
  token: string;
  tokenHash: string;
  expiresAt: string;
  ipAddress?: string;
  userAgent?: string;
  isRevoked: boolean;
  createdAt: string;
}

export interface AuthPasswordReset {
  id: string;
  userId: string;
  resetTokenHash: string;
  expiresAt: string;
  isUsed: boolean;
  createdAt: string;
}

export interface CustomerProfile {
  id: string;
  userId: string;
  tenantId: string;
  phone?: string;
  address?: string;
  country: string;
  countryCode: string;
  postalCode?: string;
  nationalIdOrPassport?: string;
  communicationPreferences: {
    email: boolean;
    sms: boolean;
    whatsapp: boolean;
  };
  createdAt: string;
  updatedAt: string;
}

// ============================================================================
// 10. SWITCHGPT HEALTH CHECKS & REAL-TIME CONNECTIVITY
// ============================================================================
export interface SwitchGptProviderHealthCheck {
  id: string;
  providerName: string;
  status: 'OPERATIONAL' | 'DEGRADED' | 'BLOCKED_CREDENTIALS_REQUIRED' | 'FAILED';
  responseLatencyMs?: number;
  errorMessage?: string;
  checkedAt: string;
}

// ============================================================================
// 11. SWITCH CARE BPO REALTIME, KNOWLEDGE BASE & COACHING
// ============================================================================
export interface BpoKnowledgeBaseArticle {
  id: string;
  tenantId: string;
  title: string;
  category: string;
  content: string;
  tags: string[];
  isPublished: boolean;
  createdBy: string;
  createdAt: string;
  updatedAt: string;
}

export interface BpoChatSession {
  id: string;
  tenantId: string;
  clientId?: string;
  customerIdentifier: string;
  assignedAgentId?: string;
  channel: 'WEBCHAT' | 'WEBRTC_VOICE' | 'WHATSAPP' | 'EMAIL';
  status: 'ACTIVE' | 'ESCALATED' | 'CLOSED';
  webrtcSessionId?: string;
  transcript: Array<{ sender: string; message: string; timestamp: string }>;
  createdAt: string;
  closedAt?: string;
}

export interface BpoCoachingRecord {
  id: string;
  tenantId: string;
  agentId: string;
  supervisorId: string;
  reviewPeriod: string;
  performanceScore: number;
  strengths: string;
  areasForImprovement: string;
  createdAt: string;
}

// ============================================================================
// 12. SWITCHLIST CATEGORIES & DISPUTES
// ============================================================================
export interface SwitchListCategory {
  id: string;
  categoryName: string;
  slug: string;
  parentId?: string;
  isActive: boolean;
}

export interface SwitchListDispute {
  id: string;
  orderIntentId: string;
  buyerEmail: string;
  reason: string;
  status: 'OPEN' | 'UNDER_INVESTIGATION' | 'RESOLVED_REFUNDED' | 'DISMISSED';
  resolutionNotes?: string;
  createdAt: string;
  resolvedAt?: string;
}

// ============================================================================
// 13. SWITCHWEALTH & SWITCHVOYAGE/INSURE CATALOGUES
// ============================================================================
export interface WealthServiceCatalogItem {
  id: string;
  title: string;
  category: string;
  authorizedFspName: string;
  fspLicenseNumber: string;
  description: string;
  isActive: boolean;
  createdAt: string;
}

export interface VoyageServiceCatalogItem {
  id: string;
  title: string;
  category: string;
  destinationCountries: string[];
  providerName: string;
  pricingEstimateZar: number;
  isActive: boolean;
  createdAt: string;
}

// ============================================================================
// 14. FINANCIAL RECONCILIATION LEDGERS & VARIANCE REPORTS
// ============================================================================
export interface FinancialReconciliationLedger {
  id: string;
  subsidiaryCode: GroupSubsidiaryCode;
  ledgerPeriod: string;
  totalClearedRevenueZar: number;
  totalCostsZar: number;
  settledProfitZar: number;
  status: 'RECONCILED' | 'SETTLED' | 'AUDITED';
  approvedBy: string;
  createdAt: string;
}

export interface GroupFinancialVarianceReport {
  id: string;
  subsidiaryCode: GroupSubsidiaryCode;
  financialPeriod: string;
  actualRevenueZar: number;
  projectedRevenueZar: number;
  variancePercentage: number;
  varianceAnalysis: string;
  createdAt: string;
}

// ============================================================================
// 15. AETHER-NeT SUPER (v6) — GLOBAL VNO, QUAD-PLAY & 7-CONTINENT UTILITY HUB
// ============================================================================
export type AetherNetLineCode = 'CUST-100' | 'CLNT-200' | 'PART-300' | 'OMNI';

export type AetherNetAdapterStatus =
  | 'ARCHITECTURE_SPEC'
  | 'ADAPTER_READY'
  | 'BLOCKED_CREDENTIALS_REQUIRED'
  | 'OPERATIONAL';

export interface AetherNetPop {
  id: string;
  popCode: string;
  city: string;
  country: string;
  continent: string;
  networkStack: string[];
  targetFailoverMs: number;
  status: AetherNetAdapterStatus;
  metricLabel: FinancialMetricType;
}

export interface AetherNetPlan {
  id: string;
  sku: string;
  name: string;
  monthlyUsd: number;
  monthlyZar: number;
  monthlyGbp: number;
  contractMonths: number;
  speedLabel: string;
  channelsLabel: string;
  features: string[];
  isQuadPlay: boolean;
  isFreeTier: boolean;
  metricLabel: FinancialMetricType;
}

export interface AetherNetUtilityProvider {
  id: string;
  code: string;
  name: string;
  continent: string;
  country: string;
  utilityType: 'ELECTRICITY_STS' | 'WATER_STS' | 'MULTI_UTILITY';
  customerFeePct: number;
  targetMerchantRebatePct: number;
  rebateMetricLabel: FinancialMetricType;
  adapterStatus: AetherNetAdapterStatus;
}

export interface AetherNetUtilityOrder {
  id: string;
  providerCode: string;
  providerName: string;
  meterNumber: string;
  amount: number;
  currency: 'ZAR' | 'USD' | 'GBP';
  customerEmail: string;
  customerFee: number;
  projectedMerchantRebate: number;
  rebateMetricLabel: FinancialMetricType;
  paymentStatus: 'AWAITING_PAYMENT' | 'CONFIRMED_PENDING_AGGREGATOR';
  custodyNotice: string;
  createdAt: string;
}

export interface AetherNetAiSpecialist {
  id: string;
  codeName: string;
  displayName: string;
  roleTitle: string;
  lineCode: AetherNetLineCode;
  lineLabel: string;
  specialty: string;
  voiceMeshEnabled: boolean;
  isAiPersona: true;
  disclosureText: string;
}

export interface AetherNetBotSession {
  id: string;
  specialistId: string;
  specialistName: string;
  lineCode: AetherNetLineCode;
  customerIdentifier: string;
  mode: 'CHAT' | 'WEBRTC_VOICE';
  webrtcSignalingRef?: string;
  voiceStatus: AetherNetAdapterStatus;
  isAiGenerated: true;
  aiDisclosure: string;
  lastPrompt: string;
  lastResponse: string;
  createdAt: string;
}

export interface AetherNetReferralAttribution {
  id: string;
  refCode: string;
  partnerId?: string;
  customerIdentifier: string;
  planId: string;
  attributionWindowDays: number;
  expiresAt: string;
  recurringCommissionRatePct: number;
  estimatedMonthlyCommissionZar: number;
  metricLabel: FinancialMetricType;
  status: 'ATTRIBUTED_PENDING_PAYMENT' | 'RECURRING_ACTIVE' | 'CANCELLED_CLEANUP';
  createdAt: string;
}

export interface AetherNetAutomationAdapter {
  id: string;
  component: string;
  provider: string;
  purpose: string;
  secretEnvVar: string;
  status: AetherNetAdapterStatus;
  notes: string;
}

export type AetherNetRevenueCategory =
  | 'SUBSCRIPTIONS'
  | 'UTILITIES'
  | 'ADS_AND_MESH'
  | 'ENTERPRISE'
  | 'AI_AND_API'
  | 'COMMERCE_REFERRALS';

export interface AetherNetRevenueStream {
  id: string;
  streamCode: string;
  name: string;
  category: AetherNetRevenueCategory;
  billingCadence: string;
  unitPriceZar: number;
  targetGrossMarginPct: number;
  adoptionBasis: string;
  automationTrigger: string;
  settlementRail: string;
  adapterStatus: AetherNetAdapterStatus;
  metricLabel: FinancialMetricType;
  nonCustodialNote: string;
}

export interface AetherNetAutopilotPlaybook {
  id: string;
  playbookCode: string;
  name: string;
  triggerEvent: string;
  automatedAction: string;
  aiSpecialistCode: string;
  requiredSecret: string;
  isEnabled: boolean;
  dryRunCount: number;
  estimatedLiftPct: number;
  metricLabel: FinancialMetricType;
  executionStatus: AetherNetAdapterStatus;
}

export interface AetherNetSimulationInput {
  activeSubscribers: number;
  avgUtilitySpendZar: number;
  b2bTenants: number;
  activePartners: number;
  fastTvDailyHours: number;
  currency: 'ZAR' | 'USD' | 'GBP';
}

export interface AetherNetStreamProjection {
  streamCode: string;
  name: string;
  category: AetherNetRevenueCategory;
  monthlyZar: number;
  monthlyDisplay: number;
  grossProfitZar: number;
  sharePct: number;
  targetGrossMarginPct: number;
  metricLabel: 'PROJECTION';
}

export interface AetherNetSimulationResult {
  currency: 'ZAR' | 'USD' | 'GBP';
  exchangeRateFromZar: number;
  inputs: AetherNetSimulationInput;
  projectedMrrZar: number;
  projectedMrrDisplay: number;
  projectedArrZar: number;
  projectedArrDisplay: number;
  projectedGrossProfitMonthlyZar: number;
  blendedGrossMarginPct: number;
  blendedArpuZar: number;
  blendedArpuDisplay: number;
  actualSettledZar: number;
  actualMetricLabel: 'ACTUAL';
  projectionMetricLabel: 'PROJECTION';
  streams: AetherNetStreamProjection[];
  complianceNotice: string;
  generatedAt: string;
}

export interface AetherNetForecastPoint {
  month: number;
  subscribers: number;
  mrrZar: number;
  mrrDisplay: number;
  cumulativeZar: number;
  cumulativeDisplay: number;
  metricLabel: 'PROJECTION';
}

export interface AetherNetForecastScenario {
  scenario: 'CONSERVATIVE' | 'BASE' | 'HYPERGROWTH';
  monthlyGrowthRatePct: number;
  monthlyChurnRatePct: number;
  month12MrrZar: number;
  month12MrrDisplay: number;
  cumulative12mZar: number;
  cumulative12mDisplay: number;
  points: AetherNetForecastPoint[];
}

export interface AetherNetForecastResult {
  currency: 'ZAR' | 'USD' | 'GBP';
  baseInput: AetherNetSimulationInput;
  scenarios: AetherNetForecastScenario[];
  actualSettledZar: number;
  actualMetricLabel: 'ACTUAL';
  projectionMetricLabel: 'PROJECTION';
  complianceNotice: string;
  generatedAt: string;
}

export interface AetherNetReadinessReport {
  totalStreams: number;
  adapterReadyCount: number;
  blockedCredentialsCount: number;
  architectureSpecCount: number;
  readinessScorePct: number;
  activePlaybooksCount: number;
  totalPlaybooksCount: number;
  missingEnvSecrets: string[];
  actualSettledZar: number;
  actualMetricLabel: 'ACTUAL';
  metricLabel: 'ESTIMATE';
  generatedAt: string;
}

export interface AetherNetCostLineItem {
  code: string;
  name: string;
  category: 'REGULATORY_LICENSING' | 'COMPLIANCE_SECURITY' | 'INFRA_OPS' | 'MARKETING';
  monthlyZar: number;
  monthlyDisplay: number;
  basisNote: string;
  metricLabel: 'ESTIMATE';
}

export interface AetherNetPnlInput extends Partial<AetherNetSimulationInput> {
  demandRealizationPct?: number;
  monthlyMarketingSpendZar?: number;
  blendedCacZar?: number;
  monthlyChurnPct?: number;
  includeGlobalRegReserve?: boolean;
}

export interface AetherNetPnlResult {
  currency: 'ZAR' | 'USD' | 'GBP';
  exchangeRateFromZar: number;
  inputs: {
    activeSubscribers: number;
    avgUtilitySpendZar: number;
    b2bTenants: number;
    activePartners: number;
    fastTvDailyHours: number;
    demandRealizationPct: number;
    monthlyMarketingSpendZar: number;
    blendedCacZar: number;
    monthlyChurnPct: number;
    includeGlobalRegReserve: boolean;
  };
  liveDemandTelemetry: {
    verifiedUtilityIntents: number;
    verifiedReferrals: number;
    verifiedBotSessions: number;
    actualSettledZar: number;
    source: string;
    metricLabel: 'ACTUAL';
  };
  grossCapacityMrrZar: number;
  grossCapacityMrrDisplay: number;
  demandAdjustedMrrZar: number;
  demandAdjustedMrrDisplay: number;
  demandAdjustedGrossProfitZar: number;
  demandAdjustedGrossProfitDisplay: number;
  blendedGrossMarginPct: number;
  demandAdjustedArpuZar: number;
  demandAdjustedArpuDisplay: number;
  totalMarketingSpendZar: number;
  totalMarketingSpendDisplay: number;
  totalRegulatoryComplianceZar: number;
  totalRegulatoryComplianceDisplay: number;
  totalInfraOpsZar: number;
  totalInfraOpsDisplay: number;
  netOperatingProfitZar: number;
  netOperatingProfitDisplay: number;
  netOperatingMarginPct: number;
  impliedMonthlyNewAdds: number;
  ltvZar: number;
  ltvToCacRatio: number;
  cacPaybackMonths: number;
  breakEvenSubscribers: number;
  costLines: AetherNetCostLineItem[];
  actualSettledZar: number;
  actualMetricLabel: 'ACTUAL';
  projectionMetricLabel: 'PROJECTION';
  costMetricLabel: 'ESTIMATE';
  complianceNotice: string;
  generatedAt: string;
}

