package com.example.switchuniversal.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.repository.GlobalCorporateProspect
import com.example.switchuniversal.data.repository.GlobalProspectRepository
import com.example.switchuniversal.data.repository.GlobalProspectStage
import com.example.ui.theme.*
import java.util.UUID

/**
 * Verified Global Corporate Partner Portals UI (POPIA / GDPR Safe)
 * Opens official corporate websites directly; never fabricates emails/phones or auto-spams.
 * © 2026 Switch Universal Connect Integrated (Pty) Ltd
 */

@Composable
fun AetherProspectsHeaderCard(
    totalCount: Int,
    appliedCount: Int,
    selectedRegion: String,
    onSelectRegion: (String) -> Unit,
    onOpenAddDialog: () -> Unit,
    onOpenLeadBots: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    text = "Official Public Corporate Portals Only ($totalCount verified orgs, $appliedCount logged): No scraped personal emails or fabricated contacts. Apply via official partner portals or obtain affirmative B2B consent (POPIA/GDPR).",
                    color = NeutralTextWhite,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("FILTER BY REGION", color = ElectricCyan, fontSize = 10.sp, fontWeight = FontWeight.Black)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onOpenLeadBots,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("prospect_run_bots_btn")
                ) {
                    Icon(Icons.Default.SmartToy, contentDescription = "Run Lead Bots", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run Bots", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenAddDialog,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("prospect_add_btn")
                ) {
                    Icon(Icons.Default.AddBusiness, contentDescription = "Add partner portal", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Portal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GlobalProspectRepository.regions) { reg ->
                FilterChip(
                    selected = selectedRegion == reg,
                    onClick = { onSelectRegion(reg) },
                    label = { Text(reg, fontSize = 10.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricCyan,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier.testTag("prospect_region_$reg")
                )
            }
        }
    }
}

@Composable
fun AetherProspectCard(
    prospect: GlobalCorporateProspect,
    onAdvanceStage: () -> Unit
) {
    val uriHandler = LocalUriHandler.current
    val stageColor = when (prospect.stage) {
        GlobalProspectStage.RESEARCHED_UNCONTACTED -> QuantumGold
        GlobalProspectStage.PORTAL_APPLICATION_SUBMITTED -> ElectricCyan
        GlobalProspectStage.ENGAGED_OPTED_IN -> PhotonicsGreen
        GlobalProspectStage.PARTNER_VERIFIED -> PhotonicsGreen
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = QuantumNavyCard),
        border = BorderStroke(1.dp, QuantumNavyBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prospect_card_${prospect.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(prospect.organization, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("${prospect.country} • ${prospect.region}", color = ElectricCyan, fontSize = 10.sp)
                }
                AetherStatusBadge(prospect.stage.label.uppercase(), stageColor)
            }

            Text(prospect.partnerPortalNote, color = NeutralTextMuted, fontSize = 10.sp, lineHeight = 14.sp)
            Text(
                text = prospect.officialWebsite,
                color = PhotonicsGreen,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            Text("Stream Fit: ${prospect.revenueStreamFit}", color = NeutralTextMuted, fontSize = 9.sp)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        runCatching { uriHandler.openUri(prospect.officialWebsite) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("prospect_open_${prospect.id}")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open ${prospect.organization} website", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Portal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onAdvanceStage,
                    border = BorderStroke(1.dp, stageColor.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = stageColor),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("prospect_stage_${prospect.id}")
                ) {
                    Text("Log Stage", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun AddProspectDialog(
    onAdd: (GlobalCorporateProspect) -> Unit,
    onDismiss: () -> Unit
) {
    var org by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("https://") }
    var note by remember { mutableStateOf("") }

    val valid = org.isNotBlank() && country.isNotBlank() && website.startsWith("https://") && website.length > 10

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = QuantumNavyCard,
        title = { Text("Add Official Corporate Portal", color = ElectricCyan, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Log only official public corporate websites (https://). Do not store unconsented personal emails.",
                    color = NeutralTextMuted,
                    fontSize = 10.sp
                )
                OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("Organization") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Official Website (https://)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Partner Portal Note") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = {
                    onAdd(
                        GlobalCorporateProspect(
                            id = "gp-${UUID.randomUUID().toString().take(8)}",
                            organization = org.trim(),
                            country = country.trim(),
                            region = "Global",
                            category = "WHOLESALE_FIBRE_ISP",
                            officialWebsite = website.trim(),
                            partnerPortalNote = note.trim().ifBlank { "Official corporate partner website" },
                            revenueStreamFit = "VNO_WHITE_LABEL_LIC"
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Save Portal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel", color = NeutralTextMuted)
            }
        }
    )
}
