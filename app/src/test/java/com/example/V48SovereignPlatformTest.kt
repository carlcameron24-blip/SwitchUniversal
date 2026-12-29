package com.example

import com.example.switchuniversal.data.ai.V48LedgerLine
import com.example.switchuniversal.data.ai.V48MetricType
import com.example.switchuniversal.data.ai.V48SovereignPlatform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V48SovereignPlatformTest {

    @Test
    fun `platform registers 18 systems, 11 demand-gated products, and 12 AI teams`() {
        assertEquals(18, V48SovereignPlatform.SOVEREIGN_SYSTEMS.size)
        assertEquals(11, V48SovereignPlatform.REVENUE_PRODUCTS.size)
        assertEquals(12, V48SovereignPlatform.AI_WORKFORCE_TEAMS.size)
        V48SovereignPlatform.REVENUE_PRODUCTS.forEach {
            assertFalse("${it.productCode} must stay gated until demand validated", it.purchasablePublicly)
        }
    }

    @Test
    fun `ai workforce enforces human approval gate, allowlists, and budget ceilings`() {
        val blocked = V48SovereignPlatform.evaluateAgentTask("FINANCE", "TRANSFER_FUNDS", "check_ledger_balance", 1.0)
        assertFalse(blocked.allowedToQueue)
        assertEquals(403, blocked.statusCode)
        assertEquals("BLOCKED_HUMAN_APPROVAL", blocked.status)

        val badTool = V48SovereignPlatform.evaluateAgentTask("SALES", "DISCOVER_LEADS", "verify_firmware", 1.0)
        assertFalse(badTool.allowedToQueue)
        assertEquals(403, badTool.statusCode)

        val overBudget = V48SovereignPlatform.evaluateAgentTask("FINANCE", "CHECK_MARGIN", "compute_unit_economics", 99.0)
        assertFalse(overBudget.allowedToQueue)
        assertEquals(429, overBudget.statusCode)

        val ok = V48SovereignPlatform.evaluateAgentTask("SEC", "AUDIT_POSTURE", "generate_sbom", 2.5)
        assertTrue(ok.allowedToQueue)
        assertEquals(202, ok.statusCode)
    }

    @Test
    fun `double-entry ledger blocks unbalanced journals and missing ACTUAL provider evidence`() {
        val missingProof = V48SovereignPlatform.validateJournalEntry(
            entityCode = "SWITCH_CORE",
            metricType = V48MetricType.ACTUAL,
            providerEvidenceRef = null,
            lines = listOf(
                V48LedgerLine("ASSET_CASH_ZAR", true, 49900, 0),
                V48LedgerLine("REV_FIBRE", true, 0, 49900)
            )
        )
        assertFalse(missingProof.valid)
        assertEquals(422, missingProof.statusCode)

        val unbalanced = V48SovereignPlatform.validateJournalEntry(
            entityCode = "SWITCH_CORE",
            metricType = V48MetricType.SIMULATED,
            providerEvidenceRef = null,
            lines = listOf(
                V48LedgerLine("ASSET_CASH_ZAR", true, 50000, 0),
                V48LedgerLine("REV_FIBRE", true, 0, 49900)
            )
        )
        assertFalse(unbalanced.valid)
        assertEquals(400, unbalanced.statusCode)

        val balanced = V48SovereignPlatform.validateJournalEntry(
            entityCode = "SWITCH_CORE",
            metricType = V48MetricType.ACTUAL,
            providerEvidenceRef = "PAYFAST-TXN-123456",
            lines = listOf(
                V48LedgerLine("ASSET_CASH_ZAR", true, 49900, 0),
                V48LedgerLine("REV_FIBRE", true, 0, 49900)
            )
        )
        assertTrue(balanced.valid)
        assertEquals(201, balanced.statusCode)
        assertEquals(49900L, balanced.totalCents)
        assertEquals(64, balanced.auditHashSha256.length)
    }
}
