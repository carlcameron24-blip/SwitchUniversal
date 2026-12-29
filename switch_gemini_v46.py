# Save as: switch_gemini_v46.py (pip install google-genai)
# © 2026 Switch Universal Connect Integrated (Pty) Ltd

import os
import re
import json
import hashlib
import secrets
from urllib.parse import quote

try:
    from google import genai
    from google.genai import types
except ImportError:
    genai = None  # type: ignore
    types = None  # type: ignore

OPT_OUT_WORDS = {"stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"}
ACTION_TAG_REGEX = re.compile(r"\[\[\s*ACTION\s*:\s*([A-Z0-9_]+)\s*=\s*([^\]]+)\s*\]\]", re.IGNORECASE)


def parse_assistant_actions(raw: str) -> dict:
    actions = [
        {"type": m.group(1).strip().upper(), "value": m.group(2).strip()}
        for m in ACTION_TAG_REGEX.finditer(raw)
        if m.group(2).strip()
    ]
    clean_text = re.sub(r"[ \t]{2,}", " ", ACTION_TAG_REGEX.sub("", raw)).strip()
    return {"clean_text": clean_text, "actions": actions}


def issue_v46_escrow_order(
    storefront: str = "SWITCH_CORE",
    sku: str = "FIBRE_100M_FREE6",
    currency: str = "ZAR",
    jurisdiction: str = "GLOBAL",
    partner_ref: str = "UMHLANGA-01",
) -> dict:
    order_id = f"SU-V46-{secrets.randbelow(900000) + 100000}"
    u_pin = f"{secrets.randbelow(900000) + 100000}"
    norm_storefront = storefront.upper()
    lpa_host = "rsp.aether-net.super" if norm_storefront == "AETHER_NET" else "rsp.universalconnect.group"
    audit_hash = hashlib.sha3_512(f"{order_id}:{norm_storefront}:{sku}:{currency}".encode()).hexdigest()[:32]
    wa_text = quote(f"Order {order_id} | Storefront: {norm_storefront} | SKU: {sku} | Ref: {partner_ref}")
    return {
        "copyright": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
        "orderId": order_id,
        "storefront": norm_storefront,
        "sku": sku.upper(),
        "currency": currency.upper(),
        "jurisdiction": jurisdiction.upper(),
        "httpStatus": 402,
        "gateState": "ESCROW_HOLD",
        "lpaActivationString": f"LPA:1${lpa_host}${order_id}",
        "offlineUssdPin": f"*120*789*{u_pin}#",
        "whatsappSupport": f"https://wa.me/27733777093?text={wa_text}",
        "partnerRef": partner_ref,
        "auditHash": audit_hash,
    }


def get_cinema_chapter_prompt(chapter_number: int = 1) -> dict:
    chapters = {
        1: {
            "title": "Built While the World Slept — The Sleepless Architect's Breakthrough",
            "veosoraPrompt": "Cinematic 4K shot of an anonymous visionary software architect working at 3:27 AM in a sleek dark glass studio overlooking Durban & uMhlanga coastline lights, glowing cyan and emerald network maps, shallow depth of field.",
            "storefrontUrl": "https://switchuniversalconnectintegrated.com",
        },
        2: {
            "title": "Switch Universal CORE — First 6 Months FREE Fibre + 195-Country eSIM",
            "veosoraPrompt": "Macro camera flies inside a glowing cyan fiber-optic strand into a modern home where a smartphone scans a QR eSIM in one second and a router self-connects in 60 seconds, 4K commercial style.",
            "storefrontUrl": "https://switchuniversalconnectintegrated.com",
        },
        3: {
            "title": "Illuminated-Connect (OS v6.0) — Enterprise & 60 AI BPO Specialists",
            "veosoraPrompt": "Futuristic golden holographic command floor connecting 60 AI specialists, smart buildings, EV fleets, and high-capacity 60 GHz wireless relays across continents, 4K.",
            "storefrontUrl": "https://switchuniversalconnectintegrated.com/illuminated-connect.html",
        },
        4: {
            "title": "AETHER-NeT SUPER v8 — Global VNO & Multi-Orbit Expedition Links",
            "veosoraPrompt": "Cinematic split-screen: an expedition vessel in polar waters and a high-altitude aircraft connected via glowing orbital LEO satellite beams and AETHER-NeT telemetry, 4K.",
            "storefrontUrl": "https://switchuniversalconnectintegrated.com/aether-net.html",
        },
        5: {
            "title": "The Matrix GPT™ (Division 08) — 75+ Frontier AI Models Combined",
            "veosoraPrompt": "Sleek emerald and obsidian holographic creation studio where a single prompt materializes a playable 3D game, a full-stack web application, and a 4K film storyboard simultaneously, 4K.",
            "storefrontUrl": "https://switchuniversalconnectintegrated.com/matrix-gpt.html",
        },
    }
    key = chapter_number if chapter_number in chapters else 1
    return {
        "copyright": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
        "chapterNumber": key,
        **chapters[key],
    }


def ask_switch_gemini_v46(prompt: str, instructions: str) -> dict:
    if prompt.strip().lower() in OPT_OUT_WORDS:
        return {
            "copyright": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
            "clean_text": "Opt-out confirmed immediately. You have been unsubscribed from automated Switch Universal Connect Integrated (Pty) Ltd messages.",
            "actions": [{"type": "OPT_OUT", "value": prompt.strip().lower()}],
            "model_used": "POLICY_ENGINE_IMMEDIATE",
        }

    if genai is None or types is None:
        raise ImportError("google-genai package is required. Run 'pip install google-genai'.")

    api_key = os.environ.get("GEMINI_API_KEY")
    if not api_key:
        raise RuntimeError("GEMINI_API_KEY environment variable is not set.")

    client = genai.Client(api_key=api_key)
    config = types.GenerateContentConfig(
        system_instruction=instructions,
        temperature=0.2,
        tools=[issue_v46_escrow_order, get_cinema_chapter_prompt],
    )

    last_err = None
    for model_name in ("gemini-4-hydrogen", "gemini-3.5-flash-lite", "gemini-2.5-flash"):
        try:
            resp = client.models.generate_content(model=model_name, contents=prompt, config=config)
            parsed = parse_assistant_actions(resp.text or "")
            return {
                "copyright": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
                "clean_text": parsed["clean_text"],
                "actions": parsed["actions"],
                "model_used": model_name,
            }
        except Exception as exc:
            last_err = exc

    raise RuntimeError(f"All Gemini models failed: {last_err}")


if __name__ == "__main__":
    ticket = issue_v46_escrow_order()
    print(json.dumps(ticket, indent=2))
