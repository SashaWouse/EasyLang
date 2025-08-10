package com.alexaded.easylang.ui.review

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(vm: ReviewViewModel) {
    val state by vm.state.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Review") }) }) { p ->
        Box(Modifier.fillMaxSize().padding(p)) {
            val cur = state.current
            if (cur == null) {
                Text("Nothing due 🎉", modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(cur.translated, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("(${cur.detectedLabel})")

                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { vm.grade(0) }) { Text("Again") }
                        OutlinedButton(onClick = { vm.grade(2) }) { Text("Hard") }
                        Button(onClick = { vm.grade(3) }) { Text("Good") }
                        Button(onClick = { vm.grade(4) }) { Text("Easy") }
                    }
                }
            }
        }
    }
}
