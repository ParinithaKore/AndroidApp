package com.example.secureintruder.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Entity class for storing intruder detection logs in the database
 */
@Entity(tableName = "intruder_logs")
data class IntruderLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /**
     * Timestamp when the intruder was detected
     */
    val detectedAt: Date = Date(),
    
    /**
     * Path to the intruder photo
     */
    val photoPath: String? = null,
    
    /**
     * Path to the screen recording video
     */
    val videoPath: String? = null,
    
    /**
     * GPS coordinates where the intruder was detected
     */
    val latitude: Double? = null,
    val longitude: Double? = null,
    
    /**
     * Flag to indicate if face recognition was attempted
     */
    val faceRecognitionAttempted: Boolean = false,
    
    /**
     * Result of face recognition (true if matched, false if not matched)
     */
    val faceRecognitionResult: Boolean? = null,
    
    /**
     * Flag to indicate if biometric verification was attempted
     */
    val biometricVerificationAttempted: Boolean = false,
    
    /**
     * Result of biometric verification (true if verified, false if not verified)
     */
    val biometricVerificationResult: Boolean? = null,
    
    /**
     * Number of failed unlock attempts before this detection
     */
    val failedUnlockAttempts: Int = 0,
    
    /**
     * Type of unlock method used (PIN, pattern, password, fingerprint, etc.)
     */
    val unlockType: String? = null,
    
    /**
     * Flag to indicate if this detection is marked as a confirmed intruder
     */
    val isConfirmedIntruder: Boolean = false,
    
    /**
     * Flag to indicate if evidence has been sent via email
     */
    val evidenceSent: Boolean = false,
    
    /**
     * Timestamp when evidence was sent via email
     */
    val evidenceSentAt: Date? = null
)