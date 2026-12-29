package com.example

import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.switchuniversal.auth.attemptAutoSignIn
import com.example.switchuniversal.auth.signOut
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.switchuniversal.data.repository.WorldwideRoverData
import com.example.switchuniversal.ui.components.*
import com.example.switchuniversal.ui.screens.*
import com.example.switchuniversal.ui.viewmodel.SwitchUniversalViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.*
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {

    private val viewModel: SwitchUniversalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before any UI, ViewModel, or Firebase AI calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SwitchUniversalApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SwitchUniversalApp(viewModel: SwitchUniversalViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val scope = rememberCoroutineScope()

    DisposableEffect(Unit) {
        val auth = try { Firebase.auth } catch (_: Exception) { null }
        val authListener = FirebaseAuth.AuthStateListener { fAuth ->
            viewModel.onAuthStateChanged(fAuth.currentUser)
        }
        auth?.addAuthStateListener(authListener)
        onDispose {
            auth?.removeAuthStateListener(authListener)
        }
    }

    LaunchedEffect(credentialManager) {
        val cm = credentialManager ?: return@LaunchedEffect
        try {
            attemptAutoSignIn(
                context = context,
                credentialManager = cm,
                onAuthSuccess = {
                    val user = try { Firebase.auth.currentUser } catch (_: Exception) { null }
                    viewModel.onAuthStateChanged(user)
                },
                onUnauthenticated = {},
                scope = scope
            )
        } catch (_: Exception) {
            // Safe fallback
        }
    }

    val navItems = listOf(
        NavigationItem("NOC Ops", Icons.Default.Dns, "tab_noc"),
        NavigationItem("Providers", Icons.Default.Business, "tab_providers"),
        NavigationItem("CRM Leads", Icons.Default.Group, "tab_crm"),
        NavigationItem("Partners & Comm", Icons.Default.Handshake, "tab_partners"),
        NavigationItem("Audit Logs", Icons.AutoMirrored.Filled.ReceiptLong, "tab_logs"),
        NavigationItem("Catalog", Icons.Default.ShoppingBag, "tab_catalog"),
        NavigationItem("Activation", Icons.Default.Bolt, "tab_activation"),
        NavigationItem("SwitchGPT", Icons.Default.Psychology, "tab_switch_gpt"),
        NavigationItem("TV & Media", Icons.Default.LiveTv, "tab_entertainment"),
        NavigationItem("Group Hub", Icons.Default.Hub, "tab_group_hub"),
        NavigationItem("AETHER-NeT", Icons.Default.Public, "tab_aether_net_super"),
        NavigationItem("Illuminated", Icons.Default.WbSunny, "tab_illuminated")
    )

    QuantumOpticBackdrop(
        modifier = Modifier.fillMaxSize(),
        artworkRes = com.example.R.drawable.film_earth_network_1797786612694,
        artworkAlpha = 0.14f
    ) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("main_scaffold"),
        containerColor = Color.Transparent,
        topBar = {
            SwitchHeaderBanner(
                modifier = Modifier.statusBarsPadding(),
                onHotlineClick = {
                    val intent = Intent(Intent.ACTION_DIAL, "tel:+27733777093".toUri())
                    try { context.startActivity(intent) } catch (_: Exception) {}
                },
                onScanClick = { viewModel.openQrScanner() },
                onCustomerPortalClick = {
                    val intent = Intent(context, CustomerPortalActivity::class.java)
                    context.startActivity(intent)
                }
            )
        },
        bottomBar = {
            Surface(
                color = QuantumNavySurface.copy(alpha = 0.90f),
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .testTag("bottom_navigation_surface")
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp, horizontal = 8.dp)
                        .testTag("bottom_navigation_bar"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(navItems) { index, item ->
                        val isSelected = uiState.selectedTabIndex == index
                        val containerColor = if (isSelected) ElectricCyan else Color.Transparent
                        val contentColor = if (isSelected) Color.Black else NeutralTextMuted

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(containerColor)
                                .clickable { viewModel.setTab(index) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag(item.tag)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = contentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = item.title,
                                    color = contentColor,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Transparent)
        ) {
            when (uiState.selectedTabIndex) {
                0 -> NocDashboardScreen(
                    speedBenchmark = uiState.speedBenchmark,
                    onRunBenchmark = { viewModel.runSpeedBenchmark() },
                    onNavigateCatalog = { viewModel.setTab(5) },
                    onOpenUssd = { viewModel.openUssdSession() },
                    onCallHotline = {
                        val intent = Intent(Intent.ACTION_DIAL, "tel:+27733777093".toUri())
                        try { context.startActivity(intent) } catch (_: Exception) {}
                    },
                    onSelectNode = { viewModel.openNodeDetail(it) },
                    currentUser = uiState.currentUser,
                    operationalLogs = uiState.operationalLogs,
                    isLogsLoading = uiState.isLogsLoading,
                    logsError = uiState.logsError,
                    onAuthSuccess = {
                        val user = try { Firebase.auth.currentUser } catch (_: Exception) { null }
                        viewModel.onAuthStateChanged(user)
                    },
                    onSignOut = {
                        val cm = credentialManager
                        if (cm != null) {
                            signOut(cm, scope) {
                                viewModel.onAuthStateChanged(null)
                            }
                        } else {
                            try { Firebase.auth.signOut() } catch (_: Throwable) {}
                            viewModel.onAuthStateChanged(null)
                        }
                    },
                    onAddLog = { eventType, title, details, loc, sev, metric ->
                        viewModel.recordTelemetryEvent(eventType, title, details, loc, sev, metric)
                    },
                    onDeleteLog = { viewModel.deleteLog(it) },
                    onNavigateLogs = { viewModel.setTab(4) },
                    onOpenGroupHub = { viewModel.setTab(9) },
                    onOpenAetherNet = { viewModel.setTab(10) }
                )
                1 -> ProviderManagementScreen(
                    providers = uiState.providers,
                    offers = uiState.providerOffers,
                    onAddProvider = { viewModel.addProvider(it) },
                    onUpdateProviderStatus = { id, status, date ->
                        viewModel.updateProviderVerification(id, status, date)
                    },
                    onDeleteProvider = { viewModel.deleteProvider(it) },
                    onAddOffer = { viewModel.addOffer(it) },
                    onDeleteOffer = { viewModel.deleteOffer(it) }
                )
                2 -> CrmPipelineScreen(
                    enquiries = uiState.crmEnquiries,
                    onAddEnquiry = { viewModel.addEnquiry(it) },
                    onUpdateStage = { id, stage ->
                        viewModel.updateEnquiryStage(id, stage)
                    },
                    onDeleteEnquiry = { viewModel.deleteEnquiry(it) },
                    onExportCsv = { viewModel.exportEnquiriesToCsv(it) },
                    onSyncAllLeads = { onDone -> viewModel.syncAllCuratedLeadsToCrm(onDone) },
                    onImportBulkText = { text, isJson, onDone ->
                        viewModel.importBulkLeadsFromText(text, isJson, onDone)
                    },
                    onUpdateEnquiryContact = { enquiry, website, email, phone, onDone ->
                        viewModel.updateEnquiryContact(enquiry, website, email, phone, onDone)
                    }
                )
                3 -> PartnerCommercialScreen(
                    partners = uiState.partners,
                    commissions = uiState.commissions,
                    onAddPartner = { viewModel.addPartner(it) },
                    onUpdatePartnerStatus = { id, status ->
                        viewModel.updatePartnerStatus(id, status)
                    },
                    onDeletePartner = { viewModel.deletePartner(it) },
                    onAddCommission = { viewModel.addCommission(it) },
                    onUpdateCommissionStatus = { id, status, by, date ->
                        viewModel.updateCommissionStatus(id, status, by, date)
                    },
                    onDeleteCommission = { viewModel.deleteCommission(it) }
                )
                4 -> OperationalLogsScreen(
                    logs = uiState.operationalLogs,
                    isLoading = uiState.isLogsLoading,
                    errorMessage = uiState.logsError,
                    onAddLog = { eventType, title, details, loc, sev, metric, status ->
                        viewModel.recordTelemetryEvent(eventType, title, details, loc, sev, metric, status)
                    },
                    onDeleteLog = { viewModel.deleteLog(it) },
                    onUpdateStatus = { logId, newStatus ->
                        viewModel.updateLogStatus(logId, newStatus)
                    },
                    onTriggerSampleLogs = {
                        viewModel.recordTelemetryEvent(
                            "SPEED_BENCHMARK",
                            "10G Dual-Bonded SLA Benchmark",
                            "SLA Verified: Latency 1.8ms (<4.2ms guaranteed). Downlink: 989.6 Mbps, Uplink: 986.2 Mbps across Mount Edgecombe af-south-1 Gateway.",
                            "Mount Edgecombe Central NOC (af-south-1)",
                            "SUCCESS",
                            1.8,
                            "Resolved"
                        )
                    }
                )
                5 -> CatalogScreen(
                    selectedCurrency = uiState.selectedCurrency,
                    selectedCategory = uiState.selectedCategoryFilter,
                    onSelectCurrency = { viewModel.selectCurrency(it) },
                    onSelectCategory = { viewModel.filterCategory(it) },
                    onProvisionPlan = { viewModel.startPlanCheckout(it, uiState.selectedCurrency, WorldwideRoverData.countries[0]) },
                    onOpenCurrencyPicker = { viewModel.openCurrencyPicker() }
                )
                6 -> ActivationScreen(
                    spazaInput = uiState.spazaVoucherInput,
                    spazaResult = uiState.spazaVoucherResult,
                    onSpazaInputChange = { viewModel.updateSpazaInput(it) },
                    onRedeemSpazaPin = { viewModel.redeemSpazaPin() },
                    onOpenUssdSimulator = { viewModel.openUssdSession() },
                    onOpenQrScanner = { viewModel.openQrScanner() }
                )
                7 -> SwitchGptScreen(
                    messages = uiState.chatMessages,
                    currentInput = uiState.currentChatInput,
                    isTyping = uiState.isChatTyping,
                    onInputChange = { viewModel.updateChatInput(it) },
                    onSendMessage = { viewModel.sendChatMessage(it) },
                    onOpenUssd = { viewModel.openUssdSession(it) },
                    selectedModel = uiState.selectedSuperModel,
                    isThinkingMode = uiState.isThinkingModeEnabled,
                    onSelectModel = { viewModel.selectSuperModel(it) },
                    onToggleThinking = { viewModel.toggleThinkingMode(it) }
                )
                8 -> EntertainmentScreen(
                    selectedChannel = uiState.selectedChannel,
                    isTvPlaying = uiState.isTvPlaying,
                    selectedCurrency = uiState.selectedCurrency,
                    creatorStageName = uiState.creatorStageName,
                    creatorKycDone = uiState.creatorKycDone,
                    creatorRightsAccepted = uiState.creatorRightsAccepted,
                    creatorStreamsCount = uiState.creatorStreamsCount,
                    creatorSubmittedMessage = uiState.creatorSubmittedMessage,
                    onSelectChannel = { viewModel.selectTvChannel(it) },
                    onToggleTvPlayback = { viewModel.toggleTvPlayback() },
                    onUpdateCreatorFields = { name, kyc, rights, streams ->
                        viewModel.updateCreatorFields(name, kyc, rights, streams)
                    },
                    onSubmitCreator = { viewModel.submitCreatorApplication() }
                )
                9 -> GroupAdminControlScreen(
                    onOpenAetherNet = { viewModel.setTab(10) }
                )
                10 -> AetherNetSuperScreen(
                    onRequestPlan = { plan, _ ->
                        val mappedPlan = com.example.switchuniversal.data.model.PlanItem(
                            id = plan.id,
                            name = "AETHER-NeT ${plan.name}",
                            category = com.example.switchuniversal.data.model.PlanCategory.SWITCH_FIBRE,
                            speedBadge = plan.speedLabel,
                            monthlyPriceZar = plan.monthlyZar,
                            promoNote = if (plan.isFreeTier) "ZERO COST FOREVER" else if (plan.isQuadPlay) "QUAD-PLAY" else "ZERO CONTRACT",
                            summary = plan.channelsLabel,
                            keyFeatures = plan.features,
                            isEsim = true,
                            isPopular = plan.isQuadPlay
                        )
                        viewModel.startPlanCheckout(mappedPlan, uiState.selectedCurrency, WorldwideRoverData.countries[0])
                    }
                )
                11 -> IlluminatedConnectScreen()
            }

            // Modals
            // 1. Digital GSMA QR eSIM Dialog
            uiState.activeEsimProfile?.let { profile ->
                EsimQrDialog(
                    profile = profile,
                    onDismiss = { viewModel.closeEsimModal() }
                )
            }

            // 2. HTTP 402 Pre-Payment Clearance Dialog
            if (uiState.paymentClearance.isOpen && uiState.paymentClearance.plan != null) {
                PaymentClearanceDialog(
                    plan = uiState.paymentClearance.plan!!,
                    selectedCurrency = uiState.selectedCurrency,
                    selectedRail = uiState.paymentClearance.selectedRail,
                    isClearing = uiState.paymentClearance.isClearing,
                    onSelectRail = { viewModel.selectPaymentRail(it) },
                    onSubmit = { viewModel.submitPaymentClearance() },
                    onDismiss = { viewModel.closePaymentClearance() }
                )
            }

            // 3. Interactive USSD Simulator Modal
            if (uiState.ussdSession.isOpen) {
                UssdSimulatorDialog(
                    displayText = uiState.ussdSession.displayText,
                    onSendInput = { viewModel.sendUssdInput(it) },
                    onDismiss = { viewModel.closeUssdSession() }
                )
            }

            // 4. CameraX QR Code & Hardware Label Scanner
            if (uiState.isQrScannerOpen) {
                QrScannerDialog(
                    onDismiss = { viewModel.closeQrScanner() },
                    onCodeScanned = { viewModel.handleScannedCode(it) }
                )
            }

            // 5. Scanned Code Instant Activation Confirmation Modal
            uiState.scannedActivationResult?.let { result ->
                ScannedResultDialog(
                    result = result,
                    onConfirmActivation = { viewModel.confirmScannedActivation() },
                    onDismiss = { viewModel.clearScannedResult() }
                )
            }

            // 6. Deep Telemetry Node Inspection Modal
            uiState.selectedNodeDetail?.let { node ->
                NodeDetailDialog(
                    node = node,
                    onDismiss = { viewModel.closeNodeDetail() }
                )
            }

            // 7. Canonical 45-Currency Search & Picker Modal
            if (uiState.isCurrencyPickerOpen) {
                CurrencySelectorDialog(
                    selectedCurrency = uiState.selectedCurrency,
                    onSelectCurrency = { viewModel.selectCurrency(it) },
                    onDismiss = { viewModel.closeCurrencyPicker() }
                )
            }

            // 8. Worldwide Online Checkout Modal (195 Countries & 45 Currencies)
            if (uiState.activeCheckoutState != null && uiState.activeCheckoutState!!.isOpen) {
                WorldwideCheckoutDialog(
                    checkoutState = uiState.activeCheckoutState!!,
                    onDismiss = { viewModel.dismissCheckout() },
                    onCountryChange = { viewModel.selectCheckoutCountry(it) },
                    onCurrencyChange = { viewModel.selectCheckoutCurrency(it) },
                    onPaymentRailChange = { viewModel.selectCheckoutPaymentRail(it) },
                    onSubmitOrder = { name, email, phone, countryCode, countryName, postalCode, address, rail ->
                        viewModel.submitWorldwidePurchase(name, email, phone, countryCode, countryName, postalCode, address, rail)
                    }
                )
            }

            // 9. Order Confirmation & Digital Invoice Receipt Dialog
            uiState.lastCompletedOrder?.let { order ->
                OrderConfirmationDialog(
                    order = order,
                    onDismiss = { viewModel.dismissCompletedOrder() },
                    onViewInPurchases = { viewModel.dismissCompletedOrder() }
                )
            }
        }
    }
    }
}

data class NavigationItem(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String
)
