package com.taeheum.riftarchive.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class RemoteMatchMapperTest {
    @Test fun mapsTimestampAndPlayerStats() {
        val row = RemoteMatchRow(
            "KR_123", "puuid", "2025-11-01T01:30:00Z", 1820, 420,
            "15.21.1", 103, "Ahri", true, 7, 2, 9, 214, 12800, 31,
        )
        val match = row.toDomain()
        assertEquals(Instant.parse(row.gameStartedAt).toEpochMilli(), match.gameStartedAt)
        assertEquals("Ahri", match.championName)
        assertTrue(match.win)
    }
}
