package com.example.switchuniversal.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.repository.CatalogCurrency
import com.example.switchuniversal.data.repository.DirectInternetPlan
import com.example.switchuniversal.data.repository.IlluminatedConnectRepository
import com.example.switchuniversal.data.repository.IlluminatedCurrency
import com.example.switchuniversal.data.repository.IlluminatedPricingTier
import com.example.switchuniversal.data.repository.InternetPlanCatalog
import com.example.switchuniversal.data.repository.PlanSegment
import com.example.switchuniversal.ui.components.DirectPlanCheckoutDialog
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.switchuniversal.ui.components.SwitchBrandLogoBadge
import com.example.ui.theme.*
import java.util.Locale

/**
 * Native Jetpack Compose Illuminated-Connect Master Blueprint v5/v6 Hub.
 * Covers Pricing Tiers, 12 OS Engines, 60 Named AI Specialists (6 Squads),
 * Tokenomics (55/15/10/20% + Simulator), and Exportable Blueprint Modules.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun IlluminatedConnectScreen(
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) {
        BackHandler { onBack() }
    }

    val tabs = listOf("Pricing", "12 Engines", "60 AI Squads", "Tokenomics", "Modules & Export", "Policy & 17 SKUs")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("illuminated_connect_screen")
    ) {
        // Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            QuantumNavySurface.copy(alpha = 0.92f),
                            Color(0xCC061A35),
                            QuantumNavyDark.copy(alpha = 0.78f)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("illuminated_back_btn")) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeutralTextWhite)
                        }
                    }
                    SwitchBrandLogoBadge(size = 44.dp, showGlowHalo = true)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ILLUMINATED-CONNECT",
                            color = NeutralTextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.7.sp
                        )
                        Text(
                            text = "${IlluminatedConnectRepository.BLUEPRINT_VERSION} • Zero-R0 Paid Model • 60 AI Bots",
                            color = ElectricCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Surface(
                        color = QuantumGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.65f)),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "BLUEPRINT",
                            color = QuantumGold,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(tabs) { idx, label ->
                        val active = selectedTab == idx
                        FilterChip(
                            selected = active,
                            onClick = { selectedTab = idx },
                            label = { Text(label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = QuantumNavyCard,
                                labelColor = NeutralTextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = QuantumNavyBorder,
                                selectedBorderColor = ElectricCyan
                            ),
                            modifier = Modifier.testTag("illuminated_tab_$idx")
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> IlluminatedPricingTab()
            1 -> IlluminatedEnginesTab()
            2 -> IlluminatedSquadsTab()
            3 -> IlluminatedTokenomicsTab()
            4 -> IlluminatedArtifactsTab()
            5 -> IlluminatedSovereignTab()
        }
    }
}

@Composable
private fun IlluminatedPricingTab() {
    var selectedCurrency by remember { mutableStateOf(IlluminatedConnectRepository.supportedCurrencies.first()) }
    var directSegmentFilter by remember { mutableStateOf<PlanSegment?>(null) }
    var activeCheckoutPlan by remember { mutableStateOf<DirectInternetPlan?>(null) }
    var lastOrderBanner by remember { mutableStateOf<String?>(null) }
    val catalogCurrency = remember(selectedCurrency) {
        CatalogCurrency.entries.find { it.code == selectedCurrency.code } ?: CatalogCurrency.ZAR
    }
    val filteredDirectPlans = remember(directSegmentFilter) {
        if (directSegmentFilter == null) InternetPlanCatalog.illuminatedPlans
        else InternetPlanCatalog.illuminatedPlans.filter { it.segment == directSegmentFilter }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("CONTEXT & FOUNDER CAPEX RULE", color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                        Surface(
                            color = AlertRed.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "ZERO R0 TIERS",
                                color = AlertRed,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(IlluminatedConnectRepository.CONTEXT_ANCHOR, color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(IlluminatedConnectRepository.BRAND_POSITIONING, color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text(IlluminatedConnectRepository.FOUNDER_CAPEX_RULE, color = NeutralTextMuted, fontSize = 11.sp, lineHeight = 16.sp)
                    Text(IlluminatedConnectRepository.MONETIZATION_RULE, color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, lineHeight = 14.sp)
                    HorizontalDivider(color = QuantumNavyBorder, modifier = Modifier.padding(vertical = 4.dp))
                    Text("CREDIBILITY & COMPLIANCE (PLANNED TARGETS)", color = ElectricCyan, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    Text(IlluminatedConnectRepository.CREDIBILITY_AND_COMPLIANCE, color = NeutralTextMuted, fontSize = 10.sp, lineHeight = 14.sp)
                    HorizontalDivider(color = QuantumNavyBorder, modifier = Modifier.padding(vertical = 4.dp))
                    Text("WORKFORCE & TECH BOUNTY POLICY (BLUEPRINT)", color = PhotonicsGreen, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    Text(IlluminatedConnectRepository.WORKFORCE_PERK, color = NeutralTextWhite.copy(alpha = 0.9f), fontSize = 10.sp, lineHeight = 14.sp)
                }
            }
        }

        // Multi-Currency Selector (ESTIMATE indicative FX)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("PREVIEW CURRENCY (INDICATIVE ESTIMATE)", color = ElectricCyan, fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(IlluminatedConnectRepository.supportedCurrencies, key = { it.code }) { cur ->
                        val active = cur.code == selectedCurrency.code
                        FilterChip(
                            selected = active,
                            onClick = { selectedCurrency = cur },
                            label = { Text(cur.code, fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = QuantumNavyCard,
                                labelColor = NeutralTextMuted
                            ),
                            modifier = Modifier.testTag("illuminated_currency_${cur.code}")
                        )
                    }
                }
            }
        }

        item { SectionHeading("Direct Buy — All 18 Paid Plans (Zero R0 Tiers)", QuantumGold) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                lastOrderBanner?.let { msg ->
                    Surface(
                        color = PhotonicsGreen.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(msg, color = PhotonicsGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(10.dp))
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = directSegmentFilter == null,
                            onClick = { directSegmentFilter = null },
                            label = { Text("All (18)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("ic_direct_filter_ALL")
                        )
                    }
                    item {
                        FilterChip(
                            selected = directSegmentFilter == PlanSegment.CUSTOMER,
                            onClick = { directSegmentFilter = PlanSegment.CUSTOMER },
                            label = { Text("Customers (6)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("ic_direct_filter_CUSTOMER")
                        )
                    }
                    item {
                        FilterChip(
                            selected = directSegmentFilter == PlanSegment.BUSINESS,
                            onClick = { directSegmentFilter = PlanSegment.BUSINESS },
                            label = { Text("Business / BPO (12)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("ic_direct_filter_BUSINESS")
                        )
                    }
                }
            }
        }
        items(filteredDirectPlans, key = { it.sku }) { plan ->
            val accent = if (plan.segment == PlanSegment.BUSINESS) ElectricCyan else PhotonicsGreen
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.92f)),
                border = BorderStroke(1.dp, if (plan.popular) QuantumGold else accent.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("ic_direct_plan_${plan.sku}")
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(plan.name, color = NeutralTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("${plan.segment.label} • ${plan.speedLabel} • ${plan.sku}", color = accent, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(plan.formatMonthly(catalogCurrency), color = QuantumGold, fontSize = 14.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                            Text("Dep: ${plan.formatDeposit(catalogCurrency)}", color = NeutralTextMuted, fontSize = 9.sp)
                        }
                    }
                    Text("${plan.highlight} • ${plan.voiceMins} mins • ${plan.aiTokens} AI tokens", color = NeutralTextMuted, fontSize = 11.sp)
                    Button(
                        onClick = { activeCheckoutPlan = plan },
                        colors = ButtonDefaults.buttonColors(containerColor = if (plan.popular) QuantumGold else ElectricCyan, contentColor = Color.Black),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("ic_buy_btn_${plan.sku}")
                    ) {
                        Text("Buy Plan Now (HTTP 402 Escrow)", fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        item { SectionHeading("Global AI + Human BPO Pods (60s Cloud Activation)", ElectricCyan) }
        items(IlluminatedConnectRepository.bpoPods, key = { it.id }) { PricingRowCard(it, ElectricCyan, selectedCurrency) }

        item { SectionHeading("Paid Mesh, Satellite Datacast & PtP Bridges", PhotonicsGreen) }
        items(IlluminatedConnectRepository.paidMeshAndSatTiers, key = { it.id }) { PricingRowCard(it, PhotonicsGreen, selectedCurrency) }

        item { SectionHeading("Commercial, Tesla-Resonant & Industrial Omni-Medium", QuantumGold) }
        items(IlluminatedConnectRepository.commercialOmniTiers, key = { it.id }) { PricingRowCard(it, QuantumGold, selectedCurrency) }

        item { FinancialTrajectoryCard() }

        item { GovernanceFooterNotice() }
    }

    activeCheckoutPlan?.let { plan ->
        DirectPlanCheckoutDialog(
            plan = plan,
            initialCurrency = catalogCurrency,
            onDismiss = { activeCheckoutPlan = null },
            onOrderCreated = { receipt ->
                lastOrderBanner = "Staged ${receipt.orderRef} (${receipt.status}) — Due: ${InternetPlanCatalog.formatZar(receipt.amountDueNowZar.toDouble())}."
            }
        )
    }
}

@Composable
private fun FinancialTrajectoryCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("illuminated_trajectory_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("3-YEAR FINANCIAL TRAJECTORY", color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                Surface(
                    color = QuantumGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "PROJECTION",
                        color = QuantumGold,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = "Forward blueprint projections only — NOT actual cleared revenue (live posted revenue remains R0.00 until customer receipts clear).",
                color = NeutralTextMuted,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
            IlluminatedConnectRepository.financialTrajectory.forEach { yr ->
                Surface(
                    color = QuantumNavyDark.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, QuantumNavyBorder),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(yr.yearLabel, color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text("${yr.grossLabel} / ${yr.netLabel}", color = PhotonicsGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                        Text(yr.note, color = NeutralTextMuted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun IlluminatedEnginesTab() {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item { SectionHeading("12 Proprietary Illuminated-OS Engines (Blueprint)", ElectricCyan) }
        items(IlluminatedConnectRepository.osEngines, key = { it.number }) { engine ->
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, QuantumNavyBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = QuantumGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = engine.number,
                            color = QuantumGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(engine.name, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(engine.category, color = ElectricCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(engine.spec, color = NeutralTextMuted, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }
        item { GovernanceFooterNotice() }
    }
}

@Composable
private fun IlluminatedSquadsTab() {
    var selectedSquad by remember { mutableIntStateOf(0) } // 0 = All
    var search by remember { mutableStateOf("") }

    val filteredSquads = remember(selectedSquad, search) {
        val q = search.trim().lowercase(Locale.US)
        IlluminatedConnectRepository.squads
            .filter { selectedSquad == 0 || it.squadNumber == selectedSquad }
            .mapNotNull { sq ->
                val matches = if (q.isEmpty()) sq.specialists else sq.specialists.filter {
                    it.lowercase(Locale.US).contains(q) || sq.title.lowercase(Locale.US).contains(q)
                }
                if (matches.isEmpty()) null else sq.copy(specialists = matches)
            }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search 60 AI specialists (e.g., Thabo, Aura, Volt)...", color = NeutralTextSubtle, fontSize = 12.sp) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricCyan) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = NeutralTextWhite,
                    unfocusedTextColor = NeutralTextWhite,
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = QuantumNavyBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("illuminated_squad_search")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = selectedSquad == 0,
                        onClick = { selectedSquad = 0 },
                        label = { Text("All 60", fontSize = 11.sp) }
                    )
                }
                items(IlluminatedConnectRepository.squads, key = { it.squadNumber }) { sq ->
                    FilterChip(
                        selected = selectedSquad == sq.squadNumber,
                        onClick = { selectedSquad = sq.squadNumber },
                        label = { Text("S${sq.squadNumber}", fontSize = 11.sp) }
                    )
                }
            }
        }

        items(filteredSquads, key = { it.squadNumber }) { sq ->
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SQUAD ${sq.squadNumber} (${sq.rangeLabel}) • ${sq.title}", color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                            Text(sq.focus, color = NeutralTextMuted, fontSize = 10.sp)
                        }
                        Text("${sq.specialists.size}", color = QuantumGold, fontSize = 12.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
                    }

                    sq.specialists.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { name ->
                                Surface(
                                    color = QuantumNavyDark.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, QuantumNavyBorder),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = name,
                                        color = NeutralTextWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item { GovernanceFooterNotice() }
    }
}

@Composable
private fun IlluminatedTokenomicsTab() {
    var simulatedGrossZar by remember { mutableFloatStateOf(100_000f) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ILLUMINATEDMASTERPROTOCOL.SOL • CONCEPTUAL SPLIT", color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
                    Text(
                        text = "Interactive Split Simulator (Gross Monthly Node Pool: R${String.format(Locale.US, "%,.0f", simulatedGrossZar)})",
                        color = NeutralTextWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = simulatedGrossZar,
                        onValueChange = { simulatedGrossZar = it },
                        valueRange = 10_000f..500_000f,
                        colors = SliderDefaults.colors(
                            thumbColor = QuantumGold,
                            activeTrackColor = ElectricCyan,
                            inactiveTrackColor = QuantumNavyDark
                        ),
                        modifier = Modifier.testTag("illuminated_split_slider")
                    )

                    val colors = listOf(PhotonicsGreen, ElectricCyan, QuantumGold, Color(0xFF60A5FA))
                    IlluminatedConnectRepository.tokenomicsSplits.forEachIndexed { idx, split ->
                        val amountZar = simulatedGrossZar * (split.percent / 100f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${split.recipient} (${split.percent}%)", color = colors[idx], fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("R${String.format(Locale.US, "%,.0f", amountZar)}", color = NeutralTextWhite, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(QuantumNavyDark)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(split.percent / 100f)
                                        .fillMaxHeight()
                                        .background(colors[idx])
                                )
                            }
                            Text(split.note, color = NeutralTextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        item { SectionHeading("Additional 100% Protocol Treasury Streams", ElectricCyan) }
        items(IlluminatedConnectRepository.additionalTreasuryStreams) { stream ->
            Surface(
                color = QuantumNavyCard.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(18.dp))
                    Text(stream, color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        item { GovernanceFooterNotice() }
    }
}

@Composable
private fun SectionHeading(text: String, color: Color) {
    Text(
        text = text.uppercase(Locale.US),
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(top = 6.dp)
    )
}

@Composable
private fun PricingRowCard(
    tier: IlluminatedPricingTier,
    accent: Color,
    currency: IlluminatedCurrency
) {
    val convertedHint = if (currency.code == "ZAR" || tier.monthlyZarApprox <= 0.0) {
        tier.usdHint
    } else if (tier.id == "ic_quantum_enterprise") {
        val lo = tier.monthlyZarApprox * currency.zarToUnitRate
        val hi = 89999.0 * currency.zarToUnitRate
        "~${currency.symbol}${String.format(Locale.US, "%,.0f", lo)}–${currency.symbol}${String.format(Locale.US, "%,.0f", hi)}/mo EST"
    } else {
        val converted = tier.monthlyZarApprox * currency.zarToUnitRate
        val pattern = if (converted < 25.0) "%.2f" else "%,.0f"
        "~${currency.symbol}${String.format(Locale.US, pattern, converted)}/mo EST"
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.9f)),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(tier.name, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(tier.zarPrice, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(tier.highlight, color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(convertedHint, color = NeutralTextSubtle, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            }
            if (tier.depositLabel.isNotBlank() || tier.isConceptualRd) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (tier.depositLabel.isNotBlank()) {
                        Surface(
                            color = PhotonicsGreen.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = "KIT: ${tier.depositLabel}",
                                color = PhotonicsGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (tier.isConceptualRd) {
                        Surface(
                            color = QuantumGold.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = "CONCEPTUAL R&D",
                                color = QuantumGold,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            Text(tier.details, color = NeutralTextMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
