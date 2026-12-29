package com.example.switchuniversal.data.ai

import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * International Funding & Investment Command Centre — Android Parity
 * with server/src/ai/funding-command-centre.ts & public/funding.html.
 *
 * Target: R2,500,000 (TARGET_NOT_SECURED — R0.00 received until verified).
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */

enum class FundingReadinessState {
    NOT_STARTED,
    IN_PROGRESS,
    EVIDENCE_REQUIRED,
    UNDER_REVIEW,
    VERIFIED,
    NOT_ELIGIBLE,
    REQUIRES_SEDFA_CONFIRMATION
}

enum class InvestorPipelineStage {
    DISCOVERED,
    QUALIFIED,
    CONTACT_READY,
    OUTREACH_PREPARED,
    CONTACTED,
    RESPONSE_RECEIVED,
    MEETING_REQUESTED,
    MEETING_COMPLETED,
    DUE_DILIGENCE,
    TERM_SHEET,
    APPROVED,
    DECLINED,
    CLOSED
}

enum class FundingTrancheCode(val targetZar: Long, val label: String) {
    SEDFA_BLENDED(2_000_000L, "SEDFA / Eligible Blended Finance Target"),
    PRIVATE_INVESTMENT(300_000L, "Private Investment Target"),
    EQUIPMENT_SPONSORSHIP(200_000L, "Equipment & Technology Sponsorship Target")
}

enum class ForecastScenario(val multiplier: Double) {
    CONSERVATIVE(0.65),
    BASE(1.0),
    UPSIDE(1.45)
}

data class FundingReadinessItem(
    val itemId: String,
    val agency: String,
    val requirement: String,
    val state: FundingReadinessState,
    val evidenceRef: String? = null
)

data class FundingExpenseAllocation(
    val expenseLineId: String,
    val description: String,
    val sourceTranche: FundingTrancheCode,
    val amountZar: Long
)

data class FundingInvestorLead(
    val leadId: String,
    val organization: String,
    val stage: InvestorPipelineStage,
    val targetTranche: FundingTrancheCode,
    val verbalInterestOnly: Boolean,
    val committedZar: Long,
    val notes: String = ""
)

data class FundingOperationResult<T>(
    val valid: Boolean,
    val statusCode: Int,
    val value: T? = null,
    val error: String? = null
)

data class FundingMonthProjection(
    val month: Int,
    val activeCustomers: Int,
    val projectedRevenueZar: Double,
    val projectedBurnZar: Double,
    val projectedNetZar: Double,
    val cumulativeCashZar: Double
)

data class Funding18MonthModel(
    val copyright: String,
    val metricType: String,
    val fundingStatus: String,
    val scenario: ForecastScenario,
    val startingMonthlyBurnZar: Double,
    val monthlyNewCustomers: Int,
    val arpuZar: Double,
    val months: List<FundingMonthProjection>
)

data class Month1ConcurrentTrack(
    val trackId: String,
    val orderIndex: Int,
    val name: String,
    val storefrontCode: String,
    val cashMechanism: String,
    val timeToFirstCash: String,
    val upfrontCashPerUnitZar: Double,
    val recurringMrrPerUnitZar: Double,
    val baseMonth1Units: Int,
    val weeklyCompoundingFactor: Double,
    val complianceGate: String
)

data class Month1TrackProjection(
    val track: Month1ConcurrentTrack,
    val projectedUnits: Int,
    val projectedUpfrontCashZar: Double,
    val projectedMrrCashZar: Double,
    val projectedMonth1TotalZar: Double,
    val metricType: String = "PROJECTION"
)

data class Month1WeeklyWave(
    val wave: Int,
    val label: String,
    val days: String,
    val concurrentTracksRunning: Int,
    val projectedWaveCashZar: Double,
    val projectedEndCumulativeZar: Double,
    val metricType: String = "PROJECTION"
)

data class Month1DayProgress(
    val day: Int,
    val wave: Int,
    val activeTracksCount: Int,
    val projectedDailyCashZar: Double,
    val cumulativeGrossCashZar: Double,
    val cumulativeNetAfterBurnZar: Double,
    val metricType: String = "PROJECTION"
)

