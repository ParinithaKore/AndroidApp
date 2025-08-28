package com.example.secureintruder.security.biometric

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * BiometricAuthenticator provides a wrapper around BiometricPrompt
 * to handle biometric authentication for the app
 */
class BiometricAuthenticator(private val context: Context) {
    
    private val biometricManager = BiometricManager.from(context)
    
    companion object {
        private const val TAG = "BiometricAuthenticator"
    }
    
    /**
     * Check if biometric authentication is available
     */
    fun isBiometricAvailable(): Boolean {
        return when (biometricManager.canAuthenticate()) {
            BiometricManager.BIOMETRIC_SUCCESS -> true
            else -> false
        }
    }
    
    /**
     * Check biometric authentication status
     */
    fun getBiometricStatus(): Int {
        return biometricManager.canAuthenticate()
    }
    
    /**
     * Authenticate with biometrics using suspend function
     */
    suspend fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String? = null,
        description: String? = null
    ): BiometricResult = suspendCancellableCoroutine { continuation ->
        
        val executor = ContextCompat.getMainExecutor(context)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                Log.d(TAG, "Biometric authentication succeeded")
                continuation.resume(BiometricResult.Success)
            }
            
            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Log.w(TAG, "Biometric authentication failed")
                continuation.resume(BiometricResult.Failure)
            }
            
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Log.e(TAG, "Biometric authentication error: $errorCode - $errString")
                
                when (errorCode) {
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> {
                        continuation.resume(BiometricResult.Failure)
                    }
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_CANCELED -> {
                        continuation.resume(BiometricResult.Cancelled)
                    }
                    else -> {
                        continuation.resume(BiometricResult.Error(errorCode, errString.toString()))
                    }
                }
            }
        }
        
        val biometricPrompt = BiometricPrompt(activity, executor, callback)
        
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setConfirmationRequired(false)
            .apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    setAllowedAuthenticators(android.hardware.biometrics.BiometricManager.Authenticators.BIOMETRIC_STRONG)
                } else {
                    setDeviceCredentialAllowed(false)
                }
            }
            .build()
        
        biometricPrompt.authenticate(promptInfo)
    }
    
    /**
     * Result sealed class for biometric authentication
     */
    sealed class BiometricResult {
        object Success : BiometricResult()
        object Failure : BiometricResult()
        object Cancelled : BiometricResult()
        data class Error(val errorCode: Int, val errorMessage: String) : BiometricResult()
    }
}