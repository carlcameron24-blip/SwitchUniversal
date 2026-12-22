package com.example

import com.example.switchuniversal.data.repository.SovereignComplianceCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SovereignComplianceTest {

    @Test
    fun `country policy resolver maps EU members and global fallback accurately`() {
        assertEquals("ZA", SovereignComplianceCatalog.resolveCountryPolicy("za").code)
        assertTrue(SovereignComplianceCatalog.resolveCountryPolicy("ZA").privacyLaw.contains("POPIA"))
        assertEquals("EU", SovereignComplianceCatalog.resolveCountryPolicy("DE").code)
        assertEquals("EU", SovereignComplianceCatalog.resolveCountryPolicy("fr").code)
        assertEquals("EU", SovereignComplianceCatalog.resolveCountryPolicy("PT").code)
        assertEquals("BR", SovereignComplianceCatalog.resolveCountryPolicy("BR").code)
        assertTrue(SovereignComplianceCatalog.resolveCountryPolicy("BR").aiDisclosure.contains("LGPD"))
        assertEquals("GLOBAL", SovereignComplianceCatalog.resolveCountryPolicy("ZZ").code)
    }

    @Test
    fun `service catalog contains all 17 sovereign SKUs with upfront deposits`() {
        assertEquals(17, SovereignComplianceCatalog.serviceCatalog.size)
        SovereignComplianceCatalog.serviceCatalog.forEach { sku ->
            assertTrue("Expected positive monthly price for ${sku.sku}", sku.monthlyZar > 0)
            assertTrue("Expected positive upfront deposit for ${sku.sku}", sku.upfrontZar > 0)
        }
    }

    @Test
    fun `escrow activation gate enforces upfront settlement and pilot mandate token`() {
        val hold = SovereignComplianceCatalog.evaluateEscrowActivation(
            planSku = "STARTUP_BPO_POD",
            countryCode = "ZA",
            settledUpfrontZar = 500.0
        )
        assertFalse(hold.activated)
        assertEquals("ESCROW_HOLD", hold.status)

        val needMandate = SovereignComplianceCatalog.evaluateEscrowActivation(
            planSku = "STARTUP_BPO_POD",
            countryCode = "GB",
            settledUpfrontZar = 1499.0,
            isUnlimited7DayPilot = true,
            mandateToken = ""
        )
        assertFalse(needMandate.activated)
        assertEquals("MANDATE_REQUIRED", needMandate.status)

        val ok = SovereignComplianceCatalog.evaluateEscrowActivation(
            planSku = "IC_TESLA_DESK_VENUE",
            countryCode = "ZA",
            settledUpfrontZar = 550.0
        )
        assertTrue(ok.activated)
        assertEquals("ACTIVATED", ok.status)
    }

    @Test
    fun `opt-out keyword detection and sha256 hashing work across languages`() {
        assertTrue(SovereignComplianceCatalog.isOptOutMessage("Please STOP messaging me"))
        assertTrue(SovereignComplianceCatalog.isOptOutMessage("pare agora"))
        assertTrue(SovereignComplianceCatalog.isOptOutMessage("arreter"))
        assertTrue(SovereignComplianceCatalog.isOptOutMessage("stopp"))
        assertFalse(SovereignComplianceCatalog.isOptOutMessage("Tell me about pricing"))
        assertEquals(64, SovereignComplianceCatalog.hashContactSha256("test@example.com").length)
    }
}
