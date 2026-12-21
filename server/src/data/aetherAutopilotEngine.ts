/**
 * AETHER-NeT SUPER (v7) — Autonomous 12-Stream Revenue & Playbook Engine
 * Switch Universal Group — © 2026 Switch Universal Connect Integrated (Pty) Ltd
 *
 * GOVERNANCE INVARIANT:
 * - All modeled outputs are strictly labeled PROJECTION or ESTIMATE.
 * - actualSettledZar reports verified cleared funds only (0 until live billing keys settle).
 * - Zero custody of customer funds; all utility/payment rails are non-custodial adapters.
 */

import type {
  AetherNetRevenueStream,
  AetherNetAutopilotPlaybook,
  AetherNetSimulationInput,
  AetherNetSimulationResult,
  AetherNetStreamProjection,
  AetherNetForecastPoint,
  AetherNetForecastScenario,
  AetherNetForecastResult,
  AetherNetReadinessReport,
} from '../types/index.js';

export const ZAR_TO_USD_RATE = 1 / 17.49;
export const ZAR_TO_GBP_RATE = 1 / 22.15;

export function buildAetherNetRevenueStreams(): AetherNetRevenueStream[] {
  const stripeReady = Boolean(process.env.STRIPE_WEBHOOK_SECRET);
  const stsReady = Boolean(process.env.AETHER_NET_STS_AGGREGATOR_KEY);
  const resendReady = Boolean(process.env.RESEND_API_KEY);
  const wgReady = Boolean(process.env.AETHER_NET_WIREGUARD_CTRL_URL);

  return [
    {
      id: 'rev-quad-subs',
      streamCode: 'QUAD_PLAY_SUBS',
      name: 'Quad-Play Fibre & 5G Subscriptions',
      category: 'SUBSCRIPTIONS',
      billingCadence: 'Monthly Recurring',
      unitPriceZar: 899,
      targetGrossMarginPct: 48,
      adoptionBasis: '34% paid tier mix across active subscriber base (blended R899 ARPU)',
      automationTrigger: 'Stripe invoice.paid webhook -> WireGuard/eSIM auto-provision',
      settlementRail: 'Stripe / Authorized Card & Instant EFT',
      adapterStatus: stripeReady ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Direct merchant settlement via authorized payment processor.',
    },
    {
      id: 'rev-sts-rebate',
      streamCode: 'STS_UTILITY_REBATE',
      name: '7-Continent STS Utility Rebates (2.5%)',
      category: 'UTILITIES',
      billingCadence: 'Per Token / Real-Time',
      unitPriceZar: 2.5,
      targetGrossMarginPct: 92,
      adoptionBasis: '2.5% projected merchant rebate on monthly household utility spend (0% customer fee)',
      automationTrigger: 'Authorized STS aggregator vending webhook reconciliation',
      settlementRail: 'Authorized STS Utility Aggregators (Non-Custodial)',
      adapterStatus: stsReady ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Switch Universal does not hold utility float or issue STS tokens directly.',
    },
    {
      id: 'rev-fast-tv',
      streamCode: 'FAST_TV_ADS',
      name: 'FAST TV Programmatic Ad Yield (SSAI)',
      category: 'ADS_AND_MESH',
      billingCadence: 'Daily CPM Auction',
      unitPriceZar: 54,
      targetGrossMarginPct: 84,
      adoptionBasis: 'Dynamic ad insertion CPM share across 500–1,200+ free/bundled channels',
      automationTrigger: 'Server-side ad insertion (SSAI) fill-rate & impression settlement',
      settlementRail: 'Programmatic SSP Payouts',
      adapterStatus: 'ARCHITECTURE_SPEC',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Revenue share calculated solely on verified SSP impression reports.',
    },
    {
      id: 'rev-mesh-arb',
      streamCode: 'MESH_BANDWIDTH_ARB',
      name: 'Community Mesh & Wholesale eSIM Pool',
      category: 'ADS_AND_MESH',
      billingCadence: 'Usage-Based',
      unitPriceZar: 38,
      targetGrossMarginPct: 71,
      adoptionBasis: '5GB free credit per 20GB shared; surplus wholesale bandwidth monetization',
      automationTrigger: 'SUPER-OS MPTCP node telemetry & quota metering job',
      settlementRail: 'Wholesale Carrier Offset / Stripe',
      adapterStatus: wgReady ? 'ADAPTER_READY' : 'ARCHITECTURE_SPEC',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Peer credits are non-transferable service rebates, not stored value/currency.',
    },
    {
      id: 'rev-anycast-ip',
      streamCode: 'ANYCAST_IP_DDOS',
      name: 'Static Anycast IP & DDoS Shield Add-On',
      category: 'ENTERPRISE',
      billingCadence: 'Monthly Recurring',
      unitPriceZar: 149,
      targetGrossMarginPct: 86,
      adoptionBasis: '18% add-on attach rate across JNB-01, LHR-01, NYC-01, SIN-01 PoPs',
      automationTrigger: 'BIRD2 BGP / WireGuard tunnel policy activation on paid add-on',
      settlementRail: 'Stripe Subscriptions Add-On',
      adapterStatus: wgReady ? 'ADAPTER_READY' : 'ARCHITECTURE_SPEC',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Pure SaaS/network orchestration fee.',
    },
    {
      id: 'rev-global-did',
      streamCode: 'GLOBAL_VOICE_DID',
      name: 'Global Voice/SMS Virtual Numbers (+27/+44/+1)',
      category: 'SUBSCRIPTIONS',
      billingCadence: 'Monthly + Per-Minute',
      unitPriceZar: 119,
      targetGrossMarginPct: 68,
      adoptionBasis: '22% subscriber attach rate for multi-country virtual DID packs',
      automationTrigger: 'Authorized VoIP carrier API provisioning upon subscription clearance',
      settlementRail: 'Carrier Wholesale + Stripe Billing',
      adapterStatus: 'BLOCKED_CREDENTIALS_REQUIRED',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Delivered exclusively via licensed telecom/SIP trunk partners.',
    },
    {
      id: 'rev-leo-standby',
      streamCode: 'LEO_STANDBY_FAILOVER',
      name: 'LEO Satellite Cold-Standby SLA Retainer',
      category: 'ENTERPRISE',
      billingCadence: 'Monthly Recurring',
      unitPriceZar: 399,
      targetGrossMarginPct: 62,
      adoptionBasis: '8% enterprise/maritime attach rate with Starlink/OneWeb backup routing',
      automationTrigger: 'Automatic failover telemetry health monitor + monthly SLA billing',
      settlementRail: 'Enterprise Invoice / Stripe',
      adapterStatus: 'ARCHITECTURE_SPEC',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Reseller orchestration layer; hardware billed at cost or client-funded.',
    },
    {
      id: 'rev-vno-whitelabel',
      streamCode: 'VNO_WHITE_LABEL_LIC',
      name: 'White-Label VNO & SUPER-OS Platform License',
      category: 'ENTERPRISE',
      billingCadence: 'Monthly SaaS + Rev Share',
      unitPriceZar: 4999,
      targetGrossMarginPct: 91,
      adoptionBasis: 'Per B2B tenant licensing SUPER-OS, Utility Hub & 15 AI Specialists',
      automationTrigger: 'Multi-tenant RBAC workspace provisioning + metered billing close',
      settlementRail: 'B2B Debit / EFT / Stripe',
      adapterStatus: stripeReady ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Pure B2B software licensing with tenant isolation.',
    },
    {
      id: 'rev-cross-sell',
      streamCode: 'GROUP_CROSS_SELL_REF',
      name: 'Group Referral Flywheel (Wealth / Voyage / List)',
      category: 'COMMERCE_REFERRALS',
      billingCadence: 'Per Qualified Referral',
      unitPriceZar: 175,
      targetGrossMarginPct: 95,
      adoptionBasis: '6% monthly active users consenting to partner referrals (POPIA/GDPR)',
      automationTrigger: 'Affirmative consent capture -> Partner webhook handover',
      settlementRail: 'Authorized Partner Commission Reconciliation',
      adapterStatus: 'ADAPTER_READY',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Strictly consent-based referral; zero financial/insurance issuance.',
    },
    {
      id: 'rev-switchgpt-api',
      streamCode: 'SWITCHGPT_AI_MARGIN',
      name: 'SwitchGPT Multi-Model Token Gateway Margin',
      category: 'AI_AND_API',
      billingCadence: 'Metered Monthly',
      unitPriceZar: 49,
      targetGrossMarginPct: 64,
      adoptionBasis: '14% paid pro users + B2B tenant overage pools (Gemini + Open-Weight)',
      automationTrigger: 'Atomic token reservation & billing-period close job',
      settlementRail: 'SwitchGPT Enterprise Billing',
      adapterStatus: process.env.GEMINI_API_KEY ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Upstream API keys remain strictly server-side.',
    },
    {
      id: 'rev-winback-ai',
      streamCode: 'CHURN_WINBACK_AUTO',
      name: 'Automated Churn Recovery (30% Win-Back)',
      category: 'SUBSCRIPTIONS',
      billingCadence: 'Recovered Monthly Recurring',
      unitPriceZar: 629,
      targetGrossMarginPct: 45,
      adoptionBasis: '2.5% monthly churn pool with 28% modeled recovery via PHOENIX-WINBACK AI',
      automationTrigger: 'Stripe customer.subscription.deleted -> Resend 30% win-back cadence',
      settlementRail: 'Stripe Reactivation Checkout',
      adapterStatus: resendReady && stripeReady ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Requires affirmative customer opt-in for promotional reactivation emails.',
    },
    {
      id: 'rev-iot-roaming',
      streamCode: 'IOT_MULTI_IMSI_POOL',
      name: 'IoT, Fleet & Maritime Multi-IMSI Data Pools',
      category: 'ENTERPRISE',
      billingCadence: 'Monthly Pooled Usage',
      unitPriceZar: 1299,
      targetGrossMarginPct: 58,
      adoptionBasis: 'Avg 0.45 pooled SIM packs per B2B tenant across 800+ mobile networks',
      automationTrigger: 'GSMA eSIM SM-DP+ pool threshold alert & auto top-up intent',
      settlementRail: 'B2B Invoice / Authorized Payment Rail',
      adapterStatus: 'ARCHITECTURE_SPEC',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Wholesale connectivity orchestration via licensed mobile partners.',
    },
    {
      id: 'rev-dns-shield',
      streamCode: 'CYBER_DNS_SHIELD',
      name: 'Zero-Trust DNS & Family Cyber Shield',
      category: 'SUBSCRIPTIONS',
      billingCadence: 'Monthly Recurring',
      unitPriceZar: 59,
      targetGrossMarginPct: 93,
      adoptionBasis: '26% subscriber attach rate for WireGuard encrypted DNS threat filtering',
      automationTrigger: 'Active DNS policy flag toggled on subscriber WireGuard peer',
      settlementRail: 'Stripe Subscriptions Add-On',
      adapterStatus: wgReady ? 'ADAPTER_READY' : 'ARCHITECTURE_SPEC',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Pure software security policy subscription.',
    },
    {
      id: 'rev-travel-esim',
      streamCode: 'TRAVEL_ESIM_AFFILIATE',
      name: 'Global Travel eSIM Instant Checkout (195 Countries)',
      category: 'COMMERCE_REFERRALS',
      billingCadence: 'Per Roaming Pack',
      unitPriceZar: 249,
      targetGrossMarginPct: 38,
      adoptionBasis: '9% monthly active user travel pack purchase via authorized eSIM aggregator',
      automationTrigger: 'SwitchVoyage itinerary trigger -> HTTP 402 eSIM QR fulfillment',
      settlementRail: 'Authorized Wholesale eSIM Aggregator',
      adapterStatus: 'BLOCKED_CREDENTIALS_REQUIRED',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Instant pass-through fulfillment via licensed eSIM roaming wholesalers.',
    },
    {
      id: 'rev-edge-cdn',
      streamCode: 'EDGE_CDN_COMPUTE',
      name: 'Edge PoP CDN & Cache Offload SaaS',
      category: 'ENTERPRISE',
      billingCadence: 'Metered Per TB',
      unitPriceZar: 890,
      targetGrossMarginPct: 79,
      adoptionBasis: 'Avg 1.1 TB regional cache offload packs per B2B tenant across 4 PoPs',
      automationTrigger: 'Nginx/Caddy edge bandwidth metering webhook per PoP',
      settlementRail: 'B2B Invoice / Stripe Metered Billing',
      adapterStatus: 'ARCHITECTURE_SPEC',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Infrastructure caching service billed post-metering.',
    },
    {
      id: 'rev-cpe-ref',
      streamCode: 'DEVICE_FINANCE_REF',
      name: 'Wi-Fi 7 / OpenWrt Router Hardware Referral',
      category: 'COMMERCE_REFERRALS',
      billingCadence: 'Per Shipped Unit',
      unitPriceZar: 220,
      targetGrossMarginPct: 96,
      adoptionBasis: '3.5% monthly subscriber CPE upgrade affiliate fee via hardware distributors',
      automationTrigger: 'Approved hardware order webhook from authorized retail partner',
      settlementRail: 'Authorized Distributor Affiliate Commission',
      adapterStatus: 'ADAPTER_READY',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'No device lending or inventory custody; affiliate referral fee only.',
    },
    {
      id: 'rev-data-insights',
      streamCode: 'DATA_INSIGHTS_ANON',
      name: 'POPIA-Safe Network Latency Index API',
      category: 'AI_AND_API',
      billingCadence: 'Monthly B2B API License',
      unitPriceZar: 2999,
      targetGrossMarginPct: 94,
      adoptionBasis: 'K-anonymized regional ISP/QoE benchmark subscriptions (0.15x B2B tenants)',
      automationTrigger: 'Monthly API key quota metering & automated report PDF generation',
      settlementRail: 'B2B SaaS Subscription Invoice',
      adapterStatus: 'ADAPTER_READY',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Strictly aggregated & k-anonymized telemetry; zero personal data sold.',
    },
    {
      id: 'rev-installer-leads',
      streamCode: 'MARKETPLACE_LISTING_FEE',
      name: 'SwitchList Verified Installer Lead Auctions',
      category: 'COMMERCE_REFERRALS',
      billingCadence: 'Per Qualified Lead',
      unitPriceZar: 95,
      targetGrossMarginPct: 91,
      adoptionBasis: '4% new signups & upgrades matched to verified local fibre/Wi-Fi technicians',
      automationTrigger: 'Consent-verified lead match routed via SwitchList Universal API',
      settlementRail: 'Authorized Merchant Lead-Fee Reconciliation',
      adapterStatus: 'ADAPTER_READY',
      metricLabel: 'PROJECTION',
      nonCustodialNote: 'Lead introduction fee only; installation contract is direct with merchant.',
    },
  ];
}

