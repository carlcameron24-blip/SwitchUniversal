package com.example

import com.example.switchuniversal.data.ai.V47FirmwareManifestInput
import com.example.switchuniversal.data.ai.V47MaturityLabel
import com.example.switchuniversal.data.ai.V47SecurityCheckInput
import com.example.switchuniversal.data.ai.V47SovereignEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V47SovereignEngineTest {

    @Test
    fun `all 6 sector blueprints carry honest maturity labels and exclusive copyright`() {
        val bps = V47SovereignEngine.SECTOR_BLUEPRINTS
        assertEquals(6, bps.size)
        assertTrue(bps.any { it.maturity == V47MaturityLabel.LIVE_IN_APP })
        assertTrue(bps.any { it.maturity == V47MaturityLabel.BLUEPRINT })
        assertTrue(bps.any { it.maturity == V47MaturityLabel.CONCEPTUAL_RD })
        bps.forEach { bp ->
            assertTrue(bp.customerBenefits.isNotEmpty())
            assertTrue(bp.softwareStack.isNotBlank())
            assertTrue(bp.firmwareSpec.isNotBlank())
            assertTrue(bp.securityControls.isNotEmpty())
            assertTrue(bp.honestStatusNote.isNotBlank())
        }
        assertEquals("ACTUAL R0.00", V47SovereignEngine.BASELINE_ACTUAL_REVENUE_LABEL)
        assertEquals("© 2026 Switch Universal Connect Integrated (Pty) Ltd", V47SovereignEngine.COPYRIGHT)
    }

    @Test
    fun `firmware manifest verifier validates signed SHA-256 digest and blocks anti-rollback downgrade`() {
        val payloadHash = V47SovereignEngine.sha256Hex("SWITCHOS-CPE-4.7.0")
        val valid = V47SovereignEngine.verifyFirmwareManifest(
            V47FirmwareManifestInput(
                deviceFamily = "switchos_cpe_lifi",
                version = "4.7.0",
                versionCode = 4700,
                minAntiRollbackCode = 4600,
                payloadSha256Hex = payloadHash
            )
        )
        assertTrue(valid.verified)
        assertEquals(200, valid.statusCode)
        assertEquals("SWITCHOS_CPE_LIFI", valid.deviceFamily)
        assertEquals(64, valid.canonicalSha256.length)
        assertEquals(32, valid.canonicalSha512Prefix.length)

        val reVerifiedWithDigest = V47SovereignEngine.verifyFirmwareManifest(
            V47FirmwareManifestInput(
                deviceFamily = "SWITCHOS_CPE_LIFI",
                version = "4.7.0",
                versionCode = 4700,
                minAntiRollbackCode = 4600,
                payloadSha256Hex = payloadHash,
                expectedManifestSha256Hex = valid.canonicalSha256
            )
        )
        assertTrue(reVerifiedWithDigest.verified)

        val tampered = V47SovereignEngine.verifyFirmwareManifest(
            V47FirmwareManifestInput(
                deviceFamily = "SWITCHOS_CPE_LIFI",
                version = "4.7.0",
                versionCode = 4700,
                minAntiRollbackCode = 4600,
                payloadSha256Hex = payloadHash,
                expectedManifestSha256Hex = "0".repeat(64)
            )
        )
        assertFalse(tampered.verified)
        assertFalse(tampered.signatureDigestPassed)
        assertEquals(409, tampered.statusCode)

        val rollback = V47SovereignEngine.verifyFirmwareManifest(
            V47FirmwareManifestInput(
                deviceFamily = "SWITCHOS_CPE_LIFI",
                version = "4.5.9",
                versionCode = 4590,
                minAntiRollbackCode = 4600,
                payloadSha256Hex = payloadHash
            )
        )
        assertFalse(rollback.verified)
        assertFalse(rollback.antiRollbackPassed)
        assertEquals(409, rollback.statusCode)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `firmware manifest verifier rejects malformed semver`() {
        V47SovereignEngine.verifyFirmwareManifest(
            V47FirmwareManifestInput(
                deviceFamily = "SWITCHOS",
                version = "invalid",
                versionCode = 100,
                minAntiRollbackCode = 10,
                payloadSha256Hex = "a".repeat(64)
            )
        )
    }

    @Test
    fun `security posture auditor scores all 8 controls accurately`() {
        val full = V47SovereignEngine.auditSecurityPosture(V47SecurityCheckInput())
        assertEquals(100, full.score)
        assertEquals(100, full.maxScore)
        assertEquals("A+ HARDENED", full.grade)
        assertEquals(8, full.passedCount)

        val degraded = V47SovereignEngine.auditSecurityPosture(
            V47SecurityCheckInput(
                webhookSigningEnabled = false,
                zeroClientApiKeysEnforced = false,
                firmwareAntiRollbackEnabled = false
            )
        )
        assertEquals(60, degraded.score)
        assertEquals("C ACTION REQUIRED", degraded.grade)
        assertEquals(5, degraded.passedCount)
    }

    @Test
    fun `household savings estimator calculates transparent year 1 estimate with and without guard`() {
        val withGuard = V47SovereignEngine.estimateHouseholdSavings(1299.0, includeSwitchGuard = true)
        assertEquals("ESTIMATE", withGuard.metricType)
        assertEquals(598.0, withGuard.switchPostPromoMonthlyZar, 0.01)
        assertEquals(348.5, withGuard.switchYearOneMonthlyAvgZar, 0.01)
        assertEquals(11406.0, withGuard.estimatedYearOneTotalSavingsZar, 0.01)

        val withoutGuard = V47SovereignEngine.estimateHouseholdSavings(1000.0, includeSwitchGuard = false)
        assertEquals(499.0, withoutGuard.switchPostPromoMonthlyZar, 0.01)
        assertEquals(249.5, withoutGuard.switchYearOneMonthlyAvgZar, 0.01)
        assertEquals(9006.0, withoutGuard.estimatedYearOneTotalSavingsZar, 0.01)
    }

    @Test
    fun `jurisdiction profiles return localized policies and fall back to GLOBAL`() {
        assertEquals("POPIA Sec 69", V47SovereignEngine.getJurisdictionProfile("za").privacyLaw)
        assertEquals("EU GDPR", V47SovereignEngine.getJurisdictionProfile("EU").privacyLaw)
        assertEquals("GLOBAL", V47SovereignEngine.getJurisdictionProfile("ZZ").code)
        assertEquals(7, V47SovereignEngine.getJurisdictionProfile("BR").optOutWordsCount)
    }
}
