package com.example.switchuniversal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.model.CurrencyRate
import com.example.switchuniversal.data.model.PlanCategory
import com.example.switchuniversal.data.model.PlanItem
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*

@Composable
fun CatalogScreen(
    selectedCurrency: CurrencyRate,
    selectedCategory: PlanCategory?,
    onSelectCurrency: (CurrencyRate) -> Unit,
    onSelectCategory: (PlanCategory?) -> Unit,
    onProvisionPlan: (PlanItem) -> Unit,
    onOpenCurrencyPicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showMduCalculator by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("catalog_screen"),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Catalog Title & Currency Switcher Header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CANONICAL V35 CATALOG",
                        color = ElectricCyan,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                    OutlinedButton(
                        onClick = onOpenCurrencyPicker,
                        modifier = Modifier.testTag("open_all_currencies_btn"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumGold),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.CurrencyExchange, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("45 Currencies", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "Wholesale & Enterprise Connectivity",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
                Text(
                    text = "Benchmark: \$1.00 = R17.49 • Selected: ${selectedCurrency.name} (${selectedCurrency.code})",
                    color = NeutralTextMuted,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Quick currency selector pills (top 6)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SwitchRepository.canonicalCurrencies.take(6).forEach { curr ->
                        val isSelected = curr.code == selectedCurrency.code
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ElectricCyan else QuantumNavySurface)
                                .border(
                                    1.dp,
                                    if (isSelected) ElectricCyan else QuantumNavyBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectCurrency(curr) }
                                .padding(vertical = 7.dp)
                                .testTag("currency_select_${curr.code}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${curr.symbol} ${curr.code}",
                                color = if (isSelected) Color.Black else NeutralTextWhite,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Category Filter Tabs
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryChip(
                        label = "All Circuits (V35)",
                        isSelected = selectedCategory == null,
                        onClick = { onSelectCategory(null) }
                    )
                }
                items(PlanCategory.values()) { category ->
                    CategoryChip(
                        label = category.displayName,
                        isSelected = selectedCategory == category,
                        onClick = { onSelectCategory(category) }
                    )
                }
            }
        }

        // Interactive Bulk MDU Calculator Toggle Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("mdu_calculator_toggle_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, QuantumGold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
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
                            Icon(Icons.Default.Apartment, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(20.dp))
                            Column {
                                Text(
                                    text = "Bulk Rent-Included MDU Calculator",
                                    color = NeutralTextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Body Corporate & Landlord 80%–90% Margin Engine",
                                    color = QuantumGold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        IconButton(onClick = { showMduCalculator = !showMduCalculator }) {
                            Icon(
                                imageVector = if (showMduCalculator) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle Calculator",
                                tint = QuantumGold
                            )
                        }
                    }

                    if (showMduCalculator) {
                        Spacer(modifier = Modifier.height(10.dp))
                        MduCalculatorContent(selectedCurrency = selectedCurrency)
                    }
                }
            }
        }

        // Filtered Plans List
        val filteredPlans = SwitchRepository.canonicalPlans.filter { plan ->
            selectedCategory == null || plan.category == selectedCategory
        }

        items(filteredPlans) { plan ->
            PlanItemCard(
                plan = plan,
                selectedCurrency = selectedCurrency,
                onProvision = { onProvisionPlan(plan) }
            )
        }

        // Governance Notice
        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) ElectricCyan.copy(alpha = 0.2f) else QuantumNavySurface)
            .border(
                1.dp,
                if (isSelected) ElectricCyan else QuantumNavyBorder,
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp)
            .testTag("category_chip_${label.take(8).lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) ElectricCyan else NeutralTextMuted,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun PlanItemCard(
    plan: PlanItem,
    selectedCurrency: CurrencyRate,
    onProvision: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("plan_card_${plan.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (plan.isPopular) ElectricCyan else QuantumNavyBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Name & Popular Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.name,
                        color = NeutralTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = plan.category.displayName,
                        color = NeutralTextMuted,
                        fontSize = 11.sp
                    )
                }

                if (plan.isPopular) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ElectricCyan)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "FLAGSHIP",
                            color = Color.Black,
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp
                        )
                    }
                }
            }

            // Price & Speed Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = selectedCurrency.convertFromZar(plan.monthlyPriceZar),
                            color = if (plan.monthlyPriceZar == 0.0) PhotonicsGreen else NeutralTextWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (plan.monthlyPriceZar == 0.0) " Forever" else "/mo",
                            color = NeutralTextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    if (selectedCurrency.code != "ZAR") {
                        Text(
                            text = "(R${"%,.0f".format(plan.monthlyPriceZar)} ZAR canonical)",
                            color = NeutralTextSubtle,
                            fontSize = 10.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(QuantumNavyDark)
                        .border(1.dp, QuantumNavyBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = plan.speedBadge,
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // Promo Note or Hardware Kit Badge
            if (plan.promoNote != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(PhotonicsGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "PROMO: ${plan.promoNote}",
                        color = PhotonicsGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            if (plan.requiresHardwareKit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(QuantumGold.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Client Hardware Deposit:",
                        color = QuantumGold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = selectedCurrency.convertFromZar(plan.clientFundedDepositZar),
                        color = QuantumGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Text(
                text = plan.summary,
                color = NeutralTextMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            // Features Bullets
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                plan.keyFeatures.forEach { feature ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = if (plan.monthlyPriceZar == 0.0) PhotonicsGreen else ElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(text = feature, color = NeutralTextWhite, fontSize = 11.sp)
                    }
                }
            }

            // Action Button
            Button(
                onClick = onProvision,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("action_btn_${plan.id}"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (plan.isEsim) ElectricCyan else if (plan.monthlyPriceZar == 0.0) PhotonicsGreen else QuantumNavyBorder,
                    contentColor = if (plan.isEsim || plan.monthlyPriceZar == 0.0) Color.Black else ElectricCyan
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = if (plan.isEsim) Icons.Default.QrCode2 else if (plan.requiresHardwareKit) Icons.Default.Security else Icons.Default.Bolt,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (plan.isEsim) "Get Digital GSMA QR eSIM" else if (plan.requiresHardwareKit) "Clear HTTP 402 & Order Kit" else if (plan.monthlyPriceZar == 0.0) "Activate Free Circuit" else "Provision Wholesale Circuit",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// Interactive MDU Margin Calculator
@Composable
private fun MduCalculatorContent(selectedCurrency: CurrencyRate) {
    var unitCount by remember { mutableFloatStateOf(60f) }
    var pricePerUnitZar by remember { mutableFloatStateOf(249f) }

    val wholesaleCostPerUnitZar = 40.0 // 80%-90% margin assumption
    val monthlyRevenueZar = unitCount.toDouble() * pricePerUnitZar.toDouble()
    val monthlyWholesaleCostZar = unitCount.toDouble() * wholesaleCostPerUnitZar
    val netMonthlyProfitZar = monthlyRevenueZar - monthlyWholesaleCostZar
    val marginPercent = (netMonthlyProfitZar / monthlyRevenueZar) * 100.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(QuantumNavyDark)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Apartment Units: ${unitCount.toInt()}", color = NeutralTextWhite, fontSize = 12.sp)
            Text(text = "Landlord Rate: R${pricePerUnitZar.toInt()}/unit/mo", color = QuantumGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Slider(
            value = unitCount,
            onValueChange = { unitCount = it },
            valueRange = 10f..250f,
            steps = 23,
            colors = SliderDefaults.colors(thumbColor = QuantumGold, activeTrackColor = QuantumGold)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "R149/mo (Value)", color = NeutralTextSubtle, fontSize = 9.sp)
            Text(text = "R249/mo (Standard)", color = NeutralTextSubtle, fontSize = 9.sp)
            Text(text = "R349/mo (Ultra)", color = NeutralTextSubtle, fontSize = 9.sp)
        }

        Slider(
            value = pricePerUnitZar,
            onValueChange = { pricePerUnitZar = it },
            valueRange = 149f..349f,
            colors = SliderDefaults.colors(thumbColor = ElectricCyan, activeTrackColor = ElectricCyan)
        )

        HorizontalDivider(color = QuantumNavyBorder)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "Gross Rent Billed:", color = NeutralTextMuted, fontSize = 10.sp)
                Text(
                    text = "${selectedCurrency.convertFromZar(monthlyRevenueZar)}/mo",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Landlord Net Profit:", color = NeutralTextMuted, fontSize = 10.sp)
                Text(
                    text = "${selectedCurrency.convertFromZar(netMonthlyProfitZar)}/mo",
                    color = PhotonicsGreen,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(PhotonicsGreen.copy(alpha = 0.15f))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Verified Net Operating Margin: ${"%.1f".format(marginPercent)}% (80%–90% Canonical)",
                color = PhotonicsGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}
