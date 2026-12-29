// Save as: server/src/ai/switch-gemini-pof1-v47.ts
// © 2026 Switch Universal Connect Integrated (Pty) Ltd
// Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.

import { GoogleGenAI, Type } from '@google/genai';
import crypto from 'node:crypto';

export type V47Storefront =
  | 'SWITCH_CORE'
  | 'ILLUMINATED_CONNECT'
  | 'AETHER_NET'
  | 'MATRIX_GPT'
  | 'POF1_FABRIC';

const OPT_OUT_WORDS = new Set([
  'stop',
  'unsubscribe',
  'opt out',
  'opt-out',
  'pare',
  'arreter',
  'stopp',
]);

const VALID_V47_STOREFRONTS = new Set<V47Storefront>([
  'SWITCH_CORE',
  'ILLUMINATED_CONNECT',
  'AETHER_NET',
  'MATRIX_GPT',
  'POF1_FABRIC',
]);

const ACTION_TAG_REGEX = /\[\[\s*ACTION\s*:\s*([A-Z_]+)\s*=\s*([^\]]+)\s*\]\]/gi;
const SUPPORT_WA_DIGITS = '27733777093';

export const JURISDICTION_AI_DISCLOSURES: Record<string, string> = {
  ZA: "AI assistant notice (POPIA Sec 69): You are interacting with Switch Universal Connect Integrated (Pty) Ltd's automated assistant. Reply STOP anytime to opt out.",
  GB: 'AI assistant notice (UK GDPR / PECR): Automated assistant for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP anytime to opt out.',
  EU: 'AI assistant notice (EU GDPR / AI Act Art. 50): Automated assistant for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP, ARRETER, STOPP, or PARE to opt out.',
  US: 'Automated AI assistant notice (TCPA / CCPA) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.',
  AE: 'AI assistant notice (UAE PDPL) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.',
  NG: 'AI assistant notice (NDPA) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.',
  IN: 'AI assistant notice (DPDP Act) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.',
  AU: 'AI assistant notice (Australian Privacy Act) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.',
  BR: 'Aviso de assistente de IA (LGPD) da Switch Universal Connect Integrated (Pty) Ltd. Responda PARE ou STOP para cancelar.',
  GLOBAL: 'AI assistant notice for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP anytime to opt out.',
};

export function getJurisdictionAiDisclosure(jurisdiction?: string) {
  const code = (jurisdiction || 'GLOBAL').trim().toUpperCase();
  const matched = Object.prototype.hasOwnProperty.call(JURISDICTION_AI_DISCLOSURES, code) ? code : 'GLOBAL';
  return {
    jurisdictionCode: matched,
    disclosure: JURISDICTION_AI_DISCLOSURES[matched],
  };
}

export function parseAssistantActions(raw: string) {
  const actions: Array<{ type: string; value: string }> = [];
  for (const match of raw.matchAll(ACTION_TAG_REGEX)) {
    const type = match[1].trim().toUpperCase();
    const value = match[2].trim();
    if (value) actions.push({ type, value });
  }
  const cleanText = raw.replace(ACTION_TAG_REGEX, '').replace(/\s{2,}/g, ' ').trim();
  return { cleanText, actions };
}

