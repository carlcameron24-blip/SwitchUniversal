package com.example.switchuniversal.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.ai.V60MasterEngine
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PhotonicsGreen
import com.example.ui.theme.QuantumGold
import com.example.ui.theme.QuantumNavySurface

/**
 * Modular LazyColumn sections for V60 Master Operations tab inside Pof1AndFundingScreen.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
fun LazyListScope.v60MasterItems(
    selectedSwarm: V60MasterEngine.BotSwarm?,
    onSelectSwarm: (V60MasterEngine.BotSwarm?) -> Unit,
    evalResult: V60MasterEngine.SettlementEvaluation?,
    onEvaluate: (V60MasterEngine.SettlementEvaluation) -> Unit
) {
    item(key = "v60_header") {
        Card(
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth().testTag("v60_master_header")
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("V60 MASTER OPERATIONS ENGINE", color = QuantumGold, fontWeight = FontWeight.Black, fontSize = 14.sp)
                Text(
                    "6 V55 Programs • 36 Streams (STR-01..36) • 115 Bots • 1G–100G Optical Blueprints",
                    fontSize = 11.sp,
                    color = ElectricCyan,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Live Baseline: ${V60MasterEngine.BASELINE_REVENUE} • Funding: ${V60MasterEngine.FUNDING_TARGET}",
                    fontSize = 10.sp,
                    color = PhotonicsGreen,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }

    item(key = "v60_dual_track") {
        Card(
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dual-Track Settlement Gate (Founder Capex = R0.00)", color = ElectricCyan, fontWeight = FontWeight.Black, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onEvaluate(
                                V60MasterEngine.evaluateDualTrack(
                                    V60MasterEngine.SettlementTrack.PRE_CLEARED_HTTP_402_ESCROW,
                                    amountZar = 14999.0,
                                    clearedDepositZar = 0.0
                                )
                            )
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("v60_test_track_a_hold")
                    ) {
                        Text("Track A 402", fontSize = 11.sp)
                    }
                    Button(
                        onClick = {
                            onEvaluate(
                                V60MasterEngine.evaluateDualTrack(
                                    V60MasterEngine.SettlementTrack.APPROVED_ENTERPRISE_NET30_INVOICE,
                                    amountZar = 35000.0,
                                    creditApprovalToken = null
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("v60_test_track_b_net30")
                    ) {
                        Text("Net-30 Gate", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
                evalResult?.let { res ->
                    Surface(
                        color = Color(0xFF050A18),
                        border = BorderStroke(1.dp, if (res.httpStatus == 200) PhotonicsGreen else QuantumGold),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                "HTTP ${res.httpStatus} • ${res.gateState} (${res.trackGroup})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (res.httpStatus == 200) PhotonicsGreen else AlertRed
                            )
                            Text(res.reason, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }

    item(key = "v60_programs_hdr") {
        Text("Six V55 Capability Programs", color = QuantumGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
    }

    items(V60MasterEngine.programs, key = { it.id }) { p ->
        Card(
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(p.id, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                    Text(p.maturity, fontSize = 9.sp, color = QuantumGold, fontWeight = FontWeight.Black)
                }
                Text(p.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(p.summary, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    item(key = "v60_optical_hdr") {
        Text("POF-1 v3.0 Optical Speed Blueprints (1G–100G)", color = QuantumGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
    }

    items(V60MasterEngine.opticalTiers, key = { it.sku }) { t ->
        Card(
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(t.sku, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = QuantumGold, fontWeight = FontWeight.Bold)
                    Text("${t.speedGbps} Gbps • ${t.maturity}", fontSize = 9.sp, color = ElectricCyan, fontWeight = FontWeight.Bold)
                }
                Text(t.label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Target R${t.targetMonthlyZar}/mo • ODM dep R${t.odmDepositZar} (Track A HTTP 402) • typeApprovalRequired = true",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    item(key = "v60_swarms") {
        Card(
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("115 Autonomous Super-Bots (PENDING_CONSENT)", color = ElectricCyan, fontWeight = FontWeight.Black, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(null to "All 115", V60MasterEngine.BotSwarm.SBOT to "SBOT 50", V60MasterEngine.BotSwarm.FBOT to "FBOT 25", V60MasterEngine.BotSwarm.RBOT to "RBOT 25", V60MasterEngine.BotSwarm.CBOT to "CBOT 15").forEach { (code, label) ->
                        FilterChip(
                            selected = selectedSwarm == code,
                            onClick = { onSelectSwarm(code) },
                            label = { Text(label, fontSize = 9.sp, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
                val filteredCount = if (selectedSwarm == null) V60MasterEngine.superBots115.size
                else V60MasterEngine.superBots115.count { it.swarm == selectedSwarm }
                Text(
                    "Showing $filteredCount bot definitions • FBOT target capacity: ${V60MasterEngine.FBOT_TARGET_CAPACITY} blueprint slots (NOT live scraped leads).",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    item(key = "v60_profit_calculator") {
        FastCashProfitCalculatorCard()
    }

    edgeGalleryItems()

    item(key = "v60_streams_summary") {
        Card(
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("36 Revenue Streams (STR-01 .. STR-36)", color = PhotonicsGreen, fontWeight = FontWeight.Black, fontSize = 13.sp)
                Text(
                    "${V60MasterEngine.revenueStreams36.size} BLUEPRINT / ESTIMATE streams mapped across 9 operating entities • Settled live revenue: ${V60MasterEngine.BASELINE_REVENUE}.",
                    fontSize = 10.sp
                )
                Text(V60MasterEngine.COPYRIGHT, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun FastCashProfitCalculatorCard() {
    val context = LocalContext.current
    var selectedIdx by remember { mutableIntStateOf(0) }
    var units by remember { mutableIntStateOf(10) }
    val sku = V60MasterEngine.fastCashSkus[selectedIdx]
    val est = remember(sku, units) { V60MasterEngine.calculateUnitEconomics(sku, units) }

    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth().testTag("v60_profit_calculator_card")
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Fast-Cash Profit Calculator (ESTIMATE)",
                color = PhotonicsGreen,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
            Text(
                "Pick a zero-capex offer to model gross profit, net contribution & open a WhatsApp escrow quote.",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                V60MasterEngine.fastCashSkus.forEachIndexed { idx, item ->
                    FilterChip(
                        selected = idx == selectedIdx,
                        onClick = { selectedIdx = idx },
                        label = { Text(item.title, fontSize = 10.sp, maxLines = 1) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("v60_sku_chip_${item.sku}")
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Units: $units", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ElectricCyan, modifier = Modifier.weight(1f))
                listOf(-1 to "-1", 1 to "+1", 5 to "+5", 10 to "+10").forEach { (delta, lbl) ->
                    OutlinedButton(
                        onClick = { units = (units + delta).coerceIn(1, 5000) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(lbl, fontSize = 10.sp)
                    }
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "Est. Monthly Revenue: R${"%,.2f".format(est.monthlyNetRevenueZar)}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Est. Gross Profit: R${"%,.2f".format(est.monthlyGrossProfitZar)} (${est.grossMarginPct}%)",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = ElectricCyan
                    )
                    Text(
                        "Est. Net Contribution: R${"%,.2f".format(est.monthlyNetContributionZar)} (${est.netContributionMarginPct}%)",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = PhotonicsGreen,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "Est. 12-Mo Contribution: R${"%,.2f".format(est.annualizedNetContributionZar)} • Deposit: R${"%,.2f".format(est.upfrontEscrowDepositZar)}",
                        fontSize = 10.sp,
                        color = QuantumGold
                    )
                    Text("Metric: ESTIMATE • Settled live: ${V60MasterEngine.BASELINE_REVENUE}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Button(
                onClick = {
                    val url = V60MasterEngine.buildWhatsAppQuoteUrl(sku, est)
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }.onFailure {
                        Toast.makeText(context, "Unable to open WhatsApp quote link.", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("v60_open_whatsapp_quote_button")
            ) {
                Text("Open WhatsApp Deal Closer Quote", fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}
