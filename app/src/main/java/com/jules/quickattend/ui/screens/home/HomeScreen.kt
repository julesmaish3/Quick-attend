package com.jules.quickattend.ui.screens.home

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.jules.quickattend.navigation.Routes

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val uid = auth.currentUser?.uid
    val database = FirebaseDatabase.getInstance().getReference("Users").child(uid ?: "")

    var userName by remember { mutableStateOf("") }
    var userRole by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            onNavigate(Routes.QR_SCANNER)
        } else {
            Toast.makeText(context, "Camera permission required for QR scan", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(uid) {
        if (uid != null) {
            database.get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val email = snapshot.child("email").value.toString()
                    userName = email.split("@")[0]
                    userRole = snapshot.child("role").value.toString()
                    department = snapshot.child("department").value.toString()
                }
                isLoading = false
            }.addOnFailureListener {
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        HomeScreenContent(
            userName = userName,
            userRole = userRole,
            department = department,
            onNavigate = onNavigate,
            onLogout = {
                auth.signOut()
                onNavigate(Routes.LOGIN)
            },
            onRequestCamera = {
                val permissionCheckResult = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                    onNavigate(Routes.QR_SCANNER)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    userName: String,
    userRole: String,
    department: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    onRequestCamera: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AttendSync", fontWeight = FontWeight.Bold) },
                actions = {
                    // Profile Icon in Top Bar for quick access
                    IconButton(onClick = { onNavigate(Routes.PROFILE) }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Welcome Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Welcome back,", color = Color.White.copy(alpha = 0.8f))
                    Text(
                        text = userName.ifBlank { "User" }.replaceFirstChar { it.uppercase() },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${userRole.ifBlank { "Student" }} | ${department.ifBlank { "General" }}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Quick Actions", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))

            // ✅ Tailored menus for Students vs Lecturers
            val menuItems = if (userRole.equals("Lecturer", ignoreCase = true) || userRole.equals("Admin", ignoreCase = true)) {
                listOf(
                    HomeMenuItem("Generate QR", Icons.Default.QrCode, "${Routes.GENERATE_QR}/Session_${System.currentTimeMillis()}"),
                    HomeMenuItem("Take Attendance", Icons.Default.CheckCircle, Routes.ATTENDANCE),
                    HomeMenuItem("View Reports", Icons.Default.BarChart, Routes.REPORTS),
                    HomeMenuItem("Manage Lessons", Icons.AutoMirrored.Filled.Assignment, Routes.LESSON_MANAGEMENT),
                    HomeMenuItem("Admin Panel", Icons.Default.AdminPanelSettings, Routes.ADMIN),
                    HomeMenuItem("My Profile", Icons.Default.Person, Routes.PROFILE)
                )
            } else {
                listOf(
                    // ✅ Student Options
                    HomeMenuItem("Mark Attendance", Icons.Default.QrCodeScanner, Routes.QR_SCANNER),
                    HomeMenuItem("My Tasks", Icons.AutoMirrored.Filled.Assignment, Routes.STUDENT_ASSIGNMENTS),
                    HomeMenuItem("Attendance Info", Icons.Default.History, Routes.REPORTS),
                    HomeMenuItem("My Profile", Icons.Default.Person, Routes.PROFILE),
                    HomeMenuItem("Department", Icons.Default.School, Routes.ABOUT),
                    HomeMenuItem("Help", Icons.Default.Info, Routes.ABOUT)
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(menuItems) { item ->
                    HomeMenuCard(item) {
                        if (item.route == Routes.QR_SCANNER) {
                            onRequestCamera()
                        } else {
                            onNavigate(item.route)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeMenuCard(item: HomeMenuItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .height(130.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(item.title, fontWeight = FontWeight.Medium)
        }
    }
}

data class HomeMenuItem(
    val title: String,
    val icon: ImageVector,
    val route: String
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    HomeScreenContent(
        userName = "Jane Doe",
        userRole = "Student",
        department = "Applied Science",
        onNavigate = {},
        onLogout = {},
        onRequestCamera = {}
    )
}
