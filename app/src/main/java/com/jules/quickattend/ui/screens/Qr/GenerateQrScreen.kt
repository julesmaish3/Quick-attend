

package com.jules.quickattend.ui.screens.Qr

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenerateQrScreen(navController: NavController, lessonId: String) {
    val qrBitmap = remember(lessonId) { generateQrBitmap(lessonId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Lesson QR Code") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Students should scan this code", style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(24.dp))

            qrBitmap?.let {
                Image(
                    bitmap = it.asImageBitmap(),
                    contentDescription = "QR Code",
                    modifier = Modifier.size(300.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
            Text("Lesson ID: $lessonId", style = MaterialTheme.typography.labelMedium)
        }
    }
}

// Helper to generate Bitmap from String
fun generateQrBitmap(content: String): Bitmap? {
    return try {
        val writer = QRCodeWriter()
        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512)
        val width = bitMatrix.width
        val height = bitMatrix.height
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
        for (x in 0 until width) {
            for (y in 0 until height) {
                bitmap.setPixel(x, y, if (bitMatrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
        bitmap
    } catch (e: Exception) {
        null
    }
}
// =========================
// PREVIEW SECTION
// =========================

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true)
@Composable
fun GenerateQrScreenPreview() {
    // We use a fake navController for the preview
    val navController = androidx.navigation.compose.rememberNavController()

    // Using a sample Lesson ID to see how the QR looks
    GenerateQrScreen(
        navController = navController,
        lessonId = "CS101-L5-2024"
    )
}
