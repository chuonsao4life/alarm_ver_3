package com.example.navigation

sealed class Screen(val route: String) {
    data object WorldClock : Screen("world_clock")
    data object Alarm : Screen("alarm")
    data object Timer : Screen("timer")
    data object Stopwatch : Screen("stopwatch")
    data object TimerPresets : Screen("timer_presets")
    data object Settings : Screen("settings")
    data object VideoAnalysis : Screen("video_analysis")
}
