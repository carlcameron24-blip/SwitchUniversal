package com.example.switchuniversal.data.repository

import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.roundToLong

/**
 * Unified Direct Internet Plan Catalog & Non-Custodial Checkout Engine
 * Mirrors server/src/ai/plan-catalog.ts:
 * - Illuminated-Connect: 18 paid plans (ZERO R0/free tiers)
 * - AETHER-NeT SUPER v8: 12 zero-contract plans (6 Customer + 6 Business)
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

enum class PlanBrand(val label: String, val refPrefix: String) {
    ILLUMINATED_CONNECT("Illuminated-Connect", "SUC-IC"),
    AETHER_NET("AETHER-NeT SUPER v8", "SUC-AE")
}

enum class PlanSegment(val label: String) {
    CUSTOMER("Customer"),
    BUSINESS("Business")
}

enum class PlanBillingCycle(val label: String, val months: Int, val discountPct: Int) {
    MONTHLY("Monthly", 1, 0),
    ANNUAL("Annual (-10%)", 12, 10)
}

enum class CatalogCurrency(val code: String, val symbol: String, val zarRate: Double) {
    ZAR("ZAR", "R", 1.0),
    USD("USD", "$", 0.058),
    GBP("GBP", "£", 0.046),
    EUR("EUR", "€", 0.054),
    AED("AED", "AED ", 0.213),
    AUD("AUD", "A$", 0.089),
    NGN("NGN", "₦", 90.0),
    INR("INR", "₹", 4.9),
    BRL("BRL", "R$", 0.31)
}

data class DirectInternetPlan(
    val sku: String,
    val brand: PlanBrand,
    val segment: PlanSegment,
    val category: String,
    val name: String,
    val speedLabel: String,
    val monthlyZar: Double,
    val upfrontDepositZar: Double,
    val voiceMins: Int,
    val aiTokens: String,
    val highlight: String,
    val features: List<String>,
    val popular: Boolean = false
) {
    val isFreePlan: Boolean get() = monthlyZar == 0.0 && upfrontDepositZar == 0.0

    fun formatMonthly(currency: CatalogCurrency): String =
        if (isFreePlan) "R0/mo" else "${InternetPlanCatalog.formatFromZar(monthlyZar, currency)}/mo"

    fun formatDeposit(currency: CatalogCurrency): String =
        if (upfrontDepositZar <= 0.0) "R0 deposit" else InternetPlanCatalog.formatFromZar(upfrontDepositZar, currency)
}

data class DirectOrderRequest(
    val plan: DirectInternetPlan,
    val buyerType: PlanSegment,
    val fullName: String,
    val companyName: String = "",
    val email: String,
    val phone: String,
    val installAddress: String,
    val city: String = "uMhlanga / Durban",
    val countryCode: String = "ZA",
    val currency: CatalogCurrency = CatalogCurrency.ZAR,
    val billingCycle: PlanBillingCycle = PlanBillingCycle.MONTHLY,
    val quantity: Int = 1,
    val consentGiven: Boolean = false
)

data class DirectOrderReceipt(
    val orderRef: String,
    val status: String, // "ESCROW_HOLD" or "PENDING_ACTIVATION"
    val httpStatus: Int, // 402 or 201
    val recurringSubtotalZar: Long,
    val upfrontDepositTotalZar: Long,
    val amountDueNowZar: Long,
    val annualDiscountPct: Int,
    val amountDueConverted: String,
    val emailMasked: String,
    val receiptHashSha256: String,
    val whatsAppUrl: String,
    val settledBaseline: String = "ACTUAL R0.00"
)

object InternetPlanCatalog {
    const val COPYRIGHT_LINE = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
    const val SUPPORT_WA_NUMBER = "27733777093"
    const val USSD_FALLBACK = "*120*789#"
    private val optOutWords = listOf("stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp")

    val illuminatedPlans: List<DirectInternetPlan> = listOf(
        // Customer / Home / Solar / Fleet (6)
        DirectInternetPlan("IC_HOME_COMMUNITY_50", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.CUSTOMER, "HOME_MESH", "Community Mesh 50", "50 Mbps Mesh", 199.0, 450.0, 200, "100K", "Offline TV + 200 mins", listOf("25–50 Mbps starter mesh", "Solar-ready low power", "Zero R0 burn")),
        DirectInternetPlan("IC_HOME_STARTER_250", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.CUSTOMER, "HOME_MESH", "Home Starter 250", "250 Mbps", 299.0, 890.0, 300, "150K", "Wi-Fi 6 + 300 mins", listOf("250 Mbps home broadband", "SwitchTV Free Forever", "Month-to-month"), popular = true),
        DirectInternetPlan("IC_HOME_SOLAR_LUMEN_500", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.CUSTOMER, "HOME_MESH", "Solar Lumen 500", "500 Mbps Solar", 499.0, 1690.0, 600, "250K", "Battery backup + 600 mins", listOf("500 Mbps optical/Wi-Fi 6", "Load-shedding resilient", "PixelCinema TV")),
        DirectInternetPlan("IC_HOME_HOMESTEAD_20KM", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.CUSTOMER, "HOME_MESH", "Homestead 20km PtP", "250 Mbps 20km", 599.0, 2790.0, 1000, "250K", "Rural directional bridge", listOf("10–20 km LOS range", "1,000 voice mins", "Weatherproof mast kit")),
        DirectInternetPlan("IC_HOME_AIRFIBER_2_5GIG", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.CUSTOMER, "HOME_MESH", "AirFiber 2.5G Pro", "2.5 Gbps", 799.0, 2490.0, 1500, "500K", "Multi-gig creator link", listOf("2.5 Gbps symmetrical", "Static IPv6", "Upload priority QoS")),
        DirectInternetPlan("IC_TRANSIT_MESH_FLEET", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.CUSTOMER, "HOME_MESH", "Transit Mesh Fleet", "100 Mbps Mobile", 299.0, 1650.0, 200, "150K", "12V vehicle mesh + GPS", listOf("Taxi/courier ready", "Offline cache node", "15% mesh perk eligible")),
        // Business / Commercial / BPO Pods (6)
        DirectInternetPlan("IC_TESLA_DESK_VENUE", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "COMMERCIAL", "TeslaDesk Venue Hub", "250 Mbps Venue", 699.0, 550.0, 1000, "300K", "2x Qi pads + AetherPay POS", listOf("Wi-Fi 6/Li-Fi hub", "55% local ad share", "1.25% offline POS"), popular = true),
        DirectInternetPlan("IC_ZEROWIRE_RIS_OFFICE", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "COMMERCIAL", "ZeroWire & RIS Office", "1 Gbps LAN", 2999.0, 1850.0, 3000, "1M", "PLC wall LAN + RIS glass", listOf("Zero-cable office LAN", "LumenAuth MFA concept", "3,000 voice mins")),
        DirectInternetPlan("IC_GHOSTBRIDGE_OVERFLOW", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "BPO", "GhostBridge Overflow Pod", "Cloud Voice / AI", 4499.0, 1499.0, 750, "500K", "800bps after-hours triage", listOf("WhatsApp & voice overflow", "POPIA opt-out gate", "7-day pilot deposit")),
        DirectInternetPlan("STARTUP_BPO_POD", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "BPO", "Startup BPO Pod", "Cloud Voice / AI", 8499.0, 1499.0, 1500, "1M", "AI desk + SA human closer", listOf("Omnichannel triage", "1,500 local mins", "ShadowWhisper coaching")),
        DirectInternetPlan("GROWTH_BPO_ENGINE", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "BPO", "Growth BPO Engine", "Multi-Agent Pod", 24999.0, 2499.0, 5000, "3M", "20 AI + 2 human closers", listOf("5,000 voice mins", "CRM/Xero sync", "SHA-256 audit logs")),
        DirectInternetPlan("ENTERPRISE_BPO_FLOOR", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "BPO", "Enterprise BPO Floor", "1 Gbps + 60 Bots", 79999.0, 4999.0, 20000, "15M", "Full 60-bot swarm + 1G kit", listOf("8–10 human leads", "20,000 voice mins", "12-Engine OS access")),
        // Wholesale & Partner (6)
        DirectInternetPlan("IC_WHOLESALE_40_SEAT", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "WHOLESALE", "Wholesale 40-Seat Booster", "40-Seat SIP", 12999.0, 1499.0, 25000, "8M", "25,000 mins + intl SIP", listOf("40 concurrent seats", "Live AI deal QA", "10-jurisdiction shield")),
        DirectInternetPlan("IC_WHOLESALE_150_FLOOR", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "WHOLESALE", "Wholesale 150-Seat Floor", "150-Seat Core", 34999.0, 2999.0, 85000, "20M", "85,000 mins + failover", listOf("150 concurrent seats", "20M AI tokens", "Multi-region failover")),
        DirectInternetPlan("IC_WHOLESALE_CARRIER", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "WHOLESALE", "Wholesale Carrier Pack", "Carrier SIP / AI", 69999.0, 5999.0, 200000, "50M", "200,000 mins + 50M tokens", listOf("Dedicated 24/7 NOC", "White-label billing", "Carrier SLA target")),
        DirectInternetPlan("IC_PARTNER_AGENCY_10", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "PARTNER", "Partner Agency 10", "10 Sub-Tenants", 4999.0, 1999.0, 3000, "2M", "White-label 10 clients", listOf("10 isolated workspaces", "10% recurring model", "Partner API access")),
        DirectInternetPlan("IC_PARTNER_RESELLER_50", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "PARTNER", "Partner Reseller 50", "50 Sub-Tenants", 14999.0, 4500.0, 10000, "6M", "Custom domain 50 clients", listOf("50 isolated tenants", "Tech bounty portal", "Priority partner SLA")),
        DirectInternetPlan("IC_PARTNER_SOVEREIGN", PlanBrand.ILLUMINATED_CONNECT, PlanSegment.BUSINESS, "PARTNER", "Partner Sovereign ISP", "Regional ISP", 39999.0, 9500.0, 30000, "15M", "Full 12-Engine license", listOf("Unlimited sub-tenants", "BGP/MPTCP blueprint", "Dedicated engineering"))
    )

    val aetherNetPlans: List<DirectInternetPlan> = listOf(
        // Customer / Residential (6)
        DirectInternetPlan("AETHER-FREE-0", PlanBrand.AETHER_NET, PlanSegment.CUSTOMER, "RESIDENTIAL", "SUPER FREE Community", "Community Mesh", 0.0, 0.0, 0, "50K", "500+ Live FAST TV", listOf("R0 forever zero contract", "Wi-Fi/Dual-SIM bonding", "5GB eSIM credit / 20GB")),
        DirectInternetPlan("AETHER-LTE-50", PlanBrand.AETHER_NET, PlanSegment.CUSTOMER, "RESIDENTIAL", "SUPER Fixed-5G / LTE 50", "50 Mbps Wireless", 299.0, 399.0, 250, "150K", "Same-day QR eSIM", listOf("50 Mbps uncapped", "500+ live TV", "No trenching required")),
        DirectInternetPlan("AETHER-F100", PlanBrand.AETHER_NET, PlanSegment.CUSTOMER, "RESIDENTIAL", "SUPER Fibre 100", "100 Mbps + 5G", 599.0, 0.0, 500, "250K", "<10ms failover target", listOf("100 Mbps uncapped FTTH", "Auto 5G backup", "Zero lock-in"), popular = true),
        DirectInternetPlan("AETHER-F500", PlanBrand.AETHER_NET, PlanSegment.CUSTOMER, "RESIDENTIAL", "SUPER Fibre 500", "500 Mbps + Voice", 899.0, 0.0, 1000, "500K", "800+ TV + Global DID", listOf("500 Mbps FTTH", "+27/+44/+1 number", "Static Anycast IP")),
        DirectInternetPlan("AETHER-Q1000", PlanBrand.AETHER_NET, PlanSegment.CUSTOMER, "RESIDENTIAL", "SUPER Fibre 1G Quad-Play", "1 Gbps + 5G eSIM", 1399.0, 0.0, 2500, "1M", "1,200+ 4K TV + Utility", listOf("1 Gbps FTTH + 5G", "7-Continent Utility Hub", "Zero-contract Quad-Play"), popular = true),
        DirectInternetPlan("AETHER-LEO-HOME", PlanBrand.AETHER_NET, PlanSegment.CUSTOMER, "SATELLITE", "SUPER LEO Home Anywhere", "250 Mbps LEO+5G", 1899.0, 4999.0, 1000, "500K", "Multi-orbit remote home", listOf("Farms & remote sites", "LEO + 5G bond", "195-country roaming")),
        // Business / Enterprise (6)
        DirectInternetPlan("AETHER-BIZ-200", PlanBrand.AETHER_NET, PlanSegment.BUSINESS, "SMB_BUSINESS", "Business Fibre 200", "200 Mbps Sym.", 1499.0, 999.0, 1500, "1M", "Static IP + 5G backup", listOf("200 Mbps symmetrical", "IPv4 + IPv6 /56", "Zero long-term lock-in")),
        DirectInternetPlan("AETHER-BIZ-500", PlanBrand.AETHER_NET, PlanSegment.BUSINESS, "SMB_BUSINESS", "Business Dual-Bond 500", "500 Mbps Bonded", 2499.0, 1499.0, 3000, "2M", "<4.2ms failover target", listOf("Dual-bonded fibre + 5G", "4 static IPs + Cloud PBX", "99.9% SLA target"), popular = true),
        DirectInternetPlan("AETHER-X10G", PlanBrand.AETHER_NET, PlanSegment.BUSINESS, "ENTERPRISE", "SUPER Hyper-Fibre 10G", "10G XGS-PON+LEO", 3299.0, 3999.0, 5000, "5M", "LEO backup + 5 DIDs", listOf("10 Gbps XGS-PON", "Starlink/OneWeb backup", "Enterprise & maritime")),
        DirectInternetPlan("AETHER-BIZ-1G", PlanBrand.AETHER_NET, PlanSegment.BUSINESS, "ENTERPRISE", "Dedicated Business 1G", "1 Gbps (1:1)", 4499.0, 2499.0, 6000, "5M", "/29 subnet + 4h target", listOf("Uncontended 1:1 fibre", "5 usable static IPs", "Rackmount failover kit")),
        DirectInternetPlan("AETHER-BIZ-MARITIME", PlanBrand.AETHER_NET, PlanSegment.BUSINESS, "MARITIME_REMOTE", "Multi-Orbit Maritime & Mining", "500M Multi-Orbit", 9999.0, 14999.0, 10000, "10M", "LEO/GEO/5G global", listOf("Ocean & mining sites", "10,000 global mins", "24/7 SwitchCare desk")),
        DirectInternetPlan("AETHER-BIZ-CARRIER", PlanBrand.AETHER_NET, PlanSegment.BUSINESS, "CARRIER_DIA", "Carrier 10G DIA + BGP Anycast", "10G DIA + BGP", 19999.0, 24999.0, 30000, "25M", "4 Global PoPs + DDoS", listOf("Dedicated 10G DIA", "JNB/LHR/NYC/SIN BGP", "99.99% Carrier target"))
    )

    val allPlans: List<DirectInternetPlan> = illuminatedPlans + aetherNetPlans

    fun formatZar(amount: Double): String = "R${String.format(Locale.US, "%,d", amount.roundToLong())}"

    fun formatFromZar(amountZar: Double, currency: CatalogCurrency): String {
        if (currency == CatalogCurrency.ZAR) return formatZar(amountZar)
        val converted = amountZar * currency.zarRate
        val num = if (converted < 25.0) String.format(Locale.US, "%.2f", converted)
        else String.format(Locale.US, "%,d", converted.roundToLong())
        return "${currency.symbol}$num EST"
    }

    fun calculateTotals(
        plan: DirectInternetPlan,
        billingCycle: PlanBillingCycle,
        quantity: Int
    ): Triple<Long, Long, Long> {
        val qty = quantity.coerceIn(1, 100)
        val factor = 1.0 - (billingCycle.discountPct / 100.0)
        val recurring = (plan.monthlyZar * billingCycle.months * qty * factor).roundToLong()
        val deposit = (plan.upfrontDepositZar * qty).roundToLong()
        return Triple(recurring, deposit, recurring + deposit)
    }

    fun buildOrderReceipt(request: DirectOrderRequest): Result<DirectOrderReceipt> {
        val name = request.fullName.trim()
        val company = request.companyName.trim()
        val email = request.email.trim().lowercase(Locale.US)
        val phone = request.phone.trim()
        val address = request.installAddress.trim()

        if (name.length < 2) return Result.failure(IllegalArgumentException("Full name is required."))
        if (request.buyerType == PlanSegment.BUSINESS && company.length < 2) {
            return Result.failure(IllegalArgumentException("Company name is required for Business orders."))
        }
        if (!email.contains("@") || !email.contains(".")) {
            return Result.failure(IllegalArgumentException("A valid email address is required."))
        }
        if (phone.length < 7) return Result.failure(IllegalArgumentException("A valid phone/WhatsApp number is required."))
        if (address.length < 4) return Result.failure(IllegalArgumentException("Installation address is required."))
        if (!request.consentGiven) {
            return Result.failure(IllegalArgumentException("POPIA / GDPR opt-in consent is required."))
        }
        val hay = "$name $company $address".lowercase(Locale.US)
        if (optOutWords.any { hay.contains(it) }) {
            return Result.failure(IllegalArgumentException("Opt-out keyword detected — no order was stored."))
        }

        val qty = request.quantity.coerceIn(1, 100)
        val (recurring, deposit, total) = calculateTotals(request.plan, request.billingCycle, qty)
        val isFree = request.plan.isFreePlan
        val emailHash = sha256(email)
        val suffix = emailHash.take(4).uppercase(Locale.US) + (total % 9999).toString().padStart(4, '0')
        val orderRef = "${request.plan.brand.refPrefix}-$suffix"
        val receiptHash = sha256("$orderRef|${request.plan.sku}|$total|$emailHash|${request.billingCycle.name}|$qty")

        val local = email.substringBefore("@")
        val domain = email.substringAfter("@")
        val masked = "${local.take(2.coerceAtMost(local.length))}***@$domain"

        val waText = buildString {
            appendLine("Hello Switch Universal Group,")
            appendLine("Direct Plan Order: $orderRef")
            appendLine("Brand: ${request.plan.brand.label}")
            appendLine("Plan: ${request.plan.name} (${request.plan.sku})")
            appendLine("Buyer: ${request.buyerType.label}${if (company.isNotEmpty()) " — $company" else ""}")
            appendLine("Qty: $qty | Cycle: ${request.billingCycle.label}")
            appendLine("City: ${request.city} (${request.countryCode})")
            appendLine("Amount Due Now: ${formatZar(total.toDouble())} (${formatFromZar(total.toDouble(), request.currency)})")
            append("Status: ${if (isFree) "PENDING_ACTIVATION" else "ESCROW_HOLD (HTTP 402)"}")
        }
        val encoded = URLEncoder.encode(waText, StandardCharsets.UTF_8.name())

        return Result.success(
            DirectOrderReceipt(
                orderRef = orderRef,
                status = if (isFree) "PENDING_ACTIVATION" else "ESCROW_HOLD",
                httpStatus = if (isFree) 201 else 402,
                recurringSubtotalZar = recurring,
                upfrontDepositTotalZar = deposit,
                amountDueNowZar = total,
                annualDiscountPct = request.billingCycle.discountPct,
                amountDueConverted = formatFromZar(total.toDouble(), request.currency),
                emailMasked = masked,
                receiptHashSha256 = receiptHash,
                whatsAppUrl = "https://wa.me/$SUPPORT_WA_NUMBER?text=$encoded"
            )
        )
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(StandardCharsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
