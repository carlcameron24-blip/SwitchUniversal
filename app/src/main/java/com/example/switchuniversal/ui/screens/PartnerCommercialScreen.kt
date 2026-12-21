package com.example.switchuniversal.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnerCommercialScreen(
    partners: List<Partner>,
    commissions: List<CommissionRecord>,
    onAddPartner: (Partner) -> Unit,
    onUpdatePartnerStatus: (String, PartnerAgreementStatus) -> Unit,
    onDeletePartner: (String) -> Unit,
    onAddCommission: (CommissionRecord) -> Unit,
    onUpdateCommissionStatus: (String, CommissionStatus, String, String) -> Unit,
    onDeleteCommission: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Partners, 1: Commissions
    var searchQuery by remember { mutableStateOf("") }
    var isAddPartnerOpen by remember { mutableStateOf(false) }
    var isAddCommissionOpen by remember { mutableStateOf(false) }

    val filteredPartners = remember(partners, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) partners else {
            partners.filter { p ->
                p.businessName.contains(q, ignoreCase = true) ||
                p.contactPerson.contains(q, ignoreCase = true) ||
                p.referralCode.contains(q, ignoreCase = true)
            }
        }
    }

    val filteredCommissions = remember(commissions, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) commissions else {
            commissions.filter { c ->
                c.partnerName.contains(q, ignoreCase = true) ||
                c.dealTitle.contains(q, ignoreCase = true) ||
                c.payoutRef.contains(q, ignoreCase = true)
            }
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("partner_commercial_screen"),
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(QuantumGold)
                            )
                            Text(
                                text = "Partners & Commercial Engine",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        // Active Partner Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(QuantumGold.copy(alpha = 0.15f))
                                .border(1.dp, QuantumGold.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${partners.count { it.agreementStatus == PartnerAgreementStatus.APPROVED }} Active Partners",
                                color = QuantumGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Commercial Summary KPI Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val totalPayable = commissions.filter { it.status == CommissionStatus.APPROVED || it.status == CommissionStatus.PAYABLE }.sumOf { it.calculatedCommissionZar }
                        val totalPaid = commissions.filter { it.status == CommissionStatus.PAID }.sumOf { it.calculatedCommissionZar }

                        SummaryKpi(title = "Total Partners", value = partners.size.toString(), tint = ElectricCyan, modifier = Modifier.weight(1f))
                        SummaryKpi(title = "Commissions Due", value = "R${"%,.0f".format(totalPayable)}", tint = QuantumGold, modifier = Modifier.weight(1f))
                        SummaryKpi(title = "Paid Payouts", value = "R${"%,.0f".format(totalPaid)}", tint = PhotonicsGreen, modifier = Modifier.weight(1f))
                    }

                    // Navigation Tabs
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = QuantumNavyDark,
                        contentColor = ElectricCyan,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = ElectricCyan
                            )
                        }
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Partners (${filteredPartners.size})", fontSize = 12.sp) },
                            modifier = Modifier.testTag("tab_partners")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Commissions (${filteredCommissions.size})", fontSize = 12.sp) },
                            modifier = Modifier.testTag("tab_commissions")
                        )
                    }

                    // Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("commercial_search_input"),
                        placeholder = {
                            Text(
                                if (selectedTab == 0) "Search partner, referral code..." else "Search deal, partner, payout ref...",
                                color = NeutralTextSubtle,
                                fontSize = 12.sp
                            )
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
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (selectedTab == 0) isAddPartnerOpen = true else isAddCommissionOpen = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black) },
                text = {
                    Text(
                        if (selectedTab == 0) "New Partner Application" else "Record Commission Deal",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                },
                containerColor = ElectricCyan,
                modifier = Modifier
                    .padding(bottom = 76.dp)
                    .testTag("commercial_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            if (selectedTab == 0) {
                if (filteredPartners.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No partners registered yet.", color = NeutralTextMuted, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(filteredPartners, key = { it.id }) { partner ->
                        PartnerCard(
                            partner = partner,
                            onApprove = { onUpdatePartnerStatus(partner.id, PartnerAgreementStatus.APPROVED) },
                            onReject = { onUpdatePartnerStatus(partner.id, PartnerAgreementStatus.REJECTED) },
                            onDelete = { onDeletePartner(partner.id) }
                        )
                    }
                }
            } else {
                if (filteredCommissions.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No commission transactions recorded.", color = NeutralTextMuted, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(filteredCommissions, key = { it.id }) { comm ->
                        CommissionCard(
                            commission = comm,
                            onUpdateStatus = { nextStatus ->
                                onUpdateCommissionStatus(comm.id, nextStatus, "Commercial Finance", "2026-12-02")
                            },
                            onDelete = { onDeleteCommission(comm.id) }
                        )
                    }
                }
            }

            item {
                GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
            }
        }
    }

    // Add Partner Dialog
    if (isAddPartnerOpen) {
        AddPartnerDialog(
            onDismiss = { isAddPartnerOpen = false },
            onConfirm = { p ->
                onAddPartner(p)
                isAddPartnerOpen = false
            }
        )
    }

    // Add Commission Dialog
    if (isAddCommissionOpen) {
        AddCommissionDialog(
            partners = partners,
            onDismiss = { isAddCommissionOpen = false },
            onConfirm = { c ->
                onAddCommission(c)
                isAddCommissionOpen = false
            }
        )
    }
}

