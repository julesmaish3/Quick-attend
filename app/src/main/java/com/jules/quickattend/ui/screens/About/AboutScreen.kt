

package com.jules.quickattend.ui.screens.about

// =========================
// COMPOSE
// =========================
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =========================
// NAVIGATION
// =========================
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

// =========================
// YOUR PACKAGE R
// =========================
import com.jules.quickattend.R
import com.jules.quickattend.ui.screens.splash.SplashScreen

@Composable
fun AboutScreen(navController: NavController) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .paint(
                painter = painterResource(R.drawable.img_3), // 🔥 your image
                contentScale = ContentScale.Crop
            )
    ) {

        // =========================
        // OVERLAY (IMPORTANT)
        // =========================
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.7f),
                            Color(0xFF0D47A1).copy(alpha = 0.85f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Spacer(modifier = Modifier.height(20.dp))

                // =========================
                // TITLE
                // =========================
                Text(
                    text = "About us",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Smart Attendance Management System",
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(30.dp))

                // =========================
                // INFO CARD
                // =========================
                Card(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(10.dp)
                ) {

                    Column(modifier = Modifier.padding(20.dp)) {

                        AboutItem("App Name", "AttendSync")
                        AboutItem("Version", "1.0.0")
                        AboutItem("Developer", "QuickAttend Team")
                        AboutItem("Purpose", "Track student attendance efficiently")
                        AboutItem("Features", "QR Attendance, Reports, Admin Dashboard")

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "AttendSync simplifies attendance tracking using modern mobile technology. It enables lecturers and administrators to manage attendance efficiently, securely, and in real-time.",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // =========================
            // FOOTER
            // =========================
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Back")
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "© 2026 AttendSync",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

// =========================
// REUSABLE ITEM
// =========================
@Composable
fun AboutItem(title: String, value: String) {

    Column(modifier = Modifier.padding(vertical = 6.dp)) {

        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Text(
            text = value,
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AboutScreenPreview(){
    AboutScreen(navController = rememberNavController())}