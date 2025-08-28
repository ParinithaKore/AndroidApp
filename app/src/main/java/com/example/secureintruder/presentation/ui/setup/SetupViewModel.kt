package com.example.secureintruder.presentation.ui.setup

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.secureintruder.data.local.entity.FaceEmbeddingEntity
import com.example.secureintruder.data.repository.FaceEmbeddingRepository
import com.example.secureintruder.security.SecurePreferences
import com.example.secureintruder.security.biometric.BiometricAuthenticator
import com.example.secureintruder.security.face.FaceRecognitionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the owner setup flow
 */
class SetupViewModel(
    application: Application,
    private val faceEmbeddingRepository: FaceEmbeddingRepository
) : AndroidViewModel(application) {
    
    private val _uiState = MutableStateFlow(SetupUiState())
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()
    
    private val biometricAuthenticator = BiometricAuthenticator(application)
    private val faceRecognitionManager = FaceRecognitionManager()
    private val securePreferences = SecurePreferences.getInstance(application)
    
    companion object {
        private const val TAG = "SetupViewModel"
        private const val PREF_SETUP_COMPLETED = "setup_completed"
        private const val PREF_OWNER_EMAIL = "owner_email"
    }
    
    /**
     * Check if setup is already completed
     */
    fun isSetupCompleted(): Boolean {
        return securePreferences.getBoolean(PREF_SETUP_COMPLETED, false)
    }
    
    /**
     * Start the biometric authentication process
     */
    fun startBiometricAuthentication() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            if (!biometricAuthenticator.isBiometricAvailable()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Biometric authentication is not available on this device"
                )
                return@launch
            }
            
            // In a real implementation, we would get the activity from the UI
            // For now, we'll just update the state to indicate we're ready for biometric auth
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                biometricAuthRequired = true
            )
        }
    }
    
    /**
     * Handle biometric authentication result
     */
    fun handleBiometricResult(result: BiometricAuthenticator.BiometricResult) {
        viewModelScope.launch {
            when (result) {
                is BiometricAuthenticator.BiometricResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        biometricAuthRequired = false,
                        biometricAuthenticated = true,
                        currentStep = SetupStep.CAPTURE_SELFIE
                    )
                }
                is BiometricAuthenticator.BiometricResult.Failure -> {
                    _uiState.value = _uiState.value.copy(
                        biometricAuthRequired = false,
                        errorMessage = "Biometric authentication failed"
                    )
                }
                is BiometricAuthenticator.BiometricResult.Cancelled -> {
                    _uiState.value = _uiState.value.copy(
                        biometricAuthRequired = false,
                        errorMessage = "Biometric authentication cancelled"
                    )
                }
                is BiometricAuthenticator.BiometricResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        biometricAuthRequired = false,
                        errorMessage = "Biometric authentication error: ${result.errorMessage}"
                    )
                }
            }
        }
    }
    
    /**
     * Process captured selfie
     */
    fun processSelfie(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            try {
                // Extract face embedding
                val embedding = faceRecognitionManager.extractFaceEmbedding(bitmap)
                
                if (embedding == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "No face detected in the image. Please try again."
                    )
                    return@launch
                }
                
                // Save face embedding to database
                val faceEmbeddingEntity = FaceEmbeddingEntity(
                    embedding = embedding,
                    isOwner = true,
                    label = "owner"
                )
                
                val id = faceEmbeddingRepository.insertFaceEmbedding(faceEmbeddingEntity)
                Log.d(TAG, "Saved owner face embedding with ID: $id")
                
                // Set as reference for future comparisons
                faceRecognitionManager.setReferenceEmbedding(embedding)
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selfieCaptured = true,
                    currentStep = SetupStep.ENTER_EMAIL
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error processing selfie", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error processing selfie: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Save owner email
     */
    fun saveOwnerEmail(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )
            
            try {
                // Save email to secure preferences
                securePreferences.putString(PREF_OWNER_EMAIL, email)
                
                // Mark setup as completed
                securePreferences.putBoolean(PREF_SETUP_COMPLETED, true)
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    setupCompleted = true
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error saving owner email", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Error saving email: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Reset the setup flow
     */
    fun resetSetup() {
        _uiState.value = SetupUiState()
    }
    
    override fun onCleared() {
        super.onCleared()
        faceRecognitionManager.release()
    }
}

/**
 * Data class representing the UI state for setup
 */
data class SetupUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val biometricAuthRequired: Boolean = false,
    val biometricAuthenticated: Boolean = false,
    val selfieCaptured: Boolean = false,
    val setupCompleted: Boolean = false,
    val currentStep: SetupStep = SetupStep.BIOMETRIC_AUTH
)

/**
 * Enum representing the setup steps
 */
enum class SetupStep {
    BIOMETRIC_AUTH,
    CAPTURE_SELFIE,
    ENTER_EMAIL,
    COMPLETED
}