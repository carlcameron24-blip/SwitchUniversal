package com.example.switchuniversal.data.repository

import com.example.switchuniversal.data.model.*
import java.util.UUID

/**
 * AETHER-NeT SUPER (v6) — Product Repository
 * Standalone flagship product of Switch Universal Group
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
object AetherNetRepository {

    val superOsStack: List<String> = listOf(
        "OpenWrt",
        "MPTCP",
        "WireGuard",
        "CAKE SQM",
        "BIRD2 BGP Anycast"
    )

    val accessLayers: List<String> = listOf(
        "Full Fibre (FTTH / XGS-PON)",
        "Coaxial Cable",
        "Copper ADSL / VDSL2",
        "800+ Mobile Networks (Multi-IMSI 5G eSIMs)",
        "LEO Satellites (Starlink / OneWeb)"
    )

    val regionalPops: List<AetherPopNode> = listOf(
        AetherPopNode("JNB-01", "Johannesburg / uMhlanga", "South Africa", "Africa", 10, "ARCHITECTURE_SPEC"),
        AetherPopNode("LHR-01", "London", "United Kingdom", "Europe", 10, "ARCHITECTURE_SPEC"),
        AetherPopNode("NYC-01", "New York", "United States", "North America", 10, "ARCHITECTURE_SPEC"),
        AetherPopNode("SIN-01", "Singapore", "Singapore", "Asia", 10, "ARCHITECTURE_SPEC")
    )

    val plans: List<AetherPlanTier> = listOf(
        AetherPlanTier(
            id = "aether-super-free",
            sku = "AETHER-FREE-0",
            name = "SUPER FREE",
            monthlyUsd = 0.0,
            monthlyZar = 0.0,
            monthlyGbp = 0.0,
            speedLabel = "Community Mesh + Wi-Fi / Dual-SIM Bonding",
            channelsLabel = "500+ Ad-Supported Live FAST TV",
            features = listOf(
                "Zero contracts forever",
                "Community Mesh + local Wi-Fi / Dual-SIM bonding",
                "500+ ad-supported live FAST TV channels",
                "5GB free 5G eSIM credit per 20GB shared"
            ),
            isQuadPlay = false,
            isFreeTier = true
        ),
        AetherPlanTier(
            id = "aether-fibre-100",
            sku = "AETHER-F100",
            name = "SUPER Fibre 100",
            monthlyUsd = 39.0,
            monthlyZar = 599.0,
            monthlyGbp = 31.0,
            speedLabel = "100 Mbps FTTH + 5G Failover",
            channelsLabel = "500+ TV Channels",
            features = listOf(
                "100 Mbps FTTH primary line",
                "Automatic 5G failover (<10ms target)",
                "500+ live FAST TV channels",
                "Zero contract lock-in"
            )
        ),
        AetherPlanTier(
            id = "aether-fibre-500",
            sku = "AETHER-F500",
            name = "SUPER Fibre 500",
            monthlyUsd = 59.0,
            monthlyZar = 899.0,
            monthlyGbp = 47.0,
            speedLabel = "500 Mbps FTTH + Global Voice/SMS",
            channelsLabel = "800+ TV Channels",
            features = listOf(
                "500 Mbps FTTH high-speed link",
                "Global Voice/SMS number (+27 / +44 / +1)",
                "800+ live TV channels",
                "Single static Anycast IP"
            )
        ),
        AetherPlanTier(
            id = "aether-fibre-1g-quad",
            sku = "AETHER-Q1000",
            name = "SUPER Fibre 1 Gbps Quad-Play",
            monthlyUsd = 89.0,
            monthlyZar = 1399.0,
            monthlyGbp = 71.0,
            speedLabel = "1 Gbps FTTH + Unlimited 5G",
            channelsLabel = "1,200+ 4K TV Channels",
            features = listOf(
                "1 Gbps FTTH + Unlimited 5G Multi-IMSI eSIM",
                "1,200+ 4K live TV channels",
                "Smart Utility Sync (7-Continent Hub)",
                "Full Quad-Play bundle, zero contracts"
            ),
            isQuadPlay = true
        ),
        AetherPlanTier(
            id = "aether-hyper-10g",
            sku = "AETHER-X10G",
            name = "SUPER Hyper-Fibre 10 Gbps",
            monthlyUsd = 199.0,
            monthlyZar = 3299.0,
            monthlyGbp = 159.0,
            speedLabel = "10 Gbps XGS-PON + LEO Satellite",
            channelsLabel = "1,200+ 4K TV Channels",
            features = listOf(
                "10 Gbps XGS-PON symmetrical link",
                "LEO Satellite backup (Starlink / OneWeb)",
                "5x Global Voice/SMS numbers",
                "Enterprise / Maritime SLA profile"
            ),
            isQuadPlay = true
        )
    )

    val utilityProviders: List<AetherUtilityProvider> = listOf(
        AetherUtilityProvider("ESKOM_ZA", "Eskom Prepaid", "Africa", "South Africa", "Electricity STS"),
        AetherUtilityProvider("ETHEKWINI_ZA", "eThekwini Electricity & Water", "Africa", "South Africa", "Multi-Utility"),
        AetherUtilityProvider("CITYPOWER_ZA", "City Power Johannesburg", "Africa", "South Africa", "Electricity STS"),
        AetherUtilityProvider("OCTOPUS_UK", "Octopus Energy", "Europe", "United Kingdom", "Multi-Utility"),
        AetherUtilityProvider("CONED_US", "ConEdison (ConEd)", "North America", "United States", "Electricity STS"),
        AetherUtilityProvider("DEWA_AE", "DEWA (Dubai)", "Asia", "UAE", "Multi-Utility"),
        AetherUtilityProvider("ENEL_LATAM", "Enel Distribution", "South America", "Brazil", "Electricity STS", adapterStatus = "ARCHITECTURE_SPEC"),
        AetherUtilityProvider("ORIGIN_AU", "Origin Energy", "Oceania", "Australia", "Multi-Utility", adapterStatus = "ARCHITECTURE_SPEC"),
        AetherUtilityProvider("POLAR_MICROGRID", "Research Station Microgrid", "Antarctica", "Treaty Zone", "Electricity STS", adapterStatus = "ARCHITECTURE_SPEC")
    )

    val aiSpecialists: List<AetherAiSpecialist> = listOf(
        // Customer Line (CUST-100) — 6
        AetherAiSpecialist("sp-thabo", "APEX-CLOSER AI", "Thabo Mokoena", "Plan Selection & Onboarding", AetherLineCode.CUST_100, "Zero-contract matching across FTTH, 5G eSIM, and Quad-Play."),
        AetherAiSpecialist("sp-chloe", "TURBO-UPSELL AI", "Chloe Patel", "Bandwidth & TV Upgrades", AetherLineCode.CUST_100, "Speed boosts, 4K FAST TV bundles, and voice/SMS add-ons."),
        AetherAiSpecialist("sp-amara", "VIP-SHIELD AI", "Amara Ndlovu", "VIP Retention & SLA", AetherLineCode.CUST_100, "Uptime monitoring, failover checks, and priority escalations."),
        AetherAiSpecialist("sp-sophia", "PHOENIX-WINBACK AI", "Sophia Chen", "Reactivation & Win-Back", AetherLineCode.CUST_100, "Returning customer options and 30% win-back offer drafts."),
        AetherAiSpecialist("sp-maya", "ARPU-BOOSTER AI", "Maya Lin", "Value Optimization", AetherLineCode.CUST_100, "Multi-service bundling across fibre, TV, eSIM, and utilities."),
        AetherAiSpecialist("sp-naledi", "CARE-PULSE AI", "Naledi Sithole", "24/7 Customer Care", AetherLineCode.CUST_100, "eSIM QR troubleshooting, billing queries, and ticket triage."),

        // Client Line (CLNT-200) — 3
        AetherAiSpecialist("sp-marcus", "B2B-TITAN AI", "Marcus Vance", "Enterprise & Maritime", AetherLineCode.CLNT_200, "10 Gbps XGS-PON, LEO redundancy, and multi-site proposals."),
        AetherAiSpecialist("sp-tariq", "ANYCAST-SENTINEL AI", "Tariq Al-Mansoor", "BGP Anycast Telemetry", AetherLineCode.CLNT_200, "BIRD2 peering across JNB-01, LHR-01, NYC-01, and SIN-01."),
        AetherAiSpecialist("sp-julian", "CLIENT-CONCIERGE AI", "Julian Sterling", "Dedicated Account Concierge", AetherLineCode.CLNT_200, "Multi-region onboarding, invoicing summaries, and SLA briefs."),

        // Partner Line (PART-300) — 2
        AetherAiSpecialist("sp-zanele", "PARTNER-FORGE AI", "Zanele Khumalo", "Partner Onboarding", AetherLineCode.PART_300, "90-day ?ref= attribution link setup and reseller enablement."),
        AetherAiSpecialist("sp-kieran", "CHANNEL-SYNC AI", "Kieran Gallagher", "Commission & Payout Ops", AetherLineCode.PART_300, "Recurring commission reconciliation and API integrations."),

        // Omni Specialists — 4
        AetherAiSpecialist("sp-liam", "UTILITY-YIELD AI", "Liam O'Connor", "7-Continent Utility Hub", AetherLineCode.OMNI, "0%-fee STS prepaid tokens and 2.5% rebate projections."),
        AetherAiSpecialist("sp-henrik", "MARGIN-GUARD AI", "Henrik Lindqvist", "Unit Economics & Margin", AetherLineCode.OMNI, "ARPU tracking, churn cleanup, and ACTUAL vs ESTIMATE audits."),
        AetherAiSpecialist("sp-devon", "NET-CORE AI", "Devon Naidoo", "SUPER-OS Kernel Architect", AetherLineCode.OMNI, "OpenWrt, MPTCP, WireGuard, CAKE SQM, and Dual-SIM bonding."),
        AetherAiSpecialist("sp-elena", "VOICE-MESH AI", "Elena Rostova", "WebRTC Voice Signaling", AetherLineCode.OMNI, "Low-latency WebRTC two-way voice signaling readiness.")
    )

    val automationAdapters: List<AetherAutomationAdapter> = listOf(
        AetherAutomationAdapter("auto-stripe", "Stripe Subscriptions & Webhooks", "Stripe", "Auto eSIM/WireGuard provisioning & cancellation cleanup", "STRIPE_WEBHOOK_SECRET", "BLOCKED_CREDENTIALS_REQUIRED"),
        AetherAutomationAdapter("auto-resend", "Resend Transactional Email", "Resend", "eSIM QR onboarding packs & 30% win-back email drafts", "RESEND_API_KEY", "BLOCKED_CREDENTIALS_REQUIRED"),
        AetherAutomationAdapter("auto-wg", "WireGuard & eSIM Control Plane", "SUPER-OS", "Automated tunnel & Multi-IMSI profile issuance post-payment", "AETHER_NET_WIREGUARD_CTRL_URL", "ARCHITECTURE_SPEC"),
        AetherAutomationAdapter("auto-sts", "7-Continent STS Aggregator", "Authorized Aggregators", "Non-custodial 0%-fee prepaid electricity/water tokens", "AETHER_NET_STS_AGGREGATOR_KEY", "BLOCKED_CREDENTIALS_REQUIRED"),
        AetherAutomationAdapter("auto-webrtc", "WebRTC Voice Signaling Mesh", "STUN/TURN", "Browser & mobile two-way voice handshake with 15 AI personas", "AETHER_NET_WEBRTC_STUN_URL", "ARCHITECTURE_SPEC"),
        AetherAutomationAdapter("auto-vercel", "Next.js 14 Web Portal Spec", "Vercel", "Edge front-end target connected to af-south-1 Fastify APIs", "VERCEL_PROJECT_ID", "ARCHITECTURE_SPEC")
    )

    fun calculateProjectedRebate(amount: Double, rebatePct: Double = 2.5): Double {
        return ((amount * rebatePct) / 100.0 * 100).toLong() / 100.0
    }

    fun calculateReferralCommissionZar(plan: AetherPlanTier, ratePct: Double = 15.0): Double {
        return ((plan.monthlyZar * ratePct) / 100.0 * 100).toLong() / 100.0
    }

    fun generateSpecialistReply(
        specialist: AetherAiSpecialist,
        prompt: String,
        enableVoiceSignaling: Boolean
    ): AetherSpecialistMessage {
        val rtcRef = if (enableVoiceSignaling) "aether-rtc-${UUID.randomUUID().toString().take(8)}" else null
        val text = buildString {
            append("[${specialist.displayName} • ${specialist.codeName} / ${specialist.line.code}]\n")
            append("Regarding: \"${prompt.take(120)}\"\n\n")
            append("• Specialty: ${specialist.specialty}\n")
            append("• SUPER-OS Stack: OpenWrt + MPTCP + WireGuard + CAKE SQM + BIRD2 BGP Anycast\n")
            append("• Regional PoPs (Spec): JNB-01, LHR-01, NYC-01, SIN-01\n")
            if (rtcRef != null) {
                append("• WebRTC Signaling: $rtcRef (staging handshake only — no live PSTN call simulated)\n")
            }
            append("\nAI Disclosure: AI-generated response by AETHER-NeT SUPER (© 2026 Switch Universal Connect Integrated (Pty) Ltd).")
        }
        return AetherSpecialistMessage(
            id = UUID.randomUUID().toString(),
            fromSpecialist = true,
            text = text,
            webrtcRef = rtcRef
        )
    }

    fun buildUtilityIntent(
        provider: AetherUtilityProvider,
        meterNumber: String,
        amount: Double,
        currency: AetherCurrency,
        email: String
    ): AetherUtilityIntent {
        return AetherUtilityIntent(
            id = "UTIL-${UUID.randomUUID().toString().take(8).uppercase()}",
            providerCode = provider.code,
            providerName = provider.name,
            meterNumber = meterNumber.trim(),
            amount = amount,
            currency = currency,
            customerEmail = email.trim().lowercase(),
            projectedRebate = calculateProjectedRebate(amount, provider.targetMerchantRebatePct),
            status = "AWAITING_PAYMENT (HTTP 402 GATE)",
            createdAt = "Just now"
        )
    }
}
