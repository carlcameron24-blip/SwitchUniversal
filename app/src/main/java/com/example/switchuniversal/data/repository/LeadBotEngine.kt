package com.example.switchuniversal.data.repository

import com.example.switchuniversal.data.model.CrmPipelineStage
import com.example.switchuniversal.data.model.CustomerEnquiry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Worldwide AI Lead Discovery Bot Engine (POPIA / GDPR Compliant)
 *
 * Uses the 60 named AI specialists from [IlluminatedConnectRepository] to match and organize
 * verified public corporate partner portals across all 7 global regions.
 *
 * Strict Governance Rules:
 * - Public corporate HTTPS portals ONLY (zero scraped personal emails or fabricated phone numbers).
 * - Zero auto-spamming: every CRM lead created enters as NEW with `consentGiven = false` pending
 *   human review and affirmative B2B opt-in.
 * - All opportunity budgets are strictly labelled `ESTIMATE`.
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

data class GlobalLeadDraft(
    val id: String,
    val organization: String,
    val country: String,
    val region: String,
    val category: String,
    val officialWebsite: String,
    val portalNote: String,
    val revenueStreamFit: String,
    val suggestedOffer: String,
    val estimatedBudgetZar: Double,
    val assignedBot: String,
    val assignedSquadNumber: Int,
    val assignedSquadTitle: String,
    val outreachAngle: String,
    val complianceNote: String = "PUBLIC_CORPORATE_PORTAL • NO PERSONAL DATA SCRAPED • ESTIMATE"
)

data class BotLeadBatchResult(
    val batchId: String,
    val region: String,
    val squadNumber: Int,
    val squadTitle: String,
    val generatedAtLabel: String,
    val leads: List<GlobalLeadDraft>,
    val skippedDuplicates: Int
)

private data class SeedCorporatePortal(
    val key: String,
    val organization: String,
    val country: String,
    val region: String,
    val category: String,
    val officialWebsite: String,
    val portalNote: String,
    val revenueStreamFit: String,
    val suggestedOffer: String,
    val estimatedBudgetZar: Double,
    val preferredSquads: Set<Int>
)

object LeadBotEngine {

    val regions: List<String> = GlobalProspectRepository.regions

