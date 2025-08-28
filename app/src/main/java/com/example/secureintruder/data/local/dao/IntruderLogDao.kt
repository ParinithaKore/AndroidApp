package com.example.secureintruder.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.secureintruder.data.local.entity.IntruderLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO interface for intruder log operations
 */
@Dao
interface IntruderLogDao {
    
    /**
     * Insert a new intruder log entry
     */
    @Insert
    suspend fun insert(intruderLog: IntruderLogEntity): Long
    
    /**
     * Update an existing intruder log entry
     */
    @Update
    suspend fun update(intruderLog: IntruderLogEntity)
    
    /**
     * Delete an intruder log entry
     */
    @Query("DELETE FROM intruder_logs WHERE id = :id")
    suspend fun deleteById(id: Long)
    
    /**
     * Delete all intruder log entries
     */
    @Query("DELETE FROM intruder_logs")
    suspend fun deleteAll()
    
    /**
     * Get all intruder log entries
     */
    @Query("SELECT * FROM intruder_logs ORDER BY detectedAt DESC")
    fun getAllIntruderLogs(): Flow<List<IntruderLogEntity>>
    
    /**
     * Get a specific intruder log entry by ID
     */
    @Query("SELECT * FROM intruder_logs WHERE id = :id")
    suspend fun getIntruderLogById(id: Long): IntruderLogEntity?
    
    /**
     * Get intruder log entries within a date range
     */
    @Query("SELECT * FROM intruder_logs WHERE detectedAt BETWEEN :startDate AND :endDate ORDER BY detectedAt DESC")
    fun getIntruderLogsByDateRange(startDate: Long, endDate: Long): Flow<List<IntruderLogEntity>>
    
    /**
     * Get confirmed intruder log entries
     */
    @Query("SELECT * FROM intruder_logs WHERE isConfirmedIntruder = 1 ORDER BY detectedAt DESC")
    fun getConfirmedIntruders(): Flow<List<IntruderLogEntity>>
    
    /**
     * Get intruder log entries where evidence has not been sent
     */
    @Query("SELECT * FROM intruder_logs WHERE evidenceSent = 0 ORDER BY detectedAt DESC")
    fun getUnsentEvidenceLogs(): Flow<List<IntruderLogEntity>>
    
    /**
     * Get the latest intruder log entry
     */
    @Query("SELECT * FROM intruder_logs ORDER BY detectedAt DESC LIMIT 1")
    suspend fun getLatestIntruderLog(): IntruderLogEntity?
    
    /**
     * Count the total number of intruder log entries
     */
    @Query("SELECT COUNT(*) FROM intruder_logs")
    suspend fun getIntruderLogCount(): Int
    
    /**
     * Count the number of confirmed intruders
     */
    @Query("SELECT COUNT(*) FROM intruder_logs WHERE isConfirmedIntruder = 1")
    suspend fun getConfirmedIntruderCount(): Int
    
    /**
     * Update the evidence sent status for a log entry
     */
    @Query("UPDATE intruder_logs SET evidenceSent = :sent, evidenceSentAt = :sentAt WHERE id = :id")
    suspend fun updateEvidenceSentStatus(id: Long, sent: Boolean, sentAt: Long)
    
    /**
     * Get intruder log entries by unlock type
     */
    @Query("SELECT * FROM intruder_logs WHERE unlockType = :unlockType ORDER BY detectedAt DESC")
    fun getIntruderLogsByUnlockType(unlockType: String): Flow<List<IntruderLogEntity>>
}