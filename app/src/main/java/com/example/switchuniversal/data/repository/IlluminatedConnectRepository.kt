package com.example.switchuniversal.data.repository

/**
 * Illuminated-Connect FINAL BLUEPRINT — Data Models & Canonical Seed Repository
 * Integrated into Switch Universal Group ecosystem with strict CONCEPTUAL / BLUEPRINT / PROJECTION labeling.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

data class IlluminatedPricingTier(
    val id: String,
    val category: String, // "BPO_POD", "MESH_SAT_PTP", "COMMERCIAL_OMNI"
    val name: String,
    val zarPrice: String,
    val usdHint: String,
    val depositLabel: String = "",
    val monthlyZarApprox: Double = 0.0,
    val highlight: String,
    val details: String,
    val isConceptualRd: Boolean = false
)

data class IlluminatedCurrency(
    val code: String,
    val symbol: String,
    val zarToUnitRate: Double // Indicative ESTIMATE conversion factor from 1 ZAR
)

data class FinancialTrajectoryYear(
    val yearLabel: String,
    val grossLabel: String,
    val netLabel: String,
    val note: String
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
    const val BLUEPRINT_VERSION = "Final Blueprint"
    const val BRAND_POSITIONING = "Global AI-First BPO + Wholesale Call Centre Core + Omni-Medium Connectivity + Tesla-Resonant Wireless Power Hubs"
    const val CONTEXT_ANCHOR = "uMhlanga & Mount Edgecombe, KwaZulu-Natal, South Africa (Global 195+ Country Deployment)"
    const val FOUNDER_CAPEX_RULE = "Strict R0 / $0 founder out-of-pocket CapEx — edge-funded via upfront customer hardware kit deposits, Oracle Cloud Always-Free ARM, Cloudflare Pages, Google AI Studio Free Tier, and pay-as-you-earn operating profit."
    const val MONETIZATION_RULE = "ZERO R0/free subscription tiers — every user, household, shop, and business pays an upfront hardware kit deposit + recurring monthly subscription."
    const val CREDIBILITY_AND_COMPLIANCE = "Realistic speeds: 25–50 Mbps starter, 100 Mbps–1 Gbps indoor Wi-Fi 6 / Li-Fi / PLC, 10–20 km directional rooftop PtP bridges, 1–10 Gbps FSO/60 GHz links. Target/planned licensed SA VoIP/SIP interconnects (Euphoria/Switch Telecom), POPIA Section 69 opt-in compliance, and Paystack/Stripe payment rails."
    const val WORKFORCE_PERK = "Employees, Remote BPO Closers, Certified Technicians (1+ active site), and Mesh Couriers unlock zero-rated company VoIP/P2P calling. Technicians earn R250–R1,000 install bounties + 10% lifetime recurring revenue share; venue hosts keep 55% of local ad revenue (blueprint policy)."

    // Multi-currency indicative rates (STRICTLY ESTIMATE — not live FX feed)
    val supportedCurrencies: List<IlluminatedCurrency> = listOf(
        IlluminatedCurrency("ZAR", "R", 1.0),
        IlluminatedCurrency("USD", "$", 0.058),
        IlluminatedCurrency("GBP", "£", 0.046),
        IlluminatedCurrency("EUR", "€", 0.054),
        IlluminatedCurrency("AED", "AED ", 0.213),
        IlluminatedCurrency("AUD", "A$", 0.089),
        IlluminatedCurrency("NGN", "₦", 90.0),
        IlluminatedCurrency("INR", "₹", 4.9),
        IlluminatedCurrency("BRL", "R$", 0.31)
    )

    // 1. Global AI + Human BPO Pods (60s Cloud Activation)
    val bpoPods: List<IlluminatedPricingTier> = listOf(
        IlluminatedPricingTier(
            id = "bpo_os_saas",
            category = "BPO_POD",
            name = "IlluminatedOS 12-Engine SaaS",
            zarPrice = "R2,499/mo",
            usdHint = "$149/mo",
            monthlyZarApprox = 2499.0,
            highlight = "All 12 Engines • 60s Cloud Activation",
            details = "SaaS access to the full IlluminatedOS 12-engine suite for sales, BPO, voice, and telemetry teams."
        ),
        IlluminatedPricingTier(
            id = "bpo_startup",
            category = "BPO_POD",
            name = "Startup BPO Pod",
            zarPrice = "R8,499/mo",
            usdHint = "$499/mo",
            monthlyZarApprox = 8499.0,
            highlight = "24/7 AI WhatsApp/Voice/Email + SA Human Closer",
            details = "Includes 1,500 local mins and supervised SA human escalation for SMB outbound/inbound ops."
        ),
        IlluminatedPricingTier(
            id = "bpo_wholesale_40",
            category = "BPO_POD",
            name = "IC-Wholesale 40-Seat Call Centre Booster",
            zarPrice = "R12,999/mo",
            usdHint = "$799/mo",
            monthlyZarApprox = 12999.0,
            highlight = "25,000 Local Mins + Wholesale Intl SIP",
            details = "40-seat booster with wholesale international SIP routing and live AI deal coaching."
        ),
        IlluminatedPricingTier(
            id = "bpo_growth",
            category = "BPO_POD",
            name = "Growth BPO Engine",
            zarPrice = "R24,999/mo",
            usdHint = "$1,499/mo",
            monthlyZarApprox = 24999.0,
            highlight = "20 AI + 2 Dedicated SA Human Closers",
            details = "Includes 5,000 local mins + CRM/Xero sync for scaling regional sales and care desks."
        ),
        IlluminatedPricingTier(
            id = "bpo_enterprise",
            category = "BPO_POD",
            name = "Enterprise BPO Floor",
            zarPrice = "R79,999/mo",
            usdHint = "$4,799/mo",
            monthlyZarApprox = 79999.0,
            highlight = "Full 60-Bot Swarm + 8–10 Human Leads",
            details = "Includes 20,000 local mins + 1 Gbps solar office kit for multi-site enterprise operations."
        )
    )

    // 2. Paid Mesh, Satellite Datacast, Long-Range Bridges & Packet Radio (ZERO R0/free tiers)
    val paidMeshAndSatTiers: List<IlluminatedPricingTier> = listOf(
        IlluminatedPricingTier(
            id = "ic_mesh_connect",
            category = "MESH_SAT_PTP",
            name = "IC-MeshConnect",
            zarPrice = "R149/mo",
            usdHint = "$8.99/mo",
            depositLabel = "R450 ($26) pre-flashed kit",
            monthlyZarApprox = 149.0,
            highlight = "LibreMesh/Meshtastic + 200 Local Mins",
            details = "Paid starter mesh tier with offline Mobile TV; realistic 25–50 Mbps starter community speeds."
        ),
        IlluminatedPricingTier(
            id = "ic_packet_grid",
            category = "MESH_SAT_PTP",
            name = "IC-PacketGrid",
            zarPrice = "R199/mo",
            usdHint = "$11.99/mo",
            depositLabel = "R1,190 ($69) TNC gateway",
            monthlyZarApprox = 199.0,
            highlight = "868/915 MHz ISM & Winlink/APRS GPS/Email",
            details = "Low-power resilient packet radio gateway paired with 800bps GhostCall neural voice."
        ),
        IlluminatedPricingTier(
            id = "ic_satcast_hub",
            category = "MESH_SAT_PTP",
            name = "IC-SatCast Hub",
            zarPrice = "R249/mo",
            usdHint = "$14.99/mo",
            depositLabel = "R1,490 ($89) dish/SDR kit",
            monthlyZarApprox = 249.0,
            highlight = "L-Band Geostationary Broadcast + 500 Local Mins",
            details = "Offline news, Wiki, and school broadcast hub via geostationary L-Band SDR reception."
        ),
        IlluminatedPricingTier(
            id = "ic_skybridge_ptp",
            category = "MESH_SAT_PTP",
            name = "IC-SkyBridge PtP",
            zarPrice = "R399/mo",
            usdHint = "$23.99/mo",
            depositLabel = "R2,290 ($135) dual kit",
            monthlyZarApprox = 399.0,
            highlight = "10–20 km Rooftop PtP/Yagi Bridge + 1,000 Mins",
            details = "Directional rooftop point-to-point wireless bridge for rural, campus, and estate links."
        )
    )

    // 3. Commercial, Tesla-Resonant & Industrial Omni-Medium Tiers
    val commercialOmniTiers: List<IlluminatedPricingTier> = listOf(
        IlluminatedPricingTier(
            id = "ic_tesladesk_hub",
            category = "COMMERCIAL_OMNI",
            name = "IC-TeslaDesk Hub",
            zarPrice = "R699/mo",
            usdHint = "$45/mo",
            depositLabel = "R550 ($35) deposit",
            monthlyZarApprox = 699.0,
            highlight = "Solar Wi-Fi 6/Li-Fi + 2x Qi Resonant Pads",
            details = "Under-table Qi resonant wireless charging pads + Tesla AND-Gate security concept + 55% ad share + 1.25% AetherPay POS.",
            isConceptualRd = true
        ),
        IlluminatedPricingTier(
            id = "ic_zerowire_ris",
            category = "COMMERCIAL_OMNI",
            name = "IC-ZeroWire & RIS Retrofit",
            zarPrice = "R2,999/mo",
            usdHint = "$179/mo",
            depositLabel = "R1,850 ($115) deposit",
            monthlyZarApprox = 2999.0,
            highlight = "PLC 1 Gbps Wall LAN + RIS Smart-Glass",
            details = "Power Line Communication 1 Gbps wall LAN paired with RIS Programmable Smart-Glass concept + 3,000 local mins.",
            isConceptualRd = true
        ),
        IlluminatedPricingTier(
            id = "ic_quantum_enterprise",
            category = "COMMERCIAL_OMNI",
            name = "SubTerrain, Subsea & Quantum Enterprise",
            zarPrice = "R29,999–R89,999/mo",
            usdHint = "$1,750–$5,200/mo",
            depositLabel = "50% upfront hardware deposit",
            monthlyZarApprox = 29999.0,
            highlight = "Deep-Mine, Subsea, QKD & DTN R&D",
            details = "Magneto-Inductive/VLF deep-mine rock comms, Blue-Green subsea lasers/sonar, Troposcatter, Quantum QKD, Magnonic Spin-Waves, Semantic 6G & Interplanetary DTN.",
            isConceptualRd = true
        )
    )

    // Backwards-compatible aliases used by existing callers
    val solarLiFiTiers: List<IlluminatedPricingTier>
        get() = paidMeshAndSatTiers

    val osBundles: List<IlluminatedPricingTier>
        get() = commercialOmniTiers

    // 3-Year Financial Trajectory (STRICTLY PROJECTION — NOT ACTUAL REVENUE)
    val financialTrajectory: List<FinancialTrajectoryYear> = listOf(
        FinancialTrajectoryYear("Year 1", "R2.45M gross", "R1.47M net", "Edge-funded launch anchored in uMhlanga & Mount Edgecombe"),
        FinancialTrajectoryYear("Year 2", "R10.8M gross", "R6.91M net", "Regional KZN & national South African BPO/mesh scaling"),
        FinancialTrajectoryYear("Year 3", "R28.5M gross", "R19.1M net", "180 direct KZN jobs (PROJECTION — subject to market execution)")
    )

    val osEngines: List<IlluminatedOsEngine> = listOf(
        IlluminatedOsEngine("#01", "BillShredder AI", "Automated telecom, power & BPO invoice audit and savings detection.", "AI & Cost Ops"),
        IlluminatedOsEngine("#02", "AetherPay Offline POS", "1.25%–1.50% offline merchant fee rail concept via Ultrasonic / BLE 6.0.", "Fintech"),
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
        TokenomicsSplit("Venue Host", 55, "Venue hosts keep 55% of local ad revenue on TeslaDesk / Li-Fi sites."),
        TokenomicsSplit("Mesh Courier", 15, "Active mobile mesh couriers unlocking zero-rated company calling."),
        TokenomicsSplit("Certified Technician", 10, "R250–R1,000 install bounty + 10% lifetime recurring revenue share."),
        TokenomicsSplit("Protocol Treasury", 20, "Compute escrow, NOC ops & zero-capex reinvestment.")
    )

    val additionalTreasuryStreams: List<String> = listOf(
        "1.25%–1.50% AetherPay offline POS merchant rail fee",
        "$2.00/bulb OEM factory chip licensing royalty",
        "Virtual DIDs (international & local numbering)",
        "NightCompute overnight GPU/NPU compute leasing",
        "AetherGreen ESG Carbon Credits"
    )
}
