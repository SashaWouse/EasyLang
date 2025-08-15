package com.alexaded.easylang.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.alexaded.easylang.ui.splash.LottieSplash
import com.alexaded.easylang.ui.onboarding.OnboardingScreen
import com.alexaded.easylang.ui.user.UserPage
import com.alexaded.easylang.ui.scan.ScanScreen
import com.alexaded.easylang.ui.vocab.VocabListScreen
import com.alexaded.easylang.ui.user.SettingsScreen
import com.alexaded.easylang.ui.review.ReviewScreen
import com.alexaded.easylang.ui.scan.ScanViewModel
import com.alexaded.easylang.ui.vocab.VocabListViewModel
import com.alexaded.easylang.ui.review.ReviewViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Settings

@Composable
fun AppNav(
    scanVm: ScanViewModel,
    vocabVm: VocabListViewModel,
    reviewVm: ReviewViewModel,
    modifier: Modifier = Modifier
) {
    val root = rememberNavController()

    // Root graph: NO bottom bar here
    NavHost(root, startDestination = "splash", modifier = modifier) {
        composable("splash") {
            LottieSplash {
                root.navigate("onboard") {
                    popUpTo("splash") { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        composable("onboard") {
            OnboardingScreen(
                onGetStarted = {
                    root.navigate("main") {
                        popUpTo("onboard") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        // Enter main area that owns the bottom bar + its own NavHost
        composable("main") {
            MainNavWithBottomBar(scanVm, vocabVm, reviewVm)
        }
    }
}

@Composable
private fun MainNavWithBottomBar(
    scanVm: ScanViewModel,
    vocabVm: VocabListViewModel,
    reviewVm: ReviewViewModel
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    val showBar = current != "scan" // hide on scan

    Scaffold(
        bottomBar = { if (showBar) BottomBar(nav, current) }
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = "user",
            modifier = Modifier.padding(inner)
        ) {
            composable("user") {
                UserPage(
                    onGoScan = { nav.navigate("scan") },
                    onGoSettings = { nav.navigate("settings") },
                    onGoVocab = { nav.navigate("vocab") }
                )
            }
            composable("vocab")    { VocabListScreen(vm = vocabVm) }
            composable("settings") { SettingsScreen() }
            composable("review")   { ReviewScreen(vm = reviewVm) }
            composable("scan")     { ScanScreen(viewModel = scanVm) }
        }
    }
}

@Composable
private fun BottomBar(nav: NavHostController, currentRoute: String?) {
    data class Item(val route: String, val label: String, val icon: ImageVector)
    val items = listOf(
        Item("vocab",   "Saved",    Icons.Outlined.Bookmarks),
        Item("scan",    "Scan",     Icons.Outlined.CameraAlt),
        Item("settings","Settings", Icons.Outlined.Settings)
    )
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = {
                    nav.navigate(item.route) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                    }
                },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) }
            )
        }
    }
}
