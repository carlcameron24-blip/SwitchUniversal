package com.example.switchuniversal.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.switchuniversal.auth.GoogleSignInButton
import com.example.switchuniversal.data.model.NodeStatus
import com.example.switchuniversal.data.model.OperationalLog
import com.example.switchuniversal.data.model.TelemetryNode
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.switchuniversal.ui.components.GroupArchitectureBlueprintCard
import com.example.switchuniversal.ui.components.SwitchBrandLogoBadge
import com.example.switchuniversal.ui.viewmodel.SpeedBenchmarkState
import com.example.ui.theme.*
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun NocDashboardScreen(
    speedBenchmark: SpeedBenchmarkState,
    onRunBenchmark: () -> Unit,
    onNavigateCatalog: () -> Unit,
    onOpenUssd: () -> Unit,
    onCallHotline: () -> Unit,
    onSelectNode: (TelemetryNode) -> Unit = {},
    currentUser: FirebaseUser? = null,
    operationalLogs: List<OperationalLog> = emptyList(),
    isLogsLoading: Boolean = false,
    logsError: String? = null,
    onAuthSuccess: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onAddLog: (String, String, String, String, String, Double?) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteLog: (String) -> Unit = {},
    onNavigateLogs: () -> Unit = {},
    onOpenGroupHub: () -> Unit = {},
    onOpenAetherNet: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var logSearchQuery by remember { mutableStateOf("") }
    val filteredDashboardLogs = remember(operationalLogs, logSearchQuery) {
        if (logSearchQuery.isBlank()) {
            operationalLogs
        } else {
            val query = logSearchQuery.trim()
            operationalLogs.filter { log ->
                log.title.contains(query, ignoreCase = true) ||
                log.description.contains(query, ignoreCase = true) ||
                log.details.contains(query, ignoreCase = true)
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("noc_dashboard_screen"),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Hero Banner with Generated Durban NOC Image + Full Official Logo Showcase
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .testTag("noc_hero_banner")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.switch_network_hero),
                    contentDescription = "Switch Universal Central NOC",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Gradient overlay that blends smoothly into the quantum backdrop
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x33030816),
                                    QuantumNavyDark.copy(alpha = 0.55f),
                                    QuantumNavyDark.copy(alpha = 0.92f)
                                )
                            )
                        )
                )

                // Prominent full Switch Universal orbital logo badge in top-end corner
                SwitchBrandLogoBadge(
                    size = 78.dp,
                    showGlowHalo = true,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 14.dp, end = 16.dp)
                        .testTag("noc_hero_full_logo")
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(PhotonicsGreen)
                        )
                        Text(
                            text = "af-south-1 • AWS & CLOUDFLARE EDGE ACTIVE",
                            color = PhotonicsGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = "Global NOC Command Center",
                        color = NeutralTextWhite,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Mount Edgecombe / uMhlanga Gateway • Phoenix 4068 & 195 Countries",
                        color = NeutralTextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Full-Width Ecosystem Architecture Blueprint (All 8 Entities + Full Logo)
        item {
            GroupArchitectureBlueprintCard(
                onOpenGroupHub = onOpenGroupHub,
                onOpenAetherNet = onOpenAetherNet,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // Live Speed & Latency Benchmark Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("benchmark_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.88f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Real-Time Telemetry & SLA Benchmark",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        // Benchmark button
                        Button(
                            onClick = onRunBenchmark,
                            enabled = !speedBenchmark.isRunning,
                            modifier = Modifier.testTag("run_benchmark_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = Color.Black
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            if (speedBenchmark.isRunning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = Color.Black,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Testing...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Test SLA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (speedBenchmark.isRunning) {
                        LinearProgressIndicator(
                            progress = { speedBenchmark.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = ElectricCyan,
                            trackColor = QuantumNavyDark
                        )
                    }

                    Text(
                        text = speedBenchmark.statusText,
                        color = QuantumGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    // 4-Gauge Metric Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBox(
                            title = "Core Latency",
                            value = "${speedBenchmark.pingMs} ms",
                            subText = "Mount Edgecombe",
                            color = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "Failover SLA",
                            value = "${speedBenchmark.failoverLatencyMs} ms",
                            subText = "<4.2ms Benchmark",
                            color = PhotonicsGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetricBox(
                            title = "Download Speed",
                            value = "${speedBenchmark.downloadSpeedMbps} M",
                            subText = "10G XGS-PON Symmetrical",
                            color = ElectricCyanDim,
                            modifier = Modifier.weight(1f)
                        )
                        MetricBox(
                            title = "Upload Speed",
                            value = "${speedBenchmark.uploadSpeedMbps} M",
                            subText = "Full Optical Symmetrical",
                            color = QuantumGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Quick Operations Action Row
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "24/7 Operations Quick Rails",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickActionCard(
                        title = "Zero-Data USSD",
                        subtitle = "*120*789# Dial",
                        icon = Icons.Default.Dialpad,
                        tint = PhotonicsGreen,
                        onClick = onOpenUssd,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "Canonical V35",
                        subtitle = "Browse Circuits",
                        icon = Icons.Default.ShoppingBag,
                        tint = ElectricCyan,
                        onClick = onNavigateCatalog,
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "WhatsApp NOC",
                        subtitle = "+27 73 377 7093",
                        icon = Icons.Default.SupportAgent,
                        tint = QuantumGold,
                        onClick = onCallHotline,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Live Nodes Section
        item {
            Text(
                text = "Distribution Nodes & Telemetry Infrastructure",
                color = NeutralTextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 8.dp)
            )
        }

        items(SwitchRepository.telemetryNodes) { node ->
            NodeTelemetryItem(node = node, onClick = { onSelectNode(node) })
        }

        // Synchronized Operational Logs (Cloud Firestore)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (currentUser != null) PhotonicsGreen else QuantumGold)
                    )
                    Text(
                        text = "Synchronized Operational Logs",
                        color = NeutralTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (currentUser != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(PhotonicsGreen.copy(alpha = 0.15f))
                                .border(1.dp, PhotonicsGreen.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Cloud Synced",
                                color = PhotonicsGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "View All →",
                        color = ElectricCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onNavigateLogs() }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        if (operationalLogs.isNotEmpty()) {
            item {
                OutlinedTextField(
                    value = logSearchQuery,
                    onValueChange = { logSearchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("noc_logs_search_bar"),
                    placeholder = {
                        Text(
                            text = "Filter logs by title or description...",
                            color = NeutralTextSubtle,
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (logSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { logSearchQuery = "" },
                                modifier = Modifier.testTag("noc_clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = NeutralTextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = QuantumNavySurface,
                        unfocusedContainerColor = QuantumNavySurface,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = QuantumNavyBorder,
                        focusedTextColor = NeutralTextWhite,
                        unfocusedTextColor = NeutralTextWhite,
                        cursorColor = ElectricCyan
                    ),
                    singleLine = true
                )
            }
        }

        if (currentUser == null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("auth_cloud_sync_card"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(QuantumNavyDark)
                                    .border(1.dp, ElectricCyan, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudSync,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Cross-Device Operational Sync",
                                    color = NeutralTextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Connect via Google Sign-In to synchronize SLA benchmarks, circuit failovers, and QR activations across your devices via Enterprise Firestore.",
                                    color = NeutralTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        GoogleSignInButton(
                            modifier = Modifier.fillMaxWidth(),
                            onAuthSuccess = onAuthSuccess,
                            onAuthError = {}
                        )
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.7f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Authenticated Node Operator",
                                color = NeutralTextMuted,
                                fontSize = 10.sp
                            )
                            Text(
                                text = currentUser.email ?: currentUser.uid.take(12),
                                color = ElectricCyan,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onAddLog(
                                        "SPEED_BENCHMARK",
                                        "10G Dual-Bonded SLA Sync Test",
                                        "Latency: 1.8ms | <4.2ms SLA verified across af-south-1",
                                        "Mount Edgecombe Central NOC",
                                        "SUCCESS",
                                        1.8
                                    )
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Sync Log", fontSize = 10.sp, color = ElectricCyan)
                            }
                            TextButton(
                                onClick = onSignOut,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Sign Out", fontSize = 10.sp, color = NeutralTextMuted)
                            }
                        }
                    }
                }
            }

            if (isLogsLoading && operationalLogs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = ElectricCyan,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            if (logsError != null) {
                item {
                    Text(
                        text = "Sync Notice: $logsError",
                        color = QuantumGold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            if (operationalLogs.isEmpty() && !isLogsLoading) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface)
                    ) {
                        Text(
                            text = "No operational logs stored yet. Run an SLA Benchmark or scan a QR code to create and synchronize operational logs across devices.",
                            color = NeutralTextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else if (filteredDashboardLogs.isEmpty() && operationalLogs.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("noc_logs_empty_search"),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface)
                    ) {
                        Text(
                            text = "No operational logs match \"$logSearchQuery\".",
                            color = NeutralTextMuted,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(filteredDashboardLogs) { log ->
                    OperationalLogCard(
                        log = log,
                        onDelete = { onDeleteLog(log.id) }
                    )
                }
            }
        }

        // Governance Notice
        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
        }
    }
}

@Composable
private fun OperationalLogCard(
    log: OperationalLog,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val formattedTime = remember(log.createdAt) {
        log.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Just now"
    }

    val (badgeColor, icon) = when (log.severity) {
        "CRITICAL" -> Pair(AlertRed, Icons.Default.Warning)
        "WARNING" -> Pair(QuantumGold, Icons.Default.WarningAmber)
        "SUCCESS" -> Pair(PhotonicsGreen, Icons.Default.CheckCircle)
        else -> Pair(ElectricCyan, Icons.Default.Info)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("log_${log.id}"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = log.title,
                        color = NeutralTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val (statusBg, statusFg) = when (log.status.lowercase(Locale.ROOT)) {
                        "pending" -> Pair(QuantumGold.copy(alpha = 0.2f), QuantumGold)
                        "resolved" -> Pair(PhotonicsGreen.copy(alpha = 0.2f), PhotonicsGreen)
                        else -> Pair(ElectricCyan.copy(alpha = 0.2f), ElectricCyan)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(statusBg)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = log.status.uppercase(Locale.ROOT),
                            color = statusFg,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(badgeColor.copy(alpha = 0.2f))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = log.severity,
                            color = badgeColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Delete log",
                            tint = NeutralTextSubtle,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Text(
                text = log.details,
                color = NeutralTextMuted,
                fontSize = 11.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Node: ${log.nodeLocation}",
                    color = ElectricCyan,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = formattedTime,
                    color = NeutralTextSubtle,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    subText: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(QuantumNavyDark)
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(text = title, color = NeutralTextMuted, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = color,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(text = subText, color = NeutralTextSubtle, fontSize = 9.sp)
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .testTag("quick_action_${title.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, tint.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(text = title, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text(text = subtitle, color = NeutralTextMuted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun NodeTelemetryItem(
    node: TelemetryNode,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable { onClick() }
            .testTag("node_${node.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (node.isCoreGateway) ElectricCyan.copy(alpha = 0.5f) else QuantumNavyBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(QuantumNavyDark)
                        .border(
                            1.dp,
                            if (node.isCoreGateway) ElectricCyan else PhotonicsGreen,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (node.isCoreGateway) Icons.Default.Dns else Icons.Default.Router,
                        contentDescription = null,
                        tint = if (node.isCoreGateway) ElectricCyan else PhotonicsGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = node.name,
                            color = NeutralTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        if (node.isCoreGateway) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(ElectricCyan)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "CORE HQ",
                                    color = Color.Black,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        text = "${node.location} • ${node.region}",
                        color = NeutralTextMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = node.status.label,
                        color = when (node.status) {
                            NodeStatus.ONLINE_ACTIVE -> PhotonicsGreen
                            NodeStatus.OPTIMAL -> ElectricCyan
                            NodeStatus.FAILOVER_READY -> QuantumGold
                            NodeStatus.SOLAR_ACTIVE -> PhotonicsGreen
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${node.latencyMs} ms",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${node.throughputGbps} Gbps",
                    color = ElectricCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Loss: ${node.packetLossPct}%",
                    color = NeutralTextSubtle,
                    fontSize = 9.sp
                )
            }
        }
    }
}
