package com.example

import com.example.switchuniversal.data.model.CrmPipelineStage
import com.example.switchuniversal.data.repository.GroupSectorEntity
import com.example.switchuniversal.data.repository.GroupSectorLeadBotEngine
import com.example.switchuniversal.data.repository.LeadBotEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupSectorLeadBotEngineTest {

    @Test
    fun `all-group swarm covers all 9 operating entities with https portals and preserves core 42 catalog`() {
        assertEquals(42, LeadBotEngine.totalCatalogSize)
        assertEquals(36, GroupSectorLeadBotEngine.totalSectorSeedCount)
        assertEquals(78, GroupSectorLeadBotEngine.totalCombinedGroupPortals)

        val batch = GroupSectorLeadBotEngine.runGroupSwarmBots(
            sector = GroupSectorEntity.ALL,
            region = "All",
            maxLeads = 18
        )
        assertEquals(18, batch.leads.size)
        // Round-robin interleaving guarantees every single one of the 9 entities receives 2 leads
        assertEquals(9, batch.sectorBreakdown.size)
        batch.sectorBreakdown.values.forEach { count -> assertEquals(2, count) }
        batch.leads.forEach { lead ->
            assertTrue("Expected https:// URL for ${lead.organization}", lead.officialWebsite.startsWith("https://"))
            assertEquals("PENDING_CONSENT", lead.consentStatus)
            assertEquals("ESTIMATE", lead.metricType)
        }
    }

    @Test
    fun `single-sector sweep and deduplication skip previously queued portals`() {
        val first = GroupSectorLeadBotEngine.runGroupSwarmBots(
            sector = GroupSectorEntity.SWITCH_CARE_BPO,
            maxLeads = 10
        )
        assertEquals(4, first.leads.size)

        val second = GroupSectorLeadBotEngine.runGroupSwarmBots(
            sector = GroupSectorEntity.SWITCH_CARE_BPO,
            maxLeads = 10,
            existingOrganizationNames = first.leads.map { it.organization }.toSet(),
            existingWebsites = first.leads.map { it.officialWebsite }.toSet()
        )
        assertEquals(4, second.skippedDuplicates)
        assertTrue(second.leads.isEmpty())
    }

    @Test
    fun `crm conversion enforces pending consent and zero scraped personal emails or phones`() {
        val batch = GroupSectorLeadBotEngine.runGroupSwarmBots(
            sector = GroupSectorEntity.SWITCH_WEALTH,
            maxLeads = 1
        )
        val enquiry = GroupSectorLeadBotEngine.toCustomerEnquiry(batch.leads.first())
        assertFalse(enquiry.consentGiven)
        assertEquals("PENDING_CONSENT", enquiry.consentTimestamp)
        assertEquals("", enquiry.email)
        assertEquals("", enquiry.phone)
        assertEquals(CrmPipelineStage.NEW, enquiry.pipelineStage)
    }

    @Test
    fun `n8n swarm json export contains copyright, schema, and compliance notice`() {
        val batch = GroupSectorLeadBotEngine.runGroupSwarmBots(
            sector = GroupSectorEntity.ALL,
            maxLeads = 9
        )
        val json = GroupSectorLeadBotEngine.buildSwarmCampaignJson(batch)
        assertTrue(json.contains(GroupSectorLeadBotEngine.COPYRIGHT))
        assertTrue(json.contains("switch-universal-group-swarm/v1"))
        assertTrue(json.contains("POPIA_GDPR_PUBLIC_PORTALS_ONLY_PENDING_CONSENT"))
        assertTrue(json.contains("\"leadCount\": 9"))
    }
}
