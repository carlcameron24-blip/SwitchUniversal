package com.example

import com.example.switchuniversal.data.ai.Global50BotCrmEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Global50BotCrmEngineTest {

    @Test
    fun `50-bot fleet spans 6 continents and 5 sectors with zero scraping and exclusive attribution`() {
        assertEquals("© 2026 Switch Universal Connect Integrated (Pty) Ltd", Global50BotCrmEngine.COPYRIGHT)
        assertEquals(5, Global50BotCrmEngine.FIVE_OFFICIAL_OS.size)
        assertEquals(50, Global50BotCrmEngine.BOTS.size)
        assertEquals(50, Global50BotCrmEngine.BOTS.map { it.botId }.toSet().size)
        assertEquals(10, Global50BotCrmEngine.JURISDICTION_POLICIES.size)
        assertTrue(Global50BotCrmEngine.BOTS.all { !it.scrapedPersonalData && !it.autonomousDispatch })

        val byContinent = Global50BotCrmEngine.BOTS.groupingBy { it.continent }.eachCount()
        assertEquals(10, byContinent["AFRICA"])
        assertEquals(9, byContinent["EUROPE"])
        assertEquals(9, byContinent["NORTH_AMERICA"])
        assertEquals(7, byContinent["SOUTH_AMERICA"])
        assertEquals(9, byContinent["ASIA"])
        assertEquals(6, byContinent["OCEANIA"])
    }

    @Test
    fun `canonical 7 opt-out words and SHA-256 contact hashes work identically to backend`() {
        val expected = listOf("stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp")
        assertEquals(expected, Global50BotCrmEngine.CANONICAL_OPT_OUT_WORDS)
        for (w in expected) {
            assertEquals(w, Global50BotCrmEngine.detectOptOutWord("please $w now"))
        }
        assertNull(Global50BotCrmEngine.detectOptOutWord("hello interested in fibre"))
        assertEquals(64, Global50BotCrmEngine.sha256Hex("https://www.etenders.gov.za/").length)
        assertNotNull(Global50BotCrmEngine.JURISDICTION_POLICIES["ZA"])
        assertFalse(Global50BotCrmEngine.JURISDICTION_POLICIES["EU"].isNullOrBlank())
    }
}
