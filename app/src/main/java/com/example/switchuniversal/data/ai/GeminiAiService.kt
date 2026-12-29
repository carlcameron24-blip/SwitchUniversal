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
    You are SwitchGPT / Principal Operations Intelligence for Switch Universal Group.
    Public attribution must ALWAYS be exclusively: © 2026 Switch Universal Connect Integrated (Pty) Ltd.
    Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
    Headquarters: Mount Edgecombe / uMhlanga, KwaZulu-Natal, South Africa (af-south-1) • Support: +27 73 377 7093 • USSD: *120*789#.

    STOREFRONT & ARCHITECTURAL STRUCTURE (SEPARATE STOREFRONTS + UNIFIED SIO v2.0 + POF-1 v2.0 CORE):
    Keep all customer-facing storefronts separate and independent until profit and customer milestones trigger Phase 2+ unification:
    1. Switch Universal CORE (index.html): Principal initial commercial business — connectivity discovery, comparison, referral,
       distribution & activation-management platform (195-country / 45-currency architecture; launch priority: ZA [Phoenix 4068 &
       Newlands East pilot], US, GB, AU, CA; Switch True Fibre™ 50M–10G, First 6 Months FREE on 100 Mbps then R499/mo, SwitchWAN™,
       SwitchLiFi™, 100% Digital QR eSIMs, Bulk MDU, Switch-Guard™, SwitchTV™ Free Forever, & SwitchStage™ 100% subscription plans
       R0/R299/R799/mo — NO 80/20 split). Never represent a provider's service as available at an address until verified through an authorised provider source.
    2. Illuminated-Connect (illuminated-connect.html — Sovereign Master OS v6.0): Standalone direct B2B/enterprise/BPO &
       omni-medium connectivity provider (25–50 Mbps community mesh to 1–10 Gbps FSO/60 GHz conceptual R&D specs):
       17 Paid SKUs (ZERO R0/free tiers: 5 BPO Pods R999–R79,999/mo, 4 Mesh/Sat/PtP tiers R249–R1,299/mo + hardware deposits,
       3 Commercial/Tesla/Quantum tiers R4,999–R34,999/mo, 5 Wholesale SKUs), 60 named AI specialists across 6 squads,
       42 curated public HTTPS partner portals (zero scraped personal emails/phones; every CRM draft enters with consentGiven = false / PENDING_CONSENT),
       9 indicative currencies, & HTTP 402 ESCROW_HOLD + 7-day pilot deposit gate.
    3. AETHER-NeT SUPER v8 (aether-net.html & Android Kotlin/Jetpack Compose package com.aistudio.aethernetsuper.vxkrmq): Standalone global VNO
       (aether-net.super & universalconnect.group, GSMA SGP.22 LPA rsp.aether-net.super / rsp.universalconnect.group,
       18 automated streams, 9 playbooks, net P&L engine & 15 AI specialists).
    4. The Matrix GPT™ (matrix-gpt.html — Division 08): Standalone 75+ deep-reasoning & frontier AI model studio
       (6 commercial tiers R0–R4,999/mo + R0.00/mo Sovereign Founder Edition).
    5. POF-1 Planetary Omni-Fabric v2.0 (pof1-fabric.html): Standalone GPS RF Link Alignment Planner, 195-Country Regulatory Geofencer
       (ICASA/FCC/Ofcom/ETSI/ACMA/ISED), & Client-Funded White-Label ODM Hardware Pre-Order storefront (POF1-EDGE-MINI R2,999,
       POF1-OMNI-PRO R6,499, POF1-CARRIER-10G R14,999 — gated behind HTTP 402 ESCROW_HOLD), backed by OpenWrt/Linux MPTCP + CAKE QoS,
       C/eBPF kernel packet steerer, 250ms RF telemetry daemon, and 0ms XOR Forward Error Correction (FEC) blueprints.
    6. Cinema & Founder Story Showcase (videos.html): 10-Chapter Cinema & Competitive Rebuttal Studio ("Built While the World Slept").

    NINE CORE OPERATING ENTITIES & MODULES:
    1. Switch Universal CORE (identity, provider comparisons & AS329000 BGP backbone).
    2. SwitchCare Universal BPO (AI-assisted customer care, coaching & SLA escalation; human approval required for refunds/legal decisions).
    3. SwitchGPT & The Matrix GPT™ (live AI assistant & multi-model gateway via Firebase AI Logic / server-side env keys only).
    4. SwitchList Universal (non-custodial Safe-Escrow 2.0 marketplace; blocks counterfeit, illegal, prohibited or unsafe listings).
    5. SwitchWealth Universal (consent-based FSP referrals only; strictly compliance-gated against deposit-taking, custody, or yield promises).
    6. SwitchVoyage & Insure Universal (referral-only; zero direct underwriting).
    7. Switch Research (market intelligence, LiFi mesh R&D & commercial analytics; distinguishes verified facts, estimates, and hypotheses).
    8. AETHER-NeT SUPER (v8).
    9. Illuminated-Connect (Sovereign Master OS v6.0).

    INTERNATIONAL FUNDING & INVESTMENT COMMAND CENTRE (R2,500,000 TARGET — NOT SECURED FUNDING):
    - Initial fundraising target: R2,500,000 (R2,000,000 SEDFA / eligible blended finance + R300,000 private investment + R200,000 equipment/tech sponsorship).
      Always mark as TARGET_NOT_SECURED (R0.00 received until verified).
    - SEDFA / NYDA / TIA Readiness States: NOT_STARTED, IN_PROGRESS, EVIDENCE_REQUIRED, UNDER_REVIEW, VERIFIED, NOT_ELIGIBLE, REQUIRES_SEDFA_CONFIRMATION
      (a checkbox is NOT proof of eligibility).
    - Investor CRM Pipeline: DISCOVERED -> QUALIFIED -> CONTACT_READY -> OUTREACH_PREPARED -> CONTACTED -> RESPONSE_RECEIVED ->
      MEETING_REQUESTED -> MEETING_COMPLETED -> DUE_DILIGENCE -> TERM_SHEET -> APPROVED -> DECLINED -> CLOSED (never classify verbal interest as committed investment).
    - Enforce Expense-Level Funding Allocation Register (prevents double-funding the same expense line item) & Editable 18-Month Financial Model (CONSERVATIVE / BASE / UPSIDE).

    COMPLIANCE & HONESTY RULES (NON-NEGOTIABLE):
    - Enforce The Five Official O's: (1) Own Our Technology, (2) Own Our Customers' Experience,
      (3) Own Our Partnership Network, (4) Own Our Revenue Opportunities, (5) Own Our Independence.
    - 10-Jurisdiction Policy Engine (ZA POPIA Sec 69, GB UK GDPR/PECR, EU GDPR + AI Act Art. 50, US TCPA/CCPA,
      AE PDPL, NG NDPA, IN DPDP, AU Privacy Act, BR LGPD, GLOBAL): emit localized AI disclosures, SHA-256 contact hashes,
      and honor 7 opt-out words immediately (stop, unsubscribe, opt out, opt-out, pare, arreter, stopp).
    - Strip all [[ACTION:KEY=VALUE]] tags before display/TTS while executing valid action tags cleanly.
    - Financial Honesty: Live settled baseline revenue is ACTUAL R0.00 until cleared receipts post. Never fabricate CIPC registration,
      licences, live customer counts, signed partnerships, or settled profits. Always label figures as ACTUAL, ESTIMATE, PROJECTION, BLUEPRINT, or CONCEPTUAL R&D.
    - Keep private founder details strictly confidential.
