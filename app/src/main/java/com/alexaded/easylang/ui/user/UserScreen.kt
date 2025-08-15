
package com.alexaded.easylang.ui.user

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import com.alexaded.easylang.core.prefs.UserPrefs
import kotlinx.coroutines.launch
import com.alexaded.easylang.R as AppR

import java.util.Locale

data class Lang(
    val code: String,
    val name: String,
    @DrawableRes val flagRes: Int? = null,  // use drawable if available
    val flagEmoji: String? = null          // fallback
)
private val Supported = listOf(
    Lang("en", "English",    AppR.drawable.uk,       "🇬🇧"),
    Lang("fr", "Français",   AppR.drawable.france,   "🇫🇷"),
    Lang("es", "Español",    AppR.drawable.spain,    "🇪🇸"),
    Lang("de", "Deutsch",    AppR.drawable.germany,  "🇩🇪"),
    Lang("it", "Italiano",   AppR.drawable.italy,    "🇮🇹"),
    Lang("uk", "Українська", AppR.drawable.ukraine,  "🇺🇦"),
    Lang("ru", "Русский",    AppR.drawable.russia,   "🇷🇺"),
    Lang("zh", "中文",       AppR.drawable.china,    "🇨🇳"),
    Lang("ja", "日本語",     AppR.drawable.japan,    "🇯🇵")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPage(
    onGoScan: () -> Unit = {},
    onGoSettings: () -> Unit = {},
    onGoVocab: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current

    // Default to English when nothing is stored yet
    val defaultLang = Supported.first() // English
    val pref by UserPrefs.language.collectAsState(initial = defaultLang.code to defaultLang.name)

    // If a saved pref exists, use it; otherwise English
    var selected by remember(pref) {
        mutableStateOf(Supported.firstOrNull { it.code == pref.first } ?: defaultLang)
    }

    Scaffold(
        containerColor = colorResource((AppR.color.myPrimaryLightColor)),
        topBar = {
            TopAppBar(
                title = { Text("EasyLang") },
                actions = { TextButton(onClick = onGoSettings) { Text("Settings") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Select target language:",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(Supported) { lang ->
                    val isSel = lang.code == selected.code
                    val overlayAlpha by animateFloatAsState(
                        targetValue = if (isSel) 0f else 0.35f, label = "overlayAlpha"
                    )

                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.large)
                            .border(
                                width = if (isSel) 2.dp else 1.dp,
                                color = if (isSel) MaterialTheme.colorScheme.primary else Color.Gray,
                                shape = MaterialTheme.shapes.large
                            )
                            .clickable {
                                selected = lang
                                scope.launch { UserPrefs.setLanguage(lang.code, lang.name) }
                            }
                            .padding(12.dp)
                            .aspectRatio(1f), // square tile like your mock
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Flag (drawable preferred)
                            if (lang.flagRes != null) {
                                androidx.compose.foundation.Image(
                                    painter = painterResource(id = lang.flagRes),
                                    contentDescription = lang.name,
                                    modifier = Modifier.size(48.dp).clip(MaterialTheme.shapes.medium),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text(
                                    text = lang.flagEmoji ?: "🏳️",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }

                            Spacer(Modifier.height(6.dp))
                            Text(
                                lang.name,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp)
                            )
                        }

                        // Transparent overlay ON for NOT selected tiles
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(MaterialTheme.shapes.large)
                                .background(Color.Black.copy(alpha = overlayAlpha))
                        )
                    }
                }
            }

            Button(
                onClick = onGoVocab,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text("\uD83D\uDCDA View saved vocabulary") }

            Button(
                onClick = onGoScan,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text("📷 Open Camera & Scan") }
        }
    }
}
