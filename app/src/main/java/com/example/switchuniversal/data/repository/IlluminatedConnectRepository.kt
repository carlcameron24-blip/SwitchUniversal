package com.example.switchuniversal.data.repository

/**
 * Illuminated-Connect Master Blueprint v5/v6 — Data Models & Canonical Seed Repository
 * Integrated into Switch Universal Group ecosystem with strict CONCEPTUAL / BLUEPRINT labeling.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

data class IlluminatedPricingTier(
    val id: String,
    val category: String, // "BPO_POD", "SOLAR_LIFI", "OS_BUNDLE"
    val name: String,
    val zarPrice: String,
    val usdHint: String,
    val highlight: String,
    val details: String
)

data class IlluminatedOsEngine(
    val number: String,
    val name: String,
    val spec: String,
    val category: String
)

data class IlluminatedSquad(
    val squadNumber: Int,
    val title: String,
    val focus: String,
    val rangeLabel: String,
    val specialists: List<String>
)

data class TokenomicsSplit(
    val recipient: String,
    val percent: Int,
    val note: String
)

object IlluminatedConnectRepository {
    const val COPYRIGHT_LINE = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
    const val CONTEXT_ANCHOR = "Mount Edgecombe / uMhlanga / Blackburn / Durban, South Africa (Global 195+ Country Rollout)"
    const val FOUNDER_CAPEX_RULE = "Strict R0 / $0 upfront founder spend — edge-funded via customer activation deposits, OEM factory royalties, Oracle Cloud Always-Free ARM, Cloudflare Pages, and pay-as-you-earn 20% Protocol Treasury compute escrow."
    const val WORKFORCE_PERK = "All employees, remote BPO closers, certified light installers, and active mesh couriers (500MB+/mo) receive 100% FREE unlimited 24/7 local & international calling across 195+ countries (blueprint policy)."

    val bpoPods: List<IlluminatedPricingTier> = listOf(
        IlluminatedPricingTier("bpo_startup", "BPO_POD", "Startup Pod", "R8,499/mo", "$499/mo", "5 AI + Human Escalation", "Entry AI-first outbound/inbound pod with supervised escalation."),
        IlluminatedPricingTier("bpo_growth", "BPO_POD", "Growth Engine", "R24,999/mo", "$1,499/mo", "20 AI + 2 Humans + Solar 2.5G Kit", "Includes free Solar 2.5G Office Kit for reliable power & connectivity."),
        IlluminatedPricingTier("bpo_enterprise", "BPO_POD", "Enterprise Floor", "R79,999/mo", "$4,799/mo", "60 AI + 10 Humans + 10G Solar Array", "Full 6-squad specialist floor with 10G solar redundancy."),
        IlluminatedPricingTier("bpo_sovereign", "BPO_POD", "Sovereign Municipal Desk", "R149,999+/mo", "Custom", "Dedicated Municipal / Gov Desk", "High-governance civic support, billing queries, and SLA reporting.")
    )

    val solarLiFiTiers: List<IlluminatedPricingTier> = listOf(
        IlluminatedPricingTier("lifi_free", "SOLAR_LIFI", "Solar Mobile Free", "R0/mo", "$0/mo", "50 Mbps Swarm + 60 Free Local Mins", "R0.65/min international + offline 1080p Mobile TV (ad/swarm-supported)."),
        IlluminatedPricingTier("lifi_home_100", "SOLAR_LIFI", "Solar Home 100", "R349/mo", "~$20/mo", "100 Mbps • 400 Local Mins", "Residential solar Li-Fi & mesh home broadband tier."),
        IlluminatedPricingTier("lifi_home_500", "SOLAR_LIFI", "Solar Home 500", "R649/mo", "~$37/mo", "500 Mbps • 1,000 Local Mins", "Includes neighbor relay rewards eligibility."),
        IlluminatedPricingTier("lifi_home_2g", "SOLAR_LIFI", "Solar Home 2 Gig", "R1,199/mo", "~$69/mo", "2 Gbps • Unlimited Local Calls", "Includes NightCompute AI offset credits."),
        IlluminatedPricingTier("lifi_shop_250", "SOLAR_LIFI", "Solar Shop & Cafe 250", "R499/mo", "~$29/mo", "250 Mbps + 55% Ad Share", "Eligible for 1.25% AetherPay offline POS merchant tier."),
        IlluminatedPricingTier("lifi_bpo_2_5g", "SOLAR_LIFI", "Solar BPO & Office 2.5G", "R3,999/mo", "~$229/mo", "2.5 Gbps Symmetrical Business", "Designed for SMB offices, call rooms, and retail hubs."),
        IlluminatedPricingTier("lifi_ind_10g", "SOLAR_LIFI", "Solar Industrial & Mining 10G", "R22,999/mo", "~$1,315/mo", "10 Gbps Ruggedised", "High-availability link for industrial parks & logistics corridors."),
        IlluminatedPricingTier("lifi_gov_20g", "SOLAR_LIFI", "Solar Sovereign Micro-Grid 20G", "R119,999/mo", "~$6,860/mo", "20 Gbps Micro-Grid Backbone", "Community / municipal campus backbone blueprint."),
        IlluminatedPricingTier("lifi_orb_50g", "SOLAR_LIFI", "Orbital & Maritime Solar Relay 50G", "R249,999/mo", "~$14,290/mo", "50 Gbps Carrier Relay", "Long-range maritime, coastal & orbital relay concept.")
    )

    val osBundles: List<IlluminatedPricingTier> = listOf(
        IlluminatedPricingTier("bundle_retail", "OS_BUNDLE", "Retail Suite", "R699/mo", "~$40/mo", "Shops, Spazas & Cafes", "AetherPay Offline POS, PixelCinema venue signage & LumenAuth."),
        IlluminatedPricingTier("bundle_sales", "OS_BUNDLE", "Sales & Call-Center Suite", "R4,999/mo", "~$286/mo", "BPO & Inside Sales", "ShadowWhisper, BabelStream, GhostCall, BillShredder & OutageSniper."),
        IlluminatedPricingTier("bundle_sovereign", "OS_BUNDLE", "Sovereign Enterprise Suite", "R19,999/mo", "~$1,143/mo", "All 12 Engines", "Full Illuminated-OS suite with GridPulse ESG & NightCompute.")
    )

    val osEngines: List<IlluminatedOsEngine> = listOf(
        IlluminatedOsEngine("#01", "BillShredder AI", "Automated telecom, power & BPO invoice audit and savings detection.", "AI & Cost Ops"),
        IlluminatedOsEngine("#02", "AetherPay Offline POS", "1.50% offline merchant fee rail concept via Ultrasonic / BLE 6.0.", "Fintech"),
        IlluminatedOsEngine("#03", "GhostCall 800bps Neural Voice", "Ultra-low-bandwidth neural voice codec for resilient calling.", "Voice"),
        IlluminatedOsEngine("#04", "BabelStream", "100+ language live voice translation and cloning workflow.", "Voice & AI"),
        IlluminatedOsEngine("#05", "ChronoVault DTN", "Delay-tolerant store-and-forward voice/message caller.", "Resilience"),
        IlluminatedOsEngine("#06", "KineticPreFetch Mobility AI", "Predictive caching of content & routes ahead of handovers.", "Mobility"),
        IlluminatedOsEngine("#07", "PixelCinema", "12MB-to-1080p compressed offline Mobile TV delivery engine.", "Media"),
        IlluminatedOsEngine("#08", "LumenAuth", "Ceiling-light optical + ±10cm BLE 6.0 zero-trust MFA concept.", "Security"),
        IlluminatedOsEngine("#09", "GridPulse", "Blackout micro-insurance trigger & ESG carbon oracle concept.", "Energy & ESG"),
        IlluminatedOsEngine("#10", "OutageSniper", "Real-time carrier outage detection and failover routing assistant.", "NOC Ops"),
        IlluminatedOsEngine("#11", "ShadowWhisper", "Live AI deal coach for BPO closers and support agents.", "BPO"),
        IlluminatedOsEngine("#12", "NightCompute", "Overnight smartphone NPU/GPU distributed compute grid concept.", "Compute")
    )

    val squads: List<IlluminatedSquad> = listOf(
        IlluminatedSquad(
            squadNumber = 1,
            title = "Enterprise & Gov",
            focus = "RFPs, Municipal Desks, MSAs & Enterprise Deals",
            rangeLabel = "01–10",
            specialists = listOf("Thabo", "Victoria", "Marcus", "Amara", "Hendrik", "Priya", "Tariq", "Elena", "Mateo", "Chen")
        ),
        IlluminatedSquad(
            squadNumber = 2,
            title = "Venues & AetherPay",
            focus = "Spazas, Shops, Cafes & Offline POS Onboarding",
            rangeLabel = "11–20",
            specialists = listOf("Zanele", "Sipho", "Chloe", "Kwame", "Wanjiku", "Lerato", "Jaco", "Sofia", "Aarav", "Maya")
        ),
        IlluminatedSquad(
            squadNumber = 3,
            title = "Email, OEM & ESG",
            focus = "OEM Bulb Licensing, Outreach & Carbon Credits",
            rangeLabel = "21–30",
            specialists = listOf("Atlas", "Nova", "Kai", "Zara", "Liam", "Fatima", "Lucas", "Ananya", "David", "Nadia")
        ),
        IlluminatedSquad(
            squadNumber = 4,
            title = "Support, eSIM & Assistants",
            focus = "Customer Care, eSIM LPA & Self-Service Help",
            rangeLabel = "31–40",
            specialists = listOf("Aura", "Leo", "Naledi", "Echo", "Sam", "Riya", "Omar", "Tessa", "Kobe", "Iris")
        ),
        IlluminatedSquad(
            squadNumber = 5,
            title = "Social, PR & Hiring",
            focus = "Youth Recruitment, Community PR & Social Content",
            rangeLabel = "41–50",
            specialists = listOf("Blaze", "Jade", "Axel", "Bongani", "Carlos", "Sasha", "Mpho", "Freya", "Diego", "Vesper")
        ),
        IlluminatedSquad(
            squadNumber = 6,
            title = "24/7 Inbound Tech, Billing & Retention",
            focus = "Outages, Billing Reconciliation & Churn Prevention",
            rangeLabel = "51–60",
            specialists = listOf("Volt", "Pixel", "Pulse", "Wave", "Ledger", "Vault", "Grace", "Badge", "Titan", "Shield")
        )
    )

    val allSpecialists: List<String> = squads.flatMap { it.specialists }

    val tokenomicsSplits: List<TokenomicsSplit> = listOf(
        TokenomicsSplit("Venue Host", 55, "Retail shops, cafes & spazas hosting solar Li-Fi nodes."),
        TokenomicsSplit("Mesh Courier", 15, "Active mobile mesh couriers (500MB+/mo relay rule)."),
        TokenomicsSplit("Certified Local Installer", 10, "Lifetime trailing royalty for certified installs."),
        TokenomicsSplit("Protocol Treasury", 20, "Compute escrow, NOC ops & zero-capex reinvestment.")
    )

    val additionalTreasuryStreams: List<String> = listOf(
        "1.50% AetherPay offline POS merchant rail fee",
        "$2.00/bulb OEM factory chip licensing royalty",
        "Virtual DIDs (international & local numbering)",
        "NightCompute overnight GPU/NPU compute leasing",
        "AetherGreen ESG Carbon Credits"
    )
}