    // Curated directory of well-known public corporate websites worldwide.
    // Zero personal emails, zero fabricated phone numbers, zero unverified buyer intent.
    private val extraGlobalPortals: List<SeedCorporatePortal> = listOf(
        // Africa
        SeedCorporatePortal(
            key = "seed-seacom",
            organization = "SEACOM",
            country = "South Africa / Kenya / Pan-Africa",
            region = "Africa",
            category = "WHOLESALE_FIBRE_ISP",
            officialWebsite = "https://seacom.com/",
            portalNote = "Subsea cable, IP transit & enterprise connectivity partner portal",
            revenueStreamFit = "ANYCAST_IP_DDOS, MESH_BANDWIDTH_ARB",
            suggestedOffer = "AETHER-NeT Wholesale Peering & Transit",
            estimatedBudgetZar = 45000.0,
            preferredSquads = setOf(1, 3, 6)
        ),
        SeedCorporatePortal(
            key = "seed-darkfibre-za",
            organization = "Dark Fibre Africa (DFA)",
            country = "South Africa",
            region = "Africa",
            category = "WHOLESALE_FIBRE_ISP",
            officialWebsite = "https://www.dfafrica.co.za/",
            portalNote = "Open-access metro fibre infrastructure & ISP partner onboarding",
            revenueStreamFit = "QUAD_PLAY_SUBS, VNO_WHITE_LABEL_LIC",
            suggestedOffer = "Solar BPO & Office 2.5G Backhaul",
            estimatedBudgetZar = 35000.0,
            preferredSquads = setOf(1, 6)
        ),
        SeedCorporatePortal(
            key = "seed-mtn-wholesale",
            organization = "MTN GlobalConnect / Bayobab",
            country = "South Africa / Pan-Africa",
            region = "Africa",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.bayobab.africa/",
            portalNote = "Pan-African fibre, wholesale voice & roaming interconnect hub",
            revenueStreamFit = "GLOBAL_VOICE_DID, IOT_MULTI_IMSI_POOL",
            suggestedOffer = "SwitchVoyage eSIM & Carrier Voice Alliance",
            estimatedBudgetZar = 79999.0,
            preferredSquads = setOf(1, 4, 6)
        ),
        SeedCorporatePortal(
            key = "seed-mainone-ng",
            organization = "MainOne (Equinix Company)",
            country = "Nigeria / West Africa",
            region = "Africa",
            category = "EDGE_DATACENTRE",
            officialWebsite = "https://www.mainone.net/",
            portalNote = "West African subsea fibre, IXP & Tier III data centre partnerships",
            revenueStreamFit = "EDGE_CDN_COMPUTE, ANYCAST_IP_DDOS",
            suggestedOffer = "SwitchGPT Edge Node & PoP Colocation",
            estimatedBudgetZar = 55000.0,
            preferredSquads = setOf(1, 3, 6)
        ),
        SeedCorporatePortal(
            key = "seed-safaricom-biz",
            organization = "Safaricom Business",
            country = "Kenya / East Africa",
            region = "Africa",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.safaricom.co.ke/business",
            portalNote = "East African enterprise connectivity, IoT & merchant ecosystem",
            revenueStreamFit = "IOT_MULTI_IMSI_POOL, AETHERPAY_POS",
            suggestedOffer = "AetherPay Offline POS & Retail Suite",
            estimatedBudgetZar = 24999.0,
            preferredSquads = setOf(2, 4, 5)
        ),
        // Europe
        SeedCorporatePortal(
            key = "seed-orange-wholesale",
            organization = "Orange Wholesale International",
            country = "France / Global",
            region = "Europe",
            category = "TIER1_CARRIER",
            officialWebsite = "https://wholesale.orange.com/",
            portalNote = "Global roaming, IP transit, subsea capacity & voice carrier hub",
            revenueStreamFit = "TRAVEL_ESIM_AFFILIATE, GLOBAL_VOICE_DID",
            suggestedOffer = "SwitchVoyage 195-Country eSIM Interconnect",
            estimatedBudgetZar = 85000.0,
            preferredSquads = setOf(1, 4)
        ),
        SeedCorporatePortal(
            key = "seed-colt-eu",
            organization = "Colt Technology Services",
            country = "United Kingdom / Europe",
            region = "Europe",
            category = "WHOLESALE_FIBRE_ISP",
            officialWebsite = "https://www.colt.net/",
            portalNote = "On-demand optical fibre, NaaS & partner wholesale program",
            revenueStreamFit = "EDGE_CDN_COMPUTE, ANYCAST_IP_DDOS",
            suggestedOffer = "Sovereign Enterprise Suite (All 12 Engines)",
            estimatedBudgetZar = 79999.0,
            preferredSquads = setOf(1, 3, 6)
        ),
        SeedCorporatePortal(
            key = "seed-bt-wholesale",
            organization = "BT Wholesale",
            country = "United Kingdom",
            region = "Europe",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.btwholesale.com/",
            portalNote = "UK channel partner broadband, Ethernet & hosted voice wholesale",
            revenueStreamFit = "QUAD_PLAY_SUBS, GLOBAL_VOICE_DID",
            suggestedOffer = "Growth Engine BPO Pod (20 AI + 2 Humans)",
            estimatedBudgetZar = 24999.0,
            preferredSquads = setOf(1, 4, 5)
        ),
        SeedCorporatePortal(
            key = "seed-telefonica-global",
            organization = "Telefónica Global Solutions",
            country = "Spain / Europe / LatAm",
            region = "Europe",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.globalsolutions.telefonica.com/",
            portalNote = "International wholesale voice, satellite, IoT & roaming alliances",
            revenueStreamFit = "IOT_MULTI_IMSI_POOL, TRAVEL_ESIM_AFFILIATE",
            suggestedOffer = "Orbital & Carrier Roaming Blueprint",
            estimatedBudgetZar = 95000.0,
            preferredSquads = setOf(1, 4, 6)
        ),
        // North America
        SeedCorporatePortal(
            key = "seed-zayo-us",
            organization = "Zayo Group",
            country = "United States / Canada",
            region = "North America",
            category = "WHOLESALE_FIBRE_ISP",
            officialWebsite = "https://www.zayo.com/",
            portalNote = "Long-haul dark fibre, wavelengths & channel partner program",
            revenueStreamFit = "MESH_BANDWIDTH_ARB, EDGE_CDN_COMPUTE",
            suggestedOffer = "Enterprise Floor BPO (60 AI + 10 Humans)",
            estimatedBudgetZar = 79999.0,
            preferredSquads = setOf(1, 6)
        ),
        SeedCorporatePortal(
            key = "seed-equinix-us",
            organization = "Equinix Partner Program",
            country = "United States / Global",
            region = "North America",
            category = "EDGE_DATACENTRE",
            officialWebsite = "https://www.equinix.com/partners",
            portalNote = "Global interconnection fabric & data centre reseller ecosystem",
            revenueStreamFit = "EDGE_CDN_COMPUTE, ANYCAST_IP_DDOS",
            suggestedOffer = "SwitchGPT Sovereign Edge Interconnect",
            estimatedBudgetZar = 110000.0,
            preferredSquads = setOf(1, 3, 6)
        ),
        SeedCorporatePortal(
            key = "seed-twilio-us",
            organization = "Twilio Partner Showcase",
            country = "United States / Global",
            region = "North America",
            category = "CLOUD_VOICE_CPaaS",
            officialWebsite = "https://www.twilio.com/en-us/partners",
            portalNote = "Programmable voice, SMS & omnichannel customer engagement partners",
            revenueStreamFit = "GLOBAL_VOICE_DID, BPO_AUTOMATION",
            suggestedOffer = "Sales & Call-Center OS Suite",
            estimatedBudgetZar = 24999.0,
            preferredSquads = setOf(3, 4, 5)
        ),
        // Latin America
        SeedCorporatePortal(
            key = "seed-cirion-latam",
            organization = "Cirion Technologies",
            country = "Brazil / Argentina / LatAm",
            region = "Latin America",
            category = "WHOLESALE_FIBRE_ISP",
            officialWebsite = "https://www.ciriontechnologies.com/",
            portalNote = "Pan-Latin America fibre, subsea & carrier-neutral data centres",
            revenueStreamFit = "EDGE_CDN_COMPUTE, VNO_WHITE_LABEL_LIC",
            suggestedOffer = "Solar Industrial & Edge Node 10G",
            estimatedBudgetZar = 42000.0,
            preferredSquads = setOf(1, 3, 6)
        ),
        SeedCorporatePortal(
            key = "seed-millicom-latam",
            organization = "Tigo Business (Millicom)",
            country = "Colombia / Central America",
            region = "Latin America",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.tigobusiness.com/",
            portalNote = "SMB & enterprise connectivity, cloud & fintech merchant channels",
            revenueStreamFit = "AETHERPAY_POS, QUAD_PLAY_SUBS",
            suggestedOffer = "Retail Suite + Growth Engine BPO Pod",
            estimatedBudgetZar = 24999.0,
            preferredSquads = setOf(2, 4, 5)
        ),
        // Middle East
        SeedCorporatePortal(
            key = "seed-stc-wholesale",
            organization = "center3 / stc Carrier & Wholesale",
            country = "Saudi Arabia / Middle East",
            region = "Middle East",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.center3.com/",
            portalNote = "Regional subsea cables, IXPs & carrier-neutral data centres",
            revenueStreamFit = "ANYCAST_IP_DDOS, EDGE_CDN_COMPUTE",
            suggestedOffer = "Sovereign Municipal & Carrier Desk",
            estimatedBudgetZar = 120000.0,
            preferredSquads = setOf(1, 3, 6)
        ),
        SeedCorporatePortal(
            key = "seed-ooredoo-qa",
            organization = "Ooredoo Wholesale",
            country = "Qatar / MENA",
            region = "Middle East",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.ooredoo.com/en/wholesale/",
            portalNote = "International voice, roaming hubs & subsea cable capacity",
            revenueStreamFit = "GLOBAL_VOICE_DID, TRAVEL_ESIM_AFFILIATE",
            suggestedOffer = "SwitchVoyage MENA Roaming Alliance",
            estimatedBudgetZar = 65000.0,
            preferredSquads = setOf(1, 4)
        ),
        // Asia-Pacific
        SeedCorporatePortal(
            key = "seed-singtel-sg",
            organization = "Singtel Carrier & Wholesale",
            country = "Singapore / APAC",
            region = "Asia-Pacific",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.singtel.com/business",
            portalNote = "APAC subsea hub, SD-WAN & enterprise partner ecosystem",
            revenueStreamFit = "EDGE_CDN_COMPUTE, TRAVEL_ESIM_AFFILIATE",
            suggestedOffer = "SwitchGPT APAC Multi-Model Gateway",
            estimatedBudgetZar = 79999.0,
            preferredSquads = setOf(1, 3, 4)
        ),
        SeedCorporatePortal(
            key = "seed-telstra-au",
            organization = "Telstra Wholesale / International",
            country = "Australia / APAC",
            region = "Asia-Pacific",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.telstrawholesale.com.au/",
            portalNote = "Wholesale broadband, subsea capacity & managed partner services",
            revenueStreamFit = "VNO_WHITE_LABEL_LIC, QUAD_PLAY_SUBS",
            suggestedOffer = "VNO White-Label & BPO Desk",
            estimatedBudgetZar = 60000.0,
            preferredSquads = setOf(1, 5, 6)
        ),
        SeedCorporatePortal(
            key = "seed-pccw-hk",
            organization = "PCCW Global (Console Connect)",
            country = "Hong Kong / Global",
            region = "Asia-Pacific",
            category = "TIER1_CARRIER",
            officialWebsite = "https://www.pccwglobal.com/",
            portalNote = "Global NaaS interconnection, voice & IoT carrier marketplace",
            revenueStreamFit = "IOT_MULTI_IMSI_POOL, MESH_BANDWIDTH_ARB",
            suggestedOffer = "AETHER-NeT Automated Peering",
            estimatedBudgetZar = 58000.0,
            preferredSquads = setOf(1, 3, 6)
        ),
        // Global
        SeedCorporatePortal(
            key = "seed-cloudflare-gl",
            organization = "Cloudflare Partner Network",
            country = "Global (330+ Cities)",
            region = "Global",
            category = "EDGE_SECURITY",
            officialWebsite = "https://www.cloudflare.com/partners/",
            portalNote = "Channel, MSP & Zero-Trust edge security partner onboarding",
            revenueStreamFit = "ANYCAST_IP_DDOS, EDGE_CDN_COMPUTE",
            suggestedOffer = "LumenAuth & Edge Security Integration",
            estimatedBudgetZar = 19999.0,
            preferredSquads = setOf(3, 5, 6)
        ),
        SeedCorporatePortal(
            key = "seed-airalo-gl",
            organization = "Airalo Partner Platform",
            country = "Global (200+ Destinations)",
            region = "Global",
            category = "GLOBAL_ESIM_MVNO",
            officialWebsite = "https://partners.airalo.com/",
            portalNote = "Official travel eSIM API & B2B distribution partner portal",
            revenueStreamFit = "TRAVEL_ESIM_AFFILIATE",
            suggestedOffer = "SwitchVoyage Global eSIM Distribution",
            estimatedBudgetZar = 24999.0,
            preferredSquads = setOf(2, 4, 5)
        ),
        SeedCorporatePortal(
            key = "seed-bics-gl",
            organization = "BICS (Proximus Global)",
            country = "Belgium / Global",
            region = "Global",
            category = "GLOBAL_ESIM_MVNO",
            officialWebsite = "https://www.bics.com/",
            portalNote = "Global roaming, IoT multi-IMSI & wholesale voice interconnect",
            revenueStreamFit = "IOT_MULTI_IMSI_POOL, GLOBAL_VOICE_DID",
            suggestedOffer = "Global Roaming & GhostCall Voice Alliance",
            estimatedBudgetZar = 70000.0,
            preferredSquads = setOf(1, 4, 6)
        ),
        SeedCorporatePortal(
            key = "seed-teraco-za",
            organization = "Teraco Data Environments (Digital Realty)",
            country = "South Africa",
            region = "Africa",
            category = "EDGE_DATACENTRE",
            officialWebsite = "https://www.teraco.co.za/",
            portalNote = "Vendor-neutral colocation, NAPAfrica IX peering & enterprise cloud interconnect",
            revenueStreamFit = "EDGE_CDN_COMPUTE, ANYCAST_IP_DDOS",
            suggestedOffer = "af-south-1 Sovereign Edge & NAPAfrica Peering",
            estimatedBudgetZar = 85000.0,
            preferredSquads = setOf(1, 3, 6)
        ),
        SeedCorporatePortal(
            key = "seed-decix-de",
            organization = "DE-CIX Internet Exchange",
            country = "Germany / Global",
            region = "Europe",
            category = "EDGE_DATACENTRE",
            officialWebsite = "https://www.de-cix.net/",
            portalNote = "Carrier-neutral IXP interconnection & DirectCLOUD partner ecosystem",
            revenueStreamFit = "ANYCAST_IP_DDOS, MESH_BANDWIDTH_ARB",
            suggestedOffer = "AETHER-NeT European IXP & Low-Latency Transit",
            estimatedBudgetZar = 75000.0,
            preferredSquads = setOf(1, 3, 6)
        )
    )

