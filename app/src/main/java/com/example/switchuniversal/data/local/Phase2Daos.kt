package com.example.switchuniversal.data.local

import androidx.room.*
import com.example.switchuniversal.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProviderDao {
    @Query("SELECT * FROM providers ORDER BY companyName ASC")
    fun getAllProviders(): Flow<List<Provider>>

    @Query("SELECT * FROM providers WHERE id = :id LIMIT 1")
    suspend fun getProviderById(id: String): Provider?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProvider(provider: Provider)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProviders(providers: List<Provider>)

    @Update
    suspend fun updateProvider(provider: Provider)

    @Query("UPDATE providers SET verificationStatus = :status, lastVerifiedDate = :verifiedDate WHERE id = :id")
    suspend fun updateVerificationStatus(id: String, status: ProviderVerificationStatus, verifiedDate: String)

    @Query("DELETE FROM providers WHERE id = :id")
    suspend fun deleteProvider(id: String)

    @Query("SELECT * FROM provider_offers ORDER BY monthlyPriceZar ASC")
    fun getAllOffers(): Flow<List<ProviderOffer>>

    @Query("SELECT * FROM provider_offers WHERE providerId = :providerId ORDER BY monthlyPriceZar ASC")
    fun getOffersByProvider(providerId: String): Flow<List<ProviderOffer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffer(offer: ProviderOffer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOffers(offers: List<ProviderOffer>)

    @Update
    suspend fun updateOffer(offer: ProviderOffer)

    @Query("DELETE FROM provider_offers WHERE id = :id")
    suspend fun deleteOffer(id: String)
}

@Dao
interface CrmDao {
    @Query("SELECT * FROM customer_enquiries ORDER BY createdAtTimestamp DESC")
    fun getAllEnquiries(): Flow<List<CustomerEnquiry>>

    @Query("SELECT * FROM customer_enquiries WHERE id = :id LIMIT 1")
    suspend fun getEnquiryById(id: String): CustomerEnquiry?

    @Query("SELECT * FROM customer_enquiries WHERE pipelineStage = :stage ORDER BY createdAtTimestamp DESC")
    fun getEnquiriesByStage(stage: CrmPipelineStage): Flow<List<CustomerEnquiry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnquiry(enquiry: CustomerEnquiry)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnquiries(enquiries: List<CustomerEnquiry>)

    @Update
    suspend fun updateEnquiry(enquiry: CustomerEnquiry)

    @Query("UPDATE customer_enquiries SET pipelineStage = :stage WHERE id = :id")
    suspend fun updatePipelineStage(id: String, stage: CrmPipelineStage)

    @Query("DELETE FROM customer_enquiries WHERE id = :id")
    suspend fun deleteEnquiry(id: String)
}

@Dao
interface PartnerCommercialDao {
    @Query("SELECT * FROM partners ORDER BY businessName ASC")
    fun getAllPartners(): Flow<List<Partner>>

    @Query("SELECT * FROM partners WHERE id = :id LIMIT 1")
    suspend fun getPartnerById(id: String): Partner?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartner(partner: Partner)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartners(partners: List<Partner>)

    @Update
    suspend fun updatePartner(partner: Partner)

    @Query("UPDATE partners SET agreementStatus = :status WHERE id = :id")
    suspend fun updateAgreementStatus(id: String, status: PartnerAgreementStatus)

    @Query("DELETE FROM partners WHERE id = :id")
    suspend fun deletePartner(id: String)

    @Query("SELECT * FROM commissions ORDER BY createdAt DESC")
    fun getAllCommissions(): Flow<List<CommissionRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommission(commission: CommissionRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommissions(commissions: List<CommissionRecord>)

    @Query("UPDATE commissions SET status = :status, approvedBy = :approvedBy, approvalDate = :approvalDate WHERE id = :id")
    suspend fun updateCommissionStatus(id: String, status: CommissionStatus, approvedBy: String, approvalDate: String)

    @Query("DELETE FROM commissions WHERE id = :id")
    suspend fun deleteCommission(id: String)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM customer_orders ORDER BY createdAtTimestamp DESC")
    fun getAllOrders(): Flow<List<CustomerOrder>>

    @Query("SELECT * FROM customer_orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: String): CustomerOrder?

    @Query("SELECT * FROM customer_orders WHERE email = :email ORDER BY createdAtTimestamp DESC")
    fun getOrdersByEmail(email: String): Flow<List<CustomerOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: CustomerOrder)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<CustomerOrder>)

    @Update
    suspend fun updateOrder(order: CustomerOrder)

    @Query("UPDATE customer_orders SET paymentStatus = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: String, status: OrderPaymentStatus)

    @Query("DELETE FROM customer_orders WHERE id = :id")
    suspend fun deleteOrder(id: String)
}

