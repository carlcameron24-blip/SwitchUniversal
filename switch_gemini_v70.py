# Save as: switch_gemini_v70.py
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
#
# V70 Super-Maximum Architecture Companion:
# - Firmware SHA3-512 & monotonic semantic-version anti-rollback verifier (fail-closed)
# - Hardware/Software capacity & solar autonomy estimator (1G..400G, ESTIMATE / CONCEPTUAL_RD)
# - Preserves DRY_RUN_ONLY, ACTUAL R0.00, R2,500,000 TARGET_NOT_SECURED, 7-word opt-out gate
# - Zero hardcoded secrets; guarded google-genai import for offline execution

import hashlib
import hmac
import json
import os
import re
from datetime import datetime, timezone

try:
    from google import genai
    from google.genai import types
except ImportError:
    genai = None  # type: ignore
    types = None  # type: ignore

COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
TAGLINE = "CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES."
VERSION = "V70_SUPER_MAXIMUM"
BASELINE_REVENUE = "ACTUAL R0.00"
FUNDING_TARGET = "R2,500,000 TARGET_NOT_SECURED"
EXECUTION_MODE = "DRY_RUN_ONLY"
OPT_OUT_WORDS = {"stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"}

HARDWARE_TIERS = {
    "POF1-HOME-1G-V7": {"gbps": 1, "watts": 18, "odm_deposit_zar": 2999},
    "POF1-METRO-10G-V7": {"gbps": 10, "watts": 65, "odm_deposit_zar": 14999},
    "POF1-AGG-100G-V7": {"gbps": 100, "watts": 380, "odm_deposit_zar": 125000},
    "POF1-CORE-400G-DWDM": {"gbps": 400, "watts": 950, "odm_deposit_zar": 385000},
    "SOLAR-MICRODC-72H": {"gbps": 25, "watts": 220, "odm_deposit_zar": 68500},
    "LIFI-OPTICAL-ARRAY-V7": {"gbps": 2, "watts": 24, "odm_deposit_zar": 4999},
}

FIRMWARE_BLUEPRINTS = {
    "FW-01-SECUREBOOT-PQC",
    "FW-02-EBPF-XDP-CORE",
    "FW-03-MPTCP-CAKE-FEC",
    "FW-04-TELEMETRY-100MS",
    "FW-05-OTA-AB-ROLLBACK",
    "FW-06-OPENWRT-HARDENED",
}

SEMVER_RE = re.compile(r"^v?(\d+)\.(\d+)\.(\d+)$", re.IGNORECASE)
HEX128_RE = re.compile(r"^[a-f0-9]{128}$")


def _parse_semver(value: str) -> tuple[int, int, int] | None:
    match = SEMVER_RE.match((value or "").strip())
    if not match:
        return None
    return int(match.group(1)), int(match.group(2)), int(match.group(3))


def verify_firmware_manifest(
    blueprint_code: str,
    firmware_version: str,
    minimum_allowed_version: str,
    payload_content: str,
    expected_sha3_512: str,
    signature_scheme: str = "ECDSA-P384+ML-DSA-87-ROADMAP",
) -> dict:
    bp = (blueprint_code or "").strip().upper()
    if bp not in FIRMWARE_BLUEPRINTS:
        return {"valid": False, "httpStatus": 400, "error": f"Unknown blueprint: {bp}"}

    v_target = _parse_semver(firmware_version)
    v_min = _parse_semver(minimum_allowed_version)
    if v_target is None or v_min is None:
        return {"valid": False, "httpStatus": 400, "error": "Invalid semantic version."}

    expected = (expected_sha3_512 or "").strip().lower()
    if not HEX128_RE.match(expected):
        return {"valid": False, "httpStatus": 400, "error": "expected_sha3_512 must be 128 hex chars."}

    computed = hashlib.sha3_512((payload_content or "").encode("utf-8")).hexdigest()
    digest_ok = hmac.compare_digest(computed, expected)
    rollback_ok = v_target >= v_min
    approved = digest_ok and rollback_ok

    reasons = []
    if not digest_ok:
        reasons.append("SHA3_512_CHECKSUM_MISMATCH")
    if not rollback_ok:
        reasons.append("ANTI_ROLLBACK_VERSION_DOWNGRADE_BLOCKED")

    return {
        "valid": True,
        "httpStatus": 200 if approved else 403,
        "copyright": COPYRIGHT,
        "version": VERSION,
        "blueprintCode": bp,
        "firmwareVersion": firmware_version,
        "minimumAllowedVersion": minimum_allowed_version,
        "signatureScheme": signature_scheme,
        "computedSha3_512": computed,
        "digestMatches": digest_ok,
        "antiRollbackPassed": rollback_ok,
        "gateState": "MANIFEST_INTEGRITY_VERIFIED_DRY_RUN" if approved else "REJECTED_SECURITY_GATE",
        "rejectionReasons": reasons,
        "executionMode": EXECUTION_MODE,
    }


