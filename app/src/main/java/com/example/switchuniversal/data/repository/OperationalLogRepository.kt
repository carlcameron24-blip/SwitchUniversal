package com.example.switchuniversal.data.repository

import android.content.Context
import com.example.R
import com.example.switchuniversal.data.firestore.OperationType
import com.example.switchuniversal.data.firestore.handleFirestoreError
import com.example.switchuniversal.data.local.OperationalLogDao
import com.example.switchuniversal.data.local.SwitchDatabase
import com.example.switchuniversal.data.model.OperationalLog
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Repository abstracting data operations between local Room DAO and
 * Cloud Firestore collection for seamless offline-first caching and real-time syncing.
 */
class OperationalLogRepository(
    private val localDao: OperationalLogDao,
    private val db: FirebaseFirestore?
) {

    constructor(context: Context) : this(
        SwitchDatabase.getDatabase(context).operationalLogDao(),
        try {
            if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) {
                com.google.firebase.FirebaseApp.initializeApp(context)
            }
            val dbId = try {
                context.applicationContext.getString(R.string.firestore_database_id)
            } catch (_: Throwable) {
                ""
            }
            if (dbId.isNotEmpty()) {
                FirebaseFirestore.getInstance(dbId)
            } else {
                FirebaseFirestore.getInstance()
            }
        } catch (_: Throwable) {
            null
        }
    )

    private val auth get() = try { Firebase.auth } catch (_: Exception) { null }

    /**
     * Observes operational logs locally from Room as the Single Source of Truth (SSOT).
     */
    fun observeLogs(userId: String? = null): Flow<List<OperationalLog>> {
        return if (userId.isNullOrBlank()) {
            localDao.getAllLogs()
        } else {
            localDao.getLogsForUser(userId)
        }
    }

    /**
     * Synchronizes remote Firestore operational logs into the local Room database,
     * and pushes any pending local unsynced logs to Firestore.
     */
    fun observeAndSyncRemoteLogs(userId: String): Flow<Unit> = flow {
        val firestore = db ?: return@flow
        val path = "users/$userId/operational_logs"

        // First push any pending unsynced logs from Room
        pushPendingLocalLogs(userId)

        // Then listen to live Firestore updates and cache to Room
        firestore.collection("users").document(userId).collection("operational_logs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(OperationalLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                }
                throw error
            }
            .collect { remoteLogs ->
                val markedAsSynced = remoteLogs.map { it.copy(isSynced = true) }
                localDao.insertLogs(markedAsSynced)
                emit(Unit)
            }
    }

    /**
     * Adds an operational log locally in Room immediately, and syncs to Firestore if authenticated.
     */
    suspend fun addLog(
        eventType: String,
        title: String,
        details: String,
        nodeLocation: String,
        severity: String = "INFO",
        metricValue: Double? = null,
        status: String = "Active"
    ): Result<Unit> {
        val currentUid = auth?.currentUser?.uid ?: ""
        val logId = UUID.randomUUID().toString()
        val localLog = OperationalLog(
            id = logId,
            userId = currentUid,
            eventType = eventType,
            title = title,
            details = details,
            nodeLocation = nodeLocation,
            metricValue = metricValue,
            severity = severity,
            status = status,
            createdAt = Timestamp.now(),
            isSynced = false
        )

        // 1. Local-first Room insertion
        localDao.insertLog(localLog)

        // 2. Cloud Firestore synchronization if authenticated
        if (currentUid.isNotBlank() && db != null) {
            var docPath = "users/$currentUid/operational_logs/$logId"
            try {
                val docRef = db.collection("users").document(currentUid).collection("operational_logs").document(logId)
                docPath = docRef.path
                val payload = mutableMapOf<String, Any>(
                    "userId" to currentUid,
                    "eventType" to eventType,
                    "title" to title,
                    "details" to details,
                    "nodeLocation" to nodeLocation,
                    "severity" to severity,
                    "status" to status,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                if (metricValue != null) {
                    payload["metricValue"] = metricValue
                }
                docRef.set(payload).await()
                localDao.markAsSynced(logId)
                return Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, docPath)
                // Log remains persisted in Room with isSynced = false
                return Result.failure(e)
            }
        }

        return Result.success(Unit)
    }

    /**
     * Updates an operational log's status (e.g. Pending, Active, Resolved) locally and in Firestore.
     */
    suspend fun updateLogStatus(logId: String, newStatus: String): Result<Unit> {
        val existing = localDao.getLogById(logId) ?: return Result.failure(IllegalArgumentException("Log not found"))
        val updated = existing.copy(status = newStatus, isSynced = false)
        localDao.updateLog(updated)

        val currentUid = auth?.currentUser?.uid ?: ""
        if (currentUid.isNotBlank() && db != null) {
            var docPath = "users/$currentUid/operational_logs/$logId"
            try {
                val docRef = db.collection("users").document(currentUid).collection("operational_logs").document(logId)
                docPath = docRef.path
                docRef.update("status", newStatus).await()
                localDao.markAsSynced(logId)
                return Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, docPath)
                return Result.failure(e)
            }
        }
        return Result.success(Unit)
    }

    /**
     * Pushes pending unsynced logs from Room to Cloud Firestore.
     */
    suspend fun pushPendingLocalLogs(userId: String) {
        val firestore = db ?: return
        val unsynced = localDao.getUnsyncedLogs(userId)
        for (log in unsynced) {
            try {
                val docRef = firestore.collection("users").document(userId).collection("operational_logs").document(log.id)
                val payload = mutableMapOf<String, Any>(
                    "userId" to userId,
                    "eventType" to log.eventType,
                    "title" to log.title,
                    "details" to log.details,
                    "nodeLocation" to log.nodeLocation,
                    "severity" to log.severity,
                    "status" to log.status,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                if (log.metricValue != null) {
                    payload["metricValue"] = log.metricValue
                }
                docRef.set(payload).await()
                localDao.markAsSynced(log.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "users/$userId/operational_logs/${log.id}")
            }
        }
    }

    /**
     * Deletes a log from Room, and removes it from Firestore if authenticated.
     */
    suspend fun deleteLog(logId: String): Result<Unit> {
        val currentUid = auth?.currentUser?.uid ?: ""
        localDao.deleteLogById(logId)

        if (currentUid.isNotBlank() && db != null) {
            val docPath = "users/$currentUid/operational_logs/$logId"
            return try {
                val docRef = db.collection("users").document(currentUid).collection("operational_logs").document(logId)
                docRef.delete().await()
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, docPath)
                Result.failure(e)
            }
        }
        return Result.success(Unit)
    }
}
