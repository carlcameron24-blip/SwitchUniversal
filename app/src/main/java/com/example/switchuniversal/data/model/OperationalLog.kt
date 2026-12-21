package com.example.switchuniversal.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.UUID

/**
 * Represents an operational telemetry log stored locally in Room Database
 * and synchronized in real-time via Cloud Firestore across devices for Switch Universal network events.
 */
@Keep
@IgnoreExtraProperties
@Entity(tableName = "operational_logs")
data class OperationalLog(
    @PrimaryKey
    @DocumentId
    val id: String = UUID.randomUUID().toString(),
    val userId: String = "",
    val eventType: String = "",
    val title: String = "",
    val details: String = "",
    val nodeLocation: String = "",
    val metricValue: Double? = null,
    val severity: String = "INFO",
    val status: String = "Active",
    @ServerTimestamp
    val createdAt: Timestamp? = null,
    @get:Exclude
    val isSynced: Boolean = false
) {
    /**
     * Alias for description matching details.
     */
    @get:Exclude
    @get:Ignore
    val description: String
        get() = details
}
