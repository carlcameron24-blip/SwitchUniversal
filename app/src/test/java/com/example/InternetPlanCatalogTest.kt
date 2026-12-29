package com.example

import com.example.switchuniversal.data.repository.*
import org.junit.Assert.*
import org.junit.Test

class InternetPlanCatalogTest {

    @Test
    fun `catalog contains 18 paid Illuminated-Connect and 12 AETHER-NeT customer and business plans`() {
        assertEquals(30, InternetPlanCatalog.allPlans.size)
        assertEquals(18, InternetPlanCatalog.illuminatedPlans.size)
        assertTrue(InternetPlanCatalog.illuminatedPlans.all { it.monthlyZar > 0.0 })

        assertEquals(12, InternetPlanCatalog.aetherNetPlans.size)
        assertEquals(6, InternetPlanCatalog.aetherNetPlans.count { it.segment == PlanSegment.CUSTOMER })
        assertEquals(6, InternetPlanCatalog.aetherNetPlans.count { it.segment == PlanSegment.BUSINESS })
    }

    @Test
    fun `annual billing applies 10 percent discount to recurring fee without discounting hardware deposit`() {
        val plan = InternetPlanCatalog.illuminatedPlans.first { it.sku == "IC_HOME_SOLAR_LUMEN_500" }
        val (recurring, deposit, total) = InternetPlanCatalog.calculateTotals(plan, PlanBillingCycle.ANNUAL, 2)
        assertEquals((499.0 * 12 * 2 * 0.9).toLong(), recurring)
        assertEquals((1690.0 * 2).toLong(), deposit)
        assertEquals(recurring + deposit, total)
    }

    @Test
    fun `order receipt enforces consent, business company name, opt-out guard, and masks email`() {
        val bizPlan = InternetPlanCatalog.aetherNetPlans.first { it.sku == "AETHER-BIZ-500" }

        val noConsent = InternetPlanCatalog.buildOrderReceipt(
            DirectOrderRequest(
                plan = bizPlan,
                buyerType = PlanSegment.BUSINESS,
                fullName = "Sipho",
                companyName = "Coast Co",
                email = "sipho@coast.co.za",
                phone = "+27731234567",
                installAddress = "12 Trade Park",
                consentGiven = false
            )
        )
        assertTrue(noConsent.isFailure)

        val ok = InternetPlanCatalog.buildOrderReceipt(
            DirectOrderRequest(
                plan = bizPlan,
                buyerType = PlanSegment.BUSINESS,
                fullName = "Sipho Ndlovu",
                companyName = "Coast Logistics (Pty) Ltd",
                email = "sipho@coast.co.za",
                phone = "+27731234567",
                installAddress = "12 Trade Park",
                currency = CatalogCurrency.USD,
                billingCycle = PlanBillingCycle.ANNUAL,
                quantity = 1,
                consentGiven = true
            )
        )
        assertTrue(ok.isSuccess)
        val receipt = ok.getOrThrow()
        assertEquals(402, receipt.httpStatus)
        assertEquals("ESCROW_HOLD", receipt.status)
        assertEquals("si***@coast.co.za", receipt.emailMasked)
        assertTrue(receipt.orderRef.startsWith("SUC-AE-"))
        assertTrue(receipt.whatsAppUrl.startsWith("https://wa.me/27733777093?text="))
        assertEquals("ACTUAL R0.00", receipt.settledBaseline)

        val freePlan = InternetPlanCatalog.aetherNetPlans.first { it.sku == "AETHER-FREE-0" }
        val freeOk = InternetPlanCatalog.buildOrderReceipt(
            DirectOrderRequest(
                plan = freePlan,
                buyerType = PlanSegment.CUSTOMER,
                fullName = "Lerato",
                email = "lerato@example.co.za",
                phone = "+27730001122",
                installAddress = "8 Oak Rd",
                consentGiven = true
            )
        )
        assertEquals(201, freeOk.getOrThrow().httpStatus)
        assertEquals("PENDING_ACTIVATION", freeOk.getOrThrow().status)
    }
}
