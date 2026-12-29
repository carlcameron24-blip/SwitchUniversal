package com.example.switchuniversal.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.model.*
import com.example.switchuniversal.data.repository.AetherAutopilotRepository
import com.example.switchuniversal.data.repository.AetherNetRepository
import com.example.switchuniversal.data.repository.CatalogCurrency
import com.example.switchuniversal.data.repository.DirectInternetPlan
import com.example.switchuniversal.data.repository.InternetPlanCatalog
import com.example.switchuniversal.data.repository.PlanSegment
import com.example.switchuniversal.ui.components.DirectPlanCheckoutDialog
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*
import java.util.UUID

/**
 * AETHER-NeT SUPER (v6) — Standalone Flagship Product Screen
 * Global VNO, Quad-Play Super-App & 7-Continent Utility Orchestrator
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun AetherNetSuperScreen(
    onRequestPlan: (AetherPlanTier, AetherCurrency) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableIntStateOf(0) }
    var selectedCurrency by remember { mutableStateOf(AetherCurrency.ZAR) }
    var selectedContinent by remember { mutableStateOf("All") }
    var selectedLineFilter by remember { mutableStateOf<AetherLineCode?>(null) }
    var activeUtilityProvider by remember { mutableStateOf<AetherUtilityProvider?>(null) }
    var activeSpecialist by remember { mutableStateOf<AetherAiSpecialist?>(null) }
    var utilityIntents by remember { mutableStateOf<List<AetherUtilityIntent>>(emptyList()) }
    var refInput by remember { mutableStateOf("KZN-PARTNER-01") }
    var refRecords by remember { mutableStateOf<List<AetherReferralRecord>>(emptyList()) }
    var bannerMsg by remember { mutableStateOf<String?>(null) }

    // v8 Net P&L & Autopilot Revenue Engine State
    var simInput by remember { mutableStateOf(AetherSimulationInput()) }
    var pnlInput by remember { mutableStateOf(AetherPnlInput()) }
    var streamCategoryFilter by remember { mutableStateOf<AetherRevenueCategory?>(null) }
    var streamSortMode by remember { mutableStateOf(AetherStreamSortMode.REVENUE) }
    var playbooks by remember { mutableStateOf(AetherAutopilotRepository.defaultPlaybooks) }
    var dryRunResults by remember { mutableStateOf<List<AetherPlaybookEvaluationResult>>(emptyList()) }
    var savedScenarios by remember { mutableStateOf<List<AetherSavedScenario>>(emptyList()) }

    // Global Verified Corporate Partner Portals (POPIA / GDPR Safe)
    var prospects by remember { mutableStateOf(com.example.switchuniversal.data.repository.GlobalProspectRepository.initialProspects) }
    var selectedProspectRegion by remember { mutableStateOf("All") }
    var showAddProspectDialog by remember { mutableStateOf(false) }
    var showLeadBotsDialog by remember { mutableStateOf(false) }
    var planSegmentFilter by remember { mutableStateOf<PlanSegment?>(null) }
    var activeDirectPlan by remember { mutableStateOf<DirectInternetPlan?>(null) }
    val catalogCurrency = remember(selectedCurrency) {
        CatalogCurrency.entries.find { it.code == selectedCurrency.code } ?: CatalogCurrency.ZAR
    }
    val filteredDirectAetherPlans = remember(planSegmentFilter) {
        if (planSegmentFilter == null) InternetPlanCatalog.aetherNetPlans
        else InternetPlanCatalog.aetherNetPlans.filter { it.segment == planSegmentFilter }
    }

    val filteredProspects = remember(prospects, selectedProspectRegion) {
        if (selectedProspectRegion == "All") prospects
        else prospects.filter { it.region == selectedProspectRegion }
    }

    val simulationResult = remember(simInput, selectedCurrency) {
        AetherAutopilotRepository.simulate(simInput, selectedCurrency)
    }

    val pnlResult = remember(simInput, pnlInput, selectedCurrency, utilityIntents.size, refRecords.size) {
        AetherAutopilotRepository.computePnl(
            simInput = simInput,
            pnlInput = pnlInput,
            currency = selectedCurrency,
            liveUtilityIntents = utilityIntents.size,
            liveReferrals = refRecords.size
        )
    }

    val forecastResult = remember(simInput, selectedCurrency) {
        AetherAutopilotRepository.forecast12Months(simInput, selectedCurrency)
    }

    val readinessReport = remember(playbooks) {
        AetherAutopilotRepository.buildReadinessReport(playbooks)
    }

    val filteredStreams = remember(simulationResult, streamCategoryFilter, streamSortMode) {
        val base = if (streamCategoryFilter == null) simulationResult.streams
        else simulationResult.streams.filter { it.def.category == streamCategoryFilter }
        when (streamSortMode) {
            AetherStreamSortMode.REVENUE -> base.sortedByDescending { it.monthlyZar }
            AetherStreamSortMode.MARGIN -> base.sortedByDescending { it.def.targetGrossMarginPct }
            AetherStreamSortMode.READINESS -> base.sortedBy {
                when (it.def.adapterStatus) {
                    "ADAPTER_READY" -> 0
                    "BLOCKED_CREDENTIALS_REQUIRED" -> 1
                    else -> 2
                }
            }
        }
    }

    val sectionTitles = listOf("Autopilot (18)", "Prospects (${prospects.size})", "SUPER-OS", "Plans (12)", "Utilities (7)", "AI Team (15)", "Auto & Ref")
    val continents = remember {
        listOf("All") + AetherNetRepository.utilityProviders.map { it.continent }.distinct()
    }

    val filteredUtilities = remember(selectedContinent) {
        if (selectedContinent == "All") AetherNetRepository.utilityProviders
        else AetherNetRepository.utilityProviders.filter { it.continent == selectedContinent }
    }

    val filteredSpecialists = remember(selectedLineFilter) {
        if (selectedLineFilter == null) AetherNetRepository.aiSpecialists
        else AetherNetRepository.aiSpecialists.filter { it.line == selectedLineFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("aether_net_super_screen")
    ) {
        // Brand Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            QuantumNavySurface.copy(alpha = 0.88f),
                            Color(0xCC061B33),
                            QuantumNavyDark.copy(alpha = 0.72f)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.linearGradient(listOf(ElectricCyan, ElectricBlue))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Public, contentDescription = null, tint = Color.Black, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AETHER-NeT SUPER",
                                color = NeutralTextWhite,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = "v8 • NET P&L & AUTOPILOT • Switch Universal Group",
                                color = ElectricCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        AetherCurrency.entries.forEach { curr ->
                            FilterChip(
                                selected = selectedCurrency == curr,
                                onClick = { selectedCurrency = curr },
                                label = { Text(curr.code, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = QuantumGold,
                                    selectedLabelColor = Color.Black
                                ),
                                modifier = Modifier.testTag("aether_currency_${curr.code}")
                            )
                        }
                    }
                }

                Text(
                    text = "Global VNO, Quad-Play Super-App & 7-Continent Utility Orchestrator — uMhlanga / ZA to 195+ countries.",
                    color = NeutralTextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                // Sub-navigation Tabs
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(sectionTitles) { index, title ->
                        val active = selectedSection == index
                        FilterChip(
                            selected = active,
                            onClick = { selectedSection = index },
                            label = {
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            },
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
                            modifier = Modifier.testTag("aether_section_tab_$index")
                        )
                    }
                }
            }
        }

        if (bannerMsg != null) {
            Surface(
                color = PhotonicsGreen.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(bannerMsg!!, color = NeutralTextWhite, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { bannerMsg = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss notification", tint = NeutralTextMuted)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedSection) {
                0 -> {
                    item {
                        AetherAutopilotHeaderCard(
                            simulation = simulationResult,
                            onApplyPreset = { preset ->
                                simInput = preset
                                val defaultMkt = when {
                                    preset.activeSubscribers <= 500 -> 25000.0
                                    preset.activeSubscribers <= 3500 -> 180000.0
                                    preset.activeSubscribers <= 15000 -> 650000.0
                                    else -> 2800000.0
                                }
                                pnlInput = pnlInput.copy(
                                    monthlyMarketingSpendZar = defaultMkt,
                                    includeGlobalRegReserve = preset.activeSubscribers >= 500
                                )
                                bannerMsg = "Scenario scaled to ${String.format(java.util.Locale.US, "%,d", preset.activeSubscribers)} active subscribers (PROJECTION)."
                            }
                        )
                    }

                    item {
                        AetherNetPnlCard(
                            pnlInput = pnlInput,
                            pnlResult = pnlResult,
                            onChange = { pnlInput = it }
                        )
                    }

                    item {
                        AetherReadinessGaugeCard(report = readinessReport)
                    }

                    item {
                        AetherForecastChartCard(forecast = forecastResult)
                    }

                    item {
                        AetherGrowthSlidersCard(
                            input = simInput,
                            onChange = { simInput = it }
                        )
                    }

                    item {
                        AetherScenarioComparisonCard(
                            current = simulationResult,
                            savedScenarios = savedScenarios,
                            onBookmarkCurrent = {
                                val id = "SN-${UUID.randomUUID().toString().take(4).uppercase()}"
                                val snap = AetherSavedScenario(
                                    id = id,
                                    label = "${String.format(java.util.Locale.US, "%,d", simInput.activeSubscribers)} subs • ${simInput.b2bTenants} B2B",
                                    input = simInput,
                                    result = simulationResult
                                )
                                savedScenarios = (listOf(snap) + savedScenarios).take(5)
                                bannerMsg = "Saved baseline snapshot ${snap.label} for comparison."
                            },
                            onDeleteScenario = { id ->
                                savedScenarios = savedScenarios.filterNot { it.id == id }
                            }
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = streamCategoryFilter == null,
                                        onClick = { streamCategoryFilter = null },
                                        label = { Text("All (${simulationResult.streams.size})", fontSize = 10.sp) },
                                        modifier = Modifier.testTag("aether_stream_filter_ALL")
                                    )
                                }
                                items(AetherRevenueCategory.entries) { cat ->
                                    FilterChip(
                                        selected = streamCategoryFilter == cat,
                                        onClick = { streamCategoryFilter = cat },
                                        label = { Text(cat.label, fontSize = 10.sp) },
                                        modifier = Modifier.testTag("aether_stream_filter_${cat.name}")
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(AetherStreamSortMode.entries) { mode ->
                                    FilterChip(
                                        selected = streamSortMode == mode,
                                        onClick = { streamSortMode = mode },
                                        label = { Text("Sort: ${mode.label}", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = QuantumGold,
                                            selectedLabelColor = Color.Black
                                        ),
                                        modifier = Modifier.testTag("aether_stream_sort_${mode.name}")
                                    )
                                }
                            }
                        }
                    }

                    items(filteredStreams, key = { it.def.streamCode }) { streamProj ->
                        AetherRevenueStreamCard(
                            projection = streamProj,
                            currency = selectedCurrency
                        )
                    }

                    item {
                        AetherPlaybooksSectionCard(
                            playbooks = playbooks,
                            dryRunResults = dryRunResults,
                            onTogglePlaybook = { pbId ->
                                playbooks = playbooks.map {
                                    if (it.id == pbId) it.copy(isEnabled = !it.isEnabled) else it
                                }
                            },
                            onRunDryEvaluation = {
                                dryRunResults = AetherAutopilotRepository.evaluatePlaybooksDryRun(playbooks)
                                bannerMsg = "Dry-run evaluated ${dryRunResults.size} active autopilot playbooks (0 live charges or emails executed)."
                            }
                        )
                    }
                }

                1 -> {
                    item {
                        AetherProspectsHeaderCard(
                            totalCount = prospects.size,
                            appliedCount = prospects.count {
                                it.stage != com.example.switchuniversal.data.repository.GlobalProspectStage.RESEARCHED_UNCONTACTED
                            },
                            selectedRegion = selectedProspectRegion,
                            onSelectRegion = { selectedProspectRegion = it },
                            onOpenAddDialog = { showAddProspectDialog = true },
                            onOpenLeadBots = { showLeadBotsDialog = true }
                        )
                    }
                    items(filteredProspects, key = { it.id }) { prospect ->
                        AetherProspectCard(
                            prospect = prospect,
                            onAdvanceStage = {
                                val nextStage = prospect.stage.next()
                                prospects = prospects.map {
                                    if (it.id == prospect.id) it.copy(stage = nextStage) else it
                                }
                                bannerMsg = "${prospect.organization} moved to ${nextStage.label} (audit trail updated)."
                            }
                        )
                    }
                }

                2 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("CORE NETWORK: SUPER-OS", color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                                    AetherStatusBadge("<10ms TARGET • PROJECTION", QuantumGold)
                                }
                                Text(
                                    text = "Unified static IP failover architecture across 5 access layers and 4 regional Anycast PoPs.",
                                    color = NeutralTextMuted,
                                    fontSize = 11.sp
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(AetherNetRepository.superOsStack) { tech ->
                                        AetherStatusBadge(tech, ElectricCyan)
                                    }
                                }
                                HorizontalDivider(color = QuantumNavyBorder)
                                AetherNetRepository.accessLayers.forEach { layer ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(layer, color = NeutralTextWhite, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("REGIONAL ANYCAST PoPs (4)", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    }

                    items(AetherNetRepository.regionalPops, key = { it.popCode }) { pop ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                            border = BorderStroke(1.dp, QuantumNavyBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${pop.popCode} — ${pop.city}",
                                        color = NeutralTextWhite,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text("${pop.country} • ${pop.continent}", color = NeutralTextMuted, fontSize = 11.sp)
                                }
                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    AetherStatusBadge("<${pop.targetFailoverMs}ms", PhotonicsGreen)
                                    AetherStatusBadge(pop.status, QuantumGold)
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = planSegmentFilter == null,
                                    onClick = { planSegmentFilter = null },
                                    label = { Text("All Plans (12)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("aether_seg_ALL")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = planSegmentFilter == PlanSegment.CUSTOMER,
                                    onClick = { planSegmentFilter = PlanSegment.CUSTOMER },
                                    label = { Text("Customers (6)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("aether_seg_CUSTOMER")
                                )
                            }
                            item {
                                FilterChip(
                                    selected = planSegmentFilter == PlanSegment.BUSINESS,
                                    onClick = { planSegmentFilter = PlanSegment.BUSINESS },
                                    label = { Text("Business (6)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("aether_seg_BUSINESS")
                                )
                            }
                        }
                    }
                    items(filteredDirectAetherPlans, key = { it.sku }) { plan ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                            border = BorderStroke(
                                1.dp,
                                if (plan.popular) QuantumGold else if (plan.segment == PlanSegment.BUSINESS) ElectricCyan.copy(alpha = 0.7f) else QuantumNavyBorder
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("aether_plan_card_${plan.sku}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(plan.name, color = NeutralTextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Text("${plan.speedLabel} • ${plan.sku}", color = ElectricCyan, fontSize = 11.sp)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = plan.formatMonthly(catalogCurrency),
                                            color = if (plan.isFreePlan) PhotonicsGreen else QuantumGold,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = if (plan.isFreePlan) "FOREVER" else "Dep: ${plan.formatDeposit(catalogCurrency)}",
                                            color = NeutralTextMuted,
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AetherStatusBadge(plan.segment.label.uppercase(), if (plan.segment == PlanSegment.BUSINESS) ElectricCyan else PhotonicsGreen)
                                    AetherStatusBadge("ZERO CONTRACTS", PhotonicsGreen)
                                    if (plan.popular) AetherStatusBadge("POPULAR", QuantumGold)
                                }
                                Text("${plan.highlight} • ${plan.voiceMins} mins • ${plan.aiTokens} tokens", color = QuantumGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                plan.features.forEach { feat ->
                                    Text("• $feat", color = NeutralTextMuted, fontSize = 11.sp)
                                }
                                Button(
                                    onClick = { activeDirectPlan = plan },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (plan.popular || plan.segment == PlanSegment.BUSINESS) QuantumGold else ElectricCyan,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("aether_plan_btn_${plan.sku}")
                                ) {
                                    Text(if (plan.isFreePlan) "Activate Free Plan" else "Buy Plan Now (HTTP 402 Escrow)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        Surface(
                            color = QuantumGold.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "7-Continent Utility Hub: 0% customer fee via authorized STS aggregators (non-custodial). 2.5% merchant rebate is a PROJECTION pending live aggregator agreements.",
                                color = QuantumGold,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(continents) { continent ->
                                FilterChip(
                                    selected = selectedContinent == continent,
                                    onClick = { selectedContinent = continent },
                                    label = { Text(continent, fontSize = 11.sp) },
                                    modifier = Modifier.testTag("aether_continent_$continent")
                                )
                            }
                        }
                    }

                    items(filteredUtilities, key = { it.code }) { util ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                            border = BorderStroke(1.dp, QuantumNavyBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(util.name, color = NeutralTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("${util.country} • ${util.continent} • ${util.utilityType}", color = NeutralTextMuted, fontSize = 11.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AetherStatusBadge("0% FEE", PhotonicsGreen)
                                        AetherStatusBadge("2.5% REBATE (PROJECTION)", QuantumGold)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { activeUtilityProvider = util },
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("aether_util_btn_${util.code}")
                                ) {
                                    Text("STS Intent", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (utilityIntents.isNotEmpty()) {
                        item {
                            Text("RECENT NON-CUSTODIAL INTENTS", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        items(utilityIntents, key = { it.id }) { intent ->
                            Surface(
                                color = QuantumNavySurface,
                                border = BorderStroke(1.dp, QuantumNavyBorder),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${intent.id} • ${intent.providerName}", color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Meter ${intent.meterNumber} • ${intent.currency.symbol}${String.format(java.util.Locale.US, "%.2f", intent.amount)} • Rebate (PROJECTION): ${intent.currency.symbol}${String.format(java.util.Locale.US, "%.2f", intent.projectedRebate)}",
                                        color = NeutralTextMuted,
                                        fontSize = 10.sp
                                    )
                                    Text(intent.status, color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                5 -> {
                    item {
                        Text(
                            text = "15 Humanized 24/7 AI Specialists (Disclosed AI Personas + WebRTC Voice Signaling)",
                            color = NeutralTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedLineFilter == null,
                                    onClick = { selectedLineFilter = null },
                                    label = { Text("All (15)", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("aether_line_ALL")
                                )
                            }
                            items(AetherLineCode.entries) { line ->
                                val count = AetherNetRepository.aiSpecialists.count { it.line == line }
                                FilterChip(
                                    selected = selectedLineFilter == line,
                                    onClick = { selectedLineFilter = line },
                                    label = { Text("${line.code} ($count)", fontSize = 11.sp) },
                                    modifier = Modifier.testTag("aether_line_${line.code}")
                                )
                            }
                        }
                    }
                    items(filteredSpecialists, key = { it.id }) { sp ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                            border = BorderStroke(1.dp, QuantumNavyBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(ElectricCyan.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = sp.displayName.take(2).uppercase(),
                                            color = ElectricCyan,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(sp.displayName, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("${sp.codeName} • ${sp.line.code}", color = ElectricCyan, fontSize = 10.sp)
                                        Text(sp.specialty, color = NeutralTextMuted, fontSize = 10.sp, lineHeight = 14.sp)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { activeSpecialist = sp },
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("aether_chat_btn_${sp.id}")
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = "Chat with ${sp.displayName}", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Chat", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                6 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("90-DAY ?ref= PARTNER ATTRIBUTION", color = ElectricCyan, fontSize = 12.sp, fontWeight = FontWeight.Black)
                                Text(
                                    "Track recurring partner commission estimates (15% default) over a 90-day attribution window with automatic cleanup on cancellation.",
                                    color = NeutralTextMuted,
                                    fontSize = 11.sp
                                )
                                OutlinedTextField(
                                    value = refInput,
                                    onValueChange = { refInput = it },
                                    label = { Text("Partner ?ref= Code") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("aether_ref_code_input")
                                )
                                Text(
                                    text = "Link Preview: https://aether.switchuniversal.com/?ref=${refInput.trim().ifBlank { "PARTNER" }}",
                                    color = PhotonicsGreen,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Button(
                                    onClick = {
                                        val plan = AetherNetRepository.plans[3] // 1 Gbps Quad-Play
                                        val rec = AetherReferralRecord(
                                            id = "REF-${UUID.randomUUID().toString().take(6).uppercase()}",
                                            refCode = refInput.trim().ifBlank { "PARTNER" },
                                            planName = plan.name,
                                            commissionRatePct = 15.0,
                                            estimatedMonthlyZar = AetherNetRepository.calculateReferralCommissionZar(plan, 15.0)
                                        )
                                        refRecords = listOf(rec) + refRecords
                                        bannerMsg = "90-day attribution ${rec.id} recorded for ${rec.refCode}."
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("aether_track_ref_btn")
                                ) {
                                    Text("Log 90-Day Referral Attribution", fontWeight = FontWeight.Bold)
                                }

                                refRecords.forEach { r ->
                                    Surface(
                                        color = QuantumNavySurface,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, QuantumNavyBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${r.id} • ${r.refCode} • ${r.planName} • Est. R${String.format(java.util.Locale.US, "%.2f", r.estimatedMonthlyZar)}/mo (${r.windowDays}d • ${r.metricLabel})",
                                            color = NeutralTextWhite,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text("FULL-STACK AUTOMATION ADAPTERS", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    }

                    items(AetherNetRepository.automationAdapters, key = { it.id }) { adapter ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                            border = BorderStroke(1.dp, QuantumNavyBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(adapter.component, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    AetherStatusBadge(
                                        adapter.status,
                                        if (adapter.status.contains("BLOCKED")) QuantumGold else ElectricCyan
                                    )
                                }
                                Text(adapter.purpose, color = NeutralTextMuted, fontSize = 11.sp)
                                Text("Env Secret: ${adapter.envVar}", color = PhotonicsGreen, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }

            item {
                GovernanceFooterNotice(modifier = Modifier.padding(top = 6.dp))
            }
        }
    }

    activeUtilityProvider?.let { provider ->
        AetherUtilityOrderDialog(
            provider = provider,
            currency = selectedCurrency,
            onSubmit = { intent ->
                utilityIntents = listOf(intent) + utilityIntents
                activeUtilityProvider = null
                bannerMsg = "Intent ${intent.id} created (HTTP 402 payment gate — non-custodial)."
            },
            onDismiss = { activeUtilityProvider = null }
        )
    }

    activeSpecialist?.let { sp ->
        AetherSpecialistChatDialog(
            specialist = sp,
            onDismiss = { activeSpecialist = null }
        )
    }

    if (showAddProspectDialog) {
        AddProspectDialog(
            onAdd = { newProspect ->
                prospects = listOf(newProspect) + prospects
                showAddProspectDialog = false
                bannerMsg = "Added official corporate portal ${newProspect.organization} (${newProspect.country})."
            },
            onDismiss = { showAddProspectDialog = false }
        )
    }

    if (showLeadBotsDialog) {
        LeadBotLauncherDialog(
            existingOrganizationNames = prospects.map { it.organization }.toSet(),
            existingWebsites = prospects.map { it.officialWebsite }.toSet(),
            onAddSingleLead = { draft ->
                val p = com.example.switchuniversal.data.repository.LeadBotEngine.toGlobalCorporateProspect(draft)
                prospects = listOf(p) + prospects
                bannerMsg = "${draft.assignedBot} added ${p.organization} (Uncontacted — public portal)."
            },
            onAddAllLeads = { drafts ->
                val newOnes = drafts.map {
                    com.example.switchuniversal.data.repository.LeadBotEngine.toGlobalCorporateProspect(it)
                }
                prospects = newOnes + prospects
                bannerMsg = "Bots added ${newOnes.size} verified corporate portals across selected region."
            },
            onDismiss = { showLeadBotsDialog = false }
        )
    }

    activeDirectPlan?.let { plan ->
        DirectPlanCheckoutDialog(
            plan = plan,
            initialCurrency = catalogCurrency,
            onDismiss = { activeDirectPlan = null },
            onOrderCreated = { receipt ->
                bannerMsg = "Order ${receipt.orderRef} staged (${receipt.status}) — Due: ${InternetPlanCatalog.formatZar(receipt.amountDueNowZar.toDouble())}."
            }
        )
    }
}