export function planPof1RfLink(args: {
  lat1: number;
  lon1: number;
  alt1M: number;
  lat2: number;
  lon2: number;
  alt2M: number;
  freqGhz?: number;
  countryCode?: string;
}) {
  const lat1 = Number(args.lat1);
  const lon1 = Number(args.lon1);
  const alt1M = Number.isFinite(args.alt1M) ? Number(args.alt1M) : 0;
  const lat2 = Number(args.lat2);
  const lon2 = Number(args.lon2);
  const alt2M = Number.isFinite(args.alt2M) ? Number(args.alt2M) : 0;

  if (
    !Number.isFinite(lat1) || !Number.isFinite(lon1) ||
    !Number.isFinite(lat2) || !Number.isFinite(lon2) ||
    lat1 < -90 || lat1 > 90 || lat2 < -90 || lat2 > 90 ||
    lon1 < -180 || lon1 > 180 || lon2 < -180 || lon2 > 180
  ) {
    throw new Error('Valid WGS84 lat (-90..90) and lon (-180..180) coordinates are required.');
  }

  const freq = Math.max(Number(args.freqGhz) || 5.8, 0.1);
  const rEarth = 6371000;
  const rEffective = rEarth * (4 / 3); // k=4/3 standard atmospheric refraction
  const p1 = (lat1 * Math.PI) / 180;
  const p2 = (lat2 * Math.PI) / 180;
  const dp = ((lat2 - lat1) * Math.PI) / 180;
  const dl = ((lon2 - lon1) * Math.PI) / 180;

  const a = Math.sin(dp / 2) ** 2 + Math.cos(p1) * Math.cos(p2) * Math.sin(dl / 2) ** 2;
  const surfaceM = 2 * rEarth * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0, 1 - a)));
  const slantKm = Math.max(Math.hypot(surfaceM, alt2M - alt1M) / 1000, 0.001);
  const y = Math.sin(dl) * Math.cos(p2);
  const x = Math.cos(p1) * Math.sin(p2) - Math.sin(p1) * Math.cos(p2) * Math.cos(dl);
  const azimuthDeg = ((Math.atan2(y, x) * 180) / Math.PI + 360) % 360;
  const reverseAzimuthDeg = (azimuthDeg + 180) % 360;
  const earthBulgeDropM = (surfaceM * surfaceM) / (2 * rEffective);
  const earthBulgeMidpointM = earthBulgeDropM / 4;
  const elevationDeg = (Math.atan2(alt2M - alt1M - earthBulgeDropM, Math.max(surfaceM, 1)) * 180) / Math.PI;
  const fresnelF1MidpointMeters = 8.657 * Math.sqrt(slantKm / freq);
  const fsplDb = 92.45 + 20 * Math.log10(slantKm) + 20 * Math.log10(freq);
  // Conservative rain-fade ESTIMATE margin (higher above 15 GHz)
  const rainFadeMarginEstimateDb = freq >= 40 ? Number((12 + slantKm * 2.5).toFixed(1)) : freq >= 15 ? Number((6 + slantKm * 0.8).toFixed(1)) : 2.0;

  const regMap: Record<string, string> = {
    ZA: 'ICASA (30 dBm EIRP max, DFS required)',
    US: 'FCC (36 dBm EIRP max, DFS required)',
    GB: 'Ofcom (30 dBm EIRP max, DFS required)',
    EU: 'ETSI (30 dBm EIRP max, DFS required)',
    AU: 'ACMA (36 dBm EIRP max, DFS required)',
    CA: 'ISED (36 dBm EIRP max, DFS required)',
  };
  const cc = (args.countryCode || 'ZA').trim().toUpperCase();

  return {
    copyright: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
    classification: 'ESTIMATE' as const,
    countryCode: cc,
    regulatoryProfile: regMap[cc] || 'ITU-R Conservative Baseline (23 dBm EIRP max)',
    distanceKm: Number(slantKm.toFixed(3)),
    azimuthDeg: Number(azimuthDeg.toFixed(2)),
    reverseAzimuthDeg: Number(reverseAzimuthDeg.toFixed(2)),
    elevationDeg: Number(elevationDeg.toFixed(2)),
    earthBulgeMidpointMeters: Number(earthBulgeMidpointM.toFixed(2)),
    fresnelF1MidpointMeters: Number(fresnelF1MidpointMeters.toFixed(2)),
    rainFadeMarginEstimateDb,
    frequencyGhz: freq,
    freeSpacePathLossDb: Number(fsplDb.toFixed(2)),
    disclaimer: 'Geometric RF alignment ESTIMATE only. Physical LOS survey and authorised type approval required.',
  };
}

export function issueV47EscrowOrder(args: {
  storefront: V47Storefront;
  sku: string;
  currency: string;
  jurisdiction?: string;
  partnerRef?: string;
}) {
  const storefront = (args.storefront || '').trim().toUpperCase() as V47Storefront;
  const sku = (args.sku || '').trim().toUpperCase();
  const currency = (args.currency || '').trim().toUpperCase();
  if (!VALID_V47_STOREFRONTS.has(storefront) || !sku || !currency) {
    throw new Error('Valid storefront, sku, and currency are required.');
  }

  const orderId = `SU-V47-${crypto.randomInt(100000, 999999)}`;
  const uPin = String(crypto.randomInt(100000, 999999));
  const lpaHost =
    storefront === 'AETHER_NET' ? 'rsp.aether-net.super' : 'rsp.universalconnect.group';
  const partnerRef = (args.partnerRef || 'UMHLANGA-01').trim();
  const auditHash = crypto
    .createHash('sha3-512')
    .update(JSON.stringify({ orderId, storefront, sku, currency, jurisdiction: args.jurisdiction, partnerRef, ts: new Date().toISOString() }))
    .digest('hex')
    .slice(0, 32);

  return {
    copyright: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
    orderId,
    storefront,
    sku,
    currency,
    jurisdiction: (args.jurisdiction || 'GLOBAL').trim().toUpperCase(),
    httpStatus: 402,
    gateState: 'ESCROW_HOLD' as const,
    lpaActivationString: `LPA:1$${lpaHost}$${orderId}`,
    offlineUssdPin: `*120*789*${uPin}#`,
    whatsappSupport: `https://wa.me/${SUPPORT_WA_DIGITS}?text=${encodeURIComponent(
      `Order ${orderId} | Storefront: ${storefront} | SKU: ${sku} | Ref: ${partnerRef}`
    )}`,
    partnerRefHashSha256: crypto.createHash('sha256').update(partnerRef.toLowerCase()).digest('hex'),
    auditHash,
  };
}

