package com.example.switchuniversal.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-bleed atmospheric backdrop combining deep navy radial glows, subtle network
 * orbital geometry, and optional faded hero artwork so every screen has depth and
 * maximizes the Switch Universal visual identity without distracting from content.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun QuantumOpticBackdrop(
    modifier: Modifier = Modifier,
    artworkRes: Int? = R.drawable.film_earth_network_1797786612694,
    artworkAlpha: Float = 0.14f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF030816),
                        QuantumNavyDark,
                        Color(0xFF071127),
                        Color(0xFF02060F)
                    )
                )
            )
    ) {
        if (artworkRes != null && artworkAlpha > 0f) {
            Image(
                painter = painterResource(id = artworkRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = artworkAlpha,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Procedural quantum-optic grid, concentric orbital rings, and glowing fibre nodes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas
            val maxDim = size.maxDimension
            val minDim = size.minDimension

            // Radial ambient glows (Cyan upper-right, Gold lower-left)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricCyan.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * 0.85f, h * 0.12f),
                    radius = (maxDim * 0.48f).coerceAtLeast(1f)
                ),
                radius = (maxDim * 0.48f).coerceAtLeast(1f),
                center = Offset(w * 0.85f, h * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(QuantumGold.copy(alpha = 0.10f), Color.Transparent),
                    center = Offset(w * 0.15f, h * 0.78f),
                    radius = (maxDim * 0.42f).coerceAtLeast(1f)
                ),
                radius = (maxDim * 0.42f).coerceAtLeast(1f),
                center = Offset(w * 0.15f, h * 0.78f)
            )

            // Subtle architectural blueprint grid
            val step = 48.dp.toPx().coerceAtLeast(12f)
            val gridColor = ElectricCyan.copy(alpha = 0.045f)
            var x = 0f
            while (x < w) {
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                y += step
            }

            // Faint concentric orbital arcs centered near the upper-middle viewport
            val orbitCenter = Offset(w * 0.5f, h * 0.24f)
            val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            listOf(0.32f, 0.50f, 0.68f).forEachIndexed { idx, frac ->
                val r = minDim * frac
                drawCircle(
                    color = if (idx == 1) QuantumGold.copy(alpha = 0.08f) else ElectricCyan.copy(alpha = 0.07f),
                    radius = r,
                    center = orbitCenter,
                    style = Stroke(width = 1.2f, pathEffect = if (idx == 2) dash else null)
                )
            }

            // Constellation nodes around outer orbital ring
            val outerR = minDim * 0.50f
            for (i in 0 until 8) {
                val angle = (i * 45.0) * PI / 180.0
                val nx = orbitCenter.x + (outerR * cos(angle)).toFloat()
                val ny = orbitCenter.y + (outerR * sin(angle)).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) ElectricCyan.copy(alpha = 0.22f) else QuantumGold.copy(alpha = 0.20f),
                    radius = 3.dp.toPx(),
                    center = Offset(nx, ny)
                )
            }
        }

        // Subtle vertical vignette to preserve text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x6602060F),
                            Color(0x22040914),
                            Color(0x8802060F)
                        )
                    )
                )
        )

        content()
    }
}

/**
 * Full, uncropped display of the Switch Universal orbital logo artwork
 * (R.drawable.switch_universal_logo) framed with a soft cyan/gold halo glow so
 * every orbital ring, satellite dish, and emblem detail stays crisp and visible.
 */
@Composable
fun SwitchBrandLogoBadge(
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
    showGlowHalo: Boolean = true
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .then(
                if (showGlowHalo) {
                    Modifier
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF07122B),
                                    Color(0xFF030A18)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(ElectricCyan, QuantumGold, ElectricCyan)
                            ),
                            shape = CircleShape
                        )
                } else {
                    Modifier.background(Color(0xFF050E22))
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.switch_universal_logo),
            contentDescription = "Switch Universal Group Official Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding((size.value * 0.04f).dp)
        )
    }
}

private data class ArchNode(
    val code: String,
    val title: String,
    val role: String,
    val icon: ImageVector,
    val accent: Color,
    val isAether: Boolean = false,
    val isIlluminated: Boolean = false
)

/**
 * Full-width visual blueprint of the entire Switch Universal Group architecture:
 * Layer 1 (NOC, Edge & Five Official O's) -> Layer 2 (Switch Universal CORE & Full Logo)
 * -> Layer 3 (All 9 connected entities including AETHER-NeT SUPER v8 & Illuminated-Connect v6).
 */
