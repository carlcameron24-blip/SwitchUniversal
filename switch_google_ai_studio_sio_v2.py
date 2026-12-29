# Save as: switch_google_ai_studio_sio_v2.py (pip install google-genai)
"""
Switch Universal Group — Google AI Studio SIO v2 Python Integration
Headquartered in Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (af-south-1).
Includes all 9 Core Operating Entities, AETHER-NeT SUPER v8, and Illuminated-Connect Sovereign Master OS v6.0.
© 2026 Switch Universal Connect Integrated (Pty) Ltd.
"""

import os
import json
import hashlib
import secrets
from typing import Dict, Any

try:
    from google import genai
    from google.genai import types
except ImportError:
    genai = None  # type: ignore
    types = None  # type: ignore


import re

ACTION_TAG_PATTERN = re.compile(r"\[\[ACTION:([A-Z0-9_]+)=([^\]]+)\]\]")


def extract_action_tags(raw_text: str) -> list:
    return [{"key": m.group(1).strip(), "value": m.group(2).strip()} for m in ACTION_TAG_PATTERN.finditer(raw_text)]


def strip_action_tags(raw_text: str) -> str:
    cleaned = ACTION_TAG_PATTERN.sub("", raw_text)
    cleaned = re.sub(r"[ \t]{2,}", " ", cleaned)
    cleaned = re.sub(r"\n{3,}", "\n\n", cleaned)
    return cleaned.strip()


SYSTEM_INSTRUCTION = """
You are SwitchGPT / Principal Operations Intelligence for Switch Universal Group.
Public attribution must ALWAYS be exclusively: © 2026 Switch Universal Connect Integrated (Pty) Ltd.
Headquarters: Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (af-south-1) • Support: +27 73 377 7093 • USSD: *120*789#.

STOREFRONT & ARCHITECTURAL STRUCTURE (V45 — SEPARATE STOREFRONTS, UNIFIED SIO v2.0 + V45 CORE):
- Keep all customer-facing storefronts separate and independent until profit and customer milestones trigger Phase 2+ unification:
  1. Switch Universal CORE (index.html): Residential & SME connectivity (Switch True Fibre™ 50M–10G, First 6 Months FREE on 100 Mbps then R499/mo, SwitchWAN™ Free Overlay R0/mo & Dual-Bonded <4.2ms failover, SwitchLiFi™ IEEE 802.11bb, 100% Digital QR eSIMs across 195 countries + FREE unlimited calls & texts, Bulk MDU R149–R349/unit/mo, Switch-Guard™ R99/mo with R20,000 tariff warranty, SwitchTV™ Free Forever 120+ HD channels, & SwitchStage™ 100% subscription plans R0/R299/R799/mo — NO 80/20 revenue split).
  2. Illuminated-Connect (illuminated-connect.html — Sovereign Master OS v6.0): Standalone B2B/enterprise/BPO & omni-medium connectivity (17 Paid SKUs zero R0 tiers, 60 bots / 6 squads, 42 curated public HTTPS partner portals, 9 indicative currencies, HTTP 402 ESCROW_HOLD + 7-day pilot deposit gate).
  3. AETHER-NeT SUPER v8 (aether-net.html): Standalone global VNO (aether-net.super & universalconnect.group, GSMA SGP.22 LPA rsp.aether-net.super / rsp.universalconnect.group, com.aistudio.aethernetsuper.vxkrmq, 18 streams, 9 playbooks, net P&L engine & 15 AI specialists).
  4. The Matrix GPT™ (matrix-gpt.html — Division 08): Standalone 75+ deep-reasoning & frontier AI model studio (6 commercial tiers R0/R199/R449/R899/R1,999/R4,999/mo + R0.00/mo Sovereign Founder Edition).

NINE CORE OPERATING ENTITIES & V45 SOVEREIGN ENTERPRISE WAVE:
1. Switch Universal CORE (AS329000 BGP backbone, 195 countries, 45 currencies, SwitchID PQC-1024).
2. SwitchCare Universal BPO (24/7 omnichannel care, coaching & SLA escalation).
3. SwitchGPT & The Matrix GPT™ (live Gemini AI assistant + 75+ multi-model gateway via server-side env keys).
4. SwitchList Universal (non-custodial Safe-Escrow 2.0 marketplace with live WebRTC inspection & HTTP 402 settlement locks).
5. SwitchWealth Universal (SIO-TREASURY-V45: 45-currency liquidity insights, SwitchLedger reconciliation & consent-based referrals to regulated FSPs; zero unauthorised deposit-taking/asset management/yield promises).
6. SwitchVoyage & Insure Universal (195-country eSIM/travel discovery & authorised broker referrals; zero direct underwriting).
7. Switch Research (market intelligence, LiFi mesh & Quantum QAOA R&D, Matrix Digital-Twin V45).
8. AETHER-NeT SUPER (v8) & AETHER-ORBIT-SDN.
9. Illuminated-Connect (Sovereign Master OS v6.0) & SIO-ENERGY-GRID.

COMPLIANCE & HONESTY RULES (NON-NEGOTIABLE):
- Enforce The Five Official O's.
- 10-Jurisdiction Policy Engine (ZA, GB, EU, US, AE, NG, IN, AU, BR, GLOBAL) with localized AI disclosures, SHA-256 contact hashes, and 7 opt-out words (stop, unsubscribe, opt out, opt-out, pare, arreter, stopp).
- Strip all [[ACTION:KEY=VALUE]] tags before display/TTS while executing valid action tags cleanly.
- Live settled baseline revenue is ACTUAL R0.00 until cleared receipts post. Never fabricate live metrics; label ACTUAL, ESTIMATE, PROJECTION, BLUEPRINT, or CONCEPTUAL R&D.
- Keep private founder details strictly confidential.
""".strip()

