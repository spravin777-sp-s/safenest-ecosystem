package com.safenest.child.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.safenest.child.presentation.dataviewer.*
import com.safenest.child.ui.theme.SafeNestTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel

@AndroidEntryPoint
class DataViewerDashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SafeNestTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DeepNavy
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        enterTransition = com.safenest.child.ui.components.NavTransitions.enterTransition,
                        exitTransition = com.safenest.child.ui.components.NavTransitions.exitTransition,
                        popEnterTransition = com.safenest.child.ui.components.NavTransitions.popEnterTransition,
                        popExitTransition = com.safenest.child.ui.components.NavTransitions.popExitTransition
                    ) {
                        composable("dashboard") {
                            DataViewerDashboard(onNavigateToScreen = { screen ->
                                navController.navigate(screen)
                            })
                        }
                        composable("Messages") { MessagesViewerScreen(hiltViewModel()) }
                        composable("AppSessions") { AppSessionsViewerScreen(hiltViewModel()) }
                        composable("Locations") { LocationViewerScreen(hiltViewModel()) }
                        composable("Calls") { CallLogViewerScreen(hiltViewModel()) }
                        composable("WebHistory") { WebHistoryViewerScreen(hiltViewModel()) }
                        composable("Searches") { SearchesViewerScreen(hiltViewModel()) }
                        composable("DeviceEvents") { DeviceEventsViewerScreen(hiltViewModel()) }
                        composable("Clipboard") { ClipboardViewerScreen(hiltViewModel()) }
                        composable("MediaQueue") { MediaQueueViewerScreen(hiltViewModel()) }
                        composable("SosEvents") { SosEventsViewerScreen(hiltViewModel()) }
                        composable("MonitoringRecords") { MonitoringRecordsViewerScreen(hiltViewModel()) }
                        composable("Alerts") { AlertsViewerScreen(hiltViewModel()) }
                        composable("KeywordHits") { KeywordHitsViewerScreen(hiltViewModel()) }
                        composable("GeofenceEvents") { GeofenceEventsViewerScreen(hiltViewModel()) }
                    }
                }
            }
        }
    }
}
