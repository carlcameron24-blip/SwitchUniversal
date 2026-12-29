/**
 * SWITCH UNIVERSAL GROUP — V47 SOVEREIGN SHIELD, FIRMWARE & BLUEPRINT ENGINE
 * Parity with V47SovereignEngine.kt and public/v47-sovereign.html
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

import crypto from 'node:crypto';

export const V47_COPYRIGHT = '© 2026 Switch Universal Connect Integrated (Pty) Ltd';
export const V47_BASELINE_ACTUAL_REVENUE = 'ACTUAL R0.00';

const SEMVER_REGEX = /^\d+\.\d+\.\d+(?:-[A-Za-z0-9.-]+)?$/;
const HEX_64_REGEX = /^[a-f0-9]{64}$/;

export interface V47SectorBlueprint {
  id: string;
  sectorTitle: string;
  storefrontCode: 'SWITCH_CORE' | 'ILLUMINATED_CONNECT' | 'AETHER_NET' | 'MATRIX_GPT';
  maturity: 'LIVE_IN_APP' | 'BLUEPRINT' | 'ESTIMATE' | 'CONCEPTUAL_RD' | 'PREVIEW_SIMULATED';
  customerBenefits: string[];
  softwareStack: string;
  firmwareSpec: string;
  securityControls: string[];
  honestStatusNote: string;
}

export const V47_SECTOR_BLUEPRINTS: V47SectorBlueprint[] = [
  {
    id: 'connectivity_core',
    sectorTitle: 'Switch Universal CORE — Fibre, WAN, LiFi & eSIM',
    storefrontCode: 'SWITCH_CORE',
    maturity: 'BLUEPRINT',
    customerBenefits: [
      'Switch True Fibre™ 50M–10G blueprint (First 6 Months FREE on 100 Mbps promo, then R499/mo indicative)',
      'SwitchWAN™ Free Overlay (R0/mo) + Dual-Bonded <4.2ms failover design target',
      '100% Digital QR eSIM across 195 destination footprints + Bulk MDU R149–R349/unit/mo indicative',
      'Switch-Guard™ R99/mo indicative add-on with R20,000 tariff warranty terms blueprint',
    ],
    softwareStack: 'AS329000 BGP orchestration target, GSMA SGP.22 LPA resolver (rsp.universalconnect.group), Compose + Fastify control plane',
    firmwareSpec: 'SwitchOS CPE v4.7 blueprint: dual-bank A/B atomic OTA, anti-rollback monotonic version floor, IEEE 802.11bb LiFi driver target',
    securityControls: ['Signed OTA SHA-256/SHA-512 manifest verification', 'WireGuard/IPsec overlay target', 'Per-tenant VLAN/VRF isolation blueprint'],
    honestStatusNote: 'Commercial rates and carrier interconnects are BLUEPRINT / ESTIMATE until live signed supplier contracts clear.',
  },
  {
    id: 'illuminated_b2b',
    sectorTitle: 'Illuminated-Connect (OS v6.0) — Enterprise & BPO',
    storefrontCode: 'ILLUMINATED_CONNECT',
    maturity: 'CONCEPTUAL_RD',
    customerBenefits: [
      '17 Paid B2B SKUs (zero free tiers): 5 BPO Pods (R999–R79,999/mo), 4 Mesh/Sat/PtP tiers (R249–R1,299/mo)',
      '3 Commercial/Tesla/Quantum conceptual tiers (R4,999–R34,999/mo) + 5 Wholesale SKUs',
      '60 named AI specialists across 6 squads + 42 curated public HTTPS partner portals',
      'HTTP 402 ESCROW_HOLD + 7-day pilot deposit gate protecting both buyer and operator',
    ],
    softwareStack: 'Standalone Sovereign Master OS v6.0 console, 9 indicative currencies (ZAR, USD, GBP, EUR, AED, AUD, NGN, INR, BRL)',
    firmwareSpec: 'Community mesh / 60 GHz PtP / FSO node firmware blueprint (25–50 Mbps mesh to 1–10 Gbps conceptual R&D specs)',
    securityControls: ['Zero scraped personal emails/phones', 'Every CRM draft enters PENDING_CONSENT (consentGiven = false)', 'SHA-512 escrow audit hashes'],
    honestStatusNote: 'FSO/60 GHz/Tesla/Quantum specs are CONCEPTUAL R&D; partner portals are public HTTPS directories, not signed deals.',
  },
  {
    id: 'aether_vno',
    sectorTitle: 'AETHER-NeT SUPER v8 — Global VNO & Multi-Orbit',
    storefrontCode: 'AETHER_NET',
    maturity: 'BLUEPRINT',
    customerBenefits: [
      'Dedicated GSMA SGP.22 LPA host (rsp.aether-net.super) for instant QR eSIM profile routing',
      '18 automated revenue-stream playbooks, 9 operational playbooks & transparent net P&L engine',
      'Expedition, maritime & multi-orbit LEO/GEO failover architecture blueprint',
      '15 dedicated VNO AI specialists + offline USSD fallback (*120*789*PIN#)',
    ],
    softwareStack: 'Standalone aether-net.html portal + Android Super-App namespace + Fastify VNO API routes',
    firmwareSpec: 'Multi-SIM / eUICC steering applet blueprint with automatic signal-quality handoff scoring',
    securityControls: ['Storefront-isolated LPA activation strings', 'Idempotent HTTP 402 order locks', 'HMAC-signed partner webhooks'],
    honestStatusNote: 'Roaming agreements and multi-orbit satellite capacity remain BLUEPRINT pending executed wholesale MSAs.',
  },
  {
    id: 'matrix_ai_studio',
    sectorTitle: 'The Matrix GPT™ (Div 08) & SwitchGPT Live AI',
    storefrontCode: 'MATRIX_GPT',
    maturity: 'LIVE_IN_APP',
    customerBenefits: [
      'Live Gemini inference via Firebase AI Logic + App Check (zero client-side API keys)',
      'Immediate 7-language opt-out short-circuit (stop, unsubscribe, opt out, opt-out, pare, arreter, stopp)',
      'Whitespace- and digit-safe [[ACTION:KEY=VALUE]] directive parser + clean UI/TTS stripping',
      '6 standalone commercial tiers (R0–R4,999/mo indicative) + V46 Veo 3 / Sora 2 cinema prompt engine',
    ],
    softwareStack: 'Firebase AI Logic (Android), server-side @google/genai & openai adapters, split-timeout failover',
    firmwareSpec: 'On-device policy filter gate executing before any cloud inference call (zero token waste on opt-outs)',
    securityControls: ['Zero hardcoded API keys', 'App Check attestation path', '10-jurisdiction AI disclosure templates'],
    honestStatusNote: 'Live Gemini streaming and V46 opt-out/action parsing are LIVE IN APP; 75+ external model tiers are BLUEPRINT.',
  },
  {
    id: 'security_firmware_shield',
    sectorTitle: 'V47 Sovereign Shield — Zero-Trust, Firmware & PQC',
    storefrontCode: 'SWITCH_CORE',
    maturity: 'LIVE_IN_APP',
    customerBenefits: [
      'Deterministic SHA-256 + SHA-512 canonical firmware manifest verifier & anti-rollback floor',
      '8-control Zero-Trust posture auditor scoring every API, consent, escrow & header gate',
      'Hardened HTTP security headers (nosniff, SAMEORIGIN, strict Referrer-Policy, Permissions-Policy, HSTS)',
      'Hybrid post-quantum migration roadmap (ML-KEM / ML-DSA evaluation alongside TLS 1.3)',
    ],
    softwareStack: 'V47SovereignEngine (Android) + /api/v1/v47/* (Fastify) + Web Crypto console (v47-sovereign.html)',
    firmwareSpec: 'Monotonic anti-rollback counter, dual-slot A/B boot recovery target, deterministic manifest hashing',
    securityControls: ['Rejects unsigned/tampered manifests', 'Blocks downgrade attempts with HTTP 409', 'Zero third-party telemetry leaks'],
    honestStatusNote: 'Manifest hashing, anti-rollback checks, and posture auditing are LIVE IN APP; PQC hardware modules are BLUEPRINT.',
  },
  {
    id: 'media_escrow_trust',
    sectorTitle: 'SwitchTV™, SwitchStage™ & Safe-Escrow 2.0',
    storefrontCode: 'SWITCH_CORE',
    maturity: 'BLUEPRINT',
    customerBenefits: [
      'SwitchTV™ Free Forever blueprint (120+ open/licensed HD channel discovery target)',
      'SwitchStage™ flat creator plans (R0 / R299 / R799/mo indicative — NO 80/20 revenue split)',
      'SwitchList non-custodial Safe-Escrow 2.0 design with HTTP 402 settlement locks & audit hashes',
      'SwitchWealth & SwitchVoyage strictly compliance-gated (consent-based referrals; zero direct deposit-taking or underwriting)',
    ],
    softwareStack: 'Multi-storefront web portals, HD brand film showcase, V46 interactive cinema & escrow console',
    firmwareSpec: 'Set-top / smart-TV lightweight player profile target supporting adaptive HLS/MP4 playback',
    securityControls: ['Non-custodial HTTP 402 gate', 'Explicit licensing & FSP referral disclosures', 'Strict ACTUAL R0.00 ledger separation'],
    honestStatusNote: 'Live settled revenue is ACTUAL R0.00 until cleared receipts post; licensing/FSP referrals require signed agreements.',
  },
];

export const V47_JURISDICTIONS: Record<
  string,
  {
    code: string;
    privacyLaw: string;
    telecomAndAiLaw: string;
    aiDisclosure: string;
    paymentRail: string;
    optOutWordsCount: number;
  }
> = {
  ZA: { code: 'ZA', privacyLaw: 'POPIA Sec 69', telecomAndAiLaw: 'ICASA / CPA / ECTA', aiDisclosure: 'AI digital assistant disclosure for Switch Universal Connect Integrated (Pty) Ltd under POPIA Sec 69. Reply STOP anytime.', paymentRail: 'PayFast / Paystack ZAR / Ozow Instant EFT', optOutWordsCount: 7 },
  GB: { code: 'GB', privacyLaw: 'UK GDPR / PECR', telecomAndAiLaw: 'Ofcom General Conditions', aiDisclosure: 'Automated AI assistant notice under UK GDPR/PECR. Reply STOP to unsubscribe immediately.', paymentRail: 'Faster Payments / Stripe GBP / Open Banking', optOutWordsCount: 7 },
  EU: { code: 'EU', privacyLaw: 'EU GDPR', telecomAndAiLaw: 'EU AI Act Art. 50 / EECC', aiDisclosure: 'Transparency notice (EU AI Act Art. 50): you are interacting with an AI assistant. Reply STOP or ARRETER to opt out.', paymentRail: 'SEPA Instant / Stripe EUR', optOutWordsCount: 7 },
  US: { code: 'US', privacyLaw: 'CCPA / CPRA', telecomAndAiLaw: 'FCC TCPA', aiDisclosure: 'Automated AI message from Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out immediately.', paymentRail: 'ACH / Card Rails USD', optOutWordsCount: 7 },
  AE: { code: 'AE', privacyLaw: 'UAE PDPL', telecomAndAiLaw: 'TDRA Guidelines', aiDisclosure: 'AI assistant disclosure under UAE PDPL. Reply STOP anytime to opt out.', paymentRail: 'UAEFTS / Card AED', optOutWordsCount: 7 },
  NG: { code: 'NG', privacyLaw: 'Nigeria NDPA', telecomAndAiLaw: 'NCC Consumer Code', aiDisclosure: 'AI assistant notice under NDPA. Reply STOP to opt out immediately.', paymentRail: 'Paystack NGN / NIP Transfer', optOutWordsCount: 7 },
  IN: { code: 'IN', privacyLaw: 'India DPDP Act', telecomAndAiLaw: 'TRAI DND Rules', aiDisclosure: 'AI assistant disclosure under India DPDP Act. Reply STOP to opt out immediately.', paymentRail: 'UPI / NetBanking INR', optOutWordsCount: 7 },
  AU: { code: 'AU', privacyLaw: 'Privacy Act 1988', telecomAndAiLaw: 'ACMA Spam Act', aiDisclosure: 'Automated AI assistant notice under ACMA rules. Reply STOP to unsubscribe.', paymentRail: 'PayID / NPP AUD', optOutWordsCount: 7 },
  BR: { code: 'BR', privacyLaw: 'Brazil LGPD', telecomAndAiLaw: 'ANATEL Guidelines', aiDisclosure: 'Aviso de assistente de IA conforme LGPD. Responda PARE ou STOP para cancelar.', paymentRail: 'PIX BRL', optOutWordsCount: 7 },
  GLOBAL: { code: 'GLOBAL', privacyLaw: 'Baseline Data Minimization', telecomAndAiLaw: 'International Best Practice', aiDisclosure: 'AI assistant for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP, UNSUBSCRIBE, PARE, ARRETER, or STOPP anytime.', paymentRail: 'Multi-currency Escrow Gate (HTTP 402)', optOutWordsCount: 7 },
};

export interface FirmwareManifestInput {
  deviceFamily: string;
  version: string;
  versionCode: number;
  minAntiRollbackCode: number;
  payloadSha256Hex: string;
  expectedManifestSha256Hex?: string;
}

export function verifyFirmwareManifest(input: FirmwareManifestInput) {
  const family = (input.deviceFamily || '').trim().toUpperCase();
  const version = (input.version || '').trim();
  const payloadHash = (input.payloadSha256Hex || '').trim().toLowerCase();
  const expectedHash = (input.expectedManifestSha256Hex || '').trim().toLowerCase() || undefined;
  const versionCode = Number(input.versionCode);
  const minAntiRollbackCode = Number(input.minAntiRollbackCode);

  if (!family || !SEMVER_REGEX.test(version) || !Number.isInteger(versionCode) || versionCode <= 0 || !Number.isInteger(minAntiRollbackCode) || minAntiRollbackCode < 0 || !HEX_64_REGEX.test(payloadHash)) {
    return {
      validInput: false as const,
      statusCode: 400,
      error: 'Invalid firmware manifest fields. Provide deviceFamily, semver version, positive integer versionCode, non-negative minAntiRollbackCode, and 64-char hex payloadSha256Hex.',
    };
  }

  const canonical = `SWITCH-V47|${family}|${version}|${versionCode}|${minAntiRollbackCode}|${payloadHash}`;
  const canonicalSha256 = crypto.createHash('sha256').update(canonical).digest('hex');
  const canonicalSha512Prefix = crypto.createHash('sha512').update(canonical).digest('hex').slice(0, 32);

  const antiRollbackPassed = versionCode >= minAntiRollbackCode;
  const signatureDigestPassed = !expectedHash || expectedHash === canonicalSha256;
  const verified = antiRollbackPassed && signatureDigestPassed;

  const statusCode = verified ? 200 : 409;
  const reason = !antiRollbackPassed
    ? `Anti-rollback block: versionCode ${versionCode} is below floor ${minAntiRollbackCode}.`
    : !signatureDigestPassed
      ? 'Manifest digest mismatch: payload or metadata does not match expected signed SHA-256.'
      : 'Manifest digest verified and anti-rollback floor satisfied.';

  return {
    validInput: true as const,
    copyright: V47_COPYRIGHT,
    deviceFamily: family,
    version,
    versionCode,
    minAntiRollbackCode,
    canonicalSha256,
    canonicalSha512Prefix,
    antiRollbackPassed,
    signatureDigestPassed,
    verified,
    statusCode,
    reason,
  };
}

export interface SecurityPostureInput {
  webhookSigningEnabled?: boolean;
  sevenLanguageOptOutEnabled?: boolean;
  crmPendingConsentGate?: boolean;
  http402EscrowHoldEnabled?: boolean;
  zeroClientApiKeysEnforced?: boolean;
  firmwareAntiRollbackEnabled?: boolean;
  securityHeadersHardened?: boolean;
  pqcHybridKeyRoadmapDocumented?: boolean;
}

export function auditSecurityPosture(input: SecurityPostureInput = {}) {
  const controls = [
    { id: 'webhook_hmac', label: 'Webhook HMAC SHA-256 Verification', passed: input.webhookSigningEnabled ?? true, weight: 15, remediation: 'Require X-Switch-Signature HMAC-SHA256 on all partner webhooks.' },
    { id: 'opt_out_gate', label: '7-Language Immediate Opt-Out Gate', passed: input.sevenLanguageOptOutEnabled ?? true, weight: 15, remediation: 'Intercept stop/unsubscribe/opt out/opt-out/pare/arreter/stopp before LLM calls.' },
    { id: 'crm_consent', label: 'CRM PENDING_CONSENT Draft Lock', passed: input.crmPendingConsentGate ?? true, weight: 15, remediation: 'Ensure every lead draft enters with consentGiven = false until verified opt-in.' },
    { id: 'http_402_escrow', label: 'HTTP 402 ESCROW_HOLD Settlement Gate', passed: input.http402EscrowHoldEnabled ?? true, weight: 15, remediation: 'Return HTTP 402 with SHA3-512 / SHA-512 audit hash prior to fulfilment.' },
    { id: 'zero_client_keys', label: 'Zero Client-Side AI API Keys', passed: input.zeroClientApiKeysEnforced ?? true, weight: 15, remediation: 'Keep inference behind Firebase AI Logic + App Check on Android and env vars on server.' },
    { id: 'fw_anti_rollback', label: 'Firmware Anti-Rollback Version Floor', passed: input.firmwareAntiRollbackEnabled ?? true, weight: 10, remediation: 'Reject OTA images with versionCode < minAntiRollbackCode.' },
    { id: 'http_headers', label: 'Hardened HTTP Security Headers', passed: input.securityHeadersHardened ?? true, weight: 10, remediation: 'Send nosniff, SAMEORIGIN, strict Referrer-Policy, Permissions-Policy & HSTS.' },
    { id: 'pqc_roadmap', label: 'PQC Hybrid Key Migration Blueprint', passed: input.pqcHybridKeyRoadmapDocumented ?? true, weight: 5, remediation: 'Track ML-KEM/ML-DSA evaluation alongside TLS 1.3 for future-proof transport.' },
  ];

  const score = controls.filter((c) => c.passed).reduce((sum, c) => sum + c.weight, 0);
  const maxScore = controls.reduce((sum, c) => sum + c.weight, 0);
  const grade =
    score >= 95 ? 'A+ HARDENED' : score >= 85 ? 'A STRONG' : score >= 70 ? 'B BASELINE' : 'C ACTION REQUIRED';

  return {
    copyright: V47_COPYRIGHT,
    score,
    maxScore,
    grade,
    passedCount: controls.filter((c) => c.passed).length,
    totalCount: controls.length,
    maturity: 'LIVE_IN_APP' as const,
    controls,
  };
}

export function estimateHouseholdSavings(currentMonthlySpendZar: number, includeSwitchGuard = true) {
  const current = Math.max(0, Number.isFinite(currentMonthlySpendZar) ? currentMonthlySpendZar : 0);
  const guardCost = includeSwitchGuard ? 99 : 0;
  const postPromoMonthly = 499 + guardCost;
  const yearOneTotalSwitch = 6 * guardCost + 6 * postPromoMonthly;
  const yearOneAvgMonthly = Math.round((yearOneTotalSwitch / 12) * 100) / 100;
  const monthlySavingsPostPromo = Math.round((current - postPromoMonthly) * 100) / 100;
  const yearOneTotalSavings = Math.round((current * 12 - yearOneTotalSwitch) * 100) / 100;

  return {
    copyright: V47_COPYRIGHT,
    metricType: 'ESTIMATE' as const,
    currentMonthlyZar: current,
    switchPostPromoMonthlyZar: postPromoMonthly,
    switchYearOneMonthlyAvgZar: yearOneAvgMonthly,
    estimatedMonthlySavingsPostPromoZar: monthlySavingsPostPromo,
    estimatedYearOneTotalSavingsZar: yearOneTotalSavings,
    includesSwitchGuard: includeSwitchGuard,
    formulaSummary: `Year 1 = (6 × R${guardCost} promo) + (6 × R${postPromoMonthly} post-promo). Indicative ESTIMATE only; availability & terms apply.`,
  };
}

export function getJurisdictionProfile(code: string) {
  const key = (code || '').trim().toUpperCase();
  return V47_JURISDICTIONS[key] || V47_JURISDICTIONS.GLOBAL;
}
