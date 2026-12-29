/**
 * SWITCH UNIVERSAL GROUP — UNIFIED INTERNET PLAN CATALOG & DIRECT CHECKOUT ENGINE
 * Covers Illuminated-Connect (18 paid plans, zero R0 tiers) and AETHER-NeT SUPER v8
 * (12 zero-contract plans: 6 Customer/Residential + 6 Business/Enterprise).
 *
 * Non-custodial governance:
 * - Settled revenue baseline remains ACTUAL R0.00 until cleared payment gateway receipts post.
 * - Paid plans return HTTP 402 ESCROW_HOLD until upfront deposit/first month clears.
 * - All currency conversions outside ZAR are labeled INDICATIVE_ESTIMATE.
 * - Contact emails are SHA-256 hashed; raw emails are masked in public order lookups.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import crypto from 'node:crypto';
import { V60_COPYRIGHT } from './v60-master-engine.js';

export type CommerceBrand = 'ILLUMINATED_CONNECT' | 'AETHER_NET';
export type PlanSegment = 'CUSTOMER' | 'BUSINESS';
export type BillingCycle = 'MONTHLY' | 'ANNUAL';
export type SupportedCurrency = 'ZAR' | 'USD' | 'GBP' | 'EUR' | 'AED' | 'AUD' | 'NGN' | 'INR' | 'BRL';

export interface CurrencyRate {
  code: SupportedCurrency;
  symbol: string;
  zarToUnit: number;
  label: 'BASE_CURRENCY' | 'INDICATIVE_ESTIMATE';
}

export interface DirectInternetPlan {
  sku: string;
  brand: CommerceBrand;
  segment: PlanSegment;
  category: string;
  name: string;
  tagline: string;
  monthlyZar: number;
  upfrontDepositZar: number;
  speedMbps: number;
  speedLabel: string;
  voiceMins: number;
  aiTokens: string;
  channelsOrExtras: string;
  slaLabel: string;
  contractMonths: number;
  hardwareIncluded: string;
  features: string[];
  popular?: boolean;
  pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE';
  requiresEscrowDeposit: boolean;
}

export interface DirectPlanOrderInput {
  sku?: string;
  buyerType?: 'CUSTOMER' | 'BUSINESS';
  fullName?: string;
  companyName?: string;
  vatOrRegNumber?: string;
  email?: string;
  phone?: string;
  installAddress?: string;
  city?: string;
  countryCode?: string;
  currency?: string;
  billingCycle?: string;
  quantity?: number;
  consentGiven?: boolean;
  paymentConfirmed?: boolean;
  paymentReference?: string;
}

export interface DirectPlanOrder {
  orderRef: string;
  brand: CommerceBrand;
  sku: string;
  planName: string;
  segment: PlanSegment;
  buyerType: PlanSegment;
  buyerDisplayName: string;
  companyName?: string;
  contactEmailMasked: string;
  contactEmailSha256: string;
  countryCode: string;
  city: string;
  billingCycle: BillingCycle;
  quantity: number;
  currency: SupportedCurrency;
  monthlyUnitZar: number;
  annualDiscountPct: number;
  recurringSubtotalZar: number;
  upfrontDepositTotalZar: number;
  amountDueNowZar: number;
  amountDueNowFormatted: string;
  amountDueNowEstimateConverted: string;
  paymentRail: string;
  privacyLaw: string;
  httpStatus: 201 | 402;
  status: 'PENDING_ACTIVATION' | 'ESCROW_HOLD';
  settledRevenueBaseline: 'ACTUAL R0.00';
  receiptHashSha256: string;
  whatsAppCheckoutUrl: string;
  ussdFallback: string;
  nonCustodialNotice: string;
  createdAt: string;
}

export const COMMERCE_CURRENCIES: Record<SupportedCurrency, CurrencyRate> = {
  ZAR: { code: 'ZAR', symbol: 'R', zarToUnit: 1.0, label: 'BASE_CURRENCY' },
  USD: { code: 'USD', symbol: '$', zarToUnit: 0.058, label: 'INDICATIVE_ESTIMATE' },
  GBP: { code: 'GBP', symbol: '£', zarToUnit: 0.046, label: 'INDICATIVE_ESTIMATE' },
  EUR: { code: 'EUR', symbol: '€', zarToUnit: 0.054, label: 'INDICATIVE_ESTIMATE' },
  AED: { code: 'AED', symbol: 'AED ', zarToUnit: 0.213, label: 'INDICATIVE_ESTIMATE' },
  AUD: { code: 'AUD', symbol: 'A$', zarToUnit: 0.089, label: 'INDICATIVE_ESTIMATE' },
  NGN: { code: 'NGN', symbol: '₦', zarToUnit: 90.0, label: 'INDICATIVE_ESTIMATE' },
  INR: { code: 'INR', symbol: '₹', zarToUnit: 4.9, label: 'INDICATIVE_ESTIMATE' },
  BRL: { code: 'BRL', symbol: 'R$', zarToUnit: 0.31, label: 'INDICATIVE_ESTIMATE' },
};

const JURISDICTION_RAILS: Record<string, { privacyLaw: string; paymentRail: string }> = {
  ZA: { privacyLaw: 'POPIA Sec 69', paymentRail: 'PayFast / Paystack ZAR / Ozow Instant EFT' },
  GB: { privacyLaw: 'UK GDPR / PECR', paymentRail: 'Stripe GBP / Faster Payments' },
  EU: { privacyLaw: 'GDPR + EU AI Act Art. 50', paymentRail: 'Stripe EUR / SEPA Instant' },
  US: { privacyLaw: 'CCPA / TCPA', paymentRail: 'Stripe USD / ACH' },
  AE: { privacyLaw: 'UAE PDPL', paymentRail: 'Stripe AED / Telr' },
  NG: { privacyLaw: 'NDPA 2023', paymentRail: 'Paystack NGN' },
  IN: { privacyLaw: 'DPDP Act 2023', paymentRail: 'Razorpay / Stripe INR' },
  AU: { privacyLaw: 'Australian Privacy Act', paymentRail: 'Stripe AUD / PayID' },
  BR: { privacyLaw: 'LGPD', paymentRail: 'Stripe BRL / Pix' },
  GLOBAL: { privacyLaw: 'Strictest Global Opt-In', paymentRail: 'Stripe Multi-Currency' },
};

const OPT_OUT_WORDS = ['stop', 'unsubscribe', 'opt out', 'opt-out', 'pare', 'arreter', 'stopp'];
const ANNUAL_DISCOUNT_PCT = 10;
const SUPPORT_WA_NUMBER = '27733777093';

export const DIRECT_INTERNET_PLANS: DirectInternetPlan[] = [
  // =========================================================================
  // ILLUMINATED-CONNECT — 18 PAID PLANS (ZERO R0 / FREE TIERS)
  // =========================================================================
  // Customer / Home / Solar / Fleet (6)
  {
    sku: 'IC_HOME_COMMUNITY_50',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'CUSTOMER',
    category: 'HOME_MESH',
    name: 'Community Mesh 50',
    tagline: 'Affordable solar community mesh starter — zero R0 burn.',
    monthlyZar: 199,
    upfrontDepositZar: 450,
    speedMbps: 50,
    speedLabel: '50 Mbps Symmetrical Mesh',
    voiceMins: 200,
    aiTokens: '100K',
    channelsOrExtras: 'Offline Mobile TV + 200 local voice mins',
    slaLabel: 'Best Effort (Community Mesh)',
    contractMonths: 0,
    hardwareIncluded: 'Pre-flashed LibreMesh node (refundable deposit)',
    features: ['25–50 Mbps starter speed', '200 local VoIP mins', '100K AI assistant tokens', 'Solar-ready low-power node'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_HOME_STARTER_250',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'CUSTOMER',
    category: 'HOME_MESH',
    name: 'Home Starter 250',
    tagline: 'Fast home Wi-Fi 6 + Li-Fi indoor mesh for streaming families.',
    monthlyZar: 299,
    upfrontDepositZar: 890,
    speedMbps: 250,
    speedLabel: '250 Mbps Symmetrical',
    voiceMins: 300,
    aiTokens: '150K',
    channelsOrExtras: '300 mins + SwitchTV Free Forever access',
    slaLabel: '99.2% Residential Target',
    contractMonths: 0,
    hardwareIncluded: 'Home Wi-Fi 6 + Optical Starter Kit',
    features: ['250 Mbps home broadband', '300 local voice mins', '150K AI tokens', 'Month-to-month flexibility'],
    popular: true,
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_HOME_SOLAR_LUMEN_500',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'CUSTOMER',
    category: 'HOME_MESH',
    name: 'Solar Lumen 500',
    tagline: 'Load-shedding resilient solar-backed 500 Mbps Li-Fi home link.',
    monthlyZar: 499,
    upfrontDepositZar: 1690,
    speedMbps: 500,
    speedLabel: '500 Mbps Symmetrical',
    voiceMins: 600,
    aiTokens: '250K',
    channelsOrExtras: 'Battery backup + 600 mins + PixelCinema TV',
    slaLabel: '99.5% Load-Shedding Ready',
    contractMonths: 0,
    hardwareIncluded: 'Solar Lumen Li-Fi/Wi-Fi 6 UPS Hub',
    features: ['500 Mbps optical/Wi-Fi 6', 'Solar + battery backup', '600 local voice mins', '250K AI tokens'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_HOME_HOMESTEAD_20KM',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'CUSTOMER',
    category: 'HOME_MESH',
    name: 'Homestead 20km PtP',
    tagline: 'Long-range rural rooftop directional bridge (10–20 km LOS).',
    monthlyZar: 599,
    upfrontDepositZar: 2790,
    speedMbps: 250,
    speedLabel: '250 Mbps 20 km Bridge',
    voiceMins: 1000,
    aiTokens: '250K',
    channelsOrExtras: '1,000 voice mins + weatherproof mast kit',
    slaLabel: '99.4% LOS Directional Target',
    contractMonths: 0,
    hardwareIncluded: 'Dual Yagi / Rooftop PtP Directional Kit',
    features: ['10–20 km point-to-point range', '1,000 local voice mins', 'Rural/farm/estate ready', 'Rain-fade telemetry monitoring'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_HOME_AIRFIBER_2_5GIG',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'CUSTOMER',
    category: 'HOME_MESH',
    name: 'AirFiber 2.5G Pro',
    tagline: 'Multi-gigabit home studio, creator & power-user connectivity.',
    monthlyZar: 799,
    upfrontDepositZar: 2490,
    speedMbps: 2500,
    speedLabel: '2.5 Gbps Symmetrical',
    voiceMins: 1500,
    aiTokens: '500K',
    channelsOrExtras: '1,500 mins + 500K AI tokens + static IPv6',
    slaLabel: '99.6% Prosumer Target',
    contractMonths: 0,
    hardwareIncluded: '60 GHz / Multi-Gig AirFiber CPE',
    features: ['2.5 Gbps low-latency wireless', '1,500 voice mins', '500K AI tokens', 'Creator upload priority QoS'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_TRANSIT_MESH_FLEET',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'CUSTOMER',
    category: 'HOME_MESH',
    name: 'Transit Mesh Fleet',
    tagline: 'In-vehicle commuter & courier Wi-Fi mesh with offline GPS.',
    monthlyZar: 299,
    upfrontDepositZar: 1650,
    speedMbps: 100,
    speedLabel: '100 Mbps Mobile Mesh',
    voiceMins: 200,
    aiTokens: '150K',
    channelsOrExtras: 'GPS telemetry + 200 mins + local ad split',
    slaLabel: 'Mobile Handover Profile',
    contractMonths: 0,
    hardwareIncluded: '12V In-Vehicle Rugged Mesh Router',
    features: ['Taxi/fleet/shuttle ready', 'GPS + offline cache node', '200 voice mins', '15% courier mesh perk eligible'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },

  // Business / Commercial / BPO Pods (6)
  {
    sku: 'IC_TESLA_DESK_VENUE',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'COMMERCIAL',
    name: 'TeslaDesk Venue Hub',
    tagline: 'Cafes, spazas & retail venues: Wi-Fi 6/Li-Fi + Qi pads + POS.',
    monthlyZar: 699,
    upfrontDepositZar: 550,
    speedMbps: 250,
    speedLabel: '250 Mbps Venue Mesh',
    voiceMins: 1000,
    aiTokens: '300K',
    channelsOrExtras: '2× Qi pads + AetherPay POS + 55% ad share',
    slaLabel: '99.5% Commercial Venue',
    contractMonths: 0,
    hardwareIncluded: 'TeslaDesk Solar Li-Fi + 2× Qi Resonant Pads',
    features: ['Venue Wi-Fi + wireless charging', '1.25% AetherPay offline POS', '55% local ad revenue share', '1,000 business voice mins'],
    popular: true,
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_ZEROWIRE_RIS_OFFICE',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'COMMERCIAL',
    name: 'ZeroWire & RIS Office',
    tagline: '1 Gbps PLC wall LAN + RIS Smart-Glass office retrofit.',
    monthlyZar: 2999,
    upfrontDepositZar: 1850,
    speedMbps: 1000,
    speedLabel: '1 Gbps Symmetrical LAN',
    voiceMins: 3000,
    aiTokens: '1M',
    channelsOrExtras: '3,000 mins + 1M AI tokens + LumenAuth MFA',
    slaLabel: '99.8% Office SLA Target',
    contractMonths: 0,
    hardwareIncluded: 'PLC 1G Wall Kit + RIS Panel Concept Node',
    features: ['1 Gbps indoor office connectivity', 'Zero-cable wall LAN retrofit', '3,000 voice mins', '1M AI specialist tokens'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_GHOSTBRIDGE_OVERFLOW',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'BPO',
    name: 'GhostBridge Overflow Pod',
    tagline: 'After-hours AI call/WhatsApp overflow with 800bps voice codec.',
    monthlyZar: 4499,
    upfrontDepositZar: 1499,
    speedMbps: 0,
    speedLabel: 'Cloud Voice / AI SIP',
    voiceMins: 750,
    aiTokens: '500K',
    channelsOrExtras: '750 mins + 500K AI tokens + POPIA opt-out gate',
    slaLabel: '24/7 Cloud AI Routing',
    contractMonths: 0,
    hardwareIncluded: '60s Cloud SIP Provisioning (no hardware needed)',
    features: ['Overflow call & WhatsApp triage', '750 local VoIP mins', '500K AI tokens', '7-day pilot deposit gate'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'STARTUP_BPO_POD',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'BPO',
    name: 'Startup BPO Pod',
    tagline: '24/7 AI omnichannel desk + supervised SA human closer.',
    monthlyZar: 8499,
    upfrontDepositZar: 1499,
    speedMbps: 0,
    speedLabel: 'Cloud Voice / AI + Closer',
    voiceMins: 1500,
    aiTokens: '1M',
    channelsOrExtras: '1,500 mins + 1M AI tokens + CRM sync',
    slaLabel: '99.9% Cloud Desk Target',
    contractMonths: 0,
    hardwareIncluded: 'Cloud BPO Pod + Softphone Provisioning',
    features: ['AI WhatsApp / Voice / Email desk', 'Supervised SA human closer', '1,500 local voice mins', '1M AI tokens + ShadowWhisper'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'GROWTH_BPO_ENGINE',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'BPO',
    name: 'Growth BPO Engine',
    tagline: '20 AI specialists + 2 dedicated SA human closers for scale.',
    monthlyZar: 24999,
    upfrontDepositZar: 2499,
    speedMbps: 0,
    speedLabel: 'Dedicated Multi-Agent Pod',
    voiceMins: 5000,
    aiTokens: '3M',
    channelsOrExtras: '5,000 mins + 3M tokens + CRM/Xero sync',
    slaLabel: '99.95% Commercial SLA',
    contractMonths: 0,
    hardwareIncluded: 'Cloud Desk + Redundant SIP Trunks',
    features: ['20 AI + 2 dedicated human closers', '5,000 local mins included', '3M AI tokens + coaching', 'Full audit trail & SHA-256 logs'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'ENTERPRISE_BPO_FLOOR',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'BPO',
    name: 'Enterprise BPO Floor',
    tagline: 'Full 60-bot swarm + 8–10 human leads + 1 Gbps solar office.',
    monthlyZar: 79999,
    upfrontDepositZar: 4999,
    speedMbps: 1000,
    speedLabel: '1 Gbps Solar Office + 60 Bots',
    voiceMins: 20000,
    aiTokens: '15M',
    channelsOrExtras: '20,000 mins + 15M tokens + full 12-Engine OS',
    slaLabel: '99.99% Enterprise Target',
    contractMonths: 0,
    hardwareIncluded: '1 Gbps Solar Office Connectivity Kit',
    features: ['All 60 AI specialists (6 squads)', '8–10 human team leads', '20,000 voice mins + 15M tokens', '1 Gbps resilient office link'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },

  // Wholesale & Partner (6)
  {
    sku: 'IC_WHOLESALE_40_SEAT',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'WHOLESALE',
    name: 'Wholesale 40-Seat Booster',
    tagline: 'High-volume call centre SIP booster with 25,000 local mins.',
    monthlyZar: 12999,
    upfrontDepositZar: 1499,
    speedMbps: 0,
    speedLabel: '40-Seat Wholesale SIP',
    voiceMins: 25000,
    aiTokens: '8M',
    channelsOrExtras: '25,000 local mins + intl SIP routing',
    slaLabel: '99.9% Wholesale SIP',
    contractMonths: 0,
    hardwareIncluded: 'Cloud SIP Trunking Gateway',
    features: ['40 concurrent call centre seats', '25,000 local mins included', '8M AI tokens + live QA', '10-jurisdiction consent shield'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_WHOLESALE_150_FLOOR',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'WHOLESALE',
    name: 'Wholesale 150-Seat Floor',
    tagline: 'Regional BPO & carrier floor pack with 85,000 local mins.',
    monthlyZar: 34999,
    upfrontDepositZar: 2999,
    speedMbps: 0,
    speedLabel: '150-Seat Wholesale Core',
    voiceMins: 85000,
    aiTokens: '20M',
    channelsOrExtras: '85,000 mins + 20M AI tokens + failover',
    slaLabel: '99.95% Carrier Core',
    contractMonths: 0,
    hardwareIncluded: 'Redundant SIP Interconnect Config',
    features: ['150 concurrent seats', '85,000 local voice mins', '20M AI tokens', 'Multi-region failover routing'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_WHOLESALE_CARRIER',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'WHOLESALE',
    name: 'Wholesale Carrier Pack',
    tagline: 'National/international carrier-grade SIP & AI automation.',
    monthlyZar: 69999,
    upfrontDepositZar: 5999,
    speedMbps: 0,
    speedLabel: 'Carrier-Grade SIP / AI',
    voiceMins: 200000,
    aiTokens: '50M',
    channelsOrExtras: '200,000 mins + 50M tokens + dedicated NOC',
    slaLabel: '99.99% Carrier SLA Target',
    contractMonths: 0,
    hardwareIncluded: 'Dual-Path Carrier Gateway Onboarding',
    features: ['200,000 voice mins/month', '50M AI tokens', 'Dedicated 24/7 NOC routing', 'Custom white-label billing'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_PARTNER_AGENCY_10',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'PARTNER',
    name: 'Partner Agency 10',
    tagline: 'White-label reseller tier for up to 10 client accounts.',
    monthlyZar: 4999,
    upfrontDepositZar: 1999,
    speedMbps: 0,
    speedLabel: '10 Client Sub-Tenants',
    voiceMins: 3000,
    aiTokens: '2M',
    channelsOrExtras: 'White-label portal + 10 client workspaces',
    slaLabel: 'Partner Support Desk',
    contractMonths: 0,
    hardwareIncluded: 'Reseller Sandbox & API Keys',
    features: ['Manage 10 client accounts', '3,000 voice mins + 2M tokens', '10% recurring referral model', 'Isolated client billing logs'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_PARTNER_RESELLER_50',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'PARTNER',
    name: 'Partner Reseller 50',
    tagline: 'Scale WISP/BPO reseller package covering 50 client tenants.',
    monthlyZar: 14999,
    upfrontDepositZar: 4500,
    speedMbps: 0,
    speedLabel: '50 Client Sub-Tenants',
    voiceMins: 10000,
    aiTokens: '6M',
    channelsOrExtras: '50 workspaces + custom domain + API',
    slaLabel: 'Priority Partner SLA',
    contractMonths: 0,
    hardwareIncluded: 'Partner Provisioning & Onboarding Kit',
    features: ['Manage 50 client accounts', '10,000 mins + 6M AI tokens', 'Custom branding & domains', 'Technician install bounty portal'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'IC_PARTNER_SOVEREIGN',
    brand: 'ILLUMINATED_CONNECT',
    segment: 'BUSINESS',
    category: 'PARTNER',
    name: 'Partner Sovereign ISP',
    tagline: 'Full regional ISP/WISP licensing pack with 15M AI tokens.',
    monthlyZar: 39999,
    upfrontDepositZar: 9500,
    speedMbps: 0,
    speedLabel: 'Unlimited Regional Sub-Tenants',
    voiceMins: 30000,
    aiTokens: '15M',
    channelsOrExtras: 'Full 12-Engine Sovereign OS license',
    slaLabel: 'Dedicated Sovereign Engineering',
    contractMonths: 0,
    hardwareIncluded: 'Full Sovereign Blueprint & PoP Onboarding',
    features: ['Regional ISP/WISP white-label', '30,000 voice mins + 15M tokens', 'BGP/MPTCP architecture pack', '10-jurisdiction compliance engine'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },

  // =========================================================================
  // AETHER-NeT SUPER v8 — 12 ZERO-CONTRACT PLANS (6 CUSTOMER + 6 BUSINESS)
  // =========================================================================
  // Customer / Residential (6)
  {
    sku: 'AETHER-FREE-0',
    brand: 'AETHER_NET',
    segment: 'CUSTOMER',
    category: 'RESIDENTIAL',
    name: 'SUPER FREE Community',
    tagline: 'R0 forever community mesh + Wi-Fi/Dual-SIM bonding + FAST TV.',
    monthlyZar: 0,
    upfrontDepositZar: 0,
    speedMbps: 25,
    speedLabel: 'Community Mesh + Wi-Fi Bond',
    voiceMins: 0,
    aiTokens: '50K',
    channelsOrExtras: '500+ ad-supported live FAST TV channels',
    slaLabel: 'Community Mesh (Zero Cost)',
    contractMonths: 0,
    hardwareIncluded: 'BYO phone / Dual-SIM app onboarding',
    features: ['R0 / $0 forever (zero lock-in)', '500+ live FAST TV channels', 'Wi-Fi / Dual-SIM bonding app', '5GB eSIM credit per 20GB shared'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: false,
  },
  {
    sku: 'AETHER-LTE-50',
    brand: 'AETHER_NET',
    segment: 'CUSTOMER',
    category: 'RESIDENTIAL',
    name: 'SUPER Fixed-5G / LTE 50',
    tagline: 'Instant plug-and-play wireless broadband — no trenching needed.',
    monthlyZar: 299,
    upfrontDepositZar: 399,
    speedMbps: 50,
    speedLabel: '50 Mbps Fixed-5G / LTE',
    voiceMins: 250,
    aiTokens: '150K',
    channelsOrExtras: '500+ Live TV + QR eSIM profile',
    slaLabel: '99.2% Wireless Target',
    contractMonths: 0,
    hardwareIncluded: 'Plug-and-play 4G/5G eSIM CPE',
    features: ['50 Mbps uncapped wireless', 'Same-day QR eSIM activation', '500+ live TV channels', 'Cancel anytime — zero contract'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-F100',
    brand: 'AETHER_NET',
    segment: 'CUSTOMER',
    category: 'RESIDENTIAL',
    name: 'SUPER Fibre 100',
    tagline: '100 Mbps FTTH with automatic 5G failover (<10ms target).',
    monthlyZar: 599,
    upfrontDepositZar: 0,
    speedMbps: 100,
    speedLabel: '100 Mbps FTTH + 5G Failover',
    voiceMins: 500,
    aiTokens: '250K',
    channelsOrExtras: '500+ Live TV + <10ms failover target',
    slaLabel: '99.5% Home Fibre Target',
    contractMonths: 0,
    hardwareIncluded: 'Wi-Fi 6 Dual-Path ONT/Router (free-to-use)',
    features: ['100 Mbps uncapped FTTH', 'Automatic 5G failover backup', '500+ live TV channels', 'Month-to-month, zero lock-in'],
    popular: true,
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-F500',
    brand: 'AETHER_NET',
    segment: 'CUSTOMER',
    category: 'RESIDENTIAL',
    name: 'SUPER Fibre 500',
    tagline: 'High-speed 500 Mbps FTTH + Global Voice/SMS (+27/+44/+1).',
    monthlyZar: 899,
    upfrontDepositZar: 0,
    speedMbps: 500,
    speedLabel: '500 Mbps FTTH + Voice/SMS',
    voiceMins: 1000,
    aiTokens: '500K',
    channelsOrExtras: '800+ Live TV + 1× Static Anycast IP',
    slaLabel: '99.6% Home Pro Target',
    contractMonths: 0,
    hardwareIncluded: 'Wi-Fi 6E Dual-Bond Router',
    features: ['500 Mbps uncapped FTTH', 'Global Voice/SMS number', '800+ live TV channels', 'Single static Anycast IP'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-Q1000',
    brand: 'AETHER_NET',
    segment: 'CUSTOMER',
    category: 'RESIDENTIAL',
    name: 'SUPER Fibre 1G Quad-Play',
    tagline: '1 Gbps FTTH + Unlimited 5G eSIM + 1,200+ 4K channels.',
    monthlyZar: 1399,
    upfrontDepositZar: 0,
    speedMbps: 1000,
    speedLabel: '1 Gbps FTTH + Unlimited 5G',
    voiceMins: 2500,
    aiTokens: '1M',
    channelsOrExtras: '1,200+ 4K TV + 7-Continent Utility Sync',
    slaLabel: '99.7% Quad-Play Target',
    contractMonths: 0,
    hardwareIncluded: 'Multi-Gig Wi-Fi 7 Ready Gateway',
    features: ['1 Gbps FTTH + Unlimited 5G eSIM', '1,200+ 4K live TV channels', 'Smart Utility Hub (0% customer fee)', 'Zero-contract Quad-Play bundle'],
    popular: true,
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-LEO-HOME',
    brand: 'AETHER_NET',
    segment: 'CUSTOMER',
    category: 'SATELLITE',
    name: 'SUPER LEO Home Anywhere',
    tagline: 'Satellite + 5G multi-orbit bonding for farms, cabins & remote homes.',
    monthlyZar: 1899,
    upfrontDepositZar: 4999,
    speedMbps: 250,
    speedLabel: '250 Mbps LEO + 5G Bond',
    voiceMins: 1000,
    aiTokens: '500K',
    channelsOrExtras: '800+ TV + global roaming eSIM pack',
    slaLabel: '99.5% Multi-Orbit Remote',
    contractMonths: 0,
    hardwareIncluded: 'LEO Dish + Multi-Orbit Bonder (refundable deposit)',
    features: ['Works beyond fibre footprints', 'LEO satellite + 5G automatic bond', '1,000 voice mins + eSIM', '195-country roaming readiness'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },

  // Business / Enterprise (6)
  {
    sku: 'AETHER-BIZ-200',
    brand: 'AETHER_NET',
    segment: 'BUSINESS',
    category: 'SMB_BUSINESS',
    name: 'Business Fibre 200',
    tagline: 'Symmetrical 200 Mbps office link with static IP & 5G failover.',
    monthlyZar: 1499,
    upfrontDepositZar: 999,
    speedMbps: 200,
    speedLabel: '200 Mbps Symmetrical',
    voiceMins: 1500,
    aiTokens: '1M',
    channelsOrExtras: '1× Static IP + 24/7 AI NOC triage',
    slaLabel: '99.8% SMB SLA Target',
    contractMonths: 0,
    hardwareIncluded: 'Business Dual-WAN Failover Router',
    features: ['200 Mbps symmetrical throughput', 'Static IPv4 + IPv6 /56', 'Automatic 5G backup', 'Zero long-term lock-in'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-BIZ-500',
    brand: 'AETHER_NET',
    segment: 'BUSINESS',
    category: 'SMB_BUSINESS',
    name: 'Business Dual-Bond 500',
    tagline: 'Dual-path 500 Mbps bonded fibre + 5G for offices & clinics.',
    monthlyZar: 2499,
    upfrontDepositZar: 1499,
    speedMbps: 500,
    speedLabel: '500 Mbps Dual-Bonded',
    voiceMins: 3000,
    aiTokens: '2M',
    channelsOrExtras: '4× Static IPs + Cloud PBX starter',
    slaLabel: '99.9% Business SLA Target',
    contractMonths: 0,
    hardwareIncluded: 'POF-1 MPTCP Bonding Edge Box',
    features: ['500 Mbps dual-bonded uptime', '<4.2ms failover design target', '3,000 voice mins + 4 static IPs', 'Priority business support line'],
    popular: true,
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-X10G',
    brand: 'AETHER_NET',
    segment: 'BUSINESS',
    category: 'ENTERPRISE',
    name: 'SUPER Hyper-Fibre 10G',
    tagline: '10 Gbps XGS-PON + LEO satellite backup & 5 global numbers.',
    monthlyZar: 3299,
    upfrontDepositZar: 3999,
    speedMbps: 10000,
    speedLabel: '10 Gbps XGS-PON + LEO',
    voiceMins: 5000,
    aiTokens: '5M',
    channelsOrExtras: '1,200+ 4K TV + 5× Global Voice/SMS',
    slaLabel: '99.95% Enterprise SLA Target',
    contractMonths: 0,
    hardwareIncluded: '10G XGS-PON SFP+ Optical Gateway',
    features: ['10 Gbps symmetrical XGS-PON', 'LEO satellite backup link', '5× global Voice/SMS DIDs', 'Enterprise & maritime profile'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-BIZ-1G',
    brand: 'AETHER_NET',
    segment: 'BUSINESS',
    category: 'ENTERPRISE',
    name: 'Dedicated Business 1G',
    tagline: 'Uncontended 1:1 1 Gbps dedicated fibre with dual-orbit failover.',
    monthlyZar: 4499,
    upfrontDepositZar: 2499,
    speedMbps: 1000,
    speedLabel: '1 Gbps Dedicated (1:1)',
    voiceMins: 6000,
    aiTokens: '5M',
    channelsOrExtras: '/29 Static Subnet + BGP prep',
    slaLabel: '99.95% Dedicated SLA',
    contractMonths: 0,
    hardwareIncluded: 'Rackmount 1G/10G Failover Router',
    features: ['1:1 uncontended business bandwidth', '/29 static IP block (5 usable)', '6,000 voice mins + 5M tokens', '4-hour target fault response'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-BIZ-MARITIME',
    brand: 'AETHER_NET',
    segment: 'BUSINESS',
    category: 'MARITIME_REMOTE',
    name: 'Multi-Orbit Maritime & Mining',
    tagline: 'Global LEO + GEO + LTE bonded connectivity for ships & remote sites.',
    monthlyZar: 9999,
    upfrontDepositZar: 14999,
    speedMbps: 500,
    speedLabel: '500 Mbps Multi-Orbit Global',
    voiceMins: 10000,
    aiTokens: '10M',
    channelsOrExtras: '195 countries + ocean corridors + NOC',
    slaLabel: '99.9% Global Remote Target',
    contractMonths: 0,
    hardwareIncluded: 'Marine/Industrial Multi-Orbit Appliance',
    features: ['Seamless LEO/GEO/5G failover', '10,000 global voice mins', 'Remote telemetry + VPN tunnels', '24/7 SwitchCare specialist desk'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
  {
    sku: 'AETHER-BIZ-CARRIER',
    brand: 'AETHER_NET',
    segment: 'BUSINESS',
    category: 'CARRIER_DIA',
    name: 'Carrier 10G DIA + BGP Anycast',
    tagline: 'Flagship dedicated 10G DIA for campuses, data centres & WISPs.',
    monthlyZar: 19999,
    upfrontDepositZar: 24999,
    speedMbps: 10000,
    speedLabel: '10 Gbps DIA + BGP Anycast',
    voiceMins: 30000,
    aiTokens: '25M',
    channelsOrExtras: 'Full BGP peering + 4 PoPs (JNB/LHR/NYC/SIN)',
    slaLabel: '99.99% Carrier SLA Target',
    contractMonths: 0,
    hardwareIncluded: 'Dual-Path 10G Carrier Edge Pair',
    features: ['Dedicated 10G DIA symmetrical', 'BGP Anycast across 4 global PoPs', '30,000 mins + 25M AI tokens', 'DDoS mitigation & dedicated engineer'],
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    requiresEscrowDeposit: true,
  },
];

const directOrderLedger: DirectPlanOrder[] = [];

export function formatZar(amount: number): string {
  return `R${Math.round(amount).toLocaleString('en-ZA')}`;
}

export function convertFromZar(amountZar: number, currency: SupportedCurrency): string {
  const rate = COMMERCE_CURRENCIES[currency] || COMMERCE_CURRENCIES.ZAR;
  if (currency === 'ZAR') return formatZar(amountZar);
  const val = amountZar * rate.zarToUnit;
  const formatted = val < 25 ? val.toFixed(2) : Math.round(val).toLocaleString('en-US');
  return `${rate.symbol}${formatted} EST`;
}

function maskEmail(email: string): string {
  const [local, domain] = email.split('@');
  if (!domain) return '***';
  const head = local.slice(0, Math.min(2, local.length));
  return `${head}***@${domain}`;
}

function resolveCurrency(raw?: string): SupportedCurrency {
  const up = String(raw || 'ZAR').trim().toUpperCase() as SupportedCurrency;
  return Object.prototype.hasOwnProperty.call(COMMERCE_CURRENCIES, up) ? up : 'ZAR';
}

function resolveJurisdiction(raw?: string): { code: string; privacyLaw: string; paymentRail: string } {
  const code = String(raw || 'ZA').trim().toUpperCase();
  if (Object.prototype.hasOwnProperty.call(JURISDICTION_RAILS, code)) {
    return { code, ...JURISDICTION_RAILS[code] };
  }
  return { code: 'GLOBAL', ...JURISDICTION_RAILS.GLOBAL };
}

export function getPlanCatalogSummary() {
  const ic = DIRECT_INTERNET_PLANS.filter((p) => p.brand === 'ILLUMINATED_CONNECT');
  const ae = DIRECT_INTERNET_PLANS.filter((p) => p.brand === 'AETHER_NET');
  return {
    copyright: V60_COPYRIGHT,
    settledRevenueBaseline: 'ACTUAL R0.00',
    pricingStatus: 'BLUEPRINT_PRICING_ESTIMATE',
    contractPolicy: 'ZERO_LONG_TERM_LOCK_IN',
    annualDiscountPct: ANNUAL_DISCOUNT_PCT,
    totalPlans: DIRECT_INTERNET_PLANS.length,
    brands: {
      ILLUMINATED_CONNECT: {
        total: ic.length,
        customer: ic.filter((p) => p.segment === 'CUSTOMER').length,
        business: ic.filter((p) => p.segment === 'BUSINESS').length,
        zeroFreeTiersEnforced: ic.every((p) => p.monthlyZar > 0),
        minMonthlyZar: Math.min(...ic.map((p) => p.monthlyZar)),
        maxMonthlyZar: Math.max(...ic.map((p) => p.monthlyZar)),
      },
      AETHER_NET: {
        total: ae.length,
        customer: ae.filter((p) => p.segment === 'CUSTOMER').length,
        business: ae.filter((p) => p.segment === 'BUSINESS').length,
        minMonthlyZar: Math.min(...ae.map((p) => p.monthlyZar)),
        maxMonthlyZar: Math.max(...ae.map((p) => p.monthlyZar)),
      },
    },
    currencies: Object.values(COMMERCE_CURRENCIES),
    totalOrdersStaged: directOrderLedger.length,
    nonCustodialNotice:
      'Orders are staged non-custodially; paid tiers remain ESCROW_HOLD (HTTP 402) until cleared by an authorized payment rail.',
  };
}

export function filterDirectPlans(query: {
  brand?: string;
  segment?: string;
  category?: string;
  currency?: string;
  q?: string;
}) {
  const brand = String(query.brand || '').trim().toUpperCase();
  const segment = String(query.segment || '').trim().toUpperCase();
  const category = String(query.category || '').trim().toUpperCase();
  const currency = resolveCurrency(query.currency);
  const search = String(query.q || '').trim().toLowerCase();

  const filtered = DIRECT_INTERNET_PLANS.filter((p) => {
    if (brand && brand !== 'ALL' && p.brand !== brand) return false;
    if (segment && segment !== 'ALL' && p.segment !== segment) return false;
    if (category && category !== 'ALL' && p.category !== category) return false;
    if (search) {
      const hay = `${p.sku} ${p.name} ${p.tagline} ${p.speedLabel} ${p.category} ${p.features.join(' ')}`.toLowerCase();
      if (!hay.includes(search)) return false;
    }
    return true;
  });

  return filtered.map((p) => ({
    ...p,
    selectedCurrency: currency,
    monthlyFormatted: convertFromZar(p.monthlyZar, currency),
    annualMonthlyEquivalentFormatted: convertFromZar(Math.round(p.monthlyZar * (1 - ANNUAL_DISCOUNT_PCT / 100)), currency),
    upfrontDepositFormatted: convertFromZar(p.upfrontDepositZar, currency),
  }));
}

export function findDirectPlanBySku(sku: string): DirectInternetPlan | undefined {
  const key = String(sku || '').trim().toUpperCase();
  return DIRECT_INTERNET_PLANS.find((p) => p.sku.toUpperCase() === key);
}

export function createDirectPlanOrder(input: DirectPlanOrderInput):
  | { ok: true; order: DirectPlanOrder }
  | { ok: false; httpStatus: 400 | 404; error: string; message: string } {
  const skuRaw = String(input.sku || '').trim();
  if (!skuRaw) {
    return { ok: false, httpStatus: 400, error: 'Bad Request', message: 'sku is required.' };
  }

  const plan = findDirectPlanBySku(skuRaw);
  if (!plan) {
    return { ok: false, httpStatus: 404, error: 'Not Found', message: `Internet plan SKU '${skuRaw}' not found.` };
  }

  const fullName = String(input.fullName || '').trim();
  const email = String(input.email || '').trim().toLowerCase();
  const phone = String(input.phone || '').trim();
  const installAddress = String(input.installAddress || '').trim();
  const city = String(input.city || '').trim() || 'uMhlanga / Durban';
  const companyName = String(input.companyName || '').trim();

  if (fullName.length < 2) {
    return { ok: false, httpStatus: 400, error: 'Bad Request', message: 'fullName is required (at least 2 characters).' };
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    return { ok: false, httpStatus: 400, error: 'Bad Request', message: 'A valid email address is required.' };
  }
  if (phone.length < 7) {
    return { ok: false, httpStatus: 400, error: 'Bad Request', message: 'A valid contact phone number is required.' };
  }
  if (installAddress.length < 4) {
    return { ok: false, httpStatus: 400, error: 'Bad Request', message: 'installAddress is required for coverage verification.' };
  }
  if (input.consentGiven !== true) {
    return {
      ok: false,
      httpStatus: 400,
      error: 'Consent Required',
      message: 'Explicit POPIA / GDPR opt-in consent (consentGiven: true) is required before staging an order.',
    };
  }

  const combinedText = `${fullName} ${companyName} ${installAddress}`.toLowerCase();
  if (OPT_OUT_WORDS.some((w) => combinedText.includes(w))) {
    return {
      ok: false,
      httpStatus: 400,
      error: 'Opt-Out Honored',
      message: 'Opt-out keyword detected — no order or contact record was stored.',
    };
  }

  const buyerType: PlanSegment = input.buyerType === 'BUSINESS' ? 'BUSINESS' : 'CUSTOMER';
  if (buyerType === 'BUSINESS' && companyName.length < 2) {
    return {
      ok: false,
      httpStatus: 400,
      error: 'Bad Request',
      message: 'companyName is required for Business orders.',
    };
  }

  const qtyRaw = Number(input.quantity ?? 1);
  if (!Number.isInteger(qtyRaw) || qtyRaw < 1 || qtyRaw > 100) {
    return { ok: false, httpStatus: 400, error: 'Bad Request', message: 'quantity must be an integer between 1 and 100.' };
  }

  const billingCycle: BillingCycle = String(input.billingCycle || 'MONTHLY').toUpperCase() === 'ANNUAL' ? 'ANNUAL' : 'MONTHLY';
  const currency = resolveCurrency(input.currency);
  const jurisdiction = resolveJurisdiction(input.countryCode);

  const discountPct = billingCycle === 'ANNUAL' ? ANNUAL_DISCOUNT_PCT : 0;
  const recurringMonths = billingCycle === 'ANNUAL' ? 12 : 1;
  const recurringSubtotalZar = Math.round(plan.monthlyZar * recurringMonths * qtyRaw * (1 - discountPct / 100));
  const upfrontDepositTotalZar = Math.round(plan.upfrontDepositZar * qtyRaw);
  const amountDueNowZar = recurringSubtotalZar + upfrontDepositTotalZar;

  const isFreePlan = plan.monthlyZar === 0 && plan.upfrontDepositZar === 0;
  const isActivatedIntent = isFreePlan || (input.paymentConfirmed === true && Boolean(String(input.paymentReference || '').trim()));

  const prefix = plan.brand === 'ILLUMINATED_CONNECT' ? 'SUC-IC' : 'SUC-AE';
  const orderRef = `${prefix}-${crypto.randomBytes(4).toString('hex').toUpperCase()}`;
  const contactEmailSha256 = crypto.createHash('sha256').update(email).digest('hex');
  const receiptHashSha256 = crypto
    .createHash('sha256')
    .update(`${orderRef}|${plan.sku}|${amountDueNowZar}|${contactEmailSha256}|${billingCycle}|${qtyRaw}`)
    .digest('hex');

  const waMessage = [
    `Hello Switch Universal Group,`,
    `Direct Plan Order: ${orderRef}`,
    `Brand: ${plan.brand === 'ILLUMINATED_CONNECT' ? 'Illuminated-Connect' : 'AETHER-NeT SUPER v8'}`,
    `Plan: ${plan.name} (${plan.sku})`,
    `Buyer: ${buyerType}${companyName ? ` — ${companyName}` : ''}`,
    `Sites/Qty: ${qtyRaw} | Cycle: ${billingCycle}`,
    `City: ${city} (${jurisdiction.code})`,
    `Amount Due Now: ${formatZar(amountDueNowZar)} (${convertFromZar(amountDueNowZar, currency)})`,
    `Status: ${isActivatedIntent ? 'PENDING_ACTIVATION' : 'ESCROW_HOLD (HTTP 402)'}`,
  ].join('\n');

  const order: DirectPlanOrder = {
    orderRef,
    brand: plan.brand,
    sku: plan.sku,
    planName: plan.name,
    segment: plan.segment,
    buyerType,
    buyerDisplayName: fullName,
    ...(companyName ? { companyName } : {}),
    contactEmailMasked: maskEmail(email),
    contactEmailSha256,
    countryCode: jurisdiction.code,
    city,
    billingCycle,
    quantity: qtyRaw,
    currency,
    monthlyUnitZar: plan.monthlyZar,
    annualDiscountPct: discountPct,
    recurringSubtotalZar,
    upfrontDepositTotalZar,
    amountDueNowZar,
    amountDueNowFormatted: formatZar(amountDueNowZar),
    amountDueNowEstimateConverted: convertFromZar(amountDueNowZar, currency),
    paymentRail: jurisdiction.paymentRail,
    privacyLaw: jurisdiction.privacyLaw,
    httpStatus: isActivatedIntent ? 201 : 402,
    status: isActivatedIntent ? 'PENDING_ACTIVATION' : 'ESCROW_HOLD',
    settledRevenueBaseline: 'ACTUAL R0.00',
    receiptHashSha256,
    whatsAppCheckoutUrl: `https://wa.me/${SUPPORT_WA_NUMBER}?text=${encodeURIComponent(waMessage)}`,
    ussdFallback: '*120*789#',
    nonCustodialNotice:
      'Non-custodial order staging only. Live settled revenue remains ACTUAL R0.00 until cleared payment gateway receipts post. No third-party provider coverage is guaranteed until verified.',
    createdAt: new Date().toISOString(),
  };

  directOrderLedger.unshift(order);
  if (directOrderLedger.length > 500) directOrderLedger.pop();

  return { ok: true, order };
}

export function getDirectOrderByRef(orderRef: string): DirectPlanOrder | undefined {
  const key = String(orderRef || '').trim().toUpperCase();
  return directOrderLedger.find((o) => o.orderRef === key);
}

export function listDirectOrders(): DirectPlanOrder[] {
  return [...directOrderLedger];
}
