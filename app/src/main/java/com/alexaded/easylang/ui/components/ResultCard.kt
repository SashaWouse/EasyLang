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
    onDismiss: () -> Unit
) {
    Card(Modifier.fillMaxWidth().padding(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(result.labelTarget, style = MaterialTheme.typography.headlineSmall)
            Text("(${result.labelEn})", style = MaterialTheme.typography.bodyMedium)
            result.ipa?.let { Text("IPA: $it") }
            result.exampleTarget?.let { Text(it) }
            Spacer(Modifier.height(12.dp))
            Row {
                OutlinedButton(onClick = onDismiss) { Text("Close") }
                Spacer(Modifier.width(12.dp))
                Button(onClick = onSave) { Text("Save") }
            }
        }
    }
}
