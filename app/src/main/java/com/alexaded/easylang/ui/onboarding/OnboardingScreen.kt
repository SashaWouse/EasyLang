package com.alexaded.easylang.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.alexaded.easylang.R

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    val primaryOrange = colorResource(id = R.color.myPrimaryColor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1) Push the image down
        Spacer(Modifier.weight(0.22f))

        // 2) Artwork — show full image, not cropped
        Image(
            painter = painterResource(R.drawable.welcome),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(328.dp),
            contentScale = ContentScale.Fit,
            alignment = Alignment.Center
        )

        // 3) Bigger gap between image and text
        Spacer(Modifier.height(74.dp))

        Text(
            text = "All your new words: discover, translate, and learn effortlessly!",
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),   // add horizontal space
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold    // or FontWeight.Bold
        )

        Spacer(Modifier.height(70.dp))

        // 4) Button higher (not hugging the bottom)
        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = primaryOrange)
        ) {
            Text(
                text = "Let’s Start",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )
            )
        }

        // This spacer below the button pushes it upward
        Spacer(Modifier.weight(0.56f))
    }
}

