# Save as: switch_gemini_v50.py (pip install google-genai)
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
#
# Fixes & Hardening vs. Draft Snippet:
# - Fixed malformed WhatsApp URL -> https://wa.me/27733777093?text=<url-encoded>
# - Fixed malformed checkout URL -> https://switchuniversalconnectintegrated.com/checkout?sku=<sku>&ref=<lead_id>
# - Guarded google-genai import so policy/escrow/lead helpers work without SDK installed
# - Added strict validation on storefront, currency, continent, sector, and public HTTPS portal URLs
# - Preserves honest ACTUAL R0.00 baseline, PENDING_CONSENT, human approval gate, and 7-word opt-out

import hashlib
import json
import os
import re
import secrets
from datetime import datetime, timezone
from urllib.parse import quote, urlparse

try:
    from google import genai
    from google.genai import types
except ImportError:
    genai = None  # type: ignore
    types = None  # type: ignore

COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
TAGLINE = "CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES."
SUPPORT_WA_DIGITS = "27733777093"

OPT_OUT_WORDS = {"stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"}
ACTION_TAG_REGEX = re.compile(r"\[\[\s*ACTION\s*:\s*([A-Z0-9_]+)\s*=\s*([^\]]+)\s*\]\]", re.IGNORECASE)

VALID_STOREFRONTS = {
    "SWITCH_CORE",
    "ILLUMINATED_CONNECT",
    "AETHER_NET",
    "MATRIX_GPT",
    "POF1_FABRIC",
}
VALID_CONTINENTS = {
    "AFRICA",
    "EUROPE",
    "NORTH_AMERICA",
    "SOUTH_AMERICA",
    "ASIA",
    "OCEANIA",
}
VALID_SECTORS = {
    "RESIDENTIAL",
    "COMMERCIAL",
    "INDUSTRIAL",
    "PRIVATE_ENTERPRISE",
    "GOVERNMENT_TENDER",
}

JURISDICTION_LAWS = {
    "ZA": "POPIA Sec 69",
    "GB": "UK GDPR / PECR",
    "EU": "EU GDPR / AI Act Art 50",
    "US": "CAN-SPAM / CCPA",
    "AE": "UAE PDPL",
    "NG": "NDPA 2023",
    "IN": "DPDP Act 2023",
    "AU": "Spam Act / Privacy Act",
    "BR": "LGPD",
    "GLOBAL": "Baseline Consent & Transparency Policy",
}


def parse_assistant_actions(raw: str) -> dict:
    text = raw or ""
    actions = [
        {"type": m.group(1).strip().upper(), "value": m.group(2).strip()}
        for m in ACTION_TAG_REGEX.finditer(text)
        if m.group(2).strip()
    ]
    clean_text = re.sub(r"[ \t]{2,}", " ", ACTION_TAG_REGEX.sub("", text)).strip()
    return {"clean_text": clean_text, "actions": actions}


def _validate_https_portal_url(url: str) -> str:
    trimmed = (url or "").strip()
    parsed = urlparse(trimmed)
    if parsed.scheme != "https" or not parsed.netloc or "@" in parsed.netloc or "@" in trimmed:
        raise ValueError(
            "Outbound leads must originate strictly from curated public HTTPS portals without scraped personal PII."
        )
    return trimmed


def _resolve_jurisdiction(code: str) -> tuple[str, str]:
    norm = (code or "GLOBAL").strip().upper()
    resolved = norm if norm in JURISDICTION_LAWS else "GLOBAL"
    return resolved, JURISDICTION_LAWS[resolved]


def generate_outbound_bot_lead(
    market_code: str = "ZA",
    continent: str = "AFRICA",
    jurisdiction: str = "ZA",
    sector: str = "RESIDENTIAL",
    organization_name: str = "MDU Property Partner",
    public_https_portal_url: str = "https://activefibre.co.za",
    recommended_sku: str = "B2B_BULK_MDU",
    assigned_bot_id: str = "BOT-01",
) -> dict:
    portal_url = _validate_https_portal_url(public_https_portal_url)
    norm_continent = (continent or "").strip().upper()
    if norm_continent not in VALID_CONTINENTS:
        raise ValueError(f"Invalid continent '{continent}'. Allowed: {sorted(VALID_CONTINENTS)}.")
    norm_sector = (sector or "").strip().upper()
    if norm_sector not in VALID_SECTORS:
        raise ValueError(f"Invalid sector '{sector}'. Allowed: {sorted(VALID_SECTORS)}.")
    org = (organization_name or "").strip()
    if not org:
        raise ValueError("organization_name is required.")

    norm_market = (market_code or "ZA").strip().upper()
    norm_sku = (recommended_sku or "B2B_BULK_MDU").strip().upper()
    norm_bot = (assigned_bot_id or "BOT-01").strip().upper()
    jur_code, law_framework = _resolve_jurisdiction(jurisdiction)

    lead_id = f"OUT-{norm_market}-{secrets.randbelow(900000) + 100000}"
    contact_hash = hashlib.sha256(f"{norm_market}|{portal_url.lower()}|{org}".encode("utf-8")).hexdigest()

    return {
        "copyright": COPYRIGHT,
        "tagline": TAGLINE,
        "leadId": lead_id,
        "marketCode": norm_market,
        "continent": norm_continent,
        "jurisdiction": jur_code,
        "lawFramework": law_framework,
        "sector": norm_sector,
        "organizationName": org,
        "publicHttpsPortalUrl": portal_url,
        "contactHashSha256": contact_hash,
        "scrapedPersonalData": False,
        "consentGiven": False,
        "consentStatus": "PENDING_CONSENT",
        "humanApprovalRequired": True,
        "outboundDispatchState": "AWAITING_HUMAN_COMPLIANCE_APPROVAL",
        "settledRevenueBaseline": "ACTUAL R0.00",
        "assignedBotId": norm_bot,
        "recommendedSku": norm_sku,
        "http402CheckoutUrl": (
            f"https://switchuniversalconnectintegrated.com/checkout"
            f"?sku={quote(norm_sku, safe='')}&ref={quote(lead_id, safe='')}"
        ),
    }


