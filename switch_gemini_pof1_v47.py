# Save as: switch_gemini_pof1_v47.py (pip install google-genai)
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.

import hashlib
import math
import os
import re
import secrets
from urllib.parse import quote

OPT_OUT_WORDS = {"stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"}
VALID_STOREFRONTS = {
    "SWITCH_CORE",
    "ILLUMINATED_CONNECT",
    "AETHER_NET",
    "MATRIX_GPT",
    "POF1_FABRIC",
}
ACTION_TAG_REGEX = re.compile(r"\[\[\s*ACTION\s*:\s*([A-Z_]+)\s*=\s*([^\]]+)\s*\]\]", re.IGNORECASE)
SUPPORT_WA_DIGITS = "27733777093"

REGULATORY_PROFILES = {
    "ZA": "ICASA (30 dBm EIRP max, DFS required)",
    "US": "FCC (36 dBm EIRP max, DFS required)",
    "GB": "Ofcom (30 dBm EIRP max, DFS required)",
    "EU": "ETSI (30 dBm EIRP max, DFS required)",
    "AU": "ACMA (36 dBm EIRP max, DFS required)",
    "CA": "ISED (36 dBm EIRP max, DFS required)",
}

JURISDICTION_AI_DISCLOSURES = {
    "ZA": "AI assistant notice (POPIA Sec 69): Automated assistant for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP anytime to opt out.",
    "GB": "AI assistant notice (UK GDPR / PECR): Automated assistant for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP anytime to opt out.",
    "EU": "AI assistant notice (EU GDPR / AI Act Art. 50): Automated assistant for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP, ARRETER, STOPP, or PARE to opt out.",
    "US": "Automated AI assistant notice (TCPA / CCPA) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.",
    "AE": "AI assistant notice (UAE PDPL) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.",
    "NG": "AI assistant notice (NDPA) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.",
    "IN": "AI assistant notice (DPDP Act) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.",
    "AU": "AI assistant notice (Australian Privacy Act) for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP to opt out.",
    "BR": "Aviso de assistente de IA (LGPD) da Switch Universal Connect Integrated (Pty) Ltd. Responda PARE ou STOP para cancelar.",
    "GLOBAL": "AI assistant notice for Switch Universal Connect Integrated (Pty) Ltd. Reply STOP anytime to opt out.",
}


def plan_pof1_rf_link(
    lat1: float,
    lon1: float,
    alt1_m: float,
    lat2: float,
    lon2: float,
    alt2_m: float,
    freq_ghz: float = 5.8,
    country_code: str = "ZA",
) -> dict:
    if not (-90.0 <= lat1 <= 90.0 and -90.0 <= lat2 <= 90.0 and -180.0 <= lon1 <= 180.0 and -180.0 <= lon2 <= 180.0):
        raise ValueError("Valid WGS84 lat (-90..90) and lon (-180..180) coordinates are required.")

    freq = max(float(freq_ghz), 0.1)
    r_earth = 6371000.0
    r_eff = r_earth * (4.0 / 3.0)
    p1, p2 = math.radians(lat1), math.radians(lat2)
    dp, dl = math.radians(lat2 - lat1), math.radians(lon2 - lon1)
    a = math.sin(dp / 2) ** 2 + math.cos(p1) * math.cos(p2) * math.sin(dl / 2) ** 2
    surf_m = 2 * r_earth * math.atan2(math.sqrt(a), math.sqrt(max(0.0, 1.0 - a)))
    slant_km = max(math.hypot(surf_m, alt2_m - alt1_m) / 1000.0, 0.001)
    y = math.sin(dl) * math.cos(p2)
    x = math.cos(p1) * math.sin(p2) - math.sin(p1) * math.cos(p2) * math.cos(dl)
    az = (math.degrees(math.atan2(y, x)) + 360.0) % 360.0
    rev_az = (az + 180.0) % 360.0
    bulge_drop_m = (surf_m * surf_m) / (2.0 * r_eff)
    el = math.degrees(math.atan2(alt2_m - alt1_m - bulge_drop_m, max(surf_m, 1.0)))
    fresnel_f1 = 8.657 * math.sqrt(slant_km / freq)
    fspl = 92.45 + 20.0 * math.log10(slant_km) + 20.0 * math.log10(freq)
    rain_fade = round(12.0 + slant_km * 2.5, 1) if freq >= 40.0 else (round(6.0 + slant_km * 0.8, 1) if freq >= 15.0 else 2.0)
    cc = (country_code or "ZA").strip().upper()
    return {
        "copyright": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
        "classification": "ESTIMATE",
        "countryCode": cc,
        "regulatoryProfile": REGULATORY_PROFILES.get(cc, "ITU-R Conservative Baseline (23 dBm EIRP max)"),
        "distanceKm": round(slant_km, 3),
        "azimuthDeg": round(az, 2),
        "reverseAzimuthDeg": round(rev_az, 2),
        "elevationDeg": round(el, 2),
        "earthBulgeMidpointMeters": round(bulge_drop_m / 4.0, 2),
        "fresnelF1MidpointMeters": round(fresnel_f1, 2),
        "rainFadeMarginEstimateDb": rain_fade,
        "frequencyGhz": freq,
        "freeSpacePathLossDb": round(fspl, 2),
    }


