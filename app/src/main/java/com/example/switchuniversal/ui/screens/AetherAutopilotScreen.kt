package com.example.switchuniversal.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.model.*
import com.example.switchuniversal.data.repository.AetherAutopilotRepository
import com.example.ui.theme.*
import kotlin.math.roundToInt

/**
 * AETHER-NeT SUPER (v7) — Autopilot Revenue & Yield Cockpit
 * Displays inside LazyColumn items from AetherNetSuperScreen.
 * All modeled values are strictly labeled PROJECTION; ACTUAL settled funds remain R0.00 until live webhooks clear.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

fun categoryAccentColor(category: AetherRevenueCategory): Color = when (category) {
    AetherRevenueCategory.SUBSCRIPTIONS -> ElectricCyan
    AetherRevenueCategory.UTILITIES -> PhotonicsGreen
    AetherRevenueCategory.ADS_AND_MESH -> QuantumGold
    AetherRevenueCategory.ENTERPRISE -> Color(0xFF7C4DFF)
    AetherRevenueCategory.AI_AND_API -> Color(0xFF00BFA5)
    AetherRevenueCategory.COMMERCE_REFERRALS -> Color(0xFFFF6E40)
}

@Composable
fun AetherAutopilotHeaderCard(
    simulation: AetherSimulationResult,
    onApplyPreset: (AetherSimulationInput) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = simulation.currency
    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("aether_autopilot_hero_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A1D3D), QuantumNavyCard, Color(0xFF051126))
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AUTOPILOT REVENUE ENGINE",
                            color = ElectricCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "18 Automated Streams • v7.5 Hyper-Yield",
                            color = NeutralTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    AetherStatusBadge("PROJECTION", QuantumGold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        title = "PROJECTED MRR",
                        value = AetherAutopilotRepository.formatCompactCurrency(simulation.projectedMrrDisplay, c),
                        subtitle = "${simulation.blendedGrossMarginPct}% gross margin",
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        title = "PROJECTED ARR",
                        value = AetherAutopilotRepository.formatCompactCurrency(simulation.projectedArrDisplay, c),
                        subtitle = "ARPU ${AetherAutopilotRepository.formatCompactCurrency(simulation.blendedArpuDisplay, c)}",
                        accent = PhotonicsGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Mandatory ACTUAL vs PROJECTION separation strip
                Surface(
                    color = QuantumNavyDark.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, QuantumNavyBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ACTUAL Settled: ${c.symbol}0.00 (awaiting live webhooks)",
                                color = NeutralTextWhite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        AetherStatusBadge("ACTUAL", PhotonicsGreen)
                    }
                }

                // Stacked Canvas Revenue Composition Bar
                RevenueCompositionCanvas(streams = simulation.streams)

                // Quick Scenario Presets
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val presets = listOf(
                        "Launch (250)" to AetherSimulationInput(250, 900.0, 2, 15, 1.5),
                        "KZN (2.5k)" to AetherSimulationInput(2500, 1200.0, 12, 60, 2.2),
                        "Africa (10k)" to AetherSimulationInput(10000, 1500.0, 35, 180, 2.5),
                        "Global (50k)" to AetherSimulationInput(50000, 2100.0, 120, 650, 3.0)
                    )
                    items(presets) { (label, presetInput) ->
                        AssistChip(
                            onClick = { onApplyPreset(presetInput) },
                            label = { Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = QuantumNavySurface,
                                labelColor = ElectricCyan
                            ),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                            modifier = Modifier.testTag("aether_preset_${presetInput.activeSubscribers}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = QuantumNavyDark.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = accent, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
            Text(
                text = value,
                color = NeutralTextWhite,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Text(subtitle, color = NeutralTextMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun RevenueCompositionCanvas(
    streams: List<AetherStreamProjection>,
    modifier: Modifier = Modifier
) {
    val grouped = remember(streams) {
        AetherRevenueCategory.entries.map { cat ->
            val pct = streams.filter { it.def.category == cat }.sumOf { it.sharePct }
            cat to pct.toFloat()
        }.filter { it.second > 0f }
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("REVENUE MIX BY CATEGORY (PROJECTION)", color = NeutralTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(QuantumNavyDark)
        ) {
            val total = grouped.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(1f)
            var xOffset = 0f
            grouped.forEach { (cat, pct) ->
                val segWidth = (pct / total) * size.width
                if (segWidth > 1f) {
                    drawRoundRect(
                        color = categoryAccentColor(cat),
                        topLeft = Offset(xOffset, 0f),
                        size = Size(segWidth, size.height),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    xOffset += segWidth
                }
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(grouped) { (cat, pct) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(categoryAccentColor(cat))
                    )
                    Text("${cat.label} ${String.format(java.util.Locale.US, "%.0f", pct)}%", color = NeutralTextMuted, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
fun AetherGrowthSlidersCard(
    input: AetherSimulationInput,
    onChange: (AetherSimulationInput) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, QuantumNavyBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aether_growth_sliders_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("SCALE SIMULATOR CONTROLS", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Black)

            SliderRow(
                label = "Active Subscribers",
                valueText = String.format(java.util.Locale.US, "%,d", input.activeSubscribers),
                value = input.activeSubscribers.toFloat(),
                range = 100f..50000f,
                onValueChange = { onChange(input.copy(activeSubscribers = it.roundToInt())) },
                tag = "slider_subscribers"
            )
            SliderRow(
                label = "Avg Utility Spend / Household",
                valueText = "R${String.format(java.util.Locale.US, "%,.0f", input.avgUtilitySpendZar)}",
                value = input.avgUtilitySpendZar.toFloat(),
                range = 200f..4000f,
                onValueChange = { onChange(input.copy(avgUtilitySpendZar = it.toDouble())) },
                tag = "slider_utility_spend"
            )
            SliderRow(
                label = "White-Label B2B VNO Tenants",
                valueText = "${input.b2bTenants}",
                value = input.b2bTenants.toFloat(),
                range = 0f..150f,
                onValueChange = { onChange(input.copy(b2bTenants = it.roundToInt())) },
                tag = "slider_b2b_tenants"
            )
            SliderRow(
                label = "Active ?ref= Partners (90d)",
                valueText = "${input.activePartners}",
                value = input.activePartners.toFloat(),
                range = 0f..800f,
                onValueChange = { onChange(input.copy(activePartners = it.roundToInt())) },
                tag = "slider_partners"
            )
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = NeutralTextMuted, fontSize = 11.sp)
            Text(valueText, color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = ElectricCyan,
                activeTrackColor = ElectricCyan,
                inactiveTrackColor = QuantumNavySurface
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
fun AetherRevenueStreamCard(
    projection: AetherStreamProjection,
    currency: AetherCurrency
) {
    val accent = categoryAccentColor(projection.def.category)
    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, QuantumNavyBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aether_stream_${projection.def.streamCode}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(projection.def.name, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("${projection.def.category.label} • ${projection.def.billingCadence}", color = accent, fontSize = 10.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = AetherAutopilotRepository.formatCompactCurrency(projection.monthlyDisplay, currency),
                        color = NeutralTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text("${projection.sharePct}% share • ${projection.def.targetGrossMarginPct.toInt()}% GM", color = NeutralTextMuted, fontSize = 9.sp)
                }
            }

            // Proportional bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(QuantumNavyDark)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((projection.sharePct / 100.0).toFloat().coerceIn(0.02f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent)
                )
            }

            Text("Trigger: ${projection.def.automationTrigger}", color = NeutralTextMuted, fontSize = 10.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AetherStatusBadge(projection.metricLabel, QuantumGold)
                AetherStatusBadge(
                    projection.def.adapterStatus,
                    if (projection.def.adapterStatus == "ADAPTER_READY") PhotonicsGreen else ElectricCyan
                )
            }
        }
    }
}

@Composable
fun AetherPlaybooksSectionCard(
    playbooks: List<AetherAutopilotPlaybook>,
    dryRunResults: List<AetherPlaybookEvaluationResult>,
    onTogglePlaybook: (String) -> Unit,
    onRunDryEvaluation: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("aether_playbooks_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AUTOPILOT TRIGGER PLAYBOOKS (${playbooks.size})", color = QuantumGold, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    Text("Dry-run only until live Stripe / Resend / STS keys are configured.", color = NeutralTextMuted, fontSize = 10.sp)
                }
            }

            playbooks.forEach { pb ->
                Surface(
                    color = QuantumNavySurface,
                    border = BorderStroke(1.dp, if (pb.isEnabled) ElectricCyan.copy(alpha = 0.4f) else QuantumNavyBorder),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(pb.name, color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${pb.aiSpecialistCode} • +${pb.estimatedLiftPct}% lift (PROJECTION)", color = ElectricCyan, fontSize = 10.sp)
                            Text(pb.actionSummary, color = NeutralTextMuted, fontSize = 10.sp, lineHeight = 13.sp)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = pb.isEnabled,
                            onCheckedChange = { onTogglePlaybook(pb.id) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = ElectricCyan
                            ),
                            modifier = Modifier.testTag("aether_pb_switch_${pb.id}")
                        )
                    }
                }
            }

            Button(
                onClick = onRunDryEvaluation,
                colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("aether_dry_run_btn")
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Run Dry-Run Playbook Evaluation", fontWeight = FontWeight.Bold)
            }

            AnimatedVisibility(visible = dryRunResults.isNotEmpty()) {
                Surface(
                    color = PhotonicsGreen.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "DRY-RUN QUEUED: ${dryRunResults.size} Playbooks Ready (0 live charges/emails sent)",
                            color = PhotonicsGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        dryRunResults.forEach { res ->
                            Text("• ${res.playbookCode} -> ${res.specialistCode}", color = NeutralTextWhite, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
