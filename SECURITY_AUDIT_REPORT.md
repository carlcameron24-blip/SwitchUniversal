# SWITCH UNIVERSAL GROUP — SECURITY & GOVERNANCE AUDIT REPORT

**Document ID:** `SUR-SEC-2026-v1.1.0`  
**Classification:** STRICTLY CONFIDENTIAL — EXECUTIVE & ENGINEERING  
**Company:** Switch Universal Connect Integrated (Pty) Ltd  
**Public Brand:** Switch Universal Group  
**Copyright:** © 2026 Switch Universal Connect Integrated (Pty) Ltd  
**Auditor Role:** Lead Security & Compliance Engineer  
**Date:** 2026-12-15  

---

## 1. Executive Security Summary

Switch Universal Group CORE v1.1.0 was audited for compliance with POPIA, GDPR, PCI-DSS (SAQ-A non-custodial scope), and OWASP Top 10 API Security Risks. All core principles of Zero-Trust architecture, strict non-custodial compliance, least-privilege RBAC, and server-side secret isolation have been verified.

---

## 2. Security Controls & Evaluation Findings

### Authentication & Credential Storage
- **Password Hashing**: Implemented using Node.js native `crypto.scryptSync` with a unique cryptographically random 16-byte salt per user. Plaintext passwords are never persisted.
- **Account Lockout**: Automated defense against credential stuffing and brute-force attacks locks accounts for 15 minutes after 5 consecutive failed login attempts.
- **Session Tokens**: Session tokens are hashed via SHA-256 before storage in database/in-memory indices. Tokens are revocable upon logout or security events.
- **MFA Enforceability**: TOTP-compatible multi-factor authentication challenges are enforced before session issuance for privileged accounts.

### Access Control & Tenant Isolation
- **Role-Based Access Control (RBAC)**: Strict role separation enforces least-privilege authorization (`SUPER_ADMIN`, `OPERATOR`, `PARTNER`, `CUSTOMER`, `VIEWER`). Privileged registration routes require `SUPER_ADMIN` authorization.
- **Tenant Separation**: Database foreign keys and API middleware enforce tenant boundaries across the six operating subsidiaries.

### Payment & Data Handling Safeguards
- **Non-Custodial Architecture**: SwitchList Universal, SwitchWealth Universal, and SwitchVoyage & Insure Universal do NOT hold customer funds, operate escrow, or take deposits.
- **Zero Card Data Storage**: Card data is never captured, processed, or stored on Switch Universal infrastructure.
- **Webhook Authenticity**: Inbound payment webhooks require HMAC SHA-256 signature verification (`X-Switch-Signature`) and idempotency keys to eliminate replay attacks.
- **HTTP 402 Gate**: Pre-provisioning payment checks ensure zero unauthorized network resource allocation.

### Regulatory Compliance & Consumer Protection
- **POPIA / GDPR Consent**: Customer enquiries, CRM contacts, and third-party partner referrals require recorded affirmative consent before transmission.
- **Transparent Labelling**: Financial metrics are strictly segregated into `ACTUAL` (settled), `ESTIMATE` (modeled), and `PROJECTION` (forward pipeline). Current live revenue figures display R0.00 until cleared settlement evidence is logged.
- **AI Response Disclosures**: Every SwitchGPT inference response explicitly identifies itself as an AI-generated output under corporate parameters.

---

## 3. Vulnerability Assessment Matrix

| Threat Category | Risk Level | Mitigation Status | Implemented Control |
|---|---|---|---|
| **SQL / Command Injection** | HIGH | MITIGATED | Parameterized SQL queries and typed ORM/in-memory abstractions. |
| **Broken Authentication** | HIGH | MITIGATED | Salted scrypt hashing, lockout on 5 failures, revocable session hashes. |
| **Sensitive Data Exposure** | HIGH | MITIGATED | Zero API key hardcoding; AWS Secrets Manager & `.env.example` templates. |
| **Unlicensed Custody Risk** | CRITICAL | MITIGATED | Strict non-custodial referral and webhook-based checkout architecture. |
| **Replay Attacks** | MEDIUM | MITIGATED | Idempotency keys enforced on payment webhooks and AI requests. |

---

**© 2026 Switch Universal Connect Integrated (Pty) Ltd. All rights reserved.**