export function createDefaultAutopilotPlaybooks(): AetherNetAutopilotPlaybook[] {
  return [
    {
      id: 'pb-free-upsell',
      playbookCode: 'FREE_TO_PAID_UPSELL',
      name: 'Free Mesh -> Fibre 500 Auto-Upsell',
      triggerEvent: 'free_tier.monthly_usage_gb >= 40 OR speed_throttle_hits >= 3',
      automatedAction: 'Present personalized Fibre 500 / 1G Quad-Play zero-contract upgrade offer with HTTP 402 checkout link.',
      aiSpecialistCode: 'TURBO-UPSELL AI',
      requiredSecret: 'STRIPE_SECRET_KEY',
      isEnabled: true,
      dryRunCount: 0,
      estimatedLiftPct: 14.5,
      metricLabel: 'PROJECTION',
      executionStatus: process.env.STRIPE_SECRET_KEY ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
    },
    {
      id: 'pb-churn-winback',
      playbookCode: 'CHURN_WINBACK_30',
      name: '30% Automated Win-Back Sequence',
      triggerEvent: 'stripe.customer.subscription.deleted',
      automatedAction: 'Cleanup referral attribution + queue Day 1 / Day 7 / Day 21 win-back email drafts via Resend.',
      aiSpecialistCode: 'PHOENIX-WINBACK AI',
      requiredSecret: 'RESEND_API_KEY',
      isEnabled: true,
      dryRunCount: 0,
      estimatedLiftPct: 28.0,
      metricLabel: 'PROJECTION',
      executionStatus: process.env.RESEND_API_KEY ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
    },
    {
      id: 'pb-utility-nudge',
      playbookCode: 'UTILITY_REPEAT_REMINDER',
      name: 'Smart Prepaid Utility Restock Trigger',
      triggerEvent: 'utility_order.days_since_last_token >= 25',
      automatedAction: 'Send 0%-fee STS meter reminder with non-custodial one-tap payment intent (2.5% projected rebate).',
      aiSpecialistCode: 'UTILITY-YIELD AI',
      requiredSecret: 'AETHER_NET_STS_AGGREGATOR_KEY',
      isEnabled: true,
      dryRunCount: 0,
      estimatedLiftPct: 19.0,
      metricLabel: 'PROJECTION',
      executionStatus: process.env.AETHER_NET_STS_AGGREGATOR_KEY ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
    },
    {
      id: 'pb-failover-upsell',
      playbookCode: 'BGP_FAILOVER_ENTERPRISE_LEAD',
      name: 'WAN Drop -> LEO Standby SLA Offer',
      triggerEvent: 'super_os.primary_link_flaps >= 2_in_7d',
      automatedAction: 'Route high-intent account to B2B-TITAN AI for LEO Satellite cold-standby + Static Anycast IP quote.',
      aiSpecialistCode: 'B2B-TITAN AI',
      requiredSecret: 'AETHER_NET_WIREGUARD_CTRL_URL',
      isEnabled: true,
      dryRunCount: 0,
      estimatedLiftPct: 11.2,
      metricLabel: 'PROJECTION',
      executionStatus: 'ARCHITECTURE_SPEC',
    },
    {
      id: 'pb-partner-accel',
      playbookCode: 'PARTNER_TIER_ACCELERATOR',
      name: '90-Day Partner Viral Tier Unlock',
      triggerEvent: 'partner.attributed_paid_subs >= 10_within_90d',
      automatedAction: 'Upgrade partner recurring commission rate tier (15% -> 20% ESTIMATE) and alert PARTNER-FORGE AI.',
      aiSpecialistCode: 'PARTNER-FORGE AI',
      requiredSecret: 'STRIPE_WEBHOOK_SECRET',
      isEnabled: true,
      dryRunCount: 0,
      estimatedLiftPct: 22.0,
      metricLabel: 'PROJECTION',
      executionStatus: process.env.STRIPE_WEBHOOK_SECRET ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
    },
    {
      id: 'pb-quota-upgrade',
      playbookCode: 'QUOTA_OVERAGE_UPGRADE',
      name: 'SwitchGPT 80% Quota Auto-Scale Prompt',
      triggerEvent: 'switchgpt.tenant_tokens_pct >= 80',
      automatedAction: 'Offer automated step-up from COMMUNITY_FREE -> PRO_RESEARCHER or ENTERPRISE_CORE plan tier.',
      aiSpecialistCode: 'MARGIN-GUARD AI',
      requiredSecret: 'GEMINI_API_KEY',
      isEnabled: false,
      dryRunCount: 0,
      estimatedLiftPct: 9.8,
      metricLabel: 'PROJECTION',
      executionStatus: process.env.GEMINI_API_KEY ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
    },
    {
      id: 'pb-travel-esim',
      playbookCode: 'TRAVEL_ESIM_ROAMING_NUDGE',
      name: 'Travel Itinerary -> eSIM Pack Offer',
      triggerEvent: 'switchvoyage.upcoming_trip_days <= 3 OR foreign_ip_detected',
      automatedAction: 'Present destination eSIM pass with one-tap non-custodial HTTP 402 checkout.',
      aiSpecialistCode: 'ROAM-SCOUT AI',
      requiredSecret: 'STRIPE_SECRET_KEY',
      isEnabled: true,
      dryRunCount: 0,
      estimatedLiftPct: 16.4,
      metricLabel: 'PROJECTION',
      executionStatus: process.env.STRIPE_SECRET_KEY ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
    },
    {
      id: 'pb-dns-bundle',
      playbookCode: 'DNS_SHIELD_BUNDLE_UPSELL',
      name: 'High Threat Blocks -> DNS Shield Add-On',
      triggerEvent: 'super_os.blocked_trackers_7d >= 250',
      automatedAction: 'Send security digest recommending Zero-Trust DNS & Family Shield (R59/mo ESTIMATE).',
      aiSpecialistCode: 'AEGIS-CYBER AI',
      requiredSecret: 'AETHER_NET_WIREGUARD_CTRL_URL',
      isEnabled: true,
      dryRunCount: 0,
      estimatedLiftPct: 18.2,
      metricLabel: 'PROJECTION',
      executionStatus: process.env.AETHER_NET_WIREGUARD_CTRL_URL ? 'ADAPTER_READY' : 'ARCHITECTURE_SPEC',
    },
    {
      id: 'pb-edge-cdn',
      playbookCode: 'EDGE_CDN_TENANT_OFFER',
      name: 'B2B Traffic Spike -> Edge CDN Offload',
      triggerEvent: 'tenant.monthly_egress_gb >= 800',
      automatedAction: 'Stage regional cache offload quote across JNB-01/LHR-01/NYC-01/SIN-01 PoPs.',
      aiSpecialistCode: 'B2B-TITAN AI',
      requiredSecret: 'RESEND_API_KEY',
      isEnabled: false,
      dryRunCount: 0,
      estimatedLiftPct: 13.7,
      metricLabel: 'PROJECTION',
      executionStatus: process.env.RESEND_API_KEY ? 'ADAPTER_READY' : 'BLOCKED_CREDENTIALS_REQUIRED',
    },
  ];
}