def issue_v47_escrow_order(
    storefront: str = "POF1_FABRIC",
    sku: str = "POF1-EDGE-MINI",
    currency: str = "ZAR",
    jurisdiction: str = "ZA",
    partner_ref: str = "UMHLANGA-01",
) -> dict:
    sf = (storefront or "").strip().upper()
    clean_sku = (sku or "").strip().upper()
    clean_currency = (currency or "").strip().upper()
    if sf not in VALID_STOREFRONTS or not clean_sku or not clean_currency:
        raise ValueError("Valid storefront, sku, and currency are required.")

    order_id = f"SU-V47-{secrets.randbelow(900000) + 100000}"
    u_pin = f"{secrets.randbelow(900000) + 100000}"
    lpa_host = "rsp.aether-net.super" if sf == "AETHER_NET" else "rsp.universalconnect.group"
    clean_ref = (partner_ref or "UMHLANGA-01").strip()
    audit_hash = hashlib.sha3_512(f"{order_id}:{sf}:{clean_sku}:{clean_currency}".encode()).hexdigest()[:32]
    wa_text = quote(f"Order {order_id} | Storefront: {sf} | SKU: {clean_sku} | Ref: {clean_ref}", safe="")

    return {
        "copyright": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
        "orderId": order_id,
        "storefront": sf,
        "sku": clean_sku,
        "currency": clean_currency,
        "jurisdiction": (jurisdiction or "GLOBAL").strip().upper(),
        "httpStatus": 402,
        "gateState": "ESCROW_HOLD",
        "lpaActivationString": f"LPA:1${lpa_host}${order_id}",
        "offlineUssdPin": f"*120*789*{u_pin}#",
        "whatsappSupport": f"https://wa.me/{SUPPORT_WA_DIGITS}?text={wa_text}",
        "partnerRef": clean_ref,
        "partnerRefHashSha256": hashlib.sha256(clean_ref.lower().encode()).hexdigest(),
        "auditHash": audit_hash,
    }


def ask_switch_gemini_v47(prompt: str, instructions: str, jurisdiction: str = "GLOBAL") -> dict:
    j_code = (jurisdiction or "GLOBAL").strip().upper()
    if j_code not in JURISDICTION_AI_DISCLOSURES:
        j_code = "GLOBAL"
    disclosure = JURISDICTION_AI_DISCLOSURES[j_code]
    normalized = prompt.strip().lower()
    if normalized in OPT_OUT_WORDS:
        return {
            "copyright": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
            "jurisdictionCode": j_code,
            "aiDisclosure": disclosure,
            "clean_text": "Opt-out confirmed immediately. You have been unsubscribed from automated Switch Universal Connect Integrated (Pty) Ltd messages.",
            "actions": [{"type": "OPT_OUT", "value": normalized}],
            "model_used": "POLICY_ENGINE_IMMEDIATE",
        }

    api_key = os.environ.get("GEMINI_API_KEY")
    if not api_key:
        raise RuntimeError("GEMINI_API_KEY environment variable is not set.")

    from google import genai
    from google.genai import types

    client = genai.Client(api_key=api_key)
    config = types.GenerateContentConfig(
        system_instruction=instructions,
        temperature=0.2,
        tools=[issue_v47_escrow_order, plan_pof1_rf_link],
    )

    last_err = None
    for model_name in ("gemini-4-hydrogen", "gemini-3.5-flash-lite", "gemini-2.5-flash"):
        try:
            resp = client.models.generate_content(model=model_name, contents=prompt, config=config)
            raw = resp.text or ""
            actions = [
                {"type": m.group(1).strip().upper(), "value": m.group(2).strip()}
                for m in ACTION_TAG_REGEX.finditer(raw)
                if m.group(2).strip()
            ]
            clean_text = re.sub(r"\s{2,}", " ", ACTION_TAG_REGEX.sub("", raw)).strip()
            return {
                "copyright": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
                "clean_text": clean_text,
                "actions": actions,
                "model_used": model_name,
            }
        except Exception as exc:
            last_err = exc

    raise RuntimeError(f"All Gemini models failed: {last_err}")
