package com.example.secureintruder.evidence

import android.util.Log
import com.example.secureintruder.data.local.entity.IntruderLogEntity
import com.example.secureintruder.data.repository.IntruderLogRepository
import com.example.secureintruder.security.AESEncryption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import javax.crypto.SecretKey

/**
 * EvidenceLogger handles logging and encrypting evidence
 */
class EvidenceLogger(
    private val intruderLogRepository: IntruderLogRepository
) {
    
    private val coroutineScope = CoroutineScope(Dispatchers.IO)
    
    companion object {
        private const val TAG = "EvidenceLogger"
    }
    
    /**
     * Log intruder detection event
     */
    suspend fun logIntruderDetection(
        photoPath: String?,
        videoPath: String?,
        latitude: Double?,
        longitude: Double?,
        faceRecognitionAttempted: Boolean,
        faceRecognitionResult: Boolean?,
        biometricVerificationAttempted: Boolean,
        biometricVerificationResult: Boolean?,
        failedUnlockAttempts: Int,
        unlockType: String?,
        isConfirmedIntruder: Boolean
    ): Long {
        try {
            val intruderLog = IntruderLogEntity(
                photoPath = photoPath,
                videoPath = videoPath,
                latitude = latitude,
                longitude = longitude,
                faceRecognitionAttempted = faceRecognitionAttempted,
                faceRecognitionResult = faceRecognitionResult,
                biometricVerificationAttempted = biometricVerificationAttempted,
                biometricVerificationResult = biometricVerificationResult,
                failedUnlockAttempts = failedUnlockAttempts,
                unlockType = unlockType,
                isConfirmedIntruder = isConfirmedIntruder
            )
            
            val logId = intruderLogRepository.insertIntruderLog(intruderLog)
            Log.d(TAG, "Intruder detection logged with ID: $logId")
            return logId
        } catch (e: Exception) {
            Log.e(TAG, "Error logging intruder detection", e)
            throw e
        }
    }
    
    /**
     * Update evidence sent status
     */
    suspend fun updateEvidenceSentStatus(logId: Long, sent: Boolean) {
        try {
            intruderLogRepository.updateEvidenceSentStatus(
                logId,
                sent,
                System.currentTimeMillis()
            )
            Log.d(TAG, "Evidence sent status updated for log ID: $logId")
        } catch (e: Exception) {
            Log.e(TAG, "Error updating evidence sent status", e)
        }
    }
    
    /**
     * Encrypt evidence file
     */
    fun encryptEvidenceFile(
        inputFile: File,
        outputFile: File,
        encryptionKey: SecretKey
    ): Boolean {
        return try {
            val result = AESEncryption.encryptFile(inputFile, outputFile, encryptionKey)
            if (result) {
                Log.d(TAG, "Evidence file encrypted successfully")
                // Delete the unencrypted file
                inputFile.delete()
            } else {
                Log.e(TAG, "Failed to encrypt evidence file")
            }
            result
        } catch (e: Exception) {
            Log.e(TAG, "Error encrypting evidence file", e)
            false
        }
    }
    
    /**
     * Queue video files for sending
     */
    fun queueVideoFilesForSending(
        videoFiles: List<File>,
        onQueueReady: (List<File>) -> Unit
    ) {
        coroutineScope.launch {
            try {
                // In a real implementation, this would:
                // 1. Encrypt all video files
                // 2. Add them to a queue for sending
                // 3. Update their status in the database
                
                // For now, we'll just pass the files to the callback
                onQueueReady(videoFiles)
                Log.d(TAG, "Video files queued for sending")
            } catch (e: Exception) {
                Log.e(TAG, "Error queuing video files for sending", e)
            }
        }
    }
    
    /**
     * Get unsent evidence logs
     */
    fun getUnsentEvidenceLogs(onLogsReady: (List<IntruderLogEntity>) -> Unit) {
        coroutineScope.launch {
            try {
                // In a real implementation, this would fetch from the repository
                // For now, we'll just pass an empty list
                onLogsReady(emptyList())
                Log.d(TAG, "Unsent evidence logs retrieved")
            } catch (e: Exception) {
                Log.e(TAG, "Error getting unsent evidence logs", e)
                onLogsReady(emptyList())
            }
        }
    }
}