package com.example.secureintruder.presentation.ui.setup

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.secureintruder.R

/**
 * Setup screen for owner enrollment
 */
@Composable
fun SetupScreen(
    viewModel: SetupViewModel = hiltViewModel(),
    onSetupCompleted: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Show toast for error messages
    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
    
    // Navigate to home when setup is completed
    LaunchedEffect(uiState.setupCompleted) {
        if (uiState.setupCompleted) {
            onSetupCompleted()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (uiState.currentStep) {
            SetupStep.BIOMETRIC_AUTH -> BiometricAuthScreen(
                isLoading = uiState.isLoading,
                onAuthenticate = { viewModel.startBiometricAuthentication() }
            )
            
            SetupStep.CAPTURE_SELFIE -> SelfieCaptureScreen(
                isLoading = uiState.isLoading,
                onSelfieCaptured = { bitmap ->
                    // In a real implementation, we would process the bitmap
                    // For now, we'll just simulate success
                    viewModel.processSelfie(bitmap)
                }
            )
            
            SetupStep.ENTER_EMAIL -> EmailSetupScreen(
                isLoading = uiState.isLoading,
                onSaveEmail = { email -> viewModel.saveOwnerEmail(email) }
            )
            
            SetupStep.COMPLETED -> {
                // This should not be reached as we navigate away when completed
            }
        }
    }
}

/**
 * Biometric authentication screen
 */
@Composable
fun BiometricAuthScreen(
    isLoading: Boolean,
    onAuthenticate: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Owner Enrollment",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Authenticate with your biometrics to continue",
            style = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onAuthenticate,
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Authenticate")
            }
        }
    }
}

/**
 * Selfie capture screen
 */
@Composable
fun SelfieCaptureScreen(
    isLoading: Boolean,
    onSelfieCaptured: (android.graphics.Bitmap) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Capture Reference Selfie",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Please position your face in the frame",
            style = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // In a real implementation, this would be a camera preview
        Box(
            modifier = Modifier
                .size(200.dp)
                .padding(16.dp)
        ) {
            // Placeholder for camera preview
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                // Camera preview would go here
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                // In a real implementation, this would capture a photo
                // For now, we'll just simulate success
                // Create a dummy bitmap for demonstration
                val bitmap = android.graphics.Bitmap.createBitmap(100, 100, android.graphics.Bitmap.Config.ARGB_8888)
                onSelfieCaptured(bitmap)
            },
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Capture Selfie")
            }
        }
    }
}

/**
 * Email setup screen
 */
@Composable
fun EmailSetupScreen(
    isLoading: Boolean,
    onSaveEmail: (String) -> Unit
) {
    var email by remember { mutableStateOf(TextFieldValue()) }
    
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Secure Email Setup",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Enter your email for evidence alerts",
            style = MaterialTheme.typography.bodyMedium
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = { onSaveEmail(email.text) },
            enabled = !isLoading && email.text.isNotBlank()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Complete Setup")
            }
        }
    }
}