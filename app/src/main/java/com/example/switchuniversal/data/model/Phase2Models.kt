package com.example.switchuniversal.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

// ============================================================================
// 1. PROVIDER MANAGEMENT
// ============================================================================

enum class ProviderVerificationStatus(val label: String, val colorCode: Long) {
    UNVERIFIED("Unverified", 0xFF9E9E9E),
    IN_REVIEW("In Review", 0xFFFFB300),
    VERIFIED("Verified Provider", 0xFF00E676),
    REJECTED("Rejected", 0xFFFF5252),
    SUSPENDED("Suspended", 0xFFE040FB)
}

@Keep
@Entity(tableName = "providers")
data class Provider(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val companyName: String = "",
    val country: String = "South Africa",
    val serviceCategories: String = "Internet, Mobile",
    val website: String = "",
    val contactEmail: String = "",
    val contactPhone: String = "",
    val coverageAreas: String = "National & Global",
    val verificationStatus: ProviderVerificationStatus = ProviderVerificationStatus.IN_REVIEW,
    val verificationEvidence: String = "Commercial Chamber Registration & License Checked",
    val reviewHistoryNotes: String = "Initial compliance onboarding completed.",
    val lastVerifiedDate: String = "2026-11-20",
    val isPartner: Boolean = false,
    val activeOfferCount: Int = 1
)

@Keep
@Entity(tableName = "provider_offers")
data class ProviderOffer(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val providerId: String = "",
    val providerName: String = "",
    val title: String = "",
    val category: String = "Internet",
    val monthlyPriceZar: Double = 0.0,
    val speedOrAllowance: String = "1 Gbps / Unlimited",
    val contractLengthMonths: Int = 0,
    val status: String = "ACTIVE", // ACTIVE, EXPIRED, UPDATED
    val expiryDate: String = "2027-12-31",
    val verificationBadge: String = "VERIFIED OFFER" // VERIFIED OFFER, PARTNER OFFER, ESTIMATE, DEMO DATA
)

// ============================================================================
// 2. CUSTOMER CRM
// ============================================================================

enum class CrmPipelineStage(val label: String, val colorCode: Long) {
    NEW("New", 0xFF00E5FF),
    QUALIFIED("Qualified", 0xFF2979FF),
    CONTACTED("Contacted", 0xFFFFB300),
    OFFER_SENT("Offer Sent", 0xFFAB47BC),
    FOLLOW_UP("Follow Up", 0xFFFF9100),
    CONVERTED("Converted", 0xFF00E676),
    LOST("Lost", 0xFFFF5252)
}

@Keep
@Entity(tableName = "customer_enquiries")
data class CustomerEnquiry(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val customerName: String = "",
    val email: String = "",
    val phone: String = "",
    val country: String = "South Africa",
    val postcode: String = "4068",
    val serviceCategory: String = "Fibre / Internet",
    val currentProvider: String = "Legacy Telco",
    val budgetZar: Double = 899.0,
    val requirements: String = "10G Dual-Bonded failover for home office",
    val selectedOfferTitle: String = "SwitchWAN™ 1 Gbps Symmetrical",
    val leadSource: String = "Website Comparison", // Website, Organic Search, Partner Referral, WhatsApp
    val pipelineStage: CrmPipelineStage = CrmPipelineStage.NEW,
    val consentGiven: Boolean = true,
    val consentTimestamp: String = "2026-12-02 12:00",
    val notes: String = "Customer requesting callback regarding <4.2ms SLA guarantee.",
    val followUpDate: String = "2026-12-05",
    val createdAtTimestamp: Long = System.currentTimeMillis()
)

// ============================================================================
// 3. PARTNER MANAGEMENT
// ============================================================================

enum class PartnerType(val label: String) {
    REFERRAL("Referral Partner"),
    RESELLER("Authorized Reseller"),
    WHITE_LABEL("White-Label Licensee"),
    WHOLESALE("Wholesale Telco"),
    API("API Integration Partner")
}

enum class PartnerAgreementStatus(val label: String, val colorCode: Long) {
    SUBMITTED("Submitted", 0xFF00E5FF),
    UNDER_REVIEW("Under Review", 0xFFFFB300),
    APPROVED("Approved & Active", 0xFF00E676),
    REJECTED("Rejected", 0xFFFF5252),
    SUSPENDED("Suspended", 0xFFE040FB)
}

