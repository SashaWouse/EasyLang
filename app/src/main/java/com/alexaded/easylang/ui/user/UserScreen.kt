package com.alexaded.easylang.ui.user

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alexaded.easylang.R as AppR
import com.alexaded.easylang.core.prefs.UserPrefs
import kotlinx.coroutines.launch

data class Lang(
    val code: String,
    val name: String,
    @DrawableRes val flagRes: Int
)

private val Supported = listOf(
    Lang("en", "English",    AppR.drawable.uk),
    Lang("fr", "Français",   AppR.drawable.france),
    Lang("es", "Español",    AppR.drawable.spain),
    Lang("de", "Deutsch",    AppR.drawable.germany),
    Lang("it", "Italiano",   AppR.drawable.italy),
    Lang("uk", "Українська", AppR.drawable.ukraine),
    Lang("ru", "Русский",    AppR.drawable.russia),
    Lang("zh", "中文",       AppR.drawable.china),
    Lang("ja", "日本語",     AppR.drawable.japan)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPage(
    onGoScan: () -> Unit = {},
    onGoSettings: () -> Unit = {},
    onGoVocab: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()

    // default to English
    val defaultLang = Supported.first()
    val pref by UserPrefs.language.collectAsState(initial = defaultLang.code to defaultLang.name)
    val prefCode = pref.first

    var selected by remember(prefCode) {
        mutableStateOf(Supported.firstOrNull { it.code == prefCode } ?: defaultLang)
    }

    val bg = colorResource(AppR.color.myPrimaryLightColor)
    val primary = colorResource(AppR.color.myPrimarySecondColor)

    Scaffold(
        containerColor = bg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Home",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = primary
                    )
                },
                actions = { TextButton(onClick = onGoSettings) { Text("Settings") } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bg,
                    titleContentColor = primary
                )
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                "Select target language:",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )

            Spacer(Modifier.height(18.dp))

            // --- Flags grid ---------------------------------------------------
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement   = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                items(Supported) { lang ->
                    val isSelected = lang.code == selected.code

                    // a rounded square tile the image completely fills
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) primary
                                else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selected = lang
                                scope.launch { UserPrefs.setLanguage(lang.code, lang.name) }
                            }
                    ) {
                        // fill the tile — no padding, crop to edges
                        Image(
                            painter = painterResource(id = lang.flagRes),
                            contentDescription = null,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop
                        )
                        // subtle dim when not selected
                        if (!isSelected) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .background(Color.Black.copy(alpha = 0.12f))
                            )
                        }
                    }
                }
            }

            // --- three identical dots, anchored under the bottom-right tile ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp, end = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                repeat(3) { i ->
                    Box(
                        Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(primary)
                    )
                    if (i < 2) Spacer(Modifier.width(10.dp))
                }
            }
        }
    }
}
