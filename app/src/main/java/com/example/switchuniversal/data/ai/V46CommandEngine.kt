package com.example.switchuniversal.data.ai

import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * V46 Cross-Platform Command Engine (Parity with switch-gemini-v46.ts & switch_gemini_v46.py)
 *
 * Provides:
 * - Immediate 7-language opt-out interception (zero LLM token spend)
 * - Whitespace- and digit-safe [[ACTION:KEY=VALUE]] directive parsing & stripping
 * - HTTP 402 ESCROW_HOLD order ticket generation with storefront-scoped GSMA SGP.22 LPA host
 * - Chapters 1–5 of "Built While the World Slept" (Veo 3 / Sora 2 cinema prompts)
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

enum class V46Storefront(val code: String, val lpaHost: String) {
    SWITCH_CORE("SWITCH_CORE", "rsp.universalconnect.group"),
    ILLUMINATED_CONNECT("ILLUMINATED_CONNECT", "rsp.universalconnect.group"),
    AETHER_NET("AETHER_NET", "rsp.aether-net.super"),
    MATRIX_GPT("MATRIX_GPT", "rsp.universalconnect.group")
}

data class V46EscrowOrder(
    val copyright: String,
    val orderId: String,
    val storefront: V46Storefront,
    val sku: String,
    val currency: String,
    val jurisdiction: String,
    val httpStatus: Int,
    val gateState: String,
    val lpaActivationString: String,
    val offlineUssdPin: String,
    val whatsappSupport: String,
    val partnerRef: String,
    val auditHash: String
)

data class V46CinemaChapter(
    val copyright: String,
    val chapterNumber: Int,
    val title: String,
    val veosoraPrompt: String,
    val storefrontUrl: String
)

data class ParsedAssistantResult(
    val cleanText: String,
    val actions: List<ActionTag>
)

object V46CommandEngine {

    const val COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
    private const val WHATSAPP_HOTLINE = "27733777093"

    val OPT_OUT_WORDS: Set<String> = setOf(
        "stop",
        "unsubscribe",
        "opt out",
        "opt-out",
        "pare",
        "arreter",
        "stopp"
    )

    private val ACTION_TAG_REGEX = Regex(
        "\\[\\[\\s*ACTION\\s*:\\s*([A-Z0-9_]+)\\s*=\\s*([^\\]]+)\\s*\\]\\]",
        setOf(RegexOption.IGNORE_CASE)
    )

    private val secureRandom = SecureRandom()

    fun isImmediateOptOut(text: String): Boolean =
        text.trim().lowercase() in OPT_OUT_WORDS