def evaluate_capacity_profile(
    hardware_sku: str,
    node_count: int,
    uplink_redundancy: int = 3,
    solar_backup_hours: float = 24.0,
    region_count: int = 1,
) -> dict:
    sku = (hardware_sku or "").strip().upper()
    if sku not in HARDWARE_TIERS:
        return {"valid": False, "httpStatus": 400, "error": f"Unknown hardware SKU: {sku}"}

    nodes = int(node_count)
    if nodes < 1 or nodes > 10000:
        return {"valid": False, "httpStatus": 400, "error": "node_count must be between 1 and 10000."}

    spec = HARDWARE_TIERS[sku]
    red = max(1, min(5, int(uplink_redundancy)))
    hours = max(0.0, min(168.0, float(solar_backup_hours)))
    regions = max(1, min(5, int(region_count)))

    raw_gbps = spec["gbps"] * nodes
    effective_gbps = round(raw_gbps * 0.84, 2)
    fail_prob = (0.012 ** red) / max(1.0, regions ** 0.5)
    avail_pct = min(99.9999, round((1.0 - fail_prob) * 100.0, 4))
    total_kw = round((spec["watts"] * nodes) / 1000.0, 3)
    battery_kwh = round(total_kw * hours * 1.2, 2)
    escrow_zar = spec["odm_deposit_zar"] * nodes

    digest_payload = json.dumps(
        {
            "sku": sku,
            "nodes": nodes,
            "red": red,
            "hours": hours,
            "regions": regions,
            "effective_gbps": effective_gbps,
            "ts": datetime.now(timezone.utc).isoformat(),
        },
        sort_keys=True,
    )
    audit_hash = hashlib.sha3_512(digest_payload.encode("utf-8")).hexdigest()[:32]

    return {
        "valid": True,
        "httpStatus": 200,
        "copyright": COPYRIGHT,
        "version": VERSION,
        "metricType": "ESTIMATE",
        "classification": "CONCEPTUAL_RD",
        "executionMode": EXECUTION_MODE,
        "settledRevenueBaseline": BASELINE_REVENUE,
        "fundingTarget": FUNDING_TARGET,
        "envelope": {
            "rawFabricGbps": raw_gbps,
            "effectiveBondedGbps": effective_gbps,
            "targetAvailabilityPct": avail_pct,
            "telemetryCadenceMs": 100,
            "telemetryEventsPerSec": nodes * 10 * 6,
            "totalPowerKw": total_kw,
            "requiredBatteryKwh": battery_kwh,
            "odmEscrowDepositZar": escrow_zar,
            "founderOutOfPocketCapexZar": 0,
            "stockStatus": "PRE_ORDER_NOT_IN_STOCK",
            "typeApprovalRequired": True,
        },
        "auditHash": audit_hash,
    }


def ask_v70_architect(prompt: str) -> dict:
    text = (prompt or "").strip()
    if not text:
        raise ValueError("prompt is required.")
    if text.lower() in OPT_OUT_WORDS:
        return {
            "copyright": COPYRIGHT,
            "clean_text": "Opt-out confirmed immediately.",
            "model_used": "POLICY_ENGINE_IMMEDIATE",
        }
    if genai is None or types is None:
        raise ImportError("google-genai is required for live Gemini calls.")
    api_key = os.environ.get("GEMINI_API_KEY")
    if not api_key:
        raise RuntimeError("GEMINI_API_KEY environment variable is not set.")
    client = genai.Client(api_key=api_key)
    resp = client.models.generate_content(
        model="gemini-4-hydrogen",
        contents=text,
        config=types.GenerateContentConfig(
            system_instruction=f"Switch Universal Group {VERSION}. Attribution: {COPYRIGHT}. {BASELINE_REVENUE} | {FUNDING_TARGET} | {EXECUTION_MODE}.",
            temperature=0.2,
        ),
    )
    return {"copyright": COPYRIGHT, "clean_text": (resp.text or "").strip(), "model_used": "gemini-4-hydrogen"}


if __name__ == "__main__":
    sample_payload = "switch-pof1-v7.0.0-manifest"
    sample_hash = hashlib.sha3_512(sample_payload.encode("utf-8")).hexdigest()
    print(
        json.dumps(
            {
                "capacity400g": evaluate_capacity_profile("POF1-CORE-400G-DWDM", 4, 3, 48, 3),
                "manifestCheck": verify_firmware_manifest(
                    "FW-05-OTA-AB-ROLLBACK", "7.0.1", "7.0.0", sample_payload, sample_hash
                ),
            },
            indent=2,
        )
    )