export function simulateAetherNetRevenue(
  rawInput: Partial<AetherNetSimulationInput>
): AetherNetSimulationResult {
  const activeSubscribers = Math.max(0, Math.min(1_000_000, Math.round(rawInput.activeSubscribers ?? 2500)));
  const avgUtilitySpendZar = Math.max(0, Math.min(50_000, Number(rawInput.avgUtilitySpendZar ?? 1200)));
  const b2bTenants = Math.max(0, Math.min(10_000, Math.round(rawInput.b2bTenants ?? 12)));
  const activePartners = Math.max(0, Math.min(50_000, Math.round(rawInput.activePartners ?? 60)));
  const fastTvDailyHours = Math.max(0, Math.min(16, Number(rawInput.fastTvDailyHours ?? 2.2)));
  const currency: 'ZAR' | 'USD' | 'GBP' =
    rawInput.currency === 'USD' || rawInput.currency === 'GBP' ? rawInput.currency : 'ZAR';

  const rate = currency === 'USD' ? ZAR_TO_USD_RATE : currency === 'GBP' ? ZAR_TO_GBP_RATE : 1;

  const streamDefs = buildAetherNetRevenueStreams();

  const rawMonthlyZar: Record<string, number> = {
    QUAD_PLAY_SUBS: activeSubscribers * 0.34 * 899,
    STS_UTILITY_REBATE: activeSubscribers * 0.65 * avgUtilitySpendZar * 0.025,
    FAST_TV_ADS: activeSubscribers * 0.8 * fastTvDailyHours * 30 * 0.85,
    MESH_BANDWIDTH_ARB: activeSubscribers * 0.55 * 38,
    ANYCAST_IP_DDOS: activeSubscribers * 0.18 * 149,
    GLOBAL_VOICE_DID: activeSubscribers * 0.22 * 119,
    LEO_STANDBY_FAILOVER: activeSubscribers * 0.08 * 399,
    VNO_WHITE_LABEL_LIC: b2bTenants * 4999,
    GROUP_CROSS_SELL_REF: (activeSubscribers * 0.06 + activePartners * 0.8) * 175,
    SWITCHGPT_AI_MARGIN: activeSubscribers * 0.14 * 49 + b2bTenants * 650,
    CHURN_WINBACK_AUTO: activeSubscribers * 0.025 * 0.28 * 629,
    IOT_MULTI_IMSI_POOL: b2bTenants * 0.45 * 1299,
    CYBER_DNS_SHIELD: activeSubscribers * 0.26 * 59,
    TRAVEL_ESIM_AFFILIATE: activeSubscribers * 0.09 * 249,
    EDGE_CDN_COMPUTE: b2bTenants * 1.1 * 890,
    DEVICE_FINANCE_REF: activeSubscribers * 0.035 * 220,
    DATA_INSIGHTS_ANON: b2bTenants * 0.15 * 2999,
    MARKETPLACE_LISTING_FEE: activeSubscribers * 0.04 * 95,
  };

  const totalMrrZar = Object.values(rawMonthlyZar).reduce((sum, v) => sum + v, 0);

  const streams: AetherNetStreamProjection[] = streamDefs.map((def) => {
    const monthlyZar = Number((rawMonthlyZar[def.streamCode] ?? 0).toFixed(2));
    const grossProfitZar = Number(((monthlyZar * def.targetGrossMarginPct) / 100).toFixed(2));
    const sharePct = totalMrrZar > 0 ? Number(((monthlyZar / totalMrrZar) * 100).toFixed(1)) : 0;
    return {
      streamCode: def.streamCode,
      name: def.name,
      category: def.category,
      monthlyZar,
      monthlyDisplay: Number((monthlyZar * rate).toFixed(2)),
      grossProfitZar,
      sharePct,
      targetGrossMarginPct: def.targetGrossMarginPct,
      metricLabel: 'PROJECTION',
    };
  });

  const projectedMrrZar = Number(totalMrrZar.toFixed(2));
  const projectedArrZar = Number((projectedMrrZar * 12).toFixed(2));
  const projectedGrossProfitMonthlyZar = Number(
    streams.reduce((s, x) => s + x.grossProfitZar, 0).toFixed(2)
  );
  const blendedGrossMarginPct =
    projectedMrrZar > 0 ? Number(((projectedGrossProfitMonthlyZar / projectedMrrZar) * 100).toFixed(1)) : 0;
  const blendedArpuZar =
    activeSubscribers > 0 ? Number((projectedMrrZar / activeSubscribers).toFixed(2)) : 0;

  return {
    currency,
    exchangeRateFromZar: Number(rate.toFixed(6)),
    inputs: {
      activeSubscribers,
      avgUtilitySpendZar,
      b2bTenants,
      activePartners,
      fastTvDailyHours,
      currency,
    },
    projectedMrrZar,
    projectedMrrDisplay: Number((projectedMrrZar * rate).toFixed(2)),
    projectedArrZar,
    projectedArrDisplay: Number((projectedArrZar * rate).toFixed(2)),
    projectedGrossProfitMonthlyZar,
    blendedGrossMarginPct,
    blendedArpuZar,
    blendedArpuDisplay: Number((blendedArpuZar * rate).toFixed(2)),
    actualSettledZar: 0,
    actualMetricLabel: 'ACTUAL',
    projectionMetricLabel: 'PROJECTION',
    streams: streams.sort((a, b) => b.monthlyZar - a.monthlyZar),
    complianceNotice:
      'All modeled revenues are PROJECTION figures for planning only. ACTUAL settled revenue remains R0.00 until live payment/aggregator webhooks clear.',
    generatedAt: new Date().toISOString(),
  };
}

