package com.alexaded.easylang.navigation

sealed class Screen(val route: String) {
    object Splash   : Screen("splash")
    object Onboard  : Screen("onboard")
    object User     : Screen("user")
    object Scan     : Screen("scan")
    object Saved    : Screen("vocab")
    object Review   : Screen("review")
    object Settings : Screen("settings")
}
