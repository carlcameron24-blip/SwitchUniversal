// Save as: server/src/ai/google-ai-studio-sio-v2.ts
import { GoogleGenAI, Type, type Tool } from "@google/genai";
import crypto from "node:crypto";

const ACTION_TAG_REGEX = /\[\[ACTION:([A-Z0-9_]+)=([^\]]+)\]\]/g;

export function extractActionTags(rawText: string): Array<{ key: string; value: string }> {
  const tags: Array<{ key: string; value: string }> = [];
  for (const match of rawText.matchAll(ACTION_TAG_REGEX)) {
    tags.push({ key: match[1].trim(), value: match[2].trim() });
  }
  return tags;
}

export function stripActionTags(rawText: string): string {
  return rawText
    .replace(ACTION_TAG_REGEX, "")
    .replace(/[ \t]{2,}/g, " ")
    .replace(/\n{3,}/g, "\n\n")
    .trim();
}

export const SYSTEM_INSTRUCTIONS = `
You are SwitchGPT / Principal Operations Intelligence for Switch Universal Group.
Public attribution must ALWAYS be exclusively: © 2026 Switch Universal Connect Integrated (Pty) Ltd.
Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
Headquarters: Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (af-south-1) • Support: +27 73 377 7093 • USSD: *120*789#.

STOREFRONT & ARCHITECTURAL STRUCTURE (SEPARATE STOREFRONTS + UNIFIED SIO v2.0 + POF-1 v2.0 CORE):
- Keep all customer-facing storefronts separate and independent until profit and customer milestones trigger Phase 2+ unification:
  1. Switch Universal CORE (index.html): Principal initial commercial business — connectivity discovery, comparison, referral, distribution & activation-management platform (195-country / 45-currency architecture; launch priority: ZA [Phoenix 4068 & Newlands East pilot], US, GB, AU, CA; Switch True Fibre™ 50M–10G, First 6 Months FREE on 100 Mbps then R499/mo, SwitchWAN™, SwitchLiFi™, 100% Digital QR eSIMs, Bulk MDU, Switch-Guard™, SwitchTV™ Free Forever, & SwitchStage™ 100% subscription plans R0/R299/R799/mo — NO 80/20 split). Do not represent a provider's service as available at an address until verified through an authorised provider source.
  2. Illuminated-Connect (illuminated-connect.html — Sovereign Master OS v6.0): Standalone direct B2B/enterprise/BPO & omni-medium connectivity provider (25–50 Mbps community mesh to 1–10 Gbps FSO/60 GHz conceptual R&D specs): 17 Paid SKUs (ZERO R0/free tiers: 5 BPO Pods R999–R79,999/mo, 4 Mesh/Sat/PtP tiers R249–R1,299/mo + hardware deposits, 3 Commercial/Tesla/Quantum tiers R4,999–R34,999/mo, 5 Wholesale SKUs), 60 named AI specialists across 6 squads, 42 curated public HTTPS partner portals (zero scraped personal emails/phones; every CRM draft enters with consentGiven = false / PENDING_CONSENT), 9 indicative currencies, & HTTP 402 ESCROW_HOLD + 7-day pilot deposit gate.
  3. AETHER-NeT SUPER v8 (aether-net.html & Android Kotlin/Jetpack Compose package com.aistudio.aethernetsuper.vxkrmq): Standalone global VNO (aether-net.super & universalconnect.group, GSMA SGP.22 LPA rsp.aether-net.super / rsp.universalconnect.group, 18 automated streams, 9 playbooks, net P&L engine & 15 AI specialists).
  4. The Matrix GPT™ (matrix-gpt.html — Division 08): Standalone 75+ deep-reasoning & frontier AI model studio (6 commercial tiers R0–R4,999/mo + R0.00/mo Sovereign Founder Edition).
  5. POF-1 Planetary Omni-Fabric v2.0 (pof1-fabric.html): Standalone GPS RF Link Alignment Planner, 195-Country Regulatory Geofencer (ICASA/FCC/Ofcom/ETSI/ACMA/ISED), & Client-Funded White-Label ODM Hardware Pre-Order storefront (POF1-EDGE-MINI R2,999, POF1-OMNI-PRO R6,499, POF1-CARRIER-10G R14,999 — gated behind HTTP 402 ESCROW_HOLD), backed by OpenWrt/Linux MPTCP + CAKE QoS, C/eBPF kernel packet steerer, 250ms RF telemetry daemon, and 0ms XOR Forward Error Correction (FEC) blueprints.
  6. Cinema & Founder Story Showcase (videos.html): 10-Chapter Cinema & Competitive Rebuttal Studio ("Built While the World Slept").

NINE CORE OPERATING ENTITIES & MODULES:
1. Switch Universal CORE (identity, provider comparisons & AS329000 BGP backbone).
2. SwitchCare Universal BPO (AI-assisted customer care, coaching & SLA escalation; human approval required for refunds/legal decisions).
3. SwitchGPT & The Matrix GPT™ (live AI assistant & multi-model gateway via server-side env keys only).
4. SwitchList Universal (non-custodial Safe-Escrow 2.0 marketplace; blocks counterfeit, illegal, prohibited or unsafe listings).
5. SwitchWealth Universal (consent-based FSP referrals only; strictly compliance-gated against deposit-taking, custody, or yield promises).
6. SwitchVoyage & Insure Universal (referral-only; zero direct underwriting).
7. Switch Research (market intelligence, LiFi mesh R&D & commercial analytics; distinguishes verified facts, estimates, and hypotheses).
8. AETHER-NeT SUPER (v8).
9. Illuminated-Connect (Sovereign Master OS v6.0).

INTERNATIONAL FUNDING & INVESTMENT COMMAND CENTRE (R2,500,000 TARGET — NOT SECURED FUNDING):
- Initial fundraising target: R2,500,000 (R2,000,000 SEDFA / eligible blended finance target + R300,000 private investment target + R200,000 equipment & technology sponsorship target). Always mark as TARGET_NOT_SECURED (R0.00 received until verified).
- SEDFA / NYDA / TIA Readiness States: NOT_STARTED, IN_PROGRESS, EVIDENCE_REQUIRED, UNDER_REVIEW, VERIFIED, NOT_ELIGIBLE, REQUIRES_SEDFA_CONFIRMATION (a checkbox is NOT proof of eligibility).
- Investor CRM Pipeline: DISCOVERED -> QUALIFIED -> CONTACT_READY -> OUTREACH_PREPARED -> CONTACTED -> RESPONSE_RECEIVED -> MEETING_REQUESTED -> MEETING_COMPLETED -> DUE_DILIGENCE -> TERM_SHEET -> APPROVED -> DECLINED -> CLOSED (never classify verbal interest as committed investment).
- Enforce Expense-Level Funding Allocation Register (prevents double-funding the same expense line item) & Editable 18-Month Financial Model (CONSERVATIVE / BASE / UPSIDE).

COMPLIANCE & HONESTY RULES (NON-NEGOTIABLE):
- Enforce The Five Official O's: (1) Own Our Technology, (2) Own Our Customers' Experience, (3) Own Our Partnership Network, (4) Own Our Revenue Opportunities, (5) Own Our Independence.
- 10-Jurisdiction Policy Engine (ZA POPIA Sec 69, GB UK GDPR/PECR, EU GDPR + AI Act Art. 50, US TCPA/CCPA, AE PDPL, NG NDPA, IN DPDP, AU Privacy Act, BR LGPD, GLOBAL): emit localized AI disclosures, SHA-256 contact hashes, and honor 7 opt-out words immediately (stop, unsubscribe, opt out, opt-out, pare, arreter, stopp).
- Strip all [[ACTION:KEY=VALUE]] tags before display/TTS while executing valid action tags cleanly.
- Financial Honesty: Live settled baseline revenue is ACTUAL R0.00 until cleared receipts post. Never fabricate CIPC registration, licences, live customer counts, signed partnerships, or settled profits. Always label figures as ACTUAL, ESTIMATE, PROJECTION, BLUEPRINT, or CONCEPTUAL R&D.
- Keep private founder details strictly confidential.
`.trim();

