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

fun List<MatchSummary>.applyFilter(filter: MatchFilter): List<MatchSummary> = filter {
    val queryMatches = filter.query.isBlank() ||
        championName.contains(filter.query.trim(), ignoreCase = true)
    val queueMatches = filter.queue == null || queueTypeOf(queueId) == filter.queue
    val resultMatches = when (filter.result) {
        ResultFilter.ALL -> true
        ResultFilter.WINS -> win
        ResultFilter.LOSSES -> !win
    }
    queryMatches && queueMatches && resultMatches
}
