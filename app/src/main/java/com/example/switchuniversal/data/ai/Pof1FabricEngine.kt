package com.example.switchuniversal.data.ai

import java.security.MessageDigest
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * POF-1 Planetary Omni-Fabric v2.0 Engine — Android Parity
 * with server/src/ai/pof1-fabric.ts & public/pof1-fabric.html.
 *
 * Covers:
 * - GPS RF Link Alignment Planner (Haversine distance, azimuth, k=4/3 elevation, F1 Fresnel, FSPL)
 * - 195-Country Regulatory Geofencer (ICASA/FCC/Ofcom/ETSI/ACMA/ISED + GLOBAL fail-safe)
 * - Client-Funded White-Label ODM Hardware Pre-Orders (HTTP 402 ESCROW_HOLD)
 * - OpenWrt/Linux MPTCP + CAKE QoS, C/eBPF packet steerer, 250ms RF telemetry, 0ms XOR FEC blueprints
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 * Tagline: CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES.
 */

data class Pof1HardwareSku(
    val sku: String,
    val name: String,
    val priceZar: Long,
    val stockStatus: String = "PRE_ORDER_NOT_IN_STOCK",
    val metricType: String = "BLUEPRINT"
)

data class Pof1RegulatoryProfile(
    val jurisdictionCode: String,
    val regulator: String,
    val regionLabel: String,
    val maxEirpDbm60Ghz: Int?,
    val typeApprovalRequired: Boolean = true,
    val preLicensedClaim: Boolean = false
)

data class Pof1RfLinkResult(
    val valid: Boolean,
    val statusCode: Int,
    val metricType: String = "ESTIMATE",
    val distanceKm: Double = 0.0,
    val azimuthAToBDeg: Double = 0.0,
    val azimuthBToADeg: Double = 0.0,
    val elevationAToBDeg: Double = 0.0,
    val fresnelF1MidpointMeters: Double = 0.0,
    val fsplDb: Double = 0.0,
    val error: String? = null
)

data class Pof1EscrowPreOrder(
    val orderId: String,
    val sku: String,
    val quantity: Int,
    val totalZar: Long,
    val httpStatus: Int,
    val gateState: String,
    val regulator: String,
    val auditHashSha256: String
)

object Pof1FabricEngine {
    const val COPYRIGHT = "© 2026 Switch Universal Connect Integrated (Pty) Ltd"
    const val TAGLINE = "CONNECTING PEOPLE, PROVIDERS AND POSSIBILITIES."
    const val COVERAGE_ARCHITECTURE_COUNTRIES = 195
    private const val EARTH_RADIUS_KM = 6371.0
    private const val EFFECTIVE_EARTH_RADIUS_KM = EARTH_RADIUS_KM * (4.0 / 3.0)

    val ODM_CATALOG: List<Pof1HardwareSku> = listOf(
        Pof1HardwareSku("POF1-EDGE-MINI", "POF-1 Edge Mini", 2_999L),
        Pof1HardwareSku("POF1-OMNI-PRO", "POF-1 Omni Pro", 6_499L),
        Pof1HardwareSku("POF1-CARRIER-10G", "POF-1 Carrier 10G", 14_999L)
    )

    val ARCHITECTURE_BLUEPRINTS: List<String> = listOf(
        "OpenWrt/Linux MPTCP + CAKE QoS",
        "C/eBPF Kernel Packet Steerer",
        "250ms RF Telemetry Daemon",
        "0ms XOR Forward Error Correction (FEC)"
    )

    val REGULATORY_PROFILES: Map<String, Pof1RegulatoryProfile> = mapOf(
        "ZA" to Pof1RegulatoryProfile("ZA", "ICASA", "South Africa (Launch Pilot Priority)", 40),
        "US" to Pof1RegulatoryProfile("US", "FCC", "United States", 40),
        "GB" to Pof1RegulatoryProfile("GB", "Ofcom", "United Kingdom", 40),
        "EU" to Pof1RegulatoryProfile("EU", "ETSI", "European Union / EEA", 40),
        "AU" to Pof1RegulatoryProfile("AU", "ACMA", "Australia", 40),
        "CA" to Pof1RegulatoryProfile("CA", "ISED", "Canada", 40),
        "GLOBAL" to Pof1RegulatoryProfile("GLOBAL", "REQUIRES_LOCAL_TYPE_APPROVAL", "195-Country Default", null)
    )

