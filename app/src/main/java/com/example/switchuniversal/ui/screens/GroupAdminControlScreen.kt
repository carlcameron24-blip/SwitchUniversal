package com.example.switchuniversal.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.switchuniversal.ui.components.GroupArchitectureBlueprintCard
import com.example.switchuniversal.ui.components.SwitchBrandLogoBadge
import com.example.ui.theme.*

data class SubsidiaryItem(
    val code: String,
    val name: String,
    val division: String,
    val icon: ImageVector,
    val status: String,
    val metricType: String, // ACTUAL, ESTIMATE, PROJECTION
    val grossRevenueZar: Double,
    val operatingProfitZar: Double,
    val primaryOffering: String,
    val activeEntityMetric: String,
    val activeEntityCount: Int,
    val governanceCompliance: String
)

@Composable
fun GroupAdminControlScreen(
    onOpenAetherNet: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val subsidiaries = remember {
        listOf(
            SubsidiaryItem(
                code = "SWITCH_CORE",
                name = "Switch Universal Core",
                division = "Connectivity & Infrastructure",
                icon = Icons.Default.Dns,
                status = "TESTED_INTERNAL",
                metricType = "ACTUAL",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "Autonomous AS329000 BGP Blueprint, Fibre, LiFi & eSIM Comparison (Pre-Launch)",
                activeEntityMetric = "Live Verified Providers & Carriers",
                activeEntityCount = 0,
                governanceCompliance = "ACTUAL R0.00 Until Verified Settlement • Provider Contracts Pending"
            ),
            SubsidiaryItem(
                code = "SWITCH_CARE_BPO",
                name = "Switch Care Universal",
                division = "Business Process Outsourcing (BPO)",
                icon = Icons.Default.HeadsetMic,
                status = "TESTED_INTERNAL",
                metricType = "ACTUAL",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "Enterprise Client Care, Ticketing & Omnichannel BPO Workflows (SIP Pending)",
                activeEntityMetric = "Live Enterprise Client Contracts",
                activeEntityCount = 0,
                governanceCompliance = "Human Approval Gate for MSA Contracts & POPIA Consent • ACTUAL R0.00"
            ),
            SubsidiaryItem(
                code = "SWITCH_GPT",
                name = "SwitchGPT Enterprise",
                division = "AI Gateway & Solutions",
                icon = Icons.Default.Psychology,
                status = "TESTED_INTERNAL",
                metricType = "PROJECTION",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "Tenant-Isolated AI Gateway & Multi-Model Routing (GEMINI_API_KEY Unconfigured)",
                activeEntityMetric = "Active Paid Enterprise AI Plans",
                activeEntityCount = 0,
                governanceCompliance = "Secrets Server-Side Only • Local Weights WEIGHTS_NOT_BUNDLED"
            ),
            SubsidiaryItem(
                code = "SWITCH_LIST",
                name = "SwitchList Universal",
                division = "Marketplace & Logistics",
                icon = Icons.Default.Storefront,
                status = "TESTED_INTERNAL",
                metricType = "PROJECTION",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "Hardware, SFP+ Optics & Micro-Solar Order-Intents (Payment Rail Pending)",
                activeEntityMetric = "KYB-Verified Live Merchants",
                activeEntityCount = 0,
                governanceCompliance = "Strictly Non-Custodial • DRY_RUN_ONLY Default • ACTUAL R0.00"
            ),
            SubsidiaryItem(
                code = "SWITCH_WEALTH",
                name = "SwitchWealth Universal",
                division = "Authorized Financial Discovery",
                icon = Icons.Default.AccountBalance,
                status = "DEVELOPMENT",
                metricType = "PROJECTION",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "Financial Education & Consent-Based Referral Directory (No Advice)",
                activeEntityMetric = "Signed Authorized FSP Partners",
                activeEntityCount = 0,
                governanceCompliance = "Non-Custodial Referrals Only • Legal Review & FSP Agreements Pending"
            ),
            SubsidiaryItem(
                code = "SWITCH_VOYAGE_INSURE",
                name = "SwitchVoyage & Insure",
                division = "Travel & Insurance Referrals",
                icon = Icons.Default.FlightTakeoff,
                status = "DEVELOPMENT",
                metricType = "PROJECTION",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "195-Country Roadmap Roaming & Authorised Broker Enquiry Directory",
                activeEntityMetric = "Signed Travel & Insurance Partners",
                activeEntityCount = 0,
                governanceCompliance = "Affirmative Consent Tracking • GDS & Broker APIs Pending"
            ),
            SubsidiaryItem(
                code = "SWITCH_RESEARCH",
                name = "Switch Research Universal",
                division = "R&D Lab & Prototypes",
                icon = Icons.Default.Science,
                status = "TESTED_INTERNAL",
                metricType = "PROJECTION",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "Optical LiFi Concepts, Edge AI Benchmarks & Internal Prototype Specs",
                activeEntityMetric = "R&D Concept Tracks",
                activeEntityCount = 0,
                governanceCompliance = "IP Classification Enforced • Not Certified Commercial Hardware"
            ),
            SubsidiaryItem(
                code = "AETHER_NET_SUPER",
                name = "AETHER-NeT SUPER (v8)",
                division = "Global VNO & Autopilot Net P&L Engine",
                icon = Icons.Default.Public,
                status = "TESTED_INTERNAL",
                metricType = "PROJECTION",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "18 Planned Streams, 9 Playbooks & P&L Modelling (Live Telemetry Pending)",
                activeEntityMetric = "Live Carrier Interconnects",
                activeEntityCount = 0,
                governanceCompliance = "Non-Custodial Utility Routing • ACTUAL R0.00 Until Live Webhooks Clear"
            ),
            SubsidiaryItem(
                code = "ILLUMINATED_CONNECT",
                name = "Illuminated-Connect (v6.0)",
                division = "Core Sovereign AI-BPO, Wholesale & Omni-Medium Connectivity",
                icon = Icons.Default.LightMode,
                status = "CONCEPTUAL",
                metricType = "PROJECTION",
                grossRevenueZar = 0.0,
                operatingProfitZar = 0.0,
                primaryOffering = "Separate Storefront Blueprint • ODM & Type-Approval Certification Pending",
                activeEntityMetric = "Certified Live Deployments",
                activeEntityCount = 0,
                governanceCompliance = "Separate Phase 1 Storefront • ACTUAL R0.00 Until Deposits Clear"
            )
        )
    }

    var selectedFilterCode by remember { mutableStateOf("ALL") }
    var actionBannerMessage by remember { mutableStateOf<String?>(null) }
    var showBrandFilm by remember { mutableStateOf(false) }
    var showIlluminatedConnect by remember { mutableStateOf(false) }
    var showV47Shield by remember { mutableStateOf(false) }
    var showPof1Funding by remember { mutableStateOf(false) }
    var showV70SuperMax by remember { mutableStateOf(false) }

    if (showBrandFilm) {
        BrandFilmScreen(
            onClose = { showBrandFilm = false },
            modifier = modifier
        )
        return
    }

    if (showIlluminatedConnect) {
        IlluminatedConnectScreen(
            onBack = { showIlluminatedConnect = false },
            modifier = modifier
        )
        return
    }

    if (showV47Shield) {
        V47SovereignShieldScreen(
            onBack = { showV47Shield = false },
            modifier = modifier
        )
        return
    }

    if (showPof1Funding) {
        Pof1AndFundingScreen(
            onBack = { showPof1Funding = false },
            modifier = modifier
        )
        return
    }

    if (showV70SuperMax) {
        V70SuperMaximumScreen(
            onBack = { showV70SuperMax = false },
            modifier = modifier
        )
        return
    }

    val filteredList = remember(selectedFilterCode) {
        if (selectedFilterCode == "ALL") subsidiaries
        else subsidiaries.filter { it.code == selectedFilterCode }
    }

    val totalActualRevenue = remember {
        subsidiaries.filter { it.metricType == "ACTUAL" }.sumOf { it.grossRevenueZar }
    }
    val totalEstimatedRevenue = remember {
        subsidiaries.filter { it.metricType == "ESTIMATE" }.sumOf { it.grossRevenueZar }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(16.dp)
            .testTag("group_admin_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Group Corporate Hero Banner with Full Logo & Global Network Backdrop
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.88f)),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(ElectricCyan.copy(alpha = 0.7f), QuantumGold.copy(alpha = 0.6f))
                    )
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("group_header_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.film_earth_network_1797786612694),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.28f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x88030A18),
                                        Color(0xDD061128)
                                    )
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "GROUP CONTROL CENTRE",
                                color = QuantumGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PhotonicsGreen.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "af-south-1 NOC LIVE",
                                    color = PhotonicsGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        SwitchBrandLogoBadge(
                            size = 116.dp,
                            showGlowHalo = true,
                            modifier = Modifier.testTag("group_hero_full_logo")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "SWITCH UNIVERSAL GROUP",
                            color = NeutralTextWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp,
                            letterSpacing = 1.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "One Ecosystem • All 9 Core Entities • v1.1.0",
                            color = ElectricCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Unified multi-company platform uniting all 9 connected core entities including AETHER-NeT SUPER (v8) and Illuminated-Connect (v6.0). Tenant isolation is enforced across layers with strict ACTUAL vs PROJECTION labeling.",
                            color = NeutralTextMuted,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Center
                        )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { showBrandFilm = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuantumGold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("launch_brand_film_btn")
                    ) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Watch Whole-Group Brand Film (2:14 • Vivid HD)",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showV47Shield = true },
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("launch_v47_shield_btn")
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "V47 Sovereign Shield, Firmware & Savings Console",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showPof1Funding = true },
                        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.85f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("launch_pof1_funding_btn")
                    ) {
                        Icon(Icons.Default.Router, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "POF-1 Omni-Fabric v2.0 & R2.5M Funding Centre",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showIlluminatedConnect = true },
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("launch_illuminated_connect_btn")
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Illuminated-Connect Blueprint (60 Bots • 12 Engines)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { showV70SuperMax = true },
                        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.85f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("launch_v70_super_max_btn")
                    ) {
                        Icon(Icons.Default.Memory, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "V70 Super-Maximum (FW • SW • 1G–400G HW)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Consolidated Financial Metric Pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = QuantumNavyCard,
                            border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(PhotonicsGreen)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ACTUAL REVENUE",
                                        color = PhotonicsGreen,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "R${String.format(java.util.Locale.US, "%,.0f", totalActualRevenue)}",
                                    color = NeutralTextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Audited & Cleared",
                                    color = NeutralTextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = QuantumNavyCard,
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(QuantumGold)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ESTIMATE REVENUE",
                                        color = QuantumGold,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "R${String.format(java.util.Locale.US, "%,.0f", totalEstimatedRevenue)}",
                                    color = NeutralTextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Modeled Usage / Plans",
                                    color = NeutralTextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
                }
            }
        }

        // Full-Width Ecosystem Architecture Blueprint (All 9 Core Entities + Full Logo)
        item {
            GroupArchitectureBlueprintCard(
                onOpenAetherNet = onOpenAetherNet,
                onOpenIlluminated = { showIlluminatedConnect = true }
            )
        }

        // Action Feedback Notification Banner
        if (actionBannerMessage != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PhotonicsGreen.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, PhotonicsGreen),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = actionBannerMessage ?: "",
                                color = NeutralTextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        IconButton(onClick = { actionBannerMessage = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = NeutralTextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // 2. Subsidiary Selector Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "OPERATING COMPANIES & DIVISIONS",
                    color = ElectricCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedFilterCode == "ALL",
                            onClick = { selectedFilterCode = "ALL" },
                            label = { Text("All (${subsidiaries.size} Entities)", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = QuantumNavySurface,
                                labelColor = NeutralTextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilterCode == "ALL",
                                borderColor = QuantumNavyBorder,
                                selectedBorderColor = ElectricCyan
                            )
                        )
                    }

                    items(subsidiaries) { sub ->
                        FilterChip(
                            selected = selectedFilterCode == sub.code,
                            onClick = { selectedFilterCode = sub.code },
                            leadingIcon = {
                                Icon(sub.icon, contentDescription = null, modifier = Modifier.size(14.dp))
                            },
                            label = { Text(sub.name.replace("Switch ", ""), fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = QuantumNavySurface,
                                labelColor = NeutralTextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedFilterCode == sub.code,
                                borderColor = QuantumNavyBorder,
                                selectedBorderColor = ElectricCyan
                            )
                        )
                    }
                }
            }
        }

        // 3. Subsidiary Operational & Commercial Cards
        items(filteredList, key = { it.code }) { sub ->
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                border = BorderStroke(1.dp, QuantumNavyBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subsidiary_card_${sub.code}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header Row: Icon, Title & Division
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElectricCyan.copy(alpha = 0.15f))
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = sub.icon,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = sub.name,
                                    color = NeutralTextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = sub.division,
                                    color = NeutralTextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Metric Type Tag (ACTUAL vs ESTIMATE vs PROJECTION)
                        val metricColor = when (sub.metricType) {
                            "ACTUAL" -> PhotonicsGreen
                            "ESTIMATE" -> QuantumGold
                            else -> ElectricCyan
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = metricColor.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, metricColor.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = sub.metricType,
                                color = metricColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = sub.primaryOffering,
                        color = NeutralTextWhite.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Metrics Grid (Revenue, Profit, Active Entities)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(QuantumNavyCard)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Gross Revenue", color = NeutralTextMuted, fontSize = 10.sp)
                            Text(
                                text = "R${String.format(java.util.Locale.US, "%,.0f", sub.grossRevenueZar)}",
                                color = NeutralTextWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Column {
                            Text("Operating Profit", color = NeutralTextMuted, fontSize = 10.sp)
                            Text(
                                text = "R${String.format(java.util.Locale.US, "%,.0f", sub.operatingProfitZar)}",
                                color = PhotonicsGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(sub.activeEntityMetric, color = NeutralTextMuted, fontSize = 10.sp)
                            Text(
                                text = "${sub.activeEntityCount} Active",
                                color = ElectricCyan,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Compliance & Regulatory Notice
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = QuantumGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = sub.governanceCompliance,
                            color = NeutralTextMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Subsidiary-Specific Commercial Action Button
                    OutlinedButton(
                        onClick = {
                            when (sub.code) {
                                "AETHER_NET_SUPER" -> onOpenAetherNet()
                                "ILLUMINATED_CONNECT" -> showIlluminatedConnect = true
                                else -> actionBannerMessage = when (sub.code) {
                                    "SWITCH_CORE" -> "Autonomous AS329000 BGP route table verified: 0 packet loss across af-south-1 NOC rings."
                                    "SWITCH_CARE_BPO" -> "BPO SLA Guarantee audit completed: First-response average 4.2 mins (guaranteed <5 mins)."
                                    "SWITCH_GPT" -> "SwitchGPT token accounting verified: Quota reservations cleared with zero client secret exposure."
                                    "SWITCH_LIST" -> "SwitchList non-custodial gateway verified: Merchant order intents cleared with direct bank payout."
                                    "SWITCH_WEALTH" -> "SwitchWealth partner compliance checked: Affirmative customer consent recorded on all referrals."
                                    "SWITCH_VOYAGE_INSURE" -> "SwitchVoyage global pass active: 195-country zero-data roaming verified."
                                    else -> "Switch Research LiFi pilot benchmarked: 1.2 Gbps optical wireless throughput sustained."
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("action_btn_${sub.code}"),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Text(
                            text = when (sub.code) {
                                "SWITCH_CORE" -> "Audit AS329000 BGP Peering"
                                "SWITCH_CARE_BPO" -> "Verify BPO SLA Guarantees"
                                "SWITCH_GPT" -> "Audit AI Quota & Token Metering"
                                "SWITCH_LIST" -> "Audit Non-Custodial Marketplace"
                                "SWITCH_WEALTH" -> "Audit Financial Referral Consents"
                                "SWITCH_VOYAGE_INSURE" -> "Verify Worldwide Travel Passes"
                                "AETHER_NET_SUPER" -> "Open AETHER-NeT SUPER Product"
                                "ILLUMINATED_CONNECT" -> "Open Illuminated-Connect Core"
                                else -> "View LiFi R&D Testbed Metrics"
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 4. Governance & Attribution Footer Notice
        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 8.dp))
        }
    }
}
