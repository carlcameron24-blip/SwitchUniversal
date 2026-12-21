package com.example

import com.example.switchuniversal.data.model.AetherCurrency
import com.example.switchuniversal.data.model.AetherSimulationInput
import com.example.switchuniversal.data.repository.AetherAutopilotRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherAutopilotTest {

    @Test
    fun `autopilot engine exposes 18 automated revenue streams across 6 categories`() {
        val streams = AetherAutopilotRepository.revenueStreams
        assertEquals(18, streams.size)
        val categories = streams.map { it.category }.toSet()
        assertEquals(6, categories.size)
    }

    @Test
    fun `simulation calculates accurate ARR ARPU and preserves R0 actual settled`() {
        val input = AetherSimulationInput(
            activeSubscribers = 10000,
            avgUtilitySpendZar = 1500.0,
            b2bTenants = 25,
            activePartners = 120,
            fastTvDailyHours = 2.5
        )
        val resZar = AetherAutopilotRepository.simulate(input, AetherCurrency.ZAR)
        assertEquals(18, resZar.streams.size)
        assertEquals(0.0, resZar.actualSettledZar, 0.001)
        assertEquals(resZar.projectedMrrZar * 12.0, resZar.projectedArrZar, 0.2)
        assertTrue(resZar.blendedGrossMarginPct in 35.0..95.0)
        assertTrue(resZar.blendedArpuZar > 0.0)
        assertTrue(resZar.streams.all { it.metricLabel == "PROJECTION" })

        val resUsd = AetherAutopilotRepository.simulate(input, AetherCurrency.USD)
        assertTrue(resUsd.projectedMrrDisplay < resZar.projectedMrrZar)
    }

    @Test
    fun `scaling subscribers increases projected MRR proportionally`() {
        val small = AetherAutopilotRepository.simulate(AetherSimulationInput(activeSubscribers = 250), AetherCurrency.ZAR)
        val large = AetherAutopilotRepository.simulate(AetherSimulationInput(activeSubscribers = 50000), AetherCurrency.ZAR)
        assertTrue(large.projectedMrrZar > small.projectedMrrZar * 10)
    }

    @Test
    fun `default playbooks contain 9 rules and dry-run only evaluates enabled ones`() {
        val playbooks = AetherAutopilotRepository.defaultPlaybooks
        assertEquals(9, playbooks.size)
        val enabledCount = playbooks.count { it.isEnabled }
        val results = AetherAutopilotRepository.evaluatePlaybooksDryRun(playbooks)
        assertEquals(enabledCount, results.size)
        assertTrue(results.all { it.executionMode == "DRY_RUN_ONLY" })
    }

    @Test
    fun `12-month forecast orders Conservative Base Hypergrowth and preserves R0 actual`() {
        val forecast = AetherAutopilotRepository.forecast12Months(AetherSimulationInput(activeSubscribers = 2500), AetherCurrency.GBP)
        assertEquals(3, forecast.scenarios.size)
        assertEquals(0.0, forecast.actualSettledZar, 0.001)
        val cons = forecast.scenarios[0]
        val base = forecast.scenarios[1]
        val hyper = forecast.scenarios[2]
        assertEquals(12, cons.points.size)
        assertTrue(hyper.month12MrrZar > base.month12MrrZar)
        assertTrue(base.month12MrrZar > cons.month12MrrZar)
        assertTrue(hyper.cumulative12mDisplay < hyper.cumulative12mZar)
    }

    @Test
    fun `readiness report accounts for all 18 streams and 9 playbooks`() {
        val report = AetherAutopilotRepository.buildReadinessReport(AetherAutopilotRepository.defaultPlaybooks)
        assertEquals(18, report.totalStreams)
        assertEquals(18, report.adapterReadyCount + report.blockedCredentialsCount + report.architectureSpecCount)
        assertEquals(9, report.totalPlaybooksCount)
        assertEquals(0.0, report.actualSettledZar, 0.001)
        assertTrue(report.readinessScorePct in 0.0..100.0)
    }

    @Test
    fun `net P&L deducts marketing regulatory and infra reserves from demand-adjusted gross profit`() {
        val simInput = AetherSimulationInput(activeSubscribers = 2500, avgUtilitySpendZar = 1200.0, b2bTenants = 12, activePartners = 60, fastTvDailyHours = 2.2)
        val pnlInput = com.example.switchuniversal.data.model.AetherPnlInput(
            demandRealizationPct = 65.0,
            monthlyMarketingSpendZar = 180000.0,
            blendedCacZar = 420.0,
            monthlyChurnPct = 2.5,
            includeGlobalRegReserve = true
        )
        val pnl = AetherAutopilotRepository.computePnl(simInput, pnlInput, AetherCurrency.ZAR)
        assertEquals(0.0, pnl.actualSettledZar, 0.001)
        assertTrue(pnl.demandAdjustedMrrZar < pnl.grossCapacityMrrZar)
        assertTrue(pnl.totalRegulatoryComplianceZar > 70000.0)
        assertTrue(pnl.totalInfraOpsZar > 50000.0)
        assertEquals(9, pnl.costLines.size)
        assertTrue(pnl.netOperatingProfitZar < pnl.demandAdjustedGrossProfitZar)
        assertTrue(pnl.ltvToCacRatio > 0.0)
        assertTrue(pnl.breakEvenSubscribers > 0)
    }
}


