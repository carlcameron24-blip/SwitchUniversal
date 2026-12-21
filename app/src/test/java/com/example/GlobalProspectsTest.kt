package com.example

import com.example.switchuniversal.data.repository.GlobalProspectRepository
import com.example.switchuniversal.data.repository.GlobalProspectStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalProspectsTest {

    @Test
    fun `verified directory contains 18 public corporate portals across 7 regions using https`() {
        val list = GlobalProspectRepository.initialProspects
        assertEquals(18, list.size)
        val regions = list.map { it.region }.toSet()
        assertEquals(7, regions.size)
        assertTrue(list.all { it.officialWebsite.startsWith("https://") })
        assertTrue(list.all { it.sourceType == "PUBLIC_CORPORATE_PORTAL" })
        assertTrue(list.all { it.stage == GlobalProspectStage.RESEARCHED_UNCONTACTED })
    }

    @Test
    fun `prospect stage cycles cleanly through compliance workflow`() {
        assertEquals(
            GlobalProspectStage.PORTAL_APPLICATION_SUBMITTED,
            GlobalProspectStage.RESEARCHED_UNCONTACTED.next()
        )
        assertEquals(
            GlobalProspectStage.ENGAGED_OPTED_IN,
            GlobalProspectStage.PORTAL_APPLICATION_SUBMITTED.next()
        )
        assertEquals(
            GlobalProspectStage.PARTNER_VERIFIED,
            GlobalProspectStage.ENGAGED_OPTED_IN.next()
        )
        assertEquals(
            GlobalProspectStage.RESEARCHED_UNCONTACTED,
            GlobalProspectStage.PARTNER_VERIFIED.next()
        )
    }
}
