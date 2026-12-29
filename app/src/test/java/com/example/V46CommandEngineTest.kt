package com.example

import com.example.switchuniversal.data.ai.GeminiAiService
import com.example.switchuniversal.data.ai.GeminiStreamEvent
import com.example.switchuniversal.data.ai.V46CommandEngine
import com.example.switchuniversal.data.ai.V46Storefront
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V46CommandEngineTest {

    @Test
    fun `all 7 opt-out words trigger immediate policy engine response without LLM call`() = runBlocking {
        val expected = listOf("stop", "unsubscribe", "opt out", "opt-out", "pare", "arreter", "stopp")
        for (word in expected) {
            assertTrue("Expected '$word' to be recognized as opt-out", V46CommandEngine.isImmediateOptOut("  ${word.uppercase()}  "))
            val events = GeminiAiService.streamChat(prompt = word).toList()
            assertEquals(1, events.size)
            val done = events.first() as GeminiStreamEvent.Completed
            assertEquals("POLICY_ENGINE_IMMEDIATE", done.modelLabel)
            assertEquals("OPT_OUT", done.actions.first().key)
            assertEquals(word, done.actions.first().value)
            assertTrue(done.fullText.contains(V46CommandEngine.COPYRIGHT))
        }
        assertFalse(V46CommandEngine.isImmediateOptOut("stop by the shop later"))
    }

    @Test
    fun `action tag parser handles whitespace and digits cleanly`() {
        val raw = "Ticket [[ ACTION : STOREFRONT_2 = MATRIX_GPT ]] ready [[action:sku=PRO-4999]]."
        val parsed = V46CommandEngine.parseAssistantActions(raw)
        assertEquals("Ticket ready .", parsed.cleanText)
        assertEquals(2, parsed.actions.size)
        assertEquals("STOREFRONT_2", parsed.actions[0].key)
        assertEquals("MATRIX_GPT", parsed.actions[0].value)
        assertEquals("SKU", parsed.actions[1].key)
        assertEquals("PRO-4999", parsed.actions[1].value)
        assertFalse(parsed.cleanText.contains("ACTION"))
    }

    @Test
    fun `escrow order routes LPA host correctly per storefront and builds valid WhatsApp URL`() {
        val aetherOrder = V46CommandEngine.issueEscrowOrder(
            storefront = V46Storefront.AETHER_NET,
            sku = "esim-global-10g",
            currency = "usd",
            jurisdiction = "eu",
            partnerRef = "EU-NOC-01"
        )
        assertEquals(402, aetherOrder.httpStatus)
        assertEquals("ESCROW_HOLD", aetherOrder.gateState)
        assertTrue(aetherOrder.lpaActivationString.startsWith("LPA:1\$rsp.aether-net.super\$SU-V46-"))
        assertTrue(aetherOrder.whatsappSupport.startsWith("https://wa.me/27733777093?text="))
        assertTrue(aetherOrder.offlineUssdPin.startsWith("*120*789*"))
        assertEquals(32, aetherOrder.auditHash.length)

        val coreOrder = V46CommandEngine.issueEscrowOrder(
            storefront = V46Storefront.SWITCH_CORE,
            sku = "fibre_100m_free6",
            currency = "zar"
        )
        assertTrue(coreOrder.lpaActivationString.startsWith("LPA:1\$rsp.universalconnect.group\$SU-V46-"))
        assertEquals("GLOBAL", coreOrder.jurisdiction)
    }

    @Test
    fun `all 5 cinema chapters return valid prompts and storefront links with fallback to chapter 1`() {
        for (chapter in 1..5) {
            val ch = V46CommandEngine.getCinemaChapterPrompt(chapter)
            assertEquals(chapter, ch.chapterNumber)
            assertTrue(ch.veosoraPrompt.isNotBlank())
            assertTrue(ch.storefrontUrl.startsWith("https://switchuniversalconnectintegrated.com"))
            assertEquals(V46CommandEngine.COPYRIGHT, ch.copyright)
        }
        assertTrue(V46CommandEngine.getCinemaChapterPrompt(3).storefrontUrl.endsWith("/illuminated-connect.html"))
        assertTrue(V46CommandEngine.getCinemaChapterPrompt(4).storefrontUrl.endsWith("/aether-net.html"))
        assertTrue(V46CommandEngine.getCinemaChapterPrompt(5).storefrontUrl.endsWith("/matrix-gpt.html"))
        assertEquals(1, V46CommandEngine.getCinemaChapterPrompt(99).chapterNumber)
    }
}