SOVEREIGN_POLICIES: Dict[str, Dict[str, str]] = {
    "ZA": {"code": "ZA", "privacyLaw": "POPIA Sec 69", "telecomLaw": "ICASA / CPA", "paymentRail": "PayFast / Paystack ZAR / Ozow Instant EFT"},
    "GB": {"code": "GB", "privacyLaw": "UK GDPR / PECR", "telecomLaw": "Ofcom General Conditions", "paymentRail": "Stripe GBP / Faster Payments"},
    "EU": {"code": "EU", "privacyLaw": "GDPR Art. 6 & 21", "telecomLaw": "EU AI Act Art. 50 / EECC", "paymentRail": "Stripe EUR / SEPA Instant"},
    "US": {"code": "US", "privacyLaw": "CCPA / CPRA", "telecomLaw": "FCC TCPA / CAN-SPAM", "paymentRail": "Stripe USD / ACH"},
    "AE": {"code": "AE", "privacyLaw": "UAE PDPL (Decree-Law 45)", "telecomLaw": "TDRA", "paymentRail": "Stripe AED / Telr"},
    "NG": {"code": "NG", "privacyLaw": "NDPA 2023", "telecomLaw": "NCC", "paymentRail": "Paystack NGN"},
    "IN": {"code": "IN", "privacyLaw": "DPDP Act 2023", "telecomLaw": "TRAI", "paymentRail": "Razorpay / Stripe INR"},
    "AU": {"code": "AU", "privacyLaw": "Privacy Act 1988", "telecomLaw": "ACMA Spam Act", "paymentRail": "Stripe AUD / PayID"},
    "BR": {"code": "BR", "privacyLaw": "LGPD (Law 13.709)", "telecomLaw": "ANATEL", "paymentRail": "Stripe BRL / Pix"},
    "GLOBAL": {"code": "GLOBAL", "privacyLaw": "Strictest Global Opt-In", "telecomLaw": "International B2B Disclosures", "paymentRail": "Stripe Multi-Currency"},
}


def resolve_sovereign_policy(country_code: str = "ZA") -> Dict[str, Any]:
    code = (country_code or "GLOBAL").upper()
    eu_members = {"DE", "FR", "ES", "IT", "NL", "BE", "PT", "IE", "AT", "PL", "SE", "FI"}
    key = code if code in SOVEREIGN_POLICIES else ("EU" if code in eu_members else "GLOBAL")
    return {
        "organization": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
        "requestedCountryCode": code,
        "policy": SOVEREIGN_POLICIES[key],
        "optOutKeywords": ["stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"],
    }


def evaluate_escrow_activation(
    plan_sku: str,
    settled_upfront_zar: float,
    required_upfront_zar: float,
    country_code: str = "ZA",
) -> Dict[str, Any]:
    activated = required_upfront_zar > 0 and settled_upfront_zar >= required_upfront_zar
    return {
        "organization": "© 2026 Switch Universal Connect Integrated (Pty) Ltd",
        "planSku": plan_sku.upper(),
        "countryCode": country_code.upper(),
        "httpStatus": 200 if activated else 402,
        "status": "ACTIVATED" if activated else "ESCROW_HOLD",
        "activated": activated,
        "settledUpfrontZar": settled_upfront_zar,
        "requiredUpfrontZar": required_upfront_zar,
        "deficitZar": round(max(0.0, required_upfront_zar - settled_upfront_zar), 2),
        "zeroFreeTiersEnforced": True,
    }