    private fun allSeeds(): List<SeedCorporatePortal> {
        val baseSeeds = GlobalProspectRepository.initialProspects.map { p ->
            val estBudget = when (p.category) {
                "TIER1_CARRIER" -> 79999.0
                "GLOBAL_ESIM_MVNO" -> 39999.0
                "STS_UTILITY_AGGREGATOR" -> 24999.0
                else -> 34999.0
            }
            val offer = when (p.category) {
                "TIER1_CARRIER" -> "Enterprise Floor BPO & Carrier Interconnect"
                "GLOBAL_ESIM_MVNO" -> "SwitchVoyage 195-Country eSIM Alliance"
                "STS_UTILITY_AGGREGATOR" -> "Retail Suite & Prepaid Utility Rail"
                else -> "AETHER-NeT Wholesale Partner Onboarding"
            }
            val preferred = when (p.category) {
                "TIER1_CARRIER" -> setOf(1, 4, 6)
                "GLOBAL_ESIM_MVNO" -> setOf(2, 4, 5)
                "STS_UTILITY_AGGREGATOR" -> setOf(2, 3)
                else -> setOf(1, 3, 6)
            }
            SeedCorporatePortal(
                key = p.id,
                organization = p.organization,
                country = p.country,
                region = p.region,
                category = p.category,
                officialWebsite = p.officialWebsite,
                portalNote = p.partnerPortalNote,
                revenueStreamFit = p.revenueStreamFit,
                suggestedOffer = offer,
                estimatedBudgetZar = estBudget,
                preferredSquads = preferred
            )
        }
        return baseSeeds + extraGlobalPortals
    }

