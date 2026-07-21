package com.safenest.parent.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.safenest.parent.presentation.activity.ActivityScreen
import com.safenest.parent.presentation.alerts.AlertsScreen
import com.safenest.parent.presentation.auth.AuthState
import com.safenest.parent.presentation.auth.AuthViewModel
import com.safenest.parent.presentation.auth.LoginScreen
import com.safenest.parent.presentation.auth.SignupScreen
import com.safenest.parent.presentation.chat.FamilyChatScreen
import com.safenest.parent.presentation.contacts.ContactsScreen
import com.safenest.parent.presentation.controls.ControlsScreen
import com.safenest.parent.presentation.device.DeviceEventsScreen
import com.safenest.parent.presentation.home.HomeScreen
import com.safenest.parent.presentation.schedule.ScheduledMonitoringScreen
import com.safenest.parent.presentation.home.HomeViewModel
import com.safenest.parent.presentation.keywords.KeywordsScreen
import com.safenest.parent.presentation.location.LocationScreen
import com.safenest.parent.presentation.log.MasterLogScreen
import com.safenest.parent.presentation.media.MediaVaultScreen
import com.safenest.parent.presentation.messages.MessagesScreen
import com.safenest.parent.presentation.reports.ReportsScreen
import com.safenest.parent.presentation.rules.RulesScreen
import com.safenest.parent.presentation.settings.SettingsScreen
import com.safenest.parent.presentation.setup.AddChildScreen
import com.safenest.parent.presentation.setup.PairingScreen
import com.safenest.parent.presentation.web.SearchHistoryScreen
import com.safenest.parent.presentation.web.WebHistoryScreen
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.theme.TextMuted
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.dp

