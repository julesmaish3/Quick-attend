package com.jules.quickattend.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.jules.quickattend.navigation.Routes

@Composable
fun ProfileScreen(navController: NavController) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    
    // Firebase logic - only initialized when not in preview
    val auth = if (!isPreview) remember { FirebaseAuth.getInstance() } else null
    val uid = auth?.currentUser?.uid ?: ""
    val db = if (!isPreview && uid.isNotEmpty()) remember { FirebaseDatabase.getInstance().getReference("Users").child(uid) } else null

    var email by remember { mutableStateOf("Loading...") }
    var fullName by remember { mutableStateOf("Loading...") }
    var phoneNumber by remember { mutableStateOf("Loading...") }
    var userId by remember { mutableStateOf("Loading...") }
    var role by remember { mutableStateOf("Loading...") }
    var department by remember { mutableStateOf("Loading...") }
    var isLoading by remember { mutableStateOf(!isPreview) }

    // Edit states
    var isEditing by remember { mutableStateOf(false) }
    var editedFullName by remember { mutableStateOf("") }
    var editedPhoneNumber by remember { mutableStateOf("") }
    var editedUserId by remember { mutableStateOf("") }
    var editedRole by remember { mutableStateOf("") }
    var editedDepartment by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (db != null) {
            db.get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    email = snapshot.child("email").value?.toString() ?: ""
                    fullName = snapshot.child("fullName").value?.toString() ?: ""
                    phoneNumber = snapshot.child("phoneNumber").value?.toString() ?: ""
                    userId = snapshot.child("userId").value?.toString() ?: ""
                    role = snapshot.child("role").value?.toString() ?: ""
                    department = snapshot.child("department").value?.toString() ?: ""
                    
                    // Initialize edit fields
                    editedFullName = fullName
                    editedPhoneNumber = phoneNumber
                    editedUserId = userId
                    editedRole = role
                    editedDepartment = department
                }
                isLoading = false
            }.addOnFailureListener {
                isLoading = false
                Toast.makeText(context, "Failed to load profile", Toast.LENGTH_SHORT).show()
            }
        }
    }

    ProfileContent(
        email = email,
        fullName = fullName,
        phoneNumber = phoneNumber,
        userId = userId,
        role = role,
        department = department,
        isEditing = isEditing,
        editedFullName = editedFullName,
        editedPhoneNumber = editedPhoneNumber,
        editedUserId = editedUserId,
        editedRole = editedRole,
        editedDepartment = editedDepartment,
        isLoading = isLoading,
        onFullNameChange = { editedFullName = it },
        onPhoneNumberChange = { editedPhoneNumber = it },
        onUserIdChange = { editedUserId = it },
        onRoleChange = { editedRole = it },
        onDepartmentChange = { editedDepartment = it },
        onToggleEdit = {
            if (isEditing) {
                // Save logic
                if (db != null) {
                    isLoading = true
                    val updates = mapOf(
                        "fullName" to editedFullName,
                        "phoneNumber" to editedPhoneNumber,
                        "userId" to editedUserId,
                        "role" to editedRole,
                        "department" to editedDepartment
                    )
                    db.updateChildren(updates).addOnSuccessListener {
                        fullName = editedFullName
                        phoneNumber = editedPhoneNumber
                        userId = editedUserId
                        role = editedRole
                        department = editedDepartment
                        isEditing = false
                        isLoading = false
                        Toast.makeText(context, "Profile updated successfully", Toast.LENGTH_SHORT).show()
                    }.addOnFailureListener {
                        isLoading = false
                        Toast.makeText(context, "Failed to update profile", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                isEditing = true
            }
        },
        onBackClick = { navController.popBackStack() },
        onLogoutClick = {
            auth?.signOut()
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    email: String,
    fullName: String,
    phoneNumber: String,
    userId: String,
    role: String,
    department: String,
    isEditing: Boolean,
    editedFullName: String,
    editedPhoneNumber: String,
    editedUserId: String,
    editedRole: String,
    editedDepartment: String,
    isLoading: Boolean,
    onFullNameChange: (String) -> Unit,
    onPhoneNumberChange: (String) -> Unit,
    onUserIdChange: (String) -> Unit,
    onRoleChange: (String) -> Unit,
    onDepartmentChange: (String) -> Unit,
    onToggleEdit: () -> Unit,
    onBackClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleEdit) {
                        Icon(
                            imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                            contentDescription = if (isEditing) "Save" else "Edit",
                            tint = if (isEditing) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading && !isEditing) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                // Profile Avatar
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val displayName = if (isEditing) editedFullName else if (fullName.isNotEmpty() && fullName != "Loading...") fullName else email.split("@")[0].replaceFirstChar { it.uppercase() }
                Text(
                    text = displayName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                
                if (isEditing) {
                    Text(text = "Editing Profile", color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                } else {
                    Text(text = role, color = Color.Gray, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Info Section
                ProfileInfoItem(
                    label = "Full Name",
                    value = if (isEditing) editedFullName else fullName,
                    icon = Icons.Default.Badge,
                    isEditing = isEditing,
                    onValueChange = onFullNameChange
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ProfileInfoItem(
                    label = "User ID / Registration No",
                    value = if (isEditing) editedUserId else userId,
                    icon = Icons.Default.Fingerprint,
                    isEditing = isEditing,
                    onValueChange = onUserIdChange
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                ProfileInfoItem(
                    label = "Phone Number",
                    value = if (isEditing) editedPhoneNumber else phoneNumber,
                    icon = Icons.Default.Phone,
                    isEditing = isEditing,
                    onValueChange = onPhoneNumberChange
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                ProfileInfoItem(
                    label = "Email Address",
                    value = email,
                    icon = Icons.Default.Email,
                    isEditing = false
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                ProfileInfoItem(
                    label = "Role",
                    value = if (isEditing) editedRole else role,
                    icon = Icons.Default.Work,
                    isEditing = isEditing,
                    onValueChange = onRoleChange
                )

                Spacer(modifier = Modifier.height(12.dp))

                ProfileInfoItem(
                    label = "Department",
                    value = if (isEditing) editedDepartment else department,
                    icon = Icons.Default.School,
                    isEditing = isEditing,
                    onValueChange = onDepartmentChange
                )

                Spacer(modifier = Modifier.height(32.dp))

                if (isEditing) {
                    Button(
                        onClick = onToggleEdit,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Changes", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onLogoutClick,
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Log Out", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ProfileInfoItem(
    label: String,
    value: String,
    icon: ImageVector,
    isEditing: Boolean,
    onValueChange: (String) -> Unit = {}
) {
    if (isEditing) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = { Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
    } else {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = label, fontSize = 12.sp, color = Color.Gray)
                    Text(text = value.ifEmpty { "Not set" }, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
    ProfileContent(
        email = "jules@quickattend.com",
        fullName = "Jules Mwangi",
        phoneNumber = "+254 712 345 678",
        userId = "SCT221-0001/2024",
        role = "Student",
        department = "Computer Science",
        isEditing = false,
        editedFullName = "Jules Mwangi",
        editedPhoneNumber = "+254 712 345 678",
        editedUserId = "SCT221-0001/2024",
        editedRole = "Student",
        editedDepartment = "Computer Science",
        isLoading = false,
        onFullNameChange = {},
        onPhoneNumberChange = {},
        onUserIdChange = {},
        onRoleChange = {},
        onDepartmentChange = {},
        onToggleEdit = {},
        onBackClick = {},
        onLogoutClick = {}
    )
}
