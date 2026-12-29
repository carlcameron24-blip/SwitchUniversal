package com.example.switchuniversal.data.ai

/**
 * Switch Universal Group — V60 Master Operations Engine (Android Parity)
 * Mirrors server/src/ai/v60-master-engine.ts:
 *  - 6 V55 Capability Programs (PROG-*)
 *  - 36 Revenue Streams (STR-01 .. STR-36) — BLUEPRINT / ESTIMATE (ACTUAL R0.00 live)
 *  - 115 Autonomous Super-Bots (SBOT-01..50, FBOT-51..75, RBOT-76..100, CBOT-101..115)
 *  - POF-1 v3.0 1G–100G Optical Speed & Kernel Firmware Blueprints
 *  - Dual-Track Settlement Evaluator (Track A HTTP 402 Escrow + Track B Monthly/Net-30)
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */
object V60MasterEngine {

    const val COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
    const val TAGLINE = "CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES."
    const val HQ = "Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (af-south-1)"
    const val SUPPORT = "+27 73 377 7093"
    const val USSD = "*120*789#"
    const val BASELINE_REVENUE = "ACTUAL R0.00"
    const val FUNDING_TARGET = "R2,500,000 TARGET_NOT_SECURED"
    const val FBOT_TARGET_CAPACITY = 7500

    val optOutWords = setOf("stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp")

    enum class SettlementTrack {
        PRE_CLEARED_HTTP_402_ESCROW,
        PROMO_DEFERRED_6M_FREE_SUBSCRIPTION,
        RECURRING_MONTHLY_EMANDATE_OR_CARD,
        APPROVED_ENTERPRISE_NET30_INVOICE
    }

    enum class BotSwarm { SBOT, FBOT, RBOT, CBOT }

    data class CapabilityProgram(
        val id: String,
        val title: String,
        val entity: String,
        val summary: String,
        val track: SettlementTrack,
        val maturity: String
    )

    data class OpticalTier(
        val sku: String,
        val label: String,
        val speedGbps: Int,
        val mediaBlueprint: String,
        val targetMonthlyZar: Int,
        val odmDepositZar: Int,
        val maturity: String,
        val preLicensedClaim: Boolean = false,
        val typeApprovalRequired: Boolean = true
    )

    data class RevenueStream(
        val id: String,
        val title: String,
        val entity: String,
        val track: SettlementTrack,
        val indicativeRange: String,
        val metricType: String,
        val settledActual: String = BASELINE_REVENUE
    )

    data class SuperBot(
        val botId: String,
        val swarm: BotSwarm,
        val role: String,
        val consentGate: String = "PENDING_CONSENT",
        val scrapedPersonalData: Boolean = false,
        val humanApprovalRequired: Boolean = true
    )

    data class SettlementEvaluation(
        val trackGroup: String,
        val track: SettlementTrack,
        val httpStatus: Int,
        val gateState: String,
        val founderOutOfPocketCapexZar: Int,
        val settledRevenueBaseline: String,
        val reason: String
    )

    val programs: List<CapabilityProgram> = listOf(
        CapabilityProgram("PROG-ACADEMY-CERT", "Switch Academy & Field Certification", "SwitchCare Universal BPO", "Solar-installer, fibre-splicing & AI-BPO certification pathways.", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD, "BLUEPRINT"),
        CapabilityProgram("PROG-DEV-API-EXCHANGE", "Developer API & Open Telecom Exchange", "SwitchGPT & The Matrix GPT™", "Metered OpenAPI / Fastify gateway for coverage & LPA hooks.", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD, "BLUEPRINT"),
        CapabilityProgram("PROG-ENERGY-SOLAR-GRID", "Micro-Solar & Resilience Node Grid", "Illuminated-Connect (OS v6.0)", "Client-funded solar + LiFePO4 backup edge blueprints.", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW, "CONCEPTUAL_RD"),
        CapabilityProgram("PROG-PUBLIC-CLINIC-SCHOOL", "Public Clinics & Schools Connectivity", "Switch Universal CORE", "Grant/DFI-aligned institutional connectivity blueprints.", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE, "BLUEPRINT"),
        CapabilityProgram("PROG-GLOBAL-FRANCHISE-7030", "Global 70/30 Reseller & Franchise", "AETHER-NeT SUPER v8", "Partner distribution framework (contract sign-off gated).", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW, "ESTIMATE"),
        CapabilityProgram("PROG-PQC-COMPLIANCE-SHIELD", "Post-Quantum & 10-Jurisdiction Shield", "Switch Research", "SHA3-512 / ML-KEM readiness & POPIA/GDPR/EU AI Act gating.", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE, "CONCEPTUAL_RD")
    )