@Composable
fun SafeNestNavGraph(startScreen: String? = null) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.authState.collectAsState()

    com.safenest.parent.ui.components.LiquidGlassWrapper {
      NavHost(
        navController = navController,
        startDestination = when (authState) {
            is AuthState.Authenticated -> Screen.Dashboard.route
            is AuthState.NeedsSetup -> Screen.Setup.route
            else -> Screen.Login.route
        },
        enterTransition = { 
            fadeIn(animationSpec = tween(400)) + 
            scaleIn(initialScale = 0.95f, animationSpec = tween(400)) +
            slideIntoContainer(androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Start, tween(400))
        },
        exitTransition = { 
            fadeOut(animationSpec = tween(400)) + 
            scaleOut(targetScale = 0.95f, animationSpec = tween(400)) +
            slideOutOfContainer(androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Start, tween(400))
        },
        popEnterTransition = { 
            fadeIn(animationSpec = tween(400)) + 
            scaleIn(initialScale = 0.95f, animationSpec = tween(400)) +
            slideIntoContainer(androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.End, tween(400))
        },
        popExitTransition = { 
            fadeOut(animationSpec = tween(400)) + 
            scaleOut(targetScale = 0.95f, animationSpec = tween(400)) +
            slideOutOfContainer(androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.End, tween(400))
        }
    ) {
        // Auth screens
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToSignup = { navController.navigate(Screen.Signup.route) }
            )
        }
        composable(Screen.Signup.route) {
            SignupScreen(
                onSignupSuccess = {
                    navController.navigate(Screen.Setup.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Setup.route) {
            AddChildScreen(
                onChildAdded = { navController.navigate(Screen.Pairing.route) }
            )
        }
        composable(Screen.Pairing.route) {
            PairingScreen(
                onPairingComplete = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Main app flow
        composable(Screen.Dashboard.route) {
            MainAppScreen(rootNavController = navController, startScreen = startScreen)
        }
      }
    }
}

@Composable
fun MainAppScreen(rootNavController: NavController, startScreen: String? = null) {
    val navController = rememberNavController()
    LaunchedEffect(startScreen) {
        if (startScreen != null) {
            val route = when (startScreen) {
                "sos" -> Screen.SOS.route
                "alerts" -> Screen.Alerts.route
                "location" -> Screen.Location.route
                "messages" -> Screen.Sms.route
                else -> null
            }
            if (route != null) {
                navController.navigate(route)
            }
        }
    }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val homeViewModel: HomeViewModel = hiltViewModel()
    val childProfile by homeViewModel.childProfile.collectAsState()
    val liveStatus by homeViewModel.liveStatus.collectAsState()
    val unreadAlerts by homeViewModel.unreadAlerts.collectAsState()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: ""

    // Detect screen orientation
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val navHostContent = @Composable { padding: androidx.compose.foundation.layout.PaddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(padding),
            enterTransition = { 
                fadeIn(animationSpec = androidx.compose.animation.core.tween(300)) + 
                scaleIn(initialScale = 0.95f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy, stiffness = androidx.compose.animation.core.Spring.StiffnessLow)) +
                slideIntoContainer(androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Start, animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy, stiffness = androidx.compose.animation.core.Spring.StiffnessLow))
            },
            exitTransition = { 
                fadeOut(animationSpec = androidx.compose.animation.core.tween(300)) + 
                scaleOut(targetScale = 0.95f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy, stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow)) +
                slideOutOfContainer(androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.Start, animationSpec = androidx.compose.animation.core.tween(300))
            },
            popEnterTransition = { 
                fadeIn(animationSpec = androidx.compose.animation.core.tween(300)) + 
                scaleIn(initialScale = 0.95f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy, stiffness = androidx.compose.animation.core.Spring.StiffnessLow)) +
                slideIntoContainer(androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.End, animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy, stiffness = androidx.compose.animation.core.Spring.StiffnessLow))
            },
            popExitTransition = { 
                fadeOut(animationSpec = androidx.compose.animation.core.tween(300)) + 
                scaleOut(targetScale = 0.95f, animationSpec = androidx.compose.animation.core.spring(dampingRatio = androidx.compose.animation.core.Spring.DampingRatioNoBouncy, stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow)) +
                slideOutOfContainer(androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection.End, animationSpec = androidx.compose.animation.core.tween(300))
            }
        ) {
            // Register ALL screens here
            composable(Screen.Dashboard.route) {
                HomeScreen(
                    onNavigateToLocation = { navController.navigate(Screen.Location.route) },
                    onNavigateToActivity = { navController.navigate(Screen.AppUsage.route) },
                    onNavigateToAlerts = { navController.navigate(Screen.Alerts.route) },
                    onNavigateToMessages = { navController.navigate(Screen.Sms.route) }
                )
            }
            composable(Screen.Activities.route) { MasterLogScreen() }
            composable(Screen.Calls.route) { CallsScreen() }
            composable(
                route = Screen.Sms.route + "?platform={platform}&contactId={contactId}",
                arguments = listOf(
                    androidx.navigation.navArgument("platform") {
                        type = androidx.navigation.NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    androidx.navigation.navArgument("contactId") {
                        type = androidx.navigation.NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val platform = backStackEntry.arguments?.getString("platform")
                val contactId = backStackEntry.arguments?.getString("contactId")
                MessagesScreen(platform = platform, contactId = contactId)
            }
            composable(Screen.Contacts.route) { ContactsScreen() }
            composable(Screen.Media.route) { MediaVaultScreen() }
            composable(Screen.InstalledApps.route) { InstalledAppsScreen() }

            // Social apps - each shows its platform's filtered conversations
            composable(Screen.WhatsApp.route) { MessagesScreen(platform = "whatsapp") }
            composable(Screen.Instagram.route) { MessagesScreen(platform = "instagram") }
            composable(Screen.Telegram.route) { MessagesScreen(platform = "telegram") }
            composable(Screen.Snapchat.route) { MessagesScreen(platform = "snapchat") }
            composable(Screen.TikTok.route) { MessagesScreen(platform = "tiktok") }
            composable(Screen.Discord.route) { MessagesScreen(platform = "discord") }
            composable(Screen.MoreApps.route) { MessagesScreen() }

            // Browser
            composable(Screen.BrowserHistory.route) { WebHistoryScreen() }
            composable(Screen.SearchHistory.route) { SearchHistoryScreen() }

            // Location
            composable(
                route = Screen.Location.route + "?lat={lat}&lng={lng}",
                arguments = listOf(
                    androidx.navigation.navArgument("lat") {
                        type = androidx.navigation.NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                    androidx.navigation.navArgument("lng") {
                        type = androidx.navigation.NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val latStr = backStackEntry.arguments?.getString("lat")
                val lngStr = backStackEntry.arguments?.getString("lng")
                val lat = latStr?.toDoubleOrNull()
                val lng = lngStr?.toDoubleOrNull()
                LocationScreen(lat = lat, lng = lng)
            }
            composable(Screen.LocationHistory.route) { LocationHistoryScreen() }
            composable(Screen.Geofences.route) { GeofenceScreen() }

            // Screen Time
            composable(Screen.AppUsage.route) { ActivityScreen() }
            composable(Screen.AppLimits.route) { AppLimitsScreen() }
            
            composable(Screen.ScheduledMonitoring.route) {
                ScheduledMonitoringScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Schedules.route) { SchedulesScreen() }

            // Remote Control
            composable(Screen.Controls.route) { 
                ControlsScreen(
                    onNavigateToLive = { cmdId -> navController.navigate(Screen.LiveActivity.createRoute(cmdId)) }
                ) 
            }
            composable(Screen.LiveActivity.route) { backStackEntry ->
                val commandId = backStackEntry.arguments?.getString("commandId") ?: ""
                com.safenest.parent.presentation.live.LiveActivityScreen(
                    commandId = commandId,
                    onBack = { navController.popBackStack() }
                )
            }

            // Alerts
            composable(Screen.Alerts.route) {
                AlertsScreen(
                    onNavigateToMessages = { platform, contactId ->
                        navController.navigate(Screen.Sms.route + "?platform=$platform&contactId=$contactId")
                    },
                    onNavigateToLocation = { lat, lng ->
                        navController.navigate(Screen.Location.route + "?lat=$lat&lng=$lng")
                    },
                    onNavigateToAppLimits = {
                        navController.navigate(Screen.AppLimits.route)
                    },
                    onNavigateToInstalledApps = {
                        navController.navigate(Screen.InstalledApps.route)
                    }
                )
            }
            composable(Screen.Keywords.route) { KeywordsScreen() }

            // Reports
            composable(Screen.Reports.route) { ReportsScreen() }
            composable(Screen.ActivityLog.route) { MasterLogScreen() }

            // Device
            composable(Screen.DeviceInfo.route) { DeviceInfoScreen() }

            // Family & Settings
            composable(Screen.Chat.route) { FamilyChatScreen() }
            composable(Screen.SOS.route) { SosCenterScreen() }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onLogout = {
                        rootNavController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }

    val isFullScreenRoute = currentRoute == Screen.Controls.route || currentRoute.startsWith(Screen.LiveActivity.route.substringBefore("?"))

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
        if (isLandscape) {
            // macOS Landscape Desktop Layout
            Row(
                modifier = Modifier.fillMaxSize()
            ) {
                // Fixed Left Sidebar
                if (!isFullScreenRoute) {
                    SafeNestSidebar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Dashboard.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        childName = childProfile.name,
                        isOnline = liveStatus.online,
                        unreadAlerts = unreadAlerts,
                        onClose = {}
                    )
                }

                // Right-side main content pane with TopBar
                Scaffold(
                    topBar = {
                        if (!isFullScreenRoute) {
                            SafeNestTopBar(
                                currentRoute = currentRoute,
                                childName = childProfile.name,
                                isOnline = liveStatus.online,
                                unreadAlerts = unreadAlerts,
                                showMenuButton = false, // HIDE menu button because sidebar is fixed
                                onMenuClick = {},
                                onAlertsClick = { navController.navigate(Screen.Alerts.route) }
                            )
                        }
                    },
                    containerColor = Color.Transparent,
                    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
                ) { padding ->
                    navHostContent(if (isFullScreenRoute) PaddingValues(0.dp) else padding)
                }
            }
        } else {
            // Default Modal Navigation Drawer in Portrait
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    SafeNestSidebar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            scope.launch { drawerState.close() }
                            navController.navigate(route) {
                                popUpTo(Screen.Dashboard.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        childName = childProfile.name,
                        isOnline = liveStatus.online,
                        unreadAlerts = unreadAlerts,
                        onClose = { scope.launch { drawerState.close() } }
                    )
                }
            ) {
                Scaffold(
                    topBar = {
                        if (!isFullScreenRoute) {
                            SafeNestTopBar(
                                currentRoute = currentRoute,
                                childName = childProfile.name,
                                isOnline = liveStatus.online,
                                unreadAlerts = unreadAlerts,
                                showMenuButton = true,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onAlertsClick = { navController.navigate(Screen.Alerts.route) }
                            )
                        }
                    },
                    containerColor = Color.Transparent,
                    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
                ) { padding ->
                    navHostContent(if (isFullScreenRoute) PaddingValues(0.dp) else padding)
                }
            }
            
            // Floating Nav Bar Overlay
            androidx.compose.animation.AnimatedVisibility(
                visible = !isFullScreenRoute && drawerState.targetValue == androidx.compose.material3.DrawerValue.Closed,
                enter = androidx.compose.animation.slideInVertically(initialOffsetY = { it }) + androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { it }) + androidx.compose.animation.fadeOut(),
                modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
            ) {
                com.safenest.parent.ui.components.FloatingNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Dashboard.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}

// ── IMPLEMENTED SCREENS ──

@Composable
fun CallsScreen() {
    com.safenest.parent.presentation.stubs.ImplementedCallsScreen()
}

@Composable
fun InstalledAppsScreen() {
    com.safenest.parent.presentation.stubs.ImplementedInstalledAppsScreen()
}

@Composable
fun LocationHistoryScreen() {
    com.safenest.parent.presentation.locationhistory.LocationHistoryScreen()
}

@Composable
fun GeofenceScreen() {
    com.safenest.parent.presentation.stubs.ImplementedGeofenceScreen()
}

@Composable
fun AppLimitsScreen() {
    com.safenest.parent.presentation.limits.AppLimitsScreen()
}

@Composable
fun SchedulesScreen() {
    com.safenest.parent.presentation.stubs.ImplementedSchedulesScreen()
}

@Composable
fun DeviceInfoScreen() {
    com.safenest.parent.presentation.device.DeviceHealthScreen()
}

@Composable
fun SosCenterScreen() {
    com.safenest.parent.presentation.stubs.ImplementedSosCenterScreen()
}

@Composable
fun ComingSoonScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        EmptyState(
            icon = Icons.Default.Construction,
            title = title,
            subtitle = "This section is coming soon. The features are being finalized for parental monitoring."
        )
    }
}
