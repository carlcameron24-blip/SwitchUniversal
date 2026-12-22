/**
 * SWITCH UNIVERSAL GROUP — ILLUMINATED-CONNECT SOVEREIGN MASTER OS v6.0 API
 * Exposes global jurisdiction compliance policies, 17-SKU service catalog,
 * multi-language opt-out consent vault check, and HTTP 402 ESCROW_HOLD activation gate.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import type { FastifyPluginAsync } from 'fastify';
import { createHash } from 'node:crypto';

export interface GlobalCountryPolicy {
  code: string;
  region: string;
  privacyLaw: string;
  telecomLaw: string;
  tz: string;
  ismBandMhz: number;
  currency: string;
  paymentRail: string;
  aiDisclosure: string;
}

export interface SovereignSkuItem {
  sku: string;
  group: 'BPO' | 'HOME_MESH' | 'WHOLESALE' | 'COMMERCIAL' | 'PARTNER';
  monthlyZar: number;
  upfrontZar: number;
  symMbps: number;
  mins: number;
  tokens: number;
}

const EU_MEMBER_CODES = new Set(['DE', 'FR', 'NL', 'ES', 'IT', 'IE', 'PT', 'BE', 'SE', 'PL', 'AT', 'GR']);

const OPT_OUT_WORDS = ['stop', 'unsubscribe', 'opt out', 'opt-out', 'pare', 'arreter', 'stopp'];

const DEFAULT_GLOBAL_POLICY: GlobalCountryPolicy = {
  code: 'GLOBAL',
  region: 'International (195+ Countries)',
  privacyLaw: 'ISO-27001 / GDPR-Equivalent Cross-Border Standard',
  telecomLaw: 'ITU-R License-Exempt 2.4/5.8/60 GHz & Optical Li-Fi',
  tz: 'UTC',
  ismBandMhz: 2400,
  currency: 'USD',
  paymentRail: 'Stripe Global / Card',
  aiDisclosure: 'Connected to Illuminated-Connect AI-assisted global service.',
};

const GLOBAL_COUNTRY_POLICIES: Record<string, GlobalCountryPolicy> = {
  ZA: {
    code: 'ZA',
    region: 'South Africa',
    privacyLaw: 'POPIA (Act 4 of 2013)',
    telecomLaw: 'POPIA Section 69 Opt-In & ICASA Type-Approved',
    tz: 'Africa/Johannesburg',
    ismBandMhz: 868,
    currency: 'ZAR',
    paymentRail: 'Paystack / Ozow Instant EFT (Zero Chargeback)',
    aiDisclosure: 'Illuminated-Connect AI-assisted desk compliant with POPIA.',
  },
  GB: {
    code: 'GB',
    region: 'United Kingdom',
    privacyLaw: 'UK GDPR & Data Protection Act 2018',
    telecomLaw: 'PECR & Ofcom License-Exempt SRD',
    tz: 'Europe/London',
    ismBandMhz: 868,
    currency: 'GBP',
    paymentRail: 'Stripe UK / Faster Payments',
    aiDisclosure: 'Illuminated-Connect AI-assisted specialist compliant with UK GDPR.',
  },
  EU: {
    code: 'EU',
    region: 'European Union (GDPR / EU AI Act)',
    privacyLaw: 'EU GDPR (Auto-SCCs Attached)',
    telecomLaw: 'EU ePrivacy, EU AI Act Art. 50 & ETSI/CE',
    tz: 'Europe/Berlin',
    ismBandMhz: 868,
    currency: 'EUR',
    paymentRail: 'Stripe SEPA / Card',
    aiDisclosure: 'Transparency Notice (EU AI Act): You are interacting with an AI-assisted agent.',
  },
  US: {
    code: 'US',
    region: 'United States',
    privacyLaw: 'CCPA / CPRA & State Privacy Laws',
    telecomLaw: 'TCPA, FCC AI Voice Rule & FCC Part 15',
    tz: 'America/New_York',
    ismBandMhz: 915,
    currency: 'USD',
    paymentRail: 'Stripe US / ACH / Link',
    aiDisclosure: 'Illuminated-Connect AI-assisted call/chat compliant with FCC & TCPA.',
  },
  AE: {
    code: 'AE',
    region: 'UAE & GCC',
    privacyLaw: 'UAE Federal Decree-Law No. 45 (PDPL)',
    telecomLaw: 'TDRA Regulations & License-Exempt ISM',
    tz: 'Asia/Dubai',
    ismBandMhz: 868,
    currency: 'AED',
    paymentRail: 'Stripe GCC / Card',
    aiDisclosure: 'Illuminated-Connect AI Concierge compliant with UAE PDPL.',
  },
  NG: {
    code: 'NG',
    region: 'Nigeria',
    privacyLaw: 'Nigeria Data Protection Act (NDPA/NDPR)',
    telecomLaw: 'NCC DND Compliance & Type-Approved ISM',
    tz: 'Africa/Lagos',
    ismBandMhz: 868,
    currency: 'NGN',
    paymentRail: 'Paystack NGN Instant Transfer',
    aiDisclosure: 'Illuminated-Connect AI-assisted desk compliant with Nigeria NDPA.',
  },
  IN: {
    code: 'IN',
    region: 'India',
    privacyLaw: 'Digital Personal Data Protection Act (DPDP 2023)',
    telecomLaw: 'TRAI DND & WPC 865–867 MHz License-Exempt',
    tz: 'Asia/Kolkata',
    ismBandMhz: 866,
    currency: 'INR',
    paymentRail: 'Razorpay UPI / NetBanking',
    aiDisclosure: 'Illuminated-Connect AI assistant compliant with India DPDP Act.',
  },
  AU: {
    code: 'AU',
    region: 'Australia & New Zealand',
    privacyLaw: 'Australian Privacy Act (APPs)',
    telecomLaw: 'Spam Act 2003, DNCR & ACMA 915 MHz Class License',
    tz: 'Australia/Sydney',
    ismBandMhz: 915,
    currency: 'AUD',
    paymentRail: 'Stripe AU / PayID',
    aiDisclosure: 'Illuminated-Connect AI assistant compliant with Australian Privacy Principles.',
  },
  BR: {
    code: 'BR',
    region: 'Brazil & LATAM',
    privacyLaw: 'Lei Geral de Protecao de Dados (LGPD)',
    telecomLaw: 'ANATEL 915 MHz & LGPD Opt-In Rules',
    tz: 'America/Sao_Paulo',
    ismBandMhz: 915,
    currency: 'BRL',
    paymentRail: 'Stripe Brazil / PIX',
    aiDisclosure: 'Atendimento assistido por IA Illuminated-Connect em conformidade com a LGPD.',
  },
};

const SERVICE_CATALOG: SovereignSkuItem[] = [
  { sku: 'IC_GHOSTBRIDGE_OVERFLOW', group: 'BPO', monthlyZar: 4499, upfrontZar: 1499, symMbps: 0, mins: 750, tokens: 500_000 },
  { sku: 'STARTUP_BPO_POD', group: 'BPO', monthlyZar: 8499, upfrontZar: 1499, symMbps: 0, mins: 1500, tokens: 1_000_000 },
  { sku: 'GROWTH_BPO_ENGINE', group: 'BPO', monthlyZar: 24999, upfrontZar: 2499, symMbps: 0, mins: 5000, tokens: 3_000_000 },
  { sku: 'ENTERPRISE_BPO_FLOOR', group: 'BPO', monthlyZar: 79999, upfrontZar: 4999, symMbps: 1000, mins: 20000, tokens: 15_000_000 },
  { sku: 'IC_HOME_STARTER_250', group: 'HOME_MESH', monthlyZar: 299, upfrontZar: 890, symMbps: 250, mins: 300, tokens: 150_000 },
  { sku: 'IC_HOME_SOLAR_LUMEN_500', group: 'HOME_MESH', monthlyZar: 499, upfrontZar: 1690, symMbps: 500, mins: 600, tokens: 250_000 },
  { sku: 'IC_HOME_HOMESTEAD_20KM', group: 'HOME_MESH', monthlyZar: 599, upfrontZar: 2790, symMbps: 250, mins: 1000, tokens: 250_000 },
  { sku: 'IC_HOME_AIRFIBER_2_5GIG', group: 'HOME_MESH', monthlyZar: 799, upfrontZar: 2490, symMbps: 2500, mins: 1500, tokens: 500_000 },
  { sku: 'IC_TRANSIT_MESH_FLEET', group: 'HOME_MESH', monthlyZar: 299, upfrontZar: 1650, symMbps: 100, mins: 200, tokens: 150_000 },
  { sku: 'IC_WHOLESALE_40_SEAT', group: 'WHOLESALE', monthlyZar: 12999, upfrontZar: 1499, symMbps: 0, mins: 25000, tokens: 8_000_000 },
  { sku: 'IC_WHOLESALE_150_FLOOR', group: 'WHOLESALE', monthlyZar: 34999, upfrontZar: 2999, symMbps: 0, mins: 85000, tokens: 20_000_000 },
  { sku: 'IC_WHOLESALE_CARRIER', group: 'WHOLESALE', monthlyZar: 69999, upfrontZar: 5999, symMbps: 0, mins: 200000, tokens: 50_000_000 },
  { sku: 'IC_TESLA_DESK_VENUE', group: 'COMMERCIAL', monthlyZar: 699, upfrontZar: 550, symMbps: 250, mins: 1000, tokens: 300_000 },
  { sku: 'IC_ZEROWIRE_RIS_OFFICE', group: 'COMMERCIAL', monthlyZar: 2999, upfrontZar: 1850, symMbps: 1000, mins: 3000, tokens: 1_000_000 },
  { sku: 'IC_PARTNER_AGENCY_10', group: 'PARTNER', monthlyZar: 4999, upfrontZar: 1999, symMbps: 0, mins: 3000, tokens: 2_000_000 },
  { sku: 'IC_PARTNER_RESELLER_50', group: 'PARTNER', monthlyZar: 14999, upfrontZar: 4500, symMbps: 0, mins: 10000, tokens: 6_000_000 },
  { sku: 'IC_PARTNER_SOVEREIGN', group: 'PARTNER', monthlyZar: 39999, upfrontZar: 9500, symMbps: 0, mins: 30000, tokens: 15_000_000 },
];

export function resolveCountryPolicy(countryCode?: string): GlobalCountryPolicy {
  const cc = (countryCode || '').trim().toUpperCase();
  if (EU_MEMBER_CODES.has(cc)) return GLOBAL_COUNTRY_POLICIES.EU;
  return GLOBAL_COUNTRY_POLICIES[cc] || DEFAULT_GLOBAL_POLICY;
}

function isOptOutText(text?: string): boolean {
  const normalized = (text || '').trim().toLowerCase();
  if (!normalized) return false;
  return OPT_OUT_WORDS.some((w) => {
    const escaped = w.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
    return new RegExp(`\\b${escaped}\\b`).test(normalized);
  });
}

function hashContact(contact: string): string {
  return createHash('sha256').update(contact.trim().toLowerCase(), 'utf8').digest('hex');
}

export const sovereignV6Routes: FastifyPluginAsync = async (fastify) => {
  const consentVault = new Map<
    string,
    { contactHash: string; countryCode: string; privacyLaw: string; timestampUnix: number; optedOut: boolean }
  >();

  fastify.get('/api/v1/sovereign/policies', async (_req, reply) => {
    return reply.send({
      attribution: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
      classification: 'COMPLIANCE_TARGET_BLUEPRINT',
      count: Object.keys(GLOBAL_COUNTRY_POLICIES).length + 1,
      policies: [...Object.values(GLOBAL_COUNTRY_POLICIES), DEFAULT_GLOBAL_POLICY],
      euMemberCodes: Array.from(EU_MEMBER_CODES),
      optOutWords: OPT_OUT_WORDS,
    });
  });

  fastify.get<{ Params: { countryCode: string } }>(
    '/api/v1/sovereign/policies/:countryCode',
    async (req, reply) => {
      const policy = resolveCountryPolicy(req.params.countryCode);
      return reply.send({
        attribution: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
        requestedCountry: req.params.countryCode.toUpperCase(),
        policy,
      });
    }
  );

  fastify.get('/api/v1/sovereign/catalog', async (_req, reply) => {
    return reply.send({
      attribution: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
      classification: 'BLUEPRINT_PRICING_ESTIMATE',
      zeroFreeTiers: true,
      skuCount: SERVICE_CATALOG.length,
      catalog: SERVICE_CATALOG,
      optOutWords: OPT_OUT_WORDS,
    });
  });

  fastify.post<{
    Body: {
      accountId: string;
      businessName: string;
      countryCode?: string;
      planSku: string;
      settledUpfrontZar: number;
      isUnlimited7DayPilot?: boolean;
      mandateToken?: string;
      assignedTechId?: string;
    };
  }>('/api/v1/sovereign/activate', async (req, reply) => {
    const body = req.body || ({} as any);
    const skuCode = (body.planSku || '').trim().toUpperCase();
    const item = SERVICE_CATALOG.find((s) => s.sku === skuCode);
    const policy = resolveCountryPolicy(body.countryCode);

    if (!item) {
      return reply.status(400).send({
        activated: false,
        status: 'REJECTED_UNKNOWN_SKU',
        reason: `Unknown SKU: ${skuCode}`,
        policy,
      });
    }

    const settled = Number(body.settledUpfrontZar ?? 0);
    if (!Number.isFinite(settled) || settled < item.upfrontZar) {
      return reply.status(402).send({
        activated: false,
        status: 'ESCROW_HOLD',
        reason: `ESCROW_HOLD: Settled R${settled} is below required upfront R${item.upfrontZar}`,
        paymentRail: policy.paymentRail,
        requiredUpfrontZar: item.upfrontZar,
        policy,
      });
    }

    if (body.isUnlimited7DayPilot && !(body.mandateToken || '').trim()) {
      return reply.status(402).send({
        activated: false,
        status: 'MANDATE_REQUIRED',
        reason: '7-day unlimited pilot requires a signed recurring payment mandate token.',
        paymentRail: policy.paymentRail,
        policy,
      });
    }

    return reply.status(200).send({
      activated: true,
      status: 'ACTIVATED',
      accountId: body.accountId,
      businessName: body.businessName,
      planSku: item.sku,
      upfrontSettledZar: settled,
      tokenCap: item.tokens,
      assignedTechId: body.assignedTechId || 'TECH-KZN-01',
      policy,
      attribution: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
    });
  });

  fastify.post<{
    Body: { contact: string; countryCode?: string; messageText?: string };
  }>('/api/v1/sovereign/consent/check', async (req, reply) => {
    const contact = (req.body?.contact || '').trim();
    if (!contact) {
      return reply.status(400).send({ error: 'contact is required' });
    }
    const policy = resolveCountryPolicy(req.body?.countryCode);
    const contactHash = hashContact(contact);
    const optedOut = isOptOutText(req.body?.messageText);
    const prev = consentVault.get(contactHash);
    const record = {
      contactHash,
      countryCode: policy.code,
      privacyLaw: policy.privacyLaw,
      timestampUnix: Math.floor(Date.now() / 1000),
      optedOut: Boolean(prev?.optedOut || optedOut),
    };
    consentVault.set(contactHash, record);

    return reply.send({
      ...record,
      detectedOptOutKeyword: optedOut,
      aiDisclosure: policy.aiDisclosure,
      attribution: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
    });
  });
};
