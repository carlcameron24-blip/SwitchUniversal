package com.example.switchuniversal.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.ai.V70SuperMaximumEngine
import com.example.ui.theme.*
import java.util.Locale

private enum class V70Tab(val label: String) {
    OVERVIEW("Overview"),
    FIRMWARE("Firmware"),
    SOFTWARE("Software"),
    HARDWARE("Hardware"),
    SUBSIDIARIES("9 Entities")
}

@Composable
fun V70SuperMaximumScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var activeTab by remember { mutableStateOf(V70Tab.OVERVIEW) }
    var selectedSku by remember { mutableStateOf("POF1-AGG-100G-V7") }
    var nodeCount by remember { mutableIntStateOf(4) }
    var targetVer by remember { mutableStateOf("7.0.1") }
    var minVer by remember { mutableStateOf("7.0.0") }

    val estimate = remember(selectedSku, nodeCount) {
        V70SuperMaximumEngine.evaluateCapacityProfile(
            hardwareSku = selectedSku,
            nodeCount = nodeCount,
            uplinkRedundancy = 3,
            solarBackupHours = 48.0,
            regionCount = 3
        )
    }

    val antiRollback = remember(targetVer, minVer) {
        V70SuperMaximumEngine.verifyFirmwareAntiRollback(
            firmwareVersion = targetVer,
            minimumAllowedVersion = minVer,
            payloadContent = "switch-pof1-manifest-$targetVer"
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp)
            .testTag("v70_super_maximum_screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.92f)),
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(ElectricCyan.copy(alpha = 0.8f), QuantumGold.copy(alpha = 0.7f)))
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("v70_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ElectricCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = QuantumGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "DRY_RUN_ONLY • R0.00",
                                color = QuantumGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = V70SuperMaximumEngine.ARCHITECTURE_NAME,
                        color = NeutralTextWhite,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "6 Firmware • 6 Software • 6 Hardware (1G–400G) • 150 Bot Blueprints • 9 Isolated Subsidiaries",
                        color = ElectricCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Baseline: ${V70SuperMaximumEngine.BASELINE_REVENUE} | Funding: ${V70SuperMaximumEngine.FUNDING_TARGET}. All hardware tiers remain PRE_ORDER_NOT_IN_STOCK behind HTTP 402 escrow & type approval.",
                        color = NeutralTextMuted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(V70Tab.entries) { tab ->
                    FilterChip(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        label = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("v70_tab_${tab.name.lowercase(Locale.US)}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan,
                            selectedLabelColor = Color.Black,
                            containerColor = QuantumNavySurface,
                            labelColor = NeutralTextMuted
                        )
                    )
                }
            }
        }

        when (activeTab) {
            V70Tab.OVERVIEW -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = BorderStroke(1.dp, QuantumNavyBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "CAPACITY & RESILIENCE ESTIMATOR (ESTIMATE)",
                                color = QuantumGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(V70SuperMaximumEngine.hardwarePlatforms) { hw ->
                                    FilterChip(
                                        selected = selectedSku == hw.sku,
                                        onClick = { selectedSku = hw.sku },
                                        label = { Text("${hw.fabricTierGbps}G", fontSize = 11.sp) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Nodes: $nodeCount", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Row {
                                    IconButton(
                                        onClick = { if (nodeCount > 1) nodeCount-- },
                                        modifier = Modifier.testTag("v70_nodes_minus")
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease nodes", tint = ElectricCyan, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(
                                        onClick = { if (nodeCount < 100) nodeCount++ },
                                        modifier = Modifier.testTag("v70_nodes_plus")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase nodes", tint = ElectricCyan, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                V70MiniKpi("Bonded Fabric", "${estimate.effectiveBondedGbps} Gbps", ElectricCyan)
                                V70MiniKpi("Target Avail", "${estimate.targetAvailabilityPct}%", PhotonicsGreen)
                                V70MiniKpi("Solar Bank", "${estimate.requiredBatteryKwh} kWh", QuantumGold)
                            }
                            Text(
                                text = "HTTP 402 Escrow Deposit: R${String.format(Locale.US, "%,d", estimate.odmEscrowDepositZar)} • Founder Capex: R0 • ${estimate.telemetryEventsPerSec} events/s (10 Hz)",
                                color = NeutralTextMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = BorderStroke(1.dp, if (antiRollback.antiRollbackPassed) PhotonicsGreen.copy(alpha = 0.6f) else AlertRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(
                                    imageVector = if (antiRollback.antiRollbackPassed) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (antiRollback.antiRollbackPassed) PhotonicsGreen else AlertRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "FIRMWARE ANTI-ROLLBACK GATE",
                                    color = NeutralTextWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { targetVer = "7.0.1"; minVer = "7.0.0" },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("v70_test_valid_ota"),
                                    colors = ButtonDefaults.buttonColors(containerColor = PhotonicsGreen, contentColor = Color.Black)
                                ) { Text("Test Valid 7.0.1", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { targetVer = "6.9.0"; minVer = "7.0.0" },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("v70_test_downgrade_ota"),
                                    border = BorderStroke(1.dp, AlertRed)
                                ) { Text("Test Downgrade", fontSize = 11.sp, color = AlertRed) }
                            }
                            Text(
                                text = "Gate: ${antiRollback.gateState}",
                                color = if (antiRollback.antiRollbackPassed) PhotonicsGreen else AlertRed,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            V70Tab.FIRMWARE -> {
                items(V70SuperMaximumEngine.firmwareBlueprints, key = { it.id }) { fw ->
                    V70DetailCard(
                        title = "${fw.code} — ${fw.name}",
                        badge = fw.maturity,
                        body = fw.summary,
                        meta = "${fw.layer} • ${fw.cryptoProfile}",
                        accent = ElectricCyan
                    )
                }
            }

            V70Tab.SOFTWARE -> {
                items(V70SuperMaximumEngine.softwarePlanes, key = { it.id }) { sw ->
                    V70DetailCard(
                        title = "${sw.code} — ${sw.name}",
                        badge = sw.repoStatus,
                        body = sw.scaleTarget,
                        meta = sw.domain,
                        accent = if (sw.repoStatus == "LIVE_IN_REPO") PhotonicsGreen else QuantumGold
                    )
                }
            }

            V70Tab.HARDWARE -> {
                items(V70SuperMaximumEngine.hardwarePlatforms, key = { it.id }) { hw ->
                    V70DetailCard(
                        title = hw.name,
                        badge = "${hw.fabricTierGbps}G • ${hw.maturity}",
                        body = hw.uplinkInterfaces,
                        meta = "SKU: ${hw.sku} • ${hw.estimatedPowerWatts}W • R${String.format(Locale.US, "%,d", hw.odmDepositZar)} ODM dep (${hw.stockStatus})",
                        accent = QuantumGold
                    )
                }
            }

            V70Tab.SUBSIDIARIES -> {
                items(V70SuperMaximumEngine.subsidiaryUpgrades, key = { it.code }) { sub ->
                    V70DetailCard(
                        title = sub.displayName,
                        badge = "ISOLATED • ${sub.revenueActual}",
                        body = sub.capacityEnvelope,
                        meta = "${sub.firmwareCount} FW • ${sub.softwareCount} SW • HW: ${sub.hardwareTargets}",
                        accent = ElectricCyan
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Security, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(14.dp))
                Text(
                    text = V70SuperMaximumEngine.COPYRIGHT,
                    color = NeutralTextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun V70MiniKpi(label: String, value: String, color: Color) {
    Column {
        Text(label, color = NeutralTextMuted, fontSize = 10.sp)
        Text(value, color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun V70DetailCard(title: String, badge: String, body: String, meta: String, accent: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = BorderStroke(1.dp, QuantumNavyBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Text(title, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                Surface(shape = RoundedCornerShape(6.dp), color = accent.copy(alpha = 0.14f), border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))) {
                    Text(badge, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Text(body, color = NeutralTextWhite.copy(alpha = 0.88f), fontSize = 11.sp, lineHeight = 16.sp)
            Text(meta, color = NeutralTextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }
    }
}
