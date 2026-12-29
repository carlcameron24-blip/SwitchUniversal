package com.example.switchuniversal.data.ai

import com.example.switchuniversal.data.model.CrmPipelineStage
import com.example.switchuniversal.data.model.CustomerEnquiry
import java.security.MessageDigest

/**
 * SWITCH UNIVERSAL GROUP — STOREFRONT 07: GLOBAL 5-SECTOR CRM & 50-BOT COMMAND SUITE
 * Android parity with server/src/ai/global-50-bot-crm.ts.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */
object Global50BotCrmEngine {

    const val COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
    const val TAGLINE = "CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES."
    const val TOTAL_BOTS = 50

    val FIVE_OFFICIAL_OS = listOf(
        "Own Our Technology",
        "Own Our Customers' Experience",
        "Own Our Partnership Network",
        "Own Our Revenue Opportunities",
        "Own Our Independence"
    )

    val CANONICAL_OPT_OUT_WORDS = listOf(
        "stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp"
    )

    val CONTINENTS = listOf("AFRICA", "EUROPE", "NORTH_AMERICA", "SOUTH_AMERICA", "ASIA", "OCEANIA")
    val SECTORS = listOf("RESIDENTIAL", "COMMERCIAL", "INDUSTRIAL", "PRIVATE_ENTERPRISE", "GOVERNMENT_TENDER")

    val JURISDICTION_POLICIES: Map<String, String> = mapOf(
        "ZA" to "POPIA Sec 69",
        "GB" to "UK GDPR / PECR",
        "EU" to "EU GDPR + AI Act Art. 50",
        "US" to "TCPA / CCPA",
        "AE" to "UAE PDPL",
        "NG" to "NDPA",
        "IN" to "India DPDP Act",
        "AU" to "AU Privacy Act",
        "BR" to "Brazil LGPD",
        "GLOBAL" to "GLOBAL Baseline"
    )

    data class BotSpec(
        val botId: String,
        val codename: String,
        val continent: String,
        val sector: String,
        val jurisdictionCode: String,
        val scrapedPersonalData: Boolean = false,
        val autonomousDispatch: Boolean = false
    )

    val BOTS: List<BotSpec> = buildList {
        val quotas = listOf(
            Triple("AFRICA", 10, "ZA"),
            Triple("EUROPE", 9, "EU"),
            Triple("NORTH_AMERICA", 9, "US"),
            Triple("SOUTH_AMERICA", 7, "BR"),
            Triple("ASIA", 9, "IN"),
            Triple("OCEANIA", 6, "AU")
        )
        var seq = 1
        for ((cont, count, defJur) in quotas) {
            repeat(count) { i ->
                val sec = SECTORS[i % SECTORS.size]
                val num = seq.toString().padStart(2, '0')
                val prefix = if (cont == "NORTH_AMERICA") "NA" else if (cont == "SOUTH_AMERICA") "SA" else cont.take(2)
                val jur = when {
                    cont == "AFRICA" && i % 3 == 2 -> "NG"
                    cont == "EUROPE" && i % 3 == 0 -> "GB"
                    cont == "ASIA" && i % 3 == 0 -> "AE"
                    else -> defJur
                }
                add(BotSpec("BOT-$num", "SWU-$prefix-${sec.take(3)}-$num", cont, sec, jur))
                seq++
            }
        }
    }

