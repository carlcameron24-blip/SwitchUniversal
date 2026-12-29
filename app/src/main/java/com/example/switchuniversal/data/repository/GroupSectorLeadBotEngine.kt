package com.example.switchuniversal.data.repository

import com.example.switchuniversal.data.model.CrmPipelineStage
import com.example.switchuniversal.data.model.CustomerEnquiry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * All-Group Multi-Sector AI Lead Discovery Bot Engine (POPIA / GDPR Compliant)
 *
 * Extends the 42 curated telecom/wholesale portals in [LeadBotEngine] with sector-specific
 * public corporate HTTPS partner portals across ALL 9 operating entities of Switch Universal Group.
 *
 * Strict Governance Rules:
 * - Official public corporate HTTPS portals ONLY (zero scraped personal emails or phone numbers).
 * - Every CRM draft enters as NEW with `consentGiven = false` / `PENDING_CONSENT`.
 * - Every budget figure is strictly labeled `ESTIMATE`; live settled revenue remains `ACTUAL R0.00`.
 * - Human approval is mandatory prior to any outbound portal inquiry.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

enum class GroupSectorEntity(
    val code: String,
    val displayName: String,
    val shortLabel: String,
    val defaultSquadNumber: Int,
    val primaryOffer: String
) {
    ALL("ALL", "All 9 Group Sectors", "All 9", 1, "Switch Universal Group Multi-Entity Alliance"),
    SWITCH_CORE("SWITCH_CORE", "Switch Universal CORE", "CORE", 1, "True Fibre, SwitchWAN & Bulk MDU Partnership"),
    SWITCH_CARE_BPO("SWITCH_CARE_BPO", "SwitchCare Universal BPO", "BPO", 5, "24/7 Omnichannel AI + Human BPO Pod"),
    SWITCH_GPT_MATRIX("SWITCH_GPT_MATRIX", "SwitchGPT & Matrix GPT™", "AI Studio", 3, "Enterprise Multi-Model AI Studio & API"),
    SWITCH_LIST("SWITCH_LIST", "SwitchList Universal", "Market", 2, "Non-Custodial Safe-Escrow 2.0 Integration"),
    SWITCH_WEALTH("SWITCH_WEALTH", "SwitchWealth Universal", "Wealth", 2, "Compliance-Gated FSP & Payment Rail Referral"),
    SWITCH_VOYAGE_INSURE("SWITCH_VOYAGE_INSURE", "SwitchVoyage & Insure", "Voyage", 4, "195-Country eSIM & Authorised Broker Referral"),
    SWITCH_RESEARCH("SWITCH_RESEARCH", "Switch Research", "R&D", 6, "Optical, LiFi & Quantum Interop Collaboration"),
    AETHER_NET("AETHER_NET", "AETHER-NeT SUPER v8", "AETHER", 4, "Global VNO & Multi-Orbit Expedition Link"),
    ILLUMINATED_CONNECT("ILLUMINATED_CONNECT", "Illuminated-Connect OS v6.0", "IC v6.0", 6, "B2B Microgrid, Smart Building & 60 GHz Pilot")
}

data class SectorLeadDraft(
    val id: String,
    val sectorCode: String,
    val sectorName: String,
    val organization: String,
    val country: String,
    val region: String,
    val officialWebsite: String,
    val portalNote: String,
    val suggestedOffer: String,
    val estimatedBudgetZar: Double,
    val assignedBot: String,
    val assignedSquadNumber: Int,
    val outreachAngle: String,
    val consentStatus: String = "PENDING_CONSENT",
    val metricType: String = "ESTIMATE"
)

data class GroupSwarmBatchResult(
    val batchId: String,
    val copyright: String,
    val selectedSector: String,
    val region: String,
    val generatedAtLabel: String,
    val leads: List<SectorLeadDraft>,
    val skippedDuplicates: Int,
    val sectorBreakdown: Map<String, Int>
)

private data class SectorPortalSeed(
    val key: String,
    val sector: GroupSectorEntity,
    val organization: String,
    val country: String,
    val region: String,
    val officialWebsite: String,
    val portalNote: String,
    val suggestedOffer: String,
    val estimatedBudgetZar: Double
)