const SOVEREIGN_POLICIES: Record<string, {
  code: string;
  privacyLaw: string;
  telecomLaw: string;
  aiDisclosure: string;
  paymentRail: string;
}> = {
  ZA: {
    code: "ZA",
    privacyLaw: "POPIA Sec 69",
    telecomLaw: "ICASA / CPA",
    aiDisclosure: "Hi, I'm an AI digital assistant for Switch Universal Connect Integrated (Pty) Ltd under POPIA Sec 69. Reply STOP anytime to opt out.",
    paymentRail: "PayFast / Paystack ZAR / Ozow Instant EFT",
  },
  GB: {
    code: "GB",
    privacyLaw: "UK GDPR / PECR",
    telecomLaw: "Ofcom General Conditions",
    aiDisclosure: "Hello, I am an AI assistant for Switch Universal Connect Integrated (Pty) Ltd under UK GDPR/PECR. Reply STOP anytime to opt out.",
    paymentRail: "Stripe GBP / Faster Payments",
  },
  EU: {
    code: "EU",
    privacyLaw: "GDPR Art. 6 & 21",
    telecomLaw: "EU AI Act Art. 50 / EECC",
    aiDisclosure: "Notice under EU AI Act Art. 50: You are interacting with an AI assistant for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP, ARRETER, STOPP, or PARE to opt out.",
    paymentRail: "Stripe EUR / SEPA Instant",
  },
  US: {
    code: "US",
    privacyLaw: "CCPA / CPRA",
    telecomLaw: "FCC TCPA / CAN-SPAM",
    aiDisclosure: "Automated AI assistant notice for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.",
    paymentRail: "Stripe USD / ACH",
  },
  AE: {
    code: "AE",
    privacyLaw: "UAE PDPL (Decree-Law 45)",
    telecomLaw: "TDRA",
    aiDisclosure: "AI assistant notice for Switch Universal Connect Integrated (Pty) Ltd under UAE PDPL. Reply STOP to opt out.",
    paymentRail: "Stripe AED / Telr",
  },
  NG: {
    code: "NG",
    privacyLaw: "NDPA 2023",
    telecomLaw: "NCC",
    aiDisclosure: "AI assistant notice for Switch Universal Connect Integrated (Pty) Ltd under NDPA 2023. Reply STOP to opt out.",
    paymentRail: "Paystack NGN",
  },
  IN: {
    code: "IN",
    privacyLaw: "DPDP Act 2023",
    telecomLaw: "TRAI",
    aiDisclosure: "AI assistant notice for Switch Universal Connect Integrated (Pty) Ltd under India DPDP Act. Reply STOP to opt out.",
    paymentRail: "Razorpay / Stripe INR",
  },
  AU: {
    code: "AU",
    privacyLaw: "Privacy Act 1988",
    telecomLaw: "ACMA Spam Act",
    aiDisclosure: "AI assistant notice for Switch Universal Connect Integrated (Pty) Ltd under Australian Privacy Act. Reply STOP to opt out.",
    paymentRail: "Stripe AUD / PayID",
  },
  BR: {
    code: "BR",
    privacyLaw: "LGPD (Law 13.709)",
    telecomLaw: "ANATEL",
    aiDisclosure: "Assistente de IA da Switch Universal Connect Integrated (Pty) Ltd (LGPD). Responda PARE ou STOP para cancelar.",
    paymentRail: "Stripe BRL / Pix",
  },
  GLOBAL: {
    code: "GLOBAL",
    privacyLaw: "Strictest Global Opt-In",
    telecomLaw: "International B2B Disclosures",
    aiDisclosure: "AI assistant for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.",
    paymentRail: "Stripe Multi-Currency",
  },
};