export function forecastAetherNet12Months(
  rawInput: Partial<AetherNetSimulationInput>
): AetherNetForecastResult {
  const baseSim = simulateAetherNetRevenue(rawInput);
  const currency = baseSim.currency;
  const rate = baseSim.exchangeRateFromZar;

  const scenarioConfigs: Array<{
    scenario: 'CONSERVATIVE' | 'BASE' | 'HYPERGROWTH';
    monthlyGrowthRatePct: number;
    monthlyChurnRatePct: number;
    b2bGrowthRatePct: number;
  }> = [
    { scenario: 'CONSERVATIVE', monthlyGrowthRatePct: 6, monthlyChurnRatePct: 3.2, b2bGrowthRatePct: 4 },
    { scenario: 'BASE', monthlyGrowthRatePct: 12, monthlyChurnRatePct: 2.5, b2bGrowthRatePct: 9 },
    { scenario: 'HYPERGROWTH', monthlyGrowthRatePct: 22, monthlyChurnRatePct: 1.9, b2bGrowthRatePct: 16 },
  ];

  const scenarios: AetherNetForecastScenario[] = scenarioConfigs.map((cfg) => {
    const netSubFactor = 1 + (cfg.monthlyGrowthRatePct - cfg.monthlyChurnRatePct) / 100;
    const b2bFactor = 1 + cfg.b2bGrowthRatePct / 100;
    let subs = baseSim.inputs.activeSubscribers;
    let b2b = baseSim.inputs.b2bTenants;
    let partners = baseSim.inputs.activePartners;
    let cumulativeZar = 0;

    const points: AetherNetForecastPoint[] = [];
    for (let m = 1; m <= 12; m++) {
      if (m > 1) {
        subs = Math.round(subs * netSubFactor);
        b2b = Math.round(b2b * b2bFactor);
        partners = Math.round(partners * (1 + (cfg.monthlyGrowthRatePct * 0.65) / 100));
      }
      const mSim = simulateAetherNetRevenue({
        ...baseSim.inputs,
        activeSubscribers: subs,
        b2bTenants: b2b,
        activePartners: partners,
      });
      cumulativeZar = Number((cumulativeZar + mSim.projectedMrrZar).toFixed(2));
      points.push({
        month: m,
        subscribers: subs,
        mrrZar: mSim.projectedMrrZar,
        mrrDisplay: Number((mSim.projectedMrrZar * rate).toFixed(2)),
        cumulativeZar,
        cumulativeDisplay: Number((cumulativeZar * rate).toFixed(2)),
        metricLabel: 'PROJECTION',
      });
    }

    const last = points[points.length - 1];
    return {
      scenario: cfg.scenario,
      monthlyGrowthRatePct: cfg.monthlyGrowthRatePct,
      monthlyChurnRatePct: cfg.monthlyChurnRatePct,
      month12MrrZar: last.mrrZar,
      month12MrrDisplay: last.mrrDisplay,
      cumulative12mZar: last.cumulativeZar,
      cumulative12mDisplay: last.cumulativeDisplay,
      points,
    };
  });

  return {
    currency,
    baseInput: baseSim.inputs,
    scenarios,
    actualSettledZar: 0,
    actualMetricLabel: 'ACTUAL',
    projectionMetricLabel: 'PROJECTION',
    complianceNotice:
      '12-month cohort trajectories are modeled PROJECTION curves only; ACTUAL settled revenue remains R0.00 until live webhooks clear.',
    generatedAt: new Date().toISOString(),
  };
}