object GroupSectorLeadBotEngine {

    const val COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"

    // 36 real, curated public HTTPS corporate partner portals across all 9 operating entities.
    // Zero personal emails, zero fabricated phone numbers, zero unverified buyer intent.
    private val multiSectorPortals: List<SectorPortalSeed> = listOf(
        // 1. SWITCH_CORE (Fibre, MDU, ISP & Hardware)
        SectorPortalSeed("sc-vumatel", GroupSectorEntity.SWITCH_CORE, "Vumatel", "South Africa", "Africa", "https://www.vumatel.co.za/", "Open-access FTTH network & ISP partner onboarding portal", "Switch True Fibre 100M Promo Wholesale", 45000.0),
        SectorPortalSeed("sc-openserve", GroupSectorEntity.SWITCH_CORE, "Openserve", "South Africa", "Africa", "https://openserve.co.za/", "Wholesale fibre & carrier interconnect portal", "Dual-Bonded SwitchWAN & MDU Backhaul", 55000.0),
        SectorPortalSeed("sc-frogfoot", GroupSectorEntity.SWITCH_CORE, "Frogfoot Networks", "South Africa", "Africa", "https://www.frogfoot.com/", "Fibre network operator ISP onboarding directory", "Regional FTTH & SME Fibre Reseller", 38000.0),
        SectorPortalSeed("sc-ubiquiti", GroupSectorEntity.SWITCH_CORE, "Ubiquiti Distributors", "Global", "Global", "https://www.ui.com/distributors/", "Official enterprise Wi-Fi, switching & PtP hardware channels", "SwitchOS CPE & Bulk MDU Hardware Supply", 28000.0),

        // 2. SWITCH_CARE_BPO (24/7 CX, Contact Centres & Staffing)
        SectorPortalSeed("bpo-zendesk", GroupSectorEntity.SWITCH_CARE_BPO, "Zendesk Partner Program", "Global", "Global", "https://www.zendesk.com/partners/", "Enterprise customer support software & BPO partner portal", "24/7 AI + Human Support Pod Integration", 34999.0),
        SectorPortalSeed("bpo-freshworks", GroupSectorEntity.SWITCH_CARE_BPO, "Freshworks Partners", "Global", "Global", "https://www.freshworks.com/company/partners/", "Omnichannel CX & ITSM channel partner ecosystem", "SwitchCare SLA Escalation Pod (20 AI + 2 Humans)", 24999.0),
        SectorPortalSeed("bpo-intercom", GroupSectorEntity.SWITCH_CARE_BPO, "Intercom Partner Network", "United States / Global", "North America", "https://www.intercom.com/partners", "Customer service automation & solution partner directory", "Hybrid AI Triage + Live QA Desk", 29999.0),
        SectorPortalSeed("bpo-bpesa", GroupSectorEntity.SWITCH_CARE_BPO, "BPESA (Business Process Enabling SA)", "South Africa", "Africa", "https://www.bpesa.org.za/", "National GBS/BPO industry association & ecosystem hub", "KZN Sovereign AI-BPO Export Desk", 79999.0),

        // 3. SWITCH_GPT_MATRIX (AI Cloud, Developer & Model Platforms)
        SectorPortalSeed("ai-googlecloud", GroupSectorEntity.SWITCH_GPT_MATRIX, "Google Cloud Partner Network", "Global", "Global", "https://cloud.google.com/partners", "Enterprise AI, Vertex/Gemini & ISV partner onboarding", "Matrix GPT Enterprise AI Gateway Integration", 49999.0),
        SectorPortalSeed("ai-nvidia", GroupSectorEntity.SWITCH_GPT_MATRIX, "NVIDIA Partner Network", "United States / Global", "North America", "https://www.nvidia.com/en-us/about-nvidia/partners/", "AI compute, inference & ecosystem partner portal", "Accelerated Multi-Model Studio Blueprint", 65000.0),
        SectorPortalSeed("ai-huggingface", GroupSectorEntity.SWITCH_GPT_MATRIX, "Hugging Face Enterprise", "France / Global", "Europe", "https://huggingface.co/enterprise", "Open-weight AI model hosting & enterprise partnership hub", "Domain-Fine-Tuned Model Catalog Alliance", 35000.0),
        SectorPortalSeed("ai-cloudflare-ai", GroupSectorEntity.SWITCH_GPT_MATRIX, "Cloudflare AI & Developers", "Global", "Global", "https://developers.cloudflare.com/", "Edge Workers AI, zero-trust & global developer platform", "Low-Latency Edge AI Routing Blueprint", 29999.0),

        // 4. SWITCH_LIST (Marketplaces, Logistics & Verification)
        SectorPortalSeed("sl-shopify", GroupSectorEntity.SWITCH_LIST, "Shopify Partner Program", "Canada / Global", "North America", "https://www.shopify.com/partners", "Commerce, checkout & app ecosystem partner onboarding", "Safe-Escrow 2.0 Merchant Protection Plugin", 19999.0),
        SectorPortalSeed("sl-bobgroup", GroupSectorEntity.SWITCH_LIST, "Bob Group (South Africa)", "South Africa", "Africa", "https://www.bobgroup.co.za/", "E-commerce marketplace & logistics platform hub", "Local Delivery & Escrow Verification Pilot", 24999.0),
        SectorPortalSeed("sl-dhl", GroupSectorEntity.SWITCH_LIST, "DHL Partner & API Portal", "Germany / Global", "Europe", "https://developer.dhl.com/", "Global shipping tracking & courier API developer portal", "Proof-of-Delivery Escrow Release Hook", 32000.0),
        SectorPortalSeed("sl-twilio-video", GroupSectorEntity.SWITCH_LIST, "LiveKit Cloud", "United States / Global", "North America", "https://livekit.io/", "Open-source WebRTC real-time video/audio infrastructure", "Live WebRTC Buyer Inspection Rooms", 18000.0),

        // 5. SWITCH_WEALTH (Regulated Payment Rails & FSP Referral Partners)
        SectorPortalSeed("sw-paystack", GroupSectorEntity.SWITCH_WEALTH, "Paystack Partner Directory", "Nigeria / South Africa / Pan-Africa", "Africa", "https://paystack.com/", "Payment gateway & multi-currency collection portal", "ZAR/NGN Instant Settlement Referral Rail", 29999.0),
        SectorPortalSeed("sw-payfast", GroupSectorEntity.SWITCH_WEALTH, "Payfast by Network", "South Africa", "Africa", "https://payfast.io/", "South African payment processing & partner onboarding", "HTTP 402 Escrow Settlement Adapter", 24999.0),
        SectorPortalSeed("sw-ozow", GroupSectorEntity.SWITCH_WEALTH, "Ozow Instant EFT", "South Africa", "Africa", "https://ozow.com/", "Account-to-account Instant EFT payments platform", "Zero-Chargeback EFT Checkout Rail", 24999.0),
        SectorPortalSeed("sw-stripe", GroupSectorEntity.SWITCH_WEALTH, "Stripe Partner Ecosystem", "United States / Global", "Global", "https://stripe.com/partners", "Global multi-currency payment & platform partner portal", "45-Currency Checkout & Reconciliation API", 45000.0),

        // 6. SWITCH_VOYAGE_INSURE (Travel, eSIM Distribution & Insurance Brokers)
        SectorPortalSeed("sv-amadeus", GroupSectorEntity.SWITCH_VOYAGE_INSURE, "Amadeus for Developers", "Spain / Global", "Europe", "https://developers.amadeus.com/", "Global travel, flight & hospitality API partner portal", "SwitchVoyage Travel Discovery & eSIM Bundle", 39999.0),
        SectorPortalSeed("sv-booking", GroupSectorEntity.SWITCH_VOYAGE_INSURE, "Booking.com Affiliate Partner", "Netherlands / Global", "Europe", "https://www.booking.com/affiliate-program/v2/index.html", "Global accommodation affiliate & partner portal", "Traveller Connectivity + Stay Discovery Referral", 29999.0),
        SectorPortalSeed("sv-covergenius", GroupSectorEntity.SWITCH_VOYAGE_INSURE, "Cover Genius", "Australia / Global", "Asia-Pacific", "https://covergenius.com/", "Embedded travel & device protection partner platform", "Authorised Embedded Travel Insurance Referral", 45000.0),
        SectorPortalSeed("sv-kiwi", GroupSectorEntity.SWITCH_VOYAGE_INSURE, "Kiwi.com Tequila Partners", "Czech Republic / Global", "Europe", "https://tequila.kiwi.com/", "B2B travel itinerary API & partner distribution hub", "Cross-Border Flight + eSIM Pack Referral", 28000.0),

        // 7. SWITCH_RESEARCH (IXPs, Optical, Standards & Academia)
        SectorPortalSeed("sr-ieee", GroupSectorEntity.SWITCH_RESEARCH, "IEEE Standards Association", "United States / Global", "Global", "https://standards.ieee.org/", "Global standards body incl. IEEE 802.11bb LiFi specs", "LiFi 802.11bb Interoperability Tracking", 15000.0),
        SectorPortalSeed("sr-gsma", GroupSectorEntity.SWITCH_RESEARCH, "GSMA Industry Services", "United Kingdom / Global", "Europe", "https://www.gsma.com/", "Global mobile operator, SGP.22 eSIM & roaming standards", "GSMA SGP.22 LPA Compliance Alignment", 25000.0),
        SectorPortalSeed("sr-csir", GroupSectorEntity.SWITCH_RESEARCH, "CSIR (Council for Scientific & Industrial Research)", "South Africa", "Africa", "https://www.csir.co.za/", "South African national R&D & photonics/wireless research hub", "Photonics, Optical Wireless & Mesh R&D Brief", 35000.0),
        SectorPortalSeed("sr-sanren", GroupSectorEntity.SWITCH_RESEARCH, "SANReN (South African National Research Network)", "South Africa", "Africa", "https://www.sanren.ac.za/", "High-capacity national research & education backbone", "Academic Peering & Quantum Comms Blueprint", 40000.0),

        // 8. AETHER_NET (Multi-Orbit Satellite, Maritime, Aviation & VNO)
        SectorPortalSeed("ae-starlink", GroupSectorEntity.AETHER_NET, "Starlink Authorized Resellers", "United States / Global", "North America", "https://www.starlink.com/business", "LEO satellite business connectivity & enterprise portal", "Multi-Orbit Enterprise Failover Integration", 79999.0),
        SectorPortalSeed("ae-oneweb", GroupSectorEntity.AETHER_NET, "Eutelsat OneWeb Partners", "United Kingdom / Global", "Europe", "https://oneweb.net/partners", "Global LEO satellite enterprise & mobility partner portal", "Expedition & Maritime LEO Backhaul Blueprint", 85000.0),
        SectorPortalSeed("ae-ses", GroupSectorEntity.AETHER_NET, "SES Networks", "Luxembourg / Global", "Europe", "https://www.ses.com/", "Multi-orbit GEO/MEO satellite connectivity & carrier portal", "African/Global Multi-Orbit Trunking Alliance", 90000.0),
        SectorPortalSeed("ae-viasat", GroupSectorEntity.AETHER_NET, "Viasat Maritime & Aviation", "United States / Global", "North America", "https://www.viasat.com/", "Global aviation, maritime & remote enterprise satcom portal", "AETHER-NeT Aero/Maritime Roaming Pack", 75000.0),

        // 9. ILLUMINATED_CONNECT (Smart Buildings, Microgrids, EV & 60 GHz Wireless)
        SectorPortalSeed("ic-siklu", GroupSectorEntity.ILLUMINATED_CONNECT, "Ceragon / Siklu mmWave", "Global", "Middle East", "https://www.ceragon.com/", "60 GHz / E-band wireless backhaul & smart city partner portal", "60 GHz Rooftop & Smart Estate Relay Pilot", 45000.0),
        SectorPortalSeed("ic-schneider", GroupSectorEntity.ILLUMINATED_CONNECT, "Schneider Electric EcoXpert", "France / Global", "Europe", "https://www.se.com/ww/en/work/support/ecoxpert/", "Smart building, solar microgrid & energy partner ecosystem", "SIO-ENERGY-GRID Building Automation Pilot", 55000.0),
        SectorPortalSeed("ic-victron", GroupSectorEntity.ILLUMINATED_CONNECT, "Victron Energy Distributors", "Netherlands / Global", "Europe", "https://www.victronenergy.com/", "Off-grid solar, inverter & hybrid telecom power portal", "Solar-Backed Community Mesh & BPO Node Power", 34999.0),
        SectorPortalSeed("ic-cambium", GroupSectorEntity.ILLUMINATED_CONNECT, "Cambium Networks Partners", "United States / Global", "North America", "https://www.cambiumnetworks.com/partners/", "Fixed wireless broadband, cnWave 60 GHz & Wi-Fi partner hub", "Township Mesh & Industrial 10G Relay Pilot", 39999.0)
    )