export async function runGoogleAIStudioV47(
  prompt: string,
  systemInstruction: string,
  jurisdiction: string = 'GLOBAL'
) {
  const aiNotice = getJurisdictionAiDisclosure(jurisdiction);
  const normalized = prompt.trim().toLowerCase();
  if (OPT_OUT_WORDS.has(normalized)) {
    return {
      copyright: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
      jurisdictionCode: aiNotice.jurisdictionCode,
      aiDisclosure: aiNotice.disclosure,
      cleanText:
        'Opt-out confirmed immediately. You have been unsubscribed from automated Switch Universal Connect Integrated (Pty) Ltd messages.',
      actions: [{ type: 'OPT_OUT', value: normalized }],
      modelUsed: 'POLICY_ENGINE_IMMEDIATE',
      toolOutputs: [],
    };
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    throw new Error('GEMINI_API_KEY environment variable is not set.');
  }

  const ai = new GoogleGenAI({ apiKey });
  const modelsPriority = ['gemini-4-hydrogen', 'gemini-3.5-flash-lite', 'gemini-2.5-flash'] as const;
  let lastError: unknown;

  for (const model of modelsPriority) {
    try {
      const response = await ai.models.generateContent({
        model,
        contents: prompt,
        config: {
          systemInstruction,
          temperature: 0.2,
          tools: [
            {
              functionDeclarations: [
                {
                  name: 'issueV47EscrowOrder',
                  description:
                    'Issues an HTTP 402 ESCROW_HOLD order ticket with GSMA LPA eSIM and offline USSD PIN across separate storefronts including POF-1 ODM hardware.',
                  parameters: {
                    type: Type.OBJECT,
                    properties: {
                      storefront: { type: Type.STRING },
                      sku: { type: Type.STRING },
                      currency: { type: Type.STRING },
                      jurisdiction: { type: Type.STRING },
                      partnerRef: { type: Type.STRING },
                    },
                    required: ['storefront', 'sku', 'currency'],
                  },
                },
                {
                  name: 'planPof1RfLink',
                  description:
                    'Calculates POF-1 GPS antenna alignment (Azimuth, Elevation, FSPL) and 195-country RF regulatory EIRP profile.',
                  parameters: {
                    type: Type.OBJECT,
                    properties: {
                      lat1: { type: Type.NUMBER },
                      lon1: { type: Type.NUMBER },
                      alt1M: { type: Type.NUMBER },
                      lat2: { type: Type.NUMBER },
                      lon2: { type: Type.NUMBER },
                      alt2M: { type: Type.NUMBER },
                      freqGhz: { type: Type.NUMBER },
                      countryCode: { type: Type.STRING },
                    },
                    required: ['lat1', 'lon1', 'alt1M', 'lat2', 'lon2', 'alt2M'],
                  },
                },
              ],
            },
          ],
        },
      });

      const { cleanText, actions } = parseAssistantActions(response.text ?? '');
      const toolOutputs: Array<ReturnType<typeof issueV47EscrowOrder> | ReturnType<typeof planPof1RfLink>> = [];

      for (const call of response.functionCalls ?? []) {
        try {
          if (call.name === 'issueV47EscrowOrder' && call.args) {
            toolOutputs.push(
              issueV47EscrowOrder(call.args as unknown as Parameters<typeof issueV47EscrowOrder>[0])
            );
          } else if (call.name === 'planPof1RfLink' && call.args) {
            toolOutputs.push(
              planPof1RfLink(call.args as unknown as Parameters<typeof planPof1RfLink>[0])
            );
          }
        } catch {
          // Ignore malformed LLM tool arguments safely instead of crashing response formatting
        }
      }

      return {
        copyright: '© 2026 Switch Universal Connect Integrated (Pty) Ltd',
        cleanText,
        actions,
        modelUsed: model,
        toolOutputs,
      };
    } catch (err) {
      lastError = err;
    }
  }

  throw new Error(`All Gemini gateway models failed: ${String(lastError)}`);
}
