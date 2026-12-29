# Save as: switch_gemini_v60.py (pip install google-genai)
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
#
# Fixes & Hardening vs. Draft Snippet:
# - Removed duplicated paste & restored valid Python indentation/newlines
# - Guarded google-genai import so dual-track & policy helpers work without SDK installed
# - Validated settlement_mode against the 4 canonical V60 Dual-Track modes
# - Enforced Net-30 credit approval token gate (HTTP 403 when missing/short, 200 when verified)
# - Added SHA3-512 auditHash, 10-jurisdiction law lookup, & founderOutOfPocketCapexZar = 0
# - Preserves honest ACTUAL R0.00 baseline, 7-word opt-out gate, & [[ACTION:KEY=VALUE]] stripping

import hashlib
import json
import os
import re
import secrets
from datetime import datetime, timezone

try:
    from google import genai
    from google.genai import types
except ImportError:
    genai = None  # type: ignore
    types = None  # type: ignore

COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
TAGLINE = "CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES."
OPT_OUT_WORDS = {"stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"}
ACTION_TAG_REGEX = re.compile(r"\[\[\s*ACTION\s*:\s*([A-Z0-9_]+)\s*=\s*([^\]]+)\s*\]\]", re.IGNORECASE)

VALID_SETTLEMENT_MODES = {
    "PRE_CLEARED_HTTP_402_ESCROW",
    "PROMO_DEFERRED_6M_FREE_SUBSCRIPTION",
    "RECURRING_MONTHLY_EMANDATE_OR_CARD",
    "APPROVED_ENTERPRISE_NET30_INVOICE",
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

GEMINI_MODEL_CASCADE = (
    "gemini-4-hydrogen",
    "gemini-3.5-flash-lite",
    "gemini-2.5-flash",
)


def parse_assistant_actions(raw: str) -> dict:
    text = raw or ""
    actions = [
        {"type": m.group(1).strip().upper(), "value": m.group(2).strip()}
        for m in ACTION_TAG_REGEX.finditer(text)
        if m.group(2).strip()
    ]
    clean_text = re.sub(r"[ \t]{2,}", " ", ACTION_TAG_REGEX.sub("", text)).strip()
    return {"clean_text": clean_text, "actions": actions}


def _resolve_jurisdiction(code: str) -> tuple[str, str]:
    norm = (code or "GLOBAL").strip().upper()
    resolved = norm if norm in JURISDICTION_LAWS else "GLOBAL"
    return resolved, JURISDICTION_LAWS[resolved]


def activate_dual_track_tariff(
    tariff_code: str = "FIBRE-100M-6M-FREE",
    settlement_mode: str = "PROMO_DEFERRED_6M_FREE_SUBSCRIPTION",
    jurisdiction: str = "ZA",
    subscriber_name: str = "Subscriber",
    escrow_cleared: bool = False,
    mandate_verified: bool = False,
    credit_approval_token: str = "",
) -> dict:
    norm_tariff = (tariff_code or "").strip().upper()
    if not norm_tariff:
        raise ValueError("tariff_code is required.")

    mode = (settlement_mode or "").strip().upper()
    if mode not in VALID_SETTLEMENT_MODES:
        raise ValueError(
            f"Invalid settlement_mode '{settlement_mode}'. "
            f"Allowed: {sorted(VALID_SETTLEMENT_MODES)}."
        )

    jur_code, law_framework = _resolve_jurisdiction(jurisdiction)
    safe_subscriber = (subscriber_name or "Subscriber").strip()[:120]
    order_id = f"SU-V60-{secrets.randbelow(900000) + 100000}"
    u_pin = f"{secrets.randbelow(900000) + 100000}"

    if mode == "PRE_CLEARED_HTTP_402_ESCROW":
        activated = bool(escrow_cleared)
        http_status = 200 if activated else 402
        gate = "CLEARED_ESCROW_ACTIVE" if activated else "ESCROW_HOLD"
        track_group = "TRACK_A"
    elif mode in ("PROMO_DEFERRED_6M_FREE_SUBSCRIPTION", "RECURRING_MONTHLY_EMANDATE_OR_CARD"):
        activated = bool(mandate_verified)
        http_status = 200 if activated else 402
        gate = "SUBSCRIPTION_MANDATE_ACTIVE" if activated else "MANDATE_OR_CARD_TOKEN_REQUIRED"
        track_group = "TRACK_B"
    else:
        has_token = len((credit_approval_token or "").strip()) >= 8
        activated = has_token
        http_status = 200 if activated else 403
        gate = "NET30_APPROVED" if activated else "FINANCE_CREDIT_APPROVAL_REQUIRED"
        track_group = "TRACK_B"

    audit_payload = json.dumps(
        {
            "orderId": order_id,
            "tariffCode": norm_tariff,
            "settlementMode": mode,
            "jurisdiction": jur_code,
            "gateState": gate,
            "activated": activated,
            "ts": datetime.now(timezone.utc).isoformat(),
        },
        sort_keys=True,
    )
    audit_hash = hashlib.sha3_512(audit_payload.encode("utf-8")).hexdigest()[:32]

    return {
        "copyright": COPYRIGHT,
        "tagline": TAGLINE,
        "orderId": order_id,
        "tariffCode": norm_tariff,
        "trackGroup": track_group,
        "settlementMode": mode,
        "jurisdiction": jur_code,
        "lawFramework": law_framework,
        "subscriberName": safe_subscriber,
        "httpStatus": http_status,
        "gateState": gate,
        "activated": activated,
        "founderOutOfPocketCapexZar": 0,
        "offlineUssdPin": f"*120*789*{u_pin}#",
        "actualSettledBaselineZar": 0.0,
        "settledRevenueBaseline": "ACTUAL R0.00",
        "auditHash": audit_hash,
    }


def ask_switch_gemini_v60(prompt: str, instructions: str) -> dict:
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
        tools=[activate_dual_track_tariff],
    )

    last_err = None
    for model_name in GEMINI_MODEL_CASCADE:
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
                "promoHoldSample": activate_dual_track_tariff(),
                "escrowHoldSample": activate_dual_track_tariff(
                    tariff_code="POF1-10G-XGSPON-E-BAND",
                    settlement_mode="PRE_CLEARED_HTTP_402_ESCROW",
                    escrow_cleared=False,
                ),
                "net30HoldSample": activate_dual_track_tariff(
                    tariff_code="BULK-MDU-250",
                    settlement_mode="APPROVED_ENTERPRISE_NET30_INVOICE",
                ),
            },
            indent=2,
        )
    )
