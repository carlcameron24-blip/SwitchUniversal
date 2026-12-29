package com.example

import com.example.switchuniversal.data.ai.Global50BotCrmEngine
import com.example.switchuniversal.data.model.CrmPipelineStage
import com.example.switchuniversal.data.repository.Phase2Repository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnifiedCrmLeadsSyncTest {

    @Test
    fun global50CuratedLeadsEnforceComplianceAndSha256Hashes() {
        val leads = Global50BotCrmEngine.curatedPortalLeads
        assertEquals(30, leads.size)
        leads.forEach { lead ->
            assertFalse(lead.consentGiven)
            assertEquals("PENDING_CONSENT", lead.consentStatus)
            assertEquals(64, lead.contactHashSha256.length)
            assertTrue(lead.portalUrl.startsWith("https://"))
        }
    }

    @Test
    fun buildMissingCuratedEnquiriesMergesAllThreeCatalogsIdempotently() {
        val firstBatch = Phase2Repository.buildMissingCuratedEnquiries(emptyList())
        assertTrue("Expected >= 60 unique merged CRM leads, got ${firstBatch.size}", firstBatch.size >= 60)

        // All imported curated portal leads must have zero scraped PII and start at NEW / PENDING_CONSENT
        firstBatch.forEach { enq ->
            assertEquals("", enq.email)
            assertEquals("", enq.phone)
            assertFalse(enq.consentGiven)
            assertEquals("PENDING_CONSENT", enq.consentTimestamp)
            assertEquals(CrmPipelineStage.NEW, enq.pipelineStage)
        }

        // All IDs and customer names must be unique
        assertEquals(firstBatch.size, firstBatch.map { it.id }.toSet().size)
        assertEquals(firstBatch.size, firstBatch.map { it.customerName.trim().lowercase() }.toSet().size)

        // Second sync pass is strictly idempotent
        val secondBatch = Phase2Repository.buildMissingCuratedEnquiries(firstBatch)
        assertTrue("Expected 0 duplicates on repeat sync, got ${secondBatch.size}", secondBatch.isEmpty())
    }

    @Test
    fun bulkCsvAndJsonImportRespectsComplianceAndScales() {
        val csv = buildString {
            appendLine("organization,portalUrl,country,continent,sector,jurisdictionCode,estimatedValueZar")
            repeat(3000) { i ->
                appendLine("Test Partner ${i + 1},https://partner-${i + 1}.example.org/,South Africa,AFRICA,COMMERCIAL,ZA,2500")
            }
            appendLine("Duplicate Row,https://partner-1.example.org/,South Africa,AFRICA,COMMERCIAL,ZA,2500")
            appendLine("Insecure Row,http://insecure.example.org/,South Africa,AFRICA,COMMERCIAL,ZA,2500")
        }
        val csvResult = Phase2Repository.buildBulkImportEnquiries(csv, isJson = false, existing = emptyList())
        assertEquals(3000, csvResult.imported.size)
        assertEquals(1, csvResult.skippedDuplicates)
        assertEquals(1, csvResult.rejectedInvalid)
        assertEquals("PENDING_CONSENT", csvResult.imported.first().consentTimestamp)
        assertFalse(csvResult.imported.first().consentGiven)
        assertEquals("", csvResult.imported.first().email)

        val json = """[{"organization":"JSON Portal","portalUrl":"https://json-portal.example.org/","country":"United Kingdom","estimatedValueZar":9900}]"""
        val jsonResult = Phase2Repository.buildBulkImportEnquiries(json, isJson = true, existing = csvResult.imported)
        assertEquals(1, jsonResult.imported.size)
        assertEquals(0, jsonResult.rejectedInvalid)
        assertEquals(CrmPipelineStage.NEW, jsonResult.imported.first().pipelineStage)
    }

    @Test
    fun applyContactEnrichmentAndBulkContactColumnsEnforceValidation() {
        val csv = """
            organization,portalUrl,publicEmail,publicPhone,country,continent,sector
            Verified Portal,https://verified.example.org/,info@verified.example.org,+27 31 555 0100,South Africa,AFRICA,COMMERCIAL
            Bad Contact Portal,https://bad.example.org/,not-an-email,12,South Africa,AFRICA,COMMERCIAL
        """.trimIndent()
        val imported = Phase2Repository.buildBulkImportEnquiries(csv, isJson = false, existing = emptyList()).imported
        assertEquals(2, imported.size)
        assertEquals("info@verified.example.org", imported[0].email)
        assertEquals("+27 31 555 0100", imported[0].phone)
        assertEquals("", imported[1].email)
        assertEquals("", imported[1].phone)

        val enriched = Phase2Repository.applyContactEnrichment(
            enquiry = imported[1],
            website = "https://bad.example.org/contact",
            publicEmail = "Desk@Bad.Example.Org",
            publicPhone = "+27 11 555 0199"
        )
        assertEquals("desk@bad.example.org", enriched.email)
        assertEquals("+27 11 555 0199", enriched.phone)
        assertEquals("https://bad.example.org/contact", Phase2Repository.extractPortalUrl(enriched.notes))
        assertFalse(enriched.consentGiven)
        assertEquals("PENDING_CONSENT", enriched.consentTimestamp)

        val rejectedSite = runCatching {
            Phase2Repository.applyContactEnrichment(enriched, "http://insecure.example.org", "", "")
        }
        assertTrue(rejectedSite.isFailure)

        val rejectedEmail = runCatching {
            Phase2Repository.applyContactEnrichment(enriched, "https://bad.example.org", "bad-email", "")
        }
        assertTrue(rejectedEmail.isFailure)
    }
}
