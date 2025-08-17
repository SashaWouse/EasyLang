package com.alexaded.easylang.ui.components

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

@Composable
fun rememberTextSpeaker(context: android.content.Context = LocalContext.current): (text: String, locale: Locale) -> Unit {
    // Keep one TTS instance per composition
    val tts = remember {
        TextToSpeech(context) { status ->
            // optional: you can toast if init failed
        }
    }

    // Ensure resources are released
    DisposableEffect(Unit) {
        onDispose {
            try { tts.stop(); tts.shutdown() } catch (_: Exception) {}
        }
    }

    // Return a function you can call to speak text
    return { text, locale ->
        val res = tts.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(context, "TTS voice for ${locale.displayLanguage} not available", Toast.LENGTH_SHORT).show()
        } else {
            // You can tune pitch/speech rate if you want:
            // tts.setPitch(1.0f); tts.setSpeechRate(1.0f)
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "scan_tts")
        }
    }
}

// --- helper for mapping language codes to Locale ---
fun localeForCode(code: String): Locale {
    return try {
        // First two letters usually enough ("fr", "de", "ja")
        Locale(code)
    } catch (e: Exception) {
        Locale.getDefault()
    }
}