    /** Total curated global corporate portals available to the Lead Bot Engine. */
    val totalCatalogSize: Int
        get() = allSeeds().size

    /**
     * Runs a deterministic, zero-cost Lead Discovery Bot sweep across verified public corporate
     * partner portals, assigning real named AI specialists from [IlluminatedConnectRepository].
     * Deduplicates against existing CRM enquiry names and existing portal URLs.
     */
    fun runLeadDiscoveryBot(
        region: String = "All",
        squadNumber: Int = 1,
        maxLeads: Int = 8,
        existingOrganizationNames: Set<String> = emptySet(),
        existingWebsites: Set<String> = emptySet()
    ): BotLeadBatchResult {
        val squad = IlluminatedConnectRepository.squads.firstOrNull { it.squadNumber == squadNumber }
            ?: IlluminatedConnectRepository.squads.first()

        val normalizedNames = existingOrganizationNames.map { it.trim().lowercase(Locale.US) }.toSet()
        val normalizedUrls = existingWebsites.map { it.trim().lowercase(Locale.US).trimEnd('/') }.toSet()

        val regionCandidates = allSeeds().filter { seed ->
            region == "All" || seed.region.equals(region, ignoreCase = true)
        }

        // Prioritize portals that fit the selected squad, while still filling worldwide batches cleanly.
        val prioritized = regionCandidates.sortedWith(
            compareByDescending<SeedCorporatePortal> { it.preferredSquads.contains(squad.squadNumber) }
                .thenBy { it.region }
                .thenBy { it.organization }
        )

        var skippedDuplicates = 0
        val freshSeeds = mutableListOf<SeedCorporatePortal>()
        for (seed in prioritized) {
            val isDupName = seed.organization.trim().lowercase(Locale.US) in normalizedNames
            val isDupUrl = seed.officialWebsite.trim().lowercase(Locale.US).trimEnd('/') in normalizedUrls
            if (isDupName || isDupUrl) {
                skippedDuplicates++
            } else {
                freshSeeds.add(seed)
            }
        }

        val chosen = freshSeeds.take(maxLeads.coerceIn(1, 50))
        val specialists = squad.specialists
        val leads = chosen.mapIndexed { idx, seed ->
            val botName = specialists[idx % specialists.size]
            val angle = buildOutreachAngle(seed, squad)
            GlobalLeadDraft(
                id = "bot-${seed.key}-${UUID.randomUUID().toString().take(6)}",
                organization = seed.organization,
                country = seed.country,
                region = seed.region,
                category = seed.category,
                officialWebsite = seed.officialWebsite,
                portalNote = seed.portalNote,
                revenueStreamFit = seed.revenueStreamFit,
                suggestedOffer = seed.suggestedOffer,
                estimatedBudgetZar = seed.estimatedBudgetZar,
                assignedBot = botName,
                assignedSquadNumber = squad.squadNumber,
                assignedSquadTitle = squad.title,
                outreachAngle = angle
            )
        }

        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        return BotLeadBatchResult(
            batchId = "batch-${UUID.randomUUID().toString().take(8)}",
            region = region,
            squadNumber = squad.squadNumber,
            squadTitle = squad.title,
            generatedAtLabel = stamp,
            leads = leads,
            skippedDuplicates = skippedDuplicates
        )
    }

