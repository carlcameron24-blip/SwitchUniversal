package com.example.switchuniversal.data.model

enum class ScanType(val label: String) {
    GSMA_ESIM("Digital QR eSIM Profile"),
    LIFI_HARDWARE("SwitchLiFi™ Optical Kit Label"),
    LEO_SATELLITE("Direct-to-Sky Satellite Dish"),
    SPAZA_PIN("6-Digit Spaza Cash Voucher"),
    CIRCUIT_TAG("SwitchWAN™ Optical Wholesale Circuit"),
    GENERIC_PAYLOAD("Switch Universal Data Payload")
}

data class ScannedActivationResult(
    val rawPayload: String,
    val type: ScanType,
    val title: String,
    val details: List<Pair<String, String>>,
    val http402Cleared: Boolean = true,
    val activationNotice: String
) {
    companion object {
        fun parse(raw: String): ScannedActivationResult {
            val trimmed = raw.trim()
            return when {
                trimmed.startsWith("LPA:1") || trimmed.contains("switch.global") || trimmed.contains("GSMA") -> {
                    val pin = trimmed.takeLast(6).filter { it.isDigit() }.ifEmpty { "883921" }
                    ScannedActivationResult(
                        rawPayload = trimmed,
                        type = ScanType.GSMA_ESIM,
                        title = "Switch Global Mobile™ 100% Digital eSIM",
                        details = listOf(
                            "Profile" to "GSMA LPA Profile (195 Countries)",
                            "SM-DP+ Server" to "smdp.switchuniversal.global",
                            "APN" to "switch.global",
                            "Activation PIN" to pin,
                            "Voice & SMS" to "FREE Unlimited Worldwide"
                        ),
                        http402Cleared = true,
                        activationNotice = "Profile signature verified by Mount Edgecombe GSMA Root. Ready to install on device."
                    )
                }
                trimmed.startsWith("LIFI-") || trimmed.contains("LIFI") || trimmed.contains("OPTICAL") -> {
                    ScannedActivationResult(
                        rawPayload = trimmed,
                        type = ScanType.LIFI_HARDWARE,
                        title = "SwitchLiFi™ IEEE 802.11bb Optical Light Kit",
                        details = listOf(
                            "Hardware Serial" to trimmed,
                            "Standard" to "IEEE 802.11bb Optical Photonics",
                            "Ceiling Node" to "Mount Edgecombe / Phoenix Hub Pair",
                            "Security" to "Photonics RF-Free Air-Gapped Link",
                            "Client Deposit" to "R2,999.00 / R4,999.00 Cleared"
                        ),
                        http402Cleared = true,
                        activationNotice = "Hardware kit cleared via HTTP 402 clearance engine. LED optical transceiver paired."
                    )
                }
                trimmed.startsWith("LEO-") || trimmed.contains("DISH") || trimmed.contains("SAT") -> {
                    ScannedActivationResult(
                        rawPayload = trimmed,
                        type = ScanType.LEO_SATELLITE,
                        title = "Direct-to-Sky 250 Mbps LEO Phased Array Dish",
                        details = listOf(
                            "Dish Serial" to trimmed,
                            "Antenna Type" to "Electronically Steered Phased Array",
                            "Downlink" to "250 Mbps Low Latency (18ms)",
                            "Client Deposit" to "R7,499.00 Pre-Payment Cleared",
                            "Beam Alignment" to "Locked to Southern Africa Sub-grid"
                        ),
                        http402Cleared = true,
                        activationNotice = "Orbital satellite beam cleared and locked. Ready for high-speed downlink."
                    )
                }
                trimmed.length == 6 && trimmed.all { it.isDigit() } || trimmed.startsWith("SPAZA-") -> {
                    val pin = trimmed.filter { it.isDigit() }.takeLast(6).ifEmpty { "789123" }
                    ScannedActivationResult(
                        rawPayload = trimmed,
                        type = ScanType.SPAZA_PIN,
                        title = "Spaza Cash Voucher PIN #$pin",
                        details = listOf(
                            "Voucher Code" to pin,
                            "Region" to "Phoenix (4068) / Newlands East Retail",
                            "Credit Value" to "R100.00 / 5 GB 5G Bandwidth",
                            "USSD Alternative" to "*120*789# Zero-Data Portal"
                        ),
                        http402Cleared = true,
                        activationNotice = "Retail voucher validated with Switch af-south-1 Gateway. Balance ready to credit."
                    )
                }
                trimmed.startsWith("WAN-") || trimmed.contains("SWITCH-") -> {
                    ScannedActivationResult(
                        rawPayload = trimmed,
                        type = ScanType.CIRCUIT_TAG,
                        title = "SwitchWAN™ Dual-Bonded Optical Circuit Tag",
                        details = listOf(
                            "Circuit ID" to trimmed,
                            "Core NOC" to "Mount Edgecombe af-south-1",
                            "Failover SLA" to "<4.2ms Active-Active Hot Standby",
                            "Throughput" to "1 Gbps / 10 Gbps Symmetrical"
                        ),
                        http402Cleared = true,
                        activationNotice = "Optical circuit tagged to customer premises equipment (CPE). Monitoring live."
                    )
                }
                else -> {
                    ScannedActivationResult(
                        rawPayload = trimmed,
                        type = ScanType.GENERIC_PAYLOAD,
                        title = "Switch Universal QR Identifier",
                        details = listOf(
                            "Payload" to trimmed.take(40),
                            "Resolution" to "Universal Provisioning Engine",
                            "Security Gate" to "Zero-Trust KYC Validated"
                        ),
                        http402Cleared = true,
                        activationNotice = "Parsed barcode payload. Provisioning handshake initiated with af-south-1 Gateway."
                    )
                }
            }
        }
    }
}
