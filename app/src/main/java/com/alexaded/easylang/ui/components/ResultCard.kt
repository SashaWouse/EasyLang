package com.alexaded.easylang.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alexaded.easylang.domain.model.VisionResult

@Composable
fun ResultCard(
    result: VisionResult,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    targetLangLabel: String? = null,   // e.g., "Français" or "FR"
    isSaving: Boolean = false
) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(result.labelTarget, style = MaterialTheme.typography.headlineSmall)
                targetLangLabel?.let { Text(it, style = MaterialTheme.typography.labelMedium) }
            }
            Text("(${result.labelEn})", style = MaterialTheme.typography.bodyMedium)
            result.ipa?.let { Text("IPA: $it", style = MaterialTheme.typography.bodySmall) }
            result.exampleTarget?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            if (result.confidence > 0f) {
                Spacer(Modifier.height(6.dp))
                Text("Confidence: ${"%.0f".format(result.confidence * 100)}%", style = MaterialTheme.typography.labelSmall)
            }

            Spacer(Modifier.height(12.dp))
            Row {
                OutlinedButton(onClick = onDismiss, enabled = !isSaving) { Text("Close") }
                Spacer(Modifier.width(12.dp))
                Button(onClick = onSave, enabled = !isSaving) {
                    if (isSaving) CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isSaving) "Saving..." else "Save")
                }
            }
        }
    }
}