    val totalSectorSeedCount: Int
        get() = multiSectorPortals.size

    val totalCombinedGroupPortals: Int
        get() = multiSectorPortals.size + LeadBotEngine.totalCatalogSize

    /**
     * Deploys AI specialist bots for a single entity sector or across ALL 9 Switch Universal Group
     * entities simultaneously (round-robin across sectors so every division receives fresh leads).
     */
    fun runGroupSwarmBots(
        sector: GroupSectorEntity = GroupSectorEntity.ALL,
        region: String = "All",
        maxLeads: Int = 18,
        existingOrganizationNames: Set<String> = emptySet(),
        existingWebsites: Set<String> = emptySet()
    ): GroupSwarmBatchResult {
        val normNames = existingOrganizationNames.map { it.trim().lowercase(Locale.US) }.toSet()
        val normUrls = existingWebsites.map { it.trim().lowercase(Locale.US).trimEnd('/') }.toSet()

        val sectorFiltered = multiSectorPortals.filter { seed ->
            (sector == GroupSectorEntity.ALL || seed.sector == sector) &&
                (region == "All" || seed.region.equals(region, ignoreCase = true))
        }

        // Round-robin interleave by sector when running ALL so one division never starves the others.
        val ordered = if (sector == GroupSectorEntity.ALL) {
            val grouped = sectorFiltered.groupBy { it.sector }.values.toList()
            val maxBucket = grouped.maxOfOrNull { it.size } ?: 0
            buildList {
                for (i in 0 until maxBucket) {
                    for (bucket in grouped) {
                        if (i < bucket.size) add(bucket[i])
                    }
                }
            }
        } else {
            sectorFiltered
        }

        var skipped = 0
        val fresh = mutableListOf<SectorPortalSeed>()
        for (seed in ordered) {
            val dupName = seed.organization.trim().lowercase(Locale.US) in normNames
            val dupUrl = seed.officialWebsite.trim().lowercase(Locale.US).trimEnd('/') in normUrls
            if (dupName || dupUrl) {
                skipped++
            } else {
                fresh.add(seed)
            }
        }

        val capped = fresh.take(maxLeads.coerceIn(1, 36))
        val drafts = capped.mapIndexed { idx, seed ->
            val squad = IlluminatedConnectRepository.squads.firstOrNull {
                it.squadNumber == seed.sector.defaultSquadNumber
            } ?: IlluminatedConnectRepository.squads.first()
            val botName = squad.specialists[idx % squad.specialists.size]

            SectorLeadDraft(
                id = "swarm-${seed.key}-${UUID.randomUUID().toString().take(6)}",
                sectorCode = seed.sector.code,
                sectorName = seed.sector.displayName,
                organization = seed.organization,
                country = seed.country,
                region = seed.region,
                officialWebsite = seed.officialWebsite,
                portalNote = seed.portalNote,
                suggestedOffer = seed.suggestedOffer,
                estimatedBudgetZar = seed.estimatedBudgetZar,
                assignedBot = botName,
                assignedSquadNumber = squad.squadNumber,
                outreachAngle = "Submit ${seed.suggestedOffer} brief via ${seed.organization}'s official public corporate portal (${seed.sector.displayName})."
            )
        }

        val breakdown = drafts.groupingBy { it.sectorCode }.eachCount()
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        return GroupSwarmBatchResult(
            batchId = "swarm-${UUID.randomUUID().toString().take(8)}",
            copyright = COPYRIGHT,
            selectedSector = sector.code,
            region = region,
            generatedAtLabel = stamp,
            leads = drafts,
            skippedDuplicates = skipped,
            sectorBreakdown = breakdown
        )
    }

