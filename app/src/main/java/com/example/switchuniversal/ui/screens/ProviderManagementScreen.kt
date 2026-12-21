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
import com.example.switchuniversal.data.model.Provider
import com.example.switchuniversal.data.model.ProviderOffer
import com.example.switchuniversal.data.model.ProviderVerificationStatus
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderManagementScreen(
    providers: List<Provider>,
    offers: List<ProviderOffer>,
    onAddProvider: (Provider) -> Unit,
    onUpdateProviderStatus: (String, ProviderVerificationStatus, String) -> Unit,
    onDeleteProvider: (String) -> Unit,
    onAddOffer: (ProviderOffer) -> Unit,
    onDeleteOffer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Providers, 1: Offers
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf("ALL") }
    var isAddProviderDialogOpen by remember { mutableStateOf(false) }
    var isAddOfferDialogOpen by remember { mutableStateOf(false) }
    var selectedProviderForDetail by remember { mutableStateOf<Provider?>(null) }

    val filteredProviders = remember(providers, searchQuery, selectedStatusFilter) {
        providers.filter { p ->
            val matchesStatus = selectedStatusFilter == "ALL" || p.verificationStatus.name == selectedStatusFilter
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                p.companyName.contains(q, ignoreCase = true) ||
                p.country.contains(q, ignoreCase = true) ||
                p.serviceCategories.contains(q, ignoreCase = true) ||
                p.coverageAreas.contains(q, ignoreCase = true)
            matchesStatus && matchesQuery
        }
    }

    val filteredOffers = remember(offers, searchQuery) {
        offers.filter { o ->
            val q = searchQuery.trim()
            q.isEmpty() ||
                o.title.contains(q, ignoreCase = true) ||
                o.providerName.contains(q, ignoreCase = true) ||
                o.category.contains(q, ignoreCase = true)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("provider_management_screen"),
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
                    // Title Bar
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
                                    .background(PhotonicsGreen)
                            )
                            Text(
                                text = "Provider Network & Verification",
                                color = NeutralTextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        // Verified Count Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(PhotonicsGreen.copy(alpha = 0.15f))
                                .border(1.dp, PhotonicsGreen.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${providers.count { it.verificationStatus == ProviderVerificationStatus.VERIFIED }} Verified",
                                color = PhotonicsGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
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
                            text = { Text("Providers (${filteredProviders.size})", fontSize = 12.sp) },
                            modifier = Modifier.testTag("tab_providers")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Catalog Offers (${filteredOffers.size})", fontSize = 12.sp) },
                            modifier = Modifier.testTag("tab_provider_offers")
                        )
                    }

                    // Search Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("provider_search_input"),
                        placeholder = {
                            Text(
                                if (selectedTab == 0) "Search provider name, country, coverage..." else "Search offers...",
                                color = NeutralTextSubtle,
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = NeutralTextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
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

                    // Status Filters for Providers
                    if (selectedTab == 0) {
                        val statusList = listOf(
                            "ALL" to "All Statuses",
                            "VERIFIED" to "Verified",
                            "IN_REVIEW" to "In Review",
                            "UNVERIFIED" to "Unverified",
                            "REJECTED" to "Rejected"
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(statusList) { (key, label) ->
                                val isSelected = selectedStatusFilter == key
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedStatusFilter = key },
                                    label = { Text(label, fontSize = 10.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricCyan,
                                        selectedLabelColor = Color.Black,
                                        containerColor = QuantumNavyDark,
                                        labelColor = NeutralTextMuted
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.testTag("provider_filter_$key")
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    if (selectedTab == 0) isAddProviderDialogOpen = true else isAddOfferDialogOpen = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black) },
                text = {
                    Text(
                        if (selectedTab == 0) "Register Provider" else "Add Verified Offer",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                },
                containerColor = ElectricCyan,
                modifier = Modifier
                    .padding(bottom = 76.dp)
                    .testTag("add_provider_fab")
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
                // Providers List
                if (filteredProviders.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No providers match your filter criteria.", color = NeutralTextMuted, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(filteredProviders, key = { it.id }) { provider ->
                        ProviderCard(
                            provider = provider,
                            onSelectDetail = { selectedProviderForDetail = provider },
                            onUpdateStatus = { status ->
                                onUpdateProviderStatus(provider.id, status, "2026-12-02")
                            },
                            onDelete = { onDeleteProvider(provider.id) }
                        )
                    }
                }
            } else {
                // Offers List
                if (filteredOffers.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No provider offers found.", color = NeutralTextMuted, fontSize = 13.sp)
                        }
                    }
                } else {
                    items(filteredOffers, key = { it.id }) { offer ->
                        OfferCard(
                            offer = offer,
                            onDelete = { onDeleteOffer(offer.id) }
                        )
                    }
                }
            }

            item {
                GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
            }
        }
    }

    // Detail Modal for Provider
    selectedProviderForDetail?.let { provider ->
        ProviderDetailDialog(
            provider = provider,
            onDismiss = { selectedProviderForDetail = null },
            onUpdateStatus = { newStatus ->
                onUpdateProviderStatus(provider.id, newStatus, "2026-12-02")
                selectedProviderForDetail = null
            }
        )
    }

    // Add Provider Dialog
    if (isAddProviderDialogOpen) {
        AddProviderDialog(
            onDismiss = { isAddProviderDialogOpen = false },
            onConfirm = { provider ->
                onAddProvider(provider)
                isAddProviderDialogOpen = false
            }
        )
    }

    // Add Offer Dialog
    if (isAddOfferDialogOpen) {
        AddOfferDialog(
            providers = providers,
            onDismiss = { isAddOfferDialogOpen = false },
            onConfirm = { offer ->
                onAddOffer(offer)
                isAddOfferDialogOpen = false
            }
        )
    }
}

