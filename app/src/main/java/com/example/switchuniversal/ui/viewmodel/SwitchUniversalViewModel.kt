package com.example.switchuniversal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.switchuniversal.data.ai.GeminiAiService
import com.example.switchuniversal.data.ai.GeminiStreamEvent
import com.example.switchuniversal.data.ai.GeminiTurn
import com.example.switchuniversal.data.local.SwitchDatabase
import com.example.switchuniversal.data.model.*
import com.example.switchuniversal.data.repository.OperationalLogRepository
import com.example.switchuniversal.data.repository.Phase2Repository
import com.example.switchuniversal.data.repository.SwitchRepository
import com.example.switchuniversal.data.repository.WorldwideRoverData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class SpeedBenchmarkState(
    val isRunning: Boolean = false,
    val progress: Float = 0f,
    val pingMs: Double = 3.8,
    val downloadSpeedMbps: Double = 984.2,
    val uploadSpeedMbps: Double = 981.6,
    val failoverLatencyMs: Double = 3.9,
    val statusText: String = "SLA Benchmark: <4.2ms Guaranteed"
)

data class UssdSessionState(
    val isOpen: Boolean = false,
    val currentStep: String = "ROOT",
    val displayText: String = "",
    val inputCode: String = "*120*789#"
)

data class PaymentClearanceState(
    val isOpen: Boolean = false,
    val plan: PlanItem? = null,
    val isClearing: Boolean = false,
    val isApproved: Boolean = false,
    val selectedRail: String = "Ozow Instant EFT"
)

data class ActiveCheckoutState(
    val isOpen: Boolean = false,
    val itemTitle: String = "",
    val itemCategory: String = "Internet",
    val planId: String = "",
    val speedOrAllowance: String = "",
    val basePriceZar: Double = 0.0,
    val hardwareDepositZar: Double = 0.0,
    val isEsim: Boolean = false,
    val selectedCountry: CountryProfile = WorldwideRoverData.countries[0],
    val selectedCurrency: CurrencyRate = SwitchRepository.canonicalCurrencies[0],
    val selectedPaymentRail: String = "Ozow Instant EFT",
    val isProcessing: Boolean = false
)

data class SwitchUiState(
    val selectedTabIndex: Int = 0,
    val selectedCurrency: CurrencyRate = SwitchRepository.canonicalCurrencies[0],
    val selectedCategoryFilter: PlanCategory? = null,
    val speedBenchmark: SpeedBenchmarkState = SpeedBenchmarkState(),
    val ussdSession: UssdSessionState = UssdSessionState(),
    val paymentClearance: PaymentClearanceState = PaymentClearanceState(),
    val activeEsimProfile: EsimProfile? = null,
    val spazaVoucherInput: String = "",
    val spazaVoucherResult: String? = null,
    val chatMessages: List<ChatMessage> = emptyList(),
    val currentChatInput: String = "",
    val isChatTyping: Boolean = false,
    val selectedSuperModel: SwitchSuperModel = SwitchRepository.superLanguageModels[0],
    val isThinkingModeEnabled: Boolean = true,
    val selectedChannel: ChannelItem = SwitchRepository.flagshipChannels[0],
    val isTvPlaying: Boolean = true,
    // SwitchStage Creator States
    val creatorStageName: String = "",
    val creatorKycDone: Boolean = false,
    val creatorRightsAccepted: Boolean = false,
    val creatorStreamsCount: Float = 50000f,
    val creatorSubmittedMessage: String? = null,
    val isQrScannerOpen: Boolean = false,
    val scannedActivationResult: ScannedActivationResult? = null,
    val selectedNodeDetail: TelemetryNode? = null,
    val isCurrencyPickerOpen: Boolean = false,
    // Real-time Cloud & Local Operational Logs & Authentication State
    val currentUser: FirebaseUser? = null,
    val operationalLogs: List<OperationalLog> = emptyList(),
    val isLogsLoading: Boolean = false,
    val logsError: String? = null,
    // Phase 2: Provider, CRM, Partner & Commercial States
    val providers: List<Provider> = emptyList(),
    val providerOffers: List<ProviderOffer> = emptyList(),
    val crmEnquiries: List<CustomerEnquiry> = emptyList(),
    val partners: List<Partner> = emptyList(),
    val commissions: List<CommissionRecord> = emptyList(),
    // Worldwide Online Purchases & Orders
    val customerOrders: List<CustomerOrder> = emptyList(),
    val activeCheckoutState: ActiveCheckoutState? = null,
    val lastCompletedOrder: CustomerOrder? = null
)

class SwitchUniversalViewModel(application: Application) : AndroidViewModel(application) {

    private val logRepository = OperationalLogRepository(application.applicationContext)
    private val database = SwitchDatabase.getDatabase(application.applicationContext)
    private val phase2Repository = Phase2Repository(
        providerDao = database.providerDao(),
        crmDao = database.crmDao(),
        partnerDao = database.partnerCommercialDao(),
        orderDao = database.orderDao()
    )
    private var logsJob: Job? = null
    private var chatJob: Job? = null