    val opticalTiers: List<OpticalTier> = listOf(
        OpticalTier("POF1-1G-HOME-MDU", "1 Gbps Home & Bulk MDU Optical Node", 1, "GPON / Switch True Fibre™ + Wi-Fi 6 / 5.8 GHz", 499, 2999, "BLUEPRINT"),
        OpticalTier("POF1-10G-XGSPON-E-BAND", "10 Gbps XGS-PON & E-Band Hybrid", 10, "XGS-PON uplink + 60/80 GHz E-Band LOS concept", 4999, 14999, "CONCEPTUAL_RD"),
        OpticalTier("POF1-25G-METRO-AGGREGATOR", "25 Gbps Metro Edge Aggregator", 25, "SFP28 dual-ring + Linux XDP zero-copy steerer", 14999, 34999, "CONCEPTUAL_RD"),
        OpticalTier("POF1-100G-QSFP28-DWDM-CORE", "100 Gbps QSFP28 DWDM Core Fabric", 100, "QSFP28 coherent DWDM + C/eBPF & XDP steerer", 69999, 125000, "CONCEPTUAL_RD")
    )

    private val rawStreams = listOf(
        Triple("Switch True Fibre™ Referrals (50M–10G)", "Switch Universal CORE", SettlementTrack.PROMO_DEFERRED_6M_FREE_SUBSCRIPTION) to "R499/mo post-promo",
        Triple("SwitchWAN™ Dual-Bonded Failover Overlay", "Switch Universal CORE", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "R0–R399/mo",
        Triple("Bulk MDU Estate Connectivity", "Switch Universal CORE", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "R119–R349/unit/mo",
        Triple("Switch-Guard™ Tariff Warranty", "Switch Universal CORE", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "R99/mo",
        Triple("SwitchStage™ Flat Creator Plans (No 80/20)", "Switch Universal CORE", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "R0/R299/R799/mo",
        Triple("SwitchTV™ Free-Forever Ad/Sponsor Slots", "Switch Universal CORE", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "CPM estimate",
        Triple("Zero-Data USSD *120*789# Spaza Channel", "Switch Universal CORE", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "Voucher margin",
        Triple("100% Digital QR eSIM Packs (195 Countries)", "Switch Universal CORE", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "Prepaid bundles",
        Triple("Illuminated-Connect BPO Pods (5 Tiers)", "Illuminated-Connect", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "R999–R79,999/mo",
        Triple("Illuminated-Connect 500+ Enterprise Hubs", "Illuminated-Connect", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "R295,000/mo",
        Triple("Mesh / Solar / PtP Tiers (4 SKUs)", "Illuminated-Connect", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "R249–R1,299/mo + dep",
        Triple("Commercial / EV / Quantum Tiers (3 SKUs)", "Illuminated-Connect", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "R4,999–R34,999/mo",
        Triple("Wholesale Carrier & Voice/AI Trunks (5 SKUs)", "Illuminated-Connect", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "R12,999–R69,999/mo",
        Triple("7-Day Pilot Deposit Escrow Gate", "Illuminated-Connect", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "Deposit held",
        Triple("SwitchCare 24/7 BPO SLA Retainers", "SwitchCare Universal BPO", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "Per-seat SLA",
        Triple("SwitchCare AI Triage & QA Audits", "SwitchCare Universal BPO", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "Per-queue",
        Triple("Switch Academy Certification Cohorts", "SwitchCare Universal BPO", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "PROG-ACADEMY-CERT",
        Triple("Matrix GPT™ SaaS Tiers (R0–R4,999/mo)", "SwitchGPT & Matrix GPT™", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "R0–R4,999/mo",
        Triple("Matrix GPT™ Metered API Gateway", "SwitchGPT & Matrix GPT™", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "PROG-DEV-API-EXCHANGE",
        Triple("Sovereign Prompt-Audit Compliance Packs", "SwitchGPT & Matrix GPT™", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "Enterprise quote",
        Triple("SwitchList Safe-Escrow 2.0 Mediation", "SwitchList Universal", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "Flat mediation",
        Triple("SwitchList KYB Featured Listings", "SwitchList Universal", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "Listing fee",
        Triple("SwitchWealth Consent FSP Referrals", "SwitchWealth Universal", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "Referral-only",
        Triple("SwitchVoyage Travel eSIM Bundles", "SwitchVoyage & Insure", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "Commission",
        Triple("SwitchInsure Authorised Broker Referrals", "SwitchVoyage & Insure", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "Referral-only",
        Triple("Switch Research Market & RF Studies", "Switch Research", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "Project fee",
        Triple("PQC & 10-Jurisdiction Audits", "Switch Research", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "PROG-PQC-COMPLIANCE-SHIELD",
        Triple("AETHER-NeT Global VNO eSIM Pools", "AETHER-NeT SUPER v8", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "195-country pool",
        Triple("AETHER-NeT Maritime/Multi-Orbit Links", "AETHER-NeT SUPER v8", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "Custom orbit SLA",
        Triple("AETHER-NeT IoT & Fleet Telemetry SIMs", "AETHER-NeT SUPER v8", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD) to "Per-endpoint",
        Triple("AETHER-NeT 70/30 Franchise Licensing", "AETHER-NeT SUPER v8", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "PROG-GLOBAL-FRANCHISE-7030",
        Triple("POF-1 ODM Hardware (1G–100G)", "POF-1 Fabric v3.0", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "R2,999–R125,000 dep",
        Triple("POF-1 Optical Core Engineering", "POF-1 Fabric v3.0", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "Milestone fee",
        Triple("Micro-Solar & LiFePO4 Edge Kits", "Illuminated-Connect", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW) to "PROG-ENERGY-SOLAR-GRID",
        Triple("Public Clinics & Schools Rollouts", "Switch Universal CORE", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "PROG-PUBLIC-CLINIC-SCHOOL",
        Triple("White-Label Sovereign Platform SaaS", "Switch Universal CORE", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE) to "Annual licence"
    )

    val revenueStreams36: List<RevenueStream> = rawStreams.mapIndexed { idx, (meta, range) ->
        RevenueStream(
            id = "STR-${(idx + 1).toString().padStart(2, '0')}",
            title = meta.first,
            entity = meta.second,
            track = meta.third,
            indicativeRange = range,
            metricType = if (idx < 14) "ESTIMATE" else "BLUEPRINT"
        )
    }

    val superBots115: List<SuperBot> = buildList {
        for (i in 1..50) {
            add(SuperBot("SBOT-${i.toString().padStart(2, '0')}", BotSwarm.SBOT, "5-Sector Commercial/Gov/Industrial/Enterprise/Residential"))
        }
        for (i in 51..75) {
            add(SuperBot("FBOT-$i", BotSwarm.FBOT, "Global Funders/Grants/DFI Institutional Research (300 slots target)"))
        }
        for (i in 76..100) {
            val stream = revenueStreams36[(i - 76) % revenueStreams36.size]
            add(SuperBot("RBOT-$i", BotSwarm.RBOT, "Revenue Stream Ops (${stream.id})"))
        }
        for (i in 101..115) {
            val tier = opticalTiers[(i - 101) % opticalTiers.size]
            add(SuperBot("CBOT-$i", BotSwarm.CBOT, "1G–100G Connectivity Discovery (${tier.sku})"))
        }
    }

    fun evaluateDualTrack(
        track: SettlementTrack,
        amountZar: Double,
        clearedDepositZar: Double = 0.0,
        mandateVerified: Boolean = false,
        creditApprovalToken: String? = null
    ): SettlementEvaluation = when (track) {
        SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW -> {
            val ok = amountZar > 0.0 && clearedDepositZar >= amountZar
            SettlementEvaluation(
                trackGroup = "TRACK_A",
                track = track,
                httpStatus = if (ok) 200 else 402,
                gateState = if (ok) "CLEARED_FOR_DISPATCH" else "ESCROW_HOLD",
                founderOutOfPocketCapexZar = 0,
                settledRevenueBaseline = BASELINE_REVENUE,
                reason = if (ok) "Pre-cleared escrow deposit satisfies Track A gate."
                else "HTTP 402 ESCROW_HOLD: full upfront deposit required before dispatch."
            )
        }
        SettlementTrack.PROMO_DEFERRED_6M_FREE_SUBSCRIPTION -> SettlementEvaluation(
            trackGroup = "TRACK_B",
            track = track,
            httpStatus = if (mandateVerified) 200 else 402,
            gateState = if (mandateVerified) "PROMO_MANDATE_ACTIVE" else "MANDATE_REQUIRED",
            founderOutOfPocketCapexZar = 0,
            settledRevenueBaseline = BASELINE_REVENUE,
            reason = if (mandateVerified) "100 Mbps M1–6 FREE active; R499/mo from Month 7."
            else "Verified DebiCheck/Card mandate required."
        )
        SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD -> SettlementEvaluation(
            trackGroup = "TRACK_B",
            track = track,
            httpStatus = if (mandateVerified) 200 else 402,
            gateState = if (mandateVerified) "RECURRING_ACTIVE" else "PAYMENT_METHOD_REQUIRED",
            founderOutOfPocketCapexZar = 0,
            settledRevenueBaseline = BASELINE_REVENUE,
            reason = if (mandateVerified) "Recurring billing rail verified."
            else "Attach verified DebiCheck, Card, or USSD top-up method."
        )
        SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE -> {
            val hasToken = !creditApprovalToken.isNullOrBlank() && creditApprovalToken.trim().length >= 8
            SettlementEvaluation(
                trackGroup = "TRACK_B",
                track = track,
                httpStatus = if (hasToken) 200 else 403,
                gateState = if (hasToken) "NET30_APPROVED" else "HOLD_APPROVAL_REQUIRED",
                founderOutOfPocketCapexZar = 0,
                settledRevenueBaseline = BASELINE_REVENUE,
                reason = if (hasToken) "Enterprise Net-30 approved with verified finance token."
                else "Verified credit/finance approval token (min 8 chars) required."
            )
        }
    }

    data class FastCashSku(
        val sku: String,
        val streamId: String,
        val title: String,
        val entity: String,
        val track: SettlementTrack,
        val unitPriceZar: Double,
        val directCogsZar: Double,
        val processingFeePct: Double,
        val defaultCommissionPct: Double,
        val upfrontDepositZar: Double
    )

    data class UnitEconomicsEstimate(
        val sku: String,
        val units: Int,
        val monthlyNetRevenueZar: Double,
        val monthlyGrossProfitZar: Double,
        val monthlyResellerCommissionZar: Double,
        val monthlyNetContributionZar: Double,
        val grossMarginPct: Double,
        val netContributionMarginPct: Double,
        val annualizedNetContributionZar: Double,
        val upfrontEscrowDepositZar: Double,
        val metricType: String = "ESTIMATE",
        val settledBaseline: String = BASELINE_REVENUE
    )

    val fastCashSkus: List<FastCashSku> = listOf(
        FastCashSku("ESIM-GLOBAL-10GB", "STR-08", "Global QR eSIM (10 GB)", "Switch Universal CORE", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW, 399.0, 165.0, 2.9, 12.0, 399.0),
        FastCashSku("BPO-POD-STARTER-5", "STR-09", "BPO Starter Pod (5 Seats)", "Illuminated-Connect", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW, 9999.0, 4100.0, 2.6, 10.0, 2499.0),
        FastCashSku("MATRIX-GPT-PRO", "STR-18", "Matrix GPT™ Studio Pro", "SwitchGPT & Matrix GPT™", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD, 499.0, 135.0, 2.9, 15.0, 0.0),
        FastCashSku("SWITCH-GUARD-WARRANTY", "STR-04", "Switch-Guard™ Warranty", "Switch Universal CORE", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD, 99.0, 24.0, 3.1, 10.0, 0.0),
        FastCashSku("SWITCH-STAGE-PRO", "STR-05", "SwitchStage™ Creator Pro", "Switch Universal CORE", SettlementTrack.RECURRING_MONTHLY_EMANDATE_OR_CARD, 299.0, 65.0, 2.9, 12.0, 0.0),
        FastCashSku("BULK-MDU-UNIT", "STR-03", "Bulk MDU Estate (Per Unit)", "Switch Universal CORE", SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE, 249.0, 142.0, 1.5, 8.0, 0.0),
        FastCashSku("FIBRE-100M-POSTPROMO", "STR-01", "True Fibre™ 100M (Post-6M)", "Switch Universal CORE", SettlementTrack.PROMO_DEFERRED_6M_FREE_SUBSCRIPTION, 499.0, 315.0, 2.2, 10.0, 0.0),
        FastCashSku("SWITCHLIST-ESCROW-FEE", "STR-21", "Safe-Escrow 2.0 Mediation", "SwitchList Universal", SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW, 149.0, 22.0, 2.9, 10.0, 149.0)
    )

    private fun round2(value: Double): Double = kotlin.math.round(value * 100.0) / 100.0

    fun calculateUnitEconomics(
        sku: FastCashSku,
        units: Int,
        discountPct: Double = 0.0,
        commissionPct: Double = sku.defaultCommissionPct
    ): UnitEconomicsEstimate {
        val safeUnits = units.coerceIn(1, 50_000)
        val safeDisc = discountPct.coerceIn(0.0, 40.0)
        val safeComm = commissionPct.coerceIn(0.0, 35.0)
        val netRev = sku.unitPriceZar * safeUnits * (1.0 - safeDisc / 100.0)
        val cogs = sku.directCogsZar * safeUnits
        val fee = netRev * (sku.processingFeePct / 100.0)
        val grossProfit = netRev - cogs - fee
        val comm = netRev * (safeComm / 100.0)
        val netContrib = grossProfit - comm
        val gmPct = if (netRev > 0.0) (grossProfit / netRev) * 100.0 else 0.0
        val nmPct = if (netRev > 0.0) (netContrib / netRev) * 100.0 else 0.0
        return UnitEconomicsEstimate(
            sku = sku.sku,
            units = safeUnits,
            monthlyNetRevenueZar = round2(netRev),
            monthlyGrossProfitZar = round2(grossProfit),
            monthlyResellerCommissionZar = round2(comm),
            monthlyNetContributionZar = round2(netContrib),
            grossMarginPct = round2(gmPct),
            netContributionMarginPct = round2(nmPct),
            annualizedNetContributionZar = round2(netContrib * 12.0),
            upfrontEscrowDepositZar = round2(sku.upfrontDepositZar * safeUnits)
        )
    }

    fun buildWhatsAppQuoteUrl(sku: FastCashSku, est: UnitEconomicsEstimate): String {
        val digits = SUPPORT.filter { it.isDigit() }
        val gate = when (sku.track) {
            SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW -> "HTTP 402 ESCROW_HOLD"
            SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE -> "HTTP 403 HOLD_APPROVAL_REQUIRED"
            else -> "HTTP 402 MANDATE_REQUIRED"
        }
        val msg = "Quote Request | ${sku.title} (${sku.sku}) x ${est.units} | " +
            "Est. Monthly: R${"%.2f".format(est.monthlyNetRevenueZar)} (ESTIMATE) | " +
            "Gate: $gate | USSD: $USSD | Baseline: $BASELINE_REVENUE | $COPYRIGHT"
        return "https://wa.me/$digits?text=${java.net.URLEncoder.encode(msg, "UTF-8")}"
    }
}
