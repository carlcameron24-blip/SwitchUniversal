package com.example.switchuniversal.data.model

enum class PlanCategory(val displayName: String, val iconName: String) {
    SWITCH_FIBRE("SwitchFibre™ FTTH", "cable"),
    SWITCH_WAN("SwitchWAN™ SD-WAN", "router"),
    SWITCH_LIFI("SwitchLiFi™ Optical", "lightbulb"),
    GLOBAL_MOBILE("Global Mobile™ eSIM", "sim_card"),
    RURAL_SATELLITE("Rural & Satellite", "satellite_alt"),
    BULK_MDU("Bulk MDU Buildings", "apartment"),
    SWITCH_GPT("SwitchGPT V35 AI", "psychology")
}

data class PlanItem(
    val id: String,
    val name: String,
    val category: PlanCategory,
    val speedBadge: String,
    val monthlyPriceZar: Double,
    val clientFundedDepositZar: Double = 0.0,
    val promoNote: String? = null,
    val summary: String,
    val keyFeatures: List<String>,
    val requiresHardwareKit: Boolean = false,
    val isEsim: Boolean = false,
    val isPopular: Boolean = false
)

data class CurrencyRate(
    val code: String,
    val name: String,
    val symbol: String,
    val zarPerUnit: Double, // canonical benchmark: 1 USD = 17.49 ZAR
    val isBase: Boolean = false
) {
    fun convertFromZar(zarAmount: Double): String {
        val converted = if (code == "ZAR") zarAmount else zarAmount / zarPerUnit
        return if (converted == 0.0) {
            "${symbol}0.00"
        } else if (converted >= 1000) {
            "${symbol}%,.0f".format(converted)
        } else {
            "${symbol}%,.2f".format(converted)
        }
    }
}

data class TelemetryNode(
    val id: String,
    val name: String,
    val location: String,
    val region: String,
    val status: NodeStatus,
    val latencyMs: Double,
    val throughputGbps: Double,
    val packetLossPct: Double,
    val isCoreGateway: Boolean = false,
    val opticalPowerDbm: Double = -14.2,
    val wavelength: String = "1577nm / 1270nm XGS-PON",
    val bgpPeers: String = "Seacom Marine, Teraco af-south-1, Cloudflare Anycast",
    val connectedCircuits: Int = 1420
)

enum class NodeStatus(val label: String) {
    ONLINE_ACTIVE("100% OPERATIONAL"),
    OPTIMAL("OPTIMAL ROUTE"),
    FAILOVER_READY("HOT STANDBY (<4.2ms)"),
    SOLAR_ACTIVE("SOLAR BATTERY 98.7%")
}

data class EsimProfile(
    val planId: String,
    val planName: String,
    val dataQuota: String,
    val coverage: String = "195 Countries GSMA",
    val apn: String = "switch.global",
    val smdpAddress: String = "LPA:1\$smdp.switchuniversal.global\$SW-GSMA-AF1-",
    val activationPin: String,
    val unlimitedCallsTexts: Boolean = true
)

data class GlobalActivationTicket(
    val orderRef: String,
    val sku: String,
    val countryCode: String,
    val postcode: String,
    val currency: String,
    val paymentRail: String,
    val esimLpa: String,
    val pppoeUser: String,
    val anycastDns: List<String> = listOf("1.1.1.1", "9.9.9.9"),
    val offlineUssdPin: String,
    val whatsappUrl: String,
    val auditHash: String
)

data class JournalLineItem(
    val accountCode: String,
    val debit: Double,
    val credit: Double
)

data class LedgerJournalResult(
    val status: String, // POSTED_BALANCED or REJECTED_UNBALANCED
    val companyCode: String,
    val reference: String,
    val description: String,
    val currency: String,
    val totalDebit: Double,
    val totalCredit: Double,
    val lines: List<JournalLineItem>,
    val auditHash: String,
    val balanced: Boolean = status == "POSTED_BALANCED"
)

data class ComparisonToolResult(
    val category: String,
    val currentProvider: String,
    val currentMonthlyZar: Double,
    val recommendedPlanName: String,
    val recommendedMonthlyZar: Double,
    val monthlySavingsZar: Double,
    val annualSavingsZar: Double,
    val keyAdvantage: String
)

data class SpeedBenchmarkToolResult(
    val pingMs: Double,
    val failoverLatencyMs: Double,
    val downloadMbps: Double,
    val uploadMbps: Double,
    val gatewayLocation: String,
    val slaStatus: String
)

data class SwitchSuperModel(
    val id: String,
    val name: String,
    val provider: String,
    val version: String,
    val contextWindow: String,
    val reasoningCapability: String,
    val latencyRating: String,
    val badge: String,
    val iconCategory: String,
    val isFlagship: Boolean = false,
    val description: String,
    val supportsThinking: Boolean = true
)

data class ChatMessage(
    val id: String,
    val isAgent: Boolean,
    val text: String,
    val timestamp: String,
    val isDiagnostic: Boolean = false,
    val activationTicket: GlobalActivationTicket? = null,
    val ledgerJournal: LedgerJournalResult? = null,
    val comparisonResult: ComparisonToolResult? = null,
    val speedBenchmarkResult: SpeedBenchmarkToolResult? = null,
    val modelUsed: String? = null,
    val reasoningTrace: String? = null,
    val thoughtTokens: Int? = null,
    val isError: Boolean = false
)

data class ChannelItem(
    val number: Int,
    val name: String,
    val category: String,
    val quality: String = "4K HDR",
    val currentShow: String,
    val isFlagship: Boolean = true,
    val bitrateMbps: Double = 24.5,
    val audioFormat: String = "Dolby Atmos 7.1"
)

data class CountryProfile(
    val code: String, // ISO 3166-1 alpha-2 (e.g. "ZA", "US")
    val name: String,
    val region: String, // Africa, Americas, Europe, Asia-Pacific, Middle East
    val flagEmoji: String,
    val roamingNetwork: String, // e.g. "Vodacom / MTN 5G"
    val isPriorityMarket: Boolean = false, // ZA, US, GB, AU, CA priority launch
    val dialingCode: String,
    val currencyCode: String = "USD",
    val roverStatus: String = "5G / LTE GSMA Rover Active"
)

