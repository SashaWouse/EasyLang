// TextSpeaker.kt
package com.alexaded.easylang.ui.components

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
fun rememberTextSpeaker(): (text: String, locale: Locale) -> Unit {
    val context = LocalContext.current
    val ready = remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context) { status ->
            ready.value = (status == TextToSpeech.SUCCESS)
        }
    }
    DisposableEffect(Unit) {
        onDispose { try { tts.stop(); tts.shutdown() } catch (_: Exception) {} }
    }
    return { text, locale ->
        if (!ready.value) {
            Toast.makeText(context, "Voice not ready yet", Toast.LENGTH_SHORT).show()
        } else {
            val res = tts.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(
                    context,
                    "Voice for ${locale.displayLanguage} not installed",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                tts.setPitch(1.0f)
                tts.setSpeechRate(1.0f)
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "result_tts")
            }
        }
    }
}

fun localeForCode(code: String): Locale = when (code.lowercase()) {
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
    else -> runCatching { Locale(code) }.getOrElse { Locale.getDefault() }
}

