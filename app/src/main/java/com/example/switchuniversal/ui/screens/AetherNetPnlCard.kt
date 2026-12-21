package com.example.switchuniversal.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * AETHER-NeT SUPER (v8) — Demand-Adjusted Net P&L, Marketing Spend & Regulatory Cost Card
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun AetherNetPnlCard(
    pnlInput: AetherPnlInput,
    pnlResult: AetherPnlResult,
    onChange: (AetherPnlInput) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = pnlResult.currency
    val profitable = pnlResult.netOperatingProfitZar >= 0.0
    val netAccent = if (profitable) PhotonicsGreen else Color(0xFFFF5252)

    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, netAccent.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("aether_net_pnl_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = netAccent, modifier = Modifier.size(16.dp))
                    Text("NET P&L • DEMAND, MARKETING & COMPLIANCE", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Black)
                }
                AetherStatusBadge("PROJECTION", QuantumGold)
            }

            // Net EBITDA / Operating Profit Banner
            Surface(
                color = QuantumNavyDark.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, netAccent.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("NET OPERATING PROFIT / MO", color = NeutralTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = AetherAutopilotRepository.formatCompactCurrency(pnlResult.netOperatingProfitDisplay, c),
                            color = netAccent,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Demand-Adj MRR: ${AetherAutopilotRepository.formatCompactCurrency(pnlResult.demandAdjustedMrrDisplay, c)} (${pnlInput.demandRealizationPct.toInt()}%)",
                            color = NeutralTextMuted,
                            fontSize = 10.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("${pnlResult.netOperatingMarginPct}%", color = netAccent, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                        Text("NET MARGIN", color = NeutralTextMuted, fontSize = 8.sp)
                    }
                }
            }

            // Key Unit Economics Chips
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PnlMiniStat("LTV : CAC", "${pnlResult.ltvToCacRatio}x", if (pnlResult.ltvToCacRatio >= 3.0) PhotonicsGreen else QuantumGold, Modifier.weight(1f))
                PnlMiniStat("PAYBACK", "${pnlResult.cacPaybackMonths} mo", ElectricCyan, Modifier.weight(1f))
                PnlMiniStat("BREAK-EVEN", "${String.format(java.util.Locale.US, "%,d", pnlResult.breakEvenSubscribers)}", NeutralTextWhite, Modifier.weight(1f))
                PnlMiniStat("NEW ADDS", "${pnlResult.impliedMonthlyNewAdds}/m", PhotonicsGreen, Modifier.weight(1f))
            }

            // Live Verified Demand Strip (never fabricated)
            Surface(
                color = QuantumNavySurface,
                border = BorderStroke(1.dp, QuantumNavyBorder),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Live Recorded Demand: ${pnlResult.liveVerifiedUtilityIntents} utility • ${pnlResult.liveVerifiedReferrals} refs • ${c.symbol}0.00 settled",
                            color = NeutralTextWhite,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    AetherStatusBadge("ACTUAL", PhotonicsGreen)
                }
            }

            // Interactive Demand, Marketing, CAC & Churn Sliders
            PnlSliderRow(
                label = "Demand Realization (Conversion)",
                valueText = "${pnlInput.demandRealizationPct.toInt()}%",
                value = pnlInput.demandRealizationPct.toFloat(),
                range = 10f..130f,
                onValueChange = { onChange(pnlInput.copy(demandRealizationPct = it.roundToInt().toDouble())) },
                tag = "slider_demand_pct"
            )
            PnlSliderRow(
                label = "Monthly Marketing Spend",
                valueText = "R${String.format(java.util.Locale.US, "%,.0f", pnlInput.monthlyMarketingSpendZar)}",
                value = pnlInput.monthlyMarketingSpendZar.toFloat(),
                range = 0f..3500000f,
                onValueChange = { onChange(pnlInput.copy(monthlyMarketingSpendZar = (it / 5000f).roundToInt() * 5000.0)) },
                tag = "slider_marketing_spend"
            )
            PnlSliderRow(
                label = "Target Blended CAC",
                valueText = "R${pnlInput.blendedCacZar.toInt()}",
                value = pnlInput.blendedCacZar.toFloat(),
                range = 100f..1800f,
                onValueChange = { onChange(pnlInput.copy(blendedCacZar = (it / 10f).roundToInt() * 10.0)) },
                tag = "slider_blended_cac"
            )
            PnlSliderRow(
                label = "Monthly Churn Rate",
                valueText = "${String.format(java.util.Locale.US, "%.1f", pnlInput.monthlyChurnPct)}%",
                value = pnlInput.monthlyChurnPct.toFloat(),
                range = 0.5f..10f,
                onValueChange = { onChange(pnlInput.copy(monthlyChurnPct = ((it * 10).roundToInt() / 10.0))) },
                tag = "slider_churn_pct"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Global Regulatory Reserve (Ofcom / FCC / EU)", color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("Toggle off for SA-domestic ICASA-only launch", color = NeutralTextMuted, fontSize = 9.sp)
                }
                Switch(
                    checked = pnlInput.includeGlobalRegReserve,
                    onCheckedChange = { onChange(pnlInput.copy(includeGlobalRegReserve = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = ElectricCyan),
                    modifier = Modifier.testTag("switch_global_reg_reserve")
                )
            }

            HorizontalDivider(color = QuantumNavyBorder)
            Text("ITEMIZED MONTHLY COST RESERVES (ESTIMATE)", color = QuantumGold, fontSize = 9.sp, fontWeight = FontWeight.Black)

            pnlResult.costLines.forEach { line ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(QuantumNavySurface.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(line.name, color = NeutralTextWhite, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Text(line.basisNote, color = NeutralTextMuted, fontSize = 9.sp)
                    }
                    Text(
                        AetherAutopilotRepository.formatCompactCurrency(line.monthlyDisplay, c),
                        color = QuantumGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun PnlMiniStat(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = QuantumNavySurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, QuantumNavyBorder)
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = NeutralTextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(value, color = color, fontSize = 11.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
private fun PnlSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    tag: String
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = NeutralTextMuted, fontSize = 10.sp)
            Text(valueText, color = NeutralTextWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = QuantumGold,
                activeTrackColor = QuantumGold,
                inactiveTrackColor = QuantumNavySurface
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
