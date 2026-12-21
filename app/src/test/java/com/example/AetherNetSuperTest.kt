package com.example

import com.example.switchuniversal.data.model.AetherCurrency
import com.example.switchuniversal.data.model.AetherLineCode
import com.example.switchuniversal.data.repository.AetherNetRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AetherNetSuperTest {

    @Test
    fun `regional pops contain all 4 core Anycast sites`() {
        val codes = AetherNetRepository.regionalPops.map { it.popCode }
        assertEquals(listOf("JNB-01", "LHR-01", "NYC-01", "SIN-01"), codes)
    }

    @Test
    fun `plans include all 5 zero-contract tiers across ZAR USD GBP`() {
        val plans = AetherNetRepository.plans
        assertEquals(5, plans.size)
        val freePlan = plans.first { it.isFreeTier }
        assertEquals("R0", freePlan.formattedPrice(AetherCurrency.ZAR))
        assertEquals("$0", freePlan.formattedPrice(AetherCurrency.USD))
        assertEquals("£0", freePlan.formattedPrice(AetherCurrency.GBP))

        val hyperPlan = plans.first { it.id == "aether-hyper-10g" }
        assertEquals(3299.0, hyperPlan.monthlyZar, 0.01)
        assertEquals(199.0, hyperPlan.monthlyUsd, 0.01)
    }

    @Test
    fun `utility hub covers all 7 continents with projected 2_5 percent rebate`() {
        val continents = AetherNetRepository.utilityProviders.map { it.continent }.toSet()
        assertEquals(7, continents.size)
        assertEquals(10.0, AetherNetRepository.calculateProjectedRebate(400.0, 2.5), 0.001)
    }

    @Test
    fun `ai specialists contain 15 personas distributed across all 4 lines`() {
        val specialists = AetherNetRepository.aiSpecialists
        assertEquals(15, specialists.size)
        assertEquals(6, specialists.count { it.line == AetherLineCode.CUST_100 })
        assertEquals(3, specialists.count { it.line == AetherLineCode.CLNT_200 })
        assertEquals(2, specialists.count { it.line == AetherLineCode.PART_300 })
        assertEquals(4, specialists.count { it.line == AetherLineCode.OMNI })
        assertTrue(specialists.all { it.isAiPersona })
    }

    @Test
    fun `specialist reply discloses AI generation and attaches WebRTC signaling ref when enabled`() {
        val thabo = AetherNetRepository.aiSpecialists.first { it.id == "sp-thabo" }
        val reply = AetherNetRepository.generateSpecialistReply(thabo, "Need Quad-Play info", enableVoiceSignaling = true)
        assertTrue(reply.text.contains("AI-generated"))
        assertNotNull(reply.webrtcRef)
        assertTrue(reply.webrtcRef!!.startsWith("aether-rtc-"))
    }

    @Test
    fun `referral commission estimate calculates 15 percent recurring ZAR`() {
        val quad = AetherNetRepository.plans.first { it.id == "aether-fibre-1g-quad" }
        assertEquals(209.85, AetherNetRepository.calculateReferralCommissionZar(quad, 15.0), 0.01)
    }
}
