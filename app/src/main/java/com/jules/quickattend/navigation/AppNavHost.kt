package com.jules.quickattend.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.jules.quickattend.Auth.LoginScreen
import com.jules.quickattend.Auth.RegisterScreen
import com.jules.quickattend.ui.screens.home.HomeScreen
import com.jules.quickattend.ui.screens.Qr.QrAttendanceScreen
import com.jules.quickattend.ui.screens.Attendance.AttendanceScreen
import com.jules.quickattend.ui.screens.Reports.ReportScreen
import com.jules.quickattend.ui.screens.Lessonmangement.LessonManagementScreen
import com.jules.quickattend.ui.screens.Lessonmangement.StudentAssignmentsScreen
import com.jules.quickattend.ui.screens.Adminn.AdminScreen
import com.jules.quickattend.ui.screens.Adminn.UserManagementScreen
import com.jules.quickattend.ui.screens.Adminn.SystemSettingsScreen
import com.jules.quickattend.ui.screens.Adminn.SecurityLogsScreen
import com.jules.quickattend.ui.screens.splash.SplashScreen
import com.jules.quickattend.ui.screens.Qr.GenerateQrScreen
import com.jules.quickattend.ui.screens.about.AboutScreen
import com.jules.quickattend.ui.screens.onboarding.OnBoardingScreen
import com.jules.quickattend.ui.screens.profile.ProfileScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        // 🚀 ENTRY FLOW
        composable(Routes.SPLASH) { SplashScreen(navController) }
        composable(Routes.ONBOARDING) { OnBoardingScreen(navController) }
        
        // 🔐 AUTHENTICATION
        composable(Routes.LOGIN) { LoginScreen(navController) }
        composable(Routes.REGISTER) { RegisterScreen(navController) }

        // 🏠 MAIN DASHBOARDS
        composable(Routes.HOME) {
            HomeScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Routes.ADMIN) { AdminScreen(navController) }

        // 📝 ATTENDANCE & QR
        composable(Routes.ATTENDANCE) { AttendanceScreen(navController) }
        composable(Routes.QR_SCANNER) { QrAttendanceScreen(navController) }
        composable("${Routes.GENERATE_QR}/{lessonId}") { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: ""
            GenerateQrScreen(navController, lessonId)
        }

        // 📊 REPORTS & ANALYTICS
        composable(Routes.REPORTS) { ReportScreen(navController) }
        composable(
            route = "${Routes.REPORTS}/{present}/{absent}?remarks={remarks}",
            arguments = listOf(
                navArgument("present") { type = NavType.IntType },
                navArgument("absent") { type = NavType.IntType },
                navArgument("remarks") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null 
                }
            )
        ) { backStackEntry ->
            val present = backStackEntry.arguments?.getInt("present") ?: 0
            val absent = backStackEntry.arguments?.getInt("absent") ?: 0
            val remarks = backStackEntry.arguments?.getString("remarks")
            ReportScreen(navController, present, absent, remarks)
        }

        // 📚 LESSON & ASSIGNMENTS
        composable(Routes.LESSON_MANAGEMENT) { LessonManagementScreen(navController) }
        composable(Routes.STUDENT_ASSIGNMENTS) { StudentAssignmentsScreen(navController) }

        // 🛡️ ADMIN MANAGEMENT
        composable(Routes.USER_MANAGEMENT) { UserManagementScreen(navController) }
        composable(Routes.SYSTEM_SETTINGS) { SystemSettingsScreen(navController) }
        composable(Routes.SECURITY_LOGS) { SecurityLogsScreen(navController) }

        // 👤 PROFILE & INFO
        composable(Routes.PROFILE) { ProfileScreen(navController) }
        composable(Routes.ABOUT) { AboutScreen(navController) }
    }
}