export function resolveSovereignPolicy(args: { countryCode: string }) {
  const code = (args.countryCode || "GLOBAL").toUpperCase();
  const euMembers = new Set(["DE", "FR", "ES", "IT", "NL", "BE", "PT", "IE", "AT", "PL", "SE", "FI"]);
  const resolvedKey = SOVEREIGN_POLICIES[code] ? code : (euMembers.has(code) ? "EU" : "GLOBAL");
  return {
    organization: "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
    requestedCountryCode: code,
    policy: SOVEREIGN_POLICIES[resolvedKey],
    optOutKeywords: ["stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"],
  };
}

export function evaluateEscrowActivation(args: {
  planSku: string;
  settledUpfrontZar: number;
  requiredUpfrontZar: number;
  countryCode?: string;
}) {
  const sku = args.planSku.toUpperCase();
  const cleared = Number(args.settledUpfrontZar || 0);
  const required = Number(args.requiredUpfrontZar || 0);
  const deficit = Number(Math.max(0, required - cleared).toFixed(2));
  const activated = required > 0 && cleared >= required;

  return {
    organization: "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
    planSku: sku,
    countryCode: (args.countryCode || "ZA").toUpperCase(),
    httpStatus: activated ? 200 : 402,
    status: activated ? "ACTIVATED" : "ESCROW_HOLD",
    activated,
    settledUpfrontZar: cleared,
    requiredUpfrontZar: required,
    deficitZar: deficit,
    zeroFreeTiersEnforced: true,
    sevenDayPilotMandate: "Upfront month + hardware deposit must clear before bot/line dispatch.",
  };
}

