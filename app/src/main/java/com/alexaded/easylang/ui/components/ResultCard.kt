//package com.alexaded.easylang.ui.components
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.unit.dp
//import com.alexaded.easylang.domain.model.VisionResult
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.PlayArrow
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.platform.LocalContext
//
//@Composable
//fun ResultCard(
//    result: VisionResult,
//    onSave: () -> Unit,
//    onDismiss: () -> Unit,
//    targetLangLabel: String? = null,   // e.g., "Français" or "FR"
//    targetLangCode: String? = null,
//    isSaving: Boolean = false
//) {
//    val ctx = LocalContext.current
//    val speak = rememberTextSpeaker(ctx)
//
//    Card(
//        modifier = Modifier
//            .fillMaxWidth()
//            .padding(16.dp)
//    ) {
//        Column(Modifier.padding(16.dp)) {
//            Row(
//                Modifier.fillMaxWidth(),
//                horizontalArrangement = Arrangement.SpaceBetween
//            ) {
//                Text(result.labelTarget, style = MaterialTheme.typography.headlineSmall)
//                targetLangLabel?.let { Text(it, style = MaterialTheme.typography.labelMedium) }
//            }
//
//            // IPA + play pronunciation button
//            result.ipa?.let { ipa ->
//                Row(verticalAlignment = Alignment.CenterVertically) {
//                    Text("IPA: $ipa", style = MaterialTheme.typography.bodySmall)
//
//                    Spacer(Modifier.width(8.dp))
//
//                    IconButton(onClick = {
//                        targetLangCode?.let { code ->
//                            val locale = localeForCode(code)   // ✅ safe mapping here
//                            speak(result.labelTarget, locale)  // ✅ trigger TTS
//                        }
//                    }) {
//                        Icon(
//                            imageVector = Icons.Default.PlayArrow,
//                            contentDescription = "Play pronunciation"
//                        )
//                    }
//                }
//            }
//
//            result.exampleTarget?.let {
//                Spacer(Modifier.height(4.dp))
//                Text(it, style = MaterialTheme.typography.bodyMedium)
//            }
//
//            if (result.confidence > 0f) {
//                Spacer(Modifier.height(6.dp))
//                Text(
//                    "Confidence: ${"%.0f".format(result.confidence * 100)}%",
//                    style = MaterialTheme.typography.labelSmall
//                )
//            }
//
//            Spacer(Modifier.height(12.dp))
//            Row {
//                OutlinedButton(onClick = onDismiss, enabled = !isSaving) { Text("Close") }
//                Spacer(Modifier.width(12.dp))
//                Button(onClick = onSave, enabled = !isSaving) {
//                    if (isSaving) CircularProgressIndicator(
//                        strokeWidth = 2.dp,
//                        modifier = Modifier.size(16.dp)
//                    )
//                    Spacer(Modifier.width(8.dp))
//                    Text(if (isSaving) "Saving..." else "Save")
//                }
//            }
//        }
//    }
//}

package com.alexaded.easylang.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alexaded.easylang.domain.model.VisionResult
import com.alexaded.easylang.R

@Composable
fun ResultCard(
    result: VisionResult,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    targetLangLabel: String? = null,      // e.g. "Español"
    targetLangCode: String? = null,       // e.g. "es" (for TTS)
    @DrawableRes targetFlagRes: Int? = null, // e.g. R.drawable.spain
    isSaving: Boolean = false
) {
    val speak = rememberTextSpeaker()
    val primaryOrange = colorResource(id = R.color.myPrimaryColor)
    val cardBg       = colorResource(id = R.color.myPrimaryLightColor)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = CardDefaults.shape
    ) {
        Column(Modifier.padding(20.dp)) {

            // Title row: Word (Translation) + flag
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = result.labelTarget,                 // target word
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "(${result.labelEn})",              // translation
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    targetLangLabel?.let {
                        Spacer(Modifier.height(4.dp))
                        Text(it, style = MaterialTheme.typography.labelMedium)
                    }
                }
                targetFlagRes?.let { res ->
                    Image(
                        painter = painterResource(res),
                        contentDescription = "Flag",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // IPA + play
            result.ipa?.let { ipa ->
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("IPA:", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                    Text(ipa, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.width(10.dp))
                    IconButton(
                        onClick = {
                            targetLangCode?.let { code ->
                                speak(result.labelTarget, localeForCode(code))
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play pronunciation"
                        )
                    }
                }
            }

            // Example(s)
            result.exampleTarget?.let {
                Spacer(Modifier.height(22.dp))
                Text("Example:", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.headlineSmall)  // Target lang sentence
            }
            result.exampleEn?.let {
                Spacer(Modifier.height(12.dp))
                Text(it, style = MaterialTheme.typography.titleMedium)
            }

            // Confidence
            if (result.confidence > 0f) {
                Spacer(Modifier.height(22.dp))
                Text(
                    text = "Confidence: ${"%.0f".format(result.confidence * 100)}%",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Actions (right-aligned)
            Spacer(Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = primaryOrange
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(primaryOrange)
                    )
                ) {
                    Text("Close")
                }

                Spacer(Modifier.width(12.dp))

                Button(
                    onClick = onSave,
                    enabled = !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryOrange,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (isSaving) "Saving..." else "Save")
                }
            }
        }
    }
}
