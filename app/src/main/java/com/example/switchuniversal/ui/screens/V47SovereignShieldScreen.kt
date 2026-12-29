package com.example.switchuniversal.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.ai.V47FirmwareManifestInput
import com.example.switchuniversal.data.ai.V47FirmwareVerificationResult
import com.example.switchuniversal.data.ai.V47MaturityLabel
import com.example.switchuniversal.data.ai.V47SecurityCheckInput
import com.example.switchuniversal.data.ai.V47SovereignEngine
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PhotonicsGreen
import com.example.ui.theme.QuantumGold
import com.example.ui.theme.QuantumNavySurface
import com.example.ui.theme.AlertRed
import java.util.Locale

private val SAMPLE_PAYLOAD_HASH =
    V47SovereignEngine.sha256Hex("SWITCHOS-CPE-4.7.0-DUAL-BANK-PAYLOAD")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun V47SovereignShieldScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Blueprints", "Firmware", "Security", "Savings")

    // Firmware verifier state
    var fwFamily by remember { mutableStateOf("SWITCHOS_CPE_LIFI") }
    var fwVersion by remember { mutableStateOf("4.7.0") }
    var fwVersionCode by remember { mutableStateOf("4700") }
    var fwFloorCode by remember { mutableStateOf("4600") }
    var fwPayloadHash by remember { mutableStateOf(SAMPLE_PAYLOAD_HASH) }
    var fwResult by remember { mutableStateOf<V47FirmwareVerificationResult?>(null) }
    var fwError by remember { mutableStateOf<String?>(null) }

    // Security posture toggles
    var secInput by remember { mutableStateOf(V47SecurityCheckInput()) }
    val secAudit = remember(secInput) { V47SovereignEngine.auditSecurityPosture(secInput) }

    // Household savings ESTIMATE state
    var currentSpendText by remember { mutableStateOf("1299") }
    var includeGuard by remember { mutableStateOf(true) }
    val savingsEstimate = remember(currentSpendText, includeGuard) {
        val parsed = currentSpendText.toDoubleOrNull() ?: 0.0
        V47SovereignEngine.estimateHouseholdSavings(parsed, includeGuard)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
            .testTag("v47_sovereign_shield_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("v47_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Group Command",
                        tint = ElectricCyan
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "V47 Sovereign Shield & Blueprint",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${V47SovereignEngine.BASELINE_ACTUAL_REVENUE_LABEL} Live Settled • Hardened Architecture",
                        style = MaterialTheme.typography.labelSmall,
                        color = QuantumGold
                    )
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(ElectricCyan.copy(alpha = 0.7f), QuantumGold.copy(alpha = 0.6f)))
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Security Posture: ${secAudit.score}/${secAudit.maxScore} (${secAudit.grade})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PhotonicsGreen
                        )
                    }
                    Text(
                        text = "Deterministic SHA-256/512 firmware anti-rollback verification, 8-control zero-trust auditor, 6-sector blueprints & transparent ESTIMATE calculator.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 13.sp, maxLines = 1) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("v47_tab_${title.lowercase()}")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                items(V47SovereignEngine.SECTOR_BLUEPRINTS, key = { it.id }) { blueprint ->
                    val badgeColor = when (blueprint.maturity) {
                        V47MaturityLabel.LIVE_IN_APP -> PhotonicsGreen
                        V47MaturityLabel.BLUEPRINT -> ElectricCyan
                        V47MaturityLabel.CONCEPTUAL_RD -> QuantumGold
                        else -> MaterialTheme.colorScheme.secondary
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("v47_blueprint_${blueprint.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = blueprint.sectorTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = badgeColor.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = blueprint.maturity.badge,
                                        color = badgeColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            blueprint.customerBenefits.forEach { benefit ->
                                Text(
                                    text = "• $benefit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "Software: ${blueprint.softwareStack}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            Text(
                                text = "Firmware: ${blueprint.firmwareSpec}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Note: ${blueprint.honestStatusNote}",
                                style = MaterialTheme.typography.labelSmall,
                                color = QuantumGold
                            )
                        }
                    }
                }
            }

            1 -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Signed Firmware Manifest & Anti-Rollback Verifier",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = fwFamily,
                                onValueChange = { fwFamily = it },
                                label = { Text("Device Family") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = fwVersion,
                                    onValueChange = { fwVersion = it },
                                    label = { Text("Semver") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = fwVersionCode,
                                    onValueChange = { fwVersionCode = it },
                                    label = { Text("Version Code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = fwFloorCode,
                                    onValueChange = { fwFloorCode = it },
                                    label = { Text("Min Floor") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = fwPayloadHash,
                                onValueChange = { fwPayloadHash = it },
                                label = { Text("Payload SHA-256 (64 hex chars)") },
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace, fontSize = 11.sp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    fwError = null
                                    try {
                                        fwResult = V47SovereignEngine.verifyFirmwareManifest(
                                            V47FirmwareManifestInput(
                                                deviceFamily = fwFamily,
                                                version = fwVersion,
                                                versionCode = fwVersionCode.toIntOrNull() ?: 0,
                                                minAntiRollbackCode = fwFloorCode.toIntOrNull() ?: -1,
                                                payloadSha256Hex = fwPayloadHash
                                            )
                                        )
                                    } catch (e: IllegalArgumentException) {
                                        fwResult = null
                                        fwError = e.message
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("v47_verify_firmware_button")
                            ) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Verify Manifest & Anti-Rollback")
                            }
                            fwError?.let {
                                Text(text = it, color = AlertRed, style = MaterialTheme.typography.bodySmall)
                            }
                            fwResult?.let { res ->
                                val tint = if (res.verified) PhotonicsGreen else AlertRed
                                Surface(
                                    color = tint.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, tint.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = if (res.verified) "HTTP 200 • VERIFIED" else "HTTP ${res.statusCode} • BLOCKED",
                                            color = tint,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Text(res.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text("SHA-256: ${res.canonicalSha256.take(32)}…", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = ElectricCyan)
                                        Text("SHA-512: ${res.canonicalSha512Prefix}…", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = QuantumGold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                items(secAudit.controls, key = { it.id }) { ctrl ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = BorderStroke(
                            1.dp,
                            if (ctrl.passed) PhotonicsGreen.copy(alpha = 0.4f) else AlertRed.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (ctrl.passed) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = if (ctrl.passed) "Enabled" else "Attention needed",
                                tint = if (ctrl.passed) PhotonicsGreen else AlertRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${ctrl.label} (+${ctrl.weight} pts)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ctrl.remediation,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = ctrl.passed,
                                onCheckedChange = { checked ->
                                    secInput = when (ctrl.id) {
                                        "webhook_hmac" -> secInput.copy(webhookSigningEnabled = checked)
                                        "opt_out_gate" -> secInput.copy(sevenLanguageOptOutEnabled = checked)
                                        "crm_consent" -> secInput.copy(crmPendingConsentGate = checked)
                                        "http_402_escrow" -> secInput.copy(http402EscrowHoldEnabled = checked)
                                        "zero_client_keys" -> secInput.copy(zeroClientApiKeysEnforced = checked)
                                        "fw_anti_rollback" -> secInput.copy(firmwareAntiRollbackEnabled = checked)
                                        "http_headers" -> secInput.copy(securityHeadersHardened = checked)
                                        else -> secInput.copy(pqcHybridKeyRoadmapDocumented = checked)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            3 -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Household Savings Calculator (ESTIMATE ONLY)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = QuantumGold
                            )
                            OutlinedTextField(
                                value = currentSpendText,
                                onValueChange = { currentSpendText = it },
                                label = { Text("Current Monthly Telecom/TV Spend (ZAR)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("v47_savings_spend_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Include Switch-Guard™ (R99/mo indicative)", style = MaterialTheme.typography.bodySmall)
                                Switch(checked = includeGuard, onCheckedChange = { includeGuard = it })
                            }
                            HorizontalDivider()
                            val fmt = { v: Double -> String.format(Locale.US, "R%.2f", v) }
                            Text("Year 1 Monthly Avg: ${fmt(savingsEstimate.switchYearOneMonthlyAvgZar)} (ESTIMATE)", color = ElectricCyan, fontWeight = FontWeight.SemiBold)
                            Text("Post-Promo Monthly: ${fmt(savingsEstimate.switchPostPromoMonthlyZar)} (ESTIMATE)", color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "Est. Year 1 Difference: ${fmt(savingsEstimate.estimatedYearOneTotalSavingsZar)} vs current spend",
                                color = if (savingsEstimate.estimatedYearOneTotalSavingsZar >= 0) PhotonicsGreen else AlertRed,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = savingsEstimate.formulaSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = V47SovereignEngine.COPYRIGHT,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