    fun planRfLink(
        latA: Double,
        lonA: Double,
        elevAMeters: Double = 15.0,
        latB: Double,
        lonB: Double,
        elevBMeters: Double = 15.0,
        frequencyGhz: Double = 60.0
    ): Pof1RfLinkResult {
        if (latA !in -90.0..90.0 || latB !in -90.0..90.0 ||
            lonA !in -180.0..180.0 || lonB !in -180.0..180.0 ||
            frequencyGhz <= 0.0
        ) {
            return Pof1RfLinkResult(
                valid = false,
                statusCode = 400,
                error = "Valid WGS84 coordinates and positive frequencyGhz are required."
            )
        }

        val phi1 = Math.toRadians(latA)
        val phi2 = Math.toRadians(latB)
        val dPhi = Math.toRadians(latB - latA)
        val dLam = Math.toRadians(lonB - lonA)

        val a = sin(dPhi / 2).pow(2) + cos(phi1) * cos(phi2) * sin(dLam / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(max(0.0, 1.0 - a)))
        val distanceKm = max(0.001, EARTH_RADIUS_KM * c)

        val y = sin(dLam) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLam)
        val azimuthAToB = (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
        val azimuthBToA = (azimuthAToB + 180.0) % 360.0

        val earthBulgeDropMeters = ((distanceKm * distanceKm) / (2.0 * EFFECTIVE_EARTH_RADIUS_KM)) * 1000.0
        val elevationDeg = Math.toDegrees(atan2(elevBMeters - elevAMeters - earthBulgeDropMeters, distanceKm * 1000.0))

        val fresnelF1 = 8.657 * sqrt(distanceKm / frequencyGhz)
        val fsplDb = 92.45 + 20.0 * log10(distanceKm) + 20.0 * log10(frequencyGhz)

        return Pof1RfLinkResult(
            valid = true,
            statusCode = 200,
            distanceKm = round2(distanceKm),
            azimuthAToBDeg = round2(azimuthAToB),
            azimuthBToADeg = round2(azimuthBToA),
            elevationAToBDeg = round2(elevationDeg),
            fresnelF1MidpointMeters = round2(fresnelF1),
            fsplDb = round2(fsplDb)
        )
    }

    fun lookupRegulatoryGeofence(countryCode: String?): Pof1RegulatoryProfile {
        val code = countryCode?.trim()?.uppercase().orEmpty()
        return REGULATORY_PROFILES[code] ?: REGULATORY_PROFILES.getValue("GLOBAL")
    }

    fun createOdmPreOrderEscrow(
        sku: String,
        quantity: Int = 1,
        countryCode: String = "ZA",
        orderId: String = "POF1-PREVIEW"
    ): Pof1EscrowPreOrder? {
        val item = ODM_CATALOG.firstOrNull { it.sku == sku.trim().uppercase() } ?: return null
        if (quantity !in 1..500) return null
        val reg = lookupRegulatoryGeofence(countryCode)
        val total = item.priceZar * quantity
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$orderId|${item.sku}|$quantity|$total|${reg.jurisdictionCode}".toByteArray())
            .joinToString("") { "%02x".format(it) }
            .take(32)
        return Pof1EscrowPreOrder(
            orderId = orderId,
            sku = item.sku,
            quantity = quantity,
            totalZar = total,
            httpStatus = 402,
            gateState = "ESCROW_HOLD",
            regulator = reg.regulator,
            auditHashSha256 = digest
        )
    }

    private fun round2(v: Double): Double = (v * 100.0).roundToLong() / 100.0
    private fun round1(v: Double): Double = (v * 10.0).roundToLong() / 10.0
    private fun round3(v: Double): Double = (v * 1000.0).roundToLong() / 1000.0