    private fun buildOutreachAngle(seed: SeedCorporatePortal, squad: IlluminatedSquad): String {
        return when (squad.squadNumber) {
            1 -> "Propose ${seed.suggestedOffer} via ${seed.organization}'s official enterprise/wholesale portal."
            2 -> "Explore retail/POS & merchant distribution alignment for ${seed.suggestedOffer} (${seed.country})."
            3 -> "Submit OEM, cloud/ESG or wholesale alliance brief covering ${seed.revenueStreamFit}."
            4 -> "Request carrier eSIM, voice interconnect & support desk API onboarding via official portal."
            5 -> "Pitch co-branded regional launch & local partner onboarding campaign in ${seed.region}."
            else -> "Initiate technical peering, edge node, and security architecture review (${seed.revenueStreamFit})."
        }
    }

    /**
     * Converts a bot-discovered corporate portal draft into a CRM [CustomerEnquiry] with
     * `consentGiven = false` and zero fabricated personal email/phone fields.
     */
    fun toCustomerEnquiry(draft: GlobalLeadDraft): CustomerEnquiry {
        return CustomerEnquiry(
            customerName = draft.organization,
            email = "",
            phone = "",
            country = draft.country,
            postcode = "PORTAL",
            serviceCategory = draft.category.replace('_', ' '),
            currentProvider = "Public Corporate Portal",
            budgetZar = draft.estimatedBudgetZar,
            requirements = draft.outreachAngle,
            selectedOfferTitle = draft.suggestedOffer,
            leadSource = "AI Bot • ${draft.assignedBot} (Sq${draft.assignedSquadNumber})",
            pipelineStage = CrmPipelineStage.NEW,
            consentGiven = false,
            consentTimestamp = "PENDING_CONSENT",
            notes = "Official Portal: ${draft.officialWebsite} | ${draft.portalNote} | ${draft.complianceNote}",
            followUpDate = "Human Approval Required"
        )
    }

