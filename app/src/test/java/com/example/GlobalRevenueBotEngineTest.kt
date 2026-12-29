package com.example

import com.example.switchuniversal.data.ai.GlobalRevenueBotEngine
import com.example.switchuniversal.data.ai.WorldwideIspDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalRevenueBotEngineTest {

    @Test
    fun `catalog defines 42 bot roles, 18 industries, and 7-language opt-out keywords`() {
        assertEquals(42, GlobalRevenueBotEngine.TOTAL_BOT_ROLES)
        assertEquals(18, GlobalRevenueBotEngine.INDUSTRIES.size)
        assertEquals(7, GlobalRevenueBotEngine.OPT_OUT_KEYWORDS_7_LANG.size)
        assertEquals(18, GlobalRevenueBotEngine.INDUSTRIES.map { it.code }.toSet().size)
    }

    @Test
    fun `opportunity scoring and 7-continent matrix stay honest with PENDING_CONSENT and ACTUAL R0_00`() {
        val za = WorldwideIspDirectory.NODES.first { it.iso2 == "ZA" }
        val telco = GlobalRevenueBotEngine.INDUSTRIES.first { it.code == "TELECOM_ISP" }
        val scored = GlobalRevenueBotEngine.scoreOpportunity(za, telco, GlobalRevenueBotEngine.RealizationMode.BALANCED)

        assertTrue(scored.precisionScore in 80..100)
        assertFalse(scored.consentGiven)
        assertEquals("PENDING_CONSENT", scored.consentStatus)
        assertTrue(scored.humanApprovalRequired)
        assertEquals("BLOCKED", scored.autonomousFinancialActions)
        assertEquals("ESTIMATE", scored.metricType)
        assertEquals("ACTUAL R0.00", scored.settledRevenueBaseline)
        assertEquals(32, scored.auditDigestSha256.length)

        val cons = GlobalRevenueBotEngine.continentMatrix(GlobalRevenueBotEngine.RealizationMode.CONSERVATIVE)
        val grow = GlobalRevenueBotEngine.continentMatrix(GlobalRevenueBotEngine.RealizationMode.GROWTH)
        assertEquals(7, cons.size)
        assertEquals(196, cons.sumOf { it.regionalNodes })
        assertTrue(grow.sumOf { it.demandAdjustedEstZar } > cons.sumOf { it.demandAdjustedEstZar })

        val campaign = GlobalRevenueBotEngine.deployCampaign("ALL", "ALL", GlobalRevenueBotEngine.RealizationMode.BALANCED, 21)
        assertEquals(21, campaign.size)
        assertTrue(campaign.map { it.continentCode }.toSet().size >= 5)
        assertTrue(campaign.all { !it.consentGiven && it.autonomousFinancialActions == "BLOCKED" })
    }
}
