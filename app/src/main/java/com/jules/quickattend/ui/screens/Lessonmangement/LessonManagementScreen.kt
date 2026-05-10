package com.jules.quickattend.ui.screens.Lessonmangement

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.People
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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.jules.quickattend.navigation.Routes
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonManagementScreen(navController: NavController) {
    val context = LocalContext.current
    val db = FirebaseDatabase.getInstance()
    val auth = FirebaseAuth.getInstance()
    val lecturerId = auth.currentUser?.uid ?: ""

    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var lecturerComment by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var allStudents by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var submissionsList by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var postedAssignments by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    
    // ✅ NEW: Track which assignment is selected for the progress list
    var selectedAssignmentId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        // 1. Monitor All Registered Students
        db.getReference("Users").orderByChild("role").equalTo("Student")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    allStudents = snapshot.children.map { 
                        it.child("email").value.toString() to it.key.toString() 
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })

        // 2. Monitor Submissions (Real-time data)
        db.getReference("Submissions")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    submissionsList = snapshot.children.mapNotNull { 
                        @Suppress("UNCHECKED_CAST")
                        it.value as? Map<String, String> 
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })

        // 3. Monitor Assignments
        db.getReference("Assignments")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    postedAssignments = snapshot.children.mapNotNull { 
                        @Suppress("UNCHECKED_CAST")
                        val map = it.value as? Map<String, String>
                        if (map?.get("lecturerId") == lecturerId) map else null
                    }
                    if (selectedAssignmentId == null && postedAssignments.isNotEmpty()) {
                        selectedAssignmentId = postedAssignments[0]["id"]
                    }
                    isLoading = false
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    // Filter students based on selected assignment
    val completedStudents = allStudents.filter { student ->
        submissionsList.any { sub -> 
            sub["assignmentId"] == selectedAssignmentId && sub["studentId"] == student.second 
        }
    }.map { it.first }

    val incompleteStudents = allStudents.filter { student ->
        !submissionsList.any { sub -> 
            sub["assignmentId"] == selectedAssignmentId && sub["studentId"] == student.second 
        }
    }.map { it.first }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manage Lessons", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text("New Assignment", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Instructions") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = course, onValueChange = { course = it }, label = { Text("Course Name") }, modifier = Modifier.fillMaxWidth())

                    Button(
                        onClick = {
                            if (title.isBlank() || course.isBlank()) {
                                Toast.makeText(context, "Title and Course are required", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val id = UUID.randomUUID().toString()
                            val assignment = mapOf(
                                "id" to id,
                                "title" to title,
                                "description" to desc,
                                "course" to course,
                                "lecturerId" to lecturerId
                            )
                            db.getReference("Assignments").child(id).setValue(assignment).addOnSuccessListener {
                                Toast.makeText(context, "Assignment Posted!", Toast.LENGTH_SHORT).show()
                                title = ""; desc = ""; course = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) {
                        Text("Post Assignment")
                    }
                }

                item { HorizontalDivider() }

                item { Text("My Assignments (Tap to track progress)", style = MaterialTheme.typography.titleMedium) }

                items(postedAssignments) { assignment ->
                    val isSelected = selectedAssignmentId == assignment["id"]
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selectedAssignmentId = assignment["id"] },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        ListItem(
                            headlineContent = { Text(assignment["title"] ?: "", fontWeight = FontWeight.Bold) },
                            supportingContent = { Text(assignment["course"] ?: "") },
                            leadingContent = { Icon(Icons.AutoMirrored.Filled.Assignment, null) },
                            trailingContent = {
                                IconButton(onClick = {
                                    db.getReference("Assignments").child(assignment["id"] ?: "").removeValue()
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
                }

                item { HorizontalDivider() }

                // --- PROGRESS SECTION ---
                item { 
                    val selectedTitle = postedAssignments.find { it["id"] == selectedAssignmentId }?.get("title") ?: "Selected Task"
                    Text("Progress for: $selectedTitle", style = MaterialTheme.typography.titleMedium) 
                }

                item {
                    Text("Completed (${completedStudents.size}):", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
                
                items(completedStudents) { email ->
                    ListItem(
                        headlineContent = { Text(email, fontSize = 14.sp) },
                        trailingContent = { Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32)) }
                    )
                }

                item {
                    Text("Pending (${incompleteStudents.size}):", color = Color.Red, fontWeight = FontWeight.Bold)
                }

                items(incompleteStudents) { email ->
                    ListItem(
                        headlineContent = { Text(email, fontSize = 14.sp) },
                        trailingContent = { Icon(Icons.Default.People, null, tint = Color.LightGray) }
                    )
                }

                item {
                    OutlinedTextField(
                        value = lecturerComment,
                        onValueChange = { lecturerComment = it },
                        label = { Text("Final Remarks for Analytics") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val absent = incompleteStudents.size
                            val present = completedStudents.size
                            val encodedComment = Uri.encode(lecturerComment.ifBlank { "Task tracking finalized." })
                            navController.navigate("${Routes.REPORTS}/$present/$absent?remarks=$encodedComment")
                        },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Finish & View analytics")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LessonManagementScreenPreview() {
    LessonManagementScreen(navController = rememberNavController())
}
