package com.example

import com.example.switchuniversal.data.ai.Pof1FabricEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Pof1FabricEngineTest {

    @Test
    fun `catalog and blueprints match POF-1 v2_0 pricing and exclusive attribution`() {
        assertEquals("© 2026 Switch Universal Connect Integrated (Pty) Ltd", Pof1FabricEngine.COPYRIGHT)
        assertEquals("CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.", Pof1FabricEngine.TAGLINE)
        assertEquals(195, Pof1FabricEngine.COVERAGE_ARCHITECTURE_COUNTRIES)
        assertEquals(3, Pof1FabricEngine.ODM_CATALOG.size)
        assertEquals(2_999L, Pof1FabricEngine.ODM_CATALOG.first { it.sku == "POF1-EDGE-MINI" }.priceZar)
        assertEquals(6_499L, Pof1FabricEngine.ODM_CATALOG.first { it.sku == "POF1-OMNI-PRO" }.priceZar)
        assertEquals(14_999L, Pof1FabricEngine.ODM_CATALOG.first { it.sku == "POF1-CARRIER-10G" }.priceZar)
        assertEquals(4, Pof1FabricEngine.ARCHITECTURE_BLUEPRINTS.size)
    }

    @Test
    fun `rf link planner computes realistic Phoenix to uMhlanga link and rejects bad coordinates`() {
        val link = Pof1FabricEngine.planRfLink(
            latA = -29.7014,
            lonA = 31.0110,
            elevAMeters = 95.0,
            latB = -29.7267,
            lonB = 31.0844,
            elevBMeters = 65.0,
            frequencyGhz = 60.0
        )
        assertTrue(link.valid)
        assertEquals("ESTIMATE", link.metricType)
        assertTrue(link.distanceKm in 7.0..8.5)
        assertTrue(link.azimuthAToBDeg in 105.0..120.0)
        assertTrue(link.fresnelF1MidpointMeters > 2.5)
        assertTrue(link.fsplDb > 140.0)

        val bad = Pof1FabricEngine.planRfLink(latA = 120.0, lonA = 31.0, latB = -29.7, lonB = 31.0)
        assertFalse(bad.valid)
        assertEquals(400, bad.statusCode)
    }

    @Test
    fun `regulatory geofencer maps ICASA, FCC, Ofcom, ETSI, ACMA, ISED and safe GLOBAL fallback`() {
        assertEquals("ICASA", Pof1FabricEngine.lookupRegulatoryGeofence("ZA").regulator)
        assertEquals("FCC", Pof1FabricEngine.lookupRegulatoryGeofence("US").regulator)
        assertEquals("Ofcom", Pof1FabricEngine.lookupRegulatoryGeofence("GB").regulator)
        assertEquals("ETSI", Pof1FabricEngine.lookupRegulatoryGeofence("EU").regulator)
        assertEquals("ACMA", Pof1FabricEngine.lookupRegulatoryGeofence("AU").regulator)
        assertEquals("ISED", Pof1FabricEngine.lookupRegulatoryGeofence("CA").regulator)
        val fallback = Pof1FabricEngine.lookupRegulatoryGeofence("ZZ")
        assertEquals("REQUIRES_LOCAL_TYPE_APPROVAL", fallback.regulator)
        assertFalse(fallback.preLicensedClaim)
        assertTrue(fallback.typeApprovalRequired)
    }

    @Test
    fun `ODM pre-order always stages HTTP 402 ESCROW_HOLD and rejects invalid SKUs`() {
        val order = Pof1FabricEngine.createOdmPreOrderEscrow("POF1-OMNI-PRO", quantity = 2, countryCode = "ZA")
        assertNotNull(order)
        assertEquals(402, order!!.httpStatus)
        assertEquals("ESCROW_HOLD", order.gateState)
        assertEquals(12_998L, order.totalZar)
        assertEquals("ICASA", order.regulator)
        assertEquals(32, order.auditHashSha256.length)

        assertNull(Pof1FabricEngine.createOdmPreOrderEscrow("UNKNOWN-SKU", quantity = 1))
        assertNull(Pof1FabricEngine.createOdmPreOrderEscrow("POF1-EDGE-MINI", quantity = 0))
    }
}
