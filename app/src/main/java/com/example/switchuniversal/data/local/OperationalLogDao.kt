package com.example.switchuniversal.data.local

import androidx.room.*
import com.example.switchuniversal.data.model.OperationalLog
import kotlinx.coroutines.flow.Flow

@Dao
interface OperationalLogDao {

    @Query("SELECT * FROM operational_logs ORDER BY createdAt DESC")
    fun getAllLogs(): Flow<List<OperationalLog>>

    @Query("SELECT * FROM operational_logs WHERE userId = :userId ORDER BY createdAt DESC")
    fun getLogsForUser(userId: String): Flow<List<OperationalLog>>

    @Query("SELECT * FROM operational_logs WHERE isSynced = 0 AND userId = :userId")
    suspend fun getUnsyncedLogs(userId: String): List<OperationalLog>

    @Query("SELECT * FROM operational_logs WHERE id = :id LIMIT 1")
    suspend fun getLogById(id: String): OperationalLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: OperationalLog)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<OperationalLog>)

    @Update
    suspend fun updateLog(log: OperationalLog)

    @Query("UPDATE operational_logs SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    @Query("DELETE FROM operational_logs WHERE id = :id")
    suspend fun deleteLogById(id: String)

    @Query("DELETE FROM operational_logs WHERE userId = :userId")
    suspend fun clearLogsForUser(userId: String)
}
