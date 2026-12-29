package com.example.switchuniversal.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.model.ChannelItem
import com.example.switchuniversal.data.model.CurrencyRate
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*

@Composable
fun EntertainmentScreen(
    selectedChannel: ChannelItem,
    isTvPlaying: Boolean,
    selectedCurrency: CurrencyRate,
    creatorStageName: String,
    creatorKycDone: Boolean,
    creatorRightsAccepted: Boolean,
    creatorStreamsCount: Float,
    creatorSubmittedMessage: String?,
    onSelectChannel: (ChannelItem) -> Unit,
    onToggleTvPlayback: () -> Unit,
    onUpdateCreatorFields: (String?, Boolean?, Boolean?, Float?) -> Unit,
    onSubmitCreator: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableIntStateOf(0) } // 0: SwitchTV, 1: SwitchStage Creator

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("entertainment_screen"),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Tab Selector: SwitchTV vs SwitchStage
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(QuantumNavySurface)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabButton(
                        text = "SwitchTV™ 4K/HD (R0)",
                        icon = Icons.Default.LiveTv,
                        isSelected = activeSubTab == 0,
                        onClick = { activeSubTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    TabButton(
                        text = "SwitchStage™ Plans",
                        icon = Icons.Default.Mic,
                        isSelected = activeSubTab == 1,
                        onClick = { activeSubTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (activeSubTab == 0) {
            // SwitchTV Content
            item {
                // TV Player Simulator Window
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("switch_tv_player_card"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = QuantumNavyDark),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, ElectricCyan)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Top live badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(AlertRed)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isTvPlaying) "LIVE ON-AIR" else "PAUSED",
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.sp
                                    )
                                }
                                Text(
                                    text = "CH ${selectedChannel.number}",
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(QuantumNavySurface)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = selectedChannel.quality,
                                    color = QuantumGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        // Screen display area
                        val infiniteTransition = rememberInfiniteTransition(label = "audio_spectrum")
                        val bar1 by infiniteTransition.animateFloat(
                            initialValue = 0.25f, targetValue = 0.95f,
                            animationSpec = infiniteRepeatable(tween(400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                            label = "b1"
                        )
                        val bar2 by infiniteTransition.animateFloat(
                            initialValue = 0.4f, targetValue = 0.85f,
                            animationSpec = infiniteRepeatable(tween(320, easing = LinearEasing), RepeatMode.Reverse),
                            label = "b2"
                        )
                        val bar3 by infiniteTransition.animateFloat(
                            initialValue = 0.15f, targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                            label = "b3"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(QuantumNavySurface)
                                .border(1.dp, QuantumNavyBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTvPlaying) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .align(Alignment.BottomCenter)
                                        .padding(horizontal = 24.dp, vertical = 6.dp)
                                ) {
                                    val barWidth = 6.dp.toPx()
                                    val spacing = 8.dp.toPx()
                                    val totalWidth = (barWidth + spacing) * 12
                                    val startX = (size.width - totalWidth) / 2
                                    val heights = listOf(bar1, bar2, bar3, bar2, bar1, bar3, bar2, bar1, bar3, bar2, bar1, bar2)

                                    heights.forEachIndexed { i, h ->
                                        val actualHeight = size.height * h
                                        drawRect(
                                            color = Color(0xFF00F0FF).copy(alpha = 0.7f),
                                            topLeft = Offset(startX + i * (barWidth + spacing), size.height - actualHeight),
                                            size = Size(barWidth, actualHeight)
                                        )
                                    }
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (selectedChannel.name.contains("Music")) Icons.Default.MusicNote else Icons.Default.Tv,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = selectedChannel.name,
                                    color = NeutralTextWhite,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Now Playing: ${selectedChannel.currentShow}",
                                    color = NeutralTextMuted,
                                    fontSize = 11.sp
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${selectedChannel.bitrateMbps} Mbps Symmetrical",
                                        color = QuantumGold,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(text = "•", color = NeutralTextSubtle, fontSize = 9.sp)
                                    Text(
                                        text = selectedChannel.audioFormat,
                                        color = PhotonicsGreen,
                                        fontSize = 9.sp
                                    )
                                }
                            }

                            // Play/pause overlay button
                            IconButton(
                                onClick = onToggleTvPlayback,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(QuantumNavyDark.copy(alpha = 0.85f))
                            ) {
                                Icon(
                                    imageVector = if (isTvPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Toggle Playback",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "120+ Channels • 100% Free Forever (R0.00)",
                                color = PhotonicsGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "af-south-1 Multicast Engine",
                                color = NeutralTextSubtle,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            // Flagship Channels Guide
            item {
                Text(
                    text = "Flagship Channels (12 Curated HD & 4K Streams)",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp)
                )
            }

            items(SwitchRepository.flagshipChannels) { channel ->
                val isSelected = channel.number == selectedChannel.number
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { onSelectChannel(channel) }
                        .testTag("channel_${channel.number}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) ElectricCyan else QuantumNavyBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) ElectricCyan else QuantumNavyDark),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${channel.number}",
                                    color = if (isSelected) Color.Black else ElectricCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp
                                )
                            }

                            Column {
                                Text(
                                    text = channel.name,
                                    color = NeutralTextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = channel.currentShow,
                                    color = NeutralTextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(QuantumNavyDark)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = channel.category,
                                color = QuantumGold,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        } else {
            // SwitchStage™ Creator Studio Content
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Studio Header Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Stars, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(24.dp))
                                Column {
                                    Text(
                                        text = "SwitchStage™ Creator Studio",
                                        color = NeutralTextWhite,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "100% Subscription Plans (R0 / R299 / R799/mo) • NO 80/20 Split",
                                        color = QuantumGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = "Free creator registration. Broadcast your audio, visual art, podcasts, and video directly to 120+ SwitchTV™ 4K channels and millions of devices globally.",
                                color = NeutralTextMuted,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    // Interactive Creator Revenue Calculator
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Subscription Tiers & Sponsorship Projection (ESTIMATE)",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Projected Audience: ${"%,.0f".format(creatorStreamsCount)} plays/month",
                                color = ElectricCyan,
                                fontSize = 12.sp
                            )

                            Slider(
                                value = creatorStreamsCount,
                                onValueChange = { onUpdateCreatorFields(null, null, null, it) },
                                valueRange = 10000f..500000f,
                                steps = 48,
                                colors = SliderDefaults.colors(thumbColor = QuantumGold, activeTrackColor = QuantumGold)
                            )

                            val recommendedTier = when {
                                creatorStreamsCount >= 200000f -> "Studio Plan (R799/mo)"
                                creatorStreamsCount >= 50000f -> "Pro Plan (R299/mo)"
                                else -> "Starter Plan (R0/mo)"
                            }
                            val recommendedFeeZar = when {
                                creatorStreamsCount >= 200000f -> 799.0
                                creatorStreamsCount >= 50000f -> 299.0
                                else -> 0.0
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(QuantumNavyDark)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Flat Subscription • Keep 100%:", color = NeutralTextMuted, fontSize = 10.sp)
                                    Text(
                                        text = recommendedTier,
                                        color = PhotonicsGreen,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = "${selectedCurrency.convertFromZar(recommendedFeeZar)}/mo",
                                    color = QuantumGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // KYC & Distribution Rights Certification Form
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Mandatory Creator KYC & Rights Clearance",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Strict Governance Rule: Enforces KYC + distribution-rights + human approval before publishing public media on SwitchStage™.",
                                color = QuantumGold,
                                fontSize = 10.sp
                            )

                            OutlinedTextField(
                                value = creatorStageName,
                                onValueChange = { onUpdateCreatorFields(it, null, null, null) },
                                placeholder = { Text("Stage Name / Artist Alias / Brand", color = NeutralTextSubtle, fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("creator_stage_name_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = QuantumNavyBorder
                                )
                            )

                            // Distribution Rights Checkbox
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = creatorRightsAccepted,
                                    onCheckedChange = { onUpdateCreatorFields(null, null, it, null) },
                                    colors = CheckboxDefaults.colors(checkedColor = PhotonicsGreen)
                                )
                                Text(
                                    text = "I certify 100% intellectual property ownership and distribution rights clearance for Switch Universal broadcast.",
                                    color = NeutralTextMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }

                            Button(
                                onClick = onSubmitCreator,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_creator_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = QuantumGold,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submit for KYC & Human Approval", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            if (creatorSubmittedMessage != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (creatorSubmittedMessage.startsWith("SUCCESS")) PhotonicsGreen.copy(alpha = 0.15f) else AlertRed.copy(alpha = 0.15f))
                                        .border(
                                            1.dp,
                                            if (creatorSubmittedMessage.startsWith("SUCCESS")) PhotonicsGreen else AlertRed,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = creatorSubmittedMessage,
                                        color = if (creatorSubmittedMessage.startsWith("SUCCESS")) PhotonicsGreen else AlertRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Governance Notice
        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) ElectricCyan else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.Black else NeutralTextMuted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                color = if (isSelected) Color.Black else NeutralTextMuted,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 11.sp
            )
        }
    }
}
