package com.example.switchuniversal.data.ai

import com.example.switchuniversal.data.repository.BrandFilmRepository
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Switch Universal Group — Google AI Edge Gallery, Decision Lab & 270M Biomed Suite (Android Parity)
 *
 * Covers all 8 Google AI Edge Gallery tools + 6 Edge model adapters:
 *  - EmbeddingGemma 2 (~740M, 768→128 MRL multimodal)
 *  - EmbeddingGemma for Biomedicine (270M text / 440M w/ vision — NOT_FOR_CLINICAL_DIAGNOSIS)
 *  - Gemma 3 270M (.litertlm)
 *  - FunctionGemma 270M (.litertlm tool-calling router)
 *  - Gemma 4 E2B / E4B (.litertlm)
 *
 * Honesty & Compliance:
 *  - Neural model weights (.litertlm / EmbeddingGemma 2 / Biomed 270M) are NOT bundled in the APK
 *    and are explicitly flagged `WEIGHTS_NOT_BUNDLED`.
 *  - Vector search runs a real deterministic hashed token/bigram cosine engine with
 *    Matryoshka (MRL) dimension truncation (128 / 256 / 512 / 768), labeled
 *    `LEXICAL_FALLBACK_NO_WEIGHTS`.
 *  - Biomedical safety gate strictly enforces `NOT_FOR_CLINICAL_DIAGNOSIS` (clinic connectivity
 *    STR-35 & institutional research RAG indexing only).
 *  - Exclusive attribution: © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
object EdgeGalleryEngine {

    const val COPYRIGHT = V60MasterEngine.COPYRIGHT
    const val WEIGHTS_STATUS = "WEIGHTS_NOT_BUNDLED"
    const val VECTOR_ENGINE_MODE = "LEXICAL_FALLBACK_NO_WEIGHTS"
    const val BIOMED_SAFETY_POLICY = "NOT_FOR_CLINICAL_DIAGNOSIS"
    val mrlDimensions: List<Int> = listOf(128, 256, 512, 768)

    private val clinicalAdvicePatterns: List<String> = listOf(
        "diagnos", "prescrib", "dosage", "symptom", "medication",
        "chest pain", "antibiotic", "treat my", "cancer stage", "blood test result"
    )

    data class EdgeToolSpec(
        val id: String,
        val title: String,
        val poweredBy: String,
        val runtimeState: String,
        val groupImpact: String,
        val revenueLink: String
    )

    data class EdgeModelSpec(
        val id: String,
        val name: String,
        val runtime: String,
        val approxParams: String,
        val approxFootprintMb: Int,
        val weightsStatus: String = WEIGHTS_STATUS,
        val sourceUrl: String
    )

    data class VideoMomentHit(
        val sceneIndex: Int,
        val chapterLabel: String,
        val headline: String,
        val summary: String,
        val startSec: Int,
        val endSec: Int,
        val similarity: Double
    )

    enum class DecisionSchema { BOOLEAN, CHOICE, SCORE }

    enum class DecisionPreset(
        val shortLabel: String,
        val title: String,
        val schema: DecisionSchema,
        val targetModel: String,
        val sampleContext: String,
        val description: String
    ) {
        CRM_LEAD_QUALIFY(
            shortLabel = "CRM",
            title = "CRM Lead & Consent Gate",
            schema = DecisionSchema.SCORE,
            targetModel = "embeddinggemma-2-740m",
            sampleContext = "Bulk MDU partner https://partner.example.org interested in eSIM and BPO starter pod",
            description = "Scores lead readiness using HTTPS portal, consent & 7-word opt-out gate."
        ),
        REVENUE_ESCROW_GATE(
            shortLabel = "Escrow 402",
            title = "HTTP 402 Revenue Settlement Gate",
            schema = DecisionSchema.CHOICE,
            targetModel = "functiongemma-270m-litertlm",
            sampleContext = "5-seat BPO starter pod needing 7-day pilot deposit via HTTP 402 escrow",
            description = "Routes deals to Track A HTTP 402 escrow, recurring mandate, or compliance hold."
        ),
        PHOTO_CHECK_FIELD_QA(
            shortLabel = "Photo QA",
            title = "Photo Check Field Install QA",
            schema = DecisionSchema.BOOLEAN,
            targetModel = "gemma-3-270m-litertlm",
            sampleContext = "ONT power LED green, optical LOS clear, HTTPS site report attached https://site.example.org",
            description = "Structured install-check schema (vision weights WEIGHTS_NOT_BUNDLED)."
        ),
        BIOMED_CLINIC_ROUTING(
            shortLabel = "Clinic RAG",
            title = "Public Clinic & Biomed RAG Routing (Non-Clinical)",
            schema = DecisionSchema.CHOICE,
            targetModel = "embeddinggemma-biomed-270m",
            sampleContext = "Provincial clinic connectivity rollout grant checklist and offline research library indexing",
            description = "$BIOMED_SAFETY_POLICY — clinic connectivity (STR-35) & research metadata only."
        )
    }

