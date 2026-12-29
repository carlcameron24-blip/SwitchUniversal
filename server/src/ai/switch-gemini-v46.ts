// Save as: server/src/ai/switch-gemini-v46.ts
// © 2026 Switch Universal Connect Integrated (Pty) Ltd

import { GoogleGenAI, Type, type Tool } from "@google/genai";
import crypto from "node:crypto";

export const OPT_OUT_WORDS = new Set([
  "stop",
  "unsubscribe",
  "opt out",
  "opt-out",
  "pare",
  "arreter",
  "stopp",
]);

const ACTION_TAG_REGEX = /\[\[\s*ACTION\s*:\s*([A-Z0-9_]+)\s*=\s*([^\]]+)\s*\]\]/gi;

export type V46Storefront = "SWITCH_CORE" | "ILLUMINATED_CONNECT" | "AETHER_NET" | "MATRIX_GPT";

export function parseAssistantActions(raw: string) {
  const actions: Array<{ type: string; value: string }> = [];
  for (const match of raw.matchAll(ACTION_TAG_REGEX)) {
    const type = match[1].trim().toUpperCase();
    const value = match[2].trim();
    if (value) actions.push({ type, value });
  }
  const cleanText = raw.replace(ACTION_TAG_REGEX, "").replace(/[ \t]{2,}/g, " ").trim();
  return { cleanText, actions };
}

export function issueV46EscrowOrder(args: {
  storefront: V46Storefront;
  sku: string;
  currency: string;
  jurisdiction?: string;
  partnerRef?: string;
}) {
  const orderId = `SU-V46-${crypto.randomInt(100000, 999999)}`;
  const uPin = String(crypto.randomInt(100000, 999999));
  const lpaHost =
    args.storefront === "AETHER_NET" ? "rsp.aether-net.super" : "rsp.universalconnect.group";
  const auditHash = crypto
    .createHash("sha3-512")
    .update(JSON.stringify({ orderId, ...args, ts: new Date().toISOString() }))
    .digest("hex")
    .slice(0, 32);

  return {
    copyright: "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
    orderId,
    storefront: args.storefront,
    sku: args.sku.toUpperCase(),
    currency: args.currency.toUpperCase(),
    jurisdiction: (args.jurisdiction || "GLOBAL").toUpperCase(),
    httpStatus: 402,
    gateState: "ESCROW_HOLD",
    lpaActivationString: `LPA:1$${lpaHost}$${orderId}`,
    offlineUssdPin: `*120*789*${uPin}#`,
    whatsappSupport: `https://wa.me/27733777093?text=${encodeURIComponent(
      `Order ${orderId} | Storefront: ${args.storefront} | SKU: ${args.sku} | Ref: ${args.partnerRef || "UMHLANGA-01"}`
    )}`,
    auditHash,
  };
}

export function getCinemaChapterPrompt(args: { chapterNumber: number }) {
  const chapters: Record<number, { title: string; veosoraPrompt: string; storefrontUrl: string }> = {
    1: {
      title: "Built While the World Slept — The Sleepless Architect's Breakthrough",
      veosoraPrompt:
        "Cinematic 4K shot of an anonymous visionary software architect working at 3:27 AM in a sleek dark glass studio overlooking Durban & uMhlanga coastline lights, glowing cyan and emerald network maps, shallow depth of field.",
      storefrontUrl: "https://switchuniversalconnectintegrated.com",
    },
    2: {
      title: "Switch Universal CORE — First 6 Months FREE Fibre + 195-Country eSIM",
      veosoraPrompt:
        "Macro camera flies inside a glowing cyan fiber-optic strand into a modern home where a smartphone scans a QR eSIM in one second and a router self-connects in 60 seconds, 4K commercial style.",
      storefrontUrl: "https://switchuniversalconnectintegrated.com",
    },
    3: {
      title: "Illuminated-Connect (OS v6.0) — Enterprise & 60 AI BPO Specialists",
      veosoraPrompt:
        "Futuristic golden holographic command floor connecting 60 AI specialists, smart buildings, EV fleets, and high-capacity 60 GHz wireless relays across continents, 4K.",
      storefrontUrl: "https://switchuniversalconnectintegrated.com/illuminated-connect.html",
    },
    4: {
      title: "AETHER-NeT SUPER v8 — Global VNO & Multi-Orbit Expedition Links",
      veosoraPrompt:
        "Cinematic split-screen: an expedition vessel in polar waters and a high-altitude aircraft connected via glowing orbital LEO satellite beams and AETHER-NeT telemetry, 4K.",
      storefrontUrl: "https://switchuniversalconnectintegrated.com/aether-net.html",
    },
    5: {
      title: "The Matrix GPT™ (Division 08) — 75+ Frontier AI Models Combined",
      veosoraPrompt:
        "Sleek emerald and obsidian holographic creation studio where a single prompt materializes a playable 3D game, a full-stack web application, and a 4K film storyboard simultaneously, 4K.",
      storefrontUrl: "https://switchuniversalconnectintegrated.com/matrix-gpt.html",
    },
  };
  const ch = chapters[args.chapterNumber] || chapters[1];
  return {
    copyright: "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
    chapterNumber: chapters[args.chapterNumber] ? args.chapterNumber : 1,
    ...ch,
  };
}

