package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.viewmodel.StaminaViewModel

sealed class Screen(val route: String) {
    data object Assessment : Screen("assessment")
    data object Dashboard : Screen("dashboard")
    data object GpsTracker : Screen("gps_tracker")
    data object RoutePlanner : Screen("route_planner")
    data object AiCoach : Screen("ai_coach")
    data object Analytics : Screen("analytics")
    data object History : Screen("history")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: StaminaViewModel = viewModel()
    val profile by viewModel.userProfile.collectAsState()

    val startDestination = if (profile?.assessmentCompleted == true) Screen.Dashboard.route else Screen.Assessment.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Assessment.route) {
            AssessmentScreen(viewModel = viewModel, onAssessmentComplete = {
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(Screen.Assessment.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateTracker = { navController.navigate(Screen.GpsTracker.route) },
                onNavigateRoutes = { navController.navigate(Screen.RoutePlanner.route) },
                onNavigateCoach = { navController.navigate(Screen.AiCoach.route) },
                onNavigateAnalytics = { navController.navigate(Screen.Analytics.route) },
                onNavigateHistory = { navController.navigate(Screen.History.route) }
            )
        }
        composable(Screen.GpsTracker.route) {
            GpsTrackerScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(Screen.RoutePlanner.route) {
            RoutePlannerScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.AiCoach.route) {
            AiCoachScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(Screen.Analytics.route) {
            ProgressAnalyticsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
        composable(Screen.History.route) {
            WorkoutHistoryScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }
    }
}
