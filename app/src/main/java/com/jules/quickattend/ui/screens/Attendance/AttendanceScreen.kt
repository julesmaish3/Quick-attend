package com.jules.quickattend.ui.screens.Attendance

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.jules.quickattend.models.AttendanceRecord
import com.jules.quickattend.navigation.Routes
import java.text.SimpleDateFormat
import java.util.*

// 📦 UI Data Model
data class Student(
    val id: String = "",
    val name: String,
    val department: String = "General",
    val present: MutableState<Boolean> = mutableStateOf(false)
)

@Composable
fun AttendanceScreen(navController: NavController) {
    val context = LocalContext.current
    val db = remember { FirebaseDatabase.getInstance() }
    val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    
    val students = remember { mutableStateListOf<Student>() }
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    // 🔍 1. Initial Fetch of all registered Students
    LaunchedEffect(Unit) {
        db.getReference("Users")
            .orderByChild("role")
            .equalTo("Student")
            .get()
            .addOnSuccessListener { snapshot ->
                students.clear()
                snapshot.children.forEach { child ->
                    val email = child.child("email").value.toString()
                    val dept = child.child("department").value.toString()
                    students.add(
                        Student(
                            id = child.key ?: "",
                            name = email.split("@")[0].replaceFirstChar { it.uppercase() },
                            department = dept
                        )
                    )
                }
                isLoading = false
            }.addOnFailureListener {
                isLoading = false
            }
    }

    // ⚡ 2. Live Listener for QR Scans (The "Uploaded" List)
    DisposableEffect(currentDate) {
        val attendanceRef = db.getReference("Attendance").child(currentDate)
        
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Check each student record currently in the session
                snapshot.children.forEach { scanRecord ->
                    val studentId = scanRecord.key
                    // ✅ FIXED: Using explicit 'matchedStudent' to avoid 'it' conflicts
                    val matchedStudent = students.find { it.id == studentId }
                    if (matchedStudent != null) {
                        matchedStudent.present.value = true
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        
        attendanceRef.addValueEventListener(listener)
        onDispose {
            attendanceRef.removeEventListener(listener)
        }
    }

    AttendanceContent(
        students = students,
        isLoading = isLoading,
        isSaving = isSaving,
        onBackClick = { navController.popBackStack() },
        onSubmitClick = {
            isSaving = true
            val currentTime = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
            val attendanceRef = db.getReference("Attendance").child(currentDate)

            val presentCount = students.count { it.present.value }
            val absentCount = students.size - presentCount

            // Bulk update to finalize the session
            val updates = mutableMapOf<String, Any>()
            students.forEach { student ->
                val record = AttendanceRecord(
                    studentId = student.id,
                    studentName = student.name,
                    course = "Manual Session",
                    department = student.department,
                    date = currentDate,
                    time = currentTime,
                    status = if (student.present.value) "Present" else "Absent"
                )
                updates[student.id] = record
            }

            attendanceRef.updateChildren(updates).addOnSuccessListener {
                isSaving = false
                Toast.makeText(context, "Session finalized!", Toast.LENGTH_SHORT).show()
                navController.navigate("${Routes.REPORTS}/$presentCount/$absentCount?remarks=QR Session Completed")
            }.addOnFailureListener { exception ->
                isSaving = false
                Toast.makeText(context, "Error: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceContent(
    students: List<Student>,
    isLoading: Boolean,
    isSaving: Boolean,
    onBackClick: () -> Unit,
    onSubmitClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Attendance List", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color(0xFFF4F6FA))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Students appear here live as they scan the QR code.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(students) { student ->
                        StudentCard(student)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onSubmitClick,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isSaving && students.isNotEmpty()
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        val present = students.count { it.present.value }
                        Text("Finalize Session ($present Present)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun StudentCard(student: Student) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(if (student.present.value) 4.dp else 1.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (student.present.value) Color(0xFFE8F5E9) else Color.White
        ),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = student.name, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = if (student.present.value) "✅ Scanned" else "⌛ Waiting...",
                    fontSize = 12.sp,
                    color = if (student.present.value) Color(0xFF2E7D32) else Color.Gray
                )
            }
            Checkbox(
                checked = student.present.value,
                onCheckedChange = { isChecked -> student.present.value = isChecked }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AttendanceScreenPreview() {
    val dummyStudents = listOf(
        Student("1", "John Doe", "Computing", remember { mutableStateOf(true) }),
        Student("2", "Jane Kim", "Business", remember { mutableStateOf(false) }),
        Student("3", "Brian Otieno", "Engineering", remember { mutableStateOf(false) })
    )
    AttendanceContent(
        students = dummyStudents,
        isLoading = false,
        isSaving = false,
        onBackClick = {},
        onSubmitClick = {}
    )
}
