package com.example.secureintruder.utils

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

/**
 * Utility class to monitor system logs for unlock events on rooted devices
 */
class RootLogMonitor {
    
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var isMonitoring = false
    private var monitoringJob: kotlinx.coroutines.Job? = null
    
    companion object {
        private const val TAG = "RootLogMonitor"
        private const val LOG_MONITOR_INTERVAL = 5000L // 5 seconds
    }
    
    /**
     * Start monitoring system logs for unlock events
     */
    fun startMonitoring(onUnlockDetected: (unlockType: String, failedAttempts: Int) -> Unit) {
        if (isMonitoring) {
            Log.w(TAG, "Already monitoring logs")
            return
        }
        
        isMonitoring = true
        monitoringJob = coroutineScope.launch {
            Log.d(TAG, "Starting log monitoring")
            
            while (isMonitoring) {
                try {
                    // Monitor system logs for unlock events
                    val unlockInfo = checkForUnlockEvents()
                    if (unlockInfo != null) {
                        Log.d(TAG, "Unlock event detected: $unlockInfo")
                        onUnlockDetected(unlockInfo.unlockType, unlockInfo.failedAttempts)
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error monitoring logs", e)
                }
                
                delay(LOG_MONITOR_INTERVAL)
            }
        }
    }
    
    /**
     * Stop monitoring system logs
     */
    fun stopMonitoring() {
        isMonitoring = false
        monitoringJob?.cancel()
        Log.d(TAG, "Stopped log monitoring")
    }
    
    /**
     * Check for unlock events in system logs
     */
    private fun checkForUnlockEvents(): UnlockInfo? {
        try {
            // Try to read system logs using logcat
            val process = Runtime.getRuntime().exec("logcat -d -t 100")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            
            var unlockType = "unknown"
            var failedAttempts = 0
            
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                line?.let {
                    // Look for patterns that indicate unlock events
                    when {
                        it.contains("KeyguardUpdateMonitor") && it.contains("onFingerprintAuthenticated") -> {
                            unlockType = "fingerprint"
                        }
                        it.contains("KeyguardUpdateMonitor") && it.contains("onPinAuthenticated") -> {
                            unlockType = "pin"
                        }
                        it.contains("KeyguardUpdateMonitor") && it.contains("onPatternAuthenticated") -> {
                            unlockType = "pattern"
                        }
                        it.contains("KeyguardUpdateMonitor") && it.contains("onPasswordAuthenticated") -> {
                            unlockType = "password"
                        }
                        it.contains("LockPatternUtils") && it.contains("getMaximumFailedPasswordsForWipe") -> {
                            // Try to extract failed attempts count
                            val match = Regex("failedAttempts=(\\d+)").find(it)
                            match?.let {
                                failedAttempts = match.groupValues[1].toIntOrNull() ?: 0
                            }
                        }
                    }
                }
            }
            
            reader.close()
            process.destroy()
            
            // If we detected an unlock type, return the info
            if (unlockType != "unknown") {
                return UnlockInfo(unlockType, failedAttempts)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking for unlock events", e)
        }
        
        return null
    }
    
    /**
     * Get unlock type from system files (alternative method)
     */
    fun getUnlockTypeFromSystemFiles(): String {
        try {
            // Check system files for unlock type information
            val lockSettingsFile = File("/data/system/locksettings.db")
            if (lockSettingsFile.exists()) {
                // This would require root access to read properly
                // For demonstration, we'll just check if the file exists
                Log.d(TAG, "Lock settings file exists")
                return "unknown" // In a real implementation, we'd parse the file
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading system files", e)
        }
        
        return "unknown"
    }
    
    /**
     * Get failed unlock attempts from system files
     */
    fun getFailedUnlockAttemptsFromSystemFiles(): Int {
        try {
            // Check system files for failed unlock attempts
            val failedAttemptsFile = File("/data/system/failed_attempts")
            if (failedAttemptsFile.exists()) {
                // This would require root access to read properly
                // For demonstration, we'll just check if the file exists
                Log.d(TAG, "Failed attempts file exists")
                return 0 // In a real implementation, we'd parse the file
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading failed attempts file", e)
        }
        
        return 0
    }
    
    /**
     * Data class to hold unlock information
     */
    data class UnlockInfo(
        val unlockType: String,
        val failedAttempts: Int
    )
    
    /**
     * Clean up resources
     */
    fun cleanup() {
        stopMonitoring()
        coroutineScope.cancel()
    }
}