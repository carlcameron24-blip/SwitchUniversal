package com.example.switchuniversal.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.switchuniversal.data.ai.*
import com.example.ui.theme.AlertRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PhotonicsGreen
import com.example.ui.theme.QuantumGold
import com.example.ui.theme.QuantumNavySurface
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

private enum class FacilityCategory(val label: String) {
    ALL("All"),
    EXTERIOR("Exterior"),
    INTERIOR("Interior"),
    INFRASTRUCTURE("Infra")
}

private data class FacilityRenderView(
    val id: String,
    val category: FacilityCategory,
    val code: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val drawableRes: Int
)

private val FACILITY_RENDERS = listOf(
    FacilityRenderView(
        "exterior", FacilityCategory.EXTERIOR, "01 EXTERIOR",
        "Coastal Obsidian Exterior",
        "Mount Edgecombe / uMhlanga • af-south-1",
        "Dark obsidian glass, warm-gold louver fins, electric cyan perimeter lighting, reflective water mirror & coastal palms.",
        R.drawable.img_cmd_exterior
    ),
    FacilityRenderView(
        "aerial_night", FacilityCategory.EXTERIOR, "02 NIGHT AERIAL",
        "Night Campus Aerial",
        "Coastal Ridge Masterplan",
        "Elevated night perspective showcasing the illuminated flagship campus, solar roof geometry & perimeter lighting along the KZN ridge.",
        R.drawable.img_cmd_aerial_night
    ),
    FacilityRenderView(
        "helipad_crown", FacilityCategory.EXTERIOR, "03 ROOF CROWN",
        "Solar Crown & Uplink Deck",
        "Indian Ocean Horizon • Twilight",
        "Sweeping matte-black solar louver canopy with warm-gold edge lighting, symmetric parabolic microwave dishes & cyan-ringed helipad.",
        R.drawable.img_cmd_helipad_crown
    ),
    FacilityRenderView(
        "courtyard_water", FacilityCategory.EXTERIOR, "04 COURTYARD",
        "Sunken Reflection Courtyard",
        "Biophilic Water Mirror Sanctuary",
        "Cantilevered obsidian walkways hovering above a mirror-still black infinity pool, cyan waterline ribbons & gold-uplit concrete arches.",
        R.drawable.img_cmd_courtyard_water
    ),
    FacilityRenderView(
        "sky_lounge", FacilityCategory.EXTERIOR, "05 SKY TERRACE",
        "Coastal Sky Lounge",
        "Executive Rooftop Hospitality",
        "Cantilevered sunset deck with infinity edge reflection pool, linear fire trough & warm cedar soffits for partner reviews.",
        R.drawable.img_cmd_sky_lounge
    ),
    FacilityRenderView(
        "atrium_lobby", FacilityCategory.INTERIOR, "06 ATRIUM",
        "Grand Arrival Atrium",
        "Double-Height Sculptural Lobby",
        "Helical architectural staircase, inlaid cyan terrazzo light channels, warm brass mezzanine & credentialed visitor gates.",
        R.drawable.img_cmd_atrium_lobby
    ),
    FacilityRenderView(
        "optical_tunnel", FacilityCategory.INTERIOR, "07 PHOTONICS",
        "Optical Fiber Arrival Portal",
        "One-Point Perspective Corridor",
        "Curved obsidian ribs embedded with rhythmic cyan & amber-gold fiber light lines reflecting on mirror-polished dark terrazzo.",
        R.drawable.img_cmd_optical_tunnel
    ),
    FacilityRenderView(
        "noc", FacilityCategory.INTERIOR, "08 NOC HALL",
        "Central NOC Amphitheatre",
        "Tiered Operations & Telemetry Hall",
        "Curved global topology wall, ergonomic slate console arc, acoustic walnut slats & indirect gold cove lighting.",
        R.drawable.img_cmd_interior_noc
    ),
    FacilityRenderView(
        "noc_mezzanine", FacilityCategory.INTERIOR, "09 MEZZANINE",
        "VIP Glass Overlook",
        "Elevated Investor Viewing Gallery",
        "Smoked-glass mezzanine lounge with brushed-brass balustrade looking straight down across the live glowing NOC tiers.",
        R.drawable.img_cmd_noc_mezzanine
    ),
    FacilityRenderView(
        "ai_studio", FacilityCategory.INTERIOR, "10 AI THEATRE",
        "270° AI Intelligence Theatre",
        "Division 08 Briefing Canvas",
        "Wrap-around ultra-fine-pitch LED canvas crowned by suspended warm-gold acoustic halo rings for live strategy showcases.",
        R.drawable.img_cmd_ai_studio
    ),
    FacilityRenderView(
        "boardroom", FacilityCategory.INTERIOR, "11 BOARDROOM",
        "Executive Funding Suite",
        "SEDFA / NYDA / Investor Reviews",
        "Curved twilight coastal glass, sculpted walnut & basalt table, recessed gold halo light & acoustic panels.",
        R.drawable.img_cmd_boardroom
    ),
    FacilityRenderView(
        "layout", FacilityCategory.INFRASTRUCTURE, "12 LAYOUT",
        "Isometric Campus Floor Plan",
        "5 Integrated Functional Zones",
        "Unifies Arrival Atrium, NOC Amphitheatre, Executive Funding Boardroom, POF-1 RF Lab & Secure Server Corridor.",
        R.drawable.img_cmd_layout_blueprint
    ),
    FacilityRenderView(
        "rflab", FacilityCategory.INFRASTRUCTURE, "13 RF LAB",
        "POF-1 Wireless Lab",
        "Hardware & Antenna Test Bench",
        "Anodized cyan-lit racks, parabolic & mmWave gimbal test stand, honed concrete floor & studio workbench lighting.",
        R.drawable.img_cmd_rf_lab
    ),
    FacilityRenderView(
        "server_vault", FacilityCategory.INFRASTRUCTURE, "14 CORE VAULT",
        "Core Data-Centre Corridor",
        "Fiber Interconnect Containment",
        "Symmetrical obsidian rack corridor with overhead cyan fiber raceways, gold floor guides & biometric cold-aisle airlock.",
        R.drawable.img_cmd_server_vault
    ),
    FacilityRenderView(
        "security_bunker", FacilityCategory.INFRASTRUCTURE, "15 SOC VAULT",
        "Zero-Trust Threat Sanctuary",
        "Sovereign Cyber Defence Core",
        "Shielded security sanctuary anchored by an illuminated midnight-navy globe centerpiece, backlit vertical fins & Switch-Guard™ pods.",
        R.drawable.img_cmd_security_bunker
    )
)

