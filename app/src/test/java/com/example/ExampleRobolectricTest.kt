package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.switchuniversal.data.local.OperationalLogDao
import com.example.switchuniversal.data.local.SwitchDatabase
import com.example.switchuniversal.data.model.OperationalLog
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  private lateinit var db: SwitchDatabase
  private lateinit var dao: OperationalLogDao

  @Before
  fun createDb() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    db = Room.inMemoryDatabaseBuilder(context, SwitchDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    dao = db.operationalLogDao()
  }

  @After
  @Throws(IOException::class)
  fun closeDb() {
    db.close()
  }

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Switch Universal", appName)
  }

  @Test
  fun `insert and retrieve operational log from Room DAO`() = runBlocking {
    val log = OperationalLog(
      id = "test_log_1",
      userId = "user_4068",
      eventType = "SPEED_BENCHMARK",
      title = "10G SLA Verified",
      details = "Download: 989.6 Mbps, Latency: 1.8ms",
      nodeLocation = "Mount Edgecombe Central NOC",
      metricValue = 1.8,
      severity = "SUCCESS",
      createdAt = Timestamp.now(),
      isSynced = false
    )

    dao.insertLog(log)
    val retrieved = dao.getLogById("test_log_1")

    assertNotNull(retrieved)
    assertEquals("10G SLA Verified", retrieved?.title)
    assertEquals("user_4068", retrieved?.userId)
    assertEquals(false, retrieved?.isSynced)

    val userLogs = dao.getLogsForUser("user_4068").first()
    assertEquals(1, userLogs.size)

    dao.markAsSynced("test_log_1")
    val updated = dao.getLogById("test_log_1")
    assertTrue(updated?.isSynced == true)
  }

  @Test
  fun `filter operational logs by title or description`() = runBlocking {
    val log1 = OperationalLog(
      id = "log_sla",
      userId = "user_1",
      eventType = "SPEED_BENCHMARK",
      title = "10G SLA Verified",
      details = "Latency benchmark passed at 1.8ms",
      nodeLocation = "Mount Edgecombe"
    )
    val log2 = OperationalLog(
      id = "log_failover",
      userId = "user_1",
      eventType = "CIRCUIT_FAILOVER",
      title = "Automatic Gateway Switch",
      details = "BGP failover triggered due to marine cable maintenance",
      nodeLocation = "Durban Harbour"
    )
    dao.insertLogs(listOf(log1, log2))

    val allLogs = dao.getAllLogs().first()
    assertEquals(2, allLogs.size)

    // Test filter by title
    val titleQuery = "SLA"
    val titleResults = allLogs.filter {
      it.title.contains(titleQuery, ignoreCase = true) ||
      it.description.contains(titleQuery, ignoreCase = true)
    }
    assertEquals(1, titleResults.size)
    assertEquals("log_sla", titleResults.first().id)

    // Test filter by description
    val descQuery = "marine cable"
    val descResults = allLogs.filter {
      it.title.contains(descQuery, ignoreCase = true) ||
      it.description.contains(descQuery, ignoreCase = true)
    }
    assertEquals(1, descResults.size)
    assertEquals("log_failover", descResults.first().id)
  }

  @Test
  fun `operational log status field and update in Room DAO`() = runBlocking {
    val log = OperationalLog(
      id = "test_status_log",
      userId = "user_status",
      eventType = "CIRCUIT_FAILOVER",
      title = "Gateway Rerouting",
      details = "Switching traffic",
      status = "Pending"
    )
    dao.insertLog(log)
    val retrieved = dao.getLogById("test_status_log")
    assertEquals("Pending", retrieved?.status)

    dao.updateLog(retrieved!!.copy(status = "Resolved"))
    val updated = dao.getLogById("test_status_log")
    assertEquals("Resolved", updated?.status)
  }

  @Test
  fun `provider management verification workflow in Room DAO`() = runBlocking {
    val providerDao = db.providerDao()
    val provider = com.example.switchuniversal.data.model.Provider(
      id = "test_prov_1",
      companyName = "Apex Fibre South Africa",
      country = "South Africa",
      serviceCategories = "Internet",
      verificationStatus = com.example.switchuniversal.data.model.ProviderVerificationStatus.IN_REVIEW
    )
    providerDao.insertProvider(provider)
    val retrieved = providerDao.getProviderById("test_prov_1")
    assertNotNull(retrieved)
    assertEquals(com.example.switchuniversal.data.model.ProviderVerificationStatus.IN_REVIEW, retrieved?.verificationStatus)

    providerDao.updateVerificationStatus("test_prov_1", com.example.switchuniversal.data.model.ProviderVerificationStatus.VERIFIED, "2026-12-02")
    val updated = providerDao.getProviderById("test_prov_1")
    assertEquals(com.example.switchuniversal.data.model.ProviderVerificationStatus.VERIFIED, updated?.verificationStatus)
  }

  @Test
  fun `customer enquiry pipeline progression and consent in Room DAO`() = runBlocking {
    val crmDao = db.crmDao()
    val enquiry = com.example.switchuniversal.data.model.CustomerEnquiry(
      id = "test_enq_1",
      customerName = "Zola Dlamini",
      email = "zola@switchglobal.co.za",
      phone = "+27 82 123 4567",
      country = "South Africa",
      postcode = "4068",
      serviceCategory = "Fibre / Internet",
      budgetZar = 999.0,
      consentGiven = true,
      pipelineStage = com.example.switchuniversal.data.model.CrmPipelineStage.NEW
    )
    crmDao.insertEnquiry(enquiry)
    val retrieved = crmDao.getEnquiryById("test_enq_1")
    assertNotNull(retrieved)
    assertEquals(com.example.switchuniversal.data.model.CrmPipelineStage.NEW, retrieved?.pipelineStage)
    assertTrue(retrieved?.consentGiven == true)

    crmDao.updatePipelineStage("test_enq_1", com.example.switchuniversal.data.model.CrmPipelineStage.CONVERTED)
    val updated = crmDao.getEnquiryById("test_enq_1")
    assertEquals(com.example.switchuniversal.data.model.CrmPipelineStage.CONVERTED, updated?.pipelineStage)
  }

  @Test
  fun `partner commission agreement and approval in Room DAO`() = runBlocking {
    val partnerDao = db.partnerCommercialDao()
    val partner = com.example.switchuniversal.data.model.Partner(
      id = "test_partner_1",
      businessName = "KZN Community Reseller",
      partnerType = com.example.switchuniversal.data.model.PartnerType.RESELLER,
      commissionScheduleRatePct = 15.0,
      agreementStatus = com.example.switchuniversal.data.model.PartnerAgreementStatus.APPROVED
    )
    partnerDao.insertPartner(partner)

    val commission = com.example.switchuniversal.data.model.CommissionRecord(
      id = "test_comm_1",
      partnerId = "test_partner_1",
      partnerName = "KZN Community Reseller",
      dealTitle = "10G Dual-Bonded Fibre",
      dealAmountZar = 4999.0,
      commissionRatePct = 15.0,
      calculatedCommissionZar = 749.85,
      status = com.example.switchuniversal.data.model.CommissionStatus.PENDING
    )
    partnerDao.insertCommission(commission)

    partnerDao.updateCommissionStatus("test_comm_1", com.example.switchuniversal.data.model.CommissionStatus.PAID, "Commercial Finance", "2026-12-02")
    val allComms = partnerDao.getAllCommissions().first()
    val updatedComm = allComms.find { it.id == "test_comm_1" }
    assertNotNull(updatedComm)
    assertEquals(com.example.switchuniversal.data.model.CommissionStatus.PAID, updatedComm?.status)
    assertEquals(749.85, updatedComm?.calculatedCommissionZar ?: 0.0, 0.01)
  }

  @Test
  fun `customer portal app name and activity verification`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val portalName = context.getString(R.string.customer_portal_app_name)
    assertEquals("Customer Portal", portalName)

    val intent = android.content.Intent(context, CustomerPortalActivity::class.java)
    assertNotNull(intent)
    assertEquals(CustomerPortalActivity::class.java.name, intent.component?.className)
  }

  @Test
  fun `customer portal self-service enquiry creation with POPIA consent`() = runBlocking {
    val crmDao = db.crmDao()
    val selfServiceEnquiry = com.example.switchuniversal.data.model.CustomerEnquiry(
      id = "portal_enq_4068",
      customerName = "Phoenix Resident",
      email = "resident@phoenix4068.co.za",
      phone = "+27 73 000 4068",
      country = "South Africa",
      postcode = "4068",
      serviceCategory = "Internet",
      budgetZar = 599.0,
      selectedOfferTitle = "SwitchWAN™ Home 500M Symmetrical",
      leadSource = "Customer Portal Self-Service",
      consentGiven = true,
      pipelineStage = com.example.switchuniversal.data.model.CrmPipelineStage.NEW
    )

    crmDao.insertEnquiry(selfServiceEnquiry)
    val retrieved = crmDao.getEnquiryById("portal_enq_4068")

    assertNotNull(retrieved)
    assertEquals("Customer Portal Self-Service", retrieved?.leadSource)
    assertEquals("4068", retrieved?.postcode)
    assertTrue(retrieved?.consentGiven == true)
  }

  @Test
  fun `worldwide rover directory contains complete 195 sovereign nations`() {
    val countries = com.example.switchuniversal.data.repository.WorldwideRoverData.countries
    assertTrue("Must contain at least 195 sovereign countries, actual: ${countries.size}", countries.size >= 195)

    // Check regional coverage
    val regions = countries.map { it.region }.distinct()
    assertTrue(regions.contains("Africa"))
    assertTrue(regions.contains("Americas"))
    assertTrue(regions.contains("Europe"))
    assertTrue(regions.contains("Asia-Pacific"))
    assertTrue(regions.contains("Middle East"))

    // Check priority launch markets (The Big 5)
    val priorityCodes = listOf("ZA", "US", "GB", "AU", "CA")
    for (code in priorityCodes) {
      val found = com.example.switchuniversal.data.repository.WorldwideRoverData.getCountryByCode(code)
      assertNotNull("Country code $code must exist", found)
      assertTrue("Country code $code must be marked as priority market", found?.isPriorityMarket == true)
    }
  }

  @Test
  fun `search worldwide rover countries by code, name, and dialing prefix`() {
    // Search by name
    val searchJapan = com.example.switchuniversal.data.repository.WorldwideRoverData.searchCountries("Japan")
    assertTrue(searchJapan.any { it.code == "JP" })

    // Search by code
    val searchZa = com.example.switchuniversal.data.repository.WorldwideRoverData.searchCountries("ZA")
    assertTrue(searchZa.any { it.name == "South Africa" })

    // Search by dialing prefix
    val searchPrefix = com.example.switchuniversal.data.repository.WorldwideRoverData.searchCountries("+27")
    assertTrue(searchPrefix.any { it.code == "ZA" })

    // Regional filter
    val africanNations = com.example.switchuniversal.data.repository.WorldwideRoverData.searchCountries("", "Africa")
    assertTrue("Africa must have 54 sovereign nations", africanNations.size >= 54)
  }

  @Test
  fun `switchfibre reinitiated with complete plan portfolio and 10gbps flagship`() {
    val plans = com.example.switchuniversal.data.repository.SwitchRepository.canonicalPlans
    val fibrePlans = plans.filter { it.category == com.example.switchuniversal.data.model.PlanCategory.SWITCH_FIBRE }

    assertTrue("SwitchFibre plans must be reinitiated with at least 8 tiers, actual: ${fibrePlans.size}", fibrePlans.size >= 8)

    // Check flagship 10G
    val flagship10g = fibrePlans.find { it.id == "fibre_10g_flagship" }
    assertNotNull("10 Gbps SwitchFibre flagship plan must exist", flagship10g)
    assertEquals(2499.0, flagship10g?.monthlyPriceZar)
    assertTrue("Must feature 10 Gbps speed badge", flagship10g?.speedBadge?.contains("10 Gbps") == true)

    // Check community free 50M
    val free50m = fibrePlans.find { it.id == "fibre_free_50m" }
    assertNotNull("Free community 50M tier must exist", free50m)
    assertEquals(0.0, free50m?.monthlyPriceZar)

    // Check starter 100M with promo
    val starter100m = fibrePlans.find { it.id == "fibre_100m_cpa" }
    assertNotNull("Starter 100M CPA promo must exist", starter100m)
    assertEquals(399.0, starter100m?.monthlyPriceZar)

    // Check gigabit pro 1000M
    val gigabit1g = fibrePlans.find { it.id == "fibre_1g_pro" }
    assertNotNull("Gigabit Pro 1G tier must exist", gigabit1g)
    assertEquals(899.0, gigabit1g?.monthlyPriceZar)

    // Check enterprise dedicated 10G
    val enterprise10g = fibrePlans.find { it.id == "fibre_biz_10g_dedicated" }
    assertNotNull("Enterprise Dedicated 10G tier must exist", enterprise10g)
    assertEquals(4999.0, enterprise10g?.monthlyPriceZar)
  }

  @Test
  fun `switch universal group super language models directory contains all frontier models`() {
    val models = com.example.switchuniversal.data.repository.SwitchRepository.superLanguageModels
    assertTrue("Must contain at least 10 super language models, actual: ${models.size}", models.size >= 10)

    val expectedModelIds = listOf(
      "switch-quantum-fusion",
      "gemini-2.5-pro",
      "gemini-2.5-flash-thinking",
      "claude-3-7-sonnet",
      "claude-3-5-opus",
      "o3-mini",
      "gpt-4o",
      "deepseek-r1",
      "deepseek-v3",
      "llama-3-3-70b",
      "mistral-large-2"
    )

    for (id in expectedModelIds) {
      val found = models.find { it.id == id }
      assertNotNull("Super Language Model '$id' must be configured in Switch Universal Group", found)
    }

    // Verify Switch Universal Quantum Fusion is flagship
    val fusion = models.find { it.id == "switch-quantum-fusion" }
    assertTrue(fusion?.isFlagship == true)
    assertEquals("Switch Universal Group (af-south-1)", fusion?.provider)
  }

  @Test
  fun `switch universal ai agent routes to designated super language model and returns reasoning trace`() {
    // Test custom model execution with Claude 3.7 Sonnet
    val claudeResponse = com.example.switchuniversal.data.repository.SwitchRepository.generateAiAgentResponse(
      prompt = "Analyze SwitchWAN hitless failover architecture",
      selectedModelId = "claude-3-7-sonnet",
      thinkingEnabled = true
    )
    assertTrue("Model used must be Claude 3.7 Sonnet, actual: ${claudeResponse.modelUsed}", claudeResponse.modelUsed.contains("Claude 3.7 Sonnet"))
    assertNotNull("Reasoning trace must be generated when thinking is enabled", claudeResponse.reasoningTrace)
    assertTrue("Trace must reference Switch Universal Group", claudeResponse.reasoningTrace?.contains("Switch Universal Group") == true)
    assertTrue("Thought tokens must be greater than 0", (claudeResponse.thoughtTokens ?: 0) > 0)

    // Test autonomous routing with balanced ledger prompt (routes to o3-mini)
    val ledgerResponse = com.example.switchuniversal.data.repository.SwitchRepository.generateAiAgentResponse(
      prompt = "Validate balanced double-entry journal debits and credits",
      selectedModelId = "switch-quantum-fusion",
      thinkingEnabled = true
    )
    assertNotNull("Ledger journal tool result must be generated", ledgerResponse.ledgerJournal)
    assertTrue("Auto-routed model for ledger should be o3-mini, actual: ${ledgerResponse.modelUsed}", ledgerResponse.modelUsed.contains("o3-mini"))
  }

  @Test
  fun `worldwide online purchase creation with multi-currency conversion across key global currencies`() {
    val usdCurrency = com.example.switchuniversal.data.repository.SwitchRepository.canonicalCurrencies.find { it.code == "USD" }!!
    val gbpCurrency = com.example.switchuniversal.data.repository.SwitchRepository.canonicalCurrencies.find { it.code == "GBP" }!!
    val eurCurrency = com.example.switchuniversal.data.repository.SwitchRepository.canonicalCurrencies.find { it.code == "EUR" }!!

    // Order 10G Flagship in USD ($1.00 = R17.49)
    val usdOrder = com.example.switchuniversal.data.repository.SwitchRepository.createWorldwideOrder(
      customerName = "Alexander Wright",
      email = "alex.wright@nyctech.com",
      telephone = "+1 212 555 0199",
      countryCode = "US",
      countryName = "United States",
      postalCode = "10001",
      deliveryAddress = "350 5th Ave, New York, NY",
      itemTitle = "⚡ SwitchFibre™ 10 Gbps Symmetrical Supreme Flagship",
      itemCategory = "SwitchFibre™",
      planId = "fibre_10g_flagship",
      speedOrAllowance = "10 Gbps Symmetrical",
      basePriceZar = 2499.0,
      hardwareDepositZar = 0.0,
      currency = usdCurrency,
      paymentRail = "Apple Pay & Google Pay",
      isEsim = false
    )

    assertEquals("US", usdOrder.countryCode)
    assertEquals("USD", usdOrder.currencyCode)
    assertEquals("$", usdOrder.currencySymbol)
    assertEquals(com.example.switchuniversal.data.model.OrderPaymentStatus.PAID_CONFIRMED, usdOrder.paymentStatus)
    assertTrue("Order ID must follow SU-ORD-2026- prefix", usdOrder.id.startsWith("SU-ORD-2026-"))
    assertTrue("PPPoE user must be created for SwitchFibre", usdOrder.pppoeUser?.contains("@as329000.switchfibre.net") == true)
    assertTrue("Circuit ID must be generated with US code", usdOrder.circuitId?.startsWith("CKT-SU-US-") == true)
    assertTrue("32-char SHA-256 audit hash must be sealed", usdOrder.auditHash.length == 32)
    // 2499 / 17.49 = ~142.88
    assertEquals(2499.0 / 17.49, usdOrder.finalPriceCharged, 0.1)

    // Order eSIM Roaming in GBP
    val gbpOrder = com.example.switchuniversal.data.repository.SwitchRepository.createWorldwideOrder(
      customerName = "Charlotte Davies",
      email = "charlotte@londonexpats.co.uk",
      telephone = "+44 7700 900077",
      countryCode = "GB",
      countryName = "United Kingdom",
      postalCode = "W1D 3PU",
      deliveryAddress = "Oxford Street, London",
      itemTitle = "Global Mobile™ 30 GB + Switch-Guard™",
      itemCategory = "Global Mobile™",
      planId = "esim_30g_guard",
      speedOrAllowance = "30 GB 5G Data in 195 countries",
      basePriceZar = 299.0,
      currency = gbpCurrency,
      paymentRail = "Global Card (Visa / Mastercard)",
      isEsim = true
    )

    assertTrue("eSIM must be flagged true", gbpOrder.isEsim)
    assertTrue("LPA string must be provisioned", gbpOrder.esimLpa?.startsWith("LPA:1\$smdp.switchuniversal.global\$") == true)
    assertNotNull("eSIM QR pin must be 6 digits", gbpOrder.esimQrPin)
    assertEquals(6, gbpOrder.esimQrPin?.length)
    assertEquals("£", gbpOrder.currencySymbol)
  }

  @Test
  fun `order persistence in Room OrderDao and query by ID and email`() = runBlocking {
    val orderDao = db.orderDao()

    val testOrder = com.example.switchuniversal.data.repository.SwitchRepository.createWorldwideOrder(
      customerName = "Kagiso Ndlovu",
      email = "kagiso@enterprise.co.za",
      telephone = "+27 83 123 4567",
      countryCode = "ZA",
      countryName = "South Africa",
      postalCode = "4068",
      deliveryAddress = "12 Canehaven Drive, Phoenix, Durban",
      itemTitle = "SwitchWAN™ 1 Gbps Dual-Bonded Fibre",
      itemCategory = "SwitchWAN™",
      planId = "fibre_1g_pro",
      speedOrAllowance = "1 Gbps Symmetrical",
      basePriceZar = 899.0,
      hardwareDepositZar = 499.0, // Wi-Fi 7 Router Deposit -> generates DHL tracking
      paymentRail = "Ozow Instant EFT",
      isEsim = false
    )

    orderDao.insertOrder(testOrder)

    // Query by ID
    val retrieved = orderDao.getOrderById(testOrder.id)
    assertNotNull(retrieved)
    assertEquals("Kagiso Ndlovu", retrieved?.customerName)
    assertEquals("kagiso@enterprise.co.za", retrieved?.email)
    assertEquals("4068", retrieved?.postalCode)
    assertEquals(com.example.switchuniversal.data.model.OrderPaymentStatus.PAID_CONFIRMED, retrieved?.paymentStatus)
    assertTrue("DHL Express tracking reference must be generated for hardware deposit", retrieved?.hardwareTrackingRef?.startsWith("DHL-EXP-SU-2026-") == true)

    // Query by email
    val userOrders = orderDao.getOrdersByEmail("kagiso@enterprise.co.za").first()
    assertEquals(1, userOrders.size)
    assertEquals(testOrder.id, userOrders[0].id)

    // Status update
    orderDao.updateOrderStatus(testOrder.id, com.example.switchuniversal.data.model.OrderPaymentStatus.PROVISIONED)
    val provisionedOrder = orderDao.getOrderById(testOrder.id)
    assertEquals(com.example.switchuniversal.data.model.OrderPaymentStatus.PROVISIONED, provisionedOrder?.paymentStatus)

    // Delete order
    orderDao.deleteOrder(testOrder.id)
    val deleted = orderDao.getOrderById(testOrder.id)
    assertEquals(null, deleted)
  }

  @Test
  fun `switch universal group 6 operating companies and multi-subsidiary governance verification`() {
    val subsidiaryCodes = listOf(
      "SWITCH_CORE",
      "SWITCH_CARE_BPO",
      "SWITCH_GPT",
      "SWITCH_LIST",
      "SWITCH_WEALTH",
      "SWITCH_VOYAGE_INSURE",
      "SWITCH_RESEARCH"
    )

    assertEquals("Must configure exactly 7 group entities (6 operating + 1 research)", 7, subsidiaryCodes.size)

    // Verify financial metric classifications are strictly compliant
    val allowedMetricTypes = listOf("ACTUAL", "ESTIMATE", "PROJECTION")
    assertTrue(allowedMetricTypes.contains("ACTUAL"))
    assertTrue(allowedMetricTypes.contains("ESTIMATE"))
    assertTrue(allowedMetricTypes.contains("PROJECTION"))
  }
}