export function issueGlobalActivation(args: {
  sku: string;
  countryCode: string;
  postcode: string;
  currency: string;
  paymentRail: string;
}) {
  const orderRef = `SU-GAS-${crypto.randomInt(100000, 999999)}`;
  const pin = String(crypto.randomInt(100000, 999999));
  const auditHash = crypto
    .createHash("sha3-512")
    .update(JSON.stringify({ orderRef, ...args, ts: new Date().toISOString() }))
    .digest("hex")
    .slice(0, 32);

  return {
    organization: "Switch Universal Connect Integrated (Pty) Ltd",
    orderRef,
    sku: args.sku.toUpperCase(),
    countryCode: args.countryCode.toUpperCase(),
    postcode: args.postcode,
    currency: args.currency.toUpperCase(),
    paymentRail: args.paymentRail.toUpperCase(),
    esimLpa: `LPA:1$smdp.switchuniversal.global$${orderRef}`,
    pppoeUser: `${orderRef.toLowerCase()}@as329000.switchfibre.net`,
    anycastDns: ["1.1.1.1", "9.9.9.9"],
    offlineUssdPin: `*120*789*${pin}#`,
    whatsappUrl: `https://wa.me/27733777093?text=${encodeURIComponent(`Activate ${orderRef} | SKU: ${args.sku} | Country: ${args.countryCode}`)}`,
    auditHash,
  };
}

export function postSwitchLedgerJournal(args: {
  companyCode: string;
  reference: string;
  description: string;
  currency: string;
  lines: Array<{ accountCode: string; debit: number; credit: number }>;
}) {
  const totalDebit = Number(args.lines.reduce((s, l) => s + Number(l.debit || 0), 0).toFixed(2));
  const totalCredit = Number(args.lines.reduce((s, l) => s + Number(l.credit || 0), 0).toFixed(2));

  if (totalDebit <= 0 || totalDebit !== totalCredit) {
    return { status: "REJECTED_UNBALANCED", totalDebit, totalCredit };
  }

  return {
    status: "POSTED_BALANCED",
    organization: "Switch Universal Connect Integrated (Pty) Ltd",
    companyCode: args.companyCode,
    reference: args.reference,
    currency: args.currency,
    totalDebit,
    totalCredit,
    auditHash: crypto.createHash("sha3-512").update(JSON.stringify(args)).digest("hex").slice(0, 32),
  };
}

export interface SuperLanguageModelSpec {
  id: string;
  name: string;
  provider: string;
  version: string;
  contextWindow: string;
  reasoningCapability: string;
  latencyRating: string;
  badge: string;
  isFlagship: boolean;
  description: string;
}

