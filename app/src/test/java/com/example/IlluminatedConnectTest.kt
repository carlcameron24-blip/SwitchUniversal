package com.example

import com.example.switchuniversal.data.repository.IlluminatedConnectRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class IlluminatedConnectTest {

    @Test
    fun `repository contains exact 60 unique specialists across 6 squads of 10`() {
        assertEquals(6, IlluminatedConnectRepository.squads.size)
        IlluminatedConnectRepository.squads.forEach { squad ->
            assertEquals(10, squad.specialists.size)
        }
        val all = IlluminatedConnectRepository.allSpecialists
        assertEquals(60, all.size)
        assertEquals(60, all.toSet().size)
        assertTrue(all.contains("Thabo"))
        assertTrue(all.contains("Zanele"))
        assertTrue(all.contains("Atlas"))
        assertTrue(all.contains("Aura"))
        assertTrue(all.contains("Blaze"))
        assertTrue(all.contains("Volt"))
        assertTrue(all.contains("Shield"))
    }

    @Test
    fun `repository contains 12 OS engines, 4 BPO pods, 9 LiFi tiers, and 3 bundles`() {
        assertEquals(12, IlluminatedConnectRepository.osEngines.size)
        assertEquals(4, IlluminatedConnectRepository.bpoPods.size)
        assertEquals(9, IlluminatedConnectRepository.solarLiFiTiers.size)
        assertEquals(3, IlluminatedConnectRepository.osBundles.size)
    }

    @Test
    fun `tokenomics split sums to exactly 100 percent`() {
        val total = IlluminatedConnectRepository.tokenomicsSplits.sumOf { it.percent }
        assertEquals(100, total)
        assertEquals(5, IlluminatedConnectRepository.additionalTreasuryStreams.size)
    }

    @Test
    fun `exported n8n 60-bot workflow contains all 60 specialist names`() {
        val candidates = listOf(
            File("../public/illuminated_connect/IlluminatedConnect_60Bot_Orchestrator.json"),
            File("public/illuminated_connect/IlluminatedConnect_60Bot_Orchestrator.json")
        )
        val file = candidates.firstOrNull { it.exists() }
        assertTrue("Expected IlluminatedConnect_60Bot_Orchestrator.json to exist", file != null)
        val text = file!!.readText()
        assertTrue("Expected totalNamedBots: 60", text.contains("\"totalNamedBots\": 60"))
        IlluminatedConnectRepository.allSpecialists.forEach { name ->
            assertTrue("Missing bot $name in n8n workflow", text.contains("\\\"$name\\\""))
        }
        assertTrue(text.contains("Zero-Cost Budget Guard"))
        assertTrue(text.contains("Chatwoot Inbound Webhook"))
        assertTrue(text.contains("Qdrant Optional Vector Memory Hook"))
    }
}