    /**
     * Converts a sector bot draft into a compliant CRM [CustomerEnquiry]
     * strictly gated behind `consentGiven = false` / `PENDING_CONSENT`.
     */
    fun toCustomerEnquiry(draft: SectorLeadDraft): CustomerEnquiry {
        return CustomerEnquiry(
            customerName = draft.organization,
            email = "",
            phone = "",
            country = draft.country,
            postcode = "PORTAL",
            serviceCategory = draft.sectorName,
            currentProvider = "Public Corporate Portal",
            budgetZar = draft.estimatedBudgetZar,
            requirements = draft.outreachAngle,
            selectedOfferTitle = draft.suggestedOffer,
            leadSource = "Group Swarm Bot • ${draft.assignedBot} (${draft.sectorCode})",
            pipelineStage = CrmPipelineStage.NEW,
            consentGiven = false,
            consentTimestamp = "PENDING_CONSENT",
            notes = "Sector: ${draft.sectorName} | Portal: ${draft.officialWebsite} | ${draft.portalNote} | PUBLIC_CORPORATE_PORTAL • ESTIMATE",
            followUpDate = "Human Approval Required"
        )
    }

    fun toGlobalLeadDraft(draft: SectorLeadDraft): GlobalLeadDraft {
        val squad = IlluminatedConnectRepository.squads.firstOrNull {
            it.squadNumber == draft.assignedSquadNumber
        } ?: IlluminatedConnectRepository.squads.first()
        return GlobalLeadDraft(
            id = draft.id,
            organization = draft.organization,
            country = draft.country,
            region = draft.region,
            category = draft.sectorCode,
            officialWebsite = draft.officialWebsite,
            portalNote = draft.portalNote,
            revenueStreamFit = draft.sectorName,
            suggestedOffer = draft.suggestedOffer,
            estimatedBudgetZar = draft.estimatedBudgetZar,
            assignedBot = draft.assignedBot,
            assignedSquadNumber = squad.squadNumber,
            assignedSquadTitle = squad.title,
            outreachAngle = draft.outreachAngle
        )
    }