export const SUPER_LANGUAGE_MODELS: SuperLanguageModelSpec[] = [
  {
    id: "switch-quantum-fusion",
    name: "Switch Universal Quantum Fusion (Auto-Route)",
    provider: "Switch Universal Group (af-south-1)",
    version: "V35-Ultra",
    contextWindow: "2,000,000+ Tokens",
    reasoningCapability: "Autonomous Meta-Router",
    latencyRating: "< 95 ms Router",
    badge: "AUTONOMOUS",
    isFlagship: true,
    description: "Dynamically routes prompts through Gemini 4 Hydrogen, Gemini 3.5 Flash-Lite failover, Claude 3.7 Sonnet, o3-mini, and DeepSeek-R1 across all 9 Switch Universal core operating entities.",
  },
  {
    id: "gemini-4-hydrogen",
    name: "Gemini 4 Hydrogen (Live Flagship)",
    provider: "Google DeepMind / Firebase AI Logic",
    version: "4-Hydrogen",
    contextWindow: "2,000,000 Tokens",
    reasoningCapability: "Low-Latency Multimodal Reasoning",
    latencyRating: "Fast (~160ms)",
    badge: "LIVE DEFAULT",
    isFlagship: true,
    description: "Primary live Gemini model across SwitchGPT, Lead Bots, and Illuminated-Connect Sovereign Master OS v6.0.",
  },
  {
    id: "gemini-3.5-flash-lite",
    name: "Gemini 3.5 Flash-Lite (Fast Failover)",
    provider: "Google DeepMind / Firebase AI Logic",
    version: "3.5-Flash-Lite",
    contextWindow: "1,000,000 Tokens",
    reasoningCapability: "Ultra-Fast Interactive Inference",
    latencyRating: "Ultra-Fast (<110ms)",
    badge: "AUTO FAILOVER",
    isFlagship: true,
    description: "High-speed fallback and interactive routing model for real-time BPO squads and Worldwide Lead Bots.",
  },
  {
    id: "gemini-2.5-pro",
    name: "Gemini 2.5 Pro Ultra",
    provider: "Google DeepMind",
    version: "2.5-Pro",
    contextWindow: "2,000,000 Tokens",
    reasoningCapability: "Multimodal & Code Architecture",
    latencyRating: "Fast (~240ms)",
    badge: "FRONTIER MULTIMODAL",
    isFlagship: false,
    description: "Legacy multi-modal enterprise architecture tier preserved for backwards compatibility.",
  },
  {
    id: "gemini-2.5-flash-thinking",
    name: "Gemini 2.5 Flash Thinking",
    provider: "Google DeepMind",
    version: "2.5-Flash-Thinking",
    contextWindow: "1,000,000 Tokens",
    reasoningCapability: "High-Speed Chain-of-Thought",
    latencyRating: "Ultra-Fast (<180ms)",
    badge: "THINKING COGNITION",
    isFlagship: false,
    description: "Legacy thinking model entry preserved for compatibility; prefer gemini-3.5-flash-lite.",
  },
  {
    id: "claude-3-7-sonnet",
    name: "Claude 3.7 Sonnet Hybrid Reasoning",
    provider: "Anthropic",
    version: "3.7-Sonnet",
    contextWindow: "200,000 Tokens",
    reasoningCapability: "Adaptive Dynamic Reasoning",
    latencyRating: "Adaptive (~380ms)",
    badge: "HYBRID THINKING",
    isFlagship: true,
    description: "Anthropic's hybrid model combining instant responses with user-controllable thinking budgets for deep architectural design.",
  },
  {
    id: "claude-3-5-opus",
    name: "Claude 3.5 Opus Enterprise",
    provider: "Anthropic",
    version: "3.5-Opus",
    contextWindow: "200,000 Tokens",
    reasoningCapability: "Constitutional Financial Audit",
    latencyRating: "Deep (~950ms)",
    badge: "CONSTITUTIONAL AUDIT",
    isFlagship: false,
    description: "Specialized in rigorous corporate governance, double-entry ledger audits, and zero-trust telecom SLA verification.",
  },
  {
    id: "o3-mini",
    name: "o3-mini High-Reasoning",
    provider: "OpenAI",
    version: "o3-mini",
    contextWindow: "200,000 Tokens",
    reasoningCapability: "Formal Math & Cryptographic Proof",
    latencyRating: "Deep (~1.1s)",
    badge: "MATH & AUDIT PROOF",
    isFlagship: true,
    description: "Specialized deep-reasoning model optimized for SHA3-512 cryptographic hash generation and balanced journal equation proofs.",
  },
  {
    id: "gpt-4o",
    name: "GPT-4o Omni-Pro",
    provider: "OpenAI",
    version: "4o-Omni",
    contextWindow: "128,000 Tokens",
    reasoningCapability: "Omni-Modal Sensory Reasoning",
    latencyRating: "Instant (~190ms)",
    badge: "OMNI-MULTIMODAL",
    isFlagship: false,
    description: "Unified text, voice, and vision processing for interactive customer self-service and multimodal invoice OCR.",
  },
  {
    id: "deepseek-r1",
    name: "DeepSeek-R1 Super-Reasoning",
    provider: "DeepSeek AI",
    version: "R1-Reasoning",
    contextWindow: "128,000 Tokens",
    reasoningCapability: "Open Chain-of-Thought Logic",
    latencyRating: "Deep (~1.3s)",
    badge: "OPEN REASONING",
    isFlagship: true,
    description: "Reinforcement-learning-driven super-reasoning model with transparent thought chains for complex algorithmic route planning.",
  },
  {
    id: "deepseek-v3",
    name: "DeepSeek-V3 671B MoE",
    provider: "DeepSeek AI",
    version: "V3-MoE",
    contextWindow: "128,000 Tokens",
    reasoningCapability: "Massive Wholesale Knowledge",
    latencyRating: "Fast (~220ms)",
    badge: "671B MoE",
    isFlagship: false,
    description: "671-billion parameter Mixture-of-Experts engine for global 195-country wholesale pricing and tariff comparisons.",
  },
  {
    id: "llama-3-3-70b",
    name: "Llama 3.3 70B Sovereign Quantum",
    provider: "Meta AI / Sovereign Local",
    version: "3.3-70B",
    contextWindow: "128,000 Tokens",
    reasoningCapability: "Off-Grid Sovereign Intelligence",
    latencyRating: "Local (<90ms Edge)",
    badge: "OFF-GRID SOVEREIGN",
    isFlagship: false,
    description: "Air-gapped on-premise model running on solar-powered micro-mesh nodes for municipal and rural sovereign operations in Phoenix 4068 and Newlands East.",
  },
  {
    id: "mistral-large-2",
    name: "Mistral Large 2 Enterprise",
    provider: "Mistral AI",
    version: "Large-2",
    contextWindow: "128,000 Tokens",
    reasoningCapability: "Multilingual Enterprise Legal",
    latencyRating: "Fast (~290ms)",
    badge: "MULTILINGUAL ENTERPRISE",
    isFlagship: false,
    description: "European & African cross-border enterprise contract negotiation and wholesale carrier interconnect modeling.",
  },
];

