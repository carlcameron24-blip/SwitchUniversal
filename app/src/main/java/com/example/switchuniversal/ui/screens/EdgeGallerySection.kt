package com.example.switchuniversal.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.ai.EdgeGalleryEngine
import com.example.switchuniversal.data.repository.BrandFilmRepository
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.PhotonicsGreen
import com.example.ui.theme.QuantumGold
import com.example.ui.theme.QuantumNavySurface

/**
 * Modular Google AI Edge Gallery, EmbeddingGemma 2 Video Moment Finder,
 * Decision Lab v2 (4 presets), FunctionGemma 270M router & EmbeddingGemma-Biomed 270M
 * safety gate rendered inside V60MasterTab.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */
fun LazyListScope.edgeGalleryItems() {
    item(key = "edge_gallery_hub_card") {
        EdgeGalleryInteractiveCard()
    }
}

@Composable
private fun EdgeGalleryInteractiveCard() {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var mrlDim by remember { mutableIntStateOf(256) }
    var selectedPreset by remember { mutableStateOf(EdgeGalleryEngine.DecisionPreset.CRM_LEAD_QUALIFY) }
    var decisionInput by remember { mutableStateOf(selectedPreset.sampleContext) }
    var decisionSummary by remember { mutableStateOf("Select a preset and evaluate, or route via FunctionGemma 270M.") }

    val hits = remember(query, mrlDim) { EdgeGalleryEngine.searchBrandFilmMoments(query, mrlDim).take(3) }
    val savings = EdgeGalleryEngine.storageSavingsPct(mrlDim)

    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
        modifier = Modifier.fillMaxWidth().testTag("edge_gallery_hub_card")
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Google AI Edge Gallery, Decision Lab & Biomed 270M",
                color = ElectricCyan,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
            Text(
                "8 Edge tools • ${EdgeGalleryEngine.models.size} models (WEIGHTS_NOT_BUNDLED) • ${EdgeGalleryEngine.BIOMED_SAFETY_POLICY}",
                fontSize = 10.sp,
                color = QuantumGold
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Find video moment (e.g. five official, partners, AI)", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("edge_moment_query_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EdgeGalleryEngine.mrlDimensions.forEach { dim ->
                    FilterChip(
                        selected = dim == mrlDim,
                        onClick = { mrlDim = dim },
                        label = { Text("MRL ${dim}d", fontSize = 10.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("edge_mrl_chip_$dim")
                    )
                }
            }
            Text(
                "MRL index footprint saving vs 768d: $savings% • ${EdgeGalleryEngine.VECTOR_ENGINE_MODE}",
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                color = PhotonicsGreen
            )

            hits.forEach { hit ->
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "${hit.chapterLabel} • ${BrandFilmRepository.formatTime(hit.startSec)}–${BrandFilmRepository.formatTime(hit.endSec)} (sim ${"%.2f".format(hit.similarity)})",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = ElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(hit.headline, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            HorizontalDivider(color = ElectricCyan.copy(alpha = 0.2f), thickness = 0.5.dp)
            Text(
                "Decision Lab Presets & FunctionGemma 270M Router",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = QuantumGold
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                EdgeGalleryEngine.DecisionPreset.entries.forEach { preset ->
                    FilterChip(
                        selected = preset == selectedPreset,
                        onClick = {
                            selectedPreset = preset
                            decisionInput = preset.sampleContext
                            decisionSummary = "${preset.title} [${preset.targetModel}]: ${preset.description}"
                        },
                        label = { Text(preset.shortLabel, fontSize = 10.sp) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("edge_preset_chip_${preset.name}")
                    )
                }
            }

            OutlinedTextField(
                value = decisionInput,
                onValueChange = { decisionInput = it },
                label = { Text("Decision Lab / FunctionGemma prompt", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth().testTag("edge_decision_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val res = EdgeGalleryEngine.evaluateDecisionLab(
                            schema = selectedPreset.schema,
                            contextText = decisionInput,
                            hasHttpsPortal = decisionInput.contains("https://"),
                            consentGiven = false,
                            escrowCleared = false
                        )
                        val biomedNote = if (selectedPreset == EdgeGalleryEngine.DecisionPreset.BIOMED_CLINIC_ROUTING) {
                            " | ${EdgeGalleryEngine.checkBiomedSafety(decisionInput).message}"
                        } else ""
                        decisionSummary = "${selectedPreset.schema}: score ${res.score} (${res.band})$biomedNote"
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("edge_evaluate_decision_button")
                ) {
                    Text("Evaluate Decision", fontSize = 10.sp)
                }
                OutlinedButton(
                    onClick = {
                        val route = EdgeGalleryEngine.routeFunctionCall(decisionInput)
                        decisionSummary = "[${route.routerModel} → ${route.selectedTool}] ${route.summary}"
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("edge_route_function_button")
                ) {
                    Text("Route 270M Tool", fontSize = 10.sp, color = ElectricCyan)
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, QuantumGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().testTag("edge_decision_result_banner")
            ) {
                Text(
                    decisionSummary,
                    fontSize = 10.sp,
                    color = PhotonicsGreen,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(8.dp)
                )
            }

            HorizontalDivider(color = ElectricCyan.copy(alpha = 0.2f), thickness = 0.5.dp)
            Text("6 Edge Model Adapters (${EdgeGalleryEngine.WEIGHTS_STATUS})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = QuantumGold)
            EdgeGalleryEngine.models.forEach { model ->
                Text(
                    "• ${model.name} (${model.approxParams}, ~${model.approxFootprintMb} MB) [${model.weightsStatus}]",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/google-ai-edge/gallery")))
                    }.onFailure {
                        Toast.makeText(context, "Unable to open Google AI Edge Gallery source.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("edge_open_gallery_source_button")
            ) {
                Text("Open Official Google AI Edge Gallery", fontSize = 11.sp, color = ElectricCyan)
            }
        }
    }
}
