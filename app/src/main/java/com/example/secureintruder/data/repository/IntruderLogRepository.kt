package com.example.secureintruder.data.repository

import com.example.secureintruder.data.local.dao.IntruderLogDao
import com.example.secureintruder.data.local.entity.IntruderLogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Repository class for intruder log operations
 * This class abstracts the data layer and provides a clean API for the domain layer
 */
class IntruderLogRepository private constructor(
    private val intruderLogDao: IntruderLogDao
) {
    
    /**
     * Insert a new intruder log entry
     */
    suspend fun insertIntruderLog(intruderLog: IntruderLogEntity): Long {
        return intruderLogDao.insert(intruderLog)
    }
    
    /**
     * Update an existing intruder log entry
     */
    suspend fun updateIntruderLog(intruderLog: IntruderLogEntity) {
        intruderLogDao.update(intruderLog)
    }
    
    /**
     * Delete an intruder log entry
     */
    suspend fun deleteIntruderLog(id: Long) {
        intruderLogDao.deleteById(id)
    }
    
    /**
     * Delete all intruder log entries
     */
    suspend fun deleteAllIntruderLogs() {
        intruderLogDao.deleteAll()
    }
    
    /**
     * Get all intruder log entries as a Flow
     */
    fun getAllIntruderLogs(): Flow<List<IntruderLogEntity>> {
        return intruderLogDao.getAllIntruderLogs()
    }
    
    /**
     * Get a specific intruder log entry by ID
     */
    suspend fun getIntruderLogById(id: Long): IntruderLogEntity? {
        return intruderLogDao.getIntruderLogById(id)
    }
    
    /**
     * Get intruder log entries within a date range as a Flow
     */
    fun getIntruderLogsByDateRange(startDate: Long, endDate: Long): Flow<List<IntruderLogEntity>> {
        return intruderLogDao.getIntruderLogsByDateRange(startDate, endDate)
    }
    
    /**
     * Get confirmed intruder log entries as a Flow
     */
    fun getConfirmedIntruders(): Flow<List<IntruderLogEntity>> {
        return intruderLogDao.getConfirmedIntruders()
    }
    
    /**
     * Get intruder log entries where evidence has not been sent as a Flow
     */
    fun getUnsentEvidenceLogs(): Flow<List<IntruderLogEntity>> {
        return intruderLogDao.getUnsentEvidenceLogs()
    }
    
    /**
     * Get the latest intruder log entry
     */
    suspend fun getLatestIntruderLog(): IntruderLogEntity? {
        return intruderLogDao.getLatestIntruderLog()
    }
    
    /**
     * Count the total number of intruder log entries
     */
    suspend fun getIntruderLogCount(): Int {
        return intruderLogDao.getIntruderLogCount()
    }
    
    /**
     * Count the number of confirmed intruders
     */
    suspend fun getConfirmedIntruderCount(): Int {
        return intruderLogDao.getConfirmedIntruderCount()
    }
    
    /**
     * Update the evidence sent status for a log entry
     */
    suspend fun updateEvidenceSentStatus(id: Long, sent: Boolean, sentAt: Long) {
        intruderLogDao.updateEvidenceSentStatus(id, sent, sentAt)
    }
    
    /**
     * Get intruder log entries by unlock type as a Flow
     */
    fun getIntruderLogsByUnlockType(unlockType: String): Flow<List<IntruderLogEntity>> {
        return intruderLogDao.getIntruderLogsByUnlockType(unlockType)
    }
    
    companion object {
        @Volatile
        private var INSTANCE: IntruderLogRepository? = null
        
        fun getInstance(intruderLogDao: IntruderLogDao): IntruderLogRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: IntruderLogRepository(intruderLogDao).also { INSTANCE = it }
            }
        }
    }
}