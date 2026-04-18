package com.taeheum.riftarchive.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taeheum.riftarchive.domain.model.MatchSummary
import com.taeheum.riftarchive.ui.archive.ArchiveViewModel
import com.taeheum.riftarchive.ui.archive.MatchListScreen
import com.taeheum.riftarchive.ui.detail.MatchDetailScreen

@Composable
fun RiftArchiveApp(viewModel: ArchiveViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<MatchSummary?>(null) }
    val match = selected
    if (match == null) {
        MatchListScreen(
            state = state,
            onSelect = { selected = it },
            onFilterChange = viewModel::setFilter,
            onRefresh = viewModel::refresh,
        )
    } else {
        MatchDetailScreen(match = match, onBack = { selected = null })
    }
}
