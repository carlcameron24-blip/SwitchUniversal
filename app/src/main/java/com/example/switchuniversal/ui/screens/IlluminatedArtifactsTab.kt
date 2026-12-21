package com.example.switchuniversal.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class IlluminatedArtifact(
    val id: String,
    val assetName: String,
    val mimeType: String,
    val title: String,
    val subtitle: String,
    val tag: String,
    val icon: ImageVector,
    val accent: Color
)

private val illuminatedArtifacts = listOf(
    IlluminatedArtifact(
        id = "n8n",
        assetName = "IlluminatedConnect_60Bot_Orchestrator.json",
        mimeType = "application/json",
        title = "n8n 60-Bot Orchestrator Workflow",
        subtitle = "All 60 named bots, 6-squad keyword routing, Zero-Cost Budget Guard, Gemini Flash Free Tier, Chatwoot & optional Qdrant hook.",
        tag = "MODULE 1 • JSON",
        icon = Icons.Default.AccountTree,
        accent = ElectricCyan
    ),
    IlluminatedArtifact(
        id = "sol",
        assetName = "IlluminatedMasterProtocol.sol",
        mimeType = "text/plain",
        title = "IlluminatedMasterProtocol.sol",
        subtitle = "Conceptual Solidity revenue-split contract (55% Host / 15% Courier / 10% Installer / 20% Treasury) + 5 Treasury streams.",
        tag = "SMART CONTRACT",
        icon = Icons.Default.VerifiedUser,
        accent = QuantumGold
    ),
    IlluminatedArtifact(
        id = "grant",
        assetName = "TIA_SEDFA_Grant_Application.md",
        mimeType = "text/markdown",
        title = "TIA / SEDFA Grant Proposal Draft",
        subtitle = "South African innovation & youth-employment grant draft anchored in Mount Edgecombe / Blackburn / Durban with compliance checklist.",
        tag = "MODULE 3 • GRANT",
        icon = Icons.Default.Description,
        accent = PhotonicsGreen
    ),
    IlluminatedArtifact(
        id = "flyers",
        assetName = "KZN_Sales_Flyers_EN_zu.html",
        mimeType = "text/html",
        title = "KZN Print-Ready Sales Flyers (EN / isiZulu)",
        subtitle = "3 print-ready A4/A5 dual-language flyers for local shops, homeowners, and youth job seekers / certified installers.",
        tag = "MODULE 4 • PRINT",
        icon = Icons.Default.Print,
        accent = ElectricCyan
    )
)

@Composable
internal fun IlluminatedArtifactsTab() {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var pendingExport by remember { mutableStateOf<IlluminatedArtifact?>(null) }
    var statusBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var previewTitle by remember { mutableStateOf<String?>(null) }
    var previewText by remember { mutableStateOf<String?>(null) }

    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val artifact = pendingExport ?: return@rememberLauncherForActivityResult
        pendingExport = null
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.assets.open("illuminated_connect/${artifact.assetName}").use { input ->
                        val out = context.contentResolver.openOutputStream(uri)
                            ?: error("Could not open destination file.")
                        out.use { input.copyTo(it) }
                    }
                }
            }
            statusBanner = if (result.isSuccess) {
                true to "Saved ${artifact.assetName}"
            } else {
                false to "Save failed: ${result.exceptionOrNull()?.localizedMessage ?: "unknown error"}"
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("illuminated_artifacts_tab")
    ) {
        item {
            Surface(
                color = QuantumNavyCard.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "All 4 generated production blueprint files are bundled offline inside this app. Preview, copy, or save directly to your device or Drive with zero extra permissions. They are also stored in public/illuminated_connect/.",
                    color = NeutralTextMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        statusBanner?.let { (ok, msg) ->
            item {
                Surface(
                    color = (if (ok) PhotonicsGreen else QuantumGold).copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, if (ok) PhotonicsGreen else QuantumGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        color = if (ok) PhotonicsGreen else QuantumGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        items(illuminatedArtifacts, key = { it.id }) { artifact ->
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface.copy(alpha = 0.9f)),
                border = BorderStroke(1.dp, artifact.accent.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("illuminated_artifact_${artifact.id}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                            Icon(artifact.icon, contentDescription = null, tint = artifact.accent, modifier = Modifier.size(20.dp))
                            Text(
                                text = artifact.title,
                                color = NeutralTextWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = artifact.accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = artifact.tag,
                                color = artifact.accent,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = artifact.subtitle,
                        color = NeutralTextMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Text(
                        text = artifact.assetName,
                        color = ElectricCyan,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val text = withContext(Dispatchers.IO) {
                                        runCatching {
                                            context.assets.open("illuminated_connect/${artifact.assetName}")
                                                .bufferedReader().use { it.readText() }
                                        }.getOrNull()
                                    }
                                    if (text != null) {
                                        previewTitle = artifact.assetName
                                        previewText = if (text.length > 6000) text.take(6000) + "\n\n... [truncated in preview — use Save File for full file]" else text
                                    } else {
                                        statusBanner = false to "Unable to open ${artifact.assetName}"
                                    }
                                }
                            },
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Preview", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    val text = withContext(Dispatchers.IO) {
                                        runCatching {
                                            context.assets.open("illuminated_connect/${artifact.assetName}")
                                                .bufferedReader().use { it.readText() }
                                        }.getOrNull()
                                    }
                                    if (text != null) {
                                        clipboard.setText(AnnotatedString(text))
                                        statusBanner = true to "Copied ${artifact.assetName} to clipboard"
                                    } else {
                                        statusBanner = false to "Unable to copy ${artifact.assetName}"
                                    }
                                }
                            },
                            border = BorderStroke(1.dp, QuantumNavyBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NeutralTextWhite),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                pendingExport = artifact
                                saveLauncher.launch(artifact.assetName)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }

    if (previewText != null && previewTitle != null) {
        Dialog(onDismissRequest = { previewText = null; previewTitle = null }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                border = BorderStroke(1.dp, ElectricCyan),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = previewTitle ?: "",
                            color = ElectricCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { previewText = null; previewTitle = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close preview", tint = NeutralTextMuted)
                        }
                    }
                    HorizontalDivider(color = QuantumNavyBorder)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                        item {
                            Text(
                                text = previewText ?: "",
                                color = NeutralTextWhite,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}