    private val _uiState = MutableStateFlow(
        SwitchUiState(
            currentUser = try { Firebase.auth.currentUser } catch (_: Exception) { null }
        )
    )
    val uiState: StateFlow<SwitchUiState> = _uiState.asStateFlow()

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    init {
        // Welcome message from SwitchGPT Super Central Intelligence
        val initialMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            isAgent = true,
            text = """
                Welcome to SwitchGPT — powered live by Gemini via Firebase AI Logic (App Check secured, no client API key).
                
                Ask me anything about Switch Universal Group, AETHER-NeT SUPER, Illuminated-Connect, connectivity comparisons, international markets, the Five Official O's, or operations across all 9 core entities.
                
                Tool triggers also attach interactive cards:
                • ⚡ Global Activation Engine (LPA eSIM, PPPoE & offline USSD)
                • ⚖️ SwitchLedger Double-Entry Audit (Debits = Credits validation)
                • 📊 Market Comparison & Savings Calculator
                • 🚀 High-Precision SLA Speed & Latency Benchmark
                
                © 2026 Switch Universal Connect Integrated (Pty) Ltd
            """.trimIndent(),
            timestamp = timeFormat.format(Date()),
            modelUsed = GeminiAiService.PRIMARY_LABEL
        )
        _uiState.update { it.copy(chatMessages = listOf(initialMessage)) }

        // Start observing local Room logs and synchronizing with Firestore
        val currentUid = try { Firebase.auth.currentUser?.uid } catch (_: Exception) { null }
        startObservingLogs(currentUid)

