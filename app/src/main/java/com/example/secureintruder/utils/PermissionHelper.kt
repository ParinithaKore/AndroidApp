package com.example.secureintruder.utils

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/**
 * Utility class to help with permission checks
 */
class PermissionHelper {
    
    companion object {
        /**
         * Check if app has a specific permission
         */
        fun hasPermission(context: Context, permission: String): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        }
        
        /**
         * Check if app has all the required permissions
         */
        fun hasAllPermissions(context: Context, permissions: Array<String>): Boolean {
            return permissions.all { hasPermission(context, it) }
        }
        
        /**
         * Get list of permissions that are not granted
         */
        fun getDeniedPermissions(context: Context, permissions: Array<String>): List<String> {
            return permissions.filter { !hasPermission(context, it) }
        }
    }
}