export async function runGoogleAIStudioV46(prompt: string, systemInstruction: string) {
  if (OPT_OUT_WORDS.has(prompt.trim().toLowerCase())) {
    return {
      copyright: "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
      cleanText:
        "Opt-out confirmed immediately. You have been unsubscribed from automated Switch Universal Connect Integrated (Pty) Ltd messages.",
      actions: [{ type: "OPT_OUT", value: prompt.trim().toLowerCase() }],
      modelUsed: "POLICY_ENGINE_IMMEDIATE",
      toolOutputs: [],
    };
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) throw new Error("GEMINI_API_KEY environment variable is not set.");

  const ai = new GoogleGenAI({ apiKey });
  const modelsPriority = ["gemini-4-hydrogen", "gemini-3.5-flash-lite", "gemini-2.5-flash"] as const;
  const tools: Tool[] = [
    {
      functionDeclarations: [
        {
          name: "issueV46EscrowOrder",
          description:
            "Issues an HTTP 402 ESCROW_HOLD order ticket with GSMA LPA eSIM and offline USSD PIN across separate storefronts.",
          parameters: {
            type: Type.OBJECT,
            properties: {
              storefront: { type: Type.STRING },
              sku: { type: Type.STRING },
              currency: { type: Type.STRING },
              jurisdiction: { type: Type.STRING },
              partnerRef: { type: Type.STRING },
            },
            required: ["storefront", "sku", "currency"],
          },
        },
        {
          name: "getCinemaChapterPrompt",
          description:
            "Retrieves Veo 3 / Sora 2 cinema prompt and storefront link for chapters 1–5 of Built While the World Slept.",
          parameters: {
            type: Type.OBJECT,
            properties: {
              chapterNumber: { type: Type.NUMBER },
            },
            required: ["chapterNumber"],
          },
        },
      ],
    },
  ];
  let lastError: unknown;

  for (const model of modelsPriority) {
    try {
      const response = await ai.models.generateContent({
        model,
        contents: prompt,
        config: {
          systemInstruction,
          temperature: 0.2,
          tools,
        },
      });

      const { cleanText, actions } = parseAssistantActions(response.text ?? "");
      const toolOutputs = (response.functionCalls ?? []).map((call) => {
        if (call.name === "issueV46EscrowOrder") {
          return issueV46EscrowOrder(call.args as Parameters<typeof issueV46EscrowOrder>[0]);
        }
        if (call.name === "getCinemaChapterPrompt") {
          return getCinemaChapterPrompt(call.args as Parameters<typeof getCinemaChapterPrompt>[0]);
        }
        return null;
      });

      return {
        copyright: "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
        cleanText,
        actions,
        modelUsed: model,
        toolOutputs: toolOutputs.filter(Boolean),
      };
    } catch (err) {
      lastError = err;
    }
  }

  throw new Error(`All Gemini gateway models failed: ${String(lastError)}`);
}