data class Month1SimultaneousPlan(
    val copyright: String,
    val tagline: String,
    val architectureMode: String,
    val metricType: String,
    val fundingStatus: String,
    val settledActualBaseline: String,
    val scenario: ForecastScenario,
    val monthlyBurnZar: Double,
    val activeTracksCount: Int,
    val totalAvailableTracks: Int,
    val projectedUpfrontCashZar: Double,
    val projectedRecurringMrrZar: Double,
    val projectedMonth1GrossZar: Double,
    val projectedMonth1NetZar: Double,
    val breakEvenDay: Int?,
    val humanApprovalRequiredOnBots: Boolean,
    val tracks: List<Month1TrackProjection>,
    val weeklyWaves: List<Month1WeeklyWave>,
    val dailyProgression: List<Month1DayProgress>
)

object FundingCommandCentre {
    const val COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
    const val TAGLINE = "CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES."
    const val FUNDING_STATUS = "TARGET_NOT_SECURED"
    const val TOTAL_TARGET_ZAR = 2_500_000L
    const val TOTAL_RECEIVED_ZAR = 0L

    val LAUNCH_PRIORITY_MARKETS: List<String> = listOf(
        "ZA (Phoenix 4068 & Newlands East pilot)",
        "US",
        "GB",
        "AU",
        "CA"
    )

    val DEFAULT_READINESS_ITEMS: List<FundingReadinessItem> = listOf(
        FundingReadinessItem(
            itemId = "sedfa-cipc",
            agency = "SEDFA",
            requirement = "Verified CIPC registration & beneficial ownership certificate",
            state = FundingReadinessState.EVIDENCE_REQUIRED
        ),
        FundingReadinessItem(
            itemId = "sedfa-tax",
            agency = "SEDFA",
            requirement = "SARS tax compliance PIN / verification",
            state = FundingReadinessState.EVIDENCE_REQUIRED
        ),
        FundingReadinessItem(
            itemId = "sedfa-eligibility",
            agency = "SEDFA",
            requirement = "Formal blended-finance programme eligibility confirmation",
            state = FundingReadinessState.REQUIRES_SEDFA_CONFIRMATION
        ),
        FundingReadinessItem(
            itemId = "nyda-profile",
            agency = "NYDA",
            requirement = "Applicant profile & supporting documentation check",
            state = FundingReadinessState.NOT_STARTED
        ),
        FundingReadinessItem(
            itemId = "tia-rd",
            agency = "TIA",
            requirement = "Technology innovation technical validation dossier",
            state = FundingReadinessState.IN_PROGRESS
        )
    )

    /**
     * A checkbox is NOT proof of eligibility: VERIFIED requires a non-blank evidenceRef (>= 4 chars).
     */
    fun validateReadinessTransition(
        item: FundingReadinessItem,
        newState: FundingReadinessState,
        evidenceRef: String?
    ): FundingOperationResult<FundingReadinessItem> {
        val cleanRef = evidenceRef?.trim()?.takeIf { it.isNotEmpty() }
        if (newState == FundingReadinessState.VERIFIED && (cleanRef == null || cleanRef.length < 4)) {
            return FundingOperationResult(
                valid = false,
                statusCode = 422,
                error = "Readiness state VERIFIED requires an evidenceRef document identifier (a checkbox is not proof of eligibility)."
            )
        }
        return FundingOperationResult(
            valid = true,
            statusCode = 200,
            value = item.copy(state = newState, evidenceRef = cleanRef ?: item.evidenceRef)
        )
    }

