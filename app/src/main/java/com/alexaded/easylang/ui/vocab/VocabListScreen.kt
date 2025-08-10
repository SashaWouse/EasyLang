package com.alexaded.easylang.ui.vocab

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.alexaded.easylang.domain.model.VocabItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabListScreen(vm: VocabListViewModel) {
    val items by vm.items.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Vocabulary") }) }) { p ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(p), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No saved words yet")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(p)) {
                items(items) { item -> VocabRow(item) }
            }
        }
    }
}

@Composable
private fun VocabRow(it: VocabItem) {
    ListItem(
        headlineContent = { Text(it.translated) },
        supportingContent = { Text("${it.detectedLabel} • ${it.languageCode}") },
        trailingContent = { Text("I:${it.intervalDays}d") }
    )
    Divider()
}
