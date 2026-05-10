package com.jules.quickattend.models

data class AttendanceRecord(
    val studentId: String = "",
    val studentName: String = "",
    val course: String = "",
    val department: String = "",
    val date: String = "",
    val time: String = "",
    val status: String = "",
    val qrSessionId: String = ""
)
data class Assignment(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val dueDate: String = "",
    val courseName: String = "",
    val lecturerId: String = ""
)

data class Submission(
    val studentId: String = "",
    val studentName: String = "",
    val assignmentId: String = "",
    val status: String = "Pending" // "Pending" or "Completed"
)
