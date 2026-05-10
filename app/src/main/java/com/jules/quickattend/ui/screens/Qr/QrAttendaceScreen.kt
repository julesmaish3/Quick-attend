package com.jules.quickattend.ui.screens.Qr

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.jules.quickattend.models.AttendanceRecord
import com.jules.quickattend.navigation.Routes
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrAttendanceScreen(navController: NavController) {
    val context = LocalContext.current
    var isProcessing by remember { mutableStateOf(false) }
    var scannedValue by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Scan QR Attendance", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (scannedValue == null) {
                // 📷 Real Camera Scanner Component
                QrScreen(
                    onScanned = { qrCode ->
                        scannedValue = qrCode
                        isProcessing = true
                        
                        // ✅ This function "uploads" the student's name to the list
                        handleAttendanceUpload(
                            qrCodeValue = qrCode,
                            context = context,
                            onComplete = { success ->
                                isProcessing = false
                                if (success) {
                                    // Navigate to Home after successful "upload"
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.QR_SCANNER) { inclusive = true }
                                    }
                                } else {
                                    scannedValue = null 
                                }
                            }
                        )
                    }
                )
            }

            if (isProcessing) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }
    }
}

private fun handleAttendanceUpload(
    qrCodeValue: String,
    context: android.content.Context,
    onComplete: (Boolean) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) {
        onComplete(false)
        return
    }

    val database = FirebaseDatabase.getInstance()
    val uid = user.uid

    // 1. Fetch Student Profile from the "Users" list
    database.getReference("Users").child(uid).get().addOnSuccessListener { snapshot ->
        if (!snapshot.exists()) {
            Toast.makeText(context, "Profile not found", Toast.LENGTH_SHORT).show()
            onComplete(false)
            return@addOnSuccessListener
        }

        val studentName = snapshot.child("email").value.toString().split("@")[0]
        val department = snapshot.child("department").value.toString()
        
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

        // 2. Upload name to the "Attendance" list for the Lecturer to see
        val attendanceRef = database.getReference("Attendance")
            .child(currentDate)
            .child(uid)

        val record = AttendanceRecord(
            studentId = uid,
            studentName = studentName,
            course = "QR Session: $qrCodeValue",
            department = department,
            date = currentDate,
            time = currentTime,
            status = "Present",
            qrSessionId = qrCodeValue
        )

        attendanceRef.setValue(record)
            .addOnSuccessListener {
                Toast.makeText(context, "Attendance Uploaded Successfully!", Toast.LENGTH_SHORT).show()
                onComplete(true)
            }
            .addOnFailureListener { onComplete(false) }
    }.addOnFailureListener { onComplete(false) }
}
