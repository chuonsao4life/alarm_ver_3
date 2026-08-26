package com.example.ui

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ClockApplication
import com.example.navigation.Screen
import com.example.ui.alarm.AlarmScreen
import com.example.ui.alarm.AlarmViewModel
import com.example.ui.components.ClockBottomNavBar
import com.example.ui.components.NavTab
import com.example.ui.settings.SettingsScreen
import com.example.ui.settings.SettingsViewModel
import com.example.ui.stopwatch.StopwatchScreen
import com.example.ui.stopwatch.StopwatchViewModel
import com.example.ui.theme.ClockAppTheme
import com.example.ui.theme.NeumorphicBackground
import com.example.ui.timer.TimerPresetsScreen
import com.example.ui.timer.TimerScreen
import com.example.ui.timer.TimerViewModel
import com.example.ui.worldclock.WorldClockScreen
import com.example.ui.worldclock.WorldClockViewModel

@Composable
fun ClockApp(
    initialTab: String? = null,
    alarmId: Long = -1L,
    challengeReps: Int = 10
) {
    val context = LocalContext.current
    val app = context.applicationContext as ClockApplication

    // ViewModels with factory
    val worldClockViewModel: WorldClockViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return WorldClockViewModel(app.cityRepository, app.settingsDataStore) as T
            }
        }
    )

    val alarmViewModel: AlarmViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AlarmViewModel(app.alarmRepository, app.alarmScheduler, app.settingsDataStore) as T
            }
        }
    )

    val timerViewModel: TimerViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TimerViewModel(context, app.settingsDataStore) as T
            }
        }
    )

    val stopwatchViewModel: StopwatchViewModel = viewModel()

    val settingsViewModel: SettingsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(app.settingsDataStore) as T
            }
        }
    )

    val videoAnalysisViewModel: com.example.ui.challenge.VideoAnalysisViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return com.example.ui.challenge.VideoAnalysisViewModel(app) as T
            }
        }
    )

    // Permission request on Android 13+
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { _ -> }

        LaunchedEffect(Unit) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val settingsUiState by settingsViewModel.uiState.collectAsState()
    val isSystemDark = isSystemInDarkTheme()
    val isDarkTheme = when (settingsUiState.theme) {
        "Dark" -> true
        "Light" -> false
        else -> isSystemDark
    }

    ClockAppTheme(darkTheme = isDarkTheme) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        // Determine active tab
        val selectedTab = when (currentRoute) {
            Screen.WorldClock.route -> NavTab.WORLD_CLOCK
            Screen.Alarm.route -> NavTab.ALARM
            Screen.Timer.route -> NavTab.TIMER
            Screen.Stopwatch.route -> NavTab.STOPWATCH
            else -> NavTab.WORLD_CLOCK
        }

        val showBottomNav = currentRoute in listOf(
            Screen.WorldClock.route,
            Screen.Alarm.route,
            Screen.Timer.route,
            Screen.Stopwatch.route
        )

        // Handle initial tab if launched with intent
        LaunchedEffect(initialTab) {
            when (initialTab) {
                "alarm" -> navController.navigate(Screen.Alarm.route)
                "timer" -> navController.navigate(Screen.Timer.route)
                "video_analysis" -> navController.navigate(Screen.VideoAnalysis.route)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NeumorphicBackground)
        ) {
            NavHost(
                navController = navController,
                startDestination = Screen.WorldClock.route,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() },
                popEnterTransition = { fadeIn() },
                popExitTransition = { fadeOut() },
                modifier = Modifier.fillMaxSize()
            ) {
                composable(Screen.WorldClock.route) {
                    WorldClockScreen(
                        viewModel = worldClockViewModel,
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                    )
                }

                composable(Screen.Alarm.route) {
                    AlarmScreen(
                        viewModel = alarmViewModel,
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                        onNavigateToTestChallenge = { navController.navigate(Screen.VideoAnalysis.route) }
                    )
                }

                composable(Screen.Timer.route) {
                    TimerScreen(
                        viewModel = timerViewModel,
                        onNavigateToPresets = { navController.navigate(Screen.TimerPresets.route) },
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                    )
                }

                composable(Screen.Stopwatch.route) {
                    StopwatchScreen(
                        viewModel = stopwatchViewModel,
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                    )
                }

                composable(Screen.TimerPresets.route) {
                    TimerPresetsScreen(
                        viewModel = timerViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                    )
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(
                        viewModel = settingsViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.VideoAnalysis.route) {
                    com.example.ui.challenge.VideoAnalysisScreen(
                        alarmId = alarmId,
                        targetReps = challengeReps,
                        viewModel = videoAnalysisViewModel,
                        onSuccess = {
                            // Turn off alarm in repo if needed, but receiver already handled state 
                            // Usually, you just go back to alarm screen
                            navController.navigate(Screen.Alarm.route) {
                                popUpTo(0) // clear stack
                            }
                        },
                        onBack = {
                            navController.navigate(Screen.Alarm.route) {
                                popUpTo(0)
                            }
                        }
                    )
                }
            }

            if (showBottomNav) {
                ClockBottomNavBar(
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        val targetRoute = when (tab) {
                            NavTab.WORLD_CLOCK -> Screen.WorldClock.route
                            NavTab.ALARM -> Screen.Alarm.route
                            NavTab.TIMER -> Screen.Timer.route
                            NavTab.STOPWATCH -> Screen.Stopwatch.route
                        }

                        if (currentRoute != targetRoute) {
                            navController.navigate(targetRoute) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
