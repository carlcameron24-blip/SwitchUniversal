package com.example

import com.example.switchuniversal.data.ai.GeminiAiService
import com.example.switchuniversal.data.repository.LeadBotEngine
import com.example.switchuniversal.data.repository.SwitchRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiV45ComplianceTest {

    @Test
    fun `action tag parser extracts and strips tags cleanly before display`() {
        val raw = "Activated policy check [[ACTION:POLICY=ZA]] cleanly. [[ACTION:ESCROW_GATE=HTTP_402]] Done."
        val actions = GeminiAiService.extractActionTags(raw)
        val cleaned = GeminiAiService.stripActionTags(raw)

        assertEquals(2, actions.size)
        assertEquals("POLICY", actions[0].key)
        assertEquals("ZA", actions[0].value)
        assertEquals("ESCROW_GATE", actions[1].key)
        assertEquals("HTTP_402", actions[1].value)
        assertFalse("Cleaned text must not contain raw ACTION tags", cleaned.contains("[[ACTION:"))
        assertEquals("Activated policy check cleanly. Done.", cleaned)
    }

    @Test
    fun `lead bot catalog contains exactly 42 curated public https portals`() {
        assertEquals(42, LeadBotEngine.totalCatalogSize)
    }

    @Test
    fun `switchstage responses use V45 subscription model with no 80-20 revenue split`() {
        val response = SwitchRepository.generateAiAgentResponse("Tell me about SwitchStage creator plans")
        assertTrue(response.text.contains("R0"))
        assertTrue(response.text.contains("R299"))
        assertTrue(response.text.contains("R799"))
        assertTrue(response.text.contains("NO 80/20"))
    }
}
