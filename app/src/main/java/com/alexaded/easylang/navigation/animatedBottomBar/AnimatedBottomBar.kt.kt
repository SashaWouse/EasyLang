package com.alexaded.easylang.navigation.animatedBottomBar

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.alexaded.easylang.R as AppR
import com.exyte.animatednavbar.AnimatedNavigationBar
import com.exyte.animatednavbar.animation.balltrajectory.Parabolic
import com.exyte.animatednavbar.animation.indendshape.shapeCornerRadius


@Composable
fun WiggleButton( // <— keep this name stable
    isSelected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,             // outline icon
    backgroundIcon: ImageVector,   // filled icon
    title: String,
    modifier: Modifier = Modifier,
) {
    val primary = colorResource(AppR.color.myPrimaryColor)

    val scale by animateFloatAsState(if (isSelected) 1f else 0.9f, label = "scale")
    val wiggleX by rememberInfiniteTransition(label = "wiggle").animateFloat(
        initialValue = -3f, targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(240, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wiggleX"
    )

    Box(
        modifier = modifier
            .size(56.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Background “filled” glyph (tinted like the ball), subtly wiggling
        Icon(
            imageVector = backgroundIcon,
            contentDescription = null,
            tint = primary.copy(alpha = if (isSelected) 0.28f else 0f),
            modifier = Modifier.graphicsLayer {
                translationX = if (isSelected) wiggleX else 0f
                scaleX = scale * 1.1f; scaleY = scale * 1.1f
            }
        )
        // Foreground outline glyph
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale }
                .alpha(if (isSelected) 1f else 0.7f)
        )
    }
}


@Composable
fun AnimatedBottomBar(
    nav: NavHostController,
    currentRoute: String?,
    modifier: Modifier = Modifier
) {
    data class Tab(
        val route: String,
        val label: String,
        val outline: ImageVector,
        val filled: ImageVector,
    )

    val tabs = remember {
        listOf(
            Tab("user",    "User",    Icons.Outlined.Home, Icons.Filled.Home),
            Tab("scan",     "Scan",     Icons.Outlined.DocumentScanner, Icons.Filled.DocumentScanner),
            Tab("vocab",    "Saved",    Icons.Outlined.Bookmarks, Icons.Filled.Bookmarks),
        )
    }

    val selectedIndex = tabs.indexOfFirst { it.route == currentRoute }.let { if (it == -1) 0 else it }

    val primary = colorResource(AppR.color.myPrimaryColor)
    val secondary = colorResource(AppR.color.myPrimarySecondColor)

    AnimatedNavigationBar(
        selectedIndex = selectedIndex,
        modifier = modifier,
        barColor = secondary,
        ballColor = primary,
        cornerRadius = shapeCornerRadius(25.dp),
        ballAnimation = Parabolic(maxHeight = 96.dp)
    ){
        tabs.forEachIndexed { index, tab ->
            WiggleButton(
                isSelected = selectedIndex == index,
                onClick = {
                    nav.navigate(tab.route) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                    }
                },
                icon = tab.outline,
                backgroundIcon = tab.filled,
                title = tab.label
            )
        }
    }
}
