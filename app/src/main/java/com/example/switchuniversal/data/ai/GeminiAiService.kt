package com.example.switchuniversal.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiService"
private const val PRIMARY_MODEL_ID = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_ID = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private val SWITCH_UNIVERSAL_SYSTEM_PROMPT = """
    You are SwitchGPT, the live Gemini AI assistant for Switch Universal Group.
    Public corporate attribution must always use: © 2026 Switch Universal Connect Integrated (Pty) Ltd.

    Group ecosystem context:
    - Core operating entities (9): Switch Universal CORE, SwitchCare Universal BPO, SwitchGPT,
      SwitchList Universal, SwitchWealth Universal, SwitchVoyage & Insure Universal,
      Switch Research, AETHER-NeT SUPER (global VNO & quad-play super-app concept), and
      Illuminated-Connect (Sovereign Master OS v6.0 — Zero-R0 paid AI-First BPO, wholesale call
      centre core, omni-medium connectivity, 17 SKUs, 60 named AI specialists, 10-jurisdiction
      compliance engine & HTTP 402 ESCROW_HOLD gate).
    - Strategy: The Five Official O's — (1) Own Our Technology, (2) Own Our Customers' Experience,
      (3) Own Our Partnership Network, (4) Own Our Revenue Opportunities, (5) Own Our Independence.
    - Capabilities shown in the app: multi-currency calculator (45 currencies), 195-market directory,
      connectivity comparisons, Spaza Cash PIN & USSD (*120*789#) demo flows, Partner CRM,
      Worldwide Lead Bots (POPIA/GDPR public portals only), the AETHER-NeT SUPER v8 Autopilot P&L
      simulator, and the Illuminated-Connect Sovereign Master OS v6.0 hub.

    Honesty & compliance rules:
    - Be clear, concise, practical, and commercially grounded.
    - Never fabricate live customer counts, real settled revenue, profits, signed partnerships,
      active regulatory licences, or guaranteed returns. Clearly distinguish conceptual/simulated
      projections from verified live operations.
    - If asked for Switch Universal support contact, provide +27 73 377 7093.
""".trimIndent()

sealed interface GeminiStreamEvent {
    data class Chunk(val fullText: String, val modelLabel: String) : GeminiStreamEvent
    data class Completed(val fullText: String, val modelLabel: String) : GeminiStreamEvent
    data class Error(val message: String) : GeminiStreamEvent
}

data class GeminiTurn(
    val isUser: Boolean,
    val text: String
)

/**
 * Live Gemini inference service powered by Firebase AI Logic and App Check.
 * Uses zero client-side API keys. Models are initialized lazily on first inference.
 */
object GeminiAiService {

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(SWITCH_UNIVERSAL_SYSTEM_PROMPT)
            }
        )

    // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400; LOW minimizes latency safely.
    private val primaryModel by lazy {
        createModel(modelName = PRIMARY_MODEL_ID, level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = FALLBACK_MODEL_ID, level = ThinkingLevel.MINIMAL)
    }

    const val PRIMARY_LABEL = "Gemini 4 Hydrogen • Firebase AI Logic"
    const val FALLBACK_LABEL = "Gemini 3.5 Flash-Lite • Firebase AI Logic"

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun toContentHistory(history: List<GeminiTurn>): List<Content> =
        history
            .filter { it.text.isNotBlank() }
            .takeLast(16)
            .map { turn ->
                content(role = if (turn.isUser) "user" else "model") {
                    text(turn.text)
                }
            }

    /**
     * Streams a multi-turn Gemini response with split-timeout failover.
     * Transparently propagates real App Check, network, quota, and server errors.
     */
    fun streamChat(
        prompt: String,
        history: List<GeminiTurn> = emptyList(),
        useFastModel: Boolean = false
    ): Flow<GeminiStreamEvent> = flow {
        val modelHistory = toContentHistory(history)

        suspend fun runAttempt(
            model: GenerativeModel,
            label: String,
            timeoutMs: Long,
            emitChunk: suspend (GeminiStreamEvent.Chunk) -> Unit
        ): String = withTimeout(timeoutMs) {
            val chat = model.startChat(history = modelHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emitChunk(GeminiStreamEvent.Chunk(accumulated.toString(), label))
                }
            }
            accumulated.toString()
        }

        try {
            val result: Pair<String, String> = if (useFastModel) {
                val text = runAttempt(fallbackModel, FALLBACK_LABEL, FALLBACK_TIMEOUT_MS) { emit(it) }
                text to FALLBACK_LABEL
            } else {
                try {
                    val text = runAttempt(primaryModel, PRIMARY_LABEL, PRIMARY_TIMEOUT_MS) { emit(it) }
                    text to PRIMARY_LABEL
                } catch (e: TimeoutCancellationException) {
                    currentCoroutineContext().ensureActive()
                    Log.w(TAG, "Primary model ($PRIMARY_MODEL_ID) timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL_ID", e)
                    val text = runAttempt(fallbackModel, FALLBACK_LABEL, FALLBACK_TIMEOUT_MS) { emit(it) }
                    text to FALLBACK_LABEL
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (!isTransientAiFailure(e)) {
                        throw e
                    }
                    Log.w(TAG, "Primary model ($PRIMARY_MODEL_ID) hit transient error; falling back to $FALLBACK_MODEL_ID", e)
                    val text = runAttempt(fallbackModel, FALLBACK_LABEL, FALLBACK_TIMEOUT_MS) { emit(it) }
                    text to FALLBACK_LABEL
                }
            }

            if (result.first.isNotBlank()) {
                emit(GeminiStreamEvent.Completed(result.first, result.second))
            } else {
                emit(GeminiStreamEvent.Error("Gemini returned an empty response. Please try again."))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini request timed out after fallback attempt", e)
            emit(GeminiStreamEvent.Error("Gemini request timed out. Please check your connection and try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic inference failed", e)
            val msg = e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Unable to reach Gemini via Firebase AI Logic."
            emit(GeminiStreamEvent.Error(msg))
        }
    }
}