def issue_global_activation(
    sku: str,
    country_code: str = "ZA",
    postcode: str = "4068",
    currency: str = "ZAR",
    payment_rail: str = "PAYSHAP_INSTANT",
) -> dict:
    order_ref = f"SU-GAS-{secrets.randbelow(900000) + 100000}"
    pin = f"{secrets.randbelow(900000) + 100000}"
    audit_hash = hashlib.sha3_512(f"{order_ref}:{sku}:{country_code}:{currency}".encode()).hexdigest()[:32]
    return {
        "organization": "Switch Universal Connect Integrated (Pty) Ltd",
        "orderRef": order_ref,
        "sku": sku.upper(),
        "countryCode": country_code.upper(),
        "postcode": postcode,
        "currency": currency.upper(),
        "paymentRail": payment_rail.upper(),
        "esimLpa": f"LPA:1$smdp.switchuniversal.global${order_ref}",
        "pppoeUser": f"{order_ref.lower()}@as329000.switchfibre.net",
        "anycastDns": ["1.1.1.1", "9.9.9.9"],
        "offlineUssdPin": f"*120*789*{pin}#",
        "whatsappSupport": "https://wa.me/27733777093",
        "auditHash": audit_hash,
    }


SUPER_LANGUAGE_MODELS = [
    {"id": "switch-quantum-fusion", "name": "Switch Universal Quantum Fusion (Auto-Route)", "provider": "Switch Universal Group (af-south-1)"},
    {"id": "gemini-4-hydrogen", "name": "Gemini 4 Hydrogen (Live Flagship)", "provider": "Google DeepMind / Firebase AI Logic"},
    {"id": "gemini-3.5-flash-lite", "name": "Gemini 3.5 Flash-Lite (Fast Failover)", "provider": "Google DeepMind / Firebase AI Logic"},
    {"id": "claude-3-7-sonnet", "name": "Claude 3.7 Sonnet Hybrid Reasoning", "provider": "Anthropic"},
    {"id": "claude-3-5-opus", "name": "Claude 3.5 Opus Enterprise", "provider": "Anthropic"},
    {"id": "o3-mini", "name": "o3-mini High-Reasoning", "provider": "OpenAI"},
    {"id": "gpt-4o", "name": "GPT-4o Omni-Pro", "provider": "OpenAI"},
    {"id": "deepseek-r1", "name": "DeepSeek-R1 Super-Reasoning", "provider": "DeepSeek AI"},
    {"id": "deepseek-v3", "name": "DeepSeek-V3 671B MoE", "provider": "DeepSeek AI"},
    {"id": "llama-3-3-70b", "name": "Llama 3.3 70B Sovereign Quantum", "provider": "Meta AI / Sovereign Local"},
    {"id": "mistral-large-2", "name": "Mistral Large 2 Enterprise", "provider": "Mistral AI"},
]


def run_google_ai_studio(prompt: str, model: str = "gemini-4-hydrogen") -> str:
    if genai is None or types is None:
        raise ImportError("google-genai package is required. Run 'pip install google-genai'.")

    api_key = os.environ.get("GEMINI_API_KEY")
    if not api_key:
        raise RuntimeError("GEMINI_API_KEY environment variable is not set.")

    primary_model = os.environ.get("GEMINI_MODEL", model)
    fallback_model = "gemini-3.5-flash-lite"
    client = genai.Client(api_key=api_key)
    config = types.GenerateContentConfig(
        system_instruction=SYSTEM_INSTRUCTION,
        temperature=0.2,
        tools=[issue_global_activation, resolve_sovereign_policy, evaluate_escrow_activation],
    )
    try:
        response = client.models.generate_content(model=primary_model, contents=prompt, config=config)
    except Exception:
        if primary_model == fallback_model:
            raise
        response = client.models.generate_content(model=fallback_model, contents=prompt, config=config)
    return response.text or ""


if __name__ == "__main__":
    ticket = issue_global_activation(
        sku="WAN-1G-BONDED",
        country_code="ZA",
        postcode="4068",
        currency="ZAR",
        payment_rail="PAYSHAP_INSTANT",
    )
    policy = resolve_sovereign_policy("ZA")
    escrow = evaluate_escrow_activation("STARTUP_BPO_POD", 500.0, 999.0, "ZA")
    print("[Switch Universal SIO v2] Activation + Sovereign Master OS v6.0 Check:")
    print(json.dumps({"ticket": ticket, "policy": policy, "escrow": escrow}, indent=2))
