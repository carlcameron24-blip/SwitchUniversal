package com.example

import com.example.switchuniversal.data.ai.V60MasterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V60MasterEngineTest {

    @Test
    fun `V60 catalog preserves 6 programs, 36 streams, 115 bots, 4 optical tiers and honest baseline`() {
        assertEquals("© 2026 Switch Universal Connect Integrated (Pty) Ltd", V60MasterEngine.COPYRIGHT)
        assertEquals("ACTUAL R0.00", V60MasterEngine.BASELINE_REVENUE)
        assertEquals("R2,500,000 TARGET_NOT_SECURED", V60MasterEngine.FUNDING_TARGET)
        assertEquals(6, V60MasterEngine.programs.size)
        assertEquals(36, V60MasterEngine.revenueStreams36.size)
        assertEquals("STR-01", V60MasterEngine.revenueStreams36.first().id)
        assertEquals("STR-36", V60MasterEngine.revenueStreams36.last().id)
        assertTrue(V60MasterEngine.revenueStreams36.all { it.settledActual == "ACTUAL R0.00" })

        assertEquals(115, V60MasterEngine.superBots115.size)
        assertEquals(50, V60MasterEngine.superBots115.count { it.swarm == V60MasterEngine.BotSwarm.SBOT })
        assertEquals(25, V60MasterEngine.superBots115.count { it.swarm == V60MasterEngine.BotSwarm.FBOT })
        assertEquals(25, V60MasterEngine.superBots115.count { it.swarm == V60MasterEngine.BotSwarm.RBOT })
        assertEquals(15, V60MasterEngine.superBots115.count { it.swarm == V60MasterEngine.BotSwarm.CBOT })
        assertTrue(V60MasterEngine.superBots115.all { it.consentGate == "PENDING_CONSENT" && !it.scrapedPersonalData })

        assertEquals(4, V60MasterEngine.opticalTiers.size)
        assertTrue(V60MasterEngine.opticalTiers.any { it.sku == "POF1-100G-QSFP28-DWDM-CORE" })
        assertTrue(V60MasterEngine.opticalTiers.all { !it.preLicensedClaim && it.typeApprovalRequired })
    }

    @Test
    fun `Dual-Track settlement enforces Track A HTTP 402 escrow and Track B mandate or token gates`() {
        val hold = V60MasterEngine.evaluateDualTrack(
            V60MasterEngine.SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW,
            amountZar = 14999.0,
            clearedDepositZar = 0.0
        )
        assertEquals(402, hold.httpStatus)
        assertEquals("ESCROW_HOLD", hold.gateState)
        assertEquals(0, hold.founderOutOfPocketCapexZar)

        val cleared = V60MasterEngine.evaluateDualTrack(
            V60MasterEngine.SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW,
            amountZar = 14999.0,
            clearedDepositZar = 14999.0
        )
        assertEquals(200, cleared.httpStatus)
        assertEquals("CLEARED_FOR_DISPATCH", cleared.gateState)

        val netHold = V60MasterEngine.evaluateDualTrack(
            V60MasterEngine.SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE,
            amountZar = 50000.0
        )
        assertEquals(403, netHold.httpStatus)
        assertEquals("HOLD_APPROVAL_REQUIRED", netHold.gateState)
        assertFalse(netHold.gateState == "NET30_APPROVED")

        val netOk = V60MasterEngine.evaluateDualTrack(
            V60MasterEngine.SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE,
            amountZar = 50000.0,
            creditApprovalToken = "FIN-TOKEN-2026"
        )
        assertEquals(200, netOk.httpStatus)
        assertEquals("NET30_APPROVED", netOk.gateState)
    }

    @Test
    fun `Fast-Cash profit calculator computes honest ESTIMATE margins and WhatsApp quote link`() {
        assertEquals(8, V60MasterEngine.fastCashSkus.size)
        val bpoPod = V60MasterEngine.fastCashSkus.first { it.sku == "BPO-POD-STARTER-5" }
        val est = V60MasterEngine.calculateUnitEconomics(bpoPod, units = 2, discountPct = 10.0, commissionPct = 10.0)
        assertEquals("ESTIMATE", est.metricType)
        assertEquals("ACTUAL R0.00", est.settledBaseline)
        assertEquals(17998.2, est.monthlyNetRevenueZar, 0.01)
        assertEquals(4998.0, est.upfrontEscrowDepositZar, 0.01)
        assertTrue(est.monthlyNetContributionZar > 0.0)
        assertTrue(est.annualizedNetContributionZar > est.monthlyNetContributionZar)

        val url = V60MasterEngine.buildWhatsAppQuoteUrl(bpoPod, est)
        assertTrue(url.startsWith("https://wa.me/27733777093?text="))
        assertTrue(url.contains("ESCROW_HOLD"))
    }
}