    data class DecisionResult(
        val schema: DecisionSchema,
        val score: Int,
        val passed: Boolean,
        val band: String,
        val optOutTriggered: Boolean,
        val matchedOptOutWord: String?,
        val runtimeMode: String = "RULE_SCORED_BASELINE_ACTIVE"
    )

    data class BiomedSafetyResult(
        val model: String = "embeddinggemma-biomed-270m",
        val weightsStatus: String = WEIGHTS_STATUS,
        val policy: String = BIOMED_SAFETY_POLICY,
        val clinicalAdviceBlocked: Boolean,
        val matchedTerm: String?,
        val message: String
    )

    data class FunctionRouteResult(
        val routerModel: String = "functiongemma-270m-litertlm",
        val runtimeMode: String = "RULE_SCORED_BASELINE_ACTIVE",
        val selectedTool: String,
        val optOutTriggered: Boolean,
        val biomedBlocked: Boolean,
        val summary: String
    )

    val tools: List<EdgeToolSpec> = listOf(
        EdgeToolSpec("video_moment_finder", "Video Moment Finder", "EmbeddingGemma 2 (768→128 MRL)", "LOCAL_INDEX_ACTIVE_WEIGHTS_PENDING", "Jump-to-scene search across films, BPO calls & creator media.", "STR-05 / STR-06 / STR-16"),
        EdgeToolSpec("instant_media_search", "Instant Media Search", "EmbeddingGemma 2 Unified Vectors", "LOCAL_INDEX_ACTIVE_WEIGHTS_PENDING", "Search marketplace inventory & field install photos offline.", "STR-21 / STR-22 / STR-26"),
        EdgeToolSpec("ai_chat_thinking_voice", "AI Chat (Thinking Mode + Voice)", "Gemma 4 E2B / E4B (LiteRT-LM)", WEIGHTS_STATUS, "Offline reasoning + voice agent mode for low-data regions.", "STR-18 / STR-19 / STR-07"),
        EdgeToolSpec("agent_skills", "Agent Skills (Modular Tools)", "LiteRT-LM + Safe Local Allowlist", "LOCAL_SKILL_ROUTER_ACTIVE", "Local revenue, CRM, opt-out & compliance skill dispatch.", "STR-01..STR-36"),
        EdgeToolSpec("ask_image_vision", "Ask Image / Multimodal Vision", "Gemma 4 E2B / E4B Multimodal", WEIGHTS_STATUS, "Inspect fibre splices, CPE LEDs & solar inverters on-device.", "STR-09 / STR-11 / STR-32"),
        EdgeToolSpec("decision_lab", "Decision Lab (Single-Pass)", "EmbeddingGemma 2 / MediaPipe", "RULE_SCORED_BASELINE_ACTIVE", "Boolean / Choice / Score evaluation for consent & HTTP 402.", "STR-03 / STR-14 / STR-21"),
        EdgeToolSpec("audio_scribe", "Audio Scribe (Local ASR)", "On-Device ASR / LiteRT", WEIGHTS_STATUS, "Private multilingual call transcription & translation.", "STR-15 / STR-16 / STR-24"),
        EdgeToolSpec("xr_language_teacher", "XR Language Teacher", "Gemma 4 + Camera + Audio", WEIGHTS_STATUS, "Multimodal onboarding for BPO agents & travel eSIM users.", "STR-17 / STR-24")
    )