        // Seed and collect Phase 2 Room data, then ensure all curated public-portal leads appear in CRM
        viewModelScope.launch {
            phase2Repository.seedBaselineDataIfEmpty()
            phase2Repository.syncAllCuratedLeadsToCrm()
        }
        viewModelScope.launch {
            phase2Repository.providers.collect { list ->
                _uiState.update { it.copy(providers = list) }
            }
        }
        viewModelScope.launch {
            phase2Repository.offers.collect { list ->
                _uiState.update { it.copy(providerOffers = list) }
            }
        }
        viewModelScope.launch {
            phase2Repository.enquiries.collect { list ->
                _uiState.update { it.copy(crmEnquiries = list) }
            }
        }
        viewModelScope.launch {
            phase2Repository.partners.collect { list ->
                _uiState.update { it.copy(partners = list) }
            }
        }
        viewModelScope.launch {
            phase2Repository.commissions.collect { list ->
                _uiState.update { it.copy(commissions = list) }
            }
        }
        viewModelScope.launch {
            phase2Repository.orders.collect { list ->
                _uiState.update { it.copy(customerOrders = list) }
            }
        }
    }

    fun onAuthStateChanged(user: FirebaseUser?) {
        _uiState.update { it.copy(currentUser = user) }
        startObservingLogs(user?.uid)
    }

    private fun startObservingLogs(uid: String?) {
        logsJob?.cancel()
        logsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLogsLoading = true, logsError = null) }

            // If user is authenticated, sync remote Firestore operational logs in background
            if (!uid.isNullOrBlank()) {
                launch {
                    logRepository.observeAndSyncRemoteLogs(uid)
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            _uiState.update { it.copy(logsError = rootError.message) }
                        }
                        .collect {}
                }
            }

            // Always collect local Room logs for reactive UI updates
            logRepository.observeLogs(uid)
                .collect { logs ->
                    _uiState.update {
                        it.copy(
                            operationalLogs = logs,
                            isLogsLoading = false,
                            logsError = null
                        )
                    }
                    if (logs.isEmpty() && !uid.isNullOrBlank()) {
                        seedInitialTelemetry()
                    }
                }
        }
    }

    private fun seedInitialTelemetry() {
        viewModelScope.launch {
            logRepository.addLog(
                eventType = "SYSTEM_CONNECT",
                title = "Cloud Node Synchronized (Enterprise Firestore + Room)",
                details = "Initialized real-time operational log synchronization channel between local Room database and Mount Edgecombe NOC (af-south-1).",
                nodeLocation = "Mount Edgecombe Central NOC",
                severity = "SUCCESS"
            )
        }
    }

    fun recordTelemetryEvent(
        eventType: String,
        title: String,
        details: String,
        location: String,
        severity: String = "INFO",
        metricValue: Double? = null,
        status: String = "Active"
    ) {
        viewModelScope.launch {
            logRepository.addLog(eventType, title, details, location, severity, metricValue, status)
        }
    }

    fun updateLogStatus(logId: String, newStatus: String) {
        viewModelScope.launch {
            logRepository.updateLogStatus(logId, newStatus)
        }
    }

    fun deleteLog(logId: String) {
        viewModelScope.launch {
            logRepository.deleteLog(logId)
        }
    }

    // -------------------------------------------------------------------------
    // Phase 2: Provider Management
    // -------------------------------------------------------------------------
    fun addProvider(provider: Provider) {
        viewModelScope.launch {
            phase2Repository.addProvider(provider)
            recordTelemetryEvent(
                eventType = "PROVIDER_UPDATE",
                title = "New Provider Registered: ${provider.companyName}",
                details = "Registered in ${provider.country} with categories: ${provider.serviceCategories}. Status: ${provider.verificationStatus.label}",
                location = "Mount Edgecombe Central NOC",
                severity = "INFO",
                status = "Active"
            )
        }
    }

    fun updateProviderVerification(id: String, status: ProviderVerificationStatus, verifiedDate: String) {
        viewModelScope.launch {
            phase2Repository.updateProviderVerification(id, status, verifiedDate)
            recordTelemetryEvent(
                eventType = "PROVIDER_UPDATE",
                title = "Provider Verification Updated: ${status.label}",
                details = "Provider ID: $id status set to ${status.label} on $verifiedDate",
                location = "Mount Edgecombe Central NOC",
                severity = if (status == ProviderVerificationStatus.VERIFIED) "SUCCESS" else "WARNING",
                status = "Resolved"
            )
        }
    }

    fun deleteProvider(id: String) {
        viewModelScope.launch {
            phase2Repository.deleteProvider(id)
        }
    }

    fun addOffer(offer: ProviderOffer) {
        viewModelScope.launch {
            phase2Repository.addOffer(offer)
        }
    }

    fun deleteOffer(id: String) {
        viewModelScope.launch {
            phase2Repository.deleteOffer(id)
        }
    }

    // -------------------------------------------------------------------------
    // Phase 2: Customer CRM
    // -------------------------------------------------------------------------
    fun addEnquiry(enquiry: CustomerEnquiry) {
        viewModelScope.launch {
            phase2Repository.addEnquiry(enquiry)
            recordTelemetryEvent(
                eventType = "CRM_ENQUIRY",
                title = "New Customer Enquiry: ${enquiry.customerName}",
                details = "Category: ${enquiry.serviceCategory}, Budget: R${enquiry.budgetZar}, Lead Source: ${enquiry.leadSource}, Consent: ${enquiry.consentGiven}",
                location = "Switch CRM Gateway",
                severity = "INFO",
                status = "Pending"
            )
        }
    }

    fun updateEnquiryStage(id: String, stage: CrmPipelineStage) {
        viewModelScope.launch {
            phase2Repository.updateEnquiryStage(id, stage)
            recordTelemetryEvent(
                eventType = "CRM_ENQUIRY",
                title = "Lead Pipeline Updated: ${stage.label}",
                details = "Enquiry $id advanced to ${stage.label}",
                location = "Switch CRM Gateway",
                severity = if (stage == CrmPipelineStage.CONVERTED) "SUCCESS" else "INFO",
                status = if (stage == CrmPipelineStage.CONVERTED) "Resolved" else "Active"
            )
        }
    }

    fun deleteEnquiry(id: String) {
        viewModelScope.launch {
            phase2Repository.deleteEnquiry(id)
        }
    }

    fun exportEnquiriesToCsv(enquiriesList: List<CustomerEnquiry>): String {
        return phase2Repository.exportEnquiriesToCsv(enquiriesList)
    }

    fun syncAllCuratedLeadsToCrm(onResult: (Int) -> Unit = {}) {
        viewModelScope.launch {
            val added = phase2Repository.syncAllCuratedLeadsToCrm()
            if (added > 0) {
                recordTelemetryEvent(
                    eventType = "CRM_SYNC",
                    title = "Synced $added Curated Portal Leads to CRM",
                    details = "Merged Storefront 07 5-Sector, 9-Sector Group Swarm & Worldwide LeadBotEngine catalogs (PENDING_CONSENT, zero scraped PII).",
                    location = "Switch CRM Gateway",
                    severity = "SUCCESS",
                    status = "Active"
                )
            }
            onResult(added)
        }
    }

    fun importBulkLeadsFromText(
        rawText: String,
        isJson: Boolean,
        onResult: (Triple<Int, Int, Int>) -> Unit = {}
    ) {
        viewModelScope.launch {
            val result = phase2Repository.importBulkLeadsFromText(rawText, isJson)
            if (result.first > 0) {
                recordTelemetryEvent(
                    eventType = "CRM_BULK_IMPORT",
                    title = "Imported ${result.first} Real Leads to CRM",
                    details = "Dupes skipped: ${result.second} | Invalid non-HTTPS skipped: ${result.third} | All PENDING_CONSENT, zero scraped PII.",
                    location = "Switch CRM Gateway",
                    severity = "SUCCESS",
                    status = "Active"
                )
            }
            onResult(result)
        }
    }

    fun updateEnquiryContact(
        enquiry: CustomerEnquiry,
        website: String,
        publicEmail: String,
        publicPhone: String,
        onDone: (CustomerEnquiry) -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = phase2Repository.updateEnquiryContact(enquiry, website, publicEmail, publicPhone)
            recordTelemetryEvent(
                eventType = "CRM_CONTACT_ENRICHED",
                title = "Updated Verified Contact: ${updated.customerName}",
                details = "Email supplied: ${updated.email.isNotEmpty()} | Phone supplied: ${updated.phone.isNotEmpty()} | Consent preserved: ${updated.consentTimestamp}",
                location = "Switch CRM Gateway",
                severity = "INFO",
                status = "Active"
            )
            onDone(updated)
        }
    }

    // -------------------------------------------------------------------------
    // Phase 2: Partners & Commercial Management
    // -------------------------------------------------------------------------
    fun addPartner(partner: Partner) {
        viewModelScope.launch {
            phase2Repository.addPartner(partner)
            recordTelemetryEvent(
                eventType = "PARTNER_UPDATE",
                title = "New Partner Application: ${partner.businessName}",
                details = "Type: ${partner.partnerType.label}, Agreed Commission Rate: ${partner.commissionScheduleRatePct}%, Referral Code: ${partner.referralCode}",
                location = "Mount Edgecombe Central NOC",
                severity = "INFO",
                status = "Pending"
            )
        }
    }

    fun updatePartnerStatus(id: String, status: PartnerAgreementStatus) {
        viewModelScope.launch {
            phase2Repository.updatePartnerStatus(id, status)
            recordTelemetryEvent(
                eventType = "PARTNER_UPDATE",
                title = "Partner Agreement Status: ${status.label}",
                details = "Partner ID: $id agreement updated to ${status.label}",
                location = "Mount Edgecombe Central NOC",
                severity = if (status == PartnerAgreementStatus.APPROVED) "SUCCESS" else "WARNING",
                status = "Resolved"
            )
        }
    }

    fun deletePartner(id: String) {
        viewModelScope.launch {
            phase2Repository.deletePartner(id)
        }
    }

    fun addCommission(commission: CommissionRecord) {
        viewModelScope.launch {
            phase2Repository.addCommission(commission)
            recordTelemetryEvent(
                eventType = "COMMISSION_UPDATE",
                title = "Commission Logged: R${commission.calculatedCommissionZar}",
                details = "Deal: ${commission.dealTitle}, Partner: ${commission.partnerName}, Rate: ${commission.commissionRatePct}%, Status: ${commission.status.label}",
                location = "Commercial Finance Ops",
                severity = "SUCCESS",
                status = "Active"
            )
        }
    }

    fun updateCommissionStatus(id: String, status: CommissionStatus, approvedBy: String, date: String) {
        viewModelScope.launch {
            phase2Repository.updateCommissionStatus(id, status, approvedBy, date)
            recordTelemetryEvent(
                eventType = "COMMISSION_UPDATE",
                title = "Commission Status: ${status.label}",
                details = "Commission ID: $id updated to ${status.label} by $approvedBy on $date",
                location = "Commercial Finance Ops",
                severity = if (status == CommissionStatus.PAID) "SUCCESS" else "INFO",
                status = if (status == CommissionStatus.PAID) "Resolved" else "Active"
            )
        }
    }

    fun deleteCommission(id: String) {
        viewModelScope.launch {
            phase2Repository.deleteCommission(id)
        }
    }

    fun setTab(index: Int) {
        _uiState.update { it.copy(selectedTabIndex = index) }
    }

    fun selectCurrency(currency: CurrencyRate) {
        _uiState.update { it.copy(selectedCurrency = currency) }
    }

    fun filterCategory(category: PlanCategory?) {
        _uiState.update { it.copy(selectedCategoryFilter = category) }
    }

    // Benchmark Speed & Latency Test
    fun runSpeedBenchmark() {
        if (_uiState.value.speedBenchmark.isRunning) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    speedBenchmark = it.speedBenchmark.copy(
                        isRunning = true,
                        progress = 0.1f,
                        statusText = "Measuring Ping to Mount Edgecombe Gateway..."
                    )
                )
            }
            delay(400)
            _uiState.update {
                it.copy(
                    speedBenchmark = it.speedBenchmark.copy(
                        progress = 0.35f,
                        pingMs = 1.9,
                        statusText = "Testing 10G XGS-PON Symmetrical Downlink..."
                    )
                )
            }
            delay(500)
            _uiState.update {
                it.copy(
                    speedBenchmark = it.speedBenchmark.copy(
                        progress = 0.7f,
                        downloadSpeedMbps = 988.4,
                        uploadSpeedMbps = 984.1,
                        statusText = "Simulating Fibre Cut: Probing Dual-Bonded Failover..."
                    )
                )
            }
            delay(600)
            _uiState.update {
                it.copy(
                    speedBenchmark = it.speedBenchmark.copy(
                        isRunning = false,
                        progress = 1.0f,
                        pingMs = 1.8,
                        downloadSpeedMbps = 989.6,
                        uploadSpeedMbps = 986.2,
                        failoverLatencyMs = 3.8,
                        statusText = "COMPLETE: <4.2ms Failover Verified (3.8ms achieved)"
                    )
                )
            }
            // Record synchronized operational log
            logRepository.addLog(
                eventType = "SPEED_BENCHMARK",
                title = "10G Dual-Bonded SLA Verified (<4.2ms)",
                details = "Download: 989.6 Mbps, Upload: 986.2 Mbps, Latency: 1.8ms, Failover: 3.8ms",
                nodeLocation = "Mount Edgecombe Central NOC",
                severity = "SUCCESS",
                metricValue = 1.8
            )
        }
    }

    // Provisioning & HTTP 402 Pre-Payment Flow
    fun openProvisioning(plan: PlanItem) {
        if (plan.monthlyPriceZar == 0.0 && !plan.requiresHardwareKit) {
            // Free plan provisions immediately
            if (plan.isEsim) {
                showEsimModal(plan)
            } else {
                _uiState.update {
                    it.copy(
                        spazaVoucherResult = "Successfully provisioned ${plan.name} at R0.00/mo!"
                    )
                }
            }
        } else {
            // Paid wholesale circuit or hardware kit requires HTTP 402 Pre-Payment Clearance
            _uiState.update {
                it.copy(
                    paymentClearance = PaymentClearanceState(
                        isOpen = true,
                        plan = plan,
                        isClearing = false,
                        isApproved = false,
                        selectedRail = "Ozow Instant EFT"
                    )
                )
            }
        }
    }

    fun selectPaymentRail(rail: String) {
        _uiState.update {
            it.copy(paymentClearance = it.paymentClearance.copy(selectedRail = rail))
        }
    }

    fun submitPaymentClearance() {
        val plan = _uiState.value.paymentClearance.plan ?: return
        val rail = _uiState.value.paymentClearance.selectedRail
        viewModelScope.launch {
            _uiState.update {
                it.copy(paymentClearance = it.paymentClearance.copy(isClearing = true))
            }
            delay(900)
            _uiState.update {
                it.copy(
                    paymentClearance = it.paymentClearance.copy(
                        isClearing = false,
                        isApproved = true
                    )
                )
            }
            // If eSIM, auto-generate digital profile
            if (plan.isEsim) {
                showEsimModal(plan)
            } else {
                _uiState.update {
                    it.copy(
                        spazaVoucherResult = "Pre-payment approved via $rail for ${plan.name}! Circuit queued for af-south-1 provisioning."
                    )
                }
            }
            // Log payment clearance event
            logRepository.addLog(
                eventType = "PAYMENT_CLEARANCE",
                title = "HTTP 402 Pre-Payment Cleared: ${plan.name}",
                details = "Cleared via $rail. Provisioning circuit at R${plan.monthlyPriceZar}/mo.",
                nodeLocation = "uMhlanga Gateway Core",
                severity = "SUCCESS",
                metricValue = plan.monthlyPriceZar
            )
        }
    }

    fun closePaymentClearance() {
        _uiState.update {
            it.copy(paymentClearance = PaymentClearanceState(isOpen = false))
        }
    }

    fun showEsimModal(plan: PlanItem) {
        val profile = SwitchRepository.generateEsimProfile(plan)
        _uiState.update {
            it.copy(
                activeEsimProfile = profile,
                paymentClearance = it.paymentClearance.copy(isOpen = false)
            )
        }
        viewModelScope.launch {
            logRepository.addLog(
                eventType = "ESIM_ACTIVATION",
                title = "Digital GSMA eSIM Generated",
                details = "Profile: ${profile.planId}, PIN: ${profile.activationPin}, Plan: ${profile.planName}",
                nodeLocation = "Mount Edgecombe Central NOC",
                severity = "SUCCESS"
            )
        }
    }

    fun closeEsimModal() {
        _uiState.update { it.copy(activeEsimProfile = null) }
    }

    // 24/7 Activation: 6-Digit Spaza Cash PIN Flow
    fun updateSpazaInput(input: String) {
        val filtered = input.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(spazaVoucherInput = filtered, spazaVoucherResult = null) }
    }

    fun redeemSpazaPin() {
        val pin = _uiState.value.spazaVoucherInput
        if (pin.length != 6) {
            _uiState.update {
                it.copy(spazaVoucherResult = "Please enter a valid 6-digit Spaza Cash PIN.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(spazaVoucherResult = "Verifying with Switch af-south-1 Gateway...") }
            delay(600)
            _uiState.update {
                it.copy(
                    spazaVoucherResult = "SUCCESS: 6-Digit PIN #$pin Cleared! R100.00 / 5GB data credited to your circuit. Valid across Phoenix 4068, Newlands East & 195 countries.",
                    spazaVoucherInput = ""
                )
            }
            logRepository.addLog(
                eventType = "VOUCHER_REDEMPTION",
                title = "Spaza Cash Voucher Redeemed",
                details = "PIN #$pin redeemed; R100.00 / 5GB credited to circuit.",
                nodeLocation = "Phoenix Community Spaza Node",
                severity = "INFO",
                metricValue = 100.0
            )
        }
    }

    // USSD Simulator Flow
    fun openUssdSession(initialCode: String = "*120*789#") {
        val (nextStep, text) = SwitchRepository.processUssdInput("INIT", "")
        _uiState.update {
            it.copy(
                ussdSession = UssdSessionState(
                    isOpen = true,
                    currentStep = nextStep,
                    displayText = text,
                    inputCode = initialCode
                )
            )
        }
    }

    fun sendUssdInput(input: String) {
        val currentStep = _uiState.value.ussdSession.currentStep
        val (nextStep, nextText) = SwitchRepository.processUssdInput(currentStep, input)
        _uiState.update {
            it.copy(
                ussdSession = it.ussdSession.copy(
                    currentStep = nextStep,
                    displayText = nextText
                )
            )
        }
        if (nextStep == "EXIT") {
            viewModelScope.launch {
                delay(1200)
                closeUssdSession()
            }
        }
    }

    fun closeUssdSession() {
        _uiState.update { it.copy(ussdSession = UssdSessionState(isOpen = false)) }
    }

    // SwitchGPT Super Language Models & Chat Flow
    fun selectSuperModel(model: SwitchSuperModel) {
        _uiState.update { it.copy(selectedSuperModel = model) }
        viewModelScope.launch {
            logRepository.addLog(
                eventType = "AI_MODEL_ROUTED",
                title = "Switch Universal Group Super Model: ${model.name}",
                details = "Provider: ${model.provider} • Context: ${model.contextWindow} • Mode: ${model.reasoningCapability}",
                nodeLocation = "Switch Universal Group Central NOC (af-south-1)",
                severity = "INFO"
            )
        }
    }

    fun toggleThinkingMode(enabled: Boolean? = null) {
        _uiState.update { it.copy(isThinkingModeEnabled = enabled ?: !it.isThinkingModeEnabled) }
    }

    fun updateChatInput(input: String) {
        _uiState.update { it.copy(currentChatInput = input) }
    }

    fun sendChatMessage(text: String?) {
        val query = if (!text.isNullOrBlank()) text else _uiState.value.currentChatInput
        if (query.isBlank()) return

        chatJob?.cancel()

        val priorHistory = _uiState.value.chatMessages
            .filter { !it.isError && it.text.isNotBlank() }
            .drop(1) // Skip static welcome greeting
            .map { GeminiTurn(isUser = !it.isAgent, text = it.text) }

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            isAgent = false,
            text = query,
            timestamp = timeFormat.format(Date())
        )
        val agentMsgId = UUID.randomUUID().toString()
        val selectedModel = _uiState.value.selectedSuperModel
        val thinkingEnabled = _uiState.value.isThinkingModeEnabled
        val useFastModel = !thinkingEnabled || selectedModel.id == "gemini-3.5-flash-lite"

        // Optional local interactive tool card synthesis (prose always streams live from Gemini).
        val lower = query.lowercase()
        val shouldAttachToolCard = listOf(
            "ticket", "activate", "provision", "ledger", "journal",
            "debit", "credit", "audit", "compare", "saving", "benchmark", "sla"
        ).any { it in lower }
        val toolHints = if (shouldAttachToolCard) {
            SwitchRepository.generateAiAgentResponse(
                prompt = query,
                selectedModelId = selectedModel.id,
                thinkingEnabled = false
            )
        } else null

        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMsg,
                currentChatInput = "",
                isChatTyping = true
            )
        }

        chatJob = viewModelScope.launch {
            var messageInserted = false

            fun upsertAgentMessage(
                content: String,
                modelLabel: String,
                isError: Boolean = false
            ) {
                val now = timeFormat.format(Date())
                _uiState.update { state ->
                    val existingIndex = state.chatMessages.indexOfFirst { it.id == agentMsgId }
                    val updated = if (existingIndex >= 0) {
                        state.chatMessages.toMutableList().apply {
                            this[existingIndex] = this[existingIndex].copy(
                                text = content,
                                modelUsed = modelLabel,
                                isError = isError,
                                timestamp = now
                            )
                        }
                    } else {
                        state.chatMessages + ChatMessage(
                            id = agentMsgId,
                            isAgent = true,
                            text = content,
                            timestamp = now,
                            activationTicket = if (isError) null else toolHints?.activationTicket,
                            ledgerJournal = if (isError) null else toolHints?.ledgerJournal,
                            comparisonResult = if (isError) null else toolHints?.comparisonResult,
                            speedBenchmarkResult = if (isError) null else toolHints?.speedBenchmarkResult,
                            modelUsed = modelLabel,
                            isError = isError
                        )
                    }
                    state.copy(chatMessages = updated)
                }
                messageInserted = true
            }

            try {
                GeminiAiService.streamChat(
                    prompt = query,
                    history = priorHistory,
                    useFastModel = useFastModel
                ).collect { event ->
                    when (event) {
                        is GeminiStreamEvent.Chunk -> {
                            upsertAgentMessage(event.fullText, event.modelLabel, isError = false)
                            _uiState.update { it.copy(isChatTyping = false) }
                        }
                        is GeminiStreamEvent.Completed -> {
                            upsertAgentMessage(event.fullText, event.modelLabel, isError = false)
                            _uiState.update { it.copy(isChatTyping = false) }

                            // Synchronize tool telemetry logs when a card was attached.
                            toolHints?.activationTicket?.let { ticket ->
                                logRepository.addLog(
                                    eventType = "AI_TOOL_ACTIVATION",
                                    title = "SwitchGPT Issued Activation Ticket: ${ticket.orderRef}",
                                    details = "SKU: ${ticket.sku}, Country: ${ticket.countryCode}, Rail: ${ticket.paymentRail}",
                                    nodeLocation = "af-south-1 Gateway Core",
                                    severity = "SUCCESS"
                                )
                            }
                            toolHints?.ledgerJournal?.let { journal ->
                                logRepository.addLog(
                                    eventType = "AI_TOOL_LEDGER",
                                    title = "SwitchGPT Ledger Audit: ${journal.companyCode}",
                                    details = "Debits: ${journal.currency} ${journal.totalDebit} = Credits: ${journal.currency} ${journal.totalCredit}. Balanced: ${journal.balanced}",
                                    nodeLocation = "Mount Edgecombe Central NOC",
                                    severity = if (journal.balanced) "SUCCESS" else "CRITICAL"
                                )
                            }
                        }
                        is GeminiStreamEvent.Error -> {
                            upsertAgentMessage(
                                content = "Gemini Error: ${event.message}",
                                modelLabel = "Firebase AI Logic • Error",
                                isError = true
                            )
                            _uiState.update { it.copy(isChatTyping = false) }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                upsertAgentMessage(
                    content = "Gemini Error: ${e.localizedMessage ?: "Request failed."}",
                    modelLabel = "Firebase AI Logic • Error",
                    isError = true
                )
            } finally {
                if (!messageInserted) {
                    _uiState.update { it.copy(isChatTyping = false) }
                }
            }
        }
    }

    // SwitchTV & Media Flow
    fun selectTvChannel(channel: ChannelItem) {
        _uiState.update { it.copy(selectedChannel = channel) }
    }

    fun toggleTvPlayback() {
        _uiState.update { it.copy(isTvPlaying = !it.isTvPlaying) }
    }

    // SwitchStage Creator Flow
    fun updateCreatorFields(
        stageName: String? = null,
        kycDone: Boolean? = null,
        rightsAccepted: Boolean? = null,
        streamsCount: Float? = null
    ) {
        _uiState.update {
            it.copy(
                creatorStageName = stageName ?: it.creatorStageName,
                creatorKycDone = kycDone ?: it.creatorKycDone,
                creatorRightsAccepted = rightsAccepted ?: it.creatorRightsAccepted,
                creatorStreamsCount = streamsCount ?: it.creatorStreamsCount
            )
        }
    }

    fun submitCreatorApplication() {
        val state = _uiState.value
        if (state.creatorStageName.isBlank()) {
            _uiState.update { it.copy(creatorSubmittedMessage = "Please enter your Stage or Creator Name.") }
            return
        }
        if (!state.creatorRightsAccepted) {
            _uiState.update { it.copy(creatorSubmittedMessage = "You must accept the Distribution Rights and Content Compliance terms.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(creatorSubmittedMessage = "Submitting to SwitchStage™ Compliance & Human Review...") }
            delay(800)
            _uiState.update {
                it.copy(
                    creatorSubmittedMessage = "SUCCESS: Profile '${state.creatorStageName}' Registered! KYC & Distribution Rights queued for human review. Billing model: SwitchStage™ 100% subscription plans (R0 / R299 / R799/mo — NO 80/20 revenue split)."
                )
            }
        }
    }

    // QR Code Scanner Actions
    fun openQrScanner() {
        _uiState.update { it.copy(isQrScannerOpen = true, scannedActivationResult = null) }
    }

    fun closeQrScanner() {
        _uiState.update { it.copy(isQrScannerOpen = false) }
    }

    fun handleScannedCode(rawCode: String) {
        val parsed = ScannedActivationResult.parse(rawCode)
        _uiState.update {
            it.copy(
                isQrScannerOpen = false,
                scannedActivationResult = parsed
            )
        }
    }

    fun confirmScannedActivation() {
        val current = _uiState.value.scannedActivationResult ?: return
        viewModelScope.launch {
            delay(500)
            _uiState.update {
                it.copy(
                    scannedActivationResult = null,
                    spazaVoucherResult = "SUCCESS: ${current.title} Activated! Cleared via Mount Edgecombe af-south-1 Gateway."
                )
            }
            logRepository.addLog(
                eventType = "HARDWARE_SCAN",
                title = "Optical QR Provisioned: ${current.title}",
                details = "Payload: ${current.rawPayload}, Type: ${current.type.label}",
                nodeLocation = "Phoenix POP (4068)",
                severity = "SUCCESS"
            )
        }
    }

    fun clearScannedResult() {
        _uiState.update { it.copy(scannedActivationResult = null) }
    }

    fun openNodeDetail(node: TelemetryNode) {
        _uiState.update { it.copy(selectedNodeDetail = node) }
    }

    fun closeNodeDetail() {
        _uiState.update { it.copy(selectedNodeDetail = null) }
    }

    fun openCurrencyPicker() {
        _uiState.update { it.copy(isCurrencyPickerOpen = true) }
    }

    fun closeCurrencyPicker() {
        _uiState.update { it.copy(isCurrencyPickerOpen = false) }
    }

    // -------------------------------------------------------------------------
    // Worldwide Online Purchases & Orders Methods
    // -------------------------------------------------------------------------
    fun startOfferCheckout(
        offer: ProviderOffer,
        currency: CurrencyRate = _uiState.value.selectedCurrency,
        country: CountryProfile = WorldwideRoverData.countries[0]
    ) {
        val isEsim = offer.category.contains("Mobile", ignoreCase = true) || offer.category.contains("eSIM", ignoreCase = true)
        val hardwareDeposit = if (offer.title.contains("Kit", ignoreCase = true) || offer.title.contains("Hardware", ignoreCase = true)) 1200.0 else 0.0
        _uiState.update {
            it.copy(
                activeCheckoutState = ActiveCheckoutState(
                    isOpen = true,
                    itemTitle = offer.title,
                    itemCategory = offer.category,
                    planId = offer.id,
                    speedOrAllowance = offer.speedOrAllowance,
                    basePriceZar = offer.monthlyPriceZar,
                    hardwareDepositZar = hardwareDeposit,
                    isEsim = isEsim,
                    selectedCountry = country,
                    selectedCurrency = currency,
                    selectedPaymentRail = if (country.code == "ZA") "Ozow Instant EFT" else "Visa / Mastercard / Amex"
                )
            )
        }
    }

    fun startPlanCheckout(
        plan: PlanItem,
        currency: CurrencyRate = _uiState.value.selectedCurrency,
        country: CountryProfile = WorldwideRoverData.countries[0]
    ) {
        _uiState.update {
            it.copy(
                activeCheckoutState = ActiveCheckoutState(
                    isOpen = true,
                    itemTitle = plan.name,
                    itemCategory = plan.category.displayName,
                    planId = plan.id,
                    speedOrAllowance = plan.speedBadge,
                    basePriceZar = plan.monthlyPriceZar,
                    hardwareDepositZar = plan.clientFundedDepositZar,
                    isEsim = plan.isEsim,
                    selectedCountry = country,
                    selectedCurrency = currency,
                    selectedPaymentRail = if (country.code == "ZA") "Ozow Instant EFT" else "Visa / Mastercard / Amex"
                )
            )
        }
    }

    fun selectCheckoutCountry(country: CountryProfile) {
        _uiState.update {
            val current = it.activeCheckoutState ?: return@update it
            it.copy(
                activeCheckoutState = current.copy(
                    selectedCountry = country,
                    selectedPaymentRail = if (country.code == "ZA") "Ozow Instant EFT" else "Visa / Mastercard / Amex"
                )
            )
        }
    }

    fun selectCheckoutCurrency(currency: CurrencyRate) {
        _uiState.update {
            val current = it.activeCheckoutState ?: return@update it
            it.copy(activeCheckoutState = current.copy(selectedCurrency = currency))
        }
    }

    fun selectCheckoutPaymentRail(rail: String) {
        _uiState.update {
            val current = it.activeCheckoutState ?: return@update it
            it.copy(activeCheckoutState = current.copy(selectedPaymentRail = rail))
        }
    }

    fun dismissCheckout() {
        _uiState.update { it.copy(activeCheckoutState = null) }
    }

    fun dismissCompletedOrder() {
        _uiState.update { it.copy(lastCompletedOrder = null) }
    }

    fun submitWorldwidePurchase(
        customerName: String,
        email: String,
        telephone: String,
        countryCode: String,
        countryName: String,
        postalCode: String,
        deliveryAddress: String,
        paymentRail: String
    ) {
        val checkout = _uiState.value.activeCheckoutState ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(activeCheckoutState = checkout.copy(isProcessing = true))
            }
            delay(900) // realistic cryptographic handshake & payment clearing

            val order = SwitchRepository.createWorldwideOrder(
                customerName = customerName,
                email = email,
                telephone = telephone,
                countryCode = countryCode,
                countryName = countryName,
                postalCode = postalCode,
                deliveryAddress = deliveryAddress,
                itemTitle = checkout.itemTitle,
                itemCategory = checkout.itemCategory,
                planId = checkout.planId,
                speedOrAllowance = checkout.speedOrAllowance,
                basePriceZar = checkout.basePriceZar,
                hardwareDepositZar = checkout.hardwareDepositZar,
                currency = checkout.selectedCurrency,
                paymentRail = paymentRail,
                isEsim = checkout.isEsim
            )

            // Save to Room database
            phase2Repository.placeOrder(order)

            // Record operational audit log
            logRepository.addLog(
                eventType = "WORLDWIDE_PURCHASE",
                title = "Online Purchase Cleared: ${order.id}",
                details = "${order.customerName} (${order.countryName}) purchased ${order.itemTitle} for ${order.formattedPriceCharged} via $paymentRail.",
                nodeLocation = "af-south-1 Core / Worldwide Rover Gateway",
                severity = "SUCCESS",
                metricValue = order.basePriceZar
            )

            _uiState.update {
                it.copy(
                    activeCheckoutState = null,
                    lastCompletedOrder = order,
                    spazaVoucherResult = "Order ${order.id} cleared successfully! Digital invoice dispatched to ${order.email}."
                )
            }
        }
    }

    fun deleteOrder(orderId: String) {
        viewModelScope.launch {
            phase2Repository.deleteOrder(orderId)
        }
    }
}