private data class RfPreset(
    val label: String,
    val latA: Double,
    val lonA: Double,
    val elevA: Double,
    val latB: Double,
    val lonB: Double,
    val elevB: Double,
    val freqGhz: Double
)

private val RF_PRESETS = listOf(
    RfPreset("Phoenix → uMhlanga", -29.7014, 31.0110, 95.0, -29.7267, 31.0844, 65.0, 60.0),
    RfPreset("Phoenix → Newlands", -29.7014, 31.0110, 95.0, -29.7712, 30.9854, 120.0, 5.8),
    RfPreset("Durban → Edgecombe", -29.8587, 31.0218, 40.0, -29.7131, 31.0450, 105.0, 60.0)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pof1AndFundingScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Omni-Bond", "World ISP", "Bots (42)", "Facility", "RF Link", "ODM", "Funding", "V60 Master")
    var v60SelectedSwarm by remember { mutableStateOf<V60MasterEngine.BotSwarm?>(null) }
    var v60EvalResult by remember { mutableStateOf<V60MasterEngine.SettlementEvaluation?>(null) }

    // Signature Internet Omni-Bond v3.0 state
    var selectedBearers by remember {
        mutableStateOf(Pof1FabricEngine.SIGNATURE_BEARERS.map { it.id }.toSet())
    }
    var bondMode by remember { mutableStateOf(SignatureBondMode.BALANCED) }
    var bondScenario by remember { mutableStateOf(SignatureOutageScenario.CLEAR_SKY) }

    // Worldwide ISP Grid (195 Countries + Antarctica) state
    var ispContinent by remember { mutableStateOf("ALL") }
    var ispSearch by remember { mutableStateOf("") }
    var selectedIspIso by remember { mutableStateOf("ZA") }
    var ispScenarioOverride by remember { mutableStateOf<SignatureOutageScenario?>(null) }
    val filteredCountries = remember(ispContinent, ispSearch) {
        WorldwideIspDirectory.filterNodes(ispContinent, ispSearch)
    }
    val activeNode = remember(selectedIspIso) {
        WorldwideIspDirectory.NODES.firstOrNull { it.iso2 == selectedIspIso }
            ?: WorldwideIspDirectory.NODES.first { it.iso2 == "ZA" }
    }
    val activeHub = remember(activeNode.continentCode) {
        WorldwideIspDirectory.hubFor(activeNode.continentCode)
    }
    val activeBond = remember(activeNode, ispScenarioOverride) {
        WorldwideIspDirectory.computeCountryBond(activeNode, ispScenarioOverride)
    }

    // Global Omni-Industry Revenue Bot Engine v4.0 (42 Roles • 18 Industries • 7 Continents) state
    var botMode by remember { mutableStateOf(GlobalRevenueBotEngine.RealizationMode.BALANCED) }
    var botContinent by remember { mutableStateOf("ALL") }
    var botIndustry by remember { mutableStateOf("ALL") }
    val botMatrix = remember(botMode) { GlobalRevenueBotEngine.continentMatrix(botMode) }
    val botMissions = remember(botMode, botContinent, botIndustry) {
        GlobalRevenueBotEngine.deployCampaign(botContinent, botIndustry, botMode, maxMissions = 21)
    }

    // Facility showcase state (15 conceptual views + auto-tour)
    var selectedCategory by remember { mutableStateOf(FacilityCategory.ALL) }
    var selectedRenderIdx by remember { mutableIntStateOf(0) }
    var autoTourEnabled by remember { mutableStateOf(true) }
    val filteredRenders = remember(selectedCategory) {
        if (selectedCategory == FacilityCategory.ALL) FACILITY_RENDERS
        else FACILITY_RENDERS.filter { it.category == selectedCategory }
    }
    LaunchedEffect(selectedTab, autoTourEnabled, filteredRenders.size) {
        if (selectedTab == 3 && autoTourEnabled && filteredRenders.size > 1) {
            while (true) {
                delay(4500L)
                selectedRenderIdx = (selectedRenderIdx + 1) % filteredRenders.size
            }
        }
    }

    // RF Planner state
    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    var selectedCountry by remember { mutableStateOf("ZA") }
    val preset = RF_PRESETS[selectedPresetIdx]
    val rfResult = remember(preset) {
        Pof1FabricEngine.planRfLink(
            latA = preset.latA,
            lonA = preset.lonA,
            elevAMeters = preset.elevA,
            latB = preset.latB,
            lonB = preset.lonB,
            elevBMeters = preset.elevB,
            frequencyGhz = preset.freqGhz
        )
    }
    val regProfile = remember(selectedCountry) { Pof1FabricEngine.lookupRegulatoryGeofence(selectedCountry) }

    // ODM Pre-Order Escrow state
    var lastEscrow by remember { mutableStateOf<Pof1EscrowPreOrder?>(null) }

    // Funding Command Centre state
    var scenario by remember { mutableStateOf(ForecastScenario.BASE) }
    val model18m = remember(scenario) { FundingCommandCentre.build18MonthModel(scenario) }
    var readinessFeedback by remember { mutableStateOf<String?>(null) }
    var readinessIsError by remember { mutableStateOf(false) }

    val allocMap = remember { mutableStateMapOf<String, FundingExpenseAllocation>() }
    var allocFeedback by remember { mutableStateOf<String?>(null) }
    var allocIsError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Column {
                    Text("Flagship Command Centre", fontWeight = FontWeight.Black, fontSize = 16.sp)
                    Text(
                        text = FundingCommandCentre.TAGLINE,
                        fontSize = 9.sp,
                        color = QuantumGold,
                        letterSpacing = 0.6.sp
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("pof1_funding_back_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = QuantumNavySurface)
        )

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = QuantumNavySurface,
            contentColor = ElectricCyan,
            edgePadding = 8.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1) },
                    modifier = Modifier.testTag("pof1_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        val bond = remember(selectedBearers, bondMode, bondScenario, selectedCountry) {
                            Pof1FabricEngine.computeSignatureOmniBond(selectedBearers, bondMode, bondScenario, selectedCountry)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Switch Signature Internet™", fontWeight = FontWeight.Black, color = QuantumGold, fontSize = 16.sp)
                                Text(
                                    "POF-1 Omni-Bond v3.0 • 7 bearers + all built-in tools • CONCEPTUAL R&D / ESTIMATE",
                                    fontSize = 10.sp,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("Operating Mode", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(SignatureBondMode.entries) { m ->
                                        FilterChip(
                                            selected = bondMode == m,
                                            onClick = { bondMode = m },
                                            label = { Text(m.label, fontSize = 10.sp) },
                                            modifier = Modifier.testTag("bond_mode_${m.name.lowercase()}")
                                        )
                                    }
                                }
                                Text("Outage / Weather Simulation", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(SignatureOutageScenario.entries) { sc ->
                                        FilterChip(
                                            selected = bondScenario == sc,
                                            onClick = { bondScenario = sc },
                                            label = { Text(sc.label, fontSize = 10.sp) },
                                            modifier = Modifier.testTag("bond_scen_${sc.name.lowercase()}")
                                        )
                                    }
                                }
                                Text("Active Connection Bearers (Tap to Toggle)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(Pof1FabricEngine.SIGNATURE_BEARERS) { b ->
                                        val isOn = b.id in selectedBearers
                                        FilterChip(
                                            selected = isOn,
                                            onClick = {
                                                selectedBearers = if (isOn && selectedBearers.size > 1) {
                                                    selectedBearers - b.id
                                                } else {
                                                    selectedBearers + b.id
                                                }
                                            },
                                            label = { Text(b.name.take(18), fontSize = 10.sp) },
                                            modifier = Modifier.testTag("bond_bearer_${b.id.lowercase()}")
                                        )
                                    }
                                }
                                if (bond != null) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        MetricBlock("Bonded EST", "${bond.effectiveBondedMbps} Mbps", QuantumGold)
                                        MetricBlock("Availability", "${bond.parallelAvailabilityPct}%", PhotonicsGreen)
                                        MetricBlock("Min RTT", bond.fastestHealthyRttMs?.let { "${it} ms" } ?: "—", ElectricCyan)
                                    }
                                    BondSteeringBarCanvas(
                                        bearers = bond.bearers,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(22.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    bond.bearers.forEach { st ->
                                        val badgeColor = when (st.status) {
                                            "ACTIVE" -> PhotonicsGreen
                                            "DEGRADED" -> QuantumGold
                                            "OFFLINE" -> AlertRed
                                            else -> ElectricCyan
                                        }
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(st.name, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                            Text(
                                                "${st.status} • ${if (st.isControlPlane) "SIG" else "${st.effectiveMbps}M (${st.steeringWeightPct}%)"}",
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = badgeColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Text(
                                        "SHA-256 Digest: ${bond.profileDigestSha256} • ${bond.regulator} • typeApprovalRequired=true",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = ElectricCyan
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("All 6 Built-In Tools Inside Signature Internet™", fontWeight = FontWeight.Black, color = ElectricCyan, fontSize = 13.sp)
                                Pof1FabricEngine.SIGNATURE_BUILT_IN_TOOLS.forEach { tool ->
                                    Text("• $tool", fontSize = 11.sp)
                                }
                                Text(
                                    "Conceptual ESTIMATE only; real throughput depends on physics, peering & local spectrum approvals. Baseline: ACTUAL R0.00.",
                                    fontSize = 10.sp,
                                    color = QuantumGold,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Worldwide ISP Grid • ${WorldwideIspDirectory.sovereignCount} Countries + Antarctica",
                                    fontWeight = FontWeight.Black,
                                    color = ElectricCyan,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "${WorldwideIspDirectory.continentCount} Continents • BLUEPRINT_PENDING_LOCAL_APPROVAL • ACTUAL R0.00",
                                    fontSize = 10.sp,
                                    color = QuantumGold,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item {
                                        FilterChip(
                                            selected = ispContinent == "ALL",
                                            onClick = { ispContinent = "ALL" },
                                            label = { Text("All (${WorldwideIspDirectory.NODES.size})", fontSize = 10.sp) },
                                            modifier = Modifier.testTag("isp_cont_all")
                                        )
                                    }
                                    items(WorldwideIspDirectory.CONTINENTS) { hub ->
                                        val total = hub.sovereignCountries + hub.specialZones
                                        FilterChip(
                                            selected = ispContinent == hub.code,
                                            onClick = { ispContinent = hub.code },
                                            label = { Text("${hub.name} ($total)", fontSize = 10.sp) },
                                            modifier = Modifier.testTag("isp_cont_${hub.code.lowercase()}")
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = ispSearch,
                                    onValueChange = { ispSearch = it },
                                    label = { Text("Search country, ISO, regulator, or currency", fontSize = 11.sp) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("isp_search_input")
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "${activeNode.name} (${activeNode.iso2}) — ${activeHub.name}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = QuantumGold
                                )
                                Text(
                                    text = "Regulator: ${activeNode.regulator} • ${activeNode.currency} • ${activeNode.wave}",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "IXP: ${activeHub.anchorIxp}\nBackbone: ${activeHub.subseaCorridors}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item {
                                        FilterChip(
                                            selected = ispScenarioOverride == null,
                                            onClick = { ispScenarioOverride = null },
                                            label = { Text("Regional Default", fontSize = 10.sp) }
                                        )
                                    }
                                    items(SignatureOutageScenario.entries) { sc ->
                                        FilterChip(
                                            selected = ispScenarioOverride == sc,
                                            onClick = { ispScenarioOverride = sc },
                                            label = { Text(sc.label, fontSize = 10.sp) }
                                        )
                                    }
                                }
                                if (activeBond != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        MetricBlock("Bonded EST", "${activeBond.effectiveBondedMbps} Mbps", ElectricCyan)
                                        MetricBlock("Availability", "${activeBond.parallelAvailabilityPct}%", QuantumGold)
                                        MetricBlock("Min RTT", activeBond.fastestHealthyRttMs?.let { "$it ms" } ?: "USSD", PhotonicsGreen)
                                    }
                                    BondSteeringBarCanvas(
                                        bearers = activeBond.bearers,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(14.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                    )
                                    Text(
                                        text = "${activeNode.statusLabel} • typeApprovalRequired=true • preLicensedClaim=false • ${activeBond.profileDigestSha256.take(16)}",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = ElectricCyan
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Showing ${filteredCountries.size} regional ISP nodes (tap to inspect)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    items(filteredCountries.take(40), key = { it.iso2 }) { node ->
                        val isSelected = node.iso2 == activeNode.iso2
                        Card(
                            onClick = { selectedIspIso = node.iso2 },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF17284E) else QuantumNavySurface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) QuantumGold else Color(0xFF23375E)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("isp_node_${node.iso2.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${node.name} (${node.iso2})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        "${node.regulator} • ${node.currency} • ${node.recommendedBearers.size} bearers",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (node.sovereign) node.wave.replace("WAVE_", "W").replace("_", " ") else "TREATY",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = QuantumGold
                                )
                            }
                        }
                    }
                    if (filteredCountries.size > 40) {
                        item {
                            Text(
                                text = "Showing first 40 of ${filteredCountries.size} matching nodes — narrow by continent or search above.",
                                fontSize = 10.sp,
                                color = ElectricCyan
                            )
                        }
                    }
                }

                2 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.7f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Global Revenue Bot Engine v4.0",
                                    fontWeight = FontWeight.Black,
                                    color = QuantumGold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "${GlobalRevenueBotEngine.TOTAL_BOT_ROLES} Roles • ${GlobalRevenueBotEngine.INDUSTRIES.size} Industries • 196 Nodes • PENDING_CONSENT • ACTUAL R0.00",
                                    fontSize = 10.sp,
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(GlobalRevenueBotEngine.RealizationMode.entries) { m ->
                                        FilterChip(
                                            selected = botMode == m,
                                            onClick = { botMode = m },
                                            label = { Text(m.label, fontSize = 10.sp) },
                                            modifier = Modifier.testTag("bot_mode_${m.name.lowercase()}")
                                        )
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item {
                                        FilterChip(
                                            selected = botContinent == "ALL",
                                            onClick = { botContinent = "ALL" },
                                            label = { Text("All 7", fontSize = 10.sp) }
                                        )
                                    }
                                    items(WorldwideIspDirectory.CONTINENTS) { hub ->
                                        FilterChip(
                                            selected = botContinent == hub.code,
                                            onClick = { botContinent = hub.code },
                                            label = { Text(hub.name, fontSize = 10.sp) }
                                        )
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item {
                                        FilterChip(
                                            selected = botIndustry == "ALL",
                                            onClick = { botIndustry = "ALL" },
                                            label = { Text("All 18 Ind", fontSize = 10.sp) }
                                        )
                                    }
                                    items(GlobalRevenueBotEngine.INDUSTRIES) { ind ->
                                        FilterChip(
                                            selected = botIndustry == ind.code,
                                            onClick = { botIndustry = ind.code },
                                            label = { Text(ind.code.replace("_", " ").take(14), fontSize = 9.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        val totalDemand = botMatrix.sumOf { it.demandAdjustedEstZar }
                        val maxCont = max(1L, botMatrix.maxOf { it.demandAdjustedEstZar })
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "7-Continent Funnel ESTIMATE: R${String.format(Locale.US, "%,d", totalDemand)}/mo",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = PhotonicsGreen
                                )
                                botMatrix.forEach { c ->
                                    val ratio = c.demandAdjustedEstZar.toFloat() / maxCont.toFloat()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(c.code, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFF0E1B36))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(ratio.coerceIn(0.03f, 1f))
                                                    .background(Brush.horizontalGradient(listOf(ElectricCyan, QuantumGold)))
                                            )
                                        }
                                        Text(
                                            "R${String.format(Locale.US, "%,d", c.demandAdjustedEstZar)}",
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = QuantumGold
                                        )
                                    }
                                }
                                Text(
                                    text = "Lawful corporate portals only • Zero scraping • AUTONOMOUS_PAYMENTS=BLOCKED",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    items(botMissions, key = { it.missionId }) { m ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, Color(0xFF23375E)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bot_mission_${m.iso2.lowercase()}_${m.industryCode.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${m.countryName} (${m.iso2}) • Score ${m.precisionScore}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ElectricCyan)
                                    Text(m.assignedBot, fontWeight = FontWeight.Black, fontSize = 10.sp, color = QuantumGold)
                                }
                                Text("${m.industryName} • ${m.regulator}", fontSize = 11.sp)
                                Text(
                                    "Pipeline EST R${String.format(Locale.US, "%,d", m.grossPipelineEstZar)} • Funnel EST R${String.format(Locale.US, "%,d", m.demandAdjustedEstZar)} • Margin ${m.grossMarginPct}% • Net EST R${String.format(Locale.US, "%,d", m.netContributionEstZar)}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = PhotonicsGreen
                                )
                                Text(
                                    "Channel: ${m.lawfulChannelMethod} • ${m.consentStatus} • HTTP 402",
                                    fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        val safeIdx = selectedRenderIdx.coerceIn(0, filteredRenders.lastIndex)
                        val active = filteredRenders[safeIdx]

                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.65f)),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column {
                                AnimatedContent(
                                    targetState = active,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "facility_render_transition"
                                ) { render ->
                                    val previewPainter = if (LocalInspectionMode.current) {
                                        painterResource(render.drawableRes)
                                    } else null
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                                    ) {
                                        AsyncImage(
                                            model = render.drawableRes,
                                            contentDescription = render.title,
                                            placeholder = previewPainter,
                                            error = previewPainter,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color.Transparent, Color(0xCC030816))
                                                    )
                                                )
                                        )
                                        Surface(
                                            color = Color(0xCC030816),
                                            border = BorderStroke(1.dp, QuantumGold),
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = "${safeIdx + 1}/${filteredRenders.size} • ${render.code} • CONCEPTUAL RENDER",
                                                color = QuantumGold,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(12.dp)
                                        ) {
                                            Text(render.title, color = Color.White, fontWeight = FontWeight.Black, fontSize = 17.sp)
                                            Text(render.subtitle, color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(active.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedIconButton(
                                            onClick = {
                                                selectedRenderIdx = (safeIdx - 1 + filteredRenders.size) % filteredRenders.size
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("facility_prev_btn")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous render", tint = ElectricCyan)
                                        }
                                        OutlinedButton(
                                            onClick = { autoTourEnabled = !autoTourEnabled },
                                            border = BorderStroke(1.dp, if (autoTourEnabled) QuantumGold else ElectricCyan),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("facility_autotour_btn")
                                        ) {
                                            Icon(
                                                imageVector = if (autoTourEnabled) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = if (autoTourEnabled) QuantumGold else ElectricCyan,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (autoTourEnabled) "Auto-Tour On" else "Auto-Tour Off",
                                                color = if (autoTourEnabled) QuantumGold else ElectricCyan,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        OutlinedIconButton(
                                            onClick = {
                                                selectedRenderIdx = (safeIdx + 1) % filteredRenders.size
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("facility_next_btn")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next render", tint = ElectricCyan)
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(FacilityCategory.entries) { cat ->
                                            val count = if (cat == FacilityCategory.ALL) FACILITY_RENDERS.size
                                                else FACILITY_RENDERS.count { it.category == cat }
                                            FilterChip(
                                                selected = selectedCategory == cat,
                                                onClick = {
                                                    selectedCategory = cat
                                                    selectedRenderIdx = 0
                                                },
                                                label = { Text("${cat.label} ($count)", fontSize = 10.sp) },
                                                modifier = Modifier.testTag("facility_cat_${cat.name.lowercase()}")
                                            )
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        itemsIndexed(filteredRenders) { idx, item ->
                                            FilterChip(
                                                selected = safeIdx == idx,
                                                onClick = { selectedRenderIdx = idx },
                                                label = { Text(item.code, fontSize = 10.sp) },
                                                modifier = Modifier.testTag("facility_view_${item.id}")
                                            )
                                        }
                                    }
                                    Text(
                                        text = "15 Phase 2+ conceptual architectural renders; baseline funding received is R0.00 (TARGET_NOT_SECURED).",
                                        fontSize = 10.sp,
                                        color = QuantumGold
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("5-Zone Campus Spatial Layout", fontWeight = FontWeight.Black, color = ElectricCyan, fontSize = 13.sp)
                                Text("• Zone A — Arrival Atrium & Partner Lounge", fontSize = 11.sp)
                                Text("• Zone B — Central NOC Amphitheatre & Telemetry Wall", fontSize = 11.sp)
                                Text("• Zone C — Executive Funding & Strategy Boardroom", fontSize = 11.sp)
                                Text("• Zone D — POF-1 RF & Hardware Engineering Lab", fontSize = 11.sp)
                                Text("• Zone E — Access-Controlled Core Server Corridor", fontSize = 11.sp)
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Router, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("GPS RF Link Planner (ESTIMATE)", fontWeight = FontWeight.Black, color = ElectricCyan, fontSize = 14.sp)
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    itemsIndexed(RF_PRESETS) { idx, p ->
                                        FilterChip(
                                            selected = selectedPresetIdx == idx,
                                            onClick = { selectedPresetIdx = idx },
                                            label = { Text(p.label, fontSize = 10.sp) },
                                            modifier = Modifier.testTag("rf_preset_$idx")
                                        )
                                    }
                                }
                                RfFresnelCanvas(
                                    elevA = preset.elevA,
                                    elevB = preset.elevB,
                                    fresnelF1 = rfResult.fresnelF1MidpointMeters,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    MetricBlock("Distance", "${rfResult.distanceKm} km", ElectricCyan)
                                    MetricBlock("Azimuth A→B", "${rfResult.azimuthAToBDeg}°", QuantumGold)
                                    MetricBlock("F1 Fresnel", "${rfResult.fresnelF1MidpointMeters} m", ElectricCyan)
                                    MetricBlock("FSPL", "${rfResult.fsplDb} dB", QuantumGold)
                                }
                                Text(
                                    text = "Geometric ESTIMATE only (${preset.freqGhz} GHz, elev ${rfResult.elevationAToBDeg}°). Physical LOS survey & local type approval required.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("195-Country Regulatory Geofencer", fontWeight = FontWeight.Black, color = PhotonicsGreen, fontSize = 14.sp)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(listOf("ZA", "US", "GB", "EU", "AU", "CA")) { code ->
                                        FilterChip(
                                            selected = selectedCountry == code,
                                            onClick = { selectedCountry = code },
                                            label = { Text(code, fontSize = 10.sp) }
                                        )
                                    }
                                }
                                Text("${regProfile.regulator} — ${regProfile.regionLabel}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    text = "typeApprovalRequired = true • preLicensedClaim = false • EIRP ref: ${regProfile.maxEirpDbm60Ghz ?: "Unverified"} dBm",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = ElectricCyan
                                )
                            }
                        }
                    }
                }

                5 -> {
                    item {
                        Text(
                            text = "Client-Funded ODM Pre-Orders • HTTP 402 ESCROW_HOLD • ACTUAL R0.00 settled baseline",
                            fontSize = 11.sp,
                            color = QuantumGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(Pof1FabricEngine.ODM_CATALOG) { sku ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("${sku.name} (${sku.sku})", fontWeight = FontWeight.Black, fontSize = 14.sp)
                                Text(
                                    text = "R${String.format(Locale.US, "%,d", sku.priceZar)} • ${sku.stockStatus} • ${sku.metricType}",
                                    color = QuantumGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Button(
                                    onClick = {
                                        lastEscrow = Pof1FabricEngine.createOdmPreOrderEscrow(sku.sku, 1, selectedCountry)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("escrow_btn_${sku.sku}")
                                ) {
                                    Text("Stage HTTP 402 Escrow Hold", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    lastEscrow?.let { ticket ->
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                                border = BorderStroke(1.dp, ElectricCyan)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("HTTP ${ticket.httpStatus} ${ticket.gateState} (PREVIEW)", color = ElectricCyan, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                    Text("SKU: ${ticket.sku} • Total: R${String.format(Locale.US, "%,d", ticket.totalZar)} • Regulator: ${ticket.regulator}", fontSize = 12.sp)
                                    Text("SHA-256 Audit: ${ticket.auditHashSha256}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = PhotonicsGreen)
                                }
                            }
                        }
                    }
                }

                6 -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.65f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("R2,500,000 TARGET_NOT_SECURED", fontWeight = FontWeight.Black, color = QuantumGold, fontSize = 14.sp)
                                }
                                Text("Verified Received Funding: R0.00 (ACTUAL)", color = PhotonicsGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text("Tranches: R2,000,000 SEDFA blended • R300,000 private • R200,000 equipment sponsorship", fontSize = 11.sp)
                            }
                        }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Integrity Gate Tests (Checkbox != Proof)", fontWeight = FontWeight.Black, fontSize = 13.sp, color = ElectricCyan)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val item = FundingCommandCentre.DEFAULT_READINESS_ITEMS.first()
                                            val res = FundingCommandCentre.validateReadinessTransition(item, FundingReadinessState.VERIFIED, null)
                                            readinessIsError = !res.valid
                                            readinessFeedback = if (res.valid) "Verified" else "HTTP ${res.statusCode}: ${res.error}"
                                        },
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    ) {
                                        Text("Test No-Ref", fontSize = 11.sp)
                                    }
                                    Button(
                                        onClick = {
                                            val res = FundingCommandCentre.allocateExpenseLine(
                                                allocMap,
                                                "EXP-PILOT-001",
                                                "Phoenix 4068 Pilot CPE",
                                                FundingTrancheCode.EQUIPMENT_SPONSORSHIP,
                                                125_000L
                                            )
                                            if (res.valid && res.value != null) {
                                                allocMap[res.value.expenseLineId] = res.value
                                                allocIsError = false
                                                allocFeedback = "HTTP 201: Allocated EXP-PILOT-001 (R125,000)."
                                            } else {
                                                allocIsError = true
                                                allocFeedback = "HTTP ${res.statusCode}: ${res.error}"
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                    ) {
                                        Text("Allocate / Dup", fontSize = 11.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                                readinessFeedback?.let { FeedbackRow(it, readinessIsError) }
                                allocFeedback?.let { FeedbackRow(it, allocIsError) }
                            }
                        }
                    }
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                            border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("18-Month Model (PROJECTION from R0.00)", fontWeight = FontWeight.Black, color = PhotonicsGreen, fontSize = 13.sp)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(ForecastScenario.entries) { sc ->
                                        FilterChip(
                                            selected = scenario == sc,
                                            onClick = { scenario = sc },
                                            label = { Text(sc.name, fontSize = 10.sp) }
                                        )
                                    }
                                }
                                ProjectionBarsCanvas(
                                    model = model18m,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                )
                                val m18 = model18m.months.last()
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    MetricBlock("M18 Customers", "${m18.activeCustomers}", ElectricCyan)
                                    MetricBlock("M18 Rev (PROJ)", "R${String.format(Locale.US, "%,.0f", m18.projectedRevenueZar)}", QuantumGold)
                                    MetricBlock("Cum. Cash", "R${String.format(Locale.US, "%,.0f", m18.cumulativeCashZar)}", PhotonicsGreen)
                                }
                            }
                        }
                    }
                }

                else -> {
                    v60MasterItems(
                        selectedSwarm = v60SelectedSwarm,
                        onSelectSwarm = { v60SelectedSwarm = it },
                        evalResult = v60EvalResult,
                        onEvaluate = { v60EvalResult = it }
                    )
                }
            }

            item {
                Text(
                    text = Pof1FabricEngine.COPYRIGHT,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ProjectionBarsCanvas(model: Funding18MonthModel, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .background(Color(0xFF050A18), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        val burn = model.startingMonthlyBurnZar
        val maxVal = max(1000.0, max(burn, model.months.maxOf { it.projectedRevenueZar }))
        val slotW = size.width / model.months.size
        val barW = slotW * 0.65f
        model.months.forEachIndexed { idx, m ->
            val bh = max(4f, ((m.projectedRevenueZar / maxVal) * size.height).toFloat())
            drawRoundRect(
                color = if (m.projectedRevenueZar >= burn) PhotonicsGreen else ElectricCyan,
                topLeft = Offset(idx * slotW + (slotW - barW) / 2f, size.height - bh),
                size = Size(barW, bh),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        val burnY = size.height - ((burn / maxVal) * size.height).toFloat()
        drawLine(
            color = QuantumGold,
            start = Offset(0f, burnY),
            end = Offset(size.width, burnY),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
        )
    }
}

@Composable
private fun RfFresnelCanvas(
    elevA: Double,
    elevB: Double,
    fresnelF1: Double,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .background(Color(0xFF050A18), RoundedCornerShape(10.dp))
            .padding(8.dp)
    ) {
        val w = size.width
        val h = size.height
        val maxElev = max(max(elevA, elevB), 100.0) + fresnelF1 * 2.0 + 20.0
        val yA = (h * 0.85f) - ((elevA / maxElev) * h * 0.65f).toFloat()
        val yB = (h * 0.85f) - ((elevB / maxElev) * h * 0.65f).toFloat()
        val midY = (yA + yB) / 2f
        val f1Px = min(h * 0.25f, max(12f, (fresnelF1 * 4.5).toFloat()))
        val xA = w * 0.08f
        val xB = w * 0.92f

        val ground = Path().apply {
            moveTo(0f, h * 0.90f)
            quadraticTo(w / 2f, h * 0.82f, w, h * 0.90f)
        }
        drawPath(ground, color = Color(0xFF334155), style = Stroke(width = 3f))

        val fresnel = Path().apply {
            moveTo(xA, yA)
            quadraticTo(w / 2f, midY - f1Px, xB, yB)
            quadraticTo(w / 2f, midY + f1Px, xA, yA)
        }
        drawPath(fresnel, color = ElectricCyan.copy(alpha = 0.16f))
        drawPath(
            fresnel,
            color = ElectricCyan,
            style = Stroke(width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
        )

        drawLine(QuantumGold, Offset(xA, yA), Offset(xB, yB), strokeWidth = 4f)
        drawLine(Color(0xFF94A3B8), Offset(xA, h * 0.90f), Offset(xA, yA), strokeWidth = 5f)
        drawLine(Color(0xFF94A3B8), Offset(xB, h * 0.90f), Offset(xB, yB), strokeWidth = 5f)
        drawCircle(QuantumGold, radius = 8f, center = Offset(xA, yA))
        drawCircle(QuantumGold, radius = 8f, center = Offset(xB, yB))
    }
}

@Composable
private fun MetricBlock(label: String, value: String, color: Color) {
    Column {
        Text(label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Black, color = color)
    }
}

@Composable
private fun BondSteeringBarCanvas(bearers: List<SignatureBearerState>, modifier: Modifier = Modifier) {
    val palette = listOf(ElectricCyan, QuantumGold, PhotonicsGreen, Color(0xFF60A5FA), Color(0xFFA78BFA), Color(0xFFF472B6))
    Canvas(modifier = modifier.background(Color(0xFF050A18))) {
        val active = bearers.filter { !it.isControlPlane && it.steeringWeightPct > 0 }
        var x = 0f
        active.forEachIndexed { idx, b ->
            val w = (b.steeringWeightPct / 100f) * size.width
            drawRect(
                color = palette[idx % palette.size],
                topLeft = Offset(x, 0f),
                size = Size(w, size.height)
            )
            x += w
        }
    }
}

@Composable
private fun FeedbackRow(text: String, isError: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(
            imageVector = if (isError) Icons.Default.Warning else Icons.Default.CheckCircle,
            contentDescription = null,
            tint = if (isError) AlertRed else PhotonicsGreen,
            modifier = Modifier.size(16.dp)
        )
        Text(text = text, fontSize = 11.sp, color = if (isError) AlertRed else PhotonicsGreen)
    }
}
