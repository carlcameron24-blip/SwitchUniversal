package com.example.switchuniversal.ui.screens

import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.model.*
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SwitchGptScreen(
    messages: List<ChatMessage>,
    currentInput: String,
    isTyping: Boolean,
    onInputChange: (String) -> Unit,
    onSendMessage: (String?) -> Unit,
    onOpenUssd: ((String) -> Unit)? = null,
    selectedModel: SwitchSuperModel = SwitchRepository.superLanguageModels[0],
    isThinkingMode: Boolean = true,
    onSelectModel: (SwitchSuperModel) -> Unit = {},
    onToggleThinking: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    var toastMessage by remember { mutableStateOf<String?>(null) }
    var showModelDialog by remember { mutableStateOf(false) }

    fun showToast(msg: String) {
        toastMessage = msg
        coroutineScope.launch {
            delay(2400)
            if (toastMessage == msg) {
                toastMessage = null
            }
        }
    }

    LaunchedEffect(messages.size, isTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .testTag("switch_gpt_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // State-of-the-art Quantum Cyber AI Header — Switch Universal Group
            Surface(
                color = QuantumNavySurface.copy(alpha = 0.88f),
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.sweepGradient(
                                            listOf(
                                                ElectricCyan,
                                                QuantumGold,
                                                ElectricBlue,
                                                ElectricCyan
                                            )
                                        )
                                    )
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(QuantumNavyDark),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = "SwitchGPT Brain",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "SwitchGPT V35",
                                        color = NeutralTextWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(PhotonicsGreen)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "GEMINI LIVE",
                                            color = Color.Black,
                                            fontSize = 7.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = "Powered by Firebase AI Logic • No client key",
                                    color = NeutralTextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }

                        // Model Selector Quick Pill & Thinking Mode Toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Thinking Mode Toggle Pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isThinkingMode) PhotonicsGreen.copy(alpha = 0.15f) else QuantumNavyDark)
                                    .border(
                                        1.dp,
                                        if (isThinkingMode) PhotonicsGreen else QuantumNavyBorder,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable { onToggleThinking(!isThinkingMode) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("thinking_mode_toggle_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = if (isThinkingMode) PhotonicsGreen else NeutralTextMuted,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = if (isThinkingMode) "THINKING" else "FAST",
                                        color = if (isThinkingMode) PhotonicsGreen else NeutralTextMuted,
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Model Picker Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(QuantumNavyDark)
                                    .border(1.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .clickable { showModelDialog = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("super_model_picker_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Memory, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(11.dp))
                                    Text(
                                        text = selectedModel.name.take(16) + if (selectedModel.name.length > 16) "…" else "",
                                        color = ElectricCyan,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Super Language Models Carousel (Horizontal Quick Swapper)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(SwitchRepository.superLanguageModels) { model ->
                            val isSelected = model.id == selectedModel.id
                            Surface(
                                color = if (isSelected) ElectricCyan.copy(alpha = 0.2f) else QuantumNavyDark,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) ElectricCyan else QuantumNavyBorder
                                ),
                                modifier = Modifier
                                    .clickable { onSelectModel(model) }
                                    .testTag("super_model_chip_${model.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    val icon = when (model.iconCategory) {
                                        "fusion" -> Icons.Default.Bolt
                                        "deepmind" -> Icons.Default.AutoAwesome
                                        "anthropic" -> Icons.Default.Architecture
                                        "openai" -> Icons.Default.Code
                                        "deepseek" -> Icons.Default.Psychology
                                        "meta" -> Icons.Default.Security
                                        else -> Icons.Default.Memory
                                    }
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) ElectricCyan else QuantumGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = model.name,
                                        color = if (isSelected) NeutralTextWhite else NeutralTextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(if (isSelected) ElectricCyan else QuantumNavySurface)
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = model.badge,
                                            color = if (isSelected) Color.Black else NeutralTextMuted,
                                            fontSize = 7.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Tool & Capability Action Strip
            ToolQuickPromptBar(
                onSelectPrompt = { prompt -> onSendMessage(prompt) }
            )

            // Chat Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    MessageBubble(
                        message = message,
                        onOpenUssd = onOpenUssd,
                        onSendMessage = onSendMessage,
                        onCopyText = { label, text ->
                            clipboardManager.setText(AnnotatedString(text))
                            showToast("Copied $label to clipboard")
                        },
                        onOpenUrl = { url ->
                            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                            try {
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                showToast("Could not open external link")
                            }
                        }
                    )
                }

                if (isTyping) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = ElectricCyan,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Gemini streaming live response via Firebase AI Logic...",
                                color = ElectricCyan,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // High-Tech Bottom Dock with Tool Quick Toggles & Input
            Surface(
                color = QuantumNavySurface,
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Tool shortcuts above input field
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ToolShortcutChip(
                            label = "⚡ Ticket",
                            color = ElectricCyan,
                            onClick = { onSendMessage("Issue global activation ticket for SKU SU-WAN-100 ZA 4068") }
                        )
                        ToolShortcutChip(
                            label = "⚖️ Audit",
                            color = QuantumGold,
                            onClick = { onSendMessage("Audit SwitchLedger double-entry journal balance") }
                        )
                        ToolShortcutChip(
                            label = "📊 Compare",
                            color = PhotonicsGreen,
                            onClick = { onSendMessage("Compare my Vodacom R999 fibre bill") }
                        )
                        ToolShortcutChip(
                            label = "🚀 SLA",
                            color = ElectricBlue,
                            onClick = { onSendMessage("Run high-precision 10G SLA benchmark") }
                        )
                    }

                    // Text Input Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = currentInput,
                            onValueChange = onInputChange,
                            placeholder = {
                                Text(
                                    "Ask SwitchGPT anything or trigger network tools...",
                                    color = NeutralTextSubtle,
                                    fontSize = 12.sp
                                )
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = QuantumNavyDark,
                                unfocusedContainerColor = QuantumNavyDark,
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = QuantumNavyBorder
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_input_field")
                        )

                        IconButton(
                            onClick = { onSendMessage(null) },
                            enabled = currentInput.isNotBlank(),
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (currentInput.isNotBlank()) {
                                        Brush.horizontalGradient(listOf(ElectricCyan, ElectricBlue))
                                    } else {
                                        Brush.horizontalGradient(listOf(QuantumNavyBorder, QuantumNavyBorder))
                                    }
                                )
                                .testTag("chat_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Send",
                                tint = if (currentInput.isNotBlank()) Color.Black else NeutralTextSubtle,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Floating Toast Notification
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 70.dp)
        ) {
            toastMessage?.let { text ->
                Surface(
                    color = QuantumNavyCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, ElectricCyan),
                    shadowElevation = 8.dp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PhotonicsGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = text,
                            color = NeutralTextWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Super Language Models Selection Dialog
        if (showModelDialog) {
            SuperModelCatalogDialog(
                selectedModel = selectedModel,
                models = SwitchRepository.superLanguageModels,
                onSelectModel = {
                    onSelectModel(it)
                    showModelDialog = false
                    showToast("Switched to ${it.name}")
                },
                onDismiss = { showModelDialog = false }
            )
        }
    }
}

@Composable
private fun ToolShortcutChip(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(QuantumNavyDark)
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ToolQuickPromptBar(onSelectPrompt: (String) -> Unit) {
    val quickPrompts = listOf(
        "⚡ Activation Engine" to "Issue global activation ticket for SKU SU-WAN-100 ZA 4068",
        "⚖️ SwitchLedger Audit" to "Audit SwitchLedger double-entry journal balance",
        "📊 Compare & Save" to "Compare my Vodacom R999 fibre bill",
        "🚀 10G SLA Benchmark" to "Run high-precision 10G SLA benchmark",
        "📡 Phoenix 4068 NOC" to "What is the status of Phoenix 4068 node?",
        "💡 802.11bb SwitchLiFi" to "Explain SwitchLiFi 802.11bb light internet",
        "📜 Five Official O's" to "Explain the Five Official O's governance",
        "🌍 Worldwide Rover" to "How does Switch Universal operate as a worldwide rover across 195 countries?",
        "🌐 195 Markets" to "Which international countries are supported?"
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(quickPrompts) { (label, prompt) ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(QuantumNavySurface)
                    .border(1.dp, QuantumNavyBorder, RoundedCornerShape(14.dp))
                    .clickable { onSelectPrompt(prompt) }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
                    .testTag("prompt_chip_${label.take(6).lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = ElectricCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    onOpenUssd: ((String) -> Unit)?,
    onSendMessage: (String?) -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val isAgent = message.isAgent

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAgent) Arrangement.Start else Arrangement.End
    ) {
        if (isAgent) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(QuantumNavyDark)
                    .border(1.dp, ElectricCyan, CircleShape)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Bolt,
                    contentDescription = "Agent",
                    tint = ElectricCyan,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 340.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = if (isAgent) Alignment.Start else Alignment.End
        ) {
            val bubbleColor = when {
                isAgent && message.isError -> AlertRed.copy(alpha = 0.14f)
                isAgent -> QuantumNavySurface
                else -> ElectricCyan.copy(alpha = 0.15f)
            }
            val borderColor = when {
                isAgent && message.isError -> AlertRed.copy(alpha = 0.7f)
                isAgent -> QuantumNavyBorder
                else -> ElectricCyan.copy(alpha = 0.5f)
            }
            Card(
                shape = RoundedCornerShape(
                    topStart = if (isAgent) 2.dp else 16.dp,
                    topEnd = if (isAgent) 16.dp else 2.dp,
                    bottomStart = 16.dp,
                    bottomEnd = 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = bubbleColor
                ),
                border = BorderStroke(
                    1.dp,
                    borderColor
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isAgent) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = if (message.isError) Icons.Default.ErrorOutline else Icons.Default.Memory,
                                    contentDescription = if (message.isError) "AI Error" else "Gemini Model",
                                    tint = if (message.isError) AlertRed else ElectricCyan,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = message.modelUsed ?: "Gemini 4 Hydrogen • Firebase AI Logic",
                                    color = if (message.isError) AlertRed else ElectricCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (message.thoughtTokens != null) {
                                Text(
                                    text = "${message.thoughtTokens} tokens",
                                    color = NeutralTextMuted,
                                    fontSize = 8.5.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }

                    Text(
                        text = message.text,
                        color = if (message.isError) Color(0xFFFFB4AB) else NeutralTextWhite,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    if (isAgent && !message.reasoningTrace.isNullOrBlank()) {
                        var showTrace by remember { mutableStateOf(false) }
                        Surface(
                            color = QuantumNavyDark,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showTrace = !showTrace }
                                .padding(vertical = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Default.Psychology, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(13.dp))
                                        Text(
                                            text = if (showTrace) "Hide Operations Trace" else "View Model Reasoning & Governance Trace",
                                            color = QuantumGold,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Icon(
                                        imageVector = if (showTrace) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = QuantumGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                if (showTrace) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = message.reasoningTrace,
                                        color = NeutralTextWhite.copy(alpha = 0.9f),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        lineHeight = 13.sp
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = message.timestamp,
                        color = NeutralTextSubtle,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }

            // Embedded Interactive Tool Cards
            message.activationTicket?.let { ticket ->
                ActivationTicketCard(
                    ticket = ticket,
                    onOpenUssd = onOpenUssd,
                    onCopyText = onCopyText,
                    onOpenUrl = onOpenUrl
                )
            }

            message.ledgerJournal?.let { journal ->
                LedgerJournalCard(
                    journal = journal,
                    onCopyText = onCopyText
                )
            }

            message.comparisonResult?.let { comp ->
                ComparisonResultCard(
                    comparison = comp,
                    onSwitchNow = { plan ->
                        onSendMessage("Issue global activation ticket for SKU $plan")
                    }
                )
            }

            message.speedBenchmarkResult?.let { benchmark ->
                SpeedBenchmarkCard(benchmark = benchmark)
            }
        }
    }
}

// -------------------------------------------------------------
// TOOL CARD 1: GLOBAL ACTIVATION TICKET
// -------------------------------------------------------------
@Composable
private fun ActivationTicketCard(
    ticket: GlobalActivationTicket,
    onOpenUssd: ((String) -> Unit)?,
    onCopyText: (String, String) -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "GLOBAL ACTIVATION TICKET",
                        color = ElectricCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(QuantumNavyDark)
                        .border(1.dp, ElectricCyan, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = ticket.orderRef,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Divider(color = QuantumNavyBorder, thickness = 1.dp)

            // SKU & Geography Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("SKU", color = NeutralTextMuted, fontSize = 9.sp)
                    Text(ticket.sku, color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("COUNTRY & POSTCODE", color = NeutralTextMuted, fontSize = 9.sp)
                    Text("${ticket.countryCode} • ${ticket.postcode}", color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("RAIL", color = NeutralTextMuted, fontSize = 9.sp)
                    Text(ticket.paymentRail, color = QuantumGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // eSIM LPA String
            Surface(
                color = QuantumNavyDark,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, QuantumNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("eSIM LPA PROFILE", color = NeutralTextMuted, fontSize = 9.sp)
                        Text(
                            text = ticket.esimLpa,
                            color = NeutralTextWhite,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = { onCopyText("eSIM LPA", ticket.esimLpa) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // PPPoE Credentials
            Surface(
                color = QuantumNavyDark,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, QuantumNavyBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("PPPoE CIRCUIT USER", color = NeutralTextMuted, fontSize = 9.sp)
                        Text(
                            text = ticket.pppoeUser,
                            color = NeutralTextWhite,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(onClick = { onCopyText("PPPoE User", ticket.pppoeUser) }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ElectricCyan, modifier = Modifier.size(14.dp))
                    }
                }
            }

            // Action Buttons: USSD Simulator & WhatsApp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onOpenUssd?.invoke(ticket.offlineUssdPin) },
                    colors = ButtonDefaults.buttonColors(containerColor = QuantumNavyDark),
                    border = BorderStroke(1.dp, QuantumGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Dialpad, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(14.dp))
                        Text(
                            text = ticket.offlineUssdPin,
                            color = QuantumGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = { onOpenUrl(ticket.whatsappUrl) },
                    colors = ButtonDefaults.buttonColors(containerColor = PhotonicsGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = Color.Black, modifier = Modifier.size(14.dp))
                        Text(
                            text = "24/7 WhatsApp",
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Cryptographic Audit Seal
            AuditSealRow(label = "ACTIVATION SEAL", hash = ticket.auditHash, onCopyText = onCopyText)
        }
    }
}

// -------------------------------------------------------------
// TOOL CARD 2: SWITCHLEDGER DOUBLE-ENTRY AUDIT
// -------------------------------------------------------------
@Composable
private fun LedgerJournalCard(
    journal: LedgerJournalResult,
    onCopyText: (String, String) -> Unit
) {
    val isBalanced = journal.balanced

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(
            1.dp,
            if (isBalanced) PhotonicsGreen.copy(alpha = 0.7f) else AlertRed.copy(alpha = 0.7f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = if (isBalanced) PhotonicsGreen else AlertRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "SWITCHLEDGER JOURNAL",
                        color = if (isBalanced) PhotonicsGreen else AlertRed,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isBalanced) PhotonicsGreen else AlertRed)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isBalanced) "BALANCED" else "REJECTED",
                        color = Color.Black,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "${journal.companyCode} • ${journal.description} (${journal.reference})",
                color = NeutralTextWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Divider(color = QuantumNavyBorder, thickness = 1.dp)

            // Double Entry Table
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ACCOUNT", color = NeutralTextMuted, fontSize = 9.sp, modifier = Modifier.weight(1.5f))
                    Text("DEBIT", color = NeutralTextMuted, fontSize = 9.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                    Text("CREDIT", color = NeutralTextMuted, fontSize = 9.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                }

                journal.lines.forEach { line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = line.accountCode,
                            color = NeutralTextWhite,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1.5f)
                        )
                        Text(
                            text = if (line.debit > 0) "${journal.currency} ${String.format(java.util.Locale.US, "%.2f", line.debit)}" else "-",
                            color = ElectricCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = if (line.credit > 0) "${journal.currency} ${String.format(java.util.Locale.US, "%.2f", line.credit)}" else "-",
                            color = QuantumGold,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.End
                        )
                    }
                }

                Divider(color = QuantumNavyBorder, thickness = 1.dp)

                // Totals
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("TOTALS", color = NeutralTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.5f))
                    Text(
                        text = "${journal.currency} ${String.format(java.util.Locale.US, "%.2f", journal.totalDebit)}",
                        color = ElectricCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = "${journal.currency} ${String.format(java.util.Locale.US, "%.2f", journal.totalCredit)}",
                        color = QuantumGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }
            }

            AuditSealRow(label = "LEDGER AUDIT SEAL", hash = journal.auditHash, onCopyText = onCopyText)
        }
    }
}

// -------------------------------------------------------------
// TOOL CARD 3: MARKET COMPARISON & SAVINGS
// -------------------------------------------------------------
@Composable
private fun ComparisonResultCard(
    comparison: ComparisonToolResult,
    onSwitchNow: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CompareArrows,
                        contentDescription = null,
                        tint = QuantumGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "MARKET COMPARISON: ${comparison.category.uppercase()}",
                        color = QuantumGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(PhotonicsGreen)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "VERIFIED DEAL",
                        color = Color.Black,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Spend vs Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("CURRENT SPEND (${comparison.currentProvider})", color = NeutralTextMuted, fontSize = 9.sp)
                    Text(
                        text = "R ${String.format(java.util.Locale.US, "%.2f", comparison.currentMonthlyZar)}/mo",
                        color = AlertRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("SWITCH UNIVERSAL RATE", color = NeutralTextMuted, fontSize = 9.sp)
                    Text(
                        text = "R ${String.format(java.util.Locale.US, "%.2f", comparison.recommendedMonthlyZar)}/mo",
                        color = ElectricCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Savings Highlight Banner
            Surface(
                color = PhotonicsGreenDark.copy(alpha = 0.35f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MONTHLY SAVINGS: R ${String.format(java.util.Locale.US, "%.2f", comparison.monthlySavingsZar)}",
                            color = PhotonicsGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Annual Total: R ${String.format(java.util.Locale.US, "%.2f", comparison.annualSavingsZar)} saved",
                            color = NeutralTextWhite,
                            fontSize = 10.sp
                        )
                    }

                    Text(
                        text = "SAVE 50%+",
                        color = QuantumGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Text(
                text = "⚡ ${comparison.keyAdvantage}",
                color = NeutralTextMuted,
                fontSize = 10.sp
            )

            // Switch Now Button
            Button(
                onClick = { onSwitchNow(comparison.recommendedPlanName) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Text(
                        text = "SWITCH & ACTIVATE NOW",
                        color = Color.Black,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TOOL CARD 4: SLA SPEED & LATENCY BENCHMARK
// -------------------------------------------------------------
@Composable
private fun SpeedBenchmarkCard(benchmark: SpeedBenchmarkToolResult) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "10G DUAL-BONDED SLA TELEMETRY",
                        color = ElectricCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(PhotonicsGreen)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = benchmark.slaStatus,
                        color = Color.Black,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 4 Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BenchmarkMetricTile(
                    label = "PING",
                    value = "${benchmark.pingMs} ms",
                    sub = "Seacom Gateway",
                    color = ElectricCyan
                )
                BenchmarkMetricTile(
                    label = "FAILOVER",
                    value = "${benchmark.failoverLatencyMs} ms",
                    sub = "<4.2ms SLA",
                    color = PhotonicsGreen
                )
                BenchmarkMetricTile(
                    label = "DOWNLOAD",
                    value = "${benchmark.downloadMbps}",
                    sub = "Mbps 10G",
                    color = QuantumGold
                )
                BenchmarkMetricTile(
                    label = "UPLOAD",
                    value = "${benchmark.uploadMbps}",
                    sub = "Mbps Symmetrical",
                    color = ElectricBlue
                )
            }

            Text(
                text = "Gateway: ${benchmark.gatewayLocation}",
                color = NeutralTextSubtle,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun BenchmarkMetricTile(
    label: String,
    value: String,
    sub: String,
    color: Color
) {
    Surface(
        color = QuantumNavyDark,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, QuantumNavyBorder),
        modifier = Modifier.width(72.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = NeutralTextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(value, color = color, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            Text(sub, color = NeutralTextSubtle, fontSize = 7.sp, maxLines = 1)
        }
    }
}

// -------------------------------------------------------------
// REUSABLE AUDIT SEAL ROW
// -------------------------------------------------------------
@Composable
private fun AuditSealRow(
    label: String,
    hash: String,
    onCopyText: (String, String) -> Unit
) {
    Surface(
        color = QuantumNavyDark,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, QuantumNavyBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = PhotonicsGreen,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "$label: $hash",
                    color = NeutralTextMuted,
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
            }
            IconButton(onClick = { onCopyText(label, hash) }) {
                Icon(
                    Icons.Default.ContentCopy,
                    contentDescription = "Copy Hash",
                    tint = NeutralTextSubtle,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun SuperModelCatalogDialog(
    selectedModel: SwitchSuperModel,
    models: List<SwitchSuperModel>,
    onSelectModel: (SwitchSuperModel) -> Unit,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .testTag("super_model_catalog_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Text(
                                text = "SUPER LANGUAGE MODELS",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = "Switch Universal Group • Unified Operations Intelligence",
                            color = NeutralTextMuted,
                            fontSize = 10.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted, modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = QuantumNavyBorder.copy(alpha = 0.5f))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(models) { model ->
                        val isSelected = model.id == selectedModel.id
                        Surface(
                            color = if (isSelected) ElectricCyan.copy(alpha = 0.15f) else QuantumNavyDark,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) ElectricCyan else QuantumNavyBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectModel(model) }
                                .testTag("dialog_model_item_${model.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = model.name,
                                            color = NeutralTextWhite,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                        if (model.isFlagship) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(QuantumGold)
                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                            ) {
                                                Text("FLAGSHIP", color = Color.Black, fontSize = 7.5.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (isSelected) ElectricCyan else QuantumNavySurface)
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isSelected) "ACTIVE" else model.badge,
                                            color = if (isSelected) Color.Black else ElectricCyan,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = "${model.provider} • Context: ${model.contextWindow} • Latency: ${model.latencyRating}",
                                    color = ElectricCyan,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )

                                Text(
                                    text = model.description,
                                    color = NeutralTextMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
