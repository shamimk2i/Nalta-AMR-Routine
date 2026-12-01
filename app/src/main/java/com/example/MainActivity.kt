package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.notifications.RoutineNotificationHelper
import com.example.ui.MainUiState
import com.example.ui.MainViewModel
import com.example.ui.components.isThemeDark
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.RoutineEditorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeeklyScreen
import com.example.ui.theme.NaltaRoutineTheme

object Routes {
    const val TODAY = "today"
    const val WEEKLY = "weekly"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val ROUTINE_EDITOR = "routine_editor"
}

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = Routes.TODAY,
        label = "Today",
        selectedIcon = Icons.Filled.Today,
        unselectedIcon = Icons.Outlined.Today,
        testTag = "nav_today",
    ),
    TopLevelDestination(
        route = Routes.WEEKLY,
        label = "Weekly",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_weekly",
    ),
    TopLevelDestination(
        route = Routes.NOTIFICATIONS,
        label = "Alerts",
        selectedIcon = Icons.Filled.Notifications,
        unselectedIcon = Icons.Outlined.Notifications,
        testTag = "nav_alerts",
    ),
    TopLevelDestination(
        route = Routes.SETTINGS,
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings",
    ),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            NaltaRoutineTheme(themeMode = uiState.preferences.themeMode) {
                NaltaRoutineRoot(
                    uiState = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }
}

@Composable
private fun NaltaRoutineRoot(
    uiState: MainUiState,
    viewModel: MainViewModel,
) {
    val context = LocalContext.current
    val isDark = isThemeDark(uiState.preferences.themeMode)

    var hasNotificationPermission by remember {
        mutableStateOf(RoutineNotificationHelper.hasNotificationPermission(context))
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotificationPermission = granted || RoutineNotificationHelper.hasNotificationPermission(context)
        viewModel.onNotificationPermissionResult(granted)
    }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermission = RoutineNotificationHelper.hasNotificationPermission(context)
            viewModel.onNotificationPermissionResult(hasNotificationPermission)
        }
    }

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (!uiState.preferences.onboardingCompleted) {
        OnboardingScreen(
            isDark = isDark,
            onComplete = { group, seasonPref ->
                viewModel.completeOnboarding(group, seasonPref)
            },
        )
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isInRoutineEditor = currentDestination?.route == Routes.ROUTINE_EDITOR

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBannerMessage()
        }
    }

    val shouldShowPermissionCard = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !hasNotificationPermission &&
        !uiState.preferences.notificationPermissionAsked &&
        !uiState.preferences.notificationPermissionDenied

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail && !isInRoutineEditor) {
                    NavigationBar {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useNavRail && !isInRoutineEditor) {
                    NavigationRail {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(dest.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label,
                                    )
                                },
                                label = { Text(dest.label) },
                                modifier = Modifier.testTag(dest.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.TODAY,
                    modifier = Modifier.weight(1f),
                ) {
                    composable(Routes.TODAY) {
                        TodayScreen(
                            uiState = uiState,
                            isDark = isDark,
                            hasNotificationPermission = hasNotificationPermission,
                            shouldShowPermissionCard = shouldShowPermissionCard,
                            onRequestNotificationPermission = requestNotificationPermission,
                            onDismissPermissionCard = { viewModel.onNotificationPermissionResult(false) },
                            onCycleSeason = { viewModel.setSeasonPreference(it) },
                            onOpenSettings = {
                                navController.navigate(Routes.SETTINGS) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }

                    composable(Routes.WEEKLY) {
                        WeeklyScreen(
                            uiState = uiState,
                            isDark = isDark,
                        )
                    }

                    composable(Routes.NOTIFICATIONS) {
                        NotificationsScreen(
                            uiState = uiState,
                            isDark = isDark,
                            hasNotificationPermission = hasNotificationPermission,
                            onRequestPermission = requestNotificationPermission,
                            onUpdatePrefs = { upcoming, starting, daily, nextDay, minutes ->
                                viewModel.updateNotificationPrefs(
                                    upcomingEnabled = upcoming,
                                    startingEnabled = starting,
                                    dailyEnabled = daily,
                                    nextDayEnabled = nextDay,
                                    minutesBefore = minutes,
                                )
                            },
                            onSendTestNotification = { viewModel.sendTestNotification() },
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onSelectGroup = { viewModel.setGroup(it) },
                            onSelectYear = { viewModel.setAcademicYear(it) },
                            onSelectSeason = { viewModel.setSeasonPreference(it) },
                            onUpdateSeasonalDates = { wm, wd, sm, sd ->
                                viewModel.setSeasonalDates(wm, wd, sm, sd)
                            },
                            onToggle24Hour = { viewModel.setUse24HourClock(it) },
                            onSelectTheme = { viewModel.setThemeMode(it) },
                            onOpenNotifications = {
                                navController.navigate(Routes.NOTIFICATIONS) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onOpenRoutineEditor = {
                                navController.navigate(Routes.ROUTINE_EDITOR)
                            },
                            onResetPreferences = { viewModel.resetAllPreferences() },
                            onResetOfficialRoutine = { viewModel.resetRoutineToOfficial() },
                        )
                    }

                    composable(Routes.ROUTINE_EDITOR) {
                        RoutineEditorScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSaveEntry = { viewModel.saveRoutineEntry(it) },
                            onDeleteEntry = { viewModel.deleteRoutineEntry(it) },
                            onExportJson = { viewModel.exportRoutineJson() },
                            onImportJson = { viewModel.importRoutineJson(it) },
                        )
                    }
                }
            }
        }
    }
}
