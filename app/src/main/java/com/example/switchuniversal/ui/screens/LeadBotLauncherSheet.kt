package com.example.switchuniversal.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.switchuniversal.data.ai.GeminiAiService
import com.example.switchuniversal.data.ai.GeminiStreamEvent
import com.example.switchuniversal.data.repository.BotLeadBatchResult
import com.example.switchuniversal.data.repository.GlobalLeadDraft
import com.example.switchuniversal.data.repository.GroupSectorEntity
import com.example.switchuniversal.data.repository.GroupSectorLeadBotEngine
import com.example.switchuniversal.data.repository.IlluminatedConnectRepository
import com.example.switchuniversal.data.repository.LeadBotEngine
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Interactive Worldwide AI Lead Bots Launcher Dialog.
 * Assigns named AI specialists from Illuminated-Connect (60 bots across 6 squads) to match
 * verified public corporate partner portals across all 7 global regions, optionally streams
 * a live Gemini outreach playbook (Firebase AI Logic), and queues selected leads for human
 * review and affirmative consent (POPIA/GDPR compliant).
 *
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
@Composable
fun LeadBotLauncherDialog(
    existingOrganizationNames: Set<String>,
    existingWebsites: Set<String>,
    onAddSingleLead: (GlobalLeadDraft) -> Unit,
    onAddAllLeads: (List<GlobalLeadDraft>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    var selectedRegion by remember { mutableStateOf("All") }
    var selectedSquadNumber by remember { mutableIntStateOf(1) }
    var selectedSector by remember { mutableStateOf<GroupSectorEntity?>(GroupSectorEntity.ALL) }
    var batchSize by remember { mutableIntStateOf(18) }
    var latestBatch by remember { mutableStateOf<BotLeadBatchResult?>(null) }
    var addedLeadIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    var isGeneratingBrief by remember { mutableStateOf(false) }
    var aiBriefText by remember { mutableStateOf("") }
    var aiBriefModel by remember { mutableStateOf("") }
    var aiBriefError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = QuantumNavyDark,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f)
                .testTag("lead_bot_launcher_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(color = QuantumNavySurface, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(22.dp))
                            Column {
                                Text(
                                    text = "Worldwide Lead Bots",
                                    color = NeutralTextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "60 AI Specialists • ${GroupSectorLeadBotEngine.totalCombinedGroupPortals} Official Portals (All 9 Sectors)",
                                    color = ElectricCyan,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("lead_bot_close_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close Lead Bots", tint = NeutralTextMuted)
                        }
                    }
                }

                // Body
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // POPIA / GDPR Safety Banner
                    item {
                        Surface(
                            color = PhotonicsGreen.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PhotonicsGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "POPIA / GDPR Safeguard: Bots index official public corporate HTTPS portals only — zero scraped personal emails, zero fabricated phone numbers, zero auto-spam. Queued leads enter as NEW with Consent Pending; budgets are ESTIMATE.",
                                    color = NeutralTextWhite,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }

                    // Group Sector Swarm Selector (All 9 Entities + Telecom Core 42)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("0. GROUP SECTOR SWARM", color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedSector == null,
                                        onClick = { selectedSector = null },
                                        label = { Text("Carrier 42", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricCyan,
                                            selectedLabelColor = Color.Black,
                                            containerColor = QuantumNavySurface,
                                            labelColor = NeutralTextMuted
                                        ),
                                        modifier = Modifier.testTag("bot_sector_CARRIER_42")
                                    )
                                }
                                items(GroupSectorEntity.entries, key = { it.code }) { sec ->
                                    FilterChip(
                                        selected = selectedSector == sec,
                                        onClick = { selectedSector = sec },
                                        label = { Text(sec.shortLabel, fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = QuantumGold,
                                            selectedLabelColor = Color.Black,
                                            containerColor = QuantumNavySurface,
                                            labelColor = NeutralTextMuted
                                        ),
                                        modifier = Modifier.testTag("bot_sector_${sec.code}")
                                    )
                                }
                            }
                        }
                    }

                    // Region Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("1. TARGET REGION", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(LeadBotEngine.regions) { reg ->
                                    FilterChip(
                                        selected = selectedRegion == reg,
                                        onClick = { selectedRegion = reg },
                                        label = { Text(if (reg == "All") "Worldwide" else reg, fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricCyan,
                                            selectedLabelColor = Color.Black,
                                            containerColor = QuantumNavySurface,
                                            labelColor = NeutralTextMuted
                                        ),
                                        modifier = Modifier.testTag("bot_region_$reg")
                                    )
                                }
                            }
                        }
                    }

                    // AI Squad Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("2. ASSIGN AI SPECIALIST SQUAD", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 0.8.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(IlluminatedConnectRepository.squads, key = { it.squadNumber }) { sq ->
                                    FilterChip(
                                        selected = selectedSquadNumber == sq.squadNumber,
                                        onClick = { selectedSquadNumber = sq.squadNumber },
                                        label = { Text("Sq${sq.squadNumber}: ${sq.title}", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = QuantumGold,
                                            selectedLabelColor = Color.Black,
                                            containerColor = QuantumNavySurface,
                                            labelColor = NeutralTextMuted
                                        ),
                                        modifier = Modifier.testTag("bot_squad_${sq.squadNumber}")
                                    )
                                }
                            }
                        }
                    }

                    // Batch Size + Action Buttons
                    item {
                        val sizeOptions = listOf(8, 18, 25, 36)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("3. BATCH SIZE:", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                sizeOptions.forEach { n ->
                                    FilterChip(
                                        selected = batchSize == n,
                                        onClick = { batchSize = n },
                                        label = { Text("$n", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricCyan,
                                            selectedLabelColor = Color.Black,
                                            containerColor = QuantumNavySurface,
                                            labelColor = NeutralTextMuted
                                        ),
                                        modifier = Modifier.testTag("bot_batch_$n")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val activeSector = selectedSector
                                        val res = if (activeSector == null) {
                                            LeadBotEngine.runLeadDiscoveryBot(
                                                region = selectedRegion,
                                                squadNumber = selectedSquadNumber,
                                                maxLeads = batchSize,
                                                existingOrganizationNames = existingOrganizationNames,
                                                existingWebsites = existingWebsites
                                            )
                                        } else {
                                            val swarm = GroupSectorLeadBotEngine.runGroupSwarmBots(
                                                sector = activeSector,
                                                region = selectedRegion,
                                                maxLeads = batchSize,
                                                existingOrganizationNames = existingOrganizationNames,
                                                existingWebsites = existingWebsites
                                            )
                                            BotLeadBatchResult(
                                                batchId = swarm.batchId,
                                                region = swarm.region,
                                                squadNumber = activeSector.defaultSquadNumber,
                                                squadTitle = activeSector.displayName,
                                                generatedAtLabel = swarm.generatedAtLabel,
                                                leads = swarm.leads.map { GroupSectorLeadBotEngine.toGlobalLeadDraft(it) },
                                                skippedDuplicates = swarm.skippedDuplicates
                                            )
                                        }
                                        latestBatch = res
                                        addedLeadIds = emptySet()
                                        Toast.makeText(
                                            context,
                                            "Bots discovered ${res.leads.size} new portals (${res.skippedDuplicates} duplicates skipped).",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("deploy_lead_bots_btn")
                                ) {
                                    Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Deploy Lead Bots", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    enabled = !isGeneratingBrief,
                                    onClick = {
                                        isGeneratingBrief = true
                                        aiBriefError = null
                                        aiBriefText = ""
                                        aiBriefModel = ""
                                        val prompt = LeadBotEngine.buildGeminiOutreachPrompt(
                                            region = if (selectedRegion == "All") "Worldwide (all 7 regions)" else selectedRegion,
                                            squadNumber = selectedSquadNumber,
                                            leads = latestBatch?.leads.orEmpty()
                                        )
                                        scope.launch {
                                            GeminiAiService.streamChat(prompt = prompt).collect { ev ->
                                                when (ev) {
                                                    is GeminiStreamEvent.Chunk -> {
                                                        aiBriefText = ev.fullText
                                                        aiBriefModel = ev.modelLabel
                                                    }
                                                    is GeminiStreamEvent.Completed -> {
                                                        aiBriefText = ev.fullText
                                                        aiBriefModel = ev.modelLabel
                                                        isGeneratingBrief = false
                                                    }
                                                    is GeminiStreamEvent.Error -> {
                                                        aiBriefError = ev.message
                                                        isGeneratingBrief = false
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumGold),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("generate_ai_outreach_btn")
                                ) {
                                    if (isGeneratingBrief) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = QuantumGold)
                                    } else {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("AI Brief", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // Live Gemini Outreach Playbook Card
                    if (aiBriefText.isNotBlank() || aiBriefError != null) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                                border = BorderStroke(1.dp, if (aiBriefError != null) AlertRed else QuantumGold.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (aiBriefError != null) "LIVE GEMINI ERROR" else "AI OUTREACH BRIEF (DRAFT)",
                                            color = if (aiBriefError != null) AlertRed else QuantumGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        if (aiBriefText.isNotBlank()) {
                                            IconButton(
                                                onClick = {
                                                    copyTextToClipboard(context, "Switch Universal Outreach Brief", aiBriefText)
                                                }
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy outreach brief", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                    if (aiBriefModel.isNotBlank()) {
                                        Text(aiBriefModel, color = NeutralTextMuted, fontSize = 9.sp)
                                    }
                                    Text(
                                        text = aiBriefError ?: aiBriefText,
                                        color = if (aiBriefError != null) AlertRed else NeutralTextWhite,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    // Results Summary & Bulk Actions
                    latestBatch?.let { batch ->
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Batch ${batch.batchId} • ${batch.leads.size} New Leads • ${batch.skippedDuplicates} Existing Skipped",
                                        color = NeutralTextWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "Squad ${batch.squadNumber} (${batch.squadTitle}) • ${batch.generatedAtLabel}",
                                        color = NeutralTextMuted,
                                        fontSize = 10.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            enabled = batch.leads.any { it.id !in addedLeadIds },
                                            onClick = {
                                                val remaining = batch.leads.filter { it.id !in addedLeadIds }
                                                onAddAllLeads(remaining)
                                                addedLeadIds = addedLeadIds + remaining.map { it.id }
                                                Toast.makeText(context, "Queued ${remaining.size} leads (Pending Consent).", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PhotonicsGreen, contentColor = Color.Black),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("queue_all_bot_leads_btn")
                                        ) {
                                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Queue All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                copyTextToClipboard(
                                                    context,
                                                    "n8n Lead Bot Batch",
                                                    LeadBotEngine.buildCampaignJson(batch)
                                                )
                                            },
                                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("copy_n8n_batch_btn")
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("n8n JSON", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (batch.leads.isEmpty()) {
                            item {
                                Text(
                                    text = "All curated portals in this region are already in your pipeline. Choose another region (e.g., Worldwide) or add a custom official corporate portal.",
                                    color = QuantumGold,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            items(batch.leads, key = { it.id }) { lead ->
                                val alreadyAdded = lead.id in addedLeadIds
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
                                    border = BorderStroke(1.dp, QuantumNavyBorder),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bot_lead_card_${lead.id}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(lead.organization, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Text("${lead.country} • ${lead.region}", color = ElectricCyan, fontSize = 10.sp)
                                            }
                                            Surface(
                                                color = QuantumGold.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.5f))
                                            ) {
                                                Text(
                                                    text = "BOT: ${lead.assignedBot.uppercase(Locale.US)}",
                                                    color = QuantumGold,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Text(lead.outreachAngle, color = NeutralTextMuted, fontSize = 10.sp, lineHeight = 14.sp)
                                        Text(
                                            text = lead.officialWebsite,
                                            color = PhotonicsGreen,
                                            fontSize = 10.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = "Offer: ${lead.suggestedOffer} • Est. Budget: R${"%,.0f".format(Locale.US, lead.estimatedBudgetZar)}/mo (ESTIMATE)",
                                            color = NeutralTextSubtle,
                                            fontSize = 9.sp
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                enabled = !alreadyAdded,
                                                onClick = {
                                                    onAddSingleLead(lead)
                                                    addedLeadIds = addedLeadIds + lead.id
                                                    Toast.makeText(context, "${lead.organization} added (Pending Consent).", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (alreadyAdded) QuantumNavySurface else ElectricCyan,
                                                    contentColor = if (alreadyAdded) PhotonicsGreen else Color.Black
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("bot_lead_add_${lead.id}")
                                            ) {
                                                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (alreadyAdded) "Added" else "Add Lead", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { runCatching { uriHandler.openUri(lead.officialWebsite) } },
                                                border = BorderStroke(1.dp, PhotonicsGreen.copy(alpha = 0.6f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PhotonicsGreen),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open ${lead.organization} portal", modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Portal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = IlluminatedConnectRepository.COPYRIGHT_LINE,
                            color = NeutralTextSubtle,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }
    }
}

private fun copyTextToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied $label to clipboard.", Toast.LENGTH_SHORT).show()
}