    fun parseAssistantActions(rawText: String): ParsedAssistantResult {
        val actions = ACTION_TAG_REGEX.findAll(rawText).mapNotNull { match ->
            val key = match.groupValues[1].trim().uppercase()
            val value = match.groupValues[2].trim()
            if (value.isEmpty()) null else ActionTag(key = key, value = value)
        }.toList()

        val cleanText = ACTION_TAG_REGEX.replace(rawText, "")
            .replace(Regex("[ \\t]{2,}"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()

        return ParsedAssistantResult(cleanText = cleanText, actions = actions)
    }

    fun issueEscrowOrder(
        storefront: V46Storefront,
        sku: String,
        currency: String,
        jurisdiction: String = "GLOBAL",
        partnerRef: String = "UMHLANGA-01"
    ): V46EscrowOrder {
        val orderNum = 100000 + secureRandom.nextInt(900000)
        val pinNum = 100000 + secureRandom.nextInt(900000)
        val orderId = "SU-V46-$orderNum"
        val normalizedSku = sku.trim().uppercase()
        val normalizedCurrency = currency.trim().uppercase()
        val normalizedJurisdiction = jurisdiction.trim().ifBlank { "GLOBAL" }.uppercase()
        val safePartnerRef = partnerRef.trim().ifBlank { "UMHLANGA-01" }

        val hashPayload = "$orderId:${storefront.code}:$normalizedSku:$normalizedCurrency:$normalizedJurisdiction:${System.currentTimeMillis()}"
        val auditHash = MessageDigest.getInstance("SHA-512")
            .digest(hashPayload.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(32)

        val waMessage = "Order $orderId | Storefront: ${storefront.code} | SKU: $normalizedSku | Ref: $safePartnerRef"
        val encodedWa = URLEncoder.encode(waMessage, "UTF-8")

        return V46EscrowOrder(
            copyright = COPYRIGHT,
            orderId = orderId,
            storefront = storefront,
            sku = normalizedSku,
            currency = normalizedCurrency,
            jurisdiction = normalizedJurisdiction,
            httpStatus = 402,
            gateState = "ESCROW_HOLD",
            lpaActivationString = "LPA:1$${storefront.lpaHost}$$orderId",
            offlineUssdPin = "*120*789*$pinNum#",
            whatsappSupport = "https://wa.me/$WHATSAPP_HOTLINE?text=$encodedWa",
            partnerRef = safePartnerRef,
            auditHash = auditHash
        )
    }

    fun getCinemaChapterPrompt(chapterNumber: Int): V46CinemaChapter {
        val chapters = mapOf(
            1 to V46CinemaChapter(
                copyright = COPYRIGHT,
                chapterNumber = 1,
                title = "Built While the World Slept — The Sleepless Architect's Breakthrough",
                veosoraPrompt = "Cinematic 4K shot of an anonymous visionary software architect working at 3:27 AM in a sleek dark glass studio overlooking Durban & uMhlanga coastline lights, glowing cyan and emerald network maps, shallow depth of field.",
                storefrontUrl = "https://switchuniversalconnectintegrated.com"
            ),
            2 to V46CinemaChapter(
                copyright = COPYRIGHT,
                chapterNumber = 2,
                title = "Switch Universal CORE — First 6 Months FREE Fibre + 195-Country eSIM",
                veosoraPrompt = "Macro camera flies inside a glowing cyan fiber-optic strand into a modern home where a smartphone scans a QR eSIM in one second and a router self-connects in 60 seconds, 4K commercial style.",
                storefrontUrl = "https://switchuniversalconnectintegrated.com"
            ),
            3 to V46CinemaChapter(
                copyright = COPYRIGHT,
                chapterNumber = 3,
                title = "Illuminated-Connect (OS v6.0) — Enterprise & 60 AI BPO Specialists",
                veosoraPrompt = "Futuristic golden holographic command floor connecting 60 AI specialists, smart buildings, EV fleets, and high-capacity 60 GHz wireless relays across continents, 4K.",
                storefrontUrl = "https://switchuniversalconnectintegrated.com/illuminated-connect.html"
            ),
            4 to V46CinemaChapter(
                copyright = COPYRIGHT,
                chapterNumber = 4,
                title = "AETHER-NeT SUPER v8 — Global VNO & Multi-Orbit Expedition Links",
                veosoraPrompt = "Cinematic split-screen: an expedition vessel in polar waters and a high-altitude aircraft connected via glowing orbital LEO satellite beams and AETHER-NeT telemetry, 4K.",
                storefrontUrl = "https://switchuniversalconnectintegrated.com/aether-net.html"
            ),
            5 to V46CinemaChapter(
                copyright = COPYRIGHT,
                chapterNumber = 5,
                title = "The Matrix GPT™ (Division 08) — 75+ Frontier AI Models Combined",
                veosoraPrompt = "Sleek emerald and obsidian holographic creation studio where a single prompt materializes a playable 3D game, a full-stack web application, and a 4K film storyboard simultaneously, 4K.",
                storefrontUrl = "https://switchuniversalconnectintegrated.com/matrix-gpt.html"
            )
        )
        return chapters[chapterNumber] ?: chapters.getValue(1)
    }
}
