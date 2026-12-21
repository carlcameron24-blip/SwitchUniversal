package com.example.switchuniversal.data.model

/**
 * AETHER-NeT SUPER (v7) — Autopilot Revenue & Yield Engine Models
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

enum class AetherRevenueCategory(val label: String) {
    SUBSCRIPTIONS("Subscriptions"),
    UTILITIES("Utilities"),
    ADS_AND_MESH("Ads & Mesh"),
    ENTERPRISE("Enterprise"),
    AI_AND_API("AI & API"),
    COMMERCE_REFERRALS("Referrals")
}

data class AetherRevenueStreamDef(
    val streamCode: String,
    val name: String,
    val category: AetherRevenueCategory,
    val billingCadence: String,
    val targetGrossMarginPct: Double,
    val automationTrigger: String,
    val adapterStatus: String,
    val nonCustodialNote: String
)

data class AetherStreamProjection(
    val def: AetherRevenueStreamDef,
    val monthlyZar: Double,
    val monthlyDisplay: Double,
    val grossProfitZar: Double,
    val sharePct: Double,
    val metricLabel: String = "PROJECTION"
)

data class AetherSimulationInput(
    val activeSubscribers: Int = 2500,
    val avgUtilitySpendZar: Double = 1200.0,
    val b2bTenants: Int = 12,
    val activePartners: Int = 60,
    val fastTvDailyHours: Double = 2.2
)

data class AetherSimulationResult(
    val currency: AetherCurrency,
    val projectedMrrZar: Double,
    val projectedMrrDisplay: Double,
    val projectedArrZar: Double,
    val projectedArrDisplay: Double,
    val projectedGrossProfitMonthlyZar: Double,
    val blendedGrossMarginPct: Double,
    val blendedArpuZar: Double,
    val blendedArpuDisplay: Double,
    val actualSettledZar: Double = 0.0,
    val streams: List<AetherStreamProjection>
)

data class AetherAutopilotPlaybook(
    val id: String,
    val code: String,
    val name: String,
    val triggerCondition: String,
    val actionSummary: String,
    val aiSpecialistCode: String,
    val requiredSecret: String,
    val estimatedLiftPct: Double,
    val isEnabled: Boolean = true,
    val executionStatus: String = "BLOCKED_CREDENTIALS_REQUIRED"
)

data class AetherPlaybookEvaluationResult(
    val playbookCode: String,
    val name: String,
    val specialistCode: String,
    val actionSummary: String,
    val executionMode: String = "DRY_RUN_ONLY"
)

enum class AetherStreamSortMode(val label: String) {
    REVENUE("Top Rev"),
    MARGIN("Margin"),
    READINESS("Ready")
}

data class AetherForecastPoint(
    val month: Int,
    val subscribers: Int,
    val mrrZar: Double,
    val mrrDisplay: Double,
    val cumulativeZar: Double,
    val cumulativeDisplay: Double,
    val metricLabel: String = "PROJECTION"
)

data class AetherForecastScenario(
    val key: String,
    val label: String,
    val monthlyGrowthRatePct: Double,
    val monthlyChurnRatePct: Double,
    val month12MrrZar: Double,
    val month12MrrDisplay: Double,
    val cumulative12mZar: Double,
    val cumulative12mDisplay: Double,
    val points: List<AetherForecastPoint>
)

data class AetherForecastResult(
    val currency: AetherCurrency,
    val scenarios: List<AetherForecastScenario>,
    val actualSettledZar: Double = 0.0
)

data class AetherReadinessReport(
    val totalStreams: Int,
    val adapterReadyCount: Int,
    val blockedCredentialsCount: Int,
    val architectureSpecCount: Int,
    val readinessScorePct: Double,
    val activePlaybooksCount: Int,
    val totalPlaybooksCount: Int,
    val actualSettledZar: Double = 0.0
)

data class AetherSavedScenario(
    val id: String,
    val label: String,
    val input: AetherSimulationInput,
    val result: AetherSimulationResult
)

data class AetherCostLineItem(
    val code: String,
    val name: String,
    val category: String,
    val monthlyZar: Double,
    val monthlyDisplay: Double,
    val basisNote: String,
    val metricLabel: String = "ESTIMATE"
)

data class AetherPnlInput(
    val demandRealizationPct: Double = 65.0,
    val monthlyMarketingSpendZar: Double = 180000.0,
    val blendedCacZar: Double = 420.0,
    val monthlyChurnPct: Double = 2.5,
    val includeGlobalRegReserve: Boolean = true
)

data class AetherPnlResult(
    val currency: AetherCurrency,
    val grossCapacityMrrZar: Double,
    val demandAdjustedMrrZar: Double,
    val demandAdjustedMrrDisplay: Double,
    val demandAdjustedGrossProfitZar: Double,
    val totalMarketingSpendZar: Double,
    val totalMarketingSpendDisplay: Double,
    val totalRegulatoryComplianceZar: Double,
    val totalRegulatoryComplianceDisplay: Double,
    val totalInfraOpsZar: Double,
    val totalInfraOpsDisplay: Double,
    val netOperatingProfitZar: Double,
    val netOperatingProfitDisplay: Double,
    val netOperatingMarginPct: Double,
    val impliedMonthlyNewAdds: Int,
    val ltvZar: Double,
    val ltvToCacRatio: Double,
    val cacPaybackMonths: Double,
    val breakEvenSubscribers: Int,
    val liveVerifiedUtilityIntents: Int = 0,
    val liveVerifiedReferrals: Int = 0,
    val actualSettledZar: Double = 0.0,
    val costLines: List<AetherCostLineItem>
)


