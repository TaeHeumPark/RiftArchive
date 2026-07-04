package com.taeheum.riftarchive.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ArchiveFreshnessTest {
    @Test fun distinguishesCurrentStaleAndEmptyArchives() {
        val now = 10L * 24 * 60 * 60 * 1000
        assertEquals(ArchiveFreshness.EMPTY, archiveFreshness(emptyList(), now))
        assertEquals(ArchiveFreshness.CURRENT, archiveFreshness(listOf(match(now)), now))
        assertEquals(
            ArchiveFreshness.STALE,
            archiveFreshness(listOf(match(now - 3L * 24 * 60 * 60 * 1000)), now),
        )
    }

    private fun match(time: Long) = MatchSummary(
        "id", "p", time, 1200, 420, "16.13", 1, "Annie", true,
        1, 1, 1, 10, 1000, 1,
    )
}
