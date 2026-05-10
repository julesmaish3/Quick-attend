package com.jules.quickattend.ui.screens.Lessonmangement

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Send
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
import com.google.firebase.database.FirebaseDatabase
import com.jules.quickattend.navigation.Routes
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAssignmentsScreen(navController: NavController) {
    val context = LocalContext.current
    val db = remember { FirebaseDatabase.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }
    val uid = auth.currentUser?.uid ?: ""

    var isLoading by remember { mutableStateOf(true) }
    var assignments by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }
    var submissions by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        // 1. Fetch Assignments
        db.getReference("Assignments").get().addOnSuccessListener { snapshot ->
            assignments = snapshot.children.mapNotNull { 
                @Suppress("UNCHECKED_CAST")
                it.value as? Map<String, String> 
            }
            
            // 2. Fetch My Submissions to check what's already done
            db.getReference("Submissions")
                .orderByChild("studentId")
                .equalTo(uid)
                .get()
                .addOnSuccessListener { subSnapshot ->
                    submissions = subSnapshot.children.map { 
                        it.child("assignmentId").value.toString() 
                    }.toSet()
                    isLoading = false
                }
        }.addOnFailureListener {
            isLoading = false
            Toast.makeText(context, "Failed to load tasks", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Assignments", fontWeight = FontWeight.Bold) },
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
            if (assignments.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("No assignments posted yet.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(assignments) { item ->
                        val isDone = submissions.contains(item["id"])
                        AssignmentItem(
                            title = item["title"] ?: "No Title",
                            course = item["course"] ?: "General",
                            desc = item["description"] ?: "",
                            isCompleted = isDone,
                            onSend = {
                                submitWork(db, uid, item["id"] ?: "", context) {
                                    // Refresh list local state
                                    submissions = submissions + (item["id"] ?: "")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AssignmentItem(
    title: String,
    course: String,
    desc: String,
    isCompleted: Boolean,
    onSend: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) Color(0xFFE8F5E9) else Color.White
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Assignment, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                if (isCompleted) {
                    Text("Done ✅", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }
            }
            Text(text = "Course: $course", color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(text = desc, fontSize = 14.sp)
            
            if (!isCompleted) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onSend,
                    modifier = Modifier.align(Alignment.End),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Send, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Submit Task")
                }
            }
        }
    }
}

private fun submitWork(
    db: FirebaseDatabase, 
    uid: String, 
    assignmentId: String, 
    context: android.content.Context,
    onSuccess: () -> Unit
) {
    val subId = UUID.randomUUID().toString()
    val submission = mapOf(
        "id" to subId,
        "assignmentId" to assignmentId,
        "studentId" to uid,
        "timestamp" to System.currentTimeMillis()
    )
    
    db.getReference("Submissions").child(subId).setValue(submission).addOnSuccessListener {
        Toast.makeText(context, "Work Submitted!", Toast.LENGTH_SHORT).show()
        onSuccess()
    }
}

@Preview(showBackground = true)
@Composable
fun StudentAssignmentsScreenPreview() {
    StudentAssignmentsScreen(navController = rememberNavController())
}
