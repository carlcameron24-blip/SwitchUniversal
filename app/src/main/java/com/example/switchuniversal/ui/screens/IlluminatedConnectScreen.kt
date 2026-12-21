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
import com.example.switchuniversal.data.repository.IlluminatedConnectRepository
import com.example.switchuniversal.data.repository.IlluminatedPricingTier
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

    val tabs = listOf("Pricing", "12 Engines", "60 AI Squads", "Tokenomics", "Modules & Export")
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
                            text = "Blueprint v5/v6 • 60 AI Specialists • 12 OS Engines",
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
        }
    }
}

@Composable
private fun IlluminatedPricingTab() {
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
                    Text("CONTEXT & FOUNDER CAPEX RULE", color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                    Text(IlluminatedConnectRepository.CONTEXT_ANCHOR, color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(IlluminatedConnectRepository.FOUNDER_CAPEX_RULE, color = NeutralTextMuted, fontSize = 11.sp, lineHeight = 16.sp)
                    HorizontalDivider(color = QuantumNavyBorder, modifier = Modifier.padding(vertical = 4.dp))
                    Text("WORKFORCE PERK (PLANNED POLICY)", color = PhotonicsGreen, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    Text(IlluminatedConnectRepository.WORKFORCE_PERK, color = NeutralTextWhite.copy(alpha = 0.9f), fontSize = 11.sp, lineHeight = 15.sp)
                }
            }
        }

        item { SectionHeading("BPO Pods (AI-First + Human Escalation)", ElectricCyan) }
        items(IlluminatedConnectRepository.bpoPods, key = { it.id }) { PricingRowCard(it, ElectricCyan) }

        item { SectionHeading("Solar Li-Fi Internet & Mobile (9 Tiers)", PhotonicsGreen) }
        items(IlluminatedConnectRepository.solarLiFiTiers, key = { it.id }) { PricingRowCard(it, PhotonicsGreen) }

        item { SectionHeading("Illuminated-OS Software Bundles", QuantumGold) }
        items(IlluminatedConnectRepository.osBundles, key = { it.id }) { PricingRowCard(it, QuantumGold) }

        item { GovernanceFooterNotice() }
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
private fun PricingRowCard(tier: IlluminatedPricingTier, accent: Color) {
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tier.highlight, color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                Text(tier.usdHint, color = NeutralTextSubtle, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            }
            Text(tier.details, color = NeutralTextMuted, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