    /**
     * Converts a bot-discovered draft into a [GlobalCorporateProspect] for AetherNetSuperScreen.
     */
    fun toGlobalCorporateProspect(draft: GlobalLeadDraft): GlobalCorporateProspect {
        return GlobalCorporateProspect(
            id = draft.id,
            organization = draft.organization,
            country = draft.country,
            region = draft.region,
            category = draft.category,
            officialWebsite = draft.officialWebsite,
            partnerPortalNote = "${draft.portalNote} (Assigned: ${draft.assignedBot}, Squad ${draft.assignedSquadNumber})",
            revenueStreamFit = draft.revenueStreamFit,
            stage = GlobalProspectStage.RESEARCHED_UNCONTACTED,
            sourceType = "AI_BOT_PUBLIC_PORTAL"
        )
    }

    /**
     * Builds a real prompt for [com.example.switchuniversal.data.ai.GeminiAiService.streamChat]
     * to generate a tailored, POPIA/GDPR-compliant B2B outreach strategy brief.
     */
    fun buildGeminiOutreachPrompt(region: String, squadNumber: Int, leads: List<GlobalLeadDraft>): String {
        val squad = IlluminatedConnectRepository.squads.firstOrNull { it.squadNumber == squadNumber }
            ?: IlluminatedConnectRepository.squads.first()
        val policy = SovereignComplianceCatalog.resolvePolicyForRegion(region)
        val orgList = if (leads.isEmpty()) {
            "global telecom, wholesale fibre, eSIM, retail POS, and edge partners"
        } else {
            leads.joinToString(", ") { "${it.organization} (${it.country} — assigned to ${it.assignedBot})" }
        }
        return """
            Draft a concise, practical B2B worldwide lead outreach playbook for Switch Universal Group (© 2026 Switch Universal Connect Integrated (Pty) Ltd).
            - Target Region: $region (Policy: ${policy.code} • ${policy.privacyLaw})
            - Telecom / AI Rule: ${policy.telecomLaw}
            - Required Localized AI Disclosure: "${policy.aiDisclosure}"
            - Target Payment Rail: ${policy.paymentRail}
            - Assigned AI Squad: Squad ${squad.squadNumber} (${squad.title} — ${squad.focus})
            - Matched Official Partner Portals: $orgList

            Rules:
            1. Keep outreach strictly compliant with ${policy.privacyLaw} & ${policy.telecomLaw} (official public partner portals only; zero scraped personal emails or spam; honor opt-out words: ${SovereignComplianceCatalog.optOutWords.joinToString(", ")}).
            2. Do NOT fabricate customer counts, live revenue, signed deals, or fake email addresses/phone numbers.
            3. Include: (a) 3-line official portal application pitch with required AI disclosure, (b) 4 qualification questions, and (c) recommended next steps for each assigned bot before human sign-off.
        """.trimIndent()
    }