    fun sha256Hex(raw: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(raw.trim().lowercase().toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun detectOptOutWord(message: String): String? {
        val norm = message.trim().lowercase()
        if (norm.isEmpty()) return null
        return CANONICAL_OPT_OUT_WORDS.firstOrNull { w ->
            norm == w || norm.startsWith("$w ") || norm.endsWith(" $w") || norm.contains(" $w ")
        }
    }

    data class GlobalPortalLead(
        val id: String,
        val organization: String,
        val country: String,
        val continent: String,
        val sector: String,
        val jurisdictionCode: String,
        val lawFramework: String,
        val portalUrl: String,
        val estimatedValueZar: Double,
        val assignedBotId: String,
        val contactHashSha256: String,
        val consentGiven: Boolean = false,
        val consentStatus: String = "PENDING_CONSENT"
    )

    // Exact parity with server/src/ai/global-50-bot-crm.ts CURATED_SEEDS (30 public HTTPS portals)
    private val curatedSeeds: List<Tuple7> = listOf(
        // AFRICA
        Tuple7("ETG / Phoenix MDU Body Corporate Portal", "South Africa", "AFRICA", "RESIDENTIAL", "ZA", "https://www.gov.za/", 18500.0),
        Tuple7("Vumatel Open-Access ISP Onboarding", "South Africa", "AFRICA", "COMMERCIAL", "ZA", "https://www.vumatel.co.za/", 45000.0),
        Tuple7("Transnet National Ports Vendor Portal", "South Africa", "AFRICA", "INDUSTRIAL", "ZA", "https://www.transnet.net/", 95000.0),
        Tuple7("BPESA GBS Enterprise Network", "South Africa", "AFRICA", "PRIVATE_ENTERPRISE", "ZA", "https://www.bpesa.org.za/", 79999.0),
        Tuple7("SA National Treasury eTenders Portal", "South Africa", "AFRICA", "GOVERNMENT_TENDER", "ZA", "https://www.etenders.gov.za/", 120000.0),
        Tuple7("NCC Nigeria Telecom Registry", "Nigeria", "AFRICA", "GOVERNMENT_TENDER", "NG", "https://www.ncc.gov.ng/", 85000.0),
        // EUROPE
        Tuple7("Ofcom Telecom Operator Directory", "United Kingdom", "EUROPE", "GOVERNMENT_TENDER", "GB", "https://www.ofcom.org.uk/", 90000.0),
        Tuple7("Openreach Wholesale Partner Portal", "United Kingdom", "EUROPE", "COMMERCIAL", "GB", "https://www.openreach.com/", 65000.0),
        Tuple7("TED (EU Tenders Electronic Daily)", "European Union", "EUROPE", "GOVERNMENT_TENDER", "EU", "https://ted.europa.eu/", 140000.0),
        Tuple7("Schneider Electric EcoXpert Hub", "France", "EUROPE", "INDUSTRIAL", "EU", "https://www.se.com/ww/en/work/support/ecoxpert/", 70000.0),
        Tuple7("DE-CIX Peering Partner Portal", "Germany", "EUROPE", "PRIVATE_ENTERPRISE", "EU", "https://www.de-cix.net/", 82000.0),
        Tuple7("Booking Affiliate Residential/Travel", "Netherlands", "EUROPE", "RESIDENTIAL", "EU", "https://www.booking.com/affiliate-program/v2/index.html", 29999.0),
        // NORTH_AMERICA
        Tuple7("SAM.gov US Federal Tender Portal", "United States", "NORTH_AMERICA", "GOVERNMENT_TENDER", "US", "https://sam.gov/", 150000.0),
        Tuple7("FCC Broadband Consumer & Partner Hub", "United States", "NORTH_AMERICA", "RESIDENTIAL", "US", "https://www.fcc.gov/", 35000.0),
        Tuple7("Cambium Networks Partner Program", "United States", "NORTH_AMERICA", "COMMERCIAL", "US", "https://www.cambiumnetworks.com/partners/", 54000.0),
        Tuple7("NVIDIA Enterprise Partner Network", "United States", "NORTH_AMERICA", "PRIVATE_ENTERPRISE", "US", "https://www.nvidia.com/en-us/about-nvidia/partners/", 88000.0),
        Tuple7("Shopify Plus Logistics & Industrial", "Canada", "NORTH_AMERICA", "INDUSTRIAL", "US", "https://www.shopify.com/partners", 48000.0),
        // SOUTH_AMERICA
        Tuple7("ANATEL Brazil Regulatory Portal", "Brazil", "SOUTH_AMERICA", "GOVERNMENT_TENDER", "BR", "https://www.gov.br/anatel/", 92000.0),
        Tuple7("IX.br Peering Participant Portal", "Brazil", "SOUTH_AMERICA", "PRIVATE_ENTERPRISE", "BR", "https://ix.br/", 61000.0),
        Tuple7("Mercado Pago Partner Hub", "Brazil", "SOUTH_AMERICA", "COMMERCIAL", "BR", "https://www.mercadopago.com.br/", 42000.0),
        Tuple7("PIT Chile Regional Carrier Hub", "Chile", "SOUTH_AMERICA", "INDUSTRIAL", "GLOBAL", "https://pit.cl/", 50000.0),
        Tuple7("SUBTEL Residential Inclusion Desk", "Chile", "SOUTH_AMERICA", "RESIDENTIAL", "GLOBAL", "https://www.subtel.gob.cl/", 24000.0),
        // ASIA
        Tuple7("GeM Government e-Marketplace (India)", "India", "ASIA", "GOVERNMENT_TENDER", "IN", "https://gem.gov.in/", 110000.0),
        Tuple7("TDRA UAE Telecom & Digital Portal", "United Arab Emirates", "ASIA", "GOVERNMENT_TENDER", "AE", "https://tdra.gov.ae/", 98000.0),
        Tuple7("Equinix Asia-Pacific Carrier Hub", "Singapore", "ASIA", "PRIVATE_ENTERPRISE", "GLOBAL", "https://www.equinix.com/", 86000.0),
        Tuple7("IMDA Smart Estate Residential Guide", "Singapore", "ASIA", "RESIDENTIAL", "GLOBAL", "https://www.imda.gov.sg/", 33000.0),
        Tuple7("NTT Global Enterprise Partner Desk", "Japan", "ASIA", "INDUSTRIAL", "GLOBAL", "https://services.global.ntt/", 78000.0),
        // OCEANIA
        Tuple7("AusTender Federal Procurement", "Australia", "OCEANIA", "GOVERNMENT_TENDER", "AU", "https://www.tenders.gov.au/", 105000.0),
        Tuple7("ACMA Spectrum & Compliance Portal", "Australia", "OCEANIA", "INDUSTRIAL", "AU", "https://www.acma.gov.au/", 64000.0),
        Tuple7("Cover Genius Commercial Partner Desk", "Australia", "OCEANIA", "COMMERCIAL", "AU", "https://covergenius.com/", 45000.0)
    )

    private data class Tuple7(
        val organization: String,
        val country: String,
        val continent: String,
        val sector: String,
        val jurisdictionCode: String,
        val portalUrl: String,
        val estimatedValueZar: Double
    )

    val curatedPortalLeads: List<GlobalPortalLead> by lazy {
        curatedSeeds.mapIndexed { idx, s ->
            val id = "crm7-${(idx + 1).toString().padStart(3, '0')}"
            val bot = BOTS.firstOrNull { it.continent == s.continent && it.sector == s.sector }
                ?: BOTS.firstOrNull { it.continent == s.continent }
                ?: BOTS.first()
            val law = JURISDICTION_POLICIES[s.jurisdictionCode] ?: JURISDICTION_POLICIES["GLOBAL"]!!
            GlobalPortalLead(
                id = id,
                organization = s.organization,
                country = s.country,
                continent = s.continent,
                sector = s.sector,
                jurisdictionCode = if (JURISDICTION_POLICIES.containsKey(s.jurisdictionCode)) s.jurisdictionCode else "GLOBAL",
                lawFramework = law,
                portalUrl = s.portalUrl,
                estimatedValueZar = s.estimatedValueZar,
                assignedBotId = bot.botId,
                contactHashSha256 = sha256Hex("$id|${s.portalUrl}|${s.organization}")
            )
        }
    }

    fun toCustomerEnquiry(lead: GlobalPortalLead): CustomerEnquiry = CustomerEnquiry(
        id = lead.id,
        customerName = lead.organization,
        email = "",
        phone = "",
        country = lead.country,
        postcode = "PORTAL",
        serviceCategory = "${lead.continent} • ${lead.sector.replace('_', ' ')}",
        currentProvider = "Public HTTPS Portal",
        budgetZar = lead.estimatedValueZar,
        requirements = "Storefront 07 (${lead.jurisdictionCode} • ${lead.lawFramework}). Human approval & consent required before outreach.",
        selectedOfferTitle = if (lead.sector == "GOVERNMENT_TENDER") "Government Tender / Institutional Connectivity" else "Global 5-Sector Enterprise Partnership",
        leadSource = "50-Bot CRM • ${lead.assignedBotId} (${lead.continent})",
        pipelineStage = CrmPipelineStage.NEW,
        consentGiven = false,
        consentTimestamp = "PENDING_CONSENT",
        notes = "Portal: ${lead.portalUrl} | SHA-256: ${lead.contactHashSha256} | ESTIMATE | ACTUAL R0.00",
        followUpDate = "Human Approval Required"
    )
}