    /** Exports an n8n / webhook-ready JSON batch tagged with POPIA/GDPR compliance disclosures. */
    fun buildSwarmCampaignJson(batch: GroupSwarmBatchResult): String {
        fun esc(s: String): String = s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")

        val items = batch.leads.joinToString(",\n") { d ->
            val p = SovereignComplianceCatalog.resolvePolicyForRegion(d.region)
            """    {
      "id": "${esc(d.id)}",
      "sectorCode": "${esc(d.sectorCode)}",
      "sectorName": "${esc(d.sectorName)}",
      "organization": "${esc(d.organization)}",
      "country": "${esc(d.country)}",
      "region": "${esc(d.region)}",
      "officialWebsite": "${esc(d.officialWebsite)}",
      "assignedBot": "${esc(d.assignedBot)}",
      "assignedSquad": ${d.assignedSquadNumber},
      "suggestedOffer": "${esc(d.suggestedOffer)}",
      "estimatedBudgetZar": ${d.estimatedBudgetZar.toInt()},
      "metricType": "ESTIMATE",
      "consentStatus": "PENDING_CONSENT",
      "policyCode": "${esc(p.code)}",
      "privacyLaw": "${esc(p.privacyLaw)}",
      "sourceType": "PUBLIC_CORPORATE_PORTAL"
    }"""
        }

        return """{
  "schema": "switch-universal-group-swarm/v1",
  "attribution": "$COPYRIGHT",
  "batchId": "${esc(batch.batchId)}",
  "selectedSector": "${esc(batch.selectedSector)}",
  "region": "${esc(batch.region)}",
  "generatedAt": "${esc(batch.generatedAtLabel)}",
  "compliance": "POPIA_GDPR_PUBLIC_PORTALS_ONLY_PENDING_CONSENT",
  "leadCount": ${batch.leads.size},
  "skippedDuplicates": ${batch.skippedDuplicates},
  "leads": [
$items
  ]
}"""
    }
}
