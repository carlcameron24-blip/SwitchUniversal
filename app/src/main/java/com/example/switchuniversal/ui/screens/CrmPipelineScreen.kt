package com.example.switchuniversal.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.switchuniversal.data.model.CrmPipelineStage
import com.example.switchuniversal.data.model.CustomerEnquiry
import com.example.switchuniversal.data.repository.LeadBotEngine
import com.example.switchuniversal.data.repository.Phase2Repository
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrmPipelineScreen(
    enquiries: List<CustomerEnquiry>,
    onAddEnquiry: (CustomerEnquiry) -> Unit,
    onUpdateStage: (String, CrmPipelineStage) -> Unit,
    onDeleteEnquiry: (String) -> Unit,
    onExportCsv: (List<CustomerEnquiry>) -> String,
    onSyncAllLeads: ((Int) -> Unit) -> Unit = {},
    onImportBulkText: (String, Boolean, (Triple<Int, Int, Int>) -> Unit) -> Unit = { _, _, cb -> cb(Triple(0, 0, 0)) },
    onUpdateEnquiryContact: (CustomerEnquiry, String, String, String, (CustomerEnquiry) -> Unit) -> Unit = { e, _, _, _, cb -> cb(e) },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedStageFilter by remember { mutableStateOf("ALL") }
    var isAddEnquiryOpen by remember { mutableStateOf(false) }
    var isLeadBotsOpen by remember { mutableStateOf(false) }
    var selectedEnquiryDetail by remember { mutableStateOf<CustomerEnquiry?>(null) }

    val bulkFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
            val isJson = mime.contains("json") || uri.toString().lowercase().endsWith(".json")
            val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (text.isBlank()) {
                Toast.makeText(context, "Selected file is empty.", Toast.LENGTH_SHORT).show()
            } else {
                onImportBulkText(text, isJson) { (imported, dupes, invalid) ->
                    Toast.makeText(
                        context,
                        "Imported $imported • Dupes: $dupes • Non-HTTPS skipped: $invalid",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }.onFailure { err ->
            Toast.makeText(context, "Import failed: ${err.message}", Toast.LENGTH_SHORT).show()
        }
    }

    val filteredEnquiries = remember(enquiries, searchQuery, selectedStageFilter) {
        enquiries.filter { e ->
            val matchesStage = selectedStageFilter == "ALL" || e.pipelineStage.name == selectedStageFilter
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                e.customerName.contains(q, ignoreCase = true) ||
                e.email.contains(q, ignoreCase = true) ||
                e.serviceCategory.contains(q, ignoreCase = true) ||
                e.selectedOfferTitle.contains(q, ignoreCase = true) ||
                e.requirements.contains(q, ignoreCase = true)
            matchesStage && matchesQuery
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("crm_pipeline_screen"),
        containerColor = QuantumNavyDark,
        topBar = {
            Surface(
                color = QuantumNavySurface,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan)
                        )
                        Text(
                            text = "Customer CRM & Lead Pipeline",
                            color = NeutralTextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Sync All Curated Leads Button
                        Button(
                            onClick = {
                                onSyncAllLeads { added ->
                                    val msg = if (added > 0) {
                                        "Synced $added new curated leads to CRM (PENDING_CONSENT)"
                                    } else {
                                        "All ${enquiries.size} curated & customer leads are already in CRM"
                                    }
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = QuantumGold, contentColor = Color.Black),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("crm_sync_all_leads_button")
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = "Sync all curated leads to CRM", tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Sync All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Import CSV / JSON (up to 10,000 real leads)
                        Button(
                            onClick = {
                                bulkFilePicker.launch(arrayOf("text/csv", "text/comma-separated-values", "application/json", "text/plain"))
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PhotonicsGreen, contentColor = Color.Black),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("crm_import_bulk_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Import CSV or JSON leads", tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Import CSV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Worldwide Lead Bots Button
                        Button(
                            onClick = { isLeadBotsOpen = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("crm_lead_bots_button")
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = "Launch Worldwide Lead Bots", tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Lead Bots", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Export CSV Button
                        OutlinedButton(
                            onClick = {
                                onExportCsv(filteredEnquiries)
                                Toast.makeText(context, "Exported ${filteredEnquiries.size} leads to CSV (Ready for download)", Toast.LENGTH_SHORT).show()
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("crm_export_csv_button")
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = "Export CSV", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("CSV", fontSize = 10.sp, color = ElectricCyan)
                        }
                    }

                    // CRM KPI Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KpiBox(title = "Total Leads", value = enquiries.size.toString(), tint = ElectricCyan, modifier = Modifier.weight(1f))
                        KpiBox(title = "Qualified", value = enquiries.count { it.pipelineStage != CrmPipelineStage.NEW && it.pipelineStage != CrmPipelineStage.LOST }.toString(), tint = PhotonicsGreen, modifier = Modifier.weight(1f))
                        KpiBox(title = "Converted", value = enquiries.count { it.pipelineStage == CrmPipelineStage.CONVERTED }.toString(), tint = PhotonicsGreen, modifier = Modifier.weight(1f))
                    }

                    // Search input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("crm_search_input"),
                        placeholder = {
                            Text("Search customer name, email, requirement, offer...", color = NeutralTextSubtle, fontSize = 12.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = QuantumNavyDark,
                            unfocusedContainerColor = QuantumNavyDark,
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = QuantumNavyBorder,
                            focusedTextColor = NeutralTextWhite,
                            unfocusedTextColor = NeutralTextWhite
                        ),
                        singleLine = true
                    )

                    // Pipeline Stage Chips
                    val stages = listOf("ALL" to "All (${enquiries.size})") +
                        CrmPipelineStage.values().map { it.name to "${it.label} (${enquiries.count { e -> e.pipelineStage == it }})" }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(stages) { (key, label) ->
                            val isSelected = selectedStageFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStageFilter = key },
                                label = { Text(label, fontSize = 10.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = Color.Black,
                                    containerColor = QuantumNavyDark,
                                    labelColor = NeutralTextMuted
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("stage_chip_$key")
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { isAddEnquiryOpen = true },
                icon = { Icon(Icons.Default.PersonAdd, contentDescription = null, tint = Color.Black) },
                text = { Text("Capture Customer Enquiry", color = Color.Black, fontWeight = FontWeight.Bold) },
                containerColor = ElectricCyan,
                modifier = Modifier
                    .padding(bottom = 76.dp)
                    .testTag("add_enquiry_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("crm_capacity_notice_banner"),
                    color = QuantumNavySurface,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, QuantumGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Live CRM: ${enquiries.size} • Blueprint target capacity: 3,000 Commercial + 6,000 Funder/Partner = 9,000 slots (NOT live scraped leads).",
                            color = QuantumGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "All curated websites are shown below. Tap any card to add verified public email/phone or import CSV/JSON.",
                            color = NeutralTextMuted,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            if (filteredEnquiries.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No customer enquiries in this pipeline view.", color = NeutralTextMuted, fontSize = 13.sp)
                    }
                }
            } else {
                items(filteredEnquiries, key = { it.id }) { enquiry ->
                    CustomerEnquiryCard(
                        enquiry = enquiry,
                        onOpenDetail = { selectedEnquiryDetail = enquiry },
                        onNextStage = { nextStage ->
                            onUpdateStage(enquiry.id, nextStage)
                        },
                        onDelete = { onDeleteEnquiry(enquiry.id) }
                    )
                }
            }

            item {
                GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
            }
        }
    }

    // Enquiry Detail Dialog
    selectedEnquiryDetail?.let { enquiry ->
        EnquiryDetailDialog(
            enquiry = enquiry,
            onDismiss = { selectedEnquiryDetail = null },
            onUpdateStage = { st ->
                onUpdateStage(enquiry.id, st)
                selectedEnquiryDetail = null
            },
            onSaveContact = { website, email, phone, onResult ->
                onUpdateEnquiryContact(enquiry, website, email, phone) { updated ->
                    selectedEnquiryDetail = updated
                    onResult(updated)
                }
            }
        )
    }

    // Add Enquiry Dialog
    if (isAddEnquiryOpen) {
        AddEnquiryDialog(
            onDismiss = { isAddEnquiryOpen = false },
            onConfirm = { enq ->
                onAddEnquiry(enq)
                isAddEnquiryOpen = false
            }
        )
    }

    // Worldwide AI Lead Bots Dialog
    if (isLeadBotsOpen) {
        LeadBotLauncherDialog(
            existingOrganizationNames = enquiries.map { it.customerName }.toSet(),
            existingWebsites = emptySet(),
            onAddSingleLead = { draft ->
                onAddEnquiry(LeadBotEngine.toCustomerEnquiry(draft))
            },
            onAddAllLeads = { drafts ->
                drafts.forEach { draft ->
                    onAddEnquiry(LeadBotEngine.toCustomerEnquiry(draft))
                }
            },
            onDismiss = { isLeadBotsOpen = false }
        )
    }
}

@Composable
private fun KpiBox(
    title: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(QuantumNavyDark)
            .border(1.dp, tint.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Column {
            Text(title, color = NeutralTextSubtle, fontSize = 9.sp)
            Text(value, color = tint, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
private fun CustomerEnquiryCard(
    enquiry: CustomerEnquiry,
    onOpenDetail: () -> Unit,
    onNextStage: (CrmPipelineStage) -> Unit,
    onDelete: () -> Unit
) {
    val stageColor = Color(enquiry.pipelineStage.colorCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onOpenDetail() }
            .testTag("enquiry_item_${enquiry.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    val portalUrl = remember(enquiry.notes) { Phase2Repository.extractPortalUrl(enquiry.notes) }
                    Text(enquiry.customerName, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    if (!portalUrl.isNullOrBlank()) {
                        Text("Website: $portalUrl", color = ElectricCyan, fontSize = 10.sp, maxLines = 1)
                    }
                    Text(
                        text = "Email: ${enquiry.email.ifBlank { "Not yet verified — tap to enrich" }}",
                        color = if (enquiry.email.isNotBlank()) PhotonicsGreen else NeutralTextMuted,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                    Text(
                        text = "Phone: ${enquiry.phone.ifBlank { "Not yet verified — tap to enrich" }}",
                        color = if (enquiry.phone.isNotBlank()) PhotonicsGreen else NeutralTextMuted,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }

                // Pipeline Stage Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(stageColor.copy(alpha = 0.2f))
                        .border(1.dp, stageColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(enquiry.pipelineStage.label, color = stageColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Category: ${enquiry.serviceCategory}", color = ElectricCyan, fontSize = 11.sp)
                Text("Budget: R${"%,.0f".format(enquiry.budgetZar)}/mo", color = NeutralTextWhite, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }

            Text("Selected Offer: ${enquiry.selectedOfferTitle}", color = NeutralTextWhite, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Text("Requirements: ${enquiry.requirements}", color = NeutralTextSubtle, fontSize = 11.sp, maxLines = 2)

            HorizontalDivider(color = QuantumNavyBorder, thickness = 0.5.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (enquiry.consentGiven) {
                        Icon(Icons.Default.VerifiedUser, contentDescription = "Consent", tint = PhotonicsGreen, modifier = Modifier.size(12.dp))
                        Text("Consent Logged", color = PhotonicsGreen, fontSize = 9.sp)
                    } else {
                        Icon(Icons.Default.Schedule, contentDescription = "Consent Pending", tint = QuantumGold, modifier = Modifier.size(12.dp))
                        Text("Consent Pending", color = QuantumGold, fontSize = 9.sp)
                    }
                    Text("• Source: ${enquiry.leadSource}", color = NeutralTextMuted, fontSize = 9.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val next = when (enquiry.pipelineStage) {
                        CrmPipelineStage.NEW -> CrmPipelineStage.QUALIFIED
                        CrmPipelineStage.QUALIFIED -> CrmPipelineStage.CONTACTED
                        CrmPipelineStage.CONTACTED -> CrmPipelineStage.OFFER_SENT
                        CrmPipelineStage.OFFER_SENT -> CrmPipelineStage.CONVERTED
                        else -> null
                    }
                    if (next != null) {
                        OutlinedButton(
                            onClick = { onNextStage(next) },
                            modifier = Modifier.height(26.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text("Advance → ${next.label.take(6)}", fontSize = 9.sp, color = ElectricCyan)
                        }
                    }

                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = NeutralTextSubtle, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EnquiryDetailDialog(
    enquiry: CustomerEnquiry,
    onDismiss: () -> Unit,
    onUpdateStage: (CrmPipelineStage) -> Unit,
    onSaveContact: (String, String, String, (CustomerEnquiry) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val initialPortal = remember(enquiry.id, enquiry.notes) { Phase2Repository.extractPortalUrl(enquiry.notes).orEmpty() }
    var websiteInput by remember(enquiry.id, enquiry.notes) { mutableStateOf(initialPortal) }
    var emailInput by remember(enquiry.id, enquiry.email) { mutableStateOf(enquiry.email) }
    var phoneInput by remember(enquiry.id, enquiry.phone) { mutableStateOf(enquiry.phone) }
    var validationError by remember(enquiry.id) { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).testTag("enquiry_detail_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .heightIn(max = 620.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(enquiry.customerName, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                Text("Location: Postcode ${enquiry.postcode}, ${enquiry.country}", color = NeutralTextSubtle, fontSize = 11.sp)
                Text("Current Provider: ${enquiry.currentProvider}", color = NeutralTextSubtle, fontSize = 11.sp)
                Text("Follow-up: ${enquiry.followUpDate} • Consent: ${enquiry.consentTimestamp}", color = PhotonicsGreen, fontSize = 10.sp)

                if (initialPortal.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(initialPortal)))
                            }.onFailure {
                                Toast.makeText(context, "Unable to open portal URL.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("crm_open_portal_button")
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = "Open official portal", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Open Official Portal", color = ElectricCyan, fontSize = 12.sp)
                    }
                }

                HorizontalDivider(color = QuantumNavyBorder, thickness = 0.5.dp)
                Text("Verified Public Contact Enrichment", color = QuantumGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)

                OutlinedTextField(
                    value = websiteInput,
                    onValueChange = { websiteInput = it; validationError = null },
                    label = { Text("Website (https://)", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("crm_enrich_website_input"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it; validationError = null },
                    label = { Text("Public Corporate Email", fontSize = 11.sp) },
                    placeholder = { Text("info@company.example", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("crm_enrich_email_input"),
                    singleLine = true
                )
                OutlinedTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it; validationError = null },
                    label = { Text("Public Business Phone", fontSize = 11.sp) },
                    placeholder = { Text("+27 31 000 0000", fontSize = 11.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("crm_enrich_phone_input"),
                    singleLine = true
                )

                if (!validationError.isNullOrBlank()) {
                    Text(validationError.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                }

                Button(
                    onClick = {
                        runCatching {
                            Phase2Repository.applyContactEnrichment(enquiry, websiteInput, emailInput, phoneInput)
                        }.onSuccess {
                            validationError = null
                            onSaveContact(websiteInput, emailInput, phoneInput) {
                                Toast.makeText(context, "Verified contact saved (PENDING_CONSENT preserved).", Toast.LENGTH_SHORT).show()
                            }
                        }.onFailure { err ->
                            validationError = err.message ?: "Invalid contact details."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PhotonicsGreen, contentColor = Color.Black),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("crm_save_contact_button")
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Save verified contact", tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Verified Contact", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Text("Notes: ${enquiry.notes}", color = QuantumGold, fontSize = 10.sp, maxLines = 2)
                Text("Update Pipeline Stage:", color = NeutralTextMuted, fontSize = 11.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(CrmPipelineStage.values()) { st ->
                        val isCurrent = enquiry.pipelineStage == st
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isCurrent) Color(st.colorCode) else QuantumNavyDark)
                                .clickable { onUpdateStage(st) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(st.label, color = if (isCurrent) Color.Black else NeutralTextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddEnquiryDialog(
    onDismiss: () -> Unit,
    onConfirm: (CustomerEnquiry) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var postcode by remember { mutableStateOf("4068") }
    var category by remember { mutableStateOf("Fibre / Internet") }
    var currentProvider by remember { mutableStateOf("Legacy Telco") }
    var budgetText by remember { mutableStateOf("999") }
    var requirements by remember { mutableStateOf("Dual-bonded failover (<4.2ms SLA)") }
    var selectedOffer by remember { mutableStateOf("SwitchWAN™ 1000 Mbps Home Ultra Symmetrical") }
    var leadSource by remember { mutableStateOf("Website Comparison") }
    var consent by remember { mutableStateOf(true) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).testTag("add_enquiry_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Capture Customer Enquiry", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Customer Name *", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_enquiry_name"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address *", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Telephone Number", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = requirements,
                    onValueChange = { requirements = it },
                    label = { Text("Customer Requirements", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Checkbox(checked = consent, onCheckedChange = { consent = it })
                    Text("Customer consented to data processing & switching advisory", color = NeutralTextWhite, fontSize = 11.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = NeutralTextMuted)
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onConfirm(
                                    CustomerEnquiry(
                                        customerName = name.trim(),
                                        email = email.trim(),
                                        phone = phone.trim(),
                                        postcode = postcode.trim(),
                                        serviceCategory = category.trim(),
                                        currentProvider = currentProvider.trim(),
                                        budgetZar = budgetText.toDoubleOrNull() ?: 0.0,
                                        requirements = requirements.trim(),
                                        selectedOfferTitle = selectedOffer.trim(),
                                        leadSource = leadSource,
                                        consentGiven = consent,
                                        pipelineStage = CrmPipelineStage.NEW
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("save_enquiry_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                    ) {
                        Text("Save Lead", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
