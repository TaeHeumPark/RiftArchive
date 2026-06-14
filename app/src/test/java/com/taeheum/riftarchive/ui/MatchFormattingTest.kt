package com.taeheum.riftarchive.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class MatchFormattingTest {
    @Test fun formatsKdaTriplet() {
        assertEquals("8 / 2 / 11", formatKda(8, 2, 11))
    }

    @Test fun formatsShortAndLongDurations() {
        assertEquals("32분", formatDuration(32 * 60 + 15))
        assertEquals("1시간 5분", formatDuration(65 * 60))
    }
}
