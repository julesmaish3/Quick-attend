package com.jules.quickattend.ui.screens.Reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

@Composable
fun ReportScreen(
    navController: NavController,
    presentCount: Int = 0,
    absentCount: Int = 0,
    remarks: String? = null
) {
    val totalStudents = presentCount + absentCount
    val attendanceRate = if (totalStudents > 0) (presentCount.toFloat() / totalStudents) else 0f
    val absentRate = if (totalStudents > 0) (absentCount.toFloat() / totalStudents) else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F6FA))
            .padding(16.dp)
    ) {
        Text(
            text = "Reports & Analytics",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = "Overview of attendance and lesson performance",
            color = Color.Gray,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ReportCard("Total Students", totalStudents.toString(), Color(0xFF2E7D32))
            ReportCard("Attendance Rate", "${(attendanceRate * 100).toInt()}%", Color(0xFF1565C0))
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ReportCard("Present Today", presentCount.toString(), Color(0xFF6A1B9A))
            ReportCard("Absent Today", absentCount.toString(), Color(0xFFC62828))
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Attendance Summary",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                ProgressRow("Present", attendanceRate, Color(0xFF2E7D32))
                Spacer(modifier = Modifier.height(10.dp))
                ProgressRow("Absent", absentRate, Color(0xFFC62828))
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        // System Insight / Remarks Section
        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (remarks != null) "Lecturer Remarks" else "System Insight",
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(5.dp))

                val insightText = remarks ?: if (attendanceRate > 0.75f) {
                    "Attendance is looking great! Students are engaging well with the system."
                } else if (totalStudents == 0) {
                    "No attendance data submitted yet. Please take attendance to see insights."
                } else {
                    "Attendance is below average. Consider checking up on absent students."
                }

                Text(
                    text = insightText,
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Dashboard")
        }
    }
}

@Composable
fun ReportCard(title: String, value: String, color: Color) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = Modifier
            .width(160.dp)
            .height(90.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun ProgressRow(label: String, progress: Float, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label)
            Text(text = "${(progress * 100).toInt()}%")
        }
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ReportScreenPreview(){
    ReportScreen(
        navController = rememberNavController(), 
        presentCount = 10, 
        absentCount = 2,
        remarks = "Class participated actively in the QR scanning session."
    )
}