    val SIGNATURE_BEARERS: List<SignatureBearerSpec> = listOf(
        SignatureBearerSpec("FIBRE", "Switch True Fibre™", "CORE (01)", 500, 4, 0.995, solarBacked = false, isControlPlane = false),
        SignatureBearerSpec("MMWAVE_60GHZ", "60 GHz mmWave / FSO PtP", "POF-1 (05)", 1000, 2, 0.985, solarBacked = false, isControlPlane = false),
        SignatureBearerSpec("SOLAR_MESH_5_8", "5.8 GHz Solar Mesh", "Illuminated-Connect (02)", 250, 8, 0.992, solarBacked = true, isControlPlane = false),
        SignatureBearerSpec("SWITCHWAN_5G", "SwitchWAN™ LTE/5G", "CORE (01)", 300, 22, 0.990, solarBacked = false, isControlPlane = false),
        SignatureBearerSpec("AETHER_SAT_ESIM", "AETHER-NeT Multi-Orbit eSIM", "AETHER-NeT (03)", 150, 38, 0.993, solarBacked = true, isControlPlane = false),
        SignatureBearerSpec("SWITCH_LIFI", "SwitchLiFi™ Indoor Optical", "Illuminated-Connect (02)", 200, 3, 0.988, solarBacked = false, isControlPlane = false),
        SignatureBearerSpec("USSD_CONTROL", "Offline USSD (*120*789#)", "CORE / AETHER-NeT", 0, 1200, 0.997, solarBacked = true, isControlPlane = true)
    )

    val SIGNATURE_BUILT_IN_TOOLS: List<String> = listOf(
        "POF-1 GPS RF Link Planner (k=4/3, F1, FSPL, rain-fade)",
        "195-Country Regulatory Geofencer (ICASA/FCC/Ofcom/ETSI/ACMA/ISED)",
        "OpenWrt MPTCP + CAKE QoS + C/eBPF XDP Packet Steerer",
        "250ms RF Telemetry Daemon + Inline 0ms XOR FEC",
        "Zero-Trust Shield (SHA-256/512 + 7-Lang Opt-Out + 10 Laws)",
        "GSMA SGP.22 eSIM + USSD (*120*789#) + HTTP 402 Escrow"
    )

    fun computeSignatureOmniBond(
        bearerIds: Set<String>,
        mode: SignatureBondMode = SignatureBondMode.BALANCED,
        scenario: SignatureOutageScenario = SignatureOutageScenario.CLEAR_SKY,
        countryCode: String = "ZA"
    ): SignatureBondResult? {
        val selected = SIGNATURE_BEARERS.filter { it.id in bearerIds }
        if (selected.isEmpty()) return null

        val reg = lookupRegulatoryGeofence(countryCode)

        data class Scored(
            val spec: SignatureBearerSpec,
            val status: String,
            val effectiveMbps: Int,
            val effectiveRttMs: Int,
            val effectiveAvail: Double,
            val score: Double
        )

        val scored = selected.map { spec ->
            var status = if (spec.isControlPlane) "CONTROL_PLANE" else "ACTIVE"
            var mbps = spec.nominalMbps
            var rtt = spec.nominalRttMs
            var avail = spec.nominalAvailability

            if (!spec.isControlPlane) {
                when {
                    scenario == SignatureOutageScenario.HEAVY_RAIN_60GHZ && spec.id == "MMWAVE_60GHZ" -> {
                        status = "DEGRADED"
                        mbps = (spec.nominalMbps * 0.2).roundToLong().toInt()
                        rtt = spec.nominalRttMs + 9
                        avail = 0.90
                    }
                    scenario == SignatureOutageScenario.FIBRE_CUT && spec.id == "FIBRE" -> {
                        status = "OFFLINE"
                        mbps = 0
                        avail = 0.0
                    }
                    scenario == SignatureOutageScenario.POWER_OUTAGE && !spec.solarBacked -> {
                        if (spec.id in setOf("FIBRE", "MMWAVE_60GHZ", "SWITCH_LIFI")) {
                            status = "OFFLINE"
                            mbps = 0
                            avail = 0.0
                        } else {
                            status = "DEGRADED"
                            mbps = (spec.nominalMbps * 0.65).roundToLong().toInt()
                            rtt = (spec.nominalRttMs * 1.35).roundToLong().toInt()
                            avail = 0.95
                        }
                    }
                    scenario == SignatureOutageScenario.MOBILE_CONGESTION && spec.id == "SWITCHWAN_5G" -> {
                        status = "DEGRADED"
                        mbps = (spec.nominalMbps * 0.35).roundToLong().toInt()
                        rtt = 68
                        avail = 0.94
                    }
                }
            }

            val solarBoost = if (mode == SignatureBondMode.OFF_GRID_SOLAR && spec.solarBacked) 1.8 else 1.0
            val score = if (!spec.isControlPlane && mbps > 0) {
                (mbps * solarBoost) / max(rtt.toDouble(), 1.0).pow(mode.latencyBias * 0.35)
            } else 0.0

            Scored(spec, status, mbps, rtt, avail, score)
        }

        val totalScore = scored.sumOf { it.score }
        val healthyIdx = scored.indices.filter { !scored[it].spec.isControlPlane && scored[it].effectiveMbps > 0 }
        val weights = IntArray(scored.size)
        var assigned = 0
        healthyIdx.forEachIndexed { pos, idx ->
            val pct = if (pos == healthyIdx.lastIndex) {
                max(0, 100 - assigned)
            } else {
                ((scored[idx].score / max(totalScore, 1.0)) * 100.0).roundToLong().toInt()
            }
            weights[idx] = pct
            assigned += pct
        }

        val states = scored.mapIndexed { idx, s ->
            SignatureBearerState(
                id = s.spec.id,
                name = s.spec.name,
                status = s.status,
                effectiveMbps = s.effectiveMbps,
                effectiveRttMs = s.effectiveRttMs,
                steeringWeightPct = weights[idx],
                solarBacked = s.spec.solarBacked,
                isControlPlane = s.spec.isControlPlane
            )
        }

        val rawSum = healthyIdx.sumOf { scored[it].effectiveMbps }
        val bonded = round1(rawSum * (1.0 - mode.xorFecOverhead) * mode.mptcpEfficiency)
        val failProb = healthyIdx.fold(1.0) { acc, i -> acc * (1.0 - scored[i].effectiveAvail) }
        val availPct = if (healthyIdx.isNotEmpty()) minOf(99.999, round3((1.0 - failProb) * 100.0)) else 0.0
        val minRtt = if (healthyIdx.isNotEmpty()) healthyIdx.minOf { scored[it].effectiveRttMs } else null
        val ussdOk = selected.any { it.id == "USSD_CONTROL" }

        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${selected.joinToString(",") { it.id }}|${mode.name}|${scenario.name}|${reg.jurisdictionCode}|$bonded".toByteArray())
            .joinToString("") { "%02x".format(it) }
            .take(32)

        return SignatureBondResult(
            mode = mode,
            scenario = scenario,
            rawSumMbps = rawSum,
            effectiveBondedMbps = bonded,
            parallelAvailabilityPct = availPct,
            fastestHealthyRttMs = minRtt,
            xorFecOverheadPct = (mode.xorFecOverhead * 100).roundToLong().toInt(),
            offlineUssdReachable = ussdOk,
            regulator = reg.regulator,
            profileDigestSha256 = digest,
            bearers = states
        )
    }
}