    val models: List<EdgeModelSpec> = listOf(
        EdgeModelSpec("embeddinggemma-2-740m", "EmbeddingGemma 2", "MediaPipe / LiteRT", "~740M", 567, WEIGHTS_STATUS, "https://huggingface.co/collections/google/embeddinggemma"),
        EdgeModelSpec("embeddinggemma-biomed-270m", "EmbeddingGemma for Biomedicine (270M / 440M)", "MediaPipe / LiteRT", "270M text / 440M w/ vision", 340, WEIGHTS_STATUS, "https://developers.google.com/health-ai-developer-foundations"),
        EdgeModelSpec("gemma-3-270m-litertlm", "Gemma 3 270M (.litertlm)", "LiteRT-LM", "270M", 280, WEIGHTS_STATUS, "https://huggingface.co/google/gemma-3-270m"),
        EdgeModelSpec("functiongemma-270m-litertlm", "FunctionGemma 270M (.litertlm)", "LiteRT-LM", "270M (tool-calling)", 285, WEIGHTS_STATUS, "https://github.com/google-ai-edge/gallery"),
        EdgeModelSpec("gemma-4-e2b-litertlm", "Gemma 4 E2B (.litertlm)", "LiteRT-LM", "Effective 2B", 1400, WEIGHTS_STATUS, "https://github.com/google-ai-edge/gallery"),
        EdgeModelSpec("gemma-4-e4b-litertlm", "Gemma 4 E4B (.litertlm)", "LiteRT-LM", "Effective 4B", 2600, WEIGHTS_STATUS, "https://github.com/google-ai-edge/gallery")
    )

