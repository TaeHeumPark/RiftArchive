package com.taeheum.riftarchive.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteMatchParserTest {
    private val parser = RemoteMatchParser()

    @Test fun parsesSupabaseSnakeCaseFields() {
        val rows = parser.parse(
            """[{"match_id":"KR_42","player_puuid":"p","game_started_at":"2025-11-23T01:00:00Z","duration_seconds":1800,"queue_id":420,"game_version":"15.22.1","champion_id":103,"champion_name":"Ahri","win":true,"kills":8,"deaths":3,"assists":10,"creep_score":221,"gold_earned":13200,"vision_score":30}]"""
        )
        assertEquals("KR_42", rows.single().matchId)
        assertEquals(221, rows.single().creepScore)
    }

    @Test fun blankResponseIsEmpty() {
        assertTrue(parser.parse(" ").isEmpty())
    }
}