enum class SignatureBondMode(
    val label: String,
    val xorFecOverhead: Double,
    val mptcpEfficiency: Double,
    val latencyBias: Double
) {
    BALANCED("Balanced", 0.08, 0.86, 1.0),
    LOW_LATENCY("Low Latency", 0.05, 0.82, 2.2),
    STORM_RESILIENCE("Storm Hard", 0.16, 0.80, 0.7),
    ZERO_DOWNTIME_BPO("BPO SLA", 0.14, 0.84, 1.3),
    OFF_GRID_SOLAR("Off-Grid", 0.12, 0.82, 0.8)
}

enum class SignatureOutageScenario(val label: String) {
    CLEAR_SKY("Clear Sky"),
    HEAVY_RAIN_60GHZ("Heavy Rain"),
    FIBRE_CUT("Fibre Cut"),
    POWER_OUTAGE("Power Out"),
    MOBILE_CONGESTION("5G Congest")
}

data class SignatureBearerSpec(
    val id: String,
    val name: String,
    val storefront: String,
    val nominalMbps: Int,
    val nominalRttMs: Int,
    val nominalAvailability: Double,
    val solarBacked: Boolean,
    val isControlPlane: Boolean
)

data class SignatureBearerState(
    val id: String,
    val name: String,
    val status: String,
    val effectiveMbps: Int,
    val effectiveRttMs: Int,
    val steeringWeightPct: Int,
    val solarBacked: Boolean,
    val isControlPlane: Boolean
)

data class SignatureBondResult(
    val mode: SignatureBondMode,
    val scenario: SignatureOutageScenario,
    val rawSumMbps: Int,
    val effectiveBondedMbps: Double,
    val parallelAvailabilityPct: Double,
    val fastestHealthyRttMs: Int?,
    val xorFecOverheadPct: Int,
    val offlineUssdReachable: Boolean,
    val regulator: String,
    val profileDigestSha256: String,
    val bearers: List<SignatureBearerState>,
    val metricType: String = "ESTIMATE",
    val typeApprovalRequired: Boolean = true,
    val preLicensedClaim: Boolean = false
)

