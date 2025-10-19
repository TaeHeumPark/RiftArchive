package com.taeheum.riftarchive.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class MatchSummaryTest {
    @Test fun kdaUsesOneForZeroDeaths() {
        val match = summary(kills = 8, deaths = 0, assists = 7)
        assertEquals(15.0, match.kda, 0.001)
    }

    @Test fun mapsKnownAndUnknownQueues() {
        assertEquals(QueueType.RANKED_SOLO, queueTypeOf(420))
        assertEquals(QueueType.ARAM, queueTypeOf(450))
        assertEquals(QueueType.OTHER, queueTypeOf(-1))
    }

    private fun summary(kills: Int, deaths: Int, assists: Int) = MatchSummary(
        "KR_1", "player", 0, 1800, 420, "15.20", 103, "Ahri", true,
        kills, deaths, assists, 200, 12000, 25,
    )
}