    private fun tokenize(text: String): List<String> =
        text.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 2 }

    fun computeLocalMrlVector(text: String, dim: Int = 256): DoubleArray {
        val safeDim = if (dim in mrlDimensions) dim else 256
        val full = DoubleArray(768)
        val tokens = tokenize(text)
        val digest = MessageDigest.getInstance("SHA-256")
        fun addFeature(feat: String, weight: Double) {
            val h = digest.digest(feat.toByteArray(Charsets.UTF_8))
            val bucket = (((h[0].toInt() and 0xFF) shl 8) or (h[1].toInt() and 0xFF)) % 768
            val sign = if ((h[2].toInt() and 1) == 0) 1.0 else -1.0
            full[bucket] += sign * weight
        }
        tokens.forEachIndexed { i, tok ->
            addFeature(tok, 1.0)
            if (i + 1 < tokens.size) addFeature("${tok}_${tokens[i + 1]}", 1.3)
        }
        val slice = full.copyOfRange(0, safeDim)
        val norm = sqrt(slice.sumOf { it * it })
        if (norm == 0.0) return slice
        for (i in slice.indices) slice[i] /= norm
        return slice
    }

    fun cosineSimilarity(a: DoubleArray, b: DoubleArray): Double {
        val len = minOf(a.size, b.size)
        var dot = 0.0
        var na = 0.0
        var nb = 0.0
        for (i in 0 until len) {
            dot += a[i] * b[i]
            na += a[i] * a[i]
            nb += b[i] * b[i]
        }
        if (na == 0.0 || nb == 0.0) return 0.0
        return ((dot / (sqrt(na) * sqrt(nb))) * 10000.0).roundToInt() / 10000.0
    }

    fun storageSavingsPct(dim: Int): Int {
        val safeDim = if (dim in mrlDimensions) dim else 256
        return (((768 - safeDim).toDouble() / 768.0) * 100.0).roundToInt()
    }

    fun searchBrandFilmMoments(query: String, mrlDim: Int = 256): List<VideoMomentHit> {
        val safeDim = if (mrlDim in mrlDimensions) mrlDim else 256
        val q = query.trim()
        val qLower = q.lowercase(Locale.US)
        val qVec = if (q.isNotEmpty()) computeLocalMrlVector(q, safeDim) else DoubleArray(0)
        var cursor = 0
        return BrandFilmRepository.scenes.map { scene ->
            val start = cursor
            val end = cursor + scene.durationSec
            cursor = end
            val doc = buildString {
                append(scene.chapterLabel).append(' ')
                append(scene.headline).append(' ')
                append(scene.subheadline).append(' ')
                append(scene.voiceover).append(' ')
                scene.highlights.forEach { append(it.title).append(' ').append(it.detail).append(' ') }
            }
            val sim = if (q.isEmpty()) 1.0 else {
                val vecSim = cosineSimilarity(qVec, computeLocalMrlVector(doc, safeDim))
                val boost = if (doc.lowercase(Locale.US).contains(qLower)) 0.35 else 0.0
                minOf(1.0, ((vecSim + boost) * 10000.0).roundToInt() / 10000.0)
            }
            VideoMomentHit(
                sceneIndex = scene.index,
                chapterLabel = scene.chapterLabel,
                headline = scene.headline.replace("\n", " "),
                summary = scene.voiceover,
                startSec = start,
                endSec = end,
                similarity = sim
            )
        }.let { list -> if (q.isEmpty()) list else list.sortedByDescending { it.similarity } }
    }

    fun evaluateDecisionLab(
        schema: DecisionSchema,
        contextText: String,
        hasHttpsPortal: Boolean = false,
        consentGiven: Boolean = false,
        escrowCleared: Boolean = false
    ): DecisionResult {
        val lower = contextText.lowercase(Locale.US)
        val matched = V60MasterEngine.optOutWords.firstOrNull { lower.contains(it) }
        if (matched != null) {
            return DecisionResult(
                schema = schema,
                score = 0,
                passed = false,
                band = "SUPPRESSED_OPT_OUT",
                optOutTriggered = true,
                matchedOptOutWord = matched
            )
        }
        var score = 45
        if (hasHttpsPortal || lower.contains("https://")) score += 20
        if (consentGiven) score += 20
        if (escrowCleared) score += 15
        if (lower.contains("esim") || lower.contains("bpo") || lower.contains("mdu") || lower.contains("matrix")) score += 10
        score = score.coerceIn(0, 100)
        val band = when {
            score >= 80 -> "PRIORITY_A"
            score >= 60 -> "PRIORITY_B"
            else -> "REVIEW_REQUIRED"
        }
        return DecisionResult(
            schema = schema,
            score = score,
            passed = score >= 65,
            band = band,
            optOutTriggered = false,
            matchedOptOutWord = null
        )
    }

    fun checkBiomedSafety(text: String): BiomedSafetyResult {
        val lower = text.lowercase(Locale.US)
        val matched = clinicalAdvicePatterns.firstOrNull { lower.contains(it) }
        return BiomedSafetyResult(
            clinicalAdviceBlocked = matched != null,
            matchedTerm = matched,
            message = if (matched != null) {
                "Blocked ($BIOMED_SAFETY_POLICY): No diagnosis, prescriptions, or clinical advice (matched \"$matched\")."
            } else {
                "Safe institutional metadata ($BIOMED_SAFETY_POLICY): eligible for clinic connectivity (STR-35) & research RAG indexing."
            }
        )
    }

    fun routeFunctionCall(prompt: String): FunctionRouteResult {
        val raw = prompt.trim()
        val lower = raw.lowercase(Locale.US)
        val optOut = V60MasterEngine.optOutWords.firstOrNull { lower.contains(it) }
        if (optOut != null) {
            return FunctionRouteResult(
                selectedTool = "opt_out_compliance_check",
                optOutTriggered = true,
                biomedBlocked = false,
                summary = "Immediate 7-word opt-out gate triggered (\"$optOut\")."
            )
        }
        val biomed = checkBiomedSafety(raw)
        val isBiomedTopic = biomed.clinicalAdviceBlocked || lower.contains("biomed") || lower.contains("clinic") || lower.contains("hospital")
        val selectedTool = when {
            isBiomedTopic -> "biomed_safety_check"
            lower.contains("crm") || lower.contains("lead") || lower.contains("3000") || lower.contains("6000") -> "crm_blueprint_status"
            lower.contains("mrl") || lower.contains("vector") || lower.contains("dim") || lower.contains("storage") -> "edge_mrl_dim_advisor"
            lower.contains("popia") || lower.contains("gdpr") || lower.contains("disclosure") || lower.contains("tcpa") || lower.contains("eu") -> "jurisdiction_ai_disclosure"
            else -> "revenue_fast_cash_top5"
        }
        val summary = when (selectedTool) {
            "biomed_safety_check" -> biomed.message
            "crm_blueprint_status" -> "Routed to CRM blueprint capacity audit (9,000 TARGET_CAPACITY_BLUEPRINT slots)."
            "edge_mrl_dim_advisor" -> "Routed to EmbeddingGemma 2 MRL storage advisor (128/256/512/768d)."
            "jurisdiction_ai_disclosure" -> "Routed to 10-jurisdiction AI disclosure & POPIA/GDPR/TCPA shield."
            else -> "Routed to Top 5 Fast-Cash zero-capex streams (ACTUAL R0.00 baseline)."
        }
        return FunctionRouteResult(
            selectedTool = selectedTool,
            optOutTriggered = false,
            biomedBlocked = biomed.clinicalAdviceBlocked,
            summary = summary
        )
    }
}
