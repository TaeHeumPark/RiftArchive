package com.taeheum.riftarchive.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ArchiveStatsTest {
    @Test fun aggregatesWinRateTimeAndFavoriteChampion() {
        val matches = listOf(match("Ahri", true), match("Ahri", false), match("Jinx", true))
        val stats = archiveStats(matches)
        assertEquals(3, stats.matchCount)
        assertEquals(2.0 / 3.0, stats.winRate, 0.001)
        assertEquals(1.5, stats.playHours, 0.001)
        assertEquals("Ahri", stats.favoriteChampion)
    }

    private fun match(champion: String, win: Boolean) = MatchSummary(
        champion + win, "p", 0, 1800, 420, "16.6", 1, champion, win,
        4, 2, 6, 150, 11000, 20,
    )
}