    /** Exports the discovered batch as JSON ready for n8n / webhook ingestion. */
    fun buildCampaignJson(batch: BotLeadBatchResult): String {
        fun esc(s: String): String = s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")

        val itemsJson = batch.leads.joinToString(",\n") { d ->
            val p = SovereignComplianceCatalog.resolvePolicyForRegion(d.region)
            """    {
      "id": "${esc(d.id)}",
      "organization": "${esc(d.organization)}",
      "country": "${esc(d.country)}",
      "region": "${esc(d.region)}",
      "policyCode": "${esc(p.code)}",
      "privacyLaw": "${esc(p.privacyLaw)}",
      "aiDisclosure": "${esc(p.aiDisclosure)}",
      "paymentRail": "${esc(p.paymentRail)}",
      "category": "${esc(d.category)}",
      "officialWebsite": "${esc(d.officialWebsite)}",
      "assignedBot": "${esc(d.assignedBot)}",
      "assignedSquad": "Squad ${d.assignedSquadNumber} — ${esc(d.assignedSquadTitle)}",
      "suggestedOffer": "${esc(d.suggestedOffer)}",
      "estimatedBudgetZar": ${d.estimatedBudgetZar.toInt()},
      "consentStatus": "PENDING_AFFIRMATIVE_OPT_IN",
      "sourceType": "PUBLIC_CORPORATE_PORTAL"
    }"""
        }

        val batchPolicy = SovereignComplianceCatalog.resolvePolicyForRegion(batch.region)
        return """{
  "schema": "switch-universal-lead-bot-batch/v2",
  "attribution": "${IlluminatedConnectRepository.COPYRIGHT_LINE}",
  "batchId": "${esc(batch.batchId)}",
  "region": "${esc(batch.region)}",
  "policyCode": "${esc(batchPolicy.code)}",
  "privacyLaw": "${esc(batchPolicy.privacyLaw)}",
  "squad": "Squad ${batch.squadNumber} — ${esc(batch.squadTitle)}",
  "generatedAt": "${esc(batch.generatedAtLabel)}",
  "compliance": "POPIA_GDPR_PUBLIC_PORTALS_ONLY_NO_PERSONAL_DATA_SCRAPED",
  "optOutWords": [${SovereignComplianceCatalog.optOutWords.joinToString(", ") { "\"${esc(it)}\"" }}],
  "leadCount": ${batch.leads.size},
  "skippedDuplicates": ${batch.skippedDuplicates},
  "leads": [
$itemsJson
  ]
}"""
    }
}
