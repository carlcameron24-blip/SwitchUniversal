package com.example

import com.example.switchuniversal.data.ai.Pof1FabricEngine
import com.example.switchuniversal.data.ai.SignatureBondMode
import com.example.switchuniversal.data.ai.SignatureOutageScenario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Pof1SignatureBondTest {

    private val allBearers = Pof1FabricEngine.SIGNATURE_BEARERS.map { it.id }.toSet()

    @Test
    fun `catalog exposes 7 bearers and 6 built-in tools`() {
        assertEquals(7, Pof1FabricEngine.SIGNATURE_BEARERS.size)
        assertEquals(6, Pof1FabricEngine.SIGNATURE_BUILT_IN_TOOLS.size)
        assertTrue(allBearers.contains("FIBRE"))
        assertTrue(allBearers.contains("MMWAVE_60GHZ"))
        assertTrue(allBearers.contains("SOLAR_MESH_5_8"))
        assertTrue(allBearers.contains("SWITCHWAN_5G"))
        assertTrue(allBearers.contains("AETHER_SAT_ESIM"))
        assertTrue(allBearers.contains("SWITCH_LIFI"))
        assertTrue(allBearers.contains("USSD_CONTROL"))
    }

    @Test
    fun `CLEAR_SKY balanced omni-bond sums weights to 100 and keeps honest ESTIMATE flags`() {
        val result = Pof1FabricEngine.computeSignatureOmniBond(
            bearerIds = allBearers,
            mode = SignatureBondMode.BALANCED,
            scenario = SignatureOutageScenario.CLEAR_SKY,
            countryCode = "ZA"
        )
        assertNotNull(result)
        val r = checkNotNull(result)
        assertEquals("ESTIMATE", r.metricType)
        assertTrue(r.typeApprovalRequired)
        assertFalse(r.preLicensedClaim)
        assertTrue(r.offlineUssdReachable)
        assertEquals("ICASA", r.regulator)
        assertEquals(2400, r.rawSumMbps)
        assertEquals(100, r.bearers.sumOf { it.steeringWeightPct })
        assertTrue(r.parallelAvailabilityPct >= 99.99)
        assertEquals(32, r.profileDigestSha256.length)
    }

    @Test
    fun `outage scenarios degrade and steer traffic accurately`() {
        val fibreCut = checkNotNull(
            Pof1FabricEngine.computeSignatureOmniBond(
                allBearers, SignatureBondMode.ZERO_DOWNTIME_BPO, SignatureOutageScenario.FIBRE_CUT, "US"
            )
        )
        val fcFibre = fibreCut.bearers.first { it.id == "FIBRE" }
        assertEquals("OFFLINE", fcFibre.status)
        assertEquals(0, fcFibre.steeringWeightPct)
        assertEquals(100, fibreCut.bearers.sumOf { it.steeringWeightPct })
        assertEquals("FCC", fibreCut.regulator)

        val rain = checkNotNull(
            Pof1FabricEngine.computeSignatureOmniBond(
                allBearers, SignatureBondMode.STORM_RESILIENCE, SignatureOutageScenario.HEAVY_RAIN_60GHZ, "GB"
            )
        )
        val mm = rain.bearers.first { it.id == "MMWAVE_60GHZ" }
        assertEquals("DEGRADED", mm.status)
        assertEquals(200, mm.effectiveMbps)
        assertEquals(16, rain.xorFecOverheadPct)

        val power = checkNotNull(
            Pof1FabricEngine.computeSignatureOmniBond(
                allBearers, SignatureBondMode.OFF_GRID_SOLAR, SignatureOutageScenario.POWER_OUTAGE, "ZA"
            )
        )
        assertEquals("OFFLINE", power.bearers.first { it.id == "FIBRE" }.status)
        assertEquals("OFFLINE", power.bearers.first { it.id == "MMWAVE_60GHZ" }.status)
        assertEquals("OFFLINE", power.bearers.first { it.id == "SWITCH_LIFI" }.status)
        assertEquals("ACTIVE", power.bearers.first { it.id == "SOLAR_MESH_5_8" }.status)
        assertEquals("ACTIVE", power.bearers.first { it.id == "AETHER_SAT_ESIM" }.status)
        assertEquals("CONTROL_PLANE", power.bearers.first { it.id == "USSD_CONTROL" }.status)
        assertEquals(100, power.bearers.sumOf { it.steeringWeightPct })

        val cong = checkNotNull(
            Pof1FabricEngine.computeSignatureOmniBond(
                allBearers, SignatureBondMode.LOW_LATENCY, SignatureOutageScenario.MOBILE_CONGESTION, "ZZ"
            )
        )
        val wan = cong.bearers.first { it.id == "SWITCHWAN_5G" }
        assertEquals("DEGRADED", wan.status)
        assertEquals(68, wan.effectiveRttMs)
        assertTrue(cong.typeApprovalRequired)
        assertFalse(cong.preLicensedClaim)
    }

    @Test
    fun `empty or unknown bearer set returns null`() {
        assertNull(Pof1FabricEngine.computeSignatureOmniBond(emptySet()))
        assertNull(Pof1FabricEngine.computeSignatureOmniBond(setOf("UNKNOWN")))
    }
}
