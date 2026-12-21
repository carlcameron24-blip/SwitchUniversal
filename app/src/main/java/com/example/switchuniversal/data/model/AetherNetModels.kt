package com.example.switchuniversal.data.model

/**
 * AETHER-NeT SUPER (v6) — Standalone Product Data Models
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

enum class AetherCurrency(val code: String, val symbol: String) {
    ZAR("ZAR", "R"),
    USD("USD", "$"),
    GBP("GBP", "£")
}

enum class AetherLineCode(val code: String, val label: String) {
    CUST_100("CUST-100", "Customer Line"),
    CLNT_200("CLNT-200", "Client Line"),
    PART_300("PART-300", "Partner Line"),
    OMNI("OMNI", "Omni Specialists")
}

data class AetherPopNode(
    val popCode: String,
    val city: String,
    val country: String,
    val continent: String,
    val targetFailoverMs: Int,
    val status: String,
    val metricLabel: String = "PROJECTION"
)

data class AetherPlanTier(
    val id: String,
    val sku: String,
    val name: String,
    val monthlyUsd: Double,
    val monthlyZar: Double,
    val monthlyGbp: Double,
    val speedLabel: String,
    val channelsLabel: String,
    val features: List<String>,
    val isQuadPlay: Boolean = false,
    val isFreeTier: Boolean = false,
    val metricLabel: String = "ESTIMATE"
) {
    fun formattedPrice(currency: AetherCurrency): String {
        val amount = when (currency) {
            AetherCurrency.ZAR -> monthlyZar
            AetherCurrency.USD -> monthlyUsd
            AetherCurrency.GBP -> monthlyGbp
        }
        return if (amount == 0.0) {
            "${currency.symbol}0"
        } else {
            "${currency.symbol}${String.format(java.util.Locale.US, "%,.0f", amount)}"
        }
    }
}

data class AetherUtilityProvider(
    val code: String,
    val name: String,
    val continent: String,
    val country: String,
    val utilityType: String,
    val customerFeePct: Double = 0.0,
    val targetMerchantRebatePct: Double = 2.5,
    val adapterStatus: String = "BLOCKED_CREDENTIALS_REQUIRED",
    val rebateMetricLabel: String = "PROJECTION"
)

data class AetherUtilityIntent(
    val id: String,
    val providerCode: String,
    val providerName: String,
    val meterNumber: String,
    val amount: Double,
    val currency: AetherCurrency,
    val customerEmail: String,
    val projectedRebate: Double,
    val status: String,
    val createdAt: String
)

data class AetherAiSpecialist(
    val id: String,
    val codeName: String,
    val displayName: String,
    val roleTitle: String,
    val line: AetherLineCode,
    val specialty: String,
    val isAiPersona: Boolean = true
)

data class AetherSpecialistMessage(
    val id: String,
    val fromSpecialist: Boolean,
    val text: String,
    val webrtcRef: String? = null,
    val timestamp: String = "Now"
)

data class AetherAutomationAdapter(
    val id: String,
    val component: String,
    val provider: String,
    val purpose: String,
    val envVar: String,
    val status: String
)

data class AetherReferralRecord(
    val id: String,
    val refCode: String,
    val planName: String,
    val commissionRatePct: Double,
    val estimatedMonthlyZar: Double,
    val windowDays: Int = 90,
    val status: String = "ATTRIBUTED_PENDING_PAYMENT",
    val metricLabel: String = "ESTIMATE"
)
