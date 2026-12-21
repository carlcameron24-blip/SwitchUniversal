package com.example.switchuniversal.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.switchuniversal.data.model.OperationalLog
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Main Composable screen displaying operational system logs fetched from the Room database (SSOT).
 * Features a dedicated search bar at the very top of the screen to filter 'OperationalLog' entries
 * by title or description, along with category filter chips, live cloud sync badges, and an extended
 * floating action button for adding manual log entries.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationalLogsScreen(
    logs: List<OperationalLog>,
    isLoading: Boolean,
    errorMessage: String?,
    onAddLog: (eventType: String, title: String, details: String, location: String, severity: String, metricValue: Double?, status: String) -> Unit,
    onDeleteLog: (String) -> Unit,
    onUpdateStatus: (String, String) -> Unit = { _, _ -> },
    onTriggerSampleLogs: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") }
    var isAddDialogOpen by remember { mutableStateOf(false) }

    val filterOptions = listOf(
        "ALL" to "All Events",
        "SPEED_BENCHMARK" to "Speed SLA",
        "CIRCUIT_FAILOVER" to "Failover",
        "HARDWARE_SCAN" to "QR Hardware",
        "ESIM_ACTIVATION" to "eSIM",
        "VOUCHER_REDEMPTION" to "Spaza PINs",
        "SYSTEM_CONNECT" to "System"
    )

    val statusFilterOptions = listOf(
        "ALL" to "All Statuses",
        "Active" to "Active",
        "Pending" to "Pending",
        "Resolved" to "Resolved"
    )

    // Filter logs strictly by title, description (details), status, or category filter
    val filteredLogs = remember(logs, searchQuery, selectedFilter, selectedStatusFilter) {
        logs.filter { log ->
            val matchesCategory = selectedFilter == "ALL" || log.eventType == selectedFilter
            val matchesStatus = selectedStatusFilter == "ALL" || log.status.equals(selectedStatusFilter, ignoreCase = true)
            val query = searchQuery.trim()
            val matchesQuery = query.isEmpty() ||
                log.title.contains(query, ignoreCase = true) ||
                log.description.contains(query, ignoreCase = true) ||
                log.details.contains(query, ignoreCase = true) ||
                log.nodeLocation.contains(query, ignoreCase = true) ||
                log.status.contains(query, ignoreCase = true)
            matchesCategory && matchesStatus && matchesQuery
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("operational_logs_screen"),
        containerColor = QuantumNavyDark,
        topBar = {
            // Pinned Top Search Bar & Header Section
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("top_search_bar_surface"),
                color = QuantumNavySurface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header Bar with status dot and matched count
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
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
                                text = "Operational Telemetry Logs",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ElectricCyan.copy(alpha = 0.15f))
                                .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${filteredLogs.size} of ${logs.size} logs",
                                color = ElectricCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Main Search Bar at the Top of Screen
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_bar_input"),
                        placeholder = {
                            Text(
                                text = "Filter logs by title or description...",
                                color = NeutralTextSubtle,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = ElectricCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                        tint = NeutralTextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = QuantumNavyDark,
                            unfocusedContainerColor = QuantumNavyDark,
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = QuantumNavyBorder,
                            focusedTextColor = NeutralTextWhite,
                            unfocusedTextColor = NeutralTextWhite,
                            cursorColor = ElectricCyan
                        ),
                        singleLine = true
                    )

                    // Event Type Filter Chips Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 2.dp)
                    ) {
                        items(filterOptions) { (key, label) ->
                            val isSelected = selectedFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedFilter = key },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = Color.Black,
                                    containerColor = QuantumNavyDark,
                                    labelColor = NeutralTextMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = if (isSelected) ElectricCyan else QuantumNavyBorder,
                                    enabled = true,
                                    selected = isSelected
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("filter_chip_$key")
                            )
                        }
                    }

                    // Status Filter Chips Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 2.dp)
                    ) {
                        items(statusFilterOptions) { (key, label) ->
                            val isSelected = selectedStatusFilter == key
                            val chipColor = when (key.lowercase(Locale.ROOT)) {
                                "pending" -> QuantumGold
                                "active" -> ElectricCyan
                                "resolved" -> PhotonicsGreen
                                else -> ElectricCyan
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStatusFilter = key },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipColor,
                                    selectedLabelColor = Color.Black,
                                    containerColor = QuantumNavyDark,
                                    labelColor = NeutralTextMuted
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = if (isSelected) chipColor else QuantumNavyBorder,
                                    enabled = true,
                                    selected = isSelected
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("filter_status_$key")
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { isAddDialogOpen = true },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Log",
                        tint = Color.Black
                    )
                },
                text = {
                    Text(
                        text = "New Log Entry",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                },
                containerColor = ElectricCyan,
                contentColor = Color.Black,
                modifier = Modifier
                    .padding(bottom = 76.dp)
                    .testTag("add_log_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            // Summary Info Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("logs_summary_card"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Room Database Telemetry (SSOT)",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "af-south-1 Gateway",
                                color = ElectricCyan,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        // Summary Metric Boxes
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatBox(
                                title = "Total Logs",
                                value = logs.size.toString(),
                                tint = ElectricCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatBox(
                                title = "Cloud Synced",
                                value = logs.count { it.isSynced }.toString(),
                                tint = PhotonicsGreen,
                                modifier = Modifier.weight(1f)
                            )
                            StatBox(
                                title = "Local Cached",
                                value = logs.count { !it.isSynced }.toString(),
                                tint = QuantumGold,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Operational Status Breakdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatBox(
                                title = "Active Status",
                                value = logs.count { it.status.equals("Active", true) }.toString(),
                                tint = ElectricCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatBox(
                                title = "Pending Status",
                                value = logs.count { it.status.equals("Pending", true) }.toString(),
                                tint = QuantumGold,
                                modifier = Modifier.weight(1f)
                            )
                            StatBox(
                                title = "Resolved Status",
                                value = logs.count { it.status.equals("Resolved", true) }.toString(),
                                tint = PhotonicsGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Active Search Query Banner
            if (searchQuery.isNotBlank()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Filtering by: \"$searchQuery\" (${filteredLogs.size} matches)",
                            color = ElectricCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Clear Filter",
                            color = QuantumGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable { searchQuery = "" }
                                .padding(4.dp)
                        )
                    }
                }
            }

            // Loading & Error States
            if (isLoading && logs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = ElectricCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            if (errorMessage != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AlertRed.copy(alpha = 0.15f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AlertRed.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = AlertRed)
                            Text(text = errorMessage, color = NeutralTextWhite, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Empty State
            if (filteredLogs.isEmpty() && !isLoading) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .testTag("logs_empty_state"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlaylistAddCheck,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (searchQuery.isNotEmpty()) "No Logs Match \"$searchQuery\"" else "No Operational Logs Found",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (searchQuery.isNotEmpty())
                                    "No entries found matching '$searchQuery' in title or description. Try searching by another keyword or reset the filter."
                                else
                                    "No system logs currently persisted in the local Room database. Tap '+ New Log Entry' or record a sample SLA benchmark to begin.",
                                color = NeutralTextMuted,
                                fontSize = 12.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            if (searchQuery.isNotEmpty()) {
                                Button(
                                    onClick = { searchQuery = "" },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text("Reset Search Filter", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = onTriggerSampleLogs,
                                    colors = ButtonDefaults.buttonColors(containerColor = QuantumNavyDark),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text("Add Sample SLA Benchmark", color = ElectricCyan, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            } else {
                // List of Operational Logs
                items(
                    items = filteredLogs,
                    key = { it.id }
                ) { log ->
                    OperationalLogDetailCard(
                        log = log,
                        onDelete = { onDeleteLog(log.id) },
                        onUpdateStatus = onUpdateStatus,
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    // Modal Dialog to Add New Manual Operational Log
    if (isAddDialogOpen) {
        AddOperationalLogDialog(
            onDismiss = { isAddDialogOpen = false },
            onConfirm = { eventType, title, details, location, severity, metric, status ->
                onAddLog(eventType, title, details, location, severity, metric, status)
                isAddDialogOpen = false
            }
        )
    }
}

@Composable
private fun StatBox(
    title: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(QuantumNavyDark)
            .border(1.dp, tint.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp)
    ) {
        Column {
            Text(text = title, color = NeutralTextSubtle, fontSize = 10.sp)
            Text(
                text = value,
                color = tint,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun OperationalLogDetailCard(
    log: OperationalLog,
    onDelete: () -> Unit,
    onUpdateStatus: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()) }
    val formattedDate = remember(log.createdAt) {
        log.createdAt?.toDate()?.let { dateFormat.format(it) } ?: "Pending Server Timestamp"
    }

    val (badgeColor, eventIcon) = when (log.eventType) {
        "SPEED_BENCHMARK" -> Pair(PhotonicsGreen, Icons.Default.Speed)
        "CIRCUIT_FAILOVER" -> Pair(QuantumGold, Icons.Default.AltRoute)
        "HARDWARE_SCAN" -> Pair(ElectricCyan, Icons.Default.QrCodeScanner)
        "ESIM_ACTIVATION" -> Pair(ElectricCyan, Icons.Default.SimCard)
        "VOUCHER_REDEMPTION" -> Pair(PhotonicsGreen, Icons.Default.ConfirmationNumber)
        "NOC_ALERT" -> Pair(AlertRed, Icons.Default.Warning)
        else -> Pair(ElectricCyan, Icons.Default.Dns)
    }

    val severityColor = when (log.severity) {
        "CRITICAL" -> AlertRed
        "WARNING" -> QuantumGold
        "SUCCESS" -> PhotonicsGreen
        else -> ElectricCyan
    }

    val (statusBg, statusFg, statusBorder) = when (log.status.lowercase(Locale.ROOT)) {
        "pending" -> Triple(QuantumGold.copy(alpha = 0.2f), QuantumGold, QuantumGold.copy(alpha = 0.6f))
        "resolved" -> Triple(PhotonicsGreen.copy(alpha = 0.2f), PhotonicsGreen, PhotonicsGreen.copy(alpha = 0.6f))
        else -> Triple(ElectricCyan.copy(alpha = 0.2f), ElectricCyan, ElectricCyan.copy(alpha = 0.6f))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .testTag("operational_log_item_${log.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header Row: Icon, Title & Status/Severity Tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(badgeColor.copy(alpha = 0.15f))
                            .border(1.dp, badgeColor.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = eventIcon,
                            contentDescription = log.eventType,
                            tint = badgeColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Column {
                        Text(
                            text = log.title,
                            color = NeutralTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = log.eventType,
                            color = NeutralTextMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Color-coded Interactive Status Badge (Pending, Active, Resolved)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(statusBg)
                            .border(1.dp, statusBorder, RoundedCornerShape(6.dp))
                            .clickable {
                                val nextStatus = when (log.status.lowercase(Locale.ROOT)) {
                                    "active" -> "Pending"
                                    "pending" -> "Resolved"
                                    else -> "Active"
                                }
                                onUpdateStatus(log.id, nextStatus)
                            }
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                            .testTag("status_badge_${log.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(statusFg)
                            )
                            Text(
                                text = log.status.uppercase(Locale.ROOT),
                                color = statusFg,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Severity Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(severityColor.copy(alpha = 0.2f))
                            .border(1.dp, severityColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = log.severity,
                            color = severityColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    IconButton(
                        onClick = onDelete
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete entry",
                            tint = NeutralTextSubtle,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Description / Details
            Text(
                text = log.details,
                color = NeutralTextMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            // Optional Metric Tag
            log.metricValue?.let { metric ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "Metric Value:", color = NeutralTextSubtle, fontSize = 10.sp)
                    Text(
                        text = if (log.eventType == "SPEED_BENCHMARK") "$metric ms (Latency)" else "$metric",
                        color = ElectricCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            HorizontalDivider(
                color = QuantumNavyBorder,
                thickness = 0.5.dp,
                modifier = Modifier.padding(vertical = 2.dp)
            )

            // Footer: Node Location, Sync State & Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = NeutralTextSubtle,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = log.nodeLocation,
                        color = NeutralTextSubtle,
                        fontSize = 10.sp
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Sync status indicator
                    if (log.isSynced) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Synced",
                                tint = PhotonicsGreen,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(text = "Synced", color = PhotonicsGreen, fontSize = 9.sp)
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = "Local Room",
                                tint = ElectricCyan,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(text = "Room Local", color = ElectricCyan, fontSize = 9.sp)
                        }
                    }

                    Text(
                        text = formattedDate,
                        color = NeutralTextSubtle,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

/**
 * Modal dialog for manually creating and inserting a new operational telemetry log.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddOperationalLogDialog(
    onDismiss: () -> Unit,
    onConfirm: (eventType: String, title: String, details: String, location: String, severity: String, metricValue: Double?, status: String) -> Unit
) {
    var eventType by remember { mutableStateOf("SPEED_BENCHMARK") }
    var title by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("Mount Edgecombe Central NOC (af-south-1)") }
    var severity by remember { mutableStateOf("INFO") }
    var status by remember { mutableStateOf("Active") }
    var metricInput by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val eventTypes = listOf(
        "SPEED_BENCHMARK",
        "CIRCUIT_FAILOVER",
        "HARDWARE_SCAN",
        "ESIM_ACTIVATION",
        "VOUCHER_REDEMPTION",
        "NOC_ALERT"
    )

    val severities = listOf("INFO", "SUCCESS", "WARNING", "CRITICAL")
    val statusOptions = listOf("Active", "Pending", "Resolved")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("add_log_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Record Operational Telemetry",
                        color = NeutralTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                // Event Type Selector Chips
                Text(text = "Event Category", color = NeutralTextMuted, fontSize = 11.sp)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(eventTypes) { type ->
                        val isSelected = eventType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { eventType = type },
                            label = { Text(type.replace("_", " "), fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = QuantumNavyDark,
                                labelColor = NeutralTextMuted
                            )
                        )
                    }
                }

                // Operational Status Selection Chips (Pending, Active, Resolved)
                Text(text = "Operational Status", color = NeutralTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    statusOptions.forEach { st ->
                        val isSelected = status == st
                        val stColor = when (st) {
                            "Pending" -> QuantumGold
                            "Resolved" -> PhotonicsGreen
                            else -> ElectricCyan
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) stColor else QuantumNavyDark)
                                .border(1.dp, stColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .clickable { status = st }
                                .padding(vertical = 6.dp)
                                .testTag("status_select_$st"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = st,
                                color = if (isSelected) Color.Black else stColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; validationError = null },
                    label = { Text("Log Title *", fontSize = 12.sp) },
                    placeholder = { Text("e.g. 10G XGS-PON SLA Verified", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_title"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NeutralTextWhite,
                        unfocusedTextColor = NeutralTextWhite,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = QuantumNavyBorder
                    )
                )

                // Details / Description Input
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it; validationError = null },
                    label = { Text("Description / Telemetry Payload *", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Latency 1.8ms, Downlink 989 Mbps, SLA <4.2ms guaranteed", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_details"),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NeutralTextWhite,
                        unfocusedTextColor = NeutralTextWhite,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = QuantumNavyBorder
                    )
                )

                // Node Location
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("POP / Node Location", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_location"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NeutralTextWhite,
                        unfocusedTextColor = NeutralTextWhite,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = QuantumNavyBorder
                    )
                )

                // Severity Selection
                Text(text = "Severity Tier", color = NeutralTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    severities.forEach { sev ->
                        val isSelected = severity == sev
                        val chipColor = when (sev) {
                            "CRITICAL" -> AlertRed
                            "WARNING" -> QuantumGold
                            "SUCCESS" -> PhotonicsGreen
                            else -> ElectricCyan
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) chipColor else QuantumNavyDark)
                                .border(1.dp, chipColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .clickable { severity = sev }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sev,
                                color = if (isSelected) Color.Black else chipColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Optional Metric
                OutlinedTextField(
                    value = metricInput,
                    onValueChange = { metricInput = it },
                    label = { Text("Numerical Metric (Optional)", fontSize = 12.sp) },
                    placeholder = { Text("e.g. 1.8 (latency ms or speed)", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_log_metric"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NeutralTextWhite,
                        unfocusedTextColor = NeutralTextWhite,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = QuantumNavyBorder
                    )
                )

                validationError?.let {
                    Text(text = it, color = AlertRed, fontSize = 11.sp)
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancel", color = NeutralTextMuted)
                    }

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                validationError = "Title is required."
                                return@Button
                            }
                            if (details.isBlank()) {
                                validationError = "Description is required."
                                return@Button
                            }
                            val metric = metricInput.toDoubleOrNull()
                            onConfirm(eventType, title.trim(), details.trim(), location.trim(), severity, metric, status)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("save_log_button")
                    ) {
                        Text("Save & Sync", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
