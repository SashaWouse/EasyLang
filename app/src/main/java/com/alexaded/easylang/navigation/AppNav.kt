package com.alexaded.easylang.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.unit.dp

@Composable
fun AppNav(
    scanVm: ScanViewModel,
    vocabVm: VocabListViewModel,
    reviewVm: ReviewViewModel,
    modifier: Modifier = Modifier
) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    // Hide on these screens
    val hideBarRoutes = setOf("splash", "onboard", "scan")
    val showBar = current !in hideBarRoutes

    Scaffold(
        bottomBar = {
            if (showBar) {
                Box(
                    Modifier
                        .navigationBarsPadding()
                        .height(72.dp)      // room for the ball to rise above the bar
                ) {
                    AnimatedBottomBar(
                        nav = nav,
                        currentRoute = current
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = "splash",
            modifier = modifier.padding(innerPadding)
        ) {
            composable("splash") {
                LottieSplash {
                    nav.navigate("onboard") { popUpTo("splash") { inclusive = true } }
                }
            }
            composable("onboard") {
                OnboardingScreen(
                    onGetStarted = {
                        nav.navigate("user") { popUpTo("onboard") { inclusive = true } }
                    }
                )
            }
            composable("user") {
                UserPage(
                    onGoScan = { nav.navigate("scan") },
                    onGoSettings = { nav.navigate("settings") },
                    onGoVocab = { nav.navigate("vocab") }
                )
            }
            composable("vocab")   { VocabListScreen(vm = vocabVm) }
            composable("settings"){ SettingsScreen() }
            composable("review")  { ReviewScreen(vm = reviewVm) }
            composable("scan")    { ScanScreen(viewModel = scanVm) } // hidden bar here
        }
    }
}
