package com.example.secureintruder.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.secureintruder.service.UnlockDetectionService

/**
 * BroadcastReceiver to detect device unlock events
 */
class UnlockReceiver : BroadcastReceiver() {
    
    companion object {
        private const val TAG = "UnlockReceiver"
    }
    
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Received unlock event: ${intent.action}")
        
        when (intent.action) {
            Intent.ACTION_USER_PRESENT -> {
                Log.d(TAG, "Device unlocked")
                // Start the unlock detection service
                startUnlockDetectionService(context)
            }
        }
    }
    
    /**
     * Start the unlock detection service
     */
    private fun startUnlockDetectionService(context: Context) {
        val intent = Intent(context, UnlockDetectionService::class.java)
        // Start the service in foreground to ensure it runs reliably
        context.startForegroundService(intent)
    }
}