export function buildAetherNetReadinessReport(
  playbooks: AetherNetAutopilotPlaybook[]
): AetherNetReadinessReport {
  const streams = buildAetherNetRevenueStreams();
  const adapterReadyCount = streams.filter((s) => s.adapterStatus === 'ADAPTER_READY').length;
  const blockedCredentialsCount = streams.filter(
    (s) => s.adapterStatus === 'BLOCKED_CREDENTIALS_REQUIRED'
  ).length;
  const architectureSpecCount = streams.filter((s) => s.adapterStatus === 'ARCHITECTURE_SPEC').length;
  const readinessScorePct =
    streams.length > 0 ? Number(((adapterReadyCount / streams.length) * 100).toFixed(1)) : 0;

  const envCheckMap: Array<[string, string | undefined]> = [
    ['STRIPE_SECRET_KEY', process.env.STRIPE_SECRET_KEY],
    ['STRIPE_WEBHOOK_SECRET', process.env.STRIPE_WEBHOOK_SECRET],
    ['RESEND_API_KEY', process.env.RESEND_API_KEY],
    ['AETHER_NET_STS_AGGREGATOR_KEY', process.env.AETHER_NET_STS_AGGREGATOR_KEY],
    ['AETHER_NET_WIREGUARD_CTRL_URL', process.env.AETHER_NET_WIREGUARD_CTRL_URL],
    ['GEMINI_API_KEY', process.env.GEMINI_API_KEY],
  ];
  const missingEnvSecrets = envCheckMap.filter(([, val]) => !val).map(([key]) => key);

  return {
    totalStreams: streams.length,
    adapterReadyCount,
    blockedCredentialsCount,
    architectureSpecCount,
    readinessScorePct,
    activePlaybooksCount: playbooks.filter((p) => p.isEnabled).length,
    totalPlaybooksCount: playbooks.length,
    missingEnvSecrets,
    actualSettledZar: 0,
    actualMetricLabel: 'ACTUAL',
    metricLabel: 'ESTIMATE',
    generatedAt: new Date().toISOString(),
  };
}

export function exportAetherNetStreamsCsv(
  rawInput: Partial<AetherNetSimulationInput>
): string {
  const sim = simulateAetherNetRevenue(rawInput);
  const header = [
    'stream_code',
    'name',
    'category',
    'monthly_zar_projection',
    `monthly_${sim.currency.toLowerCase()}_projection`,
    'gross_profit_zar_projection',
    'share_pct',
    'target_gross_margin_pct',
    'metric_label',
    'actual_settled_zar',
  ].join(',');

  const rows = sim.streams.map((s) => {
    const escapedName = `"${s.name.replace(/"/g, '""')}"`;
    return [
      s.streamCode,
      escapedName,
      s.category,
      s.monthlyZar.toFixed(2),
      s.monthlyDisplay.toFixed(2),
      s.grossProfitZar.toFixed(2),
      s.sharePct.toFixed(1),
      s.targetGrossMarginPct.toFixed(1),
      s.metricLabel,
      '0.00',
    ].join(',');
  });

  return [header, ...rows].join('\n');
}

