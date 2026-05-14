package com.mindmatrix.vidyavahini.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.vidyavahini.presentation.screens.AlertsScreen
import com.mindmatrix.vidyavahini.presentation.screens.DashboardScreen
import com.mindmatrix.vidyavahini.presentation.screens.LanguageSelectionScreen
import com.mindmatrix.vidyavahini.presentation.screens.LiveBusStatusScreen
import com.mindmatrix.vidyavahini.presentation.screens.LoginRegisterScreen
import com.mindmatrix.vidyavahini.presentation.screens.OfflineSyncScreen
import com.mindmatrix.vidyavahini.presentation.screens.ParentNotificationScreen
import com.mindmatrix.vidyavahini.presentation.screens.PingScreen
import com.mindmatrix.vidyavahini.presentation.screens.ProfileSetupScreen
import com.mindmatrix.vidyavahini.presentation.screens.RouteSelectionScreen
import com.mindmatrix.vidyavahini.presentation.screens.SettingsScreen
import com.mindmatrix.vidyavahini.presentation.screens.SplashScreen

@Composable
fun AppNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = NavRoutes.SPLASH) {
        composable(NavRoutes.SPLASH) { SplashScreen(navController) }
        composable(NavRoutes.LANGUAGE) { LanguageSelectionScreen(navController) }
        composable(NavRoutes.LOGIN) { LoginRegisterScreen(navController) }
        composable(NavRoutes.PROFILE) { ProfileSetupScreen(navController) }
        composable(NavRoutes.ROUTE_SELECTION) { RouteSelectionScreen(navController) }
        composable(NavRoutes.DASHBOARD) { DashboardScreen(navController) }
        composable(NavRoutes.LIVE_STATUS) { LiveBusStatusScreen(navController) }
        composable(NavRoutes.PING) { PingScreen(navController) }
        composable(NavRoutes.ALERTS) { AlertsScreen(navController) }
        composable(NavRoutes.PARENT) { ParentNotificationScreen(navController) }
        composable(NavRoutes.SETTINGS) { SettingsScreen(navController) }
        composable(NavRoutes.OFFLINE_SYNC) { OfflineSyncScreen(navController) }
    }
}
