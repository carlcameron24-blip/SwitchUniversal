package com.example.switchuniversal.data.repository

import java.security.MessageDigest
import java.util.Locale

/**
 * Illuminated-Connect Sovereign Master OS v6.0 — Global Compliance Policies,
 * 17-SKU Service Catalog, Multi-Language Opt-Out Engine & Escrow Activation Gate.
 *
 * Integrated across the entire Switch Universal Group (Android, Lead Bots & Fastify API).
 * Note: Privacy/telecom references and payment rails reflect architectural compliance targets
 * and require jurisdiction-specific legal review prior to commercial launch.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

data class GlobalCountryPolicy(
    val code: String,
    val region: String,
    val privacyLaw: String,
    val telecomLaw: String,
    val timezone: String,
    val ismBandMhz: Int,
    val currency: String,
    val paymentRail: String,
    val aiDisclosure: String
)

enum class SovereignSkuGroup(val label: String) {
    BPO("BPO"),
    HOME_MESH("Home / Mesh"),
    WHOLESALE("Wholesale"),
    COMMERCIAL("Commercial"),
    PARTNER("Partner")
}

data class SovereignServiceSku(
    val sku: String,
    val group: SovereignSkuGroup,
    val monthlyZar: Double,
    val upfrontZar: Double,
    val symMbps: Int,
    val mins: Int,
    val tokens: Long
)

data class EscrowActivationResult(
    val activated: Boolean,
    val status: String, // "ACTIVATED", "ESCROW_HOLD", "REJECTED_UNKNOWN_SKU", "MANDATE_REQUIRED"
    val reason: String,
    val policy: GlobalCountryPolicy,
    val sku: SovereignServiceSku? = null,
    val requiredUpfrontZar: Double = 0.0
)

object SovereignComplianceCatalog {

    val euMemberCodes: Set<String> = setOf(
        "DE", "FR", "NL", "ES", "IT", "IE", "PT", "BE", "SE", "PL", "AT", "GR"
    )

    val optOutWords: List<String> = listOf(
        "stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"
    )

    val defaultGlobalPolicy: GlobalCountryPolicy = GlobalCountryPolicy(
        code = "GLOBAL",
        region = "International (195+ Countries)",
        privacyLaw = "ISO-27001 / GDPR-Equivalent Cross-Border Standard",
        telecomLaw = "ITU-R License-Exempt 2.4/5.8/60 GHz & Optical Li-Fi",
        timezone = "UTC",
        ismBandMhz = 2400,
        currency = "USD",
        paymentRail = "Stripe Global / Card",
        aiDisclosure = "Connected to Illuminated-Connect AI-assisted global service."
    )

    val countryPolicies: Map<String, GlobalCountryPolicy> = mapOf(
        "ZA" to GlobalCountryPolicy(
            code = "ZA",
            region = "South Africa",
            privacyLaw = "POPIA (Act 4 of 2013)",
            telecomLaw = "POPIA Section 69 Opt-In & ICASA Type-Approved",
            timezone = "Africa/Johannesburg",
            ismBandMhz = 868,
            currency = "ZAR",
            paymentRail = "Paystack / Ozow Instant EFT (Zero Chargeback)",
            aiDisclosure = "Illuminated-Connect AI-assisted desk compliant with POPIA."
        ),
        "GB" to GlobalCountryPolicy(
            code = "GB",
            region = "United Kingdom",
            privacyLaw = "UK GDPR & Data Protection Act 2018",
            telecomLaw = "PECR & Ofcom License-Exempt SRD",
            timezone = "Europe/London",
            ismBandMhz = 868,
            currency = "GBP",
            paymentRail = "Stripe UK / Faster Payments",
            aiDisclosure = "Illuminated-Connect AI-assisted specialist compliant with UK GDPR."
        ),
        "EU" to GlobalCountryPolicy(
            code = "EU",
            region = "European Union (GDPR / EU AI Act)",
            privacyLaw = "EU GDPR (Auto-SCCs Attached)",
            telecomLaw = "EU ePrivacy, EU AI Act Art. 50 & ETSI/CE",
            timezone = "Europe/Berlin",
            ismBandMhz = 868,
            currency = "EUR",
            paymentRail = "Stripe SEPA / Card",
            aiDisclosure = "Transparency Notice (EU AI Act): You are interacting with an AI-assisted agent."
        ),
        "US" to GlobalCountryPolicy(
            code = "US",
            region = "United States",
            privacyLaw = "CCPA / CPRA & State Privacy Laws",
            telecomLaw = "TCPA, FCC AI Voice Rule & FCC Part 15",
            timezone = "America/New_York",
            ismBandMhz = 915,
            currency = "USD",
            paymentRail = "Stripe US / ACH / Link",
            aiDisclosure = "Illuminated-Connect AI-assisted call/chat compliant with FCC & TCPA."
        ),
        "AE" to GlobalCountryPolicy(
            code = "AE",
            region = "UAE & GCC",
            privacyLaw = "UAE Federal Decree-Law No. 45 (PDPL)",
            telecomLaw = "TDRA Regulations & License-Exempt ISM",
            timezone = "Asia/Dubai",
            ismBandMhz = 868,
            currency = "AED",
            paymentRail = "Stripe GCC / Card",
            aiDisclosure = "Illuminated-Connect AI Concierge compliant with UAE PDPL."
        ),
        "NG" to GlobalCountryPolicy(
            code = "NG",
            region = "Nigeria",
            privacyLaw = "Nigeria Data Protection Act (NDPA/NDPR)",
            telecomLaw = "NCC DND Compliance & Type-Approved ISM",
            timezone = "Africa/Lagos",
            ismBandMhz = 868,
            currency = "NGN",
            paymentRail = "Paystack NGN Instant Transfer",
            aiDisclosure = "Illuminated-Connect AI-assisted desk compliant with Nigeria NDPA."
        ),
        "IN" to GlobalCountryPolicy(
            code = "IN",
            region = "India",
            privacyLaw = "Digital Personal Data Protection Act (DPDP 2023)",
            telecomLaw = "TRAI DND & WPC 865–867 MHz License-Exempt",
            timezone = "Asia/Kolkata",
            ismBandMhz = 866,
            currency = "INR",
            paymentRail = "Razorpay UPI / NetBanking",
            aiDisclosure = "Illuminated-Connect AI assistant compliant with India DPDP Act."
        ),
        "AU" to GlobalCountryPolicy(
            code = "AU",
            region = "Australia & New Zealand",
            privacyLaw = "Australian Privacy Act (APPs)",
            telecomLaw = "Spam Act 2003, DNCR & ACMA 915 MHz Class License",
            timezone = "Australia/Sydney",
            ismBandMhz = 915,
            currency = "AUD",
            paymentRail = "Stripe AU / PayID",
            aiDisclosure = "Illuminated-Connect AI assistant compliant with Australian Privacy Principles."
        ),
        "BR" to GlobalCountryPolicy(
            code = "BR",
            region = "Brazil & LATAM",
            privacyLaw = "Lei Geral de Protecao de Dados (LGPD)",
            telecomLaw = "ANATEL 915 MHz & LGPD Opt-In Rules",
            timezone = "America/Sao_Paulo",
            ismBandMhz = 915,
            currency = "BRL",
            paymentRail = "Stripe Brazil / PIX",
            aiDisclosure = "Atendimento assistido por IA Illuminated-Connect em conformidade com a LGPD."
        )
    )

    val serviceCatalog: List<SovereignServiceSku> = listOf(
        // BPO
        SovereignServiceSku("IC_GHOSTBRIDGE_OVERFLOW", SovereignSkuGroup.BPO, 4499.0, 1499.0, 0, 750, 500_000L),
        SovereignServiceSku("STARTUP_BPO_POD", SovereignSkuGroup.BPO, 8499.0, 1499.0, 0, 1500, 1_000_000L),
        SovereignServiceSku("GROWTH_BPO_ENGINE", SovereignSkuGroup.BPO, 24999.0, 2499.0, 0, 5000, 3_000_000L),
        SovereignServiceSku("ENTERPRISE_BPO_FLOOR", SovereignSkuGroup.BPO, 79999.0, 4999.0, 1000, 20000, 15_000_000L),
        // Home / Mesh
        SovereignServiceSku("IC_HOME_STARTER_250", SovereignSkuGroup.HOME_MESH, 299.0, 890.0, 250, 300, 150_000L),
        SovereignServiceSku("IC_HOME_SOLAR_LUMEN_500", SovereignSkuGroup.HOME_MESH, 499.0, 1690.0, 500, 600, 250_000L),
        SovereignServiceSku("IC_HOME_HOMESTEAD_20KM", SovereignSkuGroup.HOME_MESH, 599.0, 2790.0, 250, 1000, 250_000L),
        SovereignServiceSku("IC_HOME_AIRFIBER_2_5GIG", SovereignSkuGroup.HOME_MESH, 799.0, 2490.0, 2500, 1500, 500_000L),
        SovereignServiceSku("IC_TRANSIT_MESH_FLEET", SovereignSkuGroup.HOME_MESH, 299.0, 1650.0, 100, 200, 150_000L),
        // Wholesale
        SovereignServiceSku("IC_WHOLESALE_40_SEAT", SovereignSkuGroup.WHOLESALE, 12999.0, 1499.0, 0, 25000, 8_000_000L),
        SovereignServiceSku("IC_WHOLESALE_150_FLOOR", SovereignSkuGroup.WHOLESALE, 34999.0, 2999.0, 0, 85000, 20_000_000L),
        SovereignServiceSku("IC_WHOLESALE_CARRIER", SovereignSkuGroup.WHOLESALE, 69999.0, 5999.0, 0, 200000, 50_000_000L),
        // Commercial
        SovereignServiceSku("IC_TESLA_DESK_VENUE", SovereignSkuGroup.COMMERCIAL, 699.0, 550.0, 250, 1000, 300_000L),
        SovereignServiceSku("IC_ZEROWIRE_RIS_OFFICE", SovereignSkuGroup.COMMERCIAL, 2999.0, 1850.0, 1000, 3000, 1_000_000L),
        // Partner
        SovereignServiceSku("IC_PARTNER_AGENCY_10", SovereignSkuGroup.PARTNER, 4999.0, 1999.0, 0, 3000, 2_000_000L),
        SovereignServiceSku("IC_PARTNER_RESELLER_50", SovereignSkuGroup.PARTNER, 14999.0, 4500.0, 0, 10000, 6_000_000L),
        SovereignServiceSku("IC_PARTNER_SOVEREIGN", SovereignSkuGroup.PARTNER, 39999.0, 9500.0, 0, 30000, 15_000_000L)
    )

    fun resolveCountryPolicy(countryCode: String): GlobalCountryPolicy {
        val cc = countryCode.trim().uppercase(Locale.US)
        if (cc in euMemberCodes) return countryPolicies["EU"] ?: defaultGlobalPolicy
        return countryPolicies[cc] ?: defaultGlobalPolicy
    }

    fun resolvePolicyForRegion(region: String): GlobalCountryPolicy = when (region.trim().lowercase(Locale.US)) {
        "africa" -> resolveCountryPolicy("ZA")
        "europe" -> resolveCountryPolicy("EU")
        "north america" -> resolveCountryPolicy("US")
        "latin america" -> resolveCountryPolicy("BR")
        "middle east" -> resolveCountryPolicy("AE")
        "asia-pacific" -> resolveCountryPolicy("IN")
        else -> defaultGlobalPolicy
    }

    fun isOptOutMessage(message: String): Boolean {
        val normalized = message.trim().lowercase(Locale.US)
        if (normalized.isEmpty()) return false
        return optOutWords.any { word ->
            Regex("\\b${Regex.escape(word)}\\b").containsMatchIn(normalized)
        }
    }

    fun hashContactSha256(contact: String): String {
        val normalized = contact.trim().lowercase(Locale.US)
        val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * Enforces the Sovereign OS v6.0 Escrow Settlement & 7-Day Pilot Mandate Gate
     * (aligned with the Switch Universal Group HTTP 402 payment-clearance rule).
     */
    fun evaluateEscrowActivation(
        planSku: String,
        countryCode: String,
        settledUpfrontZar: Double,
        isUnlimited7DayPilot: Boolean = false,
        mandateToken: String = ""
    ): EscrowActivationResult {
        val policy = resolveCountryPolicy(countryCode)
        val key = planSku.trim().uppercase(Locale.US)
        val sku = serviceCatalog.firstOrNull { it.sku == key }
            ?: return EscrowActivationResult(
                activated = false,
                status = "REJECTED_UNKNOWN_SKU",
                reason = "Unknown SKU: $key",
                policy = policy
            )

        if (settledUpfrontZar < sku.upfrontZar) {
            return EscrowActivationResult(
                activated = false,
                status = "ESCROW_HOLD",
                reason = "ESCROW_HOLD: Settled R${"%.0f".format(Locale.US, settledUpfrontZar)} is below required upfront R${"%.0f".format(Locale.US, sku.upfrontZar)} via ${policy.paymentRail}.",
                policy = policy,
                sku = sku,
                requiredUpfrontZar = sku.upfrontZar
            )
        }

        if (isUnlimited7DayPilot && mandateToken.isBlank()) {
            return EscrowActivationResult(
                activated = false,
                status = "MANDATE_REQUIRED",
                reason = "MANDATE_REQUIRED: 7-day unlimited pilot requires a signed recurring payment mandate token.",
                policy = policy,
                sku = sku,
                requiredUpfrontZar = sku.upfrontZar
            )
        }

        return EscrowActivationResult(
            activated = true,
            status = "ACTIVATED",
            reason = if (isUnlimited7DayPilot) {
                "7-day unlimited pilot authorized (${policy.privacyLaw} • ${policy.paymentRail})."
            } else {
                "Account cleared for activation (${sku.sku} • ${policy.privacyLaw})."
            },
            policy = policy,
            sku = sku,
            requiredUpfrontZar = sku.upfrontZar
        )
    }
}