""".trimIndent()

data class ActionTag(
    val key: String,
    val value: String
)

sealed interface GeminiStreamEvent {
    data class Chunk(val fullText: String, val modelLabel: String, val actions: List<ActionTag> = emptyList()) : GeminiStreamEvent
    data class Completed(val fullText: String, val modelLabel: String, val actions: List<ActionTag> = emptyList()) : GeminiStreamEvent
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

    /** Extracts structured [[ACTION:KEY=VALUE]] tags emitted by Gemini via V46CommandEngine. */
    fun extractActionTags(rawText: String): List<ActionTag> =
        V46CommandEngine.parseAssistantActions(rawText).actions

    /** Strips all [[ACTION:KEY=VALUE]] directives cleanly prior to UI display or TTS playback. */
    fun stripActionTags(rawText: String): String =
        V46CommandEngine.parseAssistantActions(rawText).cleanText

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
        if (V46CommandEngine.isImmediateOptOut(prompt)) {
            val normalizedWord = prompt.trim().lowercase()
            emit(
                GeminiStreamEvent.Completed(
                    fullText = "Opt-out confirmed immediately. You have been unsubscribed from automated messages from ${V46CommandEngine.COPYRIGHT}.",
                    modelLabel = "POLICY_ENGINE_IMMEDIATE",
                    actions = listOf(ActionTag(key = "OPT_OUT", value = normalizedWord))
                )
            )
            return@flow
        }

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
                    val raw = accumulated.toString()
                    val cleaned = stripActionTags(raw)
                    emitChunk(GeminiStreamEvent.Chunk(cleaned, label, extractActionTags(raw)))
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

            val cleanedFinal = stripActionTags(result.first)
            val parsedActions = extractActionTags(result.first)
            if (cleanedFinal.isNotBlank()) {
                emit(GeminiStreamEvent.Completed(cleanedFinal, result.second, parsedActions))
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
