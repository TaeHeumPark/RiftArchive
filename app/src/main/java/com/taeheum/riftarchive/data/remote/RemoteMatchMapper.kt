package com.taeheum.riftarchive.data.remote

import com.taeheum.riftarchive.domain.model.MatchSummary
import java.time.Instant

fun RemoteMatchRow.toDomain(): MatchSummary = MatchSummary(
    matchId, playerPuuid, Instant.parse(gameStartedAt).toEpochMilli(),
    durationSeconds, queueId, gameVersion, championId, championName, win,
    kills, deaths, assists, creepScore, goldEarned, visionScore,
)
