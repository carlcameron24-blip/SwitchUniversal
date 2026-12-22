package com.example

import com.example.switchuniversal.data.model.CrmPipelineStage
import com.example.switchuniversal.data.repository.IlluminatedConnectRepository
import com.example.switchuniversal.data.repository.LeadBotEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LeadBotEngineTest {

    @Test
    fun `worldwide catalog covers all regions with official https portals only`() {
        val batch = LeadBotEngine.runLeadDiscoveryBot(region = "All", squadNumber = 1, maxLeads = 40)
        assertTrue("Expected at least 35 worldwide corporate portals", batch.leads.size >= 35)
        val regionsFound = batch.leads.map { it.region }.toSet()
        listOf("Africa", "Europe", "North America", "Latin America", "Middle East", "Asia-Pacific", "Global").forEach { reg ->
            assertTrue("Expected leads in region $reg", regionsFound.contains(reg))
        }
        batch.leads.forEach { lead ->
            assertTrue("Expected https:// URL for ${lead.organization}", lead.officialWebsite.startsWith("https://"))
        }
    }

    @Test
    fun `bots assign real named specialists and deduplicate existing leads`() {
        val squad2 = IlluminatedConnectRepository.squads.first { it.squadNumber == 2 }
        val firstBatch = LeadBotEngine.runLeadDiscoveryBot(region = "Africa", squadNumber = 2, maxLeads = 5)
        assertEquals(5, firstBatch.leads.size)
        firstBatch.leads.forEach { lead ->
            assertTrue("Bot ${lead.assignedBot} must belong to Squad 2", squad2.specialists.contains(lead.assignedBot))
        }

        val secondBatch = LeadBotEngine.runLeadDiscoveryBot(
            region = "Africa",
            squadNumber = 2,
            maxLeads = 5,
            existingOrganizationNames = firstBatch.leads.map { it.organization }.toSet(),
            existingWebsites = firstBatch.leads.map { it.officialWebsite }.toSet()
        )
        assertEquals(5, secondBatch.skippedDuplicates)
        val overlap = secondBatch.leads.map { it.organization }.intersect(firstBatch.leads.map { it.organization }.toSet())
        assertTrue("Second batch must not repeat already queued organizations", overlap.isEmpty())
    }

    @Test
    fun `crm conversion enforces pending consent and zero fabricated personal contacts`() {
        val batch = LeadBotEngine.runLeadDiscoveryBot(region = "Europe", squadNumber = 4, maxLeads = 1)
        val draft = batch.leads.first()
        val enquiry = LeadBotEngine.toCustomerEnquiry(draft)

        assertFalse("Bot-created lead must require explicit affirmative consent", enquiry.consentGiven)
        assertEquals("PENDING_CONSENT", enquiry.consentTimestamp)
        assertEquals("", enquiry.email)
        assertEquals("", enquiry.phone)
        assertEquals(CrmPipelineStage.NEW, enquiry.pipelineStage)
        assertTrue(enquiry.leadSource.contains(draft.assignedBot))
        assertTrue(enquiry.notes.contains(draft.officialWebsite))
    }

    @Test
    fun `n8n json export includes compliance tag and corporate attribution`() {
        val batch = LeadBotEngine.runLeadDiscoveryBot(region = "North America", squadNumber = 1, maxLeads = 3)
        val json = LeadBotEngine.buildCampaignJson(batch)
        assertTrue(json.contains(IlluminatedConnectRepository.COPYRIGHT_LINE))
        assertTrue(json.contains("POPIA_GDPR_PUBLIC_PORTALS_ONLY_NO_PERSONAL_DATA_SCRAPED"))
        assertTrue(json.contains("\"leadCount\": 3"))
        batch.leads.forEach { lead ->
            assertTrue(json.contains(lead.organization))
            assertTrue(json.contains(lead.assignedBot))
        }
    }
}