    /**
     * Strictly prevents double-funding the same expense line item across tranches
     * and enforces individual tranche caps.
     */
    fun allocateExpenseLine(
        existing: Map<String, FundingExpenseAllocation>,
        expenseLineId: String,
        description: String,
        sourceTranche: FundingTrancheCode,
        amountZar: Long
    ): FundingOperationResult<FundingExpenseAllocation> {
        val normalizedId = expenseLineId.trim().uppercase()
        val cleanDesc = description.trim()
        if (normalizedId.isEmpty() || cleanDesc.isEmpty() || amountZar <= 0L) {
            return FundingOperationResult(
                valid = false,
                statusCode = 400,
                error = "Valid expenseLineId, description, and positive amountZar are required."
            )
        }
        val duplicate = existing[normalizedId]
        if (duplicate != null) {
            return FundingOperationResult(
                valid = false,
                statusCode = 409,
                error = "DOUBLE_FUNDING_BLOCKED: Expense line '$normalizedId' is already allocated to ${duplicate.sourceTranche} (R${duplicate.amountZar})."
            )
        }
        val currentTrancheTotal = existing.values
            .filter { it.sourceTranche == sourceTranche }
            .sumOf { it.amountZar }
        if (currentTrancheTotal + amountZar > sourceTranche.targetZar) {
            return FundingOperationResult(
                valid = false,
                statusCode = 422,
                error = "Tranche cap exceeded for ${sourceTranche.name}: R${currentTrancheTotal + amountZar} > R${sourceTranche.targetZar}."
            )
        }
        return FundingOperationResult(
            valid = true,
            statusCode = 201,
            value = FundingExpenseAllocation(normalizedId, cleanDesc, sourceTranche, amountZar)
        )
    }

    /**
     * Never classify verbal interest as committed investment.
     */
    fun validateInvestorLead(
        leadId: String,
        organization: String,
        stage: InvestorPipelineStage,
        targetTranche: FundingTrancheCode,
        verbalInterestOnly: Boolean,
        committedZar: Long,
        notes: String = ""
    ): FundingOperationResult<FundingInvestorLead> {
        val cleanOrg = organization.trim()
        if (cleanOrg.isEmpty() || committedZar < 0L) {
            return FundingOperationResult(
                valid = false,
                statusCode = 400,
                error = "organization and non-negative committedZar are required."
            )
        }
        if (verbalInterestOnly && committedZar > 0L) {
            return FundingOperationResult(
                valid = false,
                statusCode = 422,
                error = "Verbal interest cannot be recorded as committed investment. committedZar must remain 0 until signed approval."
            )
        }
        if (committedZar > 0L && stage != InvestorPipelineStage.APPROVED && stage != InvestorPipelineStage.CLOSED) {
            return FundingOperationResult(
                valid = false,
                statusCode = 422,
                error = "Committed investment requires stage APPROVED or CLOSED (received '${stage.name}')."
            )
        }
        return FundingOperationResult(
            valid = true,
            statusCode = 201,
            value = FundingInvestorLead(leadId, cleanOrg, stage, targetTranche, verbalInterestOnly, committedZar, notes.trim())
        )
    }

    /**
     * Editable 18-month PROJECTION model starting from ACTUAL R0.00 received funding and settled revenue.
     */
    fun build18MonthModel(
        scenario: ForecastScenario = ForecastScenario.BASE,
        startingMonthlyBurnZar: Double = 95_000.0,
        monthlyNewCustomers: Int = 30,
        arpuZar: Double = 499.0
    ): Funding18MonthModel {
        val burn = max(0.0, startingMonthlyBurnZar)
        val baseAdds = max(0, monthlyNewCustomers)
        val arpu = max(0.0, arpuZar)

        var activeCustomers = 0
        var cumulativeCashZar = 0.0
        val months = mutableListOf<FundingMonthProjection>()

        for (m in 1..18) {
            val adds = (baseAdds * scenario.multiplier * (1.0 + (m - 1) * 0.08)).roundToInt()
            activeCustomers = max(0, (activeCustomers * 0.97).roundToInt() + adds)
            val revenueZar = (activeCustomers * arpu * 100.0).roundToLong() / 100.0
            val netZar = ((revenueZar - burn) * 100.0).roundToLong() / 100.0
            cumulativeCashZar = ((cumulativeCashZar + netZar) * 100.0).roundToLong() / 100.0
            months.add(
                FundingMonthProjection(
                    month = m,
                    activeCustomers = activeCustomers,
                    projectedRevenueZar = revenueZar,
                    projectedBurnZar = burn,
                    projectedNetZar = netZar,
                    cumulativeCashZar = cumulativeCashZar
                )
            )
        }

        return Funding18MonthModel(
            copyright = COPYRIGHT,
            metricType = "PROJECTION",
            fundingStatus = FUNDING_STATUS,
            scenario = scenario,
            startingMonthlyBurnZar = burn,
            monthlyNewCustomers = baseAdds,
            arpuZar = arpu,
            months = months
        )
    }