@Composable
private fun SummaryKpi(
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
            Text(value, color = tint, fontWeight = FontWeight.Bold, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
private fun PartnerCard(
    partner: Partner,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = Color(partner.agreementStatus.colorCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("partner_item_${partner.id}"),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(partner.businessName, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("${partner.partnerType.label} • ${partner.country}", color = NeutralTextMuted, fontSize = 11.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .border(1.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(partner.agreementStatus.label, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Agreed Schedule: ${partner.commissionScheduleRatePct}%", color = ElectricCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text("Referral Code: ${partner.referralCode}", color = NeutralTextWhite, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total Referrals: ${partner.totalReferralsCount}", color = NeutralTextSubtle, fontSize = 11.sp)
                Text("Contract: ${partner.contractRecordRef}", color = NeutralTextSubtle, fontSize = 10.sp)
            }

            HorizontalDivider(color = QuantumNavyBorder, thickness = 0.5.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Contact: ${partner.contactPerson} (${partner.contactEmail})", color = NeutralTextMuted, fontSize = 10.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (partner.agreementStatus != PartnerAgreementStatus.APPROVED) {
                        OutlinedButton(
                            onClick = onApprove,
                            modifier = Modifier.height(26.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Approve", fontSize = 10.sp, color = PhotonicsGreen)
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
private fun CommissionCard(
    commission: CommissionRecord,
    onUpdateStatus: (CommissionStatus) -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = Color(commission.status.colorCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("commission_item_${commission.id}"),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(commission.dealTitle, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("Partner: ${commission.partnerName}", color = NeutralTextMuted, fontSize = 11.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .border(1.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(commission.status.label, color = statusColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Deal: R${"%,.2f".format(commission.dealAmountZar)} (${commission.commissionRatePct}%)", color = NeutralTextSubtle, fontSize = 11.sp)
                Text(
                    text = "Commission: R${"%,.2f".format(commission.calculatedCommissionZar)}",
                    color = ElectricCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Text("Payout Ref: ${commission.payoutRef} • Approved by: ${commission.approvedBy}", color = NeutralTextMuted, fontSize = 10.sp)

            HorizontalDivider(color = QuantumNavyBorder, thickness = 0.5.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Approved: ${commission.approvalDate}", color = NeutralTextSubtle, fontSize = 10.sp)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (commission.status == CommissionStatus.PENDING) {
                        OutlinedButton(
                            onClick = { onUpdateStatus(CommissionStatus.APPROVED) },
                            modifier = Modifier.height(26.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text("Approve Deal", fontSize = 9.sp, color = PhotonicsGreen)
                        }
                    } else if (commission.status == CommissionStatus.APPROVED) {
                        OutlinedButton(
                            onClick = { onUpdateStatus(CommissionStatus.PAID) },
                            modifier = Modifier.height(26.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text("Mark Paid", fontSize = 9.sp, color = ElectricCyan)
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
private fun AddPartnerDialog(
    onDismiss: () -> Unit,
    onConfirm: (Partner) -> Unit
) {
    var businessName by remember { mutableStateOf("") }
    var partnerType by remember { mutableStateOf(PartnerType.RESELLER) }
    var contactPerson by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var ratePctText by remember { mutableStateOf("12.5") }
    var referralCode by remember { mutableStateOf("SW-PARTNER-${System.currentTimeMillis().toString().takeLast(4)}") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).testTag("add_partner_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Partner Application", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it },
                    label = { Text("Business / Company Name *", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_partner_business"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = contactPerson,
                    onValueChange = { contactPerson = it },
                    label = { Text("Contact Person", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = ratePctText,
                    onValueChange = { ratePctText = it },
                    label = { Text("Agreed Commission Rate % (Contract Terms)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = NeutralTextMuted)
                    }
                    Button(
                        onClick = {
                            if (businessName.isNotBlank()) {
                                onConfirm(
                                    Partner(
                                        businessName = businessName.trim(),
                                        partnerType = partnerType,
                                        contactPerson = contactPerson.trim(),
                                        contactEmail = email.trim(),
                                        contactPhone = phone.trim(),
                                        commissionScheduleRatePct = ratePctText.toDoubleOrNull() ?: 10.0,
                                        referralCode = referralCode,
                                        agreementStatus = PartnerAgreementStatus.UNDER_REVIEW
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("save_partner_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                    ) {
                        Text("Submit Application", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddCommissionDialog(
    partners: List<Partner>,
    onDismiss: () -> Unit,
    onConfirm: (CommissionRecord) -> Unit
) {
    var dealTitle by remember { mutableStateOf("SwitchWAN™ 1000 Mbps Fiber Deal") }
    var selectedPartnerId by remember { mutableStateOf(partners.firstOrNull()?.id ?: "") }
    var dealAmountText by remember { mutableStateOf("989.0") }

    val currentPartner = partners.find { it.id == selectedPartnerId }
    val commissionRate = currentPartner?.commissionScheduleRatePct ?: 12.5

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).testTag("add_commission_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Record Commercial Commission", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = dealTitle,
                    onValueChange = { dealTitle = it },
                    label = { Text("Deal Title *", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_commission_deal"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = dealAmountText,
                    onValueChange = { dealAmountText = it },
                    label = { Text("Deal Gross Amount (ZAR) *", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                val dealAmt = dealAmountText.toDoubleOrNull() ?: 0.0
                val calculated = dealAmt * (commissionRate / 100.0)

                Text(
                    text = "Agreed Rate: $commissionRate% | Calculated Commission: R${"%,.2f".format(calculated)}",
                    color = ElectricCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = NeutralTextMuted)
                    }
                    Button(
                        onClick = {
                            if (dealTitle.isNotBlank() && dealAmt > 0) {
                                onConfirm(
                                    CommissionRecord(
                                        partnerId = selectedPartnerId,
                                        partnerName = currentPartner?.businessName ?: "Direct Partner",
                                        dealTitle = dealTitle.trim(),
                                        dealAmountZar = dealAmt,
                                        commissionRatePct = commissionRate,
                                        calculatedCommissionZar = calculated,
                                        status = CommissionStatus.APPROVED,
                                        approvedBy = "Commercial Ops",
                                        approvalDate = "2026-12-02"
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("save_commission_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                    ) {
                        Text("Approve Deal", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
