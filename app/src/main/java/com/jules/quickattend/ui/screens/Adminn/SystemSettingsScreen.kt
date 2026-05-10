package com.jules.quickattend.ui.screens.Adminn

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemSettingsScreen(navController: NavController) {
    var attendanceThreshold by remember { mutableFloatStateOf(0.75f) }
    var allowLateEntry by remember { mutableStateOf(true) }
    var notificationEnabled by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("System Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("General Configurations", style = MaterialTheme.typography.titleMedium)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Attendance Passing Threshold: ${(attendanceThreshold * 100).toInt()}%")
                    Slider(
                        value = attendanceThreshold,
                        onValueChange = { attendanceThreshold = it }
                    )
                }
            }

            ListItem(
                headlineContent = { Text("Allow Late Entry") },
                supportingContent = { Text("Enable students to scan QR after session start") },
                trailingContent = {
                    Switch(checked = allowLateEntry, onCheckedChange = { allowLateEntry = it })
                }
            )

            ListItem(
                headlineContent = { Text("System Notifications") },
                supportingContent = { Text("Receive alerts for low attendance sessions") },
                trailingContent = {
                    Switch(checked = notificationEnabled, onCheckedChange = { notificationEnabled = it })
                }
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { /* Save logic here */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Changes")
            }
        }
    }
}
