package com.alexaded.easylang.ui.vocab

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alexaded.easylang.R
import com.alexaded.easylang.domain.model.VocabItem
import com.alexaded.easylang.ui.components.rememberTextSpeaker
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState

import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabListScreen(
    vm: VocabListViewModel
) {
    val items by vm.items.collectAsState()

    val bg      = colorResource(R.color.myPrimaryLightColor)
    val primary = colorResource(R.color.myPrimaryColor)

    Scaffold(
        containerColor = bg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Vocabulary",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = primary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bg,
                    titleContentColor = primary
                )
            )
        }
    ) { p ->
        if (items.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(p),
                contentAlignment = Alignment.Center
            ) {
                Text("No saved words yet", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(p)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { v ->
                            if (v == SwipeToDismissBoxValue.EndToStart) {
                                vm.delete(item)          // <-- make sure your VM has this
                                true
                            } else false
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,   // only swipe left
                        backgroundContent = {
                            // shown while swiping
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(horizontal = 16.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                FilledTonalButton(
                                    onClick = { vm.delete(item) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                ) { Text("Delete") }
                            }
                        },
                        content = {
                            VocabCard(item)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun VocabCard(item: VocabItem) {
    val speak = rememberTextSpeaker()
    val primary = colorResource(R.color.myPrimaryColor)

    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text block
            Column(Modifier.weight(1f)) {
                // Word (Translation)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = item.translated,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "(${item.detectedLabel})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }

                // IPA + play
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!item.ipa.isNullOrBlank()) {
                        Text(
                            text = "IPA: ${item.ipa}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(
                        onClick = {
                            speak(item.translated, localeForCode(item.languageCode))
                        },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = "Play pronunciation")
                    }
//                    AssistChip(
//                        onClick = {},
//                        label = { Text("Next: ${item.intervalDays}d") },
//                        colors = AssistChipDefaults.assistChipColors(
//                            containerColor = primary.copy(alpha = 0.12f),
//                            labelColor = primary
//                        )
//                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Flag chip
            flagForCode(item.languageCode)?.let { flagRes ->
                Surface(
                    shape = CircleShape,
                    tonalElevation = 0.dp,
                    shadowElevation = 4.dp
                ) {
                    Image(
                        painter = painterResource(flagRes),
                        contentDescription = "Flag",
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }
    }
}

/** Language code -> flag drawable in res/drawable */
@DrawableRes
private fun flagForCode(code: String): Int? = when (code.lowercase(Locale.ROOT)) {
    "en" -> R.drawable.uk
    "fr" -> R.drawable.france
    "es" -> R.drawable.spain
    "de" -> R.drawable.germany
    "it" -> R.drawable.italy
    "uk" -> R.drawable.ukraine
    "ru" -> R.drawable.russia
    "zh" -> R.drawable.china
    "ja" -> R.drawable.japan
    else -> null
}

/** Simple mapping for TTS. */
private fun localeForCode(code: String) = when (code.lowercase(Locale.ROOT)) {
    "en" -> Locale.ENGLISH
    "fr" -> Locale.FRENCH
    "es" -> Locale("es")
    "de" -> Locale.GERMAN
    "it" -> Locale.ITALIAN
    "uk" -> Locale("uk")
    "ru" -> Locale("ru")
    "zh", "zh-cn" -> Locale.SIMPLIFIED_CHINESE
    "zh-tw", "zh-hk" -> Locale.TRADITIONAL_CHINESE
    "ja" -> Locale.JAPANESE
    else -> Locale.getDefault()
}