@Composable
private fun ProviderCard(
    provider: Provider,
    onSelectDetail: () -> Unit,
    onUpdateStatus: (ProviderVerificationStatus) -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = Color(provider.verificationStatus.colorCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onSelectDetail() }
            .testTag("provider_item_${provider.id}"),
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
                    Text(
                        text = provider.companyName,
                        color = NeutralTextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "${provider.country} • ${provider.serviceCategories}",
                        color = NeutralTextMuted,
                        fontSize = 11.sp
                    )
                }

                // Verification Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .border(1.dp, statusColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = provider.verificationStatus.label,
                        color = statusColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = "Coverage: ${provider.coverageAreas}",
                color = ElectricCyan,
                fontSize = 11.sp
            )

            Text(
                text = "Evidence: ${provider.verificationEvidence}",
                color = NeutralTextSubtle,
                fontSize = 10.sp,
                maxLines = 2
            )

            HorizontalDivider(color = QuantumNavyBorder, thickness = 0.5.dp)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Verified: ${provider.lastVerifiedDate}",
                    color = NeutralTextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (provider.verificationStatus != ProviderVerificationStatus.VERIFIED) {
                        OutlinedButton(
                            onClick = { onUpdateStatus(ProviderVerificationStatus.VERIFIED) },
                            modifier = Modifier.height(28.dp),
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
private fun OfferCard(
    offer: ProviderOffer,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .testTag("offer_item_${offer.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, QuantumNavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(offer.title, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(offer.providerName, color = NeutralTextMuted, fontSize = 11.sp)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(PhotonicsGreen.copy(alpha = 0.15f))
                        .border(1.dp, PhotonicsGreen.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(offer.verificationBadge, color = PhotonicsGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "R${"%,.0f".format(offer.monthlyPriceZar)}/mo",
                    color = ElectricCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(offer.speedOrAllowance, color = NeutralTextWhite, fontSize = 11.sp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Contract: ${if (offer.contractLengthMonths == 0) "Month-to-Month" else "${offer.contractLengthMonths} Months"}", color = NeutralTextSubtle, fontSize = 10.sp)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = NeutralTextSubtle, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ProviderDetailDialog(
    provider: Provider,
    onDismiss: () -> Unit,
    onUpdateStatus: (ProviderVerificationStatus) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
                .testTag("provider_detail_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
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
                    Text(provider.companyName, color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                Text("Country: ${provider.country}", color = NeutralTextWhite, fontSize = 12.sp)
                Text("Website: ${provider.website}", color = ElectricCyan, fontSize = 12.sp)
                Text("Contact: ${provider.contactEmail} • ${provider.contactPhone}", color = NeutralTextSubtle, fontSize = 11.sp)
                Text("Coverage Areas: ${provider.coverageAreas}", color = NeutralTextWhite, fontSize = 11.sp)
                Text("Verification Evidence: ${provider.verificationEvidence}", color = QuantumGold, fontSize = 11.sp)
                Text("Review History: ${provider.reviewHistoryNotes}", color = NeutralTextSubtle, fontSize = 11.sp)

                Text("Change Verification Status:", color = NeutralTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ProviderVerificationStatus.values().forEach { st ->
                        val isCurrent = provider.verificationStatus == st
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isCurrent) Color(st.colorCode) else QuantumNavyDark)
                                .clickable { onUpdateStatus(st) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(st.name.take(4), color = if (isCurrent) Color.Black else NeutralTextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddProviderDialog(
    onDismiss: () -> Unit,
    onConfirm: (Provider) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("South Africa") }
    var categories by remember { mutableStateOf("Internet, Mobile") }
    var website by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var coverage by remember { mutableStateOf("National") }
    var evidence by remember { mutableStateOf("Commercial Chamber Registration Verified") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("add_provider_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Register Provider", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Company Name *", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_provider_name"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country (Worldwide Rover 195 Markets)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val quickPicks = listOf(
                        "🇿🇦 ZA" to "South Africa",
                        "🇺🇸 US" to "United States",
                        "🇬🇧 GB" to "United Kingdom",
                        "🇦🇺 AU" to "Australia",
                        "🇨🇦 CA" to "Canada",
                        "🇩🇪 DE" to "Germany",
                        "🇯🇵 JP" to "Japan",
                        "🇮🇳 IN" to "India",
                        "🇧🇷 BR" to "Brazil",
                        "🇳🇬 NG" to "Nigeria",
                        "🇰🇪 KE" to "Kenya",
                        "🇦🇪 AE" to "United Arab Emirates"
                    )
                    items(quickPicks) { (badge, name) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (country == name) ElectricCyan else QuantumNavyDark)
                                .clickable { country = name }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                badge,
                                fontSize = 9.sp,
                                color = if (country == name) Color.Black else NeutralTextMuted,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = categories,
                    onValueChange = { categories = it },
                    label = { Text("Categories (e.g. Internet, Mobile, Utilities)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = website,
                    onValueChange = { website = it },
                    label = { Text("Website", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Contact Email", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = coverage,
                    onValueChange = { coverage = it },
                    label = { Text("Coverage Areas", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = NeutralTextMuted)
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onConfirm(
                                    Provider(
                                        companyName = name.trim(),
                                        country = country.trim(),
                                        serviceCategories = categories.trim(),
                                        website = website.trim(),
                                        contactEmail = email.trim(),
                                        coverageAreas = coverage.trim(),
                                        verificationEvidence = evidence.trim(),
                                        verificationStatus = ProviderVerificationStatus.IN_REVIEW
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("save_provider_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                    ) {
                        Text("Submit", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddOfferDialog(
    providers: List<Provider>,
    onDismiss: () -> Unit,
    onConfirm: (ProviderOffer) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedProviderId by remember { mutableStateOf(providers.firstOrNull()?.id ?: "") }
    var category by remember { mutableStateOf("Internet") }
    var priceText by remember { mutableStateOf("899") }
    var speedText by remember { mutableStateOf("500 Mbps / Unlimited") }
    var contractMonthsText by remember { mutableStateOf("0") }

    val currentProvider = providers.find { it.id == selectedProviderId }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().padding(8.dp).testTag("add_offer_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, ElectricCyan)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Add Provider Offer", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Offer Title *", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("input_offer_title"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Monthly Price (ZAR) *", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = speedText,
                    onValueChange = { speedText = it },
                    label = { Text("Speed / Allowance", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel", color = NeutralTextMuted)
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onConfirm(
                                    ProviderOffer(
                                        providerId = selectedProviderId,
                                        providerName = currentProvider?.companyName ?: "Provider",
                                        title = title.trim(),
                                        category = category,
                                        monthlyPriceZar = priceText.toDoubleOrNull() ?: 0.0,
                                        speedOrAllowance = speedText.trim(),
                                        contractLengthMonths = contractMonthsText.toIntOrNull() ?: 0,
                                        verificationBadge = "VERIFIED OFFER"
                                    )
                                )
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("save_offer_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan)
                    ) {
                        Text("Save Offer", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
