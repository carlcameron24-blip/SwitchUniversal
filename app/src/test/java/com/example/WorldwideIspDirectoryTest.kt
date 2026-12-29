package com.example

import com.example.switchuniversal.data.ai.SignatureOutageScenario
import com.example.switchuniversal.data.ai.WorldwideIspDirectory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldwideIspDirectoryTest {

    @Test
    fun `directory covers all 195 UN sovereign countries plus Antarctica across 7 continents with zero duplicates`() {
        assertEquals(7, WorldwideIspDirectory.continentCount)
        assertEquals(195, WorldwideIspDirectory.sovereignCount)
        assertEquals(196, WorldwideIspDirectory.NODES.size)
        assertEquals(196, WorldwideIspDirectory.NODES.map { it.iso2 }.toSet().size)

        val byContinent = WorldwideIspDirectory.NODES.groupingBy { it.continentCode }.eachCount()
        assertEquals(54, byContinent["AF"])
        assertEquals(48, byContinent["AS"])
        assertEquals(44, byContinent["EU"])
        assertEquals(23, byContinent["NA"])
        assertEquals(14, byContinent["OC"])
        assertEquals(12, byContinent["SA"])
        assertEquals(1, byContinent["AQ"])

        assertTrue(WorldwideIspDirectory.NODES.all { it.typeApprovalRequired && !it.preLicensedClaim })
    }

    @Test
    fun `filtering and country omni-bond calculation work across continents including Antarctica`() {
        val zaHits = WorldwideIspDirectory.filterNodes("AF", "ICASA")
        assertEquals(1, zaHits.size)
        assertEquals("ZA", zaHits.first().iso2)

        val zaBond = checkNotNull(
            WorldwideIspDirectory.computeCountryBond(zaHits.first(), SignatureOutageScenario.CLEAR_SKY)
        )
        assertEquals(100, zaBond.bearers.sumOf { it.steeringWeightPct })
        assertTrue(zaBond.typeApprovalRequired)
        assertFalse(zaBond.preLicensedClaim)

        val aqNode = WorldwideIspDirectory.NODES.first { it.iso2 == "AQ" }
        assertFalse(aqNode.sovereign)
        assertEquals("TREATY_RESEARCH_BLUEPRINT", aqNode.statusLabel)
        assertEquals("ANTARCTIC_TREATY_SYSTEM", aqNode.regulator)
        val aqBond = WorldwideIspDirectory.computeCountryBond(aqNode)
        assertNotNull(aqBond)
        assertEquals(3, aqBond!!.bearers.size)
        assertEquals(100, aqBond.bearers.sumOf { it.steeringWeightPct })
    }
}
