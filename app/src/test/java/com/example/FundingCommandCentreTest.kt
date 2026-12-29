package com.example

import com.example.switchuniversal.data.ai.ForecastScenario
import com.example.switchuniversal.data.ai.FundingCommandCentre
import com.example.switchuniversal.data.ai.FundingExpenseAllocation
import com.example.switchuniversal.data.ai.FundingReadinessState
import com.example.switchuniversal.data.ai.FundingTrancheCode
import com.example.switchuniversal.data.ai.InvestorPipelineStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FundingCommandCentreTest {

    @Test
    fun `summary maintains exclusive attribution, tagline, R2_5M target not secured, and R0 received`() {
        assertEquals("© 2026 Switch Universal Connect Integrated (Pty) Ltd", FundingCommandCentre.COPYRIGHT)
        assertEquals("CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.", FundingCommandCentre.TAGLINE)
        assertEquals("TARGET_NOT_SECURED", FundingCommandCentre.FUNDING_STATUS)
        assertEquals(2_500_000L, FundingCommandCentre.TOTAL_TARGET_ZAR)
        assertEquals(0L, FundingCommandCentre.TOTAL_RECEIVED_ZAR)
        assertEquals(2_500_000L, FundingTrancheCode.entries.sumOf { it.targetZar })
        assertEquals(7, FundingReadinessState.entries.size)
        assertEquals(13, InvestorPipelineStage.entries.size)
        assertTrue(FundingCommandCentre.LAUNCH_PRIORITY_MARKETS.first().contains("Phoenix 4068"))
    }

    @Test
    fun `readiness transition blocks VERIFIED without evidenceRef and allows with document ref`() {
        val item = FundingCommandCentre.DEFAULT_READINESS_ITEMS.first { it.itemId == "sedfa-cipc" }

        val blocked = FundingCommandCentre.validateReadinessTransition(
            item = item,
            newState = FundingReadinessState.VERIFIED,
            evidenceRef = null
        )
        assertFalse(blocked.valid)
        assertEquals(422, blocked.statusCode)

        val shortRef = FundingCommandCentre.validateReadinessTransition(
            item = item,
            newState = FundingReadinessState.VERIFIED,
            evidenceRef = "ab"
        )
        assertFalse(shortRef.valid)
        assertEquals(422, shortRef.statusCode)

        val verified = FundingCommandCentre.validateReadinessTransition(
            item = item,
            newState = FundingReadinessState.VERIFIED,
            evidenceRef = "CIPC-COR14-2026-001"
        )
        assertTrue(verified.valid)
        assertEquals(200, verified.statusCode)
        assertEquals(FundingReadinessState.VERIFIED, verified.value?.state)
    }

    @Test
    fun `expense allocation blocks double-funding with 409 and enforces tranche caps`() {
        val registry = mutableMapOf<String, FundingExpenseAllocation>()

        val first = FundingCommandCentre.allocateExpenseLine(
            existing = registry,
            expenseLineId = "exp-pilot-001",
            description = "Phoenix 4068 Pilot CPE Batch",
            sourceTranche = FundingTrancheCode.EQUIPMENT_SPONSORSHIP,
            amountZar = 150_000L
        )
        assertTrue(first.valid)
        assertEquals(201, first.statusCode)
        val firstAlloc = first.value ?: error("Expected allocation")
        registry[firstAlloc.expenseLineId] = firstAlloc

        val dup = FundingCommandCentre.allocateExpenseLine(
            existing = registry,
            expenseLineId = "EXP-PILOT-001",
            description = "Duplicate claim",
            sourceTranche = FundingTrancheCode.PRIVATE_INVESTMENT,
            amountZar = 50_000L
        )
        assertFalse(dup.valid)
        assertEquals(409, dup.statusCode)
        assertTrue(dup.error!!.contains("DOUBLE_FUNDING_BLOCKED"))

        val overCap = FundingCommandCentre.allocateExpenseLine(
            existing = registry,
            expenseLineId = "EXP-PILOT-002",
            description = "Exceeds equipment cap",
            sourceTranche = FundingTrancheCode.EQUIPMENT_SPONSORSHIP,
            amountZar = 60_000L
        )
        assertFalse(overCap.valid)
        assertEquals(422, overCap.statusCode)
    }

    @Test
    fun `investor CRM prevents verbal interest being logged as committed and builds 18m PROJECTION`() {
        val badVerbal = FundingCommandCentre.validateInvestorLead(
            leadId = "INV-1",
            organization = "Angel Syndicate",
            stage = InvestorPipelineStage.MEETING_COMPLETED,
            targetTranche = FundingTrancheCode.PRIVATE_INVESTMENT,
            verbalInterestOnly = true,
            committedZar = 100_000L
        )
        assertFalse(badVerbal.valid)
        assertEquals(422, badVerbal.statusCode)

        val badStage = FundingCommandCentre.validateInvestorLead(
            leadId = "INV-2",
            organization = "Growth Fund",
            stage = InvestorPipelineStage.TERM_SHEET,
            targetTranche = FundingTrancheCode.PRIVATE_INVESTMENT,
            verbalInterestOnly = false,
            committedZar = 100_000L
        )
        assertFalse(badStage.valid)
        assertEquals(422, badStage.statusCode)

        val approved = FundingCommandCentre.validateInvestorLead(
            leadId = "INV-3",
            organization = "Verified Fund",
            stage = InvestorPipelineStage.APPROVED,
            targetTranche = FundingTrancheCode.PRIVATE_INVESTMENT,
            verbalInterestOnly = false,
            committedZar = 100_000L
        )
        assertTrue(approved.valid)
        assertNotNull(approved.value)

        val cons = FundingCommandCentre.build18MonthModel(ForecastScenario.CONSERVATIVE)
        val base = FundingCommandCentre.build18MonthModel(ForecastScenario.BASE)
        val upside = FundingCommandCentre.build18MonthModel(ForecastScenario.UPSIDE)
        assertEquals("PROJECTION", base.metricType)
        assertEquals("TARGET_NOT_SECURED", base.fundingStatus)
        assertEquals(18, base.months.size)
        assertTrue(cons.months.last().projectedRevenueZar < base.months.last().projectedRevenueZar)
        assertTrue(base.months.last().projectedRevenueZar < upside.months.last().projectedRevenueZar)
    }
}
