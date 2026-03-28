package com.taeheum.riftarchive.ui.archive

import com.taeheum.riftarchive.domain.model.MatchSummary
import com.taeheum.riftarchive.domain.model.QueueType
import org.junit.Assert.assertEquals
import org.junit.Test

class ArchiveViewModelTest {
    private val matches = listOf(
        match("Ahri", queue = 420, win = true),
        match("Jinx", queue = 450, win = false),
        match("Ashe", queue = 450, win = true),
    )

    @Test fun filtersByChampionQueueAndResult() {
        val filter = MatchFilter(
            query = "as",
            queue = QueueType.ARAM,
            result = ResultFilter.WINS,
        )
        assertEquals(listOf("Ashe"), matches.applyFilter(filter).map { it.championName })
    }

    @Test fun emptyFilterReturnsEverything() {
        assertEquals(matches, matches.applyFilter(MatchFilter()))
    }

    @Test fun filtersLossesOnly() {
        val result = matches.applyFilter(MatchFilter(result = ResultFilter.LOSSES))
        assertEquals(listOf("Jinx"), result.map { it.championName })
    }

    private fun match(name: String, queue: Int, win: Boolean) = MatchSummary(
        name, "p", 1, 1800, queue, "16.5", 1, name, win,
        1, 1, 1, 100, 10000, 10,
    )
}
