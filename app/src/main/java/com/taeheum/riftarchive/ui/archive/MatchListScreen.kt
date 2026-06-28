package com.taeheum.riftarchive.ui.archive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.taeheum.riftarchive.domain.model.MatchSummary
import com.taeheum.riftarchive.domain.model.QueueType
import com.taeheum.riftarchive.domain.model.archiveStats
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchListScreen(
    state: ArchiveUiState,
    onSelect: (MatchSummary) -> Unit,
    onFilterChange: (MatchFilter) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Rift Archive") },
                actions = {
                    TextButton(onClick = onRefresh, enabled = !state.isRefreshing) {
                        Text(if (state.isRefreshing) "동기화 중" else "새로고침")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 12.dp,
                bottom = 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { ArchiveStatus(state) }
            if (state.matches.isNotEmpty()) {
                item {
                    OverviewCard(
                        stats = archiveStats(state.matches),
                        matches = state.matches,
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.filter.query,
                        onValueChange = { onFilterChange(state.filter.copy(query = it)) },
                        label = { Text("챔피언 검색") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.filter.queue == null,
                            onClick = { onFilterChange(state.filter.copy(queue = null)) },
                            label = { Text("전체") },
                        )
                        FilterChip(
                            selected = state.filter.queue == QueueType.RANKED_SOLO,
                            onClick = {
                                onFilterChange(state.filter.copy(queue = QueueType.RANKED_SOLO))
                            },
                            label = { Text("솔랭") },
                        )
                        FilterChip(
                            selected = state.filter.queue == QueueType.ARAM,
                            onClick = { onFilterChange(state.filter.copy(queue = QueueType.ARAM)) },
                            label = { Text("칼바람") },
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ResultFilter.entries.forEach { result ->
                            FilterChip(
                                selected = state.filter.result == result,
                                onClick = {
                                    onFilterChange(state.filter.copy(result = result))
                                },
                                label = {
                                    Text(
                                        when (result) {
                                            ResultFilter.ALL -> "전체 결과"
                                            ResultFilter.WINS -> "승리"
                                            ResultFilter.LOSSES -> "패배"
                                        },
                                    )
                                },
                            )
                        }
                    }
                }
            }
            state.matches
                .groupBy { matchDay(it.gameStartedAt) }
                .forEach { (day, matches) ->
                    item(key = "day-" + day) { Text(day) }
                    items(matches, key = { it.matchId }) { match ->
                        MatchCard(match = match, onClick = { onSelect(match) })
                    }
                }
            }
        }
    }
}

private fun matchDay(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .toString()