@Composable
fun GroupArchitectureBlueprintCard(
    onOpenGroupHub: (() -> Unit)? = null,
    onOpenAetherNet: (() -> Unit)? = null,
    onOpenIlluminated: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val entities = remember {
        listOf(
            ArchNode("CORE", "Switch Universal CORE", "Identity • BGP • Compare", Icons.Default.Dns, ElectricCyan),
            ArchNode("BPO", "Switch Care BPO", "24/7 AI-Assisted Support", Icons.Default.HeadsetMic, ElectricCyan),
            ArchNode("AI", "SwitchGPT", "Live Gemini AI Gateway", Icons.Default.Psychology, PhotonicsGreen),
            ArchNode("MKT", "SwitchList Universal", "Non-Custodial Marketplace", Icons.Default.Storefront, ElectricCyan),
            ArchNode("FIN", "SwitchWealth", "Authorised Fin Referrals", Icons.Default.AccountBalance, ElectricCyan),
            ArchNode("TRV", "SwitchVoyage & Insure", "Travel & Broker Referrals", Icons.Default.FlightTakeoff, ElectricCyan),
            ArchNode("R&D", "Switch Research", "LiFi Mesh • IP • Analytics", Icons.Default.Science, QuantumGold),
            ArchNode("VNO", "AETHER-NeT SUPER", "Global VNO • P&L • v8", Icons.Default.Public, QuantumGold, isAether = true),
            ArchNode("IC", "Illuminated-Connect", "Core Sovereign AI-BPO • 17 SKUs • 60 Bots • 10-Region Compliance (v6.0)", Icons.Default.LightMode, ElectricCyan, isIlluminated = true)
        )
    }

    val fiveOs = remember {
        listOf(
            "1. Technology",
            "2. Customer Experience",
            "3. Partnership Network",
            "4. Revenue",
            "5. Independence"
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("group_architecture_blueprint_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.88f)),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(ElectricCyan.copy(alpha = 0.65f), QuantumGold.copy(alpha = 0.55f), ElectricCyan.copy(alpha = 0.45f))
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Blueprint Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountTree,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "ECOSYSTEM ARCHITECTURE",
                            color = NeutralTextWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.7.sp
                        )
                        Text(
                            text = "Full-Stack Shared Core • 9 Connected Entities",
                            color = ElectricCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = QuantumGold.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "BLUEPRINT",
                        color = QuantumGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // Centerpiece Full Logo + Core Foundation Layer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF040B1B), Color(0xFF0A1936), Color(0xFF040B1B))
                        )
                    )
                    .border(1.dp, ElectricCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SwitchBrandLogoBadge(size = 104.dp, showGlowHalo = true)
                    Text(
                        text = "SWITCH UNIVERSAL CORE",
                        color = NeutralTextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "af-south-1 Central NOC • AS329000 BGP • Zero-Trust Isolation • HTTP 402 Guard",
                        color = NeutralTextMuted,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusMicroPill("Durban HQ", PhotonicsGreen)
                        StatusMicroPill("Gemini AI", ElectricCyan)
                        StatusMicroPill("195 Countries", QuantumGold)
                    }
                }
            }

            // Visual Bus Connector Lines
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
            ) {
                val midX = size.width / 2f
                val leftX = size.width * 0.25f
                val rightX = size.width * 0.75f
                drawLine(ElectricCyan.copy(alpha = 0.7f), Offset(midX, 0f), Offset(midX, size.height * 0.5f), strokeWidth = 2.dp.toPx())
                drawLine(ElectricCyan.copy(alpha = 0.5f), Offset(leftX, size.height * 0.5f), Offset(rightX, size.height * 0.5f), strokeWidth = 1.5.dp.toPx())
                drawLine(ElectricCyan.copy(alpha = 0.7f), Offset(leftX, size.height * 0.5f), Offset(leftX, size.height), strokeWidth = 1.5.dp.toPx())
                drawLine(QuantumGold.copy(alpha = 0.8f), Offset(rightX, size.height * 0.5f), Offset(rightX, size.height), strokeWidth = 1.5.dp.toPx())
            }

            // 2-Column 8-Entity + Full-Width Illuminated-Connect Core Matrix
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                entities.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { node ->
                            val isHighlighted = node.isAether || node.isIlluminated
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        when {
                                            node.isIlluminated && onOpenIlluminated != null -> Modifier.clickable { onOpenIlluminated() }
                                            node.isAether && onOpenAetherNet != null -> Modifier.clickable { onOpenAetherNet() }
                                            onOpenGroupHub != null -> Modifier.clickable { onOpenGroupHub() }
                                            else -> Modifier
                                        }
                                    ),
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    node.isIlluminated -> ElectricCyan.copy(alpha = 0.12f)
                                    node.isAether -> QuantumGold.copy(alpha = 0.12f)
                                    else -> QuantumNavyDark.copy(alpha = 0.85f)
                                },
                                border = BorderStroke(
                                    width = if (isHighlighted) 1.2.dp else 1.dp,
                                    color = node.accent.copy(alpha = if (isHighlighted) 0.7f else 0.35f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(node.accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = node.icon,
                                            contentDescription = null,
                                            tint = node.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = node.title,
                                            color = when {
                                                node.isIlluminated -> ElectricCyan
                                                node.isAether -> QuantumGold
                                                else -> NeutralTextWhite
                                            },
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = node.role,
                                            color = NeutralTextMuted,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Layer 3: Five Official O's Foundation Ribbon
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = QuantumNavyDark.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "FIVE OFFICIAL O'S • OWNED FOUNDATION",
                        color = QuantumGold,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.7.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        fiveOs.take(3).forEach { pillar ->
                            Text(
                                text = pillar,
                                color = NeutralTextWhite.copy(alpha = 0.9f),
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(QuantumGold.copy(alpha = 0.1f))
                                    .padding(horizontal = 5.dp, vertical = 3.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        fiveOs.drop(3).forEach { pillar ->
                            Text(
                                text = pillar,
                                color = NeutralTextWhite.copy(alpha = 0.9f),
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(QuantumGold.copy(alpha = 0.1f))
                                    .padding(horizontal = 5.dp, vertical = 3.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (onOpenGroupHub != null || onOpenAetherNet != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenGroupHub != null) {
                        OutlinedButton(
                            onClick = onOpenGroupHub,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("arch_open_group_hub_btn")
                        ) {
                            Icon(Icons.Default.Hub, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Group Hub", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (onOpenAetherNet != null) {
                        Button(
                            onClick = onOpenAetherNet,
                            colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("arch_open_aether_btn")
                        ) {
                            Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AETHER-NeT", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusMicroPill(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(0.8.dp, color.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(5.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
