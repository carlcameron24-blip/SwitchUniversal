package com.example.switchuniversal.data.repository

import com.example.switchuniversal.data.model.*
import kotlin.math.roundToLong

/**
 * AETHER-NeT SUPER (v7) — Autonomous 12-Stream Revenue & Playbook Engine
 * Strict governance: all modeled yields are PROJECTION; actualSettledZar is R0.00 until live webhooks clear.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
object AetherAutopilotRepository {

    private const val ZAR_TO_USD = 1.0 / 17.49
    private const val ZAR_TO_GBP = 1.0 / 22.15

    val revenueStreams: List<AetherRevenueStreamDef> = listOf(
        AetherRevenueStreamDef(
            "QUAD_PLAY_SUBS",
            "Quad-Play Fibre & 5G Subscriptions",
            AetherRevenueCategory.SUBSCRIPTIONS,
            "Monthly Recurring",
            48.0,
            "Stripe invoice.paid -> WireGuard/eSIM auto-provision",
            "BLOCKED_CREDENTIALS_REQUIRED",
            "Direct merchant settlement via authorized processor."
        ),
        AetherRevenueStreamDef(
            "STS_UTILITY_REBATE",
            "7-Continent STS Utility Rebates (2.5%)",
            AetherRevenueCategory.UTILITIES,
            "Per Token / Real-Time",
            92.0,
            "Authorized STS aggregator vending webhook",
            "BLOCKED_CREDENTIALS_REQUIRED",
            "Zero customer fee; no utility float custody."
        ),
        AetherRevenueStreamDef(
            "FAST_TV_ADS",
            "FAST TV Programmatic Ad Yield (SSAI)",
            AetherRevenueCategory.ADS_AND_MESH,
            "Daily CPM Auction",
            84.0,
            "SSAI impression fill-rate & CPM payout feed",
            "ARCHITECTURE_SPEC",
            "500-1,200+ ad-supported channels."
        ),
        AetherRevenueStreamDef(
            "MESH_BANDWIDTH_ARB",
            "Community Mesh & Wholesale eSIM Pool",
            AetherRevenueCategory.ADS_AND_MESH,
            "Usage-Based",
            71.0,
            "MPTCP node telemetry & credit metering",
            "ARCHITECTURE_SPEC",
            "5GB eSIM credit per 20GB shared (non-transferable)."
        ),
        AetherRevenueStreamDef(
            "ANYCAST_IP_DDOS",
            "Static Anycast IP & DDoS Shield",
            AetherRevenueCategory.ENTERPRISE,
            "Monthly Recurring",
            86.0,
            "BIRD2 BGP policy activation across 4 PoPs",
            "ARCHITECTURE_SPEC",
            "JNB-01, LHR-01, NYC-01, SIN-01 add-on."
        ),
        AetherRevenueStreamDef(
            "GLOBAL_VOICE_DID",
            "Global Voice/SMS Numbers (+27/+44/+1)",
            AetherRevenueCategory.SUBSCRIPTIONS,
            "Monthly + Per-Min",
            68.0,
            "Authorized VoIP carrier API provisioning",
            "BLOCKED_CREDENTIALS_REQUIRED",
            "Delivered via licensed telecom partners."
        ),
        AetherRevenueStreamDef(
            "LEO_STANDBY_FAILOVER",
            "LEO Satellite Standby SLA Retainer",
            AetherRevenueCategory.ENTERPRISE,
            "Monthly Recurring",
            62.0,
            "Starlink/OneWeb failover health monitor",
            "ARCHITECTURE_SPEC",
            "Client-funded hardware; orchestration SLA fee."
        ),
        AetherRevenueStreamDef(
            "VNO_WHITE_LABEL_LIC",
            "White-Label VNO & SUPER-OS License",
            AetherRevenueCategory.ENTERPRISE,
            "Monthly SaaS + RevShare",
            91.0,
            "Multi-tenant RBAC workspace provisioning",
            "BLOCKED_CREDENTIALS_REQUIRED",
            "Pure B2B platform licensing."
        ),
        AetherRevenueStreamDef(
            "GROUP_CROSS_SELL_REF",
            "Group Referral Flywheel (Wealth/Voyage/List)",
            AetherRevenueCategory.COMMERCE_REFERRALS,
            "Per Qualified Referral",
            95.0,
            "Affirmative POPIA consent -> Partner handover",
            "ADAPTER_READY",
            "Non-custodial referral only."
        ),
        AetherRevenueStreamDef(
            "SWITCHGPT_AI_MARGIN",
            "SwitchGPT Multi-Model Token Margin",
            AetherRevenueCategory.AI_AND_API,
            "Metered Monthly",
            64.0,
            "Atomic quota reservation & period close",
            "BLOCKED_CREDENTIALS_REQUIRED",
            "Upstream keys strictly server-side."
        ),
        AetherRevenueStreamDef(
            "CHURN_WINBACK_AUTO",
            "Automated Churn Recovery (30% Win-Back)",
            AetherRevenueCategory.SUBSCRIPTIONS,
            "Recovered MRR",
            45.0,
            "Stripe sub.deleted -> Resend win-back cadence",
            "BLOCKED_CREDENTIALS_REQUIRED",
            "Requires affirmative marketing opt-in."
        ),
        AetherRevenueStreamDef(
            "IOT_MULTI_IMSI_POOL",
            "IoT, Fleet & Maritime Multi-IMSI Pools",
            AetherRevenueCategory.ENTERPRISE,
            "Monthly Pooled Usage",
            58.0,
            "GSMA SM-DP+ pool alert & top-up intent",
            "ARCHITECTURE_SPEC",
            "800+ mobile networks via wholesale partners."
        ),
        AetherRevenueStreamDef(
            "CYBER_DNS_SHIELD",
            "Zero-Trust DNS & Family Cyber Shield",
            AetherRevenueCategory.SUBSCRIPTIONS,
            "Monthly Recurring",
            93.0,
            "Active WireGuard peer DNS policy flag",
            "ARCHITECTURE_SPEC",
            "Pure software security policy subscription."
        ),
        AetherRevenueStreamDef(
            "TRAVEL_ESIM_AFFILIATE",
            "Global Travel eSIM Checkout (195 Countries)",
            AetherRevenueCategory.COMMERCE_REFERRALS,
            "Per Roaming Pack",
            38.0,
            "SwitchVoyage trip -> HTTP 402 eSIM QR",
            "BLOCKED_CREDENTIALS_REQUIRED",
            "Fulfilled via licensed eSIM wholesalers."
        ),
        AetherRevenueStreamDef(
            "EDGE_CDN_COMPUTE",
            "Edge PoP CDN & Cache Offload SaaS",
            AetherRevenueCategory.ENTERPRISE,
            "Metered Per TB",
            79.0,
            "Edge egress metering webhook per PoP",
            "ARCHITECTURE_SPEC",
            "Regional cache offload across 4 PoPs."
        ),
        AetherRevenueStreamDef(
            "DEVICE_FINANCE_REF",
            "Wi-Fi 7 / OpenWrt Router Referral",
            AetherRevenueCategory.COMMERCE_REFERRALS,
            "Per Shipped Unit",
            96.0,
            "Approved partner hardware order webhook",
            "ADAPTER_READY",
            "Affiliate referral only; no hardware custody."
        ),
        AetherRevenueStreamDef(
            "DATA_INSIGHTS_ANON",
            "POPIA-Safe Network Latency Index API",
            AetherRevenueCategory.AI_AND_API,
            "Monthly B2B API License",
            94.0,
            "Monthly API quota close & PDF report",
            "ADAPTER_READY",
            "Strictly k-anonymized telemetry; zero PII."
        ),
        AetherRevenueStreamDef(
            "MARKETPLACE_LISTING_FEE",
            "SwitchList Installer Lead Auctions",
            AetherRevenueCategory.COMMERCE_REFERRALS,
            "Per Qualified Lead",
            91.0,
            "Consent-verified lead match via SwitchList",
            "ADAPTER_READY",
            "Lead fee only; direct merchant contract."
        )
    )

    val defaultPlaybooks: List<AetherAutopilotPlaybook> = listOf(
        AetherAutopilotPlaybook(
            "pb-free-upsell", "FREE_TO_PAID_UPSELL",
            "Free Mesh -> Fibre 500 Auto-Upsell",
            "free_tier.monthly_usage_gb >= 40 OR throttle_hits >= 3",
            "Offer Fibre 500 / 1G Quad-Play zero-contract upgrade with HTTP 402 checkout.",
            "TURBO-UPSELL AI", "STRIPE_SECRET_KEY", 14.5, true
        ),
        AetherAutopilotPlaybook(
            "pb-churn-winback", "CHURN_WINBACK_30",
            "30% Automated Win-Back Sequence",
            "stripe.customer.subscription.deleted",
            "Cleanup referral attribution + queue Day 1/7/21 win-back drafts via Resend.",
            "PHOENIX-WINBACK AI", "RESEND_API_KEY", 28.0, true
        ),
        AetherAutopilotPlaybook(
            "pb-utility-nudge", "UTILITY_REPEAT_REMINDER",
            "Smart Prepaid Utility Restock Trigger",
            "utility_order.days_since_last_token >= 25",
            "Send 0%-fee STS meter reminder (2.5% projected merchant rebate).",
            "UTILITY-YIELD AI", "AETHER_NET_STS_AGGREGATOR_KEY", 19.0, true
        ),
        AetherAutopilotPlaybook(
            "pb-failover-upsell", "BGP_FAILOVER_ENTERPRISE_LEAD",
            "WAN Drop -> LEO Standby SLA Offer",
            "super_os.primary_link_flaps >= 2_in_7d",
            "Route account to B2B-TITAN AI for LEO standby + Static Anycast IP quote.",
            "B2B-TITAN AI", "AETHER_NET_WIREGUARD_CTRL_URL", 11.2, true, "ARCHITECTURE_SPEC"
        ),
        AetherAutopilotPlaybook(
            "pb-partner-accel", "PARTNER_TIER_ACCELERATOR",
            "90-Day Partner Viral Tier Unlock",
            "partner.attributed_paid_subs >= 10_within_90d",
            "Upgrade partner recurring rate (15% -> 20% ESTIMATE) & alert PARTNER-FORGE AI.",
            "PARTNER-FORGE AI", "STRIPE_WEBHOOK_SECRET", 22.0, true
        ),
        AetherAutopilotPlaybook(
            "pb-quota-upgrade", "QUOTA_OVERAGE_UPGRADE",
            "SwitchGPT 80% Quota Auto-Scale Prompt",
            "switchgpt.tenant_tokens_pct >= 80",
            "Offer step-up from COMMUNITY_FREE -> PRO_RESEARCHER or ENTERPRISE_CORE.",
            "MARGIN-GUARD AI", "GEMINI_API_KEY", 9.8, false
        ),
        AetherAutopilotPlaybook(
            "pb-travel-esim", "TRAVEL_ESIM_ROAMING_NUDGE",
            "Travel Itinerary -> eSIM Pack Offer",
            "switchvoyage.trip_days <= 3 OR foreign_ip",
            "Present destination eSIM pass with one-tap non-custodial HTTP 402 checkout.",
            "ROAM-SCOUT AI", "STRIPE_SECRET_KEY", 16.4, true
        ),
        AetherAutopilotPlaybook(
            "pb-dns-bundle", "DNS_SHIELD_BUNDLE_UPSELL",
            "High Threat Blocks -> DNS Shield Add-On",
            "super_os.blocked_trackers_7d >= 250",
            "Send security digest recommending Zero-Trust DNS & Family Shield (R59/mo ESTIMATE).",
            "AEGIS-CYBER AI", "AETHER_NET_WIREGUARD_CTRL_URL", 18.2, true, "ARCHITECTURE_SPEC"
        ),
        AetherAutopilotPlaybook(
            "pb-edge-cdn", "EDGE_CDN_TENANT_OFFER",
            "B2B Traffic Spike -> Edge CDN Offload",
            "tenant.monthly_egress_gb >= 800",
            "Stage regional cache offload quote across JNB-01/LHR-01/NYC-01/SIN-01 PoPs.",
            "B2B-TITAN AI", "RESEND_API_KEY", 13.7, false
        )
    )

    private fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0
    private fun round1(value: Double): Double = (value * 10.0).roundToLong() / 10.0

    fun simulate(input: AetherSimulationInput, currency: AetherCurrency): AetherSimulationResult {
        val subs = input.activeSubscribers.coerceIn(0, 1_000_000)
        val utilSpend = input.avgUtilitySpendZar.coerceIn(0.0, 50_000.0)
        val b2b = input.b2bTenants.coerceIn(0, 10_000)
        val partners = input.activePartners.coerceIn(0, 50_000)
        val tvHrs = input.fastTvDailyHours.coerceIn(0.0, 16.0)

        val rate = when (currency) {
            AetherCurrency.ZAR -> 1.0
            AetherCurrency.USD -> ZAR_TO_USD
            AetherCurrency.GBP -> ZAR_TO_GBP
        }

        val rawMap = mapOf(
            "QUAD_PLAY_SUBS" to subs * 0.34 * 899.0,
            "STS_UTILITY_REBATE" to subs * 0.65 * utilSpend * 0.025,
            "FAST_TV_ADS" to subs * 0.8 * tvHrs * 30.0 * 0.85,
            "MESH_BANDWIDTH_ARB" to subs * 0.55 * 38.0,
            "ANYCAST_IP_DDOS" to subs * 0.18 * 149.0,
            "GLOBAL_VOICE_DID" to subs * 0.22 * 119.0,
            "LEO_STANDBY_FAILOVER" to subs * 0.08 * 399.0,
            "VNO_WHITE_LABEL_LIC" to b2b * 4999.0,
            "GROUP_CROSS_SELL_REF" to (subs * 0.06 + partners * 0.8) * 175.0,
            "SWITCHGPT_AI_MARGIN" to (subs * 0.14 * 49.0 + b2b * 650.0),
            "CHURN_WINBACK_AUTO" to subs * 0.025 * 0.28 * 629.0,
            "IOT_MULTI_IMSI_POOL" to b2b * 0.45 * 1299.0,
            "CYBER_DNS_SHIELD" to subs * 0.26 * 59.0,
            "TRAVEL_ESIM_AFFILIATE" to subs * 0.09 * 249.0,
            "EDGE_CDN_COMPUTE" to b2b * 1.1 * 890.0,
            "DEVICE_FINANCE_REF" to subs * 0.035 * 220.0,
            "DATA_INSIGHTS_ANON" to b2b * 0.15 * 2999.0,
            "MARKETPLACE_LISTING_FEE" to subs * 0.04 * 95.0
        )

        val totalMrrZar = rawMap.values.sum()
        val projections = revenueStreams.map { def ->
            val monthlyZar = round2(rawMap[def.streamCode] ?: 0.0)
            val gpZar = round2((monthlyZar * def.targetGrossMarginPct) / 100.0)
            val share = if (totalMrrZar > 0.0) round1((monthlyZar / totalMrrZar) * 100.0) else 0.0
            AetherStreamProjection(
                def = def,
                monthlyZar = monthlyZar,
                monthlyDisplay = round2(monthlyZar * rate),
                grossProfitZar = gpZar,
                sharePct = share
            )
        }.sortedByDescending { it.monthlyZar }

        val mrrZar = round2(totalMrrZar)
        val arrZar = round2(mrrZar * 12.0)
        val gpMonthly = round2(projections.sumOf { it.grossProfitZar })
        val blendedMargin = if (mrrZar > 0.0) round1((gpMonthly / mrrZar) * 100.0) else 0.0
        val arpuZar = if (subs > 0) round2(mrrZar / subs) else 0.0

        return AetherSimulationResult(
            currency = currency,
            projectedMrrZar = mrrZar,
            projectedMrrDisplay = round2(mrrZar * rate),
            projectedArrZar = arrZar,
            projectedArrDisplay = round2(arrZar * rate),
            projectedGrossProfitMonthlyZar = gpMonthly,
            blendedGrossMarginPct = blendedMargin,
            blendedArpuZar = arpuZar,
            blendedArpuDisplay = round2(arpuZar * rate),
            actualSettledZar = 0.0,
            streams = projections
        )
    }

    fun evaluatePlaybooksDryRun(playbooks: List<AetherAutopilotPlaybook>): List<AetherPlaybookEvaluationResult> {
        return playbooks.filter { it.isEnabled }.map { pb ->
            AetherPlaybookEvaluationResult(
                playbookCode = pb.code,
                name = pb.name,
                specialistCode = pb.aiSpecialistCode,
                actionSummary = pb.actionSummary
            )
        }
    }

    fun forecast12Months(input: AetherSimulationInput, currency: AetherCurrency): AetherForecastResult {
        val rate = when (currency) {
            AetherCurrency.ZAR -> 1.0
            AetherCurrency.USD -> ZAR_TO_USD
            AetherCurrency.GBP -> ZAR_TO_GBP
        }
        data class Config(val key: String, val label: String, val growth: Double, val churn: Double, val b2bGrowth: Double)
        val configs = listOf(
            Config("CONSERVATIVE", "Conservative", 6.0, 3.2, 4.0),
            Config("BASE", "Base", 12.0, 2.5, 9.0),
            Config("HYPERGROWTH", "Hypergrowth", 22.0, 1.9, 16.0)
        )
        val scenarios = configs.map { cfg ->
            val subFactor = 1.0 + (cfg.growth - cfg.churn) / 100.0
            val b2bFactor = 1.0 + cfg.b2bGrowth / 100.0
            var subs = input.activeSubscribers.coerceIn(0, 1_000_000)
            var b2b = input.b2bTenants.coerceIn(0, 10_000)
            var partners = input.activePartners.coerceIn(0, 50_000)
            var cumulative = 0.0

            val pts = (1..12).map { m ->
                if (m > 1) {
                    subs = (subs * subFactor).roundToLong().toInt()
                    b2b = (b2b * b2bFactor).roundToLong().toInt()
                    partners = (partners * (1.0 + (cfg.growth * 0.65) / 100.0)).roundToLong().toInt()
                }
                val mSim = simulate(
                    input.copy(activeSubscribers = subs, b2bTenants = b2b, activePartners = partners),
                    currency
                )
                cumulative = round2(cumulative + mSim.projectedMrrZar)
                AetherForecastPoint(
                    month = m,
                    subscribers = subs,
                    mrrZar = mSim.projectedMrrZar,
                    mrrDisplay = round2(mSim.projectedMrrZar * rate),
                    cumulativeZar = cumulative,
                    cumulativeDisplay = round2(cumulative * rate)
                )
            }
            val last = pts.last()
            AetherForecastScenario(
                key = cfg.key,
                label = cfg.label,
                monthlyGrowthRatePct = cfg.growth,
                monthlyChurnRatePct = cfg.churn,
                month12MrrZar = last.mrrZar,
                month12MrrDisplay = last.mrrDisplay,
                cumulative12mZar = last.cumulativeZar,
                cumulative12mDisplay = last.cumulativeDisplay,
                points = pts
            )
        }
        return AetherForecastResult(currency = currency, scenarios = scenarios, actualSettledZar = 0.0)
    }

    fun buildReadinessReport(playbooks: List<AetherAutopilotPlaybook>): AetherReadinessReport {
        val ready = revenueStreams.count { it.adapterStatus == "ADAPTER_READY" }
        val blocked = revenueStreams.count { it.adapterStatus == "BLOCKED_CREDENTIALS_REQUIRED" }
        val spec = revenueStreams.count { it.adapterStatus == "ARCHITECTURE_SPEC" }
        val score = if (revenueStreams.isNotEmpty()) round1((ready.toDouble() / revenueStreams.size) * 100.0) else 0.0
        return AetherReadinessReport(
            totalStreams = revenueStreams.size,
            adapterReadyCount = ready,
            blockedCredentialsCount = blocked,
            architectureSpecCount = spec,
            readinessScorePct = score,
            activePlaybooksCount = playbooks.count { it.isEnabled },
            totalPlaybooksCount = playbooks.size,
            actualSettledZar = 0.0
        )
    }

    fun computePnl(
        simInput: AetherSimulationInput,
        pnlInput: AetherPnlInput,
        currency: AetherCurrency,
        liveUtilityIntents: Int = 0,
        liveReferrals: Int = 0
    ): AetherPnlResult {
        val sim = simulate(simInput, currency)
        val subs = simInput.activeSubscribers.coerceIn(0, 1_000_000)
        val b2b = simInput.b2bTenants.coerceIn(0, 10_000)
        val rate = when (currency) {
            AetherCurrency.ZAR -> 1.0
            AetherCurrency.USD -> ZAR_TO_USD
            AetherCurrency.GBP -> ZAR_TO_GBP
        }

        val demandPct = pnlInput.demandRealizationPct.coerceIn(10.0, 150.0)
        val demandFactor = demandPct / 100.0
        val churnPct = pnlInput.monthlyChurnPct.coerceIn(0.5, 20.0)
        val cac = pnlInput.blendedCacZar.coerceIn(50.0, 5000.0)
        val mktSpend = pnlInput.monthlyMarketingSpendZar.coerceIn(0.0, 25_000_000.0)

        val grossCapMrr = sim.projectedMrrZar
        val adjMrr = round2(grossCapMrr * demandFactor)
        val adjGp = round2(sim.projectedGrossProfitMonthlyZar * demandFactor)
        val adjArpu = if (subs > 0) adjMrr / subs else 0.0

        val licensedCodes = setOf("QUAD_PLAY_SUBS", "GLOBAL_VOICE_DID", "ANYCAST_IP_DDOS", "CHURN_WINBACK_AUTO")
        val licensedRev = sim.streams.filter { it.def.streamCode in licensedCodes }
            .sumOf { it.monthlyZar * demandFactor }

        val globalReg = if (!pnlInput.includeGlobalRegReserve) 0.0
            else if (subs < 10_000) 22000.0
            else 85000.0

        val lines = listOf(
            AetherCostLineItem("MARKETING_PAID_PARTNER", "Marketing & Partner Acquisition", "MARKETING", round2(mktSpend), round2(mktSpend * rate), "Blended CAC R${cac.toInt()}"),
            AetherCostLineItem("ICASA_ECNS_ECS", "ICASA ECS / ECNS Licence Reserve", "REGULATORY_LICENSING", 18500.0, round2(18500.0 * rate), "SA telecom licensing & renewals"),
            AetherCostLineItem("USAF_SPECTRUM_NUM", "ICASA USAF (0.2%) & Numbering", "REGULATORY_LICENSING", round2(4500.0 + licensedRev * 0.002), round2((4500.0 + licensedRev * 0.002) * rate), "0.2% licensed telecom rev + base"),
            AetherCostLineItem("OFCOM_FCC_GLOBAL", "Global Reg (Ofcom / FCC / EU)", "REGULATORY_LICENSING", globalReg, round2(globalReg * rate), if (pnlInput.includeGlobalRegReserve) "Cross-border filings reserve" else "Domestic SA only"),
            AetherCostLineItem("POPIA_GDPR_DPO", "POPIA / GDPR DPO & Audits", "COMPLIANCE_SECURITY", round2(14000.0 + subs * 1.2), round2((14000.0 + subs * 1.2) * rate), "R14k + R1.20/sub privacy compliance"),
            AetherCostLineItem("FICA_PCI_KYC", "KYC / AML / PCI & Rail Fees", "COMPLIANCE_SECURITY", round2(8500.0 + adjMrr * 0.018), round2((8500.0 + adjMrr * 0.018) * rate), "1.8% gateway fees + KYC checks"),
            AetherCostLineItem("CYBER_PI_INSURANCE", "Cyber & PI Insurance Reserve", "COMPLIANCE_SECURITY", round2(12000.0 + subs * 0.9), round2((12000.0 + subs * 0.9) * rate), "R12k + R0.90/sub SLA protection"),
            AetherCostLineItem("LEGAL_TAX_AUDIT", "Audit, VAT/Tax & Legal Retainer", "COMPLIANCE_SECURITY", round2(16000.0 + b2b * 650.0), round2((16000.0 + b2b * 650.0) * rate), "R16k + R650/B2B tenant"),
            AetherCostLineItem("AWS_NOC_SUPPORT", "AWS af-south-1 & 24/7 NOC", "INFRA_OPS", round2(24000.0 + subs * 18.0 + b2b * 1100.0), round2((24000.0 + subs * 18.0 + b2b * 1100.0) * rate), "R24k + R18/sub + R1.1k/B2B")
        )

        val regCompTotal = round2(lines.filter { it.category == "REGULATORY_LICENSING" || it.category == "COMPLIANCE_SECURITY" }.sumOf { it.monthlyZar })
        val infraTotal = round2(lines.filter { it.category == "INFRA_OPS" }.sumOf { it.monthlyZar })
        val netProfit = round2(adjGp - mktSpend - regCompTotal - infraTotal)
        val netMarginPct = if (adjMrr > 0.0) round1((netProfit / adjMrr) * 100.0) else 0.0

        val monthlyGpPerSub = if (subs > 0) adjGp / subs else 0.0
        val ltv = round2(monthlyGpPerSub / (churnPct / 100.0))
        val ltvCac = if (cac > 0.0) round2(ltv / cac) else 0.0
        val payback = if (monthlyGpPerSub > 0.0) round1(cac / monthlyGpPerSub) else 0.0
        val fixedCosts = mktSpend + 18500.0 + 4500.0 + globalReg + 14000.0 + 8500.0 + 12000.0 + 16000.0 + 24000.0 + b2b * 1750.0
        val netVarContrib = (monthlyGpPerSub - (1.2 + 0.9 + 18.0 + adjArpu * 0.02)).coerceAtLeast(1.0)
        val breakEvenSubs = kotlin.math.ceil(fixedCosts / netVarContrib).toInt()

        return AetherPnlResult(
            currency = currency,
            grossCapacityMrrZar = grossCapMrr,
            demandAdjustedMrrZar = adjMrr,
            demandAdjustedMrrDisplay = round2(adjMrr * rate),
            demandAdjustedGrossProfitZar = adjGp,
            totalMarketingSpendZar = round2(mktSpend),
            totalMarketingSpendDisplay = round2(mktSpend * rate),
            totalRegulatoryComplianceZar = regCompTotal,
            totalRegulatoryComplianceDisplay = round2(regCompTotal * rate),
            totalInfraOpsZar = infraTotal,
            totalInfraOpsDisplay = round2(infraTotal * rate),
            netOperatingProfitZar = netProfit,
            netOperatingProfitDisplay = round2(netProfit * rate),
            netOperatingMarginPct = netMarginPct,
            impliedMonthlyNewAdds = if (cac > 0.0) (mktSpend / cac).toInt() else 0,
            ltvZar = ltv,
            ltvToCacRatio = ltvCac,
            cacPaybackMonths = payback,
            breakEvenSubscribers = breakEvenSubs,
            liveVerifiedUtilityIntents = liveUtilityIntents,
            liveVerifiedReferrals = liveReferrals,
            actualSettledZar = 0.0,
            costLines = lines
        )
    }

    fun formatCompactCurrency(amount: Double, currency: AetherCurrency): String {
        val sym = currency.symbol
        val sign = if (amount < 0) "-" else ""
        val absAmt = kotlin.math.abs(amount)
        return when {
            absAmt >= 1_000_000 -> "${sign}${sym}${String.format(java.util.Locale.US, "%.2fM", absAmt / 1_000_000.0)}"
            absAmt >= 1_000 -> "${sign}${sym}${String.format(java.util.Locale.US, "%,.0f", absAmt)}"
            else -> "${sign}${sym}${String.format(java.util.Locale.US, "%.2f", absAmt)}"
        }
    }
}