@Keep
@Entity(tableName = "partners")
data class Partner(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val businessName: String = "",
    val partnerType: PartnerType = PartnerType.REFERRAL,
    val country: String = "South Africa",
    val contactPerson: String = "",
    val contactEmail: String = "",
    val contactPhone: String = "",
    val agreementStatus: PartnerAgreementStatus = PartnerAgreementStatus.APPROVED,
    val contractRecordRef: String = "SW-AGR-2026-0891",
    val commissionScheduleRatePct: Double = 12.5, // Agreed commercial commission rate
    val referralCode: String = "PARTNER-SW4068",
    val totalReferralsCount: Int = 18,
    val activeDealsCount: Int = 5,
    val registeredDate: String = "2026-10-15"
)

// ============================================================================
// 4. COMMERCIAL MANAGEMENT
// ============================================================================

enum class CommissionStatus(val label: String, val colorCode: Long) {
    PENDING("Pending", 0xFFFFB300),
    APPROVED("Approved", 0xFF00E5FF),
    PAYABLE("Payable", 0xFF2979FF),
    PAID("Paid", 0xFF00E676),
    REVERSED("Reversed", 0xFFFF5252)
}

@Keep
@Entity(tableName = "commissions")
data class CommissionRecord(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val partnerId: String = "",
    val partnerName: String = "",
    val leadId: String = "",
    val dealTitle: String = "Enterprise Dual-Bonded Fibre 10G",
    val dealAmountZar: Double = 4999.0,
    val commissionRatePct: Double = 12.5,
    val calculatedCommissionZar: Double = 624.88,
    val status: CommissionStatus = CommissionStatus.APPROVED,
    val approvedBy: String = "Switch Commercial Ops",
    val approvalDate: String = "2026-12-01",
    val payoutRef: String = "OZOW-EFT-884920",
    val createdAt: Long = System.currentTimeMillis()
)

data class CommercialDashboardSummary(
    val totalLeads: Int = 42,
    val qualifiedLeads: Int = 28,
    val conversionRatePct: Double = 23.8,
    val totalGrossRevenueZar: Double = 184500.0,
    val pendingCommissionsZar: Double = 8450.0,
    val paidCommissionsZar: Double = 23800.0
)

// ============================================================================
// 5. WORLDWIDE ONLINE PURCHASES & ORDERS
// ============================================================================

enum class OrderPaymentStatus(val label: String, val colorCode: Long) {
    PAID_CONFIRMED("Paid & Confirmed", 0xFF00E676),
    CLEARING_PROCESSING("Clearing Handshake", 0xFFFFB300),
    PROVISIONED("Circuit Provisioned", 0xFF00E5FF),
    DISPATCHED("Hardware In Transit", 0xFF2979FF),
    REFUNDED("Refunded", 0xFFFF5252)
}

@Keep
@Entity(tableName = "customer_orders")
data class CustomerOrder(
    @PrimaryKey
    val id: String = "SU-ORD-2026-" + (100000 + (Math.random() * 900000).toInt()),
    val customerName: String = "",
    val email: String = "",
    val telephone: String = "",
    val countryCode: String = "ZA",
    val countryName: String = "South Africa",
    val postalCode: String = "4068",
    val deliveryAddress: String = "",
    val itemTitle: String = "",
    val itemCategory: String = "Internet",
    val planId: String = "",
    val speedOrAllowance: String = "",
    val basePriceZar: Double = 0.0,
    val hardwareDepositZar: Double = 0.0,
    val currencyCode: String = "ZAR",
    val currencySymbol: String = "R",
    val finalPriceCharged: Double = 0.0,
    val formattedPriceCharged: String = "",
    val paymentRail: String = "Ozow Instant EFT",
    val paymentStatus: OrderPaymentStatus = OrderPaymentStatus.PAID_CONFIRMED,
    val isEsim: Boolean = false,
    val esimLpa: String? = null,
    val esimQrPin: String? = null,
    val pppoeUser: String? = null,
    val circuitId: String? = null,
    val hardwareTrackingRef: String? = null,
    val auditHash: String = "",
    val createdAtTimestamp: Long = System.currentTimeMillis()
)

