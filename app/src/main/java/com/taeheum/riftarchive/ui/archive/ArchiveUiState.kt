package com.taeheum.riftarchive.ui.archive

import com.taeheum.riftarchive.domain.model.MatchSummary
import com.taeheum.riftarchive.domain.model.QueueType
import com.taeheum.riftarchive.domain.model.queueTypeOf

enum class ResultFilter { ALL, WINS, LOSSES }

data class MatchFilter(
    val query: String = "",
    val queue: QueueType? = null,
    val result: ResultFilter = ResultFilter.ALL,
)

data class ArchiveUiState(
    val matches: List<MatchSummary> = emptyList(),
    val filter: MatchFilter = MatchFilter(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
)

fun List<MatchSummary>.applyFilter(selected: MatchFilter): List<MatchSummary> = filter {
    val queryMatches = selected.query.isBlank() ||
        championName.contains(selected.query.trim(), ignoreCase = true)
    val queueMatches = selected.queue == null || queueTypeOf(queueId) == selected.queue
    val resultMatches = when (selected.result) {
        ResultFilter.ALL -> true
        ResultFilter.WINS -> win
        ResultFilter.LOSSES -> !win
    }
    queryMatches && queueMatches && resultMatches
}
