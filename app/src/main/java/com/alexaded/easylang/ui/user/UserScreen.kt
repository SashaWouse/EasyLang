package com.alexaded.easylang.ui.user

import android.os.Build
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.alexaded.easylang.core.prefs.UserPrefs
import kotlinx.coroutines.launch
import java.util.Locale

data class Lang(val code: String, val name: String, val flag: String)

private val Supported = listOf(
    Lang("en", "English", "🇬🇧"),
    Lang("fr", "Français", "🇫🇷"),
    Lang("es", "Español", "🇪🇸"),
    Lang("de", "Deutsch", "🇩🇪"),
    Lang("it", "Italiano", "🇮🇹"),
    Lang("uk", "Українська", "🇺🇦"),
    Lang("ru", "Русский", "🇷🇺"),
    Lang("zh", "中文", "🇨🇳"),
    Lang("ja", "日本語", "🇯🇵"),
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

    val phoneLang = remember {
        val phoneCode = (if (Build.VERSION.SDK_INT >= 24)
            Locale.getDefault().language
        else
            Locale.getDefault().language
                ).lowercase(Locale.ROOT)
        Supported.firstOrNull { it.code == phoneCode } ?: Supported.first()
    }

    val pref by UserPrefs.language.collectAsState(initial = phoneLang.code to phoneLang.name)
    var selected by remember(pref) {
        mutableStateOf(Supported.firstOrNull { it.code == pref.first } ?: phoneLang)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EasyLang") },
                actions = {
                    TextButton(onClick = onGoSettings) {
                        Text("Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Select target language:", style = MaterialTheme.typography.titleMedium)

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(Supported) { lang ->
                    val isSel = lang.code == selected.code
                    Box(
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.large)
                            .border(
                                width = if (isSel) 2.dp else 1.dp,
                                color = if (isSel) MaterialTheme.colorScheme.primary else Color.Gray,
                                shape = MaterialTheme.shapes.large
                            )
                            .background(
                                if (isSel) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else Color.Transparent,
                                shape = MaterialTheme.shapes.large
                            )
                            .clickable {
                                selected = lang
                                scope.launch { UserPrefs.setLanguage(lang.code, lang.name) }
                            }
                            .padding(vertical = 16.dp)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(lang.flag, style = MaterialTheme.typography.headlineSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(lang.name, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            Button(
                onClick = onGoVocab,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) { Text("\uD83D\uDCDA View saved vocabulary")}

            Button(
                onClick = onGoScan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("📷 Open Camera & Scan")
            }
        }
    }
}
