package com.jules.quickattend.ui.screens.Adminn

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityLogsScreen(navController: NavController) {
    // Dummy logs for now
    val logs = remember {
        listOf(
            LogEntry("Admin Login", "Success", System.currentTimeMillis()),
            LogEntry("User Deletion", "Success", System.currentTimeMillis() - 3600000),
            LogEntry("Setting Update", "Modified", System.currentTimeMillis() - 7200000),
            LogEntry("System Scan", "Completed", System.currentTimeMillis() - 86400000)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Security Logs", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(logs) { log ->
                LogItem(log)
            }
        }
    }
}

@Composable
fun LogItem(log: LogEntry) {
    val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Lock, null, tint = Color.Gray)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(text = log.action, fontWeight = FontWeight.Bold)
                Text(text = log.status, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
            }
            Spacer(Modifier.weight(1f))
            Text(text = sdf.format(Date(log.timestamp)), fontSize = 12.sp, color = Color.Gray)
        }
    }
}

data class LogEntry(val action: String, val status: String, val timestamp: Long)
