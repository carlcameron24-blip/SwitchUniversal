package com.example.switchuniversal.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.switchuniversal.data.model.*
import com.google.firebase.Timestamp
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Timestamp?): Long? =
        value?.seconds?.times(1000)?.plus(value.nanoseconds / 1000000)

    @TypeConverter
    fun toTimestamp(value: Long?): Timestamp? =
        value?.let { Timestamp(Date(it)) }

    @TypeConverter
    fun fromProviderStatus(value: ProviderVerificationStatus?): String? = value?.name

    @TypeConverter
    fun toProviderStatus(value: String?): ProviderVerificationStatus? =
        value?.let { runCatching { ProviderVerificationStatus.valueOf(it) }.getOrDefault(ProviderVerificationStatus.IN_REVIEW) }

    @TypeConverter
    fun fromCrmStage(value: CrmPipelineStage?): String? = value?.name

    @TypeConverter
    fun toCrmStage(value: String?): CrmPipelineStage? =
        value?.let { runCatching { CrmPipelineStage.valueOf(it) }.getOrDefault(CrmPipelineStage.NEW) }

    @TypeConverter
    fun fromPartnerType(value: PartnerType?): String? = value?.name

    @TypeConverter
    fun toPartnerType(value: String?): PartnerType? =
        value?.let { runCatching { PartnerType.valueOf(it) }.getOrDefault(PartnerType.REFERRAL) }

    @TypeConverter
    fun fromAgreementStatus(value: PartnerAgreementStatus?): String? = value?.name

    @TypeConverter
    fun toAgreementStatus(value: String?): PartnerAgreementStatus? =
        value?.let { runCatching { PartnerAgreementStatus.valueOf(it) }.getOrDefault(PartnerAgreementStatus.UNDER_REVIEW) }

    @TypeConverter
    fun fromCommissionStatus(value: CommissionStatus?): String? = value?.name

    @TypeConverter
    fun toCommissionStatus(value: String?): CommissionStatus? =
        value?.let { runCatching { CommissionStatus.valueOf(it) }.getOrDefault(CommissionStatus.PENDING) }

    @TypeConverter
    fun fromOrderPaymentStatus(value: OrderPaymentStatus?): String? = value?.name

    @TypeConverter
    fun toOrderPaymentStatus(value: String?): OrderPaymentStatus? =
        value?.let { runCatching { OrderPaymentStatus.valueOf(it) }.getOrDefault(OrderPaymentStatus.PAID_CONFIRMED) }
}

@Database(
    entities = [
        OperationalLog::class,
        Provider::class,
        ProviderOffer::class,
        CustomerEnquiry::class,
        Partner::class,
        CommissionRecord::class,
        CustomerOrder::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SwitchDatabase : RoomDatabase() {

    abstract fun operationalLogDao(): OperationalLogDao
    abstract fun providerDao(): ProviderDao
    abstract fun crmDao(): CrmDao
    abstract fun partnerCommercialDao(): PartnerCommercialDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: SwitchDatabase? = null

        fun getDatabase(context: Context): SwitchDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SwitchDatabase::class.java,
                    "switch_universal.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
