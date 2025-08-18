package com.alexaded.easylang.ui.vocab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alexaded.easylang.data.repo.VocabRepository
import com.alexaded.easylang.domain.model.VocabItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VocabListViewModel(
    private val repo: VocabRepository
) : ViewModel() {

    val items: StateFlow<List<VocabItem>> =
        repo.all().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /** Delete a vocab item */
    fun delete(item: VocabItem) {
        viewModelScope.launch {
            repo.delete(item)
        }
    }
}