def issue_v50_escrow_order(
    storefront: str = "SWITCH_CORE",
    sku: str = "FIBRE_100M_FREE6",
    currency: str = "ZAR",
    jurisdiction: str = "ZA",
    partner_ref: str = "UMHLANGA-01",
) -> dict:
    norm_storefront = (storefront or "").strip().upper()
    if norm_storefront not in VALID_STOREFRONTS:
        raise ValueError(
            f"Invalid storefront '{storefront}'. Allowed: {sorted(VALID_STOREFRONTS)}."
        )
    norm_sku = (sku or "").strip().upper()
    if not norm_sku:
        raise ValueError("sku is required.")
    norm_currency = (currency or "").strip().upper()
    if not re.fullmatch(r"[A-Z]{3}", norm_currency):
        raise ValueError("currency must be a 3-letter ISO code (e.g. ZAR, USD, GBP).")

    jur_code, law_framework = _resolve_jurisdiction(jurisdiction)
    safe_ref = (partner_ref or "UMHLANGA-01").strip()[:80]
    order_id = f"SU-V50-{secrets.randbelow(900000) + 100000}"
    u_pin = f"{secrets.randbelow(900000) + 100000}"
    lpa_host = "rsp.aether-net.super" if norm_storefront == "AETHER_NET" else "rsp.universalconnect.group"

    payload = json.dumps(
        {
            "orderId": order_id,
            "storefront": norm_storefront,
            "sku": norm_sku,
            "currency": norm_currency,
            "jurisdiction": jur_code,
            "partnerRef": safe_ref,
            "ts": datetime.now(timezone.utc).isoformat(),
        },
        sort_keys=True,
    )
    audit_hash = hashlib.sha3_512(payload.encode("utf-8")).hexdigest()[:32]
    wa_text = quote(
        f"Order {order_id} | Storefront: {norm_storefront} | SKU: {norm_sku} | Ref: {safe_ref}",
        safe="",
    )

    return {
        "copyright": COPYRIGHT,
        "tagline": TAGLINE,
        "orderId": order_id,
        "storefront": norm_storefront,
        "sku": norm_sku,
        "currency": norm_currency,
        "jurisdiction": jur_code,
        "lawFramework": law_framework,
        "httpStatus": 402,
        "gateState": "ESCROW_HOLD",
        "settledRevenueBaseline": "ACTUAL R0.00",
        "lpaActivationString": f"LPA:1${lpa_host}${order_id}",
        "offlineUssdPin": f"*120*789*{u_pin}#",
        "whatsappSupport": f"https://wa.me/{SUPPORT_WA_DIGITS}?text={wa_text}",
        "partnerRef": safe_ref,
        "auditHash": audit_hash,
    }


def ask_switch_gemini_v50(prompt: str, instructions: str) -> dict:
    normalized = (prompt or "").strip()
    if not normalized:
        raise ValueError("prompt is required.")

    if normalized.lower() in OPT_OUT_WORDS:
        return {
            "copyright": COPYRIGHT,
            "clean_text": (
                "Opt-out confirmed immediately. You have been unsubscribed from automated "
                "Switch Universal Connect Integrated (Pty) Ltd messages."
            ),
            "actions": [{"type": "OPT_OUT", "value": normalized.lower()}],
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
        tools=[issue_v50_escrow_order, generate_outbound_bot_lead],
    )

    last_err = None
    for model_name in ("gemini-4-hydrogen", "gemini-3.5-flash-lite", "gemini-2.5-flash"):
        try:
            resp = client.models.generate_content(model=model_name, contents=normalized, config=config)
            parsed = parse_assistant_actions(resp.text or "")
            return {
                "copyright": COPYRIGHT,
                "clean_text": parsed["clean_text"],
                "actions": parsed["actions"],
                "model_used": model_name,
            }
        except Exception as exc:
            last_err = exc

    raise RuntimeError(f"All Gemini models failed: {last_err}")


if __name__ == "__main__":
    print(
        json.dumps(
            {
                "escrowOrderSample": issue_v50_escrow_order(),
                "outboundLeadSample": generate_outbound_bot_lead(),
            },
            indent=2,
        )
    )
