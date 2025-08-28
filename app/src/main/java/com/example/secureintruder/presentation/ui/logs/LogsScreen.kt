package com.example.secureintruder.presentation.ui.logs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.secureintruder.R

/**
 * Logs screen for viewing intruder detection logs
 */
@Composable
fun LogsScreen(
    logs: List<IntruderLogItem>,
    onLogSelected: (IntruderLogItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header
        Text(
            text = "Intruder Logs",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Logs list
        if (logs.isEmpty()) {
            EmptyLogsView()
        } else {
            LogsListView(logs, onLogSelected)
        }
    }
}

/**
 * Empty logs view
 */
@Composable
fun EmptyLogsView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No intruder attempts recorded",
            style = MaterialTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Intruder detection logs will appear here",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Logs list view
 */
@Composable
fun LogsListView(
    logs: List<IntruderLogItem>,
    onLogSelected: (IntruderLogItem) -> Unit
) {
    LazyColumn {
        items(logs) { log ->
            LogItemCard(
                log = log,
                onLogSelected = onLogSelected
            )
            
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * Log item card
 */
@Composable
fun LogItemCard(
    log: IntruderLogItem,
    onLogSelected: (IntruderLogItem) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { onLogSelected(log) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = log.date,
                    style = MaterialTheme.typography.titleMedium
                )
                
                if (log.isConfirmedIntruder) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Warning,
                        contentDescription = "Confirmed Intruder",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Time: ${log.time}",
                style = MaterialTheme.typography.bodyMedium
            )
            
            if (log.location != null) {
                Text(
                    text = "Location: ${log.location}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            if (log.unlockType != null) {
                Text(
                    text = "Unlock Type: ${log.unlockType}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = if (log.isConfirmedIntruder) "Confirmed Intruder" else "Unverified Access",
                style = MaterialTheme.typography.labelMedium,
                color = if (log.isConfirmedIntruder) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
        }
    }
}

/**
 * Data class for intruder log items
 */
data class IntruderLogItem(
    val id: Long,
    val date: String,
    val time: String,
    val location: String?,
    val unlockType: String?,
    val isConfirmedIntruder: Boolean,
    val photoPath: String?,
    val videoPath: String?
)