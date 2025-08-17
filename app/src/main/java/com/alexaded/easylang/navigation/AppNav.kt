package com.alexaded.easylang.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.alexaded.easylang.navigation.animatedBottomBar.AnimatedBottomBar
import com.alexaded.easylang.ui.onboarding.OnboardingScreen
import com.alexaded.easylang.ui.review.ReviewScreen
import com.alexaded.easylang.ui.scan.ScanScreen
import com.alexaded.easylang.ui.scan.ScanViewModel
import com.alexaded.easylang.ui.splash.LottieSplash
import com.alexaded.easylang.ui.user.SettingsScreen
import com.alexaded.easylang.ui.user.UserPage
import com.alexaded.easylang.ui.vocab.VocabListScreen
import com.alexaded.easylang.ui.vocab.VocabListViewModel
import com.alexaded.easylang.ui.review.ReviewViewModel
import com.alexaded.easylang.R as AppR

@Composable
fun AppNav(
    scanVm: ScanViewModel,
    vocabVm: VocabListViewModel,
    reviewVm: ReviewViewModel,
    modifier: Modifier = Modifier
) {
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = "onboarding_flow",
        modifier = modifier
    ) {
        // -------- Onboarding flow (no bottom bar) --------
        navigation(startDestination = "splash", route = "onboarding_flow") {
            composable("splash") {
                LottieSplash {
                    nav.navigate("onboard") { popUpTo("splash") { inclusive = true } }
                }
            }
            composable("onboard") {
                OnboardingScreen(
                    onGetStarted = {
                        nav.navigate("main_flow") { popUpTo("onboarding_flow") { inclusive = true } }
                    }
                )
            }
            composable("scan") {
                ScanScreen(
                    viewModel = scanVm,
                    onBack = { nav.popBackStack() },
                    onGoSaved = { nav.navigate("vocab") }
                )
            }

        }

        // -------- Main flow (has bottom bar) --------
        navigation(startDestination = "user", route = "main_flow") {
            composable("user") {
                MainScaffold(nav, current = "user") {
                    UserPage(
                        onGoScan = { nav.navigate("scan") },
                        onGoSettings = { nav.navigate("settings") },
                        onGoVocab = { nav.navigate("vocab") }
                    )
                }
            }
            composable("vocab") {
                MainScaffold(nav, current = "vocab") {
                    VocabListScreen(vm = vocabVm)
                }
            }
            composable("settings") {
                MainScaffold(nav, current = "settings") {
                    SettingsScreen()
                }
            }
            composable("review") {
                MainScaffold(nav, current = "review") {
                    ReviewScreen(vm = reviewVm)
                }
            }
        }

        // -------- Screen outside main (no bottom bar) --------
        composable("scan") {
            ScanScreen(viewModel = scanVm)
        }
    }
}

@Composable
private fun MainScaffold(
    nav: androidx.navigation.NavHostController,
    current: String?,
    content: @Composable () -> Unit
) {
    val bgBar = colorResource(AppR.color.myPrimaryLightColor)

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            Surface(
                color = bgBar,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .height(72.dp)
                ) {
                    AnimatedBottomBar(
                        nav = nav,
                        currentRoute = current
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) { content() }
    }
}
