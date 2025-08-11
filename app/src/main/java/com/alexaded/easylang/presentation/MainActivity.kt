package com.alexaded.easylang.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.alexaded.easylang.core.di.App
import com.alexaded.easylang.data.repo.ScanRepository
import com.alexaded.easylang.data.repo.VocabRepository
import com.alexaded.easylang.ui.review.ReviewScreen
import com.alexaded.easylang.ui.review.ReviewViewModel
import com.alexaded.easylang.ui.scan.ScanScreen
import com.alexaded.easylang.ui.scan.ScanViewModel
import com.alexaded.easylang.ui.user.SettingsScreen
import com.alexaded.easylang.ui.user.UserPage
import com.alexaded.easylang.ui.vocab.VocabListScreen
import com.alexaded.easylang.ui.vocab.VocabListViewModel
import com.alexaded.easylang.ui.splash.LottieSplash  // <- your composable

class MainActivity : ComponentActivity() {

    @Volatile private var isBooting = true

    private val askPerms =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { /* no-op */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        splash.setKeepOnScreenCondition { isBooting }

        super.onCreate(savedInstanceState)
        requestRuntimePerms()

        setContent {
            // allow system splash to go away on first composition
            LaunchedEffect(Unit) { isBooting = false }

            val app = LocalContext.current.applicationContext as App
            val vocabRepo = remember { VocabRepository(app.db.vocab()) }
            val scanVm   = remember { ScanViewModel(ScanRepository(app.gemini, app), vocabRepo) }
            val vocabVm  = remember { VocabListViewModel(vocabRepo) }
            val reviewVm = remember { ReviewViewModel(vocabRepo) }

            MaterialTheme {
                Surface {
                    AppNav(scanVm = scanVm, vocabVm = vocabVm, reviewVm = reviewVm)
                }
            }
        }
    }

    private fun requestRuntimePerms() {
        val perms = buildList {
            add(Manifest.permission.CAMERA)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_MEDIA_IMAGES)
                add(Manifest.permission.READ_MEDIA_VIDEO)
            } else add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        if (perms.any { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }) {
            askPerms.launch(perms.toTypedArray())
        }
    }
}

@Composable
fun AppNav(
    scanVm: ScanViewModel,
    vocabVm: VocabListViewModel,
    reviewVm: ReviewViewModel
) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "splash") {
        composable("splash") {
            LottieSplash {
                nav.navigate("user") { popUpTo("splash") { inclusive = true } }
            }
        }
        composable("user") {
            UserPage(
                onGoScan = { nav.navigate("scan") },
                onGoSettings = { nav.navigate("settings") },
                onGoVocab = { nav.navigate("vocab") }
            )
        }
        composable("scan")     { ScanScreen(viewModel = scanVm) }
        composable("vocab")    { VocabListScreen(vm = vocabVm) }
        composable("review")   { ReviewScreen(vm = reviewVm) }
        composable("settings") { SettingsScreen() }
    }
}