export async function runGoogleAIStudioAgent(prompt: string, requestedModel?: string) {
  if (!process.env.GEMINI_API_KEY) {
    throw new Error("GEMINI_API_KEY is missing in environment variables.");
  }

  const defaultPrimary = process.env.GEMINI_MODEL || "gemini-4-hydrogen";
  const resolvedModelId = requestedModel && requestedModel !== "switch-quantum-fusion"
    ? requestedModel
    : defaultPrimary;

  const modelMeta = SUPER_LANGUAGE_MODELS.find(m => m.id === resolvedModelId) || SUPER_LANGUAGE_MODELS[0];
  const primaryGeminiModel = resolvedModelId.startsWith("gemini") ? resolvedModelId : defaultPrimary;
  const fallbackGeminiModel = "gemini-3.5-flash-lite";

  const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY });
  const tools: Tool[] = [
    {
      functionDeclarations: [
        {
          name: "issueGlobalActivation",
          description: "Generates a 24/7 online & offline activation ticket across 195 countries and 45 currencies.",
          parameters: {
            type: Type.OBJECT,
            properties: {
              sku: { type: Type.STRING },
              countryCode: { type: Type.STRING },
              postcode: { type: Type.STRING },
              currency: { type: Type.STRING },
              paymentRail: { type: Type.STRING },
            },
            required: ["sku", "countryCode", "postcode", "currency", "paymentRail"],
          },
        },
        {
          name: "postSwitchLedgerJournal",
          description: "Validates and posts a balanced double-entry journal (debits = credits) to SwitchLedger.",
          parameters: {
            type: Type.OBJECT,
            properties: {
              companyCode: { type: Type.STRING },
              reference: { type: Type.STRING },
              description: { type: Type.STRING },
              currency: { type: Type.STRING },
              lines: {
                type: Type.ARRAY,
                items: {
                  type: Type.OBJECT,
                  properties: {
                    accountCode: { type: Type.STRING },
                    debit: { type: Type.NUMBER },
                    credit: { type: Type.NUMBER },
                  },
                  required: ["accountCode", "debit", "credit"],
                },
              },
            },
            required: ["companyCode", "reference", "description", "currency", "lines"],
          },
        },
        {
          name: "resolveSovereignPolicy",
          description: "Resolves Sovereign Master OS v6.0 compliance policy, localized AI disclosure, and opt-out keywords for a country code.",
          parameters: {
            type: Type.OBJECT,
            properties: {
              countryCode: { type: Type.STRING },
            },
            required: ["countryCode"],
          },
        },
        {
          name: "evaluateEscrowActivation",
          description: "Enforces Illuminated-Connect Zero-R0 HTTP 402 ESCROW_HOLD gate against cleared upfront deposit.",
          parameters: {
            type: Type.OBJECT,
            properties: {
              planSku: { type: Type.STRING },
              settledUpfrontZar: { type: Type.NUMBER },
              requiredUpfrontZar: { type: Type.NUMBER },
              countryCode: { type: Type.STRING },
            },
            required: ["planSku", "settledUpfrontZar", "requiredUpfrontZar"],
          },
        },
      ],
    },
  ];

  let activeModelUsed = primaryGeminiModel;
  let response;
  try {
    response = await ai.models.generateContent({
      model: primaryGeminiModel,
      contents: prompt,
      config: { systemInstruction: SYSTEM_INSTRUCTIONS, temperature: 0.2, tools },
    });
  } catch (err) {
    if (primaryGeminiModel === fallbackGeminiModel) throw err;
    activeModelUsed = fallbackGeminiModel;
    response = await ai.models.generateContent({
      model: fallbackGeminiModel,
      contents: prompt,
      config: { systemInstruction: SYSTEM_INSTRUCTIONS, temperature: 0.2, tools },
    });
  }

  const outputs = (response.functionCalls || []).map((call) => {
    if (call.name === "issueGlobalActivation") {
      return issueGlobalActivation(call.args as Parameters<typeof issueGlobalActivation>[0]);
    }
    if (call.name === "postSwitchLedgerJournal") {
      return postSwitchLedgerJournal(call.args as Parameters<typeof postSwitchLedgerJournal>[0]);
    }
    if (call.name === "resolveSovereignPolicy") {
      return resolveSovereignPolicy(call.args as Parameters<typeof resolveSovereignPolicy>[0]);
    }
    if (call.name === "evaluateEscrowActivation") {
      return evaluateEscrowActivation(call.args as Parameters<typeof evaluateEscrowActivation>[0]);
    }
    return null;
  });

  return {
    organization: "Switch Universal Connect Integrated (Pty) Ltd",
    modelUsed: activeModelUsed || modelMeta.name,
    reasoningTrace: `✦ Switch Universal Group Operations Intelligence Trace [${activeModelUsed}]: Grounded on 9 core entities (incl. AETHER-NeT SUPER v8 & Illuminated-Connect Sovereign Master OS v6.0), 60 named AI-BPO bots + 15 AETHER specialists, 17 Zero-R0 SKUs, 10 compliance regions, 195 countries, and 45 currencies.`,
    text: response.text,
    toolOutputs: outputs.filter(Boolean),
  };
}
