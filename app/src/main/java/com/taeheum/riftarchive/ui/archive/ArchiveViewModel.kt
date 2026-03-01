package com.taeheum.riftarchive.ui.archive

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taeheum.riftarchive.domain.repository.RiftRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ArchiveViewModel(
    private val repository: RiftRepository,
    private val playerPuuid: String,
) : ViewModel() {
    private val filter = MutableStateFlow(MatchFilter())
    private val refreshing = MutableStateFlow(false)
    private val refreshError = MutableStateFlow<String?>(null)

    val state = combine(
        repository.observeMatches(playerPuuid),
        filter,
        refreshing,
        refreshError,
    ) { matches, selectedFilter, isRefreshing, error ->
        ArchiveUiState(
            matches = matches.applyFilter(selectedFilter),
            filter = selectedFilter,
            isLoading = false,
            isRefreshing = isRefreshing,
            errorMessage = error,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ArchiveUiState(),
    )

    fun setFilter(value: MatchFilter) {
        filter.value = value
    }

    fun refresh() {
        if (refreshing.value || playerPuuid.isBlank()) return
        viewModelScope.launch {
            refreshing.value = true
            refreshError.value = null
            repository.refresh(playerPuuid)
                .onFailure { refreshError.value = it.message ?: "동기화에 실패했습니다." }
            refreshing.value = false
        }
    }
}
