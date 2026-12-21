package com.example.switchuniversal.data.repository

/**
 * Verified Global Public Corporate Partner Portals (POPIA / GDPR Compliant)
 * Zero scraped personal emails, zero fabricated phone numbers, zero fake buyer intent.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
enum class GlobalProspectStage(val label: String) {
    RESEARCHED_UNCONTACTED("Uncontacted"),
    PORTAL_APPLICATION_SUBMITTED("Portal Applied"),
    ENGAGED_OPTED_IN("Opted In"),
    PARTNER_VERIFIED("Verified");

    fun next(): GlobalProspectStage = when (this) {
        RESEARCHED_UNCONTACTED -> PORTAL_APPLICATION_SUBMITTED
        PORTAL_APPLICATION_SUBMITTED -> ENGAGED_OPTED_IN
        ENGAGED_OPTED_IN -> PARTNER_VERIFIED
        PARTNER_VERIFIED -> RESEARCHED_UNCONTACTED
    }
}

data class GlobalCorporateProspect(
    val id: String,
    val organization: String,
    val country: String,
    val region: String,
    val category: String,
    val officialWebsite: String,
    val partnerPortalNote: String,
    val revenueStreamFit: String,
    val stage: GlobalProspectStage = GlobalProspectStage.RESEARCHED_UNCONTACTED,
    val sourceType: String = "PUBLIC_CORPORATE_PORTAL"
)

object GlobalProspectRepository {
    val regions: List<String> = listOf(
        "All", "Africa", "Europe", "North America", "Latin America", "Middle East", "Asia-Pacific", "Global"
    )

    val initialProspects: List<GlobalCorporateProspect> = listOf(
        GlobalCorporateProspect("gp-liquid-za", "Liquid Intelligent Technologies", "South Africa / Pan-Africa", "Africa", "WHOLESALE_FIBRE_ISP", "https://za.liquid.tech/", "Wholesale fibre backbone, cloud & marketplace portal (portal.liquid.tech)", "QUAD_PLAY_SUBS, EDGE_CDN_COMPUTE"),
        GlobalCorporateProspect("gp-wiocc-af", "WIOCC (Carriers' Carrier)", "South Africa / Nigeria / Kenya", "Africa", "WHOLESALE_FIBRE_ISP", "https://www.wiocc.net/", "Open-access wholesale subsea & metro fibre (Equiano, 2Africa, EASSy)", "MESH_BANDWIDTH_ARB, VNO_WHITE_LABEL_LIC"),
        GlobalCorporateProspect("gp-openserve-za", "Openserve Wholesale", "South Africa", "Africa", "WHOLESALE_FIBRE_ISP", "https://www.openserve.co.za/", "Layer 2 wholesale fibre access & ISP partner portal", "QUAD_PLAY_SUBS"),
        GlobalCorporateProspect("gp-simcloud-za", "SIMcloud / Freepaid", "South Africa", "Africa", "STS_UTILITY_AGGREGATOR", "https://simcloud.co.za/", "Prepaid electricity STS vending & meter validation API", "STS_UTILITY_REBATE"),
        GlobalCorporateProspect("gp-stsa-za", "STS Association (STSA)", "South Africa / Global", "Africa", "STS_UTILITY_AGGREGATOR", "https://www.sts.org.za/", "IEC 62055 STS prepayment standard & KMC governance", "STS_UTILITY_REBATE"),
        GlobalCorporateProspect("gp-neos-uk", "Neos Networks", "United Kingdom", "Europe", "WHOLESALE_FIBRE_ISP", "https://neosnetworks.com/", "B2B-only wholesale connectivity, Ethernet, Dark Fibre & DIA", "ANYCAST_IP_DDOS, EDGE_CDN_COMPUTE"),
        GlobalCorporateProspect("gp-wbuk-uk", "Wholesale Broadband UK", "United Kingdom", "Europe", "WHOLESALE_FIBRE_ISP", "https://wholesalebroadband.uk/", "FTTP, SoGEA, leased lines & L2TP partner portal", "QUAD_PLAY_SUBS, VNO_WHITE_LABEL_LIC"),
        GlobalCorporateProspect("gp-fidelity-uk", "Fidelity Group", "United Kingdom", "Europe", "WHOLESALE_FIBRE_ISP", "https://fidelity-group.co.uk/", "White-label, dealer & referral partner programs (broadband, VoIP, IoT)", "GLOBAL_VOICE_DID, IOT_MULTI_IMSI_POOL"),
        GlobalCorporateProspect("gp-dt-de", "Deutsche Telekom (T Wholesale)", "Germany", "Europe", "TIER1_CARRIER", "https://wholesale.telekom.com/", "Global & domestic wholesale voice, roaming & SD-WAN", "GLOBAL_VOICE_DID, ANYCAST_IP_DDOS"),
        GlobalCorporateProspect("gp-eunetworks-eu", "euNetworks", "Germany / UK / Europe", "Europe", "WHOLESALE_FIBRE_ISP", "https://eunetworks.com/", "Data centre interconnect, dark fibre & wholesale Ethernet", "EDGE_CDN_COMPUTE, ANYCAST_IP_DDOS"),
        GlobalCorporateProspect("gp-lumen-us", "Lumen Technologies", "United States", "North America", "TIER1_CARRIER", "https://www.lumen.com/", "Lumen Partner & Channel Portal (DIA, IP transit, SD-WAN)", "ANYCAST_IP_DDOS, VNO_WHITE_LABEL_LIC"),
        GlobalCorporateProspect("gp-verizon-us", "Verizon Partner Solutions", "United States", "North America", "TIER1_CARRIER", "https://www.verizon.com/business/products/partner-solutions/", "Carrier wholesale solutions & Wholesale Resource Center", "GLOBAL_VOICE_DID, IOT_MULTI_IMSI_POOL"),
        GlobalCorporateProspect("gp-claro-br", "Claro Empresas / Embratel", "Brazil", "Latin America", "TIER1_CARRIER", "https://www.claro.com.br/empresas", "Corporate & wholesale connectivity partner portal", "VNO_WHITE_LABEL_LIC, QUAD_PLAY_SUBS"),
        GlobalCorporateProspect("gp-eand-ae", "e& Carrier & Wholesale", "United Arab Emirates", "Middle East", "TIER1_CARRIER", "https://www.eand.com/", "Middle East & Singapore international carrier hub", "GLOBAL_VOICE_DID, TRAVEL_ESIM_AFFILIATE"),
        GlobalCorporateProspect("gp-tata-in", "Tata Communications", "India / Singapore / Global", "Asia-Pacific", "TIER1_CARRIER", "https://www.tatacommunications.com/", "Global wholesale voice, IP transit & subsea connectivity", "ANYCAST_IP_DDOS, EDGE_CDN_COMPUTE"),
        GlobalCorporateProspect("gp-airtel-in", "Airtel Business", "India", "Asia-Pacific", "TIER1_CARRIER", "https://www.airtel.in/business", "Enterprise connectivity & submarine cable partnerships", "VNO_WHITE_LABEL_LIC, IOT_MULTI_IMSI_POOL"),
        GlobalCorporateProspect("gp-nbn-au", "NBN Co", "Australia", "Asia-Pacific", "WHOLESALE_FIBRE_ISP", "https://www.nbnco.com.au/rsps/become-an-nbn-provider", "Official Retail Service Provider (RSP) wholesale onboarding", "QUAD_PLAY_SUBS, VNO_WHITE_LABEL_LIC"),
        GlobalCorporateProspect("gp-1global", "1GLOBAL", "190+ Countries", "Global", "GLOBAL_ESIM_MVNO", "https://www.1global.com/", "Unified global eSIM, SIM & MVNO core network partnerships", "TRAVEL_ESIM_AFFILIATE, IOT_MULTI_IMSI_POOL")
    )
}
