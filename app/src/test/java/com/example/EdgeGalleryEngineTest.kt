package com.example

import com.example.switchuniversal.data.ai.EdgeGalleryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EdgeGalleryEngineTest {

    @Test
    fun `Edge Gallery exposes 8 tools, 6 unbundled models, 4 presets and exact MRL savings`() {
        assertEquals(8, EdgeGalleryEngine.tools.size)
        assertEquals(6, EdgeGalleryEngine.models.size)
        assertEquals(4, EdgeGalleryEngine.DecisionPreset.entries.size)
        assertTrue(EdgeGalleryEngine.models.all { it.weightsStatus == "WEIGHTS_NOT_BUNDLED" })
        assertTrue(EdgeGalleryEngine.models.any { it.id == "embeddinggemma-biomed-270m" })
        assertTrue(EdgeGalleryEngine.models.any { it.id == "functiongemma-270m-litertlm" })
        assertTrue(EdgeGalleryEngine.models.any { it.id == "gemma-3-270m-litertlm" })
        assertEquals(83, EdgeGalleryEngine.storageSavingsPct(128))
        assertEquals(67, EdgeGalleryEngine.storageSavingsPct(256))
        assertEquals(33, EdgeGalleryEngine.storageSavingsPct(512))
        assertEquals(0, EdgeGalleryEngine.storageSavingsPct(768))
    }

    @Test
    fun `Video Moment Finder searches real 105s BrandFilmRepository scenes accurately`() {
        val all = EdgeGalleryEngine.searchBrandFilmMoments("", mrlDim = 256)
        assertEquals(10, all.size)
        assertEquals(0, all.first().startSec)
        assertEquals(105, all.last().endSec)

        val hits = EdgeGalleryEngine.searchBrandFilmMoments("five official", mrlDim = 128)
        assertEquals(8, hits.first().sceneIndex)
        assertTrue(hits.first().similarity > 0.3)
    }

    @Test
    fun `Decision Lab enforces immediate 7-word opt-out gate and scores compliant leads`() {
        val blocked = EdgeGalleryEngine.evaluateDecisionLab(
            schema = EdgeGalleryEngine.DecisionSchema.BOOLEAN,
            contextText = "Please unsubscribe me now",
            hasHttpsPortal = true,
            consentGiven = true
        )
        assertTrue(blocked.optOutTriggered)
        assertFalse(blocked.passed)
        assertEquals("SUPPRESSED_OPT_OUT", blocked.band)

        val ok = EdgeGalleryEngine.evaluateDecisionLab(
            schema = EdgeGalleryEngine.DecisionSchema.SCORE,
            contextText = "Bulk MDU https://partner.example.org eSIM",
            hasHttpsPortal = true,
            consentGiven = true,
            escrowCleared = true
        )
        assertFalse(ok.optOutTriggered)
        assertTrue(ok.passed)
        assertEquals("PRIORITY_A", ok.band)
    }

    @Test
    fun `Biomed 270M safety gate blocks clinical diagnosis and FunctionGemma routes safely`() {
        val diagBlocked = EdgeGalleryEngine.checkBiomedSafety("Can you diagnose my chest pain symptoms?")
        assertTrue(diagBlocked.clinicalAdviceBlocked)
        assertEquals("NOT_FOR_CLINICAL_DIAGNOSIS", diagBlocked.policy)
        assertEquals("WEIGHTS_NOT_BUNDLED", diagBlocked.weightsStatus)

        val clinicSafe = EdgeGalleryEngine.checkBiomedSafety("Provincial clinic connectivity rollout grant checklist")
        assertFalse(clinicSafe.clinicalAdviceBlocked)

        val routeOptOut = EdgeGalleryEngine.routeFunctionCall("STOP sending me messages")
        assertEquals("opt_out_compliance_check", routeOptOut.selectedTool)
        assertTrue(routeOptOut.optOutTriggered)

        val routeCrm = EdgeGalleryEngine.routeFunctionCall("Check CRM 3000 and 6000 lead blueprint status")
        assertEquals("crm_blueprint_status", routeCrm.selectedTool)

        val routeBiomed = EdgeGalleryEngine.routeFunctionCall("Prescribe antibiotic dosage for patient")
        assertEquals("biomed_safety_check", routeBiomed.selectedTool)
        assertTrue(routeBiomed.biomedBlocked)
    }
}