    val MONTH1_CONCURRENT_TRACKS: List<Month1ConcurrentTrack> = listOf(
        Month1ConcurrentTrack(
            trackId = "IC_BPO_DEPOSITS",
            orderIndex = 1,
            name = "Illuminated-Connect Zero-R0 BPO & Wholesale Upfront Deposits",
            storefrontCode = "ILLUMINATED_CONNECT",
            cashMechanism = "100% paid SKUs (GhostBridge R4,499+R1,499 deposit; Startup BPO R8,499+R1,499; Wholesale 40-Seat R12,999+R1,499) + 7-day escrow pilot",
            timeToFirstCash = "0–48 hours (HTTP 402 Escrow)",
            upfrontCashPerUnitZar = 1_499.0,
            recurringMrrPerUnitZar = 4_499.0,
            baseMonth1Units = 6,
            weeklyCompoundingFactor = 1.35,
            complianceGate = "Zero R0 tiers + HTTP 402 ESCROW_HOLD prior to BPO pod spin-up"
        ),
        Month1ConcurrentTrack(
            trackId = "AETHER_QR_ESIM",
            orderIndex = 2,
            name = "Zero-Logistics Digital QR eSIM Instant Activation",
            storefrontCode = "AETHER_NET",
            cashMechanism = "Instant GSMA SGP.22 LPA QR & USSD PIN issuance across 195 countries — zero hardware shipping lag",
            timeToFirstCash = "< 5 minutes (Instant Checkout)",
            upfrontCashPerUnitZar = 99.0,
            recurringMrrPerUnitZar = 299.0,
            baseMonth1Units = 85,
            weeklyCompoundingFactor = 1.42,
            complianceGate = "Storefront-isolated LPA strings (rsp.aether-net.super / rsp.universalconnect.group)"
        ),
        Month1ConcurrentTrack(
            trackId = "POF1_CLIENT_ODM",
            orderIndex = 3,
            name = "Client-Funded POF-1 White-Label ODM Hardware Escrow",
            storefrontCode = "POF1_FABRIC",
            cashMechanism = "100% buyer-funded factory pre-orders (EDGE-MINI R2,999 / OMNI-PRO R6,499 / CARRIER-10G R14,999)",
            timeToFirstCash = "Day 1 Escrow Lock",
            upfrontCashPerUnitZar = 6_499.0,
            recurringMrrPerUnitZar = 399.0,
            baseMonth1Units = 8,
            weeklyCompoundingFactor = 1.28,
            complianceGate = "HTTP 402 ESCROW_HOLD + typeApprovalRequired=true per ICASA/FCC/Ofcom/ETSI"
        ),
        Month1ConcurrentTrack(
            trackId = "MATRIX_AND_STAGE_SAAS",
            orderIndex = 4,
            name = "Matrix GPT™ Commercial SaaS & SwitchStage™ Flat Creator Plans",
            storefrontCode = "MATRIX_GPT",
            cashMechanism = "Cloud-instant AI workspaces (R199–R4,999/mo) & SwitchStage™ flat plans (R299/R799/mo — NO 80/20 split)",
            timeToFirstCash = "Instant Cloud Provisioning",
            upfrontCashPerUnitZar = 0.0,
            recurringMrrPerUnitZar = 449.0,
            baseMonth1Units = 42,
            weeklyCompoundingFactor = 1.38,
            complianceGate = "Server-side env keys only; zero client secrets; 7-word opt-out gate"
        ),
        Month1ConcurrentTrack(
            trackId = "CORE_MDU_AND_GUARD",
            orderIndex = 5,
            name = "CORE Verified Fibre Referrals, Bulk MDU & Switch-Guard™ Add-Ons",
            storefrontCode = "SWITCH_CORE",
            cashMechanism = "Verified address partner referral bounties + Bulk MDU estate blocks (R149–R349/unit) + Switch-Guard™ (R99/mo)",
            timeToFirstCash = "Day 1–7 Activation Window",
            upfrontCashPerUnitZar = 349.0,
            recurringMrrPerUnitZar = 249.0,
            baseMonth1Units = 34,
            weeklyCompoundingFactor = 1.32,
            complianceGate = "Authorised provider address verification before claiming coverage"
        ),
        Month1ConcurrentTrack(
            trackId = "IC_PARTNER_RESELLERS",
            orderIndex = 6,
            name = "Force-Multiplier Agency & WISP Reseller Channel (10–50 Seats)",
            storefrontCode = "ILLUMINATED_CONNECT",
            cashMechanism = "Week-1 onboarding of Agency-10 (R1,999 setup + R4,999/mo) & Reseller-50 (R4,500 setup + R14,999/mo)",
            timeToFirstCash = "Week 1 Onboarding Escrow",
            upfrontCashPerUnitZar = 1_999.0,
            recurringMrrPerUnitZar = 4_999.0,
            baseMonth1Units = 4,
            weeklyCompoundingFactor = 1.50,
            complianceGate = "KYB check + HTTP 402 escrow + curated public HTTPS partner portals only"
        ),
        Month1ConcurrentTrack(
            trackId = "SWITCHLIST_SAFE_ESCROW",
            orderIndex = 7,
            name = "SwitchList Safe-Escrow 2.0 Non-Custodial Hardware Marketplace",
            storefrontCode = "SWITCH_CORE",
            cashMechanism = "Non-custodial mediated B2B/SME router, solar & CPE transactions earning facilitation fees per trade",
            timeToFirstCash = "24–72 hours per trade",
            upfrontCashPerUnitZar = 275.0,
            recurringMrrPerUnitZar = 0.0,
            baseMonth1Units = 26,
            weeklyCompoundingFactor = 1.30,
            complianceGate = "Strictly non-custodial; blocks counterfeit/prohibited goods"
        ),
        Month1ConcurrentTrack(
            trackId = "BOT_SWARM_50_DISPATCH",
            orderIndex = 8,
            name = "50-Bot Global 6-Continent & 42-Role Omni-Industry Pipeline Swarm",
            storefrontCode = "GLOBAL_CRM_50",
            cashMechanism = "Concurrent public-HTTPS corporate & government tender ingestion across 6 continents & 5 sectors feeding Tracks 1–7",
            timeToFirstCash = "Continuous Hour-1 Pipeline Feed",
            upfrontCashPerUnitZar = 499.0,
            recurringMrrPerUnitZar = 1_299.0,
            baseMonth1Units = 14,
            weeklyCompoundingFactor = 1.48,
            complianceGate = "PENDING_CONSENT (consentGiven=false), SHA-256 contact hashes, 10-jurisdiction disclosure & human approval gate"
        )
    )

