package com.example

import com.example.switchuniversal.data.ai.V70SuperMaximumEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V70SuperMaximumEngineTest {

    @Test
    fun `exposes 6 firmware, 6 software, 6 hardware, 9 isolated subsidiaries, and ACTUAL R0 baseline`() {
        assertEquals("V70_SUPER_MAXIMUM", V70SuperMaximumEngine.VERSION)
        assertEquals("ACTUAL R0.00", V70SuperMaximumEngine.BASELINE_REVENUE)
        assertEquals("DRY_RUN_ONLY", V70SuperMaximumEngine.EXECUTION_MODE)
        assertEquals(150, V70SuperMaximumEngine.TOTAL_BOT_BLUEPRINTS)
        assertEquals(6, V70SuperMaximumEngine.firmwareBlueprints.size)
        assertEquals(6, V70SuperMaximumEngine.softwarePlanes.size)
        assertEquals(6, V70SuperMaximumEngine.hardwarePlatforms.size)
        assertEquals(9, V70SuperMaximumEngine.subsidiaryUpgrades.size)
        assertTrue(V70SuperMaximumEngine.subsidiaryUpgrades.all { it.storefrontIsolated && it.nonCustodial })
        assertTrue(V70SuperMaximumEngine.hardwarePlatforms.all { it.stockStatus == "PRE_ORDER_NOT_IN_STOCK" && !it.preLicensedClaim && it.typeApprovalRequired })
    }

    @Test
    fun `computes honest 400G capacity and rejects unknown sku`() {
        val ok = V70SuperMaximumEngine.evaluateCapacityProfile(
            hardwareSku = "POF1-CORE-400G-DWDM",
            nodeCount = 4,
            uplinkRedundancy = 3,
            solarBackupHours = 48.0,
            regionCount = 3
        )
        assertTrue(ok.valid)
        assertEquals(1600, ok.rawFabricGbps)
        assertEquals(1344.0, ok.effectiveBondedGbps, 0.01)
        assertEquals(0L, ok.founderOutOfPocketCapexZar)
        assertEquals(1_540_000L, ok.odmEscrowDepositZar)
        assertEquals(240, ok.telemetryEventsPerSec)

        val bad = V70SuperMaximumEngine.evaluateCapacityProfile("INVALID-SKU", 1)
        assertFalse(bad.valid)
    }

    @Test
    fun `blocks firmware downgrades and verifies valid sha256 digest`() {
        val ok = V70SuperMaximumEngine.verifyFirmwareAntiRollback("7.0.1", "7.0.0", "payload-v7")
        assertTrue(ok.valid)
        assertTrue(ok.antiRollbackPassed)
        assertEquals("MANIFEST_INTEGRITY_VERIFIED_DRY_RUN", ok.gateState)

        val downgrade = V70SuperMaximumEngine.verifyFirmwareAntiRollback("6.9.9", "7.0.0", "payload-v7")
        assertTrue(downgrade.valid)
        assertFalse(downgrade.antiRollbackPassed)
        assertEquals("ANTI_ROLLBACK_VERSION_DOWNGRADE_BLOCKED", downgrade.gateState)

        val mismatch = V70SuperMaximumEngine.verifyFirmwareAntiRollback("7.0.1", "7.0.0", "payload-v7", "0".repeat(64))
        assertTrue(mismatch.valid)
        assertFalse(mismatch.digestMatched)
        assertEquals("CHECKSUM_MISMATCH_BLOCKED", mismatch.gateState)
    }
}
