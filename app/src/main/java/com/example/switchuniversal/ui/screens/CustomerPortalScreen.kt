package com.example.switchuniversal.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.compose.animation.*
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.switchuniversal.data.model.*
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.switchuniversal.ui.components.GovernanceFooterNotice
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.window.Dialog
import com.example.switchuniversal.data.repository.WorldwideRoverData
import com.example.switchuniversal.ui.components.WorldwideCheckoutDialog
import com.example.switchuniversal.ui.components.OrderConfirmationDialog
import com.example.switchuniversal.ui.components.QuantumOpticBackdrop
import com.example.switchuniversal.ui.components.SwitchBrandLogoBadge
import com.example.switchuniversal.ui.viewmodel.ActiveCheckoutState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerPortalScreen(
    offers: List<ProviderOffer>,
    selectedCurrency: CurrencyRate,
    onSelectCurrency: (CurrencyRate) -> Unit,
    onSubmitEnquiry: (CustomerEnquiry) -> Unit,
    onOpenNocPortal: () -> Unit,
    orders: List<CustomerOrder> = emptyList(),
    activeCheckoutState: ActiveCheckoutState? = null,
    lastCompletedOrder: CustomerOrder? = null,
    onStartCheckout: (ProviderOffer, CurrencyRate, CountryProfile) -> Unit = { _, _, _ -> },
    onStartPlanCheckout: (PlanItem, CurrencyRate, CountryProfile) -> Unit = { _, _, _ -> },
    onSubmitOrder: (
        name: String,
        email: String,
        phone: String,
        countryCode: String,
        countryName: String,
        postalCode: String,
        address: String,
        rail: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onDismissCheckout: () -> Unit = {},
    onDismissCompletedOrder: () -> Unit = {},
    onCountryChange: (CountryProfile) -> Unit = {},
    onCurrencyChange: (CurrencyRate) -> Unit = {},
    onPaymentRailChange: (String) -> Unit = {},
    onDeleteOrder: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCountry by remember { mutableStateOf("South Africa") }
    var postalCodeSearch by remember { mutableStateOf("4068") }
    var categoryFilter by remember { mutableStateOf("All") }
    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showCountryDialog by remember { mutableStateOf(false) }
    var showUssdModal by remember { mutableStateOf(false) }
    var showEsimQrModal by remember { mutableStateOf(false) }
    var enquirySuccessMsg by remember { mutableStateOf<String?>(null) }
    var viewingReceiptOrder by remember { mutableStateOf<CustomerOrder?>(null) }

    val countries = WorldwideRoverData.countries.map { it.name }
    val categories = listOf("All", "⚡ 10 Gbps", "SwitchFibre™", "Internet", "Utilities", "Mobile", "Business")

    androidx.activity.compose.BackHandler(
        enabled = viewingReceiptOrder != null || showCountryDialog || showCurrencyDialog || showUssdModal || showEsimQrModal || selectedTab != 0
    ) {
        when {
            viewingReceiptOrder != null -> viewingReceiptOrder = null
            showCountryDialog -> showCountryDialog = false
            showCurrencyDialog -> showCurrencyDialog = false
            showUssdModal -> showUssdModal = false
            showEsimQrModal -> showEsimQrModal = false
            selectedTab != 0 -> selectedTab = 0
        }
    }

    QuantumOpticBackdrop(
        modifier = Modifier.fillMaxSize(),
        artworkRes = com.example.R.drawable.film_earth_network_1797786612694,
        artworkAlpha = 0.14f
    ) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("customer_portal_scaffold"),
        containerColor = Color.Transparent,
        topBar = {
            Surface(
                color = QuantumNavySurface.copy(alpha = 0.90f),
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SwitchBrandLogoBadge(
                                size = 44.dp,
                                showGlowHalo = true
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "SWITCH UNIVERSAL",
                                    color = NeutralTextWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = "Customer Self-Service Portal",
                                    color = ElectricCyan,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Worldwide Rover Country Switcher Button
                            val activeProfile = WorldwideRoverData.countries.find {
                                it.name.equals(selectedCountry, ignoreCase = true) || it.code.equals(selectedCountry, ignoreCase = true)
                            }
                            OutlinedButton(
                                onClick = { showCountryDialog = true },
                                modifier = Modifier.testTag("customer_country_picker_btn"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${activeProfile?.flagEmoji ?: "🌍"} ${activeProfile?.code ?: "ROVER"}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Currency Switcher Button
                            OutlinedButton(
                                onClick = { showCurrencyDialog = true },
                                modifier = Modifier.testTag("customer_currency_picker_btn"),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = QuantumGold),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${selectedCurrency.symbol} ${selectedCurrency.code}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Switch to Operations Hub Button
                            IconButton(
                                onClick = onOpenNocPortal,
                                modifier = Modifier.testTag("switch_to_noc_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Dns,
                                    contentDescription = "Switch to Operations Hub",
                                    tint = NeutralTextMuted
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = QuantumNavySurface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("customer_portal_bottom_nav")
            ) {
                val navItems = listOf(
                    Triple("Explore", Icons.Default.Search, "tab_customer_explore"),
                    Triple("My Services", Icons.Default.SignalCellularAlt, "tab_customer_services"),
                    Triple("Switch & Save", Icons.Default.ElectricBolt, "tab_customer_switch"),
                    Triple("SwitchGPT", Icons.Default.Psychology, "tab_customer_ai"),
                    Triple("Support", Icons.Default.HeadsetMic, "tab_customer_support")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navItems.forEachIndexed { index, item ->
                        val isSelected = selectedTab == index
                        val tint = if (isSelected) ElectricCyan else NeutralTextMuted

                        Column(
                            modifier = Modifier
                                .clickable { selectedTab = index }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag(item.third),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = item.second,
                                contentDescription = item.first,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = item.first,
                                color = tint,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.Transparent)
        ) {
            when (selectedTab) {
                0 -> CustomerExploreTab(
                    offers = offers,
                    selectedCountry = selectedCountry,
                    onSelectCountry = { selectedCountry = it },
                    onOpenCountryDialog = { showCountryDialog = true },
                    countries = countries,
                    postalCode = postalCodeSearch,
                    onPostalCodeChange = { postalCodeSearch = it },
                    categoryFilter = categoryFilter,
                    onSelectCategory = { categoryFilter = it },
                    categories = categories,
                    currency = selectedCurrency,
                    onSwitchDeal = { offer ->
                        selectedTab = 2 // Move to Switch & Save tab
                    },
                    onBuyOnline = { offer, profile ->
                        onStartCheckout(offer, selectedCurrency, profile)
                    },
                    onBuyPlanOnline = { plan, profile ->
                        onStartPlanCheckout(plan, selectedCurrency, profile)
                    }
                )
                1 -> CustomerMyServicesTab(
                    currency = selectedCurrency,
                    orders = orders,
                    onShowEsimQr = { showEsimQrModal = true },
                    onOpenUssd = { showUssdModal = true },
                    onOpenCatalog = { selectedTab = 0 },
                    onViewReceipt = { viewingReceiptOrder = it },
                    onDeleteOrder = onDeleteOrder
                )
                2 -> CustomerSwitchTab(
                    offers = offers,
                    currency = selectedCurrency,
                    postalCodeDefault = postalCodeSearch,
                    countryDefault = selectedCountry,
                    onSubmit = { enquiry ->
                        onSubmitEnquiry(enquiry)
                        enquirySuccessMsg = "Enquiry ${enquiry.id.take(8).uppercase()} captured! A switching specialist is preparing your transfer."
                    },
                    successMessage = enquirySuccessMsg,
                    onDismissSuccess = { enquirySuccessMsg = null }
                )
                3 -> CustomerAssistantTab(onOpenUssd = { showUssdModal = true })
                4 -> CustomerSupportTab(
                    onOpenUssd = { showUssdModal = true }
                )
            }

            // Worldwide Rover Country Selector Dialog (195 Countries)
            if (showCountryDialog) {
                WorldwideRoverCountryDialog(
                    selectedCountry = selectedCountry,
                    onSelectCountry = { profile ->
                        selectedCountry = profile.name
                        postalCodeSearch = when (profile.code) {
                            "ZA" -> "4068"
                            "US" -> "10001"
                            "GB" -> "SW1A 1AA"
                            "AU" -> "2000"
                            "CA" -> "M5V 2T6"
                            else -> profile.dialingCode
                        }
                    },
                    onDismiss = { showCountryDialog = false }
                )
            }

            // Currency Selector Modal
            if (showCurrencyDialog) {
                AlertDialog(
                    onDismissRequest = { showCurrencyDialog = false },
                    title = {
                        Text("Select Currency Benchmark", color = NeutralTextWhite, fontWeight = FontWeight.Bold)
                    },
                    text = {
                        LazyColumn(modifier = Modifier.heightIn(max = 350.dp)) {
                            items(SwitchRepository.canonicalCurrencies) { curr ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectCurrency(curr)
                                            showCurrencyDialog = false
                                        }
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${curr.name} (${curr.code})", color = NeutralTextWhite, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        Text("1 USD = ${curr.zarPerUnit} ZAR equivalent", color = NeutralTextMuted, fontSize = 11.sp)
                                    }
                                    Text(curr.symbol, color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                HorizontalDivider(color = QuantumNavyBorder.copy(alpha = 0.5f))
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showCurrencyDialog = false }) {
                            Text("Close", color = ElectricCyan)
                        }
                    },
                    containerColor = QuantumNavySurface
                )
            }

            // Interactive USSD Modal
            if (showUssdModal) {
                var ussdStep by remember { mutableStateOf("ROOT") }
                var ussdInput by remember { mutableStateOf("") }

                AlertDialog(
                    onDismissRequest = { showUssdModal = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Dialpad, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Zero-Data USSD (*120*789#)", color = NeutralTextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    text = {
                        Column {
                            val prompt = when (ussdStep) {
                                "ROOT" -> "Switch Universal 24/7 Mobile Self-Service:\n1. Check Data Balance\n2. Redeem Spaza PIN\n3. Report Outage\n4. Request Callback"
                                "BAL" -> "Active Balance:\nGlobal eSIM 30GB Plan\nRemaining: 18.4 GB\nExpiry: 2026-12-31\nRoaming: 195 Countries active"
                                "SPAZA" -> "Enter 6-digit cash voucher PIN from your local Spaza or retail merchant:"
                                "OUTAGE" -> "Outage Telemetry:\nPhoenix (4068) node operational. Upstream failover: <4.2ms. All circuits normal."
                                "CALLBACK" -> "Callback request registered. A specialist will call your phone within 2 minutes."
                                else -> "Session closed."
                            }

                            Text(
                                text = prompt,
                                color = NeutralTextWhite,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(QuantumNavyDark, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            )

                            if (ussdStep == "ROOT" || ussdStep == "SPAZA") {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedTextField(
                                    value = ussdInput,
                                    onValueChange = { ussdInput = it },
                                    label = { Text("Response") },
                                    modifier = Modifier.fillMaxWidth().testTag("ussd_modal_input"),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ElectricCyan,
                                        unfocusedBorderColor = QuantumNavyBorder,
                                        focusedTextColor = NeutralTextWhite,
                                        unfocusedTextColor = NeutralTextWhite
                                    )
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                when (ussdStep) {
                                    "ROOT" -> {
                                        when (ussdInput.trim()) {
                                            "1" -> ussdStep = "BAL"
                                            "2" -> ussdStep = "SPAZA"
                                            "3" -> ussdStep = "OUTAGE"
                                            "4" -> ussdStep = "CALLBACK"
                                            else -> ussdStep = "ROOT"
                                        }
                                        ussdInput = ""
                                    }
                                    "SPAZA" -> {
                                        ussdStep = "BAL"
                                        ussdInput = ""
                                    }
                                    else -> {
                                        ussdStep = "ROOT"
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black)
                        ) {
                            Text(if (ussdStep == "ROOT" || ussdStep == "SPAZA") "Send" else "Back")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showUssdModal = false }) {
                            Text("Cancel", color = NeutralTextMuted)
                        }
                    },
                    containerColor = QuantumNavySurface
                )
            }

            // eSIM Digital QR Code Modal
            if (showEsimQrModal) {
                AlertDialog(
                    onDismissRequest = { showEsimQrModal = false },
                    title = {
                        Text("My GSMA Digital QR eSIM", color = NeutralTextWhite, fontWeight = FontWeight.Bold)
                    },
                    text = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Scan with your phone settings or tap to copy the LPA activation code:",
                                color = NeutralTextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Decorative QR Representation Box
                            Box(
                                modifier = Modifier
                                    .size(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCode2,
                                    contentDescription = "eSIM QR Code",
                                    tint = Color.Black,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "LPA:1\$smdp.switchuniversal.global\$SU-GAS-889124",
                                color = ElectricCyan,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Valid across 195 countries • Unlimited Calls & SMS",
                                color = NeutralTextMuted,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { showEsimQrModal = false },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black)
                        ) {
                            Text("Done")
                        }
                    },
                    containerColor = QuantumNavySurface
                )
            }

            // Worldwide Online Checkout Modal (195 Countries, 45 Currencies, 18+ Rails)
            if (activeCheckoutState != null && activeCheckoutState.isOpen) {
                WorldwideCheckoutDialog(
                    checkoutState = activeCheckoutState,
                    onDismiss = onDismissCheckout,
                    onCountryChange = onCountryChange,
                    onCurrencyChange = onCurrencyChange,
                    onPaymentRailChange = onPaymentRailChange,
                    onSubmitOrder = onSubmitOrder
                )
            }

            // Order Confirmation & Digital Invoice Receipt Dialog
            val activeConfirmation = lastCompletedOrder ?: viewingReceiptOrder
            if (activeConfirmation != null) {
                OrderConfirmationDialog(
                    order = activeConfirmation,
                    onDismiss = {
                        onDismissCompletedOrder()
                        viewingReceiptOrder = null
                    },
                    onViewInPurchases = {
                        onDismissCompletedOrder()
                        viewingReceiptOrder = null
                        selectedTab = 1
                    }
                )
            }
        }
    }
    }
}

// -----------------------------------------------------------------------------
// TAB 0: Explore & Compare
// -----------------------------------------------------------------------------
@Composable
fun CustomerExploreTab(
    offers: List<ProviderOffer>,
    selectedCountry: String,
    onSelectCountry: (String) -> Unit,
    onOpenCountryDialog: () -> Unit,
    countries: List<String>,
    postalCode: String,
    onPostalCodeChange: (String) -> Unit,
    categoryFilter: String,
    onSelectCategory: (String) -> Unit,
    categories: List<String>,
    currency: CurrencyRate,
    onSwitchDeal: (ProviderOffer) -> Unit,
    onBuyOnline: (ProviderOffer, CountryProfile) -> Unit = { _, _ -> },
    onBuyPlanOnline: (PlanItem, CountryProfile) -> Unit = { _, _ -> }
) {
    val activeProfile = WorldwideRoverData.countries.find {
        it.name.equals(selectedCountry, ignoreCase = true) || it.code.equals(selectedCountry, ignoreCase = true)
    } ?: WorldwideRoverData.countries[0]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("customer_explore_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Section
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                shape = RoundedCornerShape(16.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ElectricCyan.copy(alpha = 0.4f)))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "ONE PLATFORM. EVERY CONNECTION.",
                        color = ElectricCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Compare services, discover better deals, and switch in seconds.",
                        color = NeutralTextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 24.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Transparent pricing, verified partner networks, zero hidden fees.",
                        color = NeutralTextMuted,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Worldwide Rover Active Market Banner Card
                    Surface(
                        color = QuantumNavyDark,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCountryDialog() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(activeProfile.flagEmoji, fontSize = 28.sp)
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = activeProfile.name,
                                            color = NeutralTextWhite,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(PhotonicsGreen)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text("ROVER ACTIVE", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Text(
                                        text = "${activeProfile.region} • ${activeProfile.roamingNetwork}",
                                        color = NeutralTextMuted,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onOpenCountryDialog,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("open_195_countries_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text("195 Countries", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Priority Launch & Quick Rover Market Pills
                    val priorityMarkets = listOf(
                        "🇿🇦 South Africa" to "South Africa",
                        "🇺🇸 United States" to "United States",
                        "🇬🇧 United Kingdom" to "United Kingdom",
                        "🇦🇺 Australia" to "Australia",
                        "🇨🇦 Canada" to "Canada",
                        "🇩🇪 Germany" to "Germany",
                        "🇫🇷 France" to "France",
                        "🇯🇵 Japan" to "Japan",
                        "🇮🇳 India" to "India",
                        "🇧🇷 Brazil" to "Brazil",
                        "🇳🇬 Nigeria" to "Nigeria",
                        "🇰🇪 Kenya" to "Kenya",
                        "🇦🇪 UAE" to "United Arab Emirates",
                        "🌍 All 195 Countries..." to "ALL"
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(priorityMarkets) { (label, countryName) ->
                            val isSelected = countryName == selectedCountry
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (countryName == "ALL") {
                                        onOpenCountryDialog()
                                    } else {
                                        onSelectCountry(countryName)
                                    }
                                },
                                label = { Text(label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = Color.Black,
                                    containerColor = QuantumNavyDark,
                                    labelColor = NeutralTextWhite
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Postal Code Search Field
                    OutlinedTextField(
                        value = postalCode,
                        onValueChange = onPostalCodeChange,
                        label = { Text("Postal / ZIP Code (e.g. 4068 Phoenix)") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = ElectricCyan) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_postal_code_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = QuantumNavyBorder,
                            focusedTextColor = NeutralTextWhite,
                            unfocusedTextColor = NeutralTextWhite
                        )
                    )
                }
            }
        }

        // ⚡ OUR 10 GBPS & SWITCHFIBRE™ SUPREME FLAGSHIP SPOTLIGHT CARD
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flagship_10g_spotlight_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                border = BorderStroke(1.5.dp, androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(ElectricCyan, QuantumGold, PhotonicsGreen)
                ))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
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
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(QuantumGold)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("⚡ OUR 10GBPS FLAGSHIP", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(ElectricCyan.copy(alpha = 0.2f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("SWITCHFIBRE™ AS329000", color = ElectricCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "99.999% SLA",
                            color = PhotonicsGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "SwitchFibre™ Ultra 10 Gbps Symmetrical XGS-PON",
                        color = NeutralTextWhite,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        text = "10,000 Mbps Symmetrical Optical Circuit + Dual-WAN <4.2ms 5G Failover + Bundled SwitchGPT Pro AI",
                        color = NeutralTextMuted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Metrics Grid Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(QuantumNavyDark, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("10,000 Mbps", color = ElectricCyan, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Symmetrical", color = NeutralTextMuted, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("<4.2 ms", color = PhotonicsGreen, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Hot Failover", color = NeutralTextMuted, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("1:1 Contention", color = QuantumGold, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Dedicated Port", color = NeutralTextMuted, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Dual-WAN", color = NeutralTextWhite, fontWeight = FontWeight.Black, fontSize = 13.sp)
                            Text("Fibre + 5G QR", color = NeutralTextMuted, fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = currency.convertFromZar(2499.0),
                                color = NeutralTextWhite,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text("per month • 12-mo agreement", color = NeutralTextMuted, fontSize = 10.sp)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { onSelectCategory("SwitchFibre™") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text("All Fibre", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    val flagshipPlan = SwitchRepository.canonicalPlans.find { it.id == "fibre_10g_flagship" }
                                    if (flagshipPlan != null) {
                                        onBuyPlanOnline(flagshipPlan, activeProfile)
                                    } else {
                                        val flagshipOffer = offers.firstOrNull { it.id == "off_fibre_10g_flagship" || it.id == "off_wan_10g_ultra" }
                                        if (flagshipOffer != null) onBuyOnline(flagshipOffer, activeProfile)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("buy_10g_flagship_online_btn")
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Order 10G Online", fontSize = 11.sp, fontWeight = FontWeight.Black)
                            }

                            OutlinedButton(
                                onClick = {
                                    val flagshipOffer = offers.firstOrNull { it.id == "off_fibre_10g_flagship" || it.id == "off_wan_10g_ultra" }
                                    if (flagshipOffer != null) {
                                        onSwitchDeal(flagshipOffer)
                                    } else {
                                        onSelectCategory("⚡ 10 Gbps")
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeutralTextWhite),
                                border = BorderStroke(1.dp, QuantumNavyBorder),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("switch_to_10g_flagship_btn")
                            ) {
                                Text("Switch", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Category Filter Row
        item {
            Column {
                Text(
                    text = "SERVICE CATEGORIES",
                    color = NeutralTextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        val isSelected = cat == categoryFilter
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = QuantumNavySurface,
                                labelColor = NeutralTextWhite
                            )
                        )
                    }
                }
            }
        }

        // Filter offers matching category selection
        val filteredOffers = offers.filter { offer ->
            when (categoryFilter) {
                "All" -> true
                "⚡ 10 Gbps" -> offer.title.contains("10G", ignoreCase = true) ||
                                offer.speedOrAllowance.contains("10 Gbps", ignoreCase = true) ||
                                offer.verificationBadge.contains("10GBPS", ignoreCase = true)
                "SwitchFibre™" -> offer.title.contains("SwitchFibre", ignoreCase = true) ||
                                 offer.providerName.contains("SwitchFibre", ignoreCase = true) ||
                                 offer.category.contains("Fibre", ignoreCase = true)
                else -> offer.category.contains(categoryFilter, ignoreCase = true) ||
                        offer.title.contains(categoryFilter, ignoreCase = true)
            }
        }

        // Results Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Available Offers (${filteredOffers.size})",
                    color = NeutralTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = "Postal Code: $postalCode",
                    color = ElectricCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Offer Cards
        items(filteredOffers) { offer ->
            CustomerOfferCard(
                offer = offer,
                currency = currency,
                onSwitch = { onSwitchDeal(offer) },
                onBuyOnline = { onBuyOnline(offer, activeProfile) }
            )
        }

        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
        }
    }
}

// -----------------------------------------------------------------------------
// WORLDWIDE ROVER COUNTRY SELECTOR DIALOG (195 COUNTRIES)
// -----------------------------------------------------------------------------
@Composable
fun WorldwideRoverCountryDialog(
    selectedCountry: String,
    onSelectCountry: (CountryProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("All") }
    val regions = WorldwideRoverData.regions

    val filteredCountries = remember(searchQuery, selectedRegion) {
        WorldwideRoverData.searchCountries(searchQuery, selectedRegion)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = QuantumNavyCard,
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .testTag("worldwide_rover_country_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan.copy(alpha = 0.15f))
                                .border(1.dp, ElectricCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🌍", fontSize = 18.sp)
                        }
                        Column {
                            Text(
                                text = "Worldwide Rover",
                                color = NeutralTextWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "195 Sovereign Countries & Territories",
                                color = ElectricCyan,
                                fontSize = 10.sp
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = NeutralTextMuted)
                    }
                }

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Search country, code, or dialing (+27, 4068)...",
                            fontSize = 11.sp,
                            color = NeutralTextSubtle
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = NeutralTextWhite,
                        unfocusedTextColor = NeutralTextWhite,
                        focusedContainerColor = QuantumNavyDark,
                        unfocusedContainerColor = QuantumNavyDark,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = QuantumNavyBorder
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rover_country_search")
                )

                // Region filter chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(regions) { reg ->
                        val isSelected = reg == selectedRegion
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedRegion = reg },
                            label = { Text(reg, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = QuantumNavyDark,
                                labelColor = NeutralTextWhite
                            )
                        )
                    }
                }

                // Results counter & Tier 1 Rover status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${filteredCountries.size} Countries Available",
                        color = NeutralTextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "5G / LTE GSMA Rover Active",
                        color = PhotonicsGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                HorizontalDivider(color = QuantumNavyBorder, thickness = 1.dp)

                // Country List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredCountries, key = { it.code }) { country ->
                        val isSelected = country.name.equals(selectedCountry, ignoreCase = true) ||
                            country.code.equals(selectedCountry, ignoreCase = true)

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) ElectricCyan.copy(alpha = 0.15f) else QuantumNavyDark,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) ElectricCyan else QuantumNavyBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCountry(country)
                                    onDismiss()
                                }
                                .testTag("country_item_${country.code.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(country.flagEmoji, fontSize = 20.sp)
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = country.name,
                                                color = NeutralTextWhite,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (country.isPriorityMarket) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(QuantumGold.copy(alpha = 0.2f))
                                                        .border(1.dp, QuantumGold, RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        "PRIORITY",
                                                        color = QuantumGold,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${country.region} • ${country.dialingCode} • ${country.roamingNetwork}",
                                            color = NeutralTextMuted,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (isSelected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(QuantumNavySurface)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            country.code,
                                            color = NeutralTextMuted,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun CustomerOfferCard(
    offer: ProviderOffer,
    currency: CurrencyRate,
    onSwitch: () -> Unit,
    onBuyOnline: () -> Unit = {}
) {
    val formattedPrice = "${currency.convertFromZar(offer.monthlyPriceZar)}/mo"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("customer_offer_${offer.id}"),
        colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
        shape = RoundedCornerShape(14.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(QuantumNavyBorder))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = offer.providerName,
                        color = NeutralTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = offer.title,
                        color = NeutralTextWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Verification Badge
                val badgeColor = when (offer.verificationBadge) {
                    "VERIFIED OFFER" -> ElectricCyan
                    "PARTNER OFFER" -> QuantumGold
                    else -> NeutralTextMuted
                }
                Surface(
                    color = badgeColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(badgeColor.copy(alpha = 0.5f)))
                ) {
                    Text(
                        text = offer.verificationBadge,
                        color = badgeColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = offer.speedOrAllowance,
                        color = ElectricCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    val contractText = if (offer.contractLengthMonths == 0) "Month-to-month (No contract)" else "${offer.contractLengthMonths} Months"
                    Text(
                        text = contractText,
                        color = NeutralTextMuted,
                        fontSize = 11.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formattedPrice,
                        color = NeutralTextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Zero Setup Fee",
                        color = Color(0xFF4CAF50),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onBuyOnline,
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("buy_online_deal_${offer.id}"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricCyan,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Buy Online Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onSwitch,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("switch_to_deal_${offer.id}"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = NeutralTextWhite
                    ),
                    border = BorderStroke(1.dp, QuantumNavyBorder),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.CompareArrows, contentDescription = null, modifier = Modifier.size(15.dp), tint = NeutralTextMuted)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Switch", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// TAB 1: My Services
// -----------------------------------------------------------------------------
@Composable
fun CustomerMyServicesTab(
    currency: CurrencyRate,
    orders: List<CustomerOrder> = emptyList(),
    onShowEsimQr: () -> Unit,
    onOpenUssd: () -> Unit,
    onOpenCatalog: () -> Unit,
    onViewReceipt: (CustomerOrder) -> Unit = {},
    onDeleteOrder: (String) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("customer_my_services_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "MY ACTIVE SUBSCRIPTIONS",
                color = ElectricCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Active circuits and digital roaming profile",
                color = NeutralTextMuted,
                fontSize = 12.sp
            )
        }

        // Active Service 1: Fibre
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(QuantumNavyBorder))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4CAF50).copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Wifi, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("SwitchWAN™ 1000 Mbps Home Ultra", color = NeutralTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Online • Mount Edgecombe Gateway (af-south-1)", color = Color(0xFF4CAF50), fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = QuantumNavyBorder.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("PPPoE Username:", color = NeutralTextMuted, fontSize = 11.sp)
                        Text("su-gas-889124@as329000.switchfibre.net", color = NeutralTextWhite, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("SLA Latency:", color = NeutralTextMuted, fontSize = 11.sp)
                        Text("2.4 ms (Target <4.2ms)", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Active Service 2: Global eSIM
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ElectricCyan.copy(alpha = 0.4f)))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(ElectricCyan.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Global Mobile™ 30 GB eSIM", color = NeutralTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text("Active in 195 Countries", color = ElectricCyan, fontSize = 11.sp)
                            }
                        }

                        OutlinedButton(
                            onClick = onShowEsimQr,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(14.dp), tint = ElectricCyan)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Show QR", fontSize = 11.sp, color = ElectricCyan)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Data Allowance (18.4 GB of 30 GB remaining)", color = NeutralTextMuted, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { 18.4f / 30f },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = ElectricCyan,
                        trackColor = QuantumNavyDark
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onOpenUssd,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Zero-Data Dial *120*789#", fontSize = 11.sp, color = NeutralTextWhite)
                        }
                    }
                }
            }
        }

        // Active Service 3: SwitchTV
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(QuantumGold.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LiveTv, contentDescription = null, tint = QuantumGold, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("SwitchTV™ 4K/HD Cloud", color = NeutralTextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("120+ Channels • Free Forever", color = QuantumGold, fontSize = 11.sp)
                        }
                    }
                    Text("ACTIVE", color = Color(0xFF4CAF50), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Online Orders & Global Purchases Section
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ONLINE ORDERS & GLOBAL PURCHASES",
                        color = ElectricCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Real-time subscriptions across 195 countries",
                        color = NeutralTextMuted,
                        fontSize = 11.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(QuantumNavyDark)
                        .border(1.dp, QuantumNavyBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("${orders.size} Orders", color = QuantumGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (orders.isEmpty()) {
            item {
                Surface(
                    color = QuantumNavySurface,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, QuantumNavyBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = NeutralTextMuted, modifier = Modifier.size(32.dp))
                        Text("No online purchases yet", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Explore worldwide plans and complete purchases in any currency with instant activation.", color = NeutralTextMuted, fontSize = 11.sp, textAlign = TextAlign.Center)
                        Button(
                            onClick = onOpenCatalog,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Browse Global Catalog", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(orders) { order ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (order.paymentStatus == OrderPaymentStatus.PAID_CONFIRMED) PhotonicsGreen.copy(alpha = 0.5f) else QuantumNavyBorder),
                    modifier = Modifier.fillMaxWidth().testTag("customer_order_card_${order.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(PhotonicsGreen.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (order.isEsim) Icons.Default.QrCode2 else Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = PhotonicsGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column {
                                    Text(order.id, color = NeutralTextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("${order.countryName} (${order.countryCode})", color = NeutralTextMuted, fontSize = 10.sp)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PhotonicsGreen.copy(alpha = 0.2f))
                                    .border(1.dp, PhotonicsGreen, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(order.paymentStatus.label.uppercase(), color = PhotonicsGreen, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Text(order.itemTitle, color = NeutralTextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(order.formattedPriceCharged, color = ElectricCyan, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                Text("via ${order.paymentRail}", color = NeutralTextSubtle, fontSize = 9.sp)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onViewReceipt(order) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("view_receipt_btn_${order.id}")
                                ) {
                                    Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Receipt & QR", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }

                                IconButton(
                                    onClick = { onDeleteOrder(order.id) },
                                    modifier = Modifier.testTag("delete_order_btn_${order.id}")
                                ) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = NeutralTextSubtle, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
        }
    }
}

// -----------------------------------------------------------------------------
// TAB 2: Switch & Save Form
// -----------------------------------------------------------------------------
@Composable
fun CustomerSwitchTab(
    offers: List<ProviderOffer>,
    currency: CurrencyRate,
    postalCodeDefault: String,
    countryDefault: String,
    onSubmit: (CustomerEnquiry) -> Unit,
    successMessage: String?,
    onDismissSuccess: () -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var telephone by remember { mutableStateOf("") }
    var switchCountry by remember { mutableStateOf(countryDefault) }
    var showSwitchCountryDialog by remember { mutableStateOf(false) }
    var postcode by remember { mutableStateOf(postalCodeDefault) }
    var category by remember { mutableStateOf("Fibre Internet") }
    var currentProvider by remember { mutableStateOf("") }
    var monthlySpend by remember { mutableStateOf("899") }
    var selectedOfferTitle by remember { mutableStateOf(offers.firstOrNull()?.title ?: "SwitchWAN 1000 Mbps Home Ultra") }
    var requirements by remember { mutableStateOf("Looking for reliable high-speed connection with zero load shedding drops.") }
    var consentChecked by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("customer_switch_form_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "START YOUR SWITCH ENQUIRY",
                color = ElectricCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Switching providers is hassle-free. Keep your number, keep your freedom.",
                color = NeutralTextWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (successMessage != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enquiry Registered Successfully!", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(successMessage, color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onDismissSuccess,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)
                        ) {
                            Text("Submit Another Enquiry")
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                shape = RoundedCornerShape(14.dp),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(QuantumNavyBorder))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customerName,
                        onValueChange = { customerName = it },
                        label = { Text("Your Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("switch_name_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = QuantumNavyBorder,
                            focusedTextColor = NeutralTextWhite,
                            unfocusedTextColor = NeutralTextWhite
                        )
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth().testTag("switch_email_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = QuantumNavyBorder,
                            focusedTextColor = NeutralTextWhite,
                            unfocusedTextColor = NeutralTextWhite
                        )
                    )

                    OutlinedTextField(
                        value = telephone,
                        onValueChange = { telephone = it },
                        label = { Text("Telephone / WhatsApp Number") },
                        modifier = Modifier.fillMaxWidth().testTag("switch_phone_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = QuantumNavyBorder,
                            focusedTextColor = NeutralTextWhite,
                            unfocusedTextColor = NeutralTextWhite
                        )
                    )

                    // Country / Rover Destination Card
                    val profile = WorldwideRoverData.countries.find {
                        it.name.equals(switchCountry, ignoreCase = true) || it.code.equals(switchCountry, ignoreCase = true)
                    } ?: WorldwideRoverData.countries[0]

                    Surface(
                        color = QuantumNavyDark,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, QuantumNavyBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSwitchCountryDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(profile.flagEmoji, fontSize = 20.sp)
                                Column {
                                    Text(
                                        text = "${profile.name} (${profile.code})",
                                        color = NeutralTextWhite,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Worldwide Rover • ${profile.roamingNetwork}",
                                        color = NeutralTextMuted,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Text(
                                text = "Change",
                                color = ElectricCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (showSwitchCountryDialog) {
                        WorldwideRoverCountryDialog(
                            selectedCountry = switchCountry,
                            onSelectCountry = { c ->
                                switchCountry = c.name
                                if (postcode.isBlank() || postcode == "4068") {
                                    postcode = when (c.code) {
                                        "ZA" -> "4068"
                                        "US" -> "10001"
                                        "GB" -> "SW1A 1AA"
                                        "AU" -> "2000"
                                        "CA" -> "M5V 2T6"
                                        else -> c.dialingCode
                                    }
                                }
                            },
                            onDismiss = { showSwitchCountryDialog = false }
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = postcode,
                            onValueChange = { postcode = it },
                            label = { Text("Postal Code") },
                            modifier = Modifier.weight(1f).testTag("switch_postcode_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = QuantumNavyBorder,
                                focusedTextColor = NeutralTextWhite,
                                unfocusedTextColor = NeutralTextWhite
                            )
                        )
                        OutlinedTextField(
                            value = currentProvider,
                            onValueChange = { currentProvider = it },
                            label = { Text("Current Provider") },
                            modifier = Modifier.weight(1f).testTag("switch_curr_provider_input"),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyan,
                                unfocusedBorderColor = QuantumNavyBorder,
                                focusedTextColor = NeutralTextWhite,
                                unfocusedTextColor = NeutralTextWhite
                            )
                        )
                    }

                    OutlinedTextField(
                        value = monthlySpend,
                        onValueChange = { monthlySpend = it },
                        label = { Text("Current Monthly Spend (${currency.code})") },
                        modifier = Modifier.fillMaxWidth().testTag("switch_budget_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = QuantumNavyBorder,
                            focusedTextColor = NeutralTextWhite,
                            unfocusedTextColor = NeutralTextWhite
                        )
                    )

                    OutlinedTextField(
                        value = requirements,
                        onValueChange = { requirements = it },
                        label = { Text("Notes & Specific Requirements") },
                        modifier = Modifier.fillMaxWidth().height(90.dp).testTag("switch_notes_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = QuantumNavyBorder,
                            focusedTextColor = NeutralTextWhite,
                            unfocusedTextColor = NeutralTextWhite
                        )
                    )

                    // Consent Checkbox
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { consentChecked = !consentChecked }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = consentChecked,
                            onCheckedChange = { consentChecked = it },
                            colors = CheckboxDefaults.colors(checkedColor = ElectricCyan)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "I consent to Switch Universal processing my comparison request in accordance with privacy laws (POPIA / GDPR).",
                            color = NeutralTextMuted,
                            fontSize = 11.sp
                        )
                    }

                    if (errorMessage != null) {
                        Text(errorMessage!!, color = Color(0xFFEF5350), fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (customerName.isBlank() || email.isBlank() || telephone.isBlank()) {
                                errorMessage = "Please enter your name, email, and telephone number."
                                return@Button
                            }
                            if (!consentChecked) {
                                errorMessage = "Please accept the privacy consent checkbox to submit."
                                return@Button
                            }

                            errorMessage = null
                            val enquiry = CustomerEnquiry(
                                id = "enq_${UUID.randomUUID().toString().take(8)}",
                                customerName = customerName.trim(),
                                email = email.trim(),
                                phone = telephone.trim(),
                                country = switchCountry,
                                postcode = postcode.trim(),
                                serviceCategory = category,
                                currentProvider = currentProvider.trim(),
                                budgetZar = monthlySpend.toDoubleOrNull() ?: 500.0,
                                requirements = requirements.trim(),
                                selectedOfferTitle = selectedOfferTitle,
                                leadSource = "Customer Portal Self-Service",
                                pipelineStage = CrmPipelineStage.NEW,
                                consentGiven = true,
                                consentTimestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date()),
                                notes = "Submitted via Customer Portal mobile app.",
                                followUpDate = "Next Business Day"
                            )
                            onSubmit(enquiry)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_switching_enquiry_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Submit Switching Request", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }

        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
        }
    }
}

// -----------------------------------------------------------------------------
// TAB 3: SwitchGPT Customer Assistant
// -----------------------------------------------------------------------------
@Composable
fun CustomerAssistantTab(onOpenUssd: () -> Unit) {
    var messages by remember {
        mutableStateOf(
            listOf(
                ChatMessage(
                    id = "msg_init",
                    isAgent = true,
                    text = """
                        Hello! I am SwitchGPT, powered live by Gemini via Firebase AI Logic (no client API key required).
                        
                        Ask me anything about comparing internet options in Phoenix (4068) or internationally, understanding switching steps, or exploring Switch Universal Group services!
                        
                        © 2026 Switch Universal Connect Integrated (Pty) Ltd
                    """.trimIndent(),
                    timestamp = "Now",
                    modelUsed = com.example.switchuniversal.data.ai.GeminiAiService.PRIMARY_LABEL
                )
            )
        )
    }
    var currentInput by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }
    var selectedModel by remember { mutableStateOf(SwitchRepository.superLanguageModels[0]) }
    var isThinkingMode by remember { mutableStateOf(true) }
    var activeJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val scope = rememberCoroutineScope()

    SwitchGptScreen(
        messages = messages,
        currentInput = currentInput,
        isTyping = isTyping,
        onInputChange = { currentInput = it },
        onSendMessage = { text ->
            val query = if (!text.isNullOrBlank()) text else currentInput
            if (query.isNotBlank()) {
                activeJob?.cancel()
                val priorHistory = messages
                    .filter { !it.isError && it.id != "msg_init" && it.text.isNotBlank() }
                    .map { com.example.switchuniversal.data.ai.GeminiTurn(isUser = !it.isAgent, text = it.text) }

                val userMsg = ChatMessage(UUID.randomUUID().toString(), false, query, "Now")
                val agentMsgId = UUID.randomUUID().toString()
                val useFastModel = !isThinkingMode || selectedModel.id == "gemini-3.5-flash-lite"

                messages = messages + userMsg
                currentInput = ""
                isTyping = true

                activeJob = scope.launch {
                    fun upsert(content: String, modelLabel: String, isError: Boolean = false) {
                        val idx = messages.indexOfFirst { it.id == agentMsgId }
                        messages = if (idx >= 0) {
                            messages.toMutableList().apply {
                                this[idx] = this[idx].copy(
                                    text = content,
                                    modelUsed = modelLabel,
                                    isError = isError
                                )
                            }
                        } else {
                            messages + ChatMessage(
                                id = agentMsgId,
                                isAgent = true,
                                text = content,
                                timestamp = "Now",
                                modelUsed = modelLabel,
                                isError = isError
                            )
                        }
                    }

                    try {
                        com.example.switchuniversal.data.ai.GeminiAiService.streamChat(
                            prompt = query,
                            history = priorHistory,
                            useFastModel = useFastModel
                        ).collect { event ->
                            when (event) {
                                is com.example.switchuniversal.data.ai.GeminiStreamEvent.Chunk -> {
                                    upsert(event.fullText, event.modelLabel)
                                    isTyping = false
                                }
                                is com.example.switchuniversal.data.ai.GeminiStreamEvent.Completed -> {
                                    upsert(event.fullText, event.modelLabel)
                                    isTyping = false
                                }
                                is com.example.switchuniversal.data.ai.GeminiStreamEvent.Error -> {
                                    upsert("Gemini Error: ${event.message}", "Firebase AI Logic • Error", isError = true)
                                    isTyping = false
                                }
                            }
                        }
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        upsert(
                            "Gemini Error: ${e.localizedMessage ?: "Unable to reach Gemini."}",
                            "Firebase AI Logic • Error",
                            isError = true
                        )
                        isTyping = false
                    }
                }
            }
        },
        onOpenUssd = { onOpenUssd() },
        selectedModel = selectedModel,
        isThinkingMode = isThinkingMode,
        onSelectModel = { selectedModel = it },
        onToggleThinking = { isThinkingMode = it }
    )
}

// -----------------------------------------------------------------------------
// TAB 4: Support & Zero-Data Hotline
// -----------------------------------------------------------------------------
@Composable
fun CustomerSupportTab(onOpenUssd: () -> Unit) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("customer_support_tab"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "CUSTOMER CARE & ASSISTANCE",
                color = ElectricCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "24/7 Multilingual Support (<2-min SLA response)",
                color = NeutralTextWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // WhatsApp Click to Chat
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A24)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.clickable {
                    val intent = Intent(Intent.ACTION_VIEW, "https://wa.me/27733777093?text=${Uri.encode("Hello Switch Universal Support, I need assistance with my service.")}".toUri())
                    try { context.startActivity(intent) } catch (_: Exception) {}
                }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF25D366)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("WhatsApp 24/7 Hotline", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("+27 73 377 7093 • Tap to open WhatsApp chat", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.White)
                }
            }
        }

        // Voice Dial Hotline
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.clickable {
                    val intent = Intent(Intent.ACTION_DIAL, "tel:+27733777093".toUri())
                    try { context.startActivity(intent) } catch (_: Exception) {}
                }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ElectricCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Call, contentDescription = null, tint = ElectricCyan)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Telephone Operations Hotline", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("+27 73 377 7093 • Mount Edgecombe NOC Direct", color = NeutralTextMuted, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = NeutralTextMuted)
                }
            }
        }

        // Zero-Data USSD Session
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.clickable { onOpenUssd() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(QuantumGold.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Dialpad, contentDescription = null, tint = QuantumGold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Zero-Data USSD Self-Service", color = NeutralTextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("*120*789# • Free offline access without airtime", color = NeutralTextMuted, fontSize = 11.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = NeutralTextMuted)
                }
            }
        }

        // FAQ Section
        item {
            Text("FREQUENTLY ASKED QUESTIONS", color = NeutralTextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = QuantumNavySurface),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Q: Can I keep my existing phone number when switching?", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("A: Yes. Mobile Number Portability (MNP) is guaranteed and seamless. Your existing number will be transferred to your Switch Global eSIM within 24 hours.", color = NeutralTextMuted, fontSize = 12.sp)

                    HorizontalDivider(color = QuantumNavyBorder.copy(alpha = 0.5f))

                    Text("Q: How long does fibre activation take in Phoenix (4068)?", color = ElectricCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("A: If your home already has an optical termination box (ONT), activation happens in under 4 minutes. New installations typically take 2-4 business days.", color = NeutralTextMuted, fontSize = 12.sp)
                }
            }
        }

        item {
            GovernanceFooterNotice(modifier = Modifier.padding(top = 16.dp))
        }
    }
}