    private data class WaveDef(
        val wave: Int,
        val label: String,
        val startDay: Int,
        val endDay: Int,
        val velocityShare: Double
    )

    fun buildMonth1SimultaneousPlan(
        scenario: ForecastScenario = ForecastScenario.BASE,
        monthlyBurnZar: Double = 95_000.0,
        enabledTrackIds: Set<String>? = null
    ): Month1SimultaneousPlan {
        val burn = max(0.0, monthlyBurnZar)
        val normEnabled = enabledTrackIds
            ?.map { it.trim().uppercase() }
            ?.filter { it.isNotEmpty() }
            ?.toSet()
        val activeTracks = MONTH1_CONCURRENT_TRACKS.filter {
            normEnabled == null || normEnabled.isEmpty() || it.trackId in normEnabled
        }

        val trackProjections = activeTracks.map { t ->
            val units = max(1, (t.baseMonth1Units * scenario.multiplier).roundToInt())
            val upfront = ((units * t.upfrontCashPerUnitZar) * 100.0).roundToLong() / 100.0
            val mrr = ((units * t.recurringMrrPerUnitZar) * 100.0).roundToLong() / 100.0
            val total = ((upfront + mrr) * 100.0).roundToLong() / 100.0
            Month1TrackProjection(
                track = t,
                projectedUnits = units,
                projectedUpfrontCashZar = upfront,
                projectedMrrCashZar = mrr,
                projectedMonth1TotalZar = total
            )
        }

        val totalUpfront = ((trackProjections.sumOf { it.projectedUpfrontCashZar }) * 100.0).roundToLong() / 100.0
        val totalMrr = ((trackProjections.sumOf { it.projectedMrrCashZar }) * 100.0).roundToLong() / 100.0
        val totalGross = ((totalUpfront + totalMrr) * 100.0).roundToLong() / 100.0

        val waveDefs = listOf(
            WaveDef(1, "Wave 1 • Days 1–7 (Immediate Cash-First Launch)", 1, 7, 0.14),
            WaveDef(2, "Wave 2 • Days 8–14 (Reseller + Bot Acceleration)", 8, 14, 0.21),
            WaveDef(3, "Wave 3 • Days 15–21 (Parallel Scale & MDU Batch)", 15, 21, 0.28),
            WaveDef(4, "Wave 4 • Days 22–30 (Compounded Run-Rate Exit)", 22, 30, 0.37)
        )

        var runningCash = 0.0
        val dailyBurn = burn / 30.0
        val dailyProgression = mutableListOf<Month1DayProgress>()
        val weeklyWaves = waveDefs.map { w ->
            val daySpan = w.endDay - w.startDay + 1
            val waveCash = ((totalGross * w.velocityShare) * 100.0).roundToLong() / 100.0
            val dailySlice = waveCash / daySpan
            for (d in w.startDay..w.endDay) {
                val intraSlope = 0.85 + 0.3 * ((d - w.startDay).toDouble() / max(1, daySpan - 1))
                val dayCash = ((dailySlice * intraSlope) * 100.0).roundToLong() / 100.0
                runningCash = ((runningCash + dayCash) * 100.0).roundToLong() / 100.0
                dailyProgression.add(
                    Month1DayProgress(
                        day = d,
                        wave = w.wave,
                        activeTracksCount = activeTracks.size,
                        projectedDailyCashZar = dayCash,
                        cumulativeGrossCashZar = runningCash,
                        cumulativeNetAfterBurnZar = ((runningCash - dailyBurn * d) * 100.0).roundToLong() / 100.0
                    )
                )
            }
            Month1WeeklyWave(
                wave = w.wave,
                label = w.label,
                days = "${w.startDay}-${w.endDay}",
                concurrentTracksRunning = activeTracks.size,
                projectedWaveCashZar = waveCash,
                projectedEndCumulativeZar = runningCash
            )
        }

        val day30Gross = dailyProgression.lastOrNull()?.cumulativeGrossCashZar ?: 0.0
        val netMonth1 = ((day30Gross - burn) * 100.0).roundToLong() / 100.0
        val breakEvenDay = dailyProgression.firstOrNull {
            it.cumulativeNetAfterBurnZar >= 0.0 && it.cumulativeGrossCashZar > 0.0
        }?.day

        return Month1SimultaneousPlan(
            copyright = COPYRIGHT,
            tagline = TAGLINE,
            architectureMode = "SIMULTANEOUS_MONTH1_WAVE_PROGRESSION",
            metricType = "PROJECTION",
            fundingStatus = FUNDING_STATUS,
            settledActualBaseline = "ACTUAL R0.00",
            scenario = scenario,
            monthlyBurnZar = burn,
            activeTracksCount = activeTracks.size,
            totalAvailableTracks = MONTH1_CONCURRENT_TRACKS.size,
            projectedUpfrontCashZar = totalUpfront,
            projectedRecurringMrrZar = totalMrr,
            projectedMonth1GrossZar = day30Gross,
            projectedMonth1NetZar = netMonth1,
            breakEvenDay = breakEvenDay,
            humanApprovalRequiredOnBots = true,
            tracks = trackProjections,
            weeklyWaves = weeklyWaves,
            dailyProgression = dailyProgression
        )
    }
}
