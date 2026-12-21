package com.example.switchuniversal.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.model.*
import com.example.switchuniversal.data.repository.AetherAutopilotRepository
import com.example.ui.theme.*

/**
 * AETHER-NeT SUPER (v7.5) — Visual Analytics Components
 * Custom Compose Canvas Readiness Gauge, 12-Month Compounding Cohort Forecast & Scenario Comparator
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

@Composable
fun AetherReadinessGaugeCard(
    report: AetherReadinessReport,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, QuantumNavyBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("aether_readiness_gauge_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier.size(86.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                    val arcSize = Size(diameter, diameter)

                    drawArc(
                        color = QuantumNavySurface,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    val total = report.totalStreams.coerceAtLeast(1).toFloat()
                    val readySweep = (report.adapterReadyCount / total) * 260f
                    val blockedSweep = (report.blockedCredentialsCount / total) * 260f
                    val specSweep = (report.architectureSpecCount / total) * 260f

                    drawArc(
                        color = PhotonicsGreen,
                        startAngle = 140f,
                        sweepAngle = readySweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    drawArc(
                        color = QuantumGold,
                        startAngle = 140f + readySweep,
                        sweepAngle = blockedSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                    drawArc(
                        color = ElectricCyan.copy(alpha = 0.7f),
                        startAngle = 140f + readySweep + blockedSweep,
                        sweepAngle = specSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${report.readinessScorePct.toInt()}%",
                        color = NeutralTextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text("READY", color = PhotonicsGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ADAPTER READINESS (${report.totalStreams} STREAMS)",
                    color = ElectricCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.6.sp
                )
                ReadinessStatLine(PhotonicsGreen, "Adapter Ready", report.adapterReadyCount)
                ReadinessStatLine(QuantumGold, "Awaiting Env Keys", report.blockedCredentialsCount)
                ReadinessStatLine(ElectricCyan, "Architecture Spec", report.architectureSpecCount)
                Text(
                    text = "Playbooks Armed: ${report.activePlaybooksCount}/${report.totalPlaybooksCount} (DRY_RUN_ONLY)",
                    color = NeutralTextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun ReadinessStatLine(color: Color, label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(color, RoundedCornerShape(2.dp))
            )
            Text(label, color = NeutralTextMuted, fontSize = 10.sp)
        }
        Text("$count", color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun AetherForecastChartCard(
    forecast: AetherForecastResult,
    modifier: Modifier = Modifier
) {
    var activeScenarioKey by remember { mutableStateOf("BASE") }
    val activeScenario = forecast.scenarios.firstOrNull { it.key == activeScenarioKey }
        ?: forecast.scenarios.first()
    val c = forecast.currency

    fun scenarioColor(key: String): Color = when (key) {
        "CONSERVATIVE" -> ElectricCyan
        "HYPERGROWTH" -> PhotonicsGreen
        else -> QuantumGold
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("aether_forecast_chart_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.TrendingUp, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(16.dp))
                    Text("12-MONTH COHORT FORECAST", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Black)
                }
                AetherStatusBadge("PROJECTION", QuantumGold)
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(forecast.scenarios, key = { it.key }) { sc ->
                    val selected = sc.key == activeScenarioKey
                    FilterChip(
                        selected = selected,
                        onClick = { activeScenarioKey = sc.key },
                        label = {
                            Text(
                                "${sc.label} (+${sc.monthlyGrowthRatePct.toInt()}%)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = scenarioColor(sc.key),
                            selectedLabelColor = Color.Black,
                            containerColor = QuantumNavySurface,
                            labelColor = NeutralTextMuted
                        ),
                        modifier = Modifier.testTag("aether_forecast_${sc.key}")
                    )
                }
            }

            // Custom Canvas Multi-Line Compounding Chart
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(QuantumNavyDark.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 14.dp)
            ) {
                val maxVal = forecast.scenarios
                    .flatMap { it.points }
                    .maxOfOrNull { it.mrrDisplay }
                    ?.coerceAtLeast(1.0) ?: 1.0

                // Horizontal grid lines
                for (i in 0..3) {
                    val y = size.height * (i / 3f)
                    drawLine(
                        color = QuantumNavyBorder.copy(alpha = 0.65f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                // Draw inactive scenarios faintly first, active scenario boldly with area fill
                val ordered = forecast.scenarios.sortedBy { if (it.key == activeScenarioKey) 1 else 0 }
                ordered.forEach { sc ->
                    val col = scenarioColor(sc.key)
                    val isSelected = sc.key == activeScenarioKey
                    val pts = sc.points
                    if (pts.size < 2) return@forEach

                    val linePath = Path()
                    val areaPath = Path()
                    pts.forEachIndexed { idx, pt ->
                        val x = (idx / (pts.size - 1f)) * size.width
                        val y = size.height - ((pt.mrrDisplay / maxVal).toFloat() * size.height)
                        if (idx == 0) {
                            linePath.moveTo(x, y)
                            areaPath.moveTo(x, size.height)
                            areaPath.lineTo(x, y)
                        } else {
                            linePath.lineTo(x, y)
                            areaPath.lineTo(x, y)
                        }
                    }
                    areaPath.lineTo(size.width, size.height)
                    areaPath.close()

                    if (isSelected) {
                        drawPath(
                            path = areaPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(col.copy(alpha = 0.32f), Color.Transparent)
                            )
                        )
                    }

                    drawPath(
                        path = linePath,
                        color = if (isSelected) col else col.copy(alpha = 0.32f),
                        style = Stroke(width = if (isSelected) 3.dp.toPx() else 1.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    if (isSelected) {
                        pts.forEachIndexed { idx, pt ->
                            if (idx == 0 || idx == 5 || idx == 11) {
                                val x = (idx / (pts.size - 1f)) * size.width
                                val y = size.height - ((pt.mrrDisplay / maxVal).toFloat() * size.height)
                                drawCircle(color = col, radius = 4.dp.toPx(), center = Offset(x, y))
                                drawCircle(color = QuantumNavyDark, radius = 2.dp.toPx(), center = Offset(x, y))
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("M1", color = NeutralTextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text("M6", color = NeutralTextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text("M12 (${activeScenario.label})", color = scenarioColor(activeScenario.key), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = QuantumNavySurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("MONTH 12 MRR", color = NeutralTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(
                            AetherAutopilotRepository.formatCompactCurrency(activeScenario.month12MrrDisplay, c),
                            color = scenarioColor(activeScenario.key),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            "${String.format(java.util.Locale.US, "%,d", activeScenario.points.last().subscribers)} subs",
                            color = NeutralTextMuted,
                            fontSize = 9.sp
                        )
                    }
                }
                Surface(
                    color = QuantumNavySurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("12M CUMULATIVE", color = NeutralTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(
                            AetherAutopilotRepository.formatCompactCurrency(activeScenario.cumulative12mDisplay, c),
                            color = NeutralTextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            "Churn ${activeScenario.monthlyChurnRatePct}%/mo",
                            color = NeutralTextMuted,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AetherScenarioComparisonCard(
    current: AetherSimulationResult,
    savedScenarios: List<AetherSavedScenario>,
    onBookmarkCurrent: () -> Unit,
    onDeleteScenario: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = current.currency
    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, QuantumNavyBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("aether_scenario_comparison_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SCENARIO SNAPSHOTS", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text("Bookmark configs & compare Δ MRR / ARR live.", color = NeutralTextMuted, fontSize = 10.sp)
                }
                OutlinedButton(
                    onClick = onBookmarkCurrent,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("aether_bookmark_scenario_btn")
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = "Save scenario snapshot", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (savedScenarios.isEmpty()) {
                Text(
                    "No saved baselines yet. Tap Save to lock your current subscriber mix for side-by-side comparison.",
                    color = NeutralTextMuted,
                    fontSize = 10.sp
                )
            } else {
                savedScenarios.forEach { snap ->
                    val deltaMrrZar = current.projectedMrrZar - snap.result.projectedMrrZar
                    val deltaPct = if (snap.result.projectedMrrZar > 0) (deltaMrrZar / snap.result.projectedMrrZar) * 100.0 else 0.0
                    val positive = deltaMrrZar >= 0
                    val rate = when (c) {
                        AetherCurrency.ZAR -> 1.0
                        AetherCurrency.USD -> 1.0 / 17.49
                        AetherCurrency.GBP -> 1.0 / 22.15
                    }
                    Surface(
                        color = QuantumNavySurface,
                        border = BorderStroke(1.dp, QuantumNavyBorder),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(snap.label, color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text(
                                    "Base MRR ${AetherAutopilotRepository.formatCompactCurrency(snap.result.projectedMrrZar * rate, c)} • ${snap.result.blendedGrossMarginPct}% GM",
                                    color = NeutralTextMuted,
                                    fontSize = 10.sp
                                )
                                Text(
                                    "Δ Current: ${if (positive) "+" else ""}${AetherAutopilotRepository.formatCompactCurrency(deltaMrrZar * rate, c)} (${if (positive) "+" else ""}${String.format(java.util.Locale.US, "%.1f", deltaPct)}%)",
                                    color = if (positive) PhotonicsGreen else QuantumGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            IconButton(
                                onClick = { onDeleteScenario(snap.id) },
                                modifier = Modifier.testTag("aether_del_snap_${snap.id}")
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Remove snapshot ${snap.label}", tint = NeutralTextMuted)
                            }
                        }
                    }
                }
            }
        }
    }
}
