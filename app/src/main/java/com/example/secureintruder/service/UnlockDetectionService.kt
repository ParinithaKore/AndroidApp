package com.example.secureintruder.service

import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.secureintruder.R
import com.example.secureintruder.security.SecurePreferences
import com.example.secureintruder.utils.NotificationHelper
import com.example.secureintruder.utils.RootChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Service to handle device unlock detection and intruder identification
 */
class UnlockDetectionService : Service() {
    
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var securePreferences: SecurePreferences
    private lateinit var notificationHelper: NotificationHelper
    
    companion object {
        private const val TAG = "UnlockDetectionService"
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "unlock_detection_channel"
    }
    
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "UnlockDetectionService created")
        
        securePreferences = SecurePreferences.getInstance(this)
        notificationHelper = NotificationHelper(this)
        
        // Create notification channel
        notificationHelper.createNotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            getString(R.string.notification_channel_description)
        )
        
        // Start foreground service
        startForegroundService()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "UnlockDetectionService started")
        
        // Handle unlock detection
        handleUnlockDetection()
        
        // Return START_STICKY to ensure service restarts if killed
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "UnlockDetectionService destroyed")
    }
    
    /**
     * Start the service in foreground mode
     */
    private fun startForegroundService() {
        val notification = notificationHelper.createNotification(
            CHANNEL_ID,
            getString(R.string.app_name),
            "Monitoring for intruder detection"
        )
        
        startForeground(NOTIFICATION_ID, notification)
    }
    
    /**
     * Handle unlock detection logic
     */
    private fun handleUnlockDetection() {
        serviceScope.launch {
            try {
                // Check if setup is completed
                if (!isSetupCompleted()) {
                    Log.w(TAG, "Setup not completed, skipping detection")
                    stopSelf()
                    return@launch
                }
                
                // Check if detection is enabled
                if (!isDetectionEnabled()) {
                    Log.d(TAG, "Detection is disabled, skipping")
                    stopSelf()
                    return@launch
                }
                
                // Check if device is rooted
                val isRooted = RootChecker.isDeviceRooted()
                
                // Handle root-based detection if device is rooted
                if (isRooted) {
                    handleRootedDeviceDetection()
                } else {
                    // Handle non-rooted device detection
                    handleNonRootedDeviceDetection()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error handling unlock detection", e)
            } finally {
                // Stop the service after handling detection
                stopSelf()
            }
        }
    }
    
    /**
     * Handle detection for rooted devices
     */
    private suspend fun handleRootedDeviceDetection() {
        Log.d(TAG, "Handling detection for rooted device")
        
        // Try to get unlock type from system logs
        val unlockType = getUnlockTypeFromLogs()
        
        // Get failed unlock attempts count
        val failedAttempts = getFailedUnlockAttempts()
        
        // Log the information
        Log.d(TAG, "Unlock type: $unlockType, Failed attempts: $failedAttempts")
        
        // If not fingerprint, capture intruder photo
        if (unlockType != "fingerprint") {
            captureIntruderPhoto()
        }
    }
    
    /**
     * Handle detection for non-rooted devices
     */
    private suspend fun handleNonRootedDeviceDetection() {
        Log.d(TAG, "Handling detection for non-rooted device")
        
        // For non-rooted devices, we can't get unlock type or failed attempts
        // So we'll always capture intruder photo
        captureIntruderPhoto()
    }
    
    /**
     * Get unlock type from system logs (root required)
     */
    private fun getUnlockTypeFromLogs(): String {
        // This is a simplified implementation
        // In a real implementation, this would read system logs or files
        // to determine the unlock type (PIN, pattern, password, fingerprint)
        
        // For demonstration purposes, we'll return a placeholder
        return "unknown"
    }
    
    /**
     * Get failed unlock attempts count (root required)
     */
    private fun getFailedUnlockAttempts(): Int {
        // This is a simplified implementation
        // In a real implementation, this would read system files
        // to get the failed unlock attempts count
        
        // For demonstration purposes, we'll return a placeholder
        return 0
    }
    
    /**
     * Capture intruder photo
     */
    private suspend fun captureIntruderPhoto() {
        Log.d(TAG, "Capturing intruder photo")
        
        // In a real implementation, this would use CameraX to capture a photo silently
        // For now, we'll just log the action
        
        // After capturing photo, run face recognition
        runFaceRecognition()
    }
    
    /**
     * Run face recognition on captured photo
     */
    private suspend fun runFaceRecognition() {
        Log.d(TAG, "Running face recognition")
        
        // In a real implementation, this would:
        // 1. Load the captured photo
        // 2. Extract face embedding using FaceRecognitionManager
        // 3. Compare with owner face embedding
        // 4. If mismatch, trigger fallback biometric prompt
        // 5. If fail, mark as intruder and start evidence collection
        
        // For now, we'll just log the action
        Log.d(TAG, "Face recognition completed")
    }
    
    /**
     * Check if setup is completed
     */
    private fun isSetupCompleted(): Boolean {
        return securePreferences.getBoolean("setup_completed", false)
    }
    
    /**
     * Check if detection is enabled
     */
    private fun isDetectionEnabled(): Boolean {
        return securePreferences.getBoolean("detection_enabled", true)
    }
}