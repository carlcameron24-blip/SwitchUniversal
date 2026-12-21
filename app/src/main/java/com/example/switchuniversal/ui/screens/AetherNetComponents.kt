package com.example.switchuniversal.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.switchuniversal.data.model.*
import com.example.switchuniversal.data.repository.AetherNetRepository
import com.example.ui.theme.*
import java.util.UUID

@Composable
fun AetherStatusBadge(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AetherUtilityOrderDialog(
    provider: AetherUtilityProvider,
    currency: AetherCurrency,
    onSubmit: (AetherUtilityIntent) -> Unit,
    onDismiss: () -> Unit
) {
    var meterNumber by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("250") }
    var email by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val projectedRebate = AetherNetRepository.calculateProjectedRebate(parsedAmount, provider.targetMerchantRebatePct)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = QuantumNavySurface,
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("aether_utility_order_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = provider.name,
                            color = NeutralTextWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${provider.country} • ${provider.continent} • 0% Customer Fee",
                            color = ElectricCyan,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = QuantumGold.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "Non-custodial routing: No customer funds held. STS fulfillment awaits payment clearance (HTTP 402) and live aggregator credentials.",
                        color = QuantumGold,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                OutlinedTextField(
                    value = meterNumber,
                    onValueChange = { meterNumber = it; errorMsg = null },
                    label = { Text("Meter / Account Number") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("aether_meter_input")
                )

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it; errorMsg = null },
                    label = { Text("Amount (${currency.code})") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("aether_amount_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; errorMsg = null },
                    label = { Text("Receipt Email") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("aether_email_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Customer Fee: ${currency.symbol}0.00", color = PhotonicsGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Rebate (PROJECTION): ${currency.symbol}${String.format(java.util.Locale.US, "%.2f", projectedRebate)}",
                        color = QuantumGold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (errorMsg != null) {
                    Text(errorMsg!!, color = AlertRed, fontSize = 11.sp)
                }

                Button(
                    onClick = {
                        when {
                            meterNumber.isBlank() -> errorMsg = "Enter a valid meter or account number."
                            parsedAmount <= 0.0 -> errorMsg = "Enter an amount greater than 0."
                            !email.contains("@") -> errorMsg = "Enter a valid email address."
                            else -> onSubmit(
                                AetherNetRepository.buildUtilityIntent(provider, meterNumber, parsedAmount, currency, email)
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("aether_utility_submit_btn")
                ) {
                    Text("Create Non-Custodial Intent", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AetherSpecialistChatDialog(
    specialist: AetherAiSpecialist,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var voiceEnabled by remember { mutableStateOf(false) }
    var messages by remember(specialist.id) {
        mutableStateOf(
            listOf(
                AetherSpecialistMessage(
                    id = "init-${specialist.id}",
                    fromSpecialist = true,
                    text = "Hi, I'm ${specialist.displayName} (${specialist.codeName}), assigned to ${specialist.line.label} (${specialist.line.code}).\n\nFocus: ${specialist.specialty}\n\nNote: I am a disclosed AI persona inside AETHER-NeT SUPER (Switch Universal Group)."
                )
            )
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = QuantumNavySurface,
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 420.dp, max = 560.dp)
                .testTag("aether_specialist_chat_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(specialist.displayName, color = NeutralTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("${specialist.codeName} • ${specialist.line.code}", color = ElectricCyan, fontSize = 10.sp)
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close chat", tint = NeutralTextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AetherStatusBadge("AI PERSONA • DISCLOSED", QuantumGold)
                    FilterChip(
                        selected = voiceEnabled,
                        onClick = { voiceEnabled = !voiceEnabled },
                        leadingIcon = { Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (voiceEnabled) "WebRTC Signal ON" else "WebRTC Signal", fontSize = 10.sp) },
                        modifier = Modifier.testTag("aether_webrtc_toggle")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(QuantumNavyDark)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (msg.fromSpecialist) QuantumNavyCard else ElectricCyan.copy(alpha = 0.16f),
                            border = BorderStroke(
                                1.dp,
                                if (msg.fromSpecialist) QuantumNavyBorder else ElectricCyan.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(msg.text, color = NeutralTextWhite, fontSize = 11.sp, lineHeight = 16.sp)
                                if (msg.webrtcRef != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Signaling Ref: ${msg.webrtcRef}",
                                        color = PhotonicsGreen,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text("Ask ${specialist.displayName}...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("aether_bot_input")
                    )
                    IconButton(
                        onClick = {
                            if (input.isNotBlank()) {
                                val userText = input.trim()
                                input = ""
                                messages = messages + AetherSpecialistMessage(
                                    id = UUID.randomUUID().toString(),
                                    fromSpecialist = false,
                                    text = userText
                                ) + AetherNetRepository.generateSpecialistReply(specialist, userText, voiceEnabled)
                            }
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElectricCyan)
                            .testTag("aether_bot_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send message", tint = Color.Black)
                    }
                }
            }
        }
    }
}
