package com.alexaded.easylang.ui.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.alexaded.easylang.R

@Composable
fun LottieSplash(onFinish: () -> Unit) {
    val comp by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.splashlottie))
    val progress by animateLottieCompositionAsState(comp, iterations = 1)
    LaunchedEffect(progress) { if (progress >= 1f) onFinish() }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        LottieAnimation(
            composition = comp,
            progress = { progress },
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
