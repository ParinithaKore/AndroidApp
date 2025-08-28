package com.example.secureintruder.utils

import android.os.Build
import android.util.Log
import java.io.File

/**
 * Utility class to check if device is rooted
 */
class RootChecker {
    
    companion object {
        private const val TAG = "RootChecker"
        
        /**
         * Check if device is rooted
         */
        fun isDeviceRooted(): Boolean {
            return checkRootMethod1() || checkRootMethod2() || checkRootMethod3()
        }
        
        /**
         * Check for root using system properties
         */
        private fun checkRootMethod1(): Boolean {
            val paths = arrayOf(
                "/system/app/Superuser.apk",
                "/sbin/su",
                "/system/bin/su",
                "/system/xbin/su",
                "/data/local/xbin/su",
                "/data/local/bin/su",
                "/system/sd/xbin/su",
                "/system/bin/failsafe/su",
                "/data/local/su"
            )
            
            for (path in paths) {
                if (File(path).exists()) {
                    Log.d(TAG, "Root detected at path: $path")
                    return true
                }
            }
            
            return false
        }
        
        /**
         * Check for root using 'su' command
         */
        private fun checkRootMethod2(): Boolean {
            val paths = System.getenv("PATH") ?: return false
            for (path in paths.split(":")) {
                if (File(path, "su").exists()) {
                    Log.d(TAG, "Root detected in PATH: $path")
                    return true
                }
            }
            return false
        }
        
        /**
         * Check for root using build tags
         */
        private fun checkRootMethod3(): Boolean {
            val tags = Build.TAGS
            if (tags != null && tags.contains("test-keys")) {
                Log.d(TAG, "Root detected via build tags")
                return true
            }
            return false
        }
    }
}