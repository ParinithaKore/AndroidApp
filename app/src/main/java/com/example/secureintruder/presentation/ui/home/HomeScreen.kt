package com.example.secureintruder.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.secureintruder.R

/**
 * Home screen for the main dashboard
 */
@Composable
fun HomeScreen(
    isDetectionEnabled: Boolean,
    lastIntruderDetected: String?,
    onToggleDetection: (Boolean) -> Unit,
    onViewLogs: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Intruder Detection",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Detection status card
        DetectionStatusCard(
            isDetectionEnabled = isDetectionEnabled,
            onToggleDetection = onToggleDetection
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Last intruder card
        LastIntruderCard(
            lastIntruderDetected = lastIntruderDetected
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = onViewLogs,
                modifier = Modifier.weight(1f)
            ) {
                Text("View Logs")
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Button(
                onClick = { /* TODO: Implement settings */ },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("Settings")
            }
        }
    }
}

/**
 * Detection status card
 */
@Composable
fun DetectionStatusCard(
    isDetectionEnabled: Boolean,
    onToggleDetection: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isDetectionEnabled) "Detection Active" else "Detection Inactive",
                    style = MaterialTheme.typography.titleLarge
                )
                
                Switch(
                    checked = isDetectionEnabled,
                    onCheckedChange = onToggleDetection
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = if (isDetectionEnabled) {
                    "Monitoring for unauthorized access"
                } else {
                    "Enable to monitor for intruders"
                },
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Last intruder card
 */
@Composable
fun LastIntruderCard(
    lastIntruderDetected: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Last Intruder Detected",
                style = MaterialTheme.typography.titleLarge
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (lastIntruderDetected != null) {
                Text(
                    text = lastIntruderDetected,
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Text(
                    text = "No intruders detected yet",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}