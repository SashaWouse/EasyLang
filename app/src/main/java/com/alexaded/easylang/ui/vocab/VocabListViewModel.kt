// ui/vocab/VocabListViewModel.kt
package com.alexaded.easylang.ui.vocab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alexaded.easylang.data.repo.VocabRepository
import com.alexaded.easylang.domain.model.VocabItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class VocabListViewModel(repo: VocabRepository) : ViewModel() {
    val items: StateFlow<List<VocabItem>> =
        repo.all().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}
