package com.example.secureintruder.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/**
 * SecurePreferences provides a wrapper around EncryptedSharedPreferences
 * to securely store sensitive data
 */
class SecurePreferences private constructor(context: Context) {
    
    private val encryptedSharedPreferences: SharedPreferences
    
    init {
        val masterKey = MasterKey.Builder(context, MasterKey.DEFAULT_MASTER_KEY_ALIAS)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        
        encryptedSharedPreferences = EncryptedSharedPreferences.create(
            context,
            SECURE_PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }
    
    companion object {
        private const val SECURE_PREFS_FILE = "secure_intruder_preferences"
        private const val TAG = "SecurePreferences"
        @Volatile
        private var INSTANCE: SecurePreferences? = null
        
        fun getInstance(context: Context): SecurePreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SecurePreferences(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    fun putString(key: String, value: String?) {
        try {
            encryptedSharedPreferences.edit().putString(key, value).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving string preference", e)
        }
    }
    
    fun getString(key: String, defaultValue: String?): String? {
        return try {
            encryptedSharedPreferences.getString(key, defaultValue)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting string preference", e)
            defaultValue
        }
    }
    
    fun putBoolean(key: String, value: Boolean) {
        try {
            encryptedSharedPreferences.edit().putBoolean(key, value).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving boolean preference", e)
        }
    }
    
    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return try {
            encryptedSharedPreferences.getBoolean(key, defaultValue)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting boolean preference", e)
            defaultValue
        }
    }
    
    fun putInt(key: String, value: Int) {
        try {
            encryptedSharedPreferences.edit().putInt(key, value).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving int preference", e)
        }
    }
    
    fun getInt(key: String, defaultValue: Int): Int {
        return try {
            encryptedSharedPreferences.getInt(key, defaultValue)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting int preference", e)
            defaultValue
        }
    }
    
    fun putLong(key: String, value: Long) {
        try {
            encryptedSharedPreferences.edit().putLong(key, value).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving long preference", e)
        }
    }
    
    fun getLong(key: String, defaultValue: Long): Long {
        return try {
            encryptedSharedPreferences.getLong(key, defaultValue)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting long preference", e)
            defaultValue
        }
    }
    
    fun remove(key: String) {
        try {
            encryptedSharedPreferences.edit().remove(key).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error removing preference", e)
        }
    }
    
    fun clear() {
        try {
            encryptedSharedPreferences.edit().clear().apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing preferences", e)
        }
    }
    
    fun contains(key: String): Boolean {
        return encryptedSharedPreferences.contains(key)
    }
}