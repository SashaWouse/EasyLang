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
    targetLangLabel: String? = null,     // keep, but we won't show it if flag provided
    targetLangCode: String? = null,      // e.g., "es"
    @DrawableRes targetFlagRes: Int? = null, // e.g., R.drawable.spain
    isSaving: Boolean = false
) {
    val speak = rememberTextSpeaker()
    val primaryOrange = colorResource(id = R.color.myPrimaryColor)
    val cardBg        = colorResource(id = R.color.myPrimaryLightColor)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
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
                            text = result.labelTarget,                   // target word
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "(${result.labelEn})",                // translation
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    // if you still want the text label, uncomment:
                    // targetLangLabel?.let {
                    //     Spacer(Modifier.height(4.dp))
                    //     Text(it, style = MaterialTheme.typography.labelMedium)
                    // }
                }

                targetFlagRes?.let { res ->
                    Image(
                        painter = painterResource(res),
                        contentDescription = "Language flag",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                    )
                }
            }

            // IPA + play
            result.ipa?.let { ipa ->
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("IPA: $ipa", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.width(10.dp))
                    IconButton(onClick = {
                        val code = targetLangCode ?: return@IconButton
                        speak(result.labelTarget, localeForCode(code))
                    }) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play")
                    }
                }
            }

            // Example(s)
            result.exampleTarget?.let {
                Spacer(Modifier.height(18.dp))
                Text("Example:", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.headlineSmall)
            }
            result.exampleEn?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.titleMedium)
            }

            // Confidence
            if (result.confidence > 0f) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "Confidence: ${"%.0f".format(result.confidence * 100)}%",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Actions (right-aligned)
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    enabled = !isSaving,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryOrange),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(primaryOrange)
                    )
                ) { Text("Close") }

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
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(if (isSaving) "Save…" else "Save")
                }
            }
        }
    }
}
