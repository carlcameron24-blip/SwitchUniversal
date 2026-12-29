package com.example.switchuniversal.data.repository

import com.example.switchuniversal.data.ai.Global50BotCrmEngine
import com.example.switchuniversal.data.local.CrmDao
import com.example.switchuniversal.data.local.OrderDao
import com.example.switchuniversal.data.local.PartnerCommercialDao
import com.example.switchuniversal.data.local.ProviderDao
import com.example.switchuniversal.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import java.util.Locale
import java.util.UUID

class Phase2Repository(
    private val providerDao: ProviderDao,
    private val crmDao: CrmDao,
    private val partnerDao: PartnerCommercialDao,
    private val orderDao: OrderDao? = null
) {
    // -------------------------------------------------------------------------
    // 0. Worldwide Customer Orders & Purchases
    // -------------------------------------------------------------------------
    val orders: Flow<List<CustomerOrder>> = orderDao?.getAllOrders() ?: flowOf(emptyList())

    suspend fun placeOrder(order: CustomerOrder) {
        orderDao?.insertOrder(order)
    }

    suspend fun updateOrderStatus(id: String, status: OrderPaymentStatus) {
        orderDao?.updateOrderStatus(id, status)
    }

    suspend fun deleteOrder(id: String) {
        orderDao?.deleteOrder(id)
    }

    // -------------------------------------------------------------------------
    // 1. Providers & Offers
    // -------------------------------------------------------------------------
    val providers: Flow<List<Provider>> = providerDao.getAllProviders()
    val offers: Flow<List<ProviderOffer>> = providerDao.getAllOffers()

    suspend fun addProvider(provider: Provider) {
        providerDao.insertProvider(provider)
    }

    suspend fun updateProviderVerification(id: String, status: ProviderVerificationStatus, verifiedDate: String) {
        providerDao.updateVerificationStatus(id, status, verifiedDate)
    }

    suspend fun deleteProvider(id: String) {
        providerDao.deleteProvider(id)
    }

    suspend fun addOffer(offer: ProviderOffer) {
        providerDao.insertOffer(offer)
    }

    suspend fun deleteOffer(id: String) {
        providerDao.deleteOffer(id)
    }

    // -------------------------------------------------------------------------
    // 2. Customer CRM
    // -------------------------------------------------------------------------
    val enquiries: Flow<List<CustomerEnquiry>> = crmDao.getAllEnquiries()

    suspend fun addEnquiry(enquiry: CustomerEnquiry) {
        crmDao.insertEnquiry(enquiry)
    }

    suspend fun updateEnquiryStage(id: String, stage: CrmPipelineStage) {
        crmDao.updatePipelineStage(id, stage)
    }

    suspend fun updateEnquiry(enquiry: CustomerEnquiry) {
        crmDao.updateEnquiry(enquiry)
    }

    suspend fun deleteEnquiry(id: String) {
        crmDao.deleteEnquiry(id)
    }

    fun exportEnquiriesToCsv(enquiriesList: List<CustomerEnquiry>): String {
        val sb = StringBuilder()
        sb.append("ID,CustomerName,Email,Phone,Country,Postcode,Category,CurrentProvider,BudgetZAR,SelectedOffer,PipelineStage,LeadSource,Consent,Created\n")
        enquiriesList.forEach { e ->
            sb.append("\"${e.id}\",\"${e.customerName}\",\"${e.email}\",\"${e.phone}\",\"${e.country}\",\"${e.postcode}\",\"${e.serviceCategory}\",\"${e.currentProvider}\",${e.budgetZar},\"${e.selectedOfferTitle}\",\"${e.pipelineStage.label}\",\"${e.leadSource}\",${e.consentGiven},\"${e.consentTimestamp}\"\n")
        }
        return sb.toString()
    }

    /**
     * Merges ALL curated public-HTTPS lead sources (Storefront 07 5-Sector Portals,
     * All-9-Sector Group Swarm, and Worldwide Telecom/Wholesale LeadBotEngine) into the
     * Room CRM pipeline, deduplicating against existing rows by normalized organization name
     * and portal URL. Every imported lead starts as NEW / PENDING_CONSENT (zero scraped PII).
     */
    suspend fun syncAllCuratedLeadsToCrm(): Int {
        val existing = runCatching { crmDao.getAllEnquiries().first() }.getOrDefault(emptyList())
        val missing = buildMissingCuratedEnquiries(existing)
        if (missing.isNotEmpty()) {
            crmDao.insertEnquiries(missing)
        }
        return missing.size
    }

    companion object {
        private val urlRegex = Regex("""https://[^\s|]+""")

        private fun normalizeUrl(url: String): String =
            url.trim()
                .lowercase(Locale.US)
                .removePrefix("https://")
                .removePrefix("http://")
                .removePrefix("www.")
                .trimEnd('/')

        fun buildMissingCuratedEnquiries(existing: List<CustomerEnquiry>): List<CustomerEnquiry> {
            val seenIds = existing.map { it.id }.toMutableSet()
            val seenNames = existing.map { it.customerName.trim().lowercase(Locale.US) }.toMutableSet()
            val seenUrls = existing.mapNotNull { e ->
                urlRegex.find(e.notes)?.value?.let(::normalizeUrl)
            }.toMutableSet()

            val candidates = mutableListOf<CustomerEnquiry>()
            // 1. Storefront 07 Global 5-Sector Portals (30 curated corporate & tender portals)
            Global50BotCrmEngine.curatedPortalLeads.forEach { lead ->
                candidates.add(Global50BotCrmEngine.toCustomerEnquiry(lead))
            }
            // 2. All-9-Sector Group Swarm Portals (36 curated public corporate portals)
            GroupSectorLeadBotEngine.runGroupSwarmBots(
                sector = GroupSectorEntity.ALL,
                region = "All",
                maxLeads = 36
            ).leads.forEach { draft ->
                candidates.add(
                    GroupSectorLeadBotEngine.toCustomerEnquiry(draft)
                        .copy(id = "swarm-${draft.organization.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "-").trim('-').take(28)}")
                )
            }
            // 3. Worldwide Telecom / Wholesale LeadBotEngine Catalog (all curated portals)
            LeadBotEngine.runLeadDiscoveryBot(
                region = "All",
                squadNumber = 1,
                maxLeads = 50
            ).leads.forEach { draft ->
                candidates.add(
                    LeadBotEngine.toCustomerEnquiry(draft)
                        .copy(id = "leadbot-${draft.organization.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "-").trim('-').take(28)}")
                )
            }

            val toInsert = mutableListOf<CustomerEnquiry>()
            for (c in candidates) {
                val nameKey = c.customerName.trim().lowercase(Locale.US)
                val urlKey = urlRegex.find(c.notes)?.value?.let(::normalizeUrl)
                if (c.id in seenIds || nameKey in seenNames || (urlKey != null && urlKey in seenUrls)) {
                    continue
                }
                seenIds.add(c.id)
                seenNames.add(nameKey)
                if (urlKey != null) seenUrls.add(urlKey)
                toInsert.add(c)
            }
            return toInsert
        }

        data class BulkImportResult(
            val imported: List<CustomerEnquiry>,
            val skippedDuplicates: Int,
            val rejectedInvalid: Int
        )

        private val publicEmailRegex = Regex("""^[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}$""")
        private val publicPhoneRegex = Regex("""^\+?[0-9][0-9\s().\-]{5,24}$""")

        private val jsonFieldRegex = Regex(""""(organization|company|name|customerName|portalUrl|website|officialWebsite|url|publicEmail|email|publicPhone|phone|contactSourceUrl|country|continent|region|sector|category|jurisdictionCode|estimatedValueZar|budgetZar)"\s*:\s*("([^"\\]*(\\.[^"\\]*)*)"|[0-9.]+)""", RegexOption.IGNORE_CASE)

        fun extractPortalUrl(notes: String): String? = urlRegex.find(notes)?.value?.trim()?.trimEnd('|', ',', ';')

        fun sanitizePublicEmail(raw: String?): String {
            val trimmed = raw?.trim().orEmpty().lowercase(Locale.US)
            if (trimmed.isEmpty()) return ""
            return if (publicEmailRegex.matches(trimmed)) trimmed else ""
        }

        fun sanitizePublicPhone(raw: String?): String {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) return ""
            val digits = trimmed.count { it.isDigit() }
            return if (digits in 7..16 && publicPhoneRegex.matches(trimmed)) trimmed else ""
        }

        fun applyContactEnrichment(
            enquiry: CustomerEnquiry,
            website: String,
            publicEmail: String,
            publicPhone: String
        ): CustomerEnquiry {
            val cleanWebsite = website.trim()
            if (cleanWebsite.isNotEmpty() && (!cleanWebsite.startsWith("https://") || cleanWebsite.contains("@"))) {
                throw IllegalArgumentException("Website must be an https:// URL without embedded credentials.")
            }
            val rawEmail = publicEmail.trim()
            if (rawEmail.isNotEmpty() && !publicEmailRegex.matches(rawEmail)) {
                throw IllegalArgumentException("Enter a valid public corporate email address (or leave blank).")
            }
            val rawPhone = publicPhone.trim()
            if (rawPhone.isNotEmpty() && (rawPhone.count { it.isDigit() } !in 7..16 || !publicPhoneRegex.matches(rawPhone))) {
                throw IllegalArgumentException("Enter a valid public business phone number (or leave blank).")
            }
            val finalEmail = sanitizePublicEmail(rawEmail)
            val finalPhone = sanitizePublicPhone(rawPhone)
            val finalSite = cleanWebsite.ifEmpty { extractPortalUrl(enquiry.notes).orEmpty() }
            val newHash = Global50BotCrmEngine.sha256Hex("${enquiry.id}|$finalSite|${enquiry.customerName}|$finalEmail|$finalPhone")
            val verifiedTag = if (finalEmail.isNotEmpty() || finalPhone.isNotEmpty()) "CONTACT_SUPPLIED" else "WEBSITE_ONLY"
            val updatedNotes = buildString {
                if (finalSite.isNotEmpty()) append("Portal: $finalSite | ")
                append("SHA-256: $newHash | $verifiedTag | ESTIMATE | ACTUAL R0.00")
            }
            return enquiry.copy(
                email = finalEmail,
                phone = finalPhone,
                notes = updatedNotes
            )
        }

        private fun splitCsvLine(line: String): List<String> {
            val out = mutableListOf<String>()
            val cur = StringBuilder()
            var inQuotes = false
            var i = 0
            while (i < line.length) {
                val ch = line[i]
                when {
                    ch == '"' -> {
                        if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                            cur.append('"')
                            i++
                        } else {
                            inQuotes = !inQuotes
                        }
                    }
                    ch == ',' && !inQuotes -> {
                        out.add(cur.toString().trim())
                        cur.setLength(0)
                    }
                    else -> cur.append(ch)
                }
                i++
            }
            out.add(cur.toString().trim())
            return out
        }

        private fun parseBulkRows(rawText: String, isJson: Boolean): List<Map<String, String>> {
            val trimmed = rawText.trim()
            if (trimmed.isEmpty()) return emptyList()
            if (isJson || trimmed.startsWith("[") || trimmed.startsWith("{")) {
                val objects = Regex("""\{[^{}]*\}""").findAll(trimmed).map { it.value }.toList()
                return objects.mapNotNull { obj ->
                    val map = mutableMapOf<String, String>()
                    jsonFieldRegex.findAll(obj).forEach { m ->
                        val k = m.groupValues[1].lowercase(Locale.US)
                        val v = if (m.groupValues[2].startsWith("\"")) m.groupValues[3] else m.groupValues[2]
                        map[k] = v.trim()
                    }
                    if (map.isEmpty()) null else map
                }
            }
            val lines = trimmed.lines().filter { it.isNotBlank() }
            if (lines.size < 2) return emptyList()
            val headers = splitCsvLine(lines.first()).map {
                it.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
            }
            return lines.drop(1).map { line ->
                val cols = splitCsvLine(line)
                buildMap {
                    headers.forEachIndexed { idx, h ->
                        if (idx < cols.size) put(h, cols[idx])
                    }
                }
            }
        }

        fun buildBulkImportEnquiries(
            rawText: String,
            isJson: Boolean,
            existing: List<CustomerEnquiry>,
            maxRows: Int = 10_000
        ): BulkImportResult {
            val rows = parseBulkRows(rawText, isJson).take(maxRows)
            val seenIds = existing.map { it.id }.toMutableSet()
            val seenNames = existing.map { it.customerName.trim().lowercase(Locale.US) }.toMutableSet()
            val seenUrls = existing.mapNotNull { e ->
                urlRegex.find(e.notes)?.value?.let(::normalizeUrl)
            }.toMutableSet()

            val imported = mutableListOf<CustomerEnquiry>()
            var skippedDupes = 0
            var rejected = 0

            fun pick(map: Map<String, String>, vararg keys: String): String {
                for (k in keys) {
                    val v = map[k.lowercase(Locale.US)]
                    if (!v.isNullOrBlank()) return v.trim()
                }
                return ""
            }

            rows.forEachIndexed { idx, row ->
                val org = pick(row, "organization", "company", "name", "customername").take(140)
                val url = pick(row, "portalurl", "website", "officialwebsite", "url")
                if (org.isBlank() || !url.startsWith("https://") || url.contains("@")) {
                    rejected++
                    return@forEachIndexed
                }
                val nameKey = org.lowercase(Locale.US)
                val urlKey = normalizeUrl(url)
                if (nameKey in seenNames || urlKey in seenUrls) {
                    skippedDupes++
                    return@forEachIndexed
                }
                val country = pick(row, "country").ifBlank { "Global" }.take(80)
                val continent = pick(row, "continent", "region").ifBlank { "GLOBAL" }.uppercase(Locale.US)
                val sector = pick(row, "sector", "category").ifBlank { "COMMERCIAL" }.uppercase(Locale.US)
                val jur = pick(row, "jurisdictioncode").ifBlank { "GLOBAL" }.uppercase(Locale.US)
                val budget = pick(row, "estimatedvaluezar", "budgetzar").toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val explicitEmail = sanitizePublicEmail(pick(row, "publicemail", "email"))
                val explicitPhone = sanitizePublicPhone(pick(row, "publicphone", "phone"))
                val hash = Global50BotCrmEngine.sha256Hex("bulk|$url|$org|$explicitEmail|$explicitPhone")
                val id = "imp-${hash.take(12)}-${idx + 1}"
                if (id in seenIds) {
                    skippedDupes++
                    return@forEachIndexed
                }
                seenIds.add(id)
                seenNames.add(nameKey)
                seenUrls.add(urlKey)

                imported.add(
                    CustomerEnquiry(
                        id = id,
                        customerName = org,
                        email = explicitEmail,
                        phone = explicitPhone,
                        country = country,
                        postcode = "PORTAL",
                        serviceCategory = "$continent • ${sector.replace('_', ' ')}",
                        currentProvider = "Public HTTPS Portal",
                        budgetZar = budget,
                        requirements = "Bulk imported ($jur). Human approval & consent required before outreach.",
                        selectedOfferTitle = "Imported B2B / Portal Opportunity",
                        leadSource = "Bulk Import (PENDING_CONSENT)",
                        pipelineStage = CrmPipelineStage.NEW,
                        consentGiven = false,
                        consentTimestamp = "PENDING_CONSENT",
                        notes = "Portal: $url | SHA-256: $hash | ${if (explicitEmail.isNotEmpty() || explicitPhone.isNotEmpty()) "CONTACT_SUPPLIED" else "WEBSITE_ONLY"} | ESTIMATE | ACTUAL R0.00",
                        followUpDate = "Human Approval Required"
                    )
                )
            }
            return BulkImportResult(imported, skippedDupes, rejected)
        }
    }

    suspend fun importBulkLeadsFromText(rawText: String, isJson: Boolean): Triple<Int, Int, Int> {
        val existing = runCatching { crmDao.getAllEnquiries().first() }.getOrDefault(emptyList())
        val result = buildBulkImportEnquiries(rawText, isJson, existing)
        if (result.imported.isNotEmpty()) {
            // Insert in chunks to stay comfortably below SQLite parameter limits for 6k-10k rows
            result.imported.chunked(250).forEach { chunk ->
                crmDao.insertEnquiries(chunk)
            }
        }
        return Triple(result.imported.size, result.skippedDuplicates, result.rejectedInvalid)
    }

    suspend fun updateEnquiryContact(
        enquiry: CustomerEnquiry,
        website: String,
        publicEmail: String,
        publicPhone: String
    ): CustomerEnquiry {
        val updated = applyContactEnrichment(enquiry, website, publicEmail, publicPhone)
        crmDao.updateEnquiry(updated)
        return updated
    }

    // -------------------------------------------------------------------------
    // 3. Partners & Commercial
    // -------------------------------------------------------------------------
    val partners: Flow<List<Partner>> = partnerDao.getAllPartners()
    val commissions: Flow<List<CommissionRecord>> = partnerDao.getAllCommissions()

    suspend fun addPartner(partner: Partner) {
        partnerDao.insertPartner(partner)
    }

    suspend fun updatePartnerStatus(id: String, status: PartnerAgreementStatus) {
        partnerDao.updateAgreementStatus(id, status)
    }

    suspend fun deletePartner(id: String) {
        partnerDao.deletePartner(id)
    }

    suspend fun addCommission(commission: CommissionRecord) {
        partnerDao.insertCommission(commission)
    }

    suspend fun updateCommissionStatus(id: String, status: CommissionStatus, approvedBy: String, date: String) {
        partnerDao.updateCommissionStatus(id, status, approvedBy, date)
    }

    suspend fun deleteCommission(id: String) {
        partnerDao.deleteCommission(id)
    }

    // -------------------------------------------------------------------------
    // Baseline Seeding (Runs once if table empty)
    // -------------------------------------------------------------------------
    suspend fun seedBaselineDataIfEmpty() {
        val existingProviders = runCatching { providerDao.getAllProviders().first() }.getOrDefault(emptyList())
        if (existingProviders.isNotEmpty()) {
            val dao = orderDao
            if (dao != null) {
                val existingOrders = runCatching { dao.getAllOrders().first() }.getOrDefault(emptyList())
                if (existingOrders.isEmpty()) {
                    dao.insertOrders(SwitchRepository.canonicalSeedOrders)
                }
            }
            return
        }

        // Seed baseline providers
        // Seed baseline providers across Internet, Utilities, Mobile, and Satellite
        val seedProviders = listOf(
            Provider(
                id = "prov_switch_hq",
                companyName = "Switch Universal Global Connect",
                country = "South Africa",
                serviceCategories = "Internet, Mobile, Utilities, SD-WAN",
                website = "https://switchuniversal.global",
                contactEmail = "noc@switchuniversal.global",
                contactPhone = "+27 73 377 7093",
                coverageAreas = "Phoenix 4068, Durban, af-south-1 & 195 Countries",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "Company Reg 2026/048123/07, ICASA IECS/IECNS License Verified",
                reviewHistoryNotes = "Flagship Tier 1 Provider. SLA <4.2ms failover verified. 10 Gbps XGS-PON NOC Core.",
                lastVerifiedDate = "2026-12-01",
                isPartner = true,
                activeOfferCount = 8
            ),
            Provider(
                id = "prov_switch_fibre",
                companyName = "SwitchFibre™ Networks (AS329000)",
                country = "South Africa",
                serviceCategories = "Fibre, Internet, FTTH, FTTB",
                website = "https://switchuniversal.global",
                contactEmail = "fibre@switchuniversal.global",
                contactPhone = "+27 73 377 7093",
                coverageAreas = "Phoenix 4068, Newlands East, Mount Edgecombe, eThekwini Metro & National NNI",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "AS329000 BGP Anycast, ICASA IECNS/IECS License, Symmetrical XGS-PON Optical 10G NOC",
                reviewHistoryNotes = "Flagship FTTH/FTTB 10Gbps optical network. 100% Symmetrical, unshaped, unthrottled.",
                lastVerifiedDate = "2026-12-01",
                isPartner = true,
                activeOfferCount = 10
            ),
            Provider(
                id = "prov_openserve",
                companyName = "Openserve Broadband",
                country = "South Africa",
                serviceCategories = "Internet",
                website = "https://openserve.co.za",
                contactEmail = "carrier@openserve.co.za",
                contactPhone = "+27 12 311 4000",
                coverageAreas = "National South Africa (All Provinces)",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "National Carrier NNI active across Durban, JHB & CPT",
                reviewHistoryNotes = "National optical footprint verified.",
                lastVerifiedDate = "2026-11-15",
                isPartner = true,
                activeOfferCount = 3
            ),
            Provider(
                id = "prov_vumatel",
                companyName = "Vumatel Open Access Fibre",
                country = "South Africa",
                serviceCategories = "Internet",
                website = "https://vumatel.co.za",
                contactEmail = "partnerships@vumatel.co.za",
                contactPhone = "+27 86 100 8862",
                coverageAreas = "National Metro, Suburban & Reach Areas",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "Open-access FTTH wholesale verified",
                reviewHistoryNotes = "High-density suburban fibre footprint verified.",
                lastVerifiedDate = "2026-11-20",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_frogfoot",
                companyName = "Frogfoot Networks",
                country = "South Africa",
                serviceCategories = "Internet",
                website = "https://frogfoot.com",
                contactEmail = "sales@frogfoot.com",
                contactPhone = "+27 21 448 6660",
                coverageAreas = "Western Cape, KZN, Eastern Cape & Gauteng",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "Open-access carrier interconnect verified",
                reviewHistoryNotes = "Regional FTTH infrastructure verified.",
                lastVerifiedDate = "2026-10-28",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_metrofibre",
                companyName = "MetroFibre Networx",
                country = "South Africa",
                serviceCategories = "Internet",
                website = "https://metrofibre.co.za",
                contactEmail = "info@metrofibre.co.za",
                contactPhone = "+27 87 151 4000",
                coverageAreas = "Gauteng, Durban, Port Elizabeth & Cape Town",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "FTTB / FTTH Metro Ring Verified",
                reviewHistoryNotes = "Enterprise Metro Ring partner verified.",
                lastVerifiedDate = "2026-11-10",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_octotel",
                companyName = "Octotel Open Access Fibre",
                country = "South Africa",
                serviceCategories = "Internet",
                website = "https://www.octotel.co.za",
                contactEmail = "wholesale@octotel.co.za",
                contactPhone = "+27 21 300 1200",
                coverageAreas = "Western Cape, Greater Cape Town Metro",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "Direct Wholesale NNI Interconnect at Teraco CT1",
                reviewHistoryNotes = "Wholesale Fibre partner audited. 99.9% uptime SLA.",
                lastVerifiedDate = "2026-10-15",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_vodacom",
                companyName = "Vodacom Business & Fibre",
                country = "South Africa",
                serviceCategories = "Internet, Mobile",
                website = "https://vodacombusiness.co.za",
                contactEmail = "business@vodacom.co.za",
                contactPhone = "+27 82 1940",
                coverageAreas = "National South Africa 5G, LTE & Fibre",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "National Carrier Interconnect & 5G SA Core",
                reviewHistoryNotes = "National mobile and fixed broadband verified.",
                lastVerifiedDate = "2026-11-05",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_mtn",
                companyName = "MTN Wholesale & Fibre",
                country = "South Africa",
                serviceCategories = "Internet, Mobile",
                website = "https://mtnbusiness.co.za",
                contactEmail = "wholesale@mtn.com",
                contactPhone = "+27 83 1809",
                coverageAreas = "National South Africa & Pan-African Backbone",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "Tier 1 Carrier Interconnect at Teraco JB1",
                reviewHistoryNotes = "National carrier roaming partner verified.",
                lastVerifiedDate = "2026-11-12",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_rain",
                companyName = "Rain 5G Mobile & Home",
                country = "South Africa",
                serviceCategories = "Internet, Mobile",
                website = "https://rain.co.za",
                contactEmail = "support@rain.co.za",
                contactPhone = "+27 81 610 1000",
                coverageAreas = "Metro 5G Standalone & National 4G",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "5G Standalone sub-6GHz spectrum verified",
                reviewHistoryNotes = "Direct wireless broadband verified.",
                lastVerifiedDate = "2026-10-18",
                isPartner = true,
                activeOfferCount = 1
            ),
            // UTILITY PROVIDERS (Electricity, Gas, Solar, Battery Storage, Water, EV Charging)
            Provider(
                id = "prov_eskom",
                companyName = "Eskom Direct & National Grid",
                country = "South Africa",
                serviceCategories = "Utilities, Electricity",
                website = "https://eskom.co.za",
                contactEmail = "customerservice@eskom.co.za",
                contactPhone = "+27 86 003 7566",
                coverageAreas = "National High-Voltage Grid & Direct Reticulation",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "NERSA Licensed Transmission & Distribution Utility",
                reviewHistoryNotes = "National electric grid tariffs audited. Standard and pre-paid tariffs active.",
                lastVerifiedDate = "2026-11-25",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_ethekwini_elec",
                companyName = "eThekwini Electricity Distribution",
                country = "South Africa",
                serviceCategories = "Utilities, Electricity",
                website = "https://durban.gov.za",
                contactEmail = "electricity@durban.gov.za",
                contactPhone = "+27 80 131 3013",
                coverageAreas = "Phoenix 4068, Durban Metro, eThekwini Municipality",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "Municipal Electricity Supply License Verified",
                reviewHistoryNotes = "Phoenix 4068 local power grid and smart pre-paid integration active.",
                lastVerifiedDate = "2026-11-28",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_ethekwini_water",
                companyName = "eThekwini Water & Sanitation",
                country = "South Africa",
                serviceCategories = "Utilities, Water",
                website = "https://durban.gov.za/water",
                contactEmail = "eservices@durban.gov.za",
                contactPhone = "+27 80 131 3013",
                coverageAreas = "Phoenix 4068, Durban Metro, eThekwini Municipality",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "DWS Potable Water Supply Authority Verified",
                reviewHistoryNotes = "Municipal water tariffs and Free Basic Water (FBW) 6kL verified.",
                lastVerifiedDate = "2026-11-28",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_rubicon_solar",
                companyName = "Rubicon Energy & Tesla Powerwall",
                country = "South Africa",
                serviceCategories = "Utilities, Solar, Battery Storage",
                website = "https://rubicon.tech",
                contactEmail = "energy@rubicon.tech",
                contactPhone = "+27 21 551 7770",
                coverageAreas = "National South Africa Commercial & Residential",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "Tesla Energy Certified Distributor & Microgrid Integrator",
                reviewHistoryNotes = "Load shedding immunity solar and battery systems verified.",
                lastVerifiedDate = "2026-11-18",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_wetility",
                companyName = "Wetility 360 Solar-as-a-Service",
                country = "South Africa",
                serviceCategories = "Utilities, Solar, Battery Storage",
                website = "https://wetility.energy",
                contactEmail = "hello@wetility.energy",
                contactPhone = "+27 10 448 0000",
                coverageAreas = "Gauteng, KZN & Western Cape Suburbs",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "PACE Smart Inverter & Rooftop Solar Lease Verified",
                reviewHistoryNotes = "Subscription solar and smart battery storage verified.",
                lastVerifiedDate = "2026-11-22",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_sasol_gas",
                companyName = "Sasol Gas Pipeline Network",
                country = "South Africa",
                serviceCategories = "Utilities, Gas",
                website = "https://sasol.com",
                contactEmail = "gas@sasol.com",
                contactPhone = "+27 11 344 0000",
                coverageAreas = "Gauteng, Mpumalanga, Secunda, Mozambique Corridor",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "NERSA Piped Gas Distribution License Verified",
                reviewHistoryNotes = "Clean natural gas and industrial piped methane network verified.",
                lastVerifiedDate = "2026-10-12",
                isPartner = true,
                activeOfferCount = 1
            ),
            Provider(
                id = "prov_gridcars_ev",
                companyName = "GridCars EV Fast Charging",
                country = "South Africa",
                serviceCategories = "Utilities, EV Charging",
                website = "https://gridcars.net",
                contactEmail = "charge@gridcars.net",
                contactPhone = "+27 11 083 8980",
                coverageAreas = "National N1, N2, N3 Highway & Metro DC Fast Chargers",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "ChargePoint Interoperability Operator Verified",
                reviewHistoryNotes = "National DC fast charger network verified.",
                lastVerifiedDate = "2026-11-14",
                isPartner = true,
                activeOfferCount = 1
            ),
            // INTERNATIONAL CARRIERS (US, UK, AU, CA)
            Provider(
                id = "prov_att_us",
                companyName = "AT&T Business & Fiber",
                country = "United States",
                serviceCategories = "Internet, Mobile, Business Services",
                website = "https://www.business.att.com",
                contactEmail = "wholesale@att.com",
                contactPhone = "+1 800 321 2000",
                coverageAreas = "United States National Footprint",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "US FCC Carrier ID verified; GSMA international roaming interconnect active.",
                reviewHistoryNotes = "Global Mobile eSIM partner network.",
                lastVerifiedDate = "2026-10-20",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_bt_global",
                companyName = "BT Enterprise UK",
                country = "United Kingdom",
                serviceCategories = "Internet, Business Services",
                website = "https://business.bt.com",
                contactEmail = "partners@bt.com",
                contactPhone = "+44 800 800 152",
                coverageAreas = "United Kingdom & Europe",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "UK OFCOM registration verified; Tier 1 IP transit verified.",
                reviewHistoryNotes = "International comparison partner verified.",
                lastVerifiedDate = "2026-11-02",
                isPartner = true,
                activeOfferCount = 2
            ),
            Provider(
                id = "prov_british_gas",
                companyName = "British Gas & National Grid",
                country = "United Kingdom",
                serviceCategories = "Utilities, Electricity, Gas",
                website = "https://britishgas.co.uk",
                contactEmail = "business@britishgas.co.uk",
                contactPhone = "+44 333 202 9802",
                coverageAreas = "United Kingdom National",
                verificationStatus = ProviderVerificationStatus.VERIFIED,
                verificationEvidence = "OFGEM Licensed Energy Supplier Verified",
                reviewHistoryNotes = "UK electricity and natural gas tariffs verified.",
                lastVerifiedDate = "2026-11-18",
                isPartner = true,
                activeOfferCount = 1
            )
        )
        providerDao.insertProviders(seedProviders)

        // Seed baseline offers with official canonical tiers & OUR 10GBPS FLAGSHIP
        val seedOffers = listOf(
            // OUR 10 GBPS SUPREME FLAGSHIP CIRCUIT
            ProviderOffer(
                id = "off_wan_10g_ultra",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "SwitchWAN™ Dual-WAN 10G XGS-PON Ultra + SwitchGPT Pro",
                category = "Internet",
                monthlyPriceZar = 2499.0,
                speedOrAllowance = "10 Gbps Symmetrical + Unlimited 5G (<4.2ms Failover)",
                contractLengthMonths = 12,
                status = "ACTIVE",
                verificationBadge = "OUR 10GBPS FLAGSHIP"
            ),
            // SWITCHFIBRE™ REINITIATED FULL PORTFOLIO (INCLUDING OUR 10GBPS FLAGSHIP)
            ProviderOffer(
                id = "off_fibre_10g_flagship",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Ultra 10 Gbps Symmetrical XGS-PON",
                category = "Internet",
                monthlyPriceZar = 2499.0,
                speedOrAllowance = "10 Gbps Symmetrical XGS-PON + 5G (<4.2ms Failover)",
                contractLengthMonths = 12,
                status = "ACTIVE",
                verificationBadge = "OUR 10GBPS FLAGSHIP"
            ),
            ProviderOffer(
                id = "off_fibre_5g_hyper",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Hyper 5 Gbps Symmetrical",
                category = "Internet",
                monthlyPriceZar = 1799.0,
                speedOrAllowance = "5 Gbps Symmetrical XGS-PON Optical",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_fibre_2g5_extreme",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Extreme 2.5 Gbps Symmetrical",
                category = "Internet",
                monthlyPriceZar = 1299.0,
                speedOrAllowance = "2.5 Gbps Multi-Gigabit Optical",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_fibre_1g_pro",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Gigabit Pro 1 Gbps Symmetrical",
                category = "Internet",
                monthlyPriceZar = 899.0,
                speedOrAllowance = "1 Gbps Symmetrical Gigabit + Wi-Fi 6 Router",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_fibre_500m",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Home Turbo 500M Symmetrical",
                category = "Internet",
                monthlyPriceZar = 699.0,
                speedOrAllowance = "500 Mbps Symmetrical + SwitchTV™ 4K",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_fibre_200m",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Home Fast 200M Symmetrical",
                category = "Internet",
                monthlyPriceZar = 499.0,
                speedOrAllowance = "200 Mbps Symmetrical Uncapped FTTH",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_fibre_100m_cpa",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Home Starter 100M (R0 M1-6 Promo)",
                category = "Internet",
                monthlyPriceZar = 399.0,
                speedOrAllowance = "100 Mbps Symmetrical / R0 First 6 Months",
                contractLengthMonths = 12,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_fibre_free_50m",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Community Free 50M Sponsor Hotspot",
                category = "Internet",
                monthlyPriceZar = 0.0,
                speedOrAllowance = "50 Mbps Symmetrical / R0.00 Free",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_fibre_biz_200m",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Business Symmetrical 200M + Static IP",
                category = "Business",
                monthlyPriceZar = 999.0,
                speedOrAllowance = "200 Mbps Symmetrical Business Fibre",
                contractLengthMonths = 12,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_fibre_biz_10g_dedicated",
                providerId = "prov_switch_fibre",
                providerName = "SwitchFibre™ Networks (AS329000)",
                title = "SwitchFibre™ Enterprise 10 Gbps Dedicated Wavelength",
                category = "Business",
                monthlyPriceZar = 4999.0,
                speedOrAllowance = "10 Gbps Dedicated DWDM 1:1 Contention",
                contractLengthMonths = 24,
                status = "ACTIVE",
                verificationBadge = "OUR 10GBPS FLAGSHIP"
            ),
            // OUR 10 GBPS TRI-BONDED OPTICAL LIFI CIRCUIT
            ProviderOffer(
                id = "off_lifi_10g",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "SwitchLiFi™ 10G Optical + Wi-Fi 7 + 5G Tri-Bonded",
                category = "Internet",
                monthlyPriceZar = 1899.0,
                speedOrAllowance = "10 Gbps Tri-Bonded Optical Light Aggregated",
                contractLengthMonths = 12,
                status = "ACTIVE",
                verificationBadge = "OUR 10GBPS FLAGSHIP"
            ),
            // SWITCH UNIVERSAL CORE SUITE
            ProviderOffer(
                id = "off_wan_free",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "SwitchWAN™ Free Cloud Overlay & Sponsor Hotspot",
                category = "Internet",
                monthlyPriceZar = 0.0,
                speedOrAllowance = "Up to 1 Gbps / R0.00 Forever",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_wan_100m",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "SwitchWAN™ 100 Mbps Symmetrical (R0 M1-6 Promo)",
                category = "Internet",
                monthlyPriceZar = 499.0,
                speedOrAllowance = "100 Mbps Symmetrical / Uncapped",
                contractLengthMonths = 12,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_wan_500m",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "SwitchWAN™ Home 500M Symmetrical",
                category = "Internet",
                monthlyPriceZar = 599.0,
                speedOrAllowance = "500 Mbps Symmetrical",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_wan_1g_bonded",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "SwitchWAN™ Dual-WAN 1 Gbps Fibre+5G eSIM Bonded",
                category = "Internet",
                monthlyPriceZar = 999.0,
                speedOrAllowance = "1 Gbps + 5G (<4.2ms Failover)",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_lifi_1g",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "SwitchLiFi™ 1 Gbps Optical Light Home / Clinic",
                category = "Internet",
                monthlyPriceZar = 699.0,
                speedOrAllowance = "1 Gbps IEEE 802.11bb Optical Light",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_esim_5g",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "Switch Global Mobile™ 5 GB Digital QR eSIM",
                category = "Mobile",
                monthlyPriceZar = 100.0,
                speedOrAllowance = "5 GB 5G + Unlimited Calls across 195 Countries",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_esim_30g",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "Switch Global Mobile™ 30 GB + Switch-Guard™",
                category = "Mobile",
                monthlyPriceZar = 299.0,
                speedOrAllowance = "30 GB 5G + Switch-Guard Protection",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_esim_100g",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "Switch Global Mobile™ 100 GB Global eSIM",
                category = "Mobile",
                monthlyPriceZar = 449.0,
                speedOrAllowance = "100 GB 5G Worldwide",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_rural_solar",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "Switch Rural 25 Mbps Solar Mesh Connectivity",
                category = "Internet",
                monthlyPriceZar = 149.0,
                speedOrAllowance = "25 Mbps Solar-Powered Mesh",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            ProviderOffer(
                id = "off_leo_sat",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "Direct-to-Sky 250 Mbps LEO Satellite Internet",
                category = "Internet",
                monthlyPriceZar = 799.0,
                speedOrAllowance = "250 Mbps Direct-to-Sky LEO",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            // UTILITIES OFFERS
            ProviderOffer(
                id = "off_eskom_direct",
                providerId = "prov_eskom",
                providerName = "Eskom Direct & National Grid",
                title = "Eskom Homepower Standard / Pre-paid Grid Electricity",
                category = "Utilities",
                monthlyPriceZar = 499.0,
                speedOrAllowance = "60A Single Phase / R2.85 per kWh Base",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "UTILITY OFFER"
            ),
            ProviderOffer(
                id = "off_ethekwini_elec",
                providerId = "prov_ethekwini_elec",
                providerName = "eThekwini Electricity Distribution",
                title = "eThekwini Municipal Electricity (Phoenix 4068 / Durban)",
                category = "Utilities",
                monthlyPriceZar = 399.0,
                speedOrAllowance = "Smart Pre-paid Token Meter / R2.65 per kWh",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "UTILITY OFFER"
            ),
            ProviderOffer(
                id = "off_ethekwini_water",
                providerId = "prov_ethekwini_water",
                providerName = "eThekwini Water & Sanitation",
                title = "eThekwini Potable Water & Sanitation (Phoenix 4068)",
                category = "Utilities",
                monthlyPriceZar = 249.0,
                speedOrAllowance = "6kL Free Basic Water + Domestic Tariff",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "UTILITY OFFER"
            ),
            ProviderOffer(
                id = "off_rubicon_powerwall",
                providerId = "prov_rubicon_solar",
                providerName = "Rubicon Energy & Tesla Powerwall",
                title = "Rubicon Tesla Powerwall 2 Solar Backup Microgrid",
                category = "Utilities",
                monthlyPriceZar = 1299.0,
                speedOrAllowance = "13.5 kWh Battery Storage / Zero Load Shedding",
                contractLengthMonths = 24,
                status = "ACTIVE",
                verificationBadge = "UTILITY OFFER"
            ),
            ProviderOffer(
                id = "off_wetility_pace",
                providerId = "prov_wetility",
                providerName = "Wetility 360 Solar-as-a-Service",
                title = "Wetility 5kW PACE Solar + Battery System",
                category = "Utilities",
                monthlyPriceZar = 1599.0,
                speedOrAllowance = "5kW Inverter + 5kWh LiFePO4 Battery + Solar Panels",
                contractLengthMonths = 36,
                status = "ACTIVE",
                verificationBadge = "UTILITY OFFER"
            ),
            ProviderOffer(
                id = "off_sasol_gas",
                providerId = "prov_sasol_gas",
                providerName = "Sasol Gas Pipeline Network",
                title = "Sasol Piped Natural Gas Domestic Supply",
                category = "Utilities",
                monthlyPriceZar = 349.0,
                speedOrAllowance = "1.2 GJ Continuous Clean Piped Gas",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "UTILITY OFFER"
            ),
            ProviderOffer(
                id = "off_gridcars_pass",
                providerId = "prov_gridcars_ev",
                providerName = "GridCars EV Fast Charging",
                title = "GridCars National EV DC Fast Charging Unlimited Pass",
                category = "Utilities",
                monthlyPriceZar = 599.0,
                speedOrAllowance = "60 kW - 150 kW DC Fast Highway Network",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "UTILITY OFFER"
            ),
            ProviderOffer(
                id = "off_switch_guard",
                providerId = "prov_switch_hq",
                providerName = "Switch Universal Global Connect",
                title = "Switch-Guard™ Utility & Tariff Overrun Warranty",
                category = "Utilities",
                monthlyPriceZar = 89.0,
                speedOrAllowance = "R20,000 Tariff-Overrun Warranty & Surge Protection",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "VERIFIED OFFER"
            ),
            // INCUMBENT & PARTNER OFFERS (FOR COMPARISON & SWITCHING)
            ProviderOffer(
                id = "off_openserve_500",
                providerId = "prov_openserve",
                providerName = "Openserve Broadband",
                title = "Openserve Fibre Connect 500/250 Mbps",
                category = "Internet",
                monthlyPriceZar = 1199.0,
                speedOrAllowance = "500 Mbps Down / 250 Mbps Up",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "CARRIER OFFER"
            ),
            ProviderOffer(
                id = "off_vumatel_1g",
                providerId = "prov_vumatel",
                providerName = "Vumatel Open Access Fibre",
                title = "Vuma Fibre 1000/500 Mbps Ultra",
                category = "Internet",
                monthlyPriceZar = 1499.0,
                speedOrAllowance = "1000 Mbps Down / 500 Mbps Up",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "CARRIER OFFER"
            ),
            ProviderOffer(
                id = "off_frogfoot_500",
                providerId = "prov_frogfoot",
                providerName = "Frogfoot Networks",
                title = "Frogfoot Home Fibre 500/500 Mbps Symmetrical",
                category = "Internet",
                monthlyPriceZar = 1099.0,
                speedOrAllowance = "500 Mbps Symmetrical",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "CARRIER OFFER"
            ),
            ProviderOffer(
                id = "off_vodacom_500",
                providerId = "prov_vodacom",
                providerName = "Vodacom Business & Fibre",
                title = "Vodacom Fibre Pro 500 Mbps + 5G Backup",
                category = "Internet",
                monthlyPriceZar = 1049.0,
                speedOrAllowance = "500 Mbps + 5G LTE Failover",
                contractLengthMonths = 24,
                status = "ACTIVE",
                verificationBadge = "CARRIER OFFER"
            ),
            ProviderOffer(
                id = "off_rain_5g",
                providerId = "prov_rain",
                providerName = "Rain 5G Mobile & Home",
                title = "Rain 5G Unlimited Home Premium",
                category = "Internet",
                monthlyPriceZar = 699.0,
                speedOrAllowance = "Up to 200 Mbps Unlimited 5G",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "CARRIER OFFER"
            ),
            ProviderOffer(
                id = "off_octotel_200",
                providerId = "prov_octotel",
                providerName = "Octotel Open Access Fibre",
                title = "Octotel Open Access 200/200 Mbps Fibre",
                category = "Internet",
                monthlyPriceZar = 749.0,
                speedOrAllowance = "200 Mbps Symmetrical",
                contractLengthMonths = 0,
                status = "ACTIVE",
                verificationBadge = "PARTNER OFFER"
            ),
            ProviderOffer(
                id = "off_att_fiber",
                providerId = "prov_att_us",
                providerName = "AT&T Business & Fiber",
                title = "AT&T Business Fiber 1 GIG High-Speed",
                category = "Internet",
                monthlyPriceZar = 1450.0,
                speedOrAllowance = "1000 Mbps / Unlimited",
                contractLengthMonths = 12,
                status = "ACTIVE",
                verificationBadge = "PARTNER OFFER"
            ),
            ProviderOffer(
                id = "off_bt_fiber",
                providerId = "prov_bt_global",
                providerName = "BT Enterprise UK",
                title = "BT Business Full Fibre 900 Mbps Halo",
                category = "Internet",
                monthlyPriceZar = 1341.0,
                speedOrAllowance = "900 Mbps Symmetrical Full Fibre",
                contractLengthMonths = 24,
                status = "ACTIVE",
                verificationBadge = "PARTNER OFFER"
            )
        )
        providerDao.insertOffers(seedOffers)

        // Seed baseline CRM enquiries
        val seedEnquiries = listOf(
            CustomerEnquiry(
                id = "enq_001",
                customerName = "Thabo Sithole",
                email = "thabo.sithole@durbanmed.co.za",
                phone = "+27 82 455 1928",
                country = "South Africa",
                postcode = "4068",
                serviceCategory = "Internet / SD-WAN",
                currentProvider = "Telkom DSL",
                budgetZar = 1200.0,
                requirements = "High-reliability dual-bonded connection for medical practice in Phoenix.",
                selectedOfferTitle = "SwitchWAN™ 1000 Mbps Home Ultra Symmetrical",
                leadSource = "Website Comparison",
                pipelineStage = CrmPipelineStage.OFFER_SENT,
                consentGiven = true,
                consentTimestamp = "2026-11-29 09:30",
                notes = "Sent formal comparison offer and SLA contract. Scheduled callback for Friday.",
                followUpDate = "2026-12-05",
                createdAtTimestamp = System.currentTimeMillis() - 86400000L * 3
            ),
            CustomerEnquiry(
                id = "enq_002",
                customerName = "Priya Naidoo",
                email = "priya.naidoo@umhlangatech.io",
                phone = "+27 71 890 2341",
                country = "South Africa",
                postcode = "4320",
                serviceCategory = "Mobile / eSIM",
                currentProvider = "Vodacom Contract",
                budgetZar = 550.0,
                requirements = "Need instant eSIM activation with international roaming for UK and US travel.",
                selectedOfferTitle = "Global Mobile™ 195-Country eSIM Unlimited",
                leadSource = "WhatsApp Hotline",
                pipelineStage = CrmPipelineStage.QUALIFIED,
                consentGiven = true,
                consentTimestamp = "2026-11-30 14:15",
                notes = "Customer verified eSIM device compatibility (Pixel 9). Awaiting customer selection.",
                followUpDate = "2026-12-04",
                createdAtTimestamp = System.currentTimeMillis() - 86400000L * 2
            ),
            CustomerEnquiry(
                id = "enq_003",
                customerName = "David MacIntyre",
                email = "david@kznlogistics.com",
                phone = "+27 83 200 8891",
                country = "South Africa",
                postcode = "4001",
                serviceCategory = "Business Services",
                currentProvider = "Legacy MPLS Provider",
                budgetZar = 6000.0,
                requirements = "10G symmetrical gateway linking Durban Harbour warehouse with Mount Edgecombe HQ.",
                selectedOfferTitle = "SwitchWAN™ 10G Dual-Bonded Enterprise Fibre",
                leadSource = "Partner Referral",
                pipelineStage = CrmPipelineStage.CONVERTED,
                consentGiven = true,
                consentTimestamp = "2026-11-25 11:00",
                notes = "Deal closed! Hardware kit dispatched, fiber provisioned. Commission booked.",
                followUpDate = "2026-12-15",
                createdAtTimestamp = System.currentTimeMillis() - 86400000L * 7
            ),
            CustomerEnquiry(
                id = "enq_004",
                customerName = "Sarah Jenkins",
                email = "s.jenkins@londonventures.co.uk",
                phone = "+44 20 7946 0912",
                country = "United Kingdom",
                postcode = "EC2A 4NE",
                serviceCategory = "Mobile / Roaming",
                currentProvider = "EE UK",
                budgetZar = 800.0,
                requirements = "Multi-SIM global deployment for EMEA executive team visiting South Africa.",
                selectedOfferTitle = "Global Mobile™ 195-Country eSIM Unlimited",
                leadSource = "Organic Search",
                pipelineStage = CrmPipelineStage.NEW,
                consentGiven = true,
                consentTimestamp = "2026-12-02 08:45",
                notes = "Inbound comparison enquiry from UK team. Needs pricing in GBP.",
                followUpDate = "2026-12-03",
                createdAtTimestamp = System.currentTimeMillis() - 3600000L * 4
            )
        )
        crmDao.insertEnquiries(seedEnquiries)

        // Seed baseline partners
        val seedPartners = listOf(
            Partner(
                id = "part_phoenix_spaza",
                businessName = "Phoenix Community Tech Spaza & Reseller",
                partnerType = PartnerType.RESELLER,
                country = "South Africa",
                contactPerson = "Sipho Khumalo",
                contactEmail = "reseller@phoenixspaza.co.za",
                contactPhone = "+27 73 111 8892",
                agreementStatus = PartnerAgreementStatus.APPROVED,
                contractRecordRef = "SW-AGR-2026-0104",
                commissionScheduleRatePct = 15.0,
                referralCode = "SPAZA-PHX-4068",
                totalReferralsCount = 34,
                activeDealsCount = 12,
                registeredDate = "2026-08-14"
            ),
            Partner(
                id = "part_durban_fiber",
                businessName = "Durban Metro Digital Installations (Pty) Ltd",
                partnerType = PartnerType.REFERRAL,
                country = "South Africa",
                contactPerson = "Fatima Cassim",
                contactEmail = "fatima@durbandigital.co.za",
                contactPhone = "+27 82 999 4433",
                agreementStatus = PartnerAgreementStatus.APPROVED,
                contractRecordRef = "SW-AGR-2026-0219",
                commissionScheduleRatePct = 12.5,
                referralCode = "DBN-DIGITAL-26",
                totalReferralsCount = 19,
                activeDealsCount = 6,
                registeredDate = "2026-09-02"
            ),
            Partner(
                id = "part_africa_cloud",
                businessName = "Pan-Africa Cloud Solutions Wholesaler",
                partnerType = PartnerType.WHOLESALE,
                country = "South Africa",
                contactPerson = "Kwame Mensah",
                contactEmail = "kwame@africacloud.net",
                contactPhone = "+27 11 450 7800",
                agreementStatus = PartnerAgreementStatus.UNDER_REVIEW,
                contractRecordRef = "SW-AGR-2026-0442",
                commissionScheduleRatePct = 10.0,
                referralCode = "AFRICA-CLOUD-WH",
                totalReferralsCount = 8,
                activeDealsCount = 2,
                registeredDate = "2026-11-18"
            )
        )
        partnerDao.insertPartners(seedPartners)

        // Seed baseline commercial commissions
        val seedCommissions = listOf(
            CommissionRecord(
                id = "comm_001",
                partnerId = "part_phoenix_spaza",
                partnerName = "Phoenix Community Tech Spaza & Reseller",
                leadId = "enq_003",
                dealTitle = "Enterprise Dual-Bonded Fibre 10G Gateway",
                dealAmountZar = 4999.0,
                commissionRatePct = 15.0,
                calculatedCommissionZar = 749.85,
                status = CommissionStatus.PAID,
                approvedBy = "Commercial Finance Ops",
                approvalDate = "2026-11-28",
                payoutRef = "OZOW-EFT-772910",
                createdAt = System.currentTimeMillis() - 86400000L * 5
            ),
            CommissionRecord(
                id = "comm_002",
                partnerId = "part_durban_fiber",
                partnerName = "Durban Metro Digital Installations",
                leadId = "enq_001",
                dealTitle = "SwitchWAN™ 1000 Mbps Home Ultra Symmetrical",
                dealAmountZar = 989.0,
                commissionRatePct = 12.5,
                calculatedCommissionZar = 123.63,
                status = CommissionStatus.APPROVED,
                approvedBy = "Switch Partner Admin",
                approvalDate = "2026-12-01",
                payoutRef = "PENDING BATCH",
                createdAt = System.currentTimeMillis() - 86400000L * 2
            ),
            CommissionRecord(
                id = "comm_003",
                partnerId = "part_phoenix_spaza",
                partnerName = "Phoenix Community Tech Spaza & Reseller",
                leadId = "enq_002",
                dealTitle = "Global Mobile™ eSIM 50GB Multi-Trip Plan",
                dealAmountZar = 499.0,
                commissionRatePct = 15.0,
                calculatedCommissionZar = 74.85,
                status = CommissionStatus.PENDING,
                approvedBy = "Awaiting Verification",
                approvalDate = "Pending",
                payoutRef = "None",
                createdAt = System.currentTimeMillis() - 3600000L * 10
            )
        )
        partnerDao.insertCommissions(seedCommissions)

        // Seed baseline worldwide orders if empty
        val dao = orderDao
        if (dao != null) {
            val existingOrders = runCatching { dao.getAllOrders().first() }.getOrDefault(emptyList())
            if (existingOrders.isEmpty()) {
                dao.insertOrders(SwitchRepository.canonicalSeedOrders)
            }
        }
    }
}
