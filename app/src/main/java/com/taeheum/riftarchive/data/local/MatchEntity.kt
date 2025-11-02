package com.taeheum.riftarchive.data.local

import androidx.room.Entity
import androidx.room.Index
import com.taeheum.riftarchive.domain.model.MatchSummary

@Entity(
    tableName = "matches",
    primaryKeys = ["matchId", "playerPuuid"],
    indices = [Index(value = ["playerPuuid", "gameStartedAt"]), Index(value = ["queueId"]), Index(value = ["championId"])],
)
data class MatchEntity(
    val matchId: String, val playerPuuid: String, val gameStartedAt: Long,
    val durationSeconds: Int, val queueId: Int, val gameVersion: String,
    val championId: Int, val championName: String, val win: Boolean,
    val kills: Int, val deaths: Int, val assists: Int, val creepScore: Int,
    val goldEarned: Int, val visionScore: Int,
)

fun MatchEntity.toDomain() = MatchSummary(
    matchId, playerPuuid, gameStartedAt, durationSeconds, queueId, gameVersion,
    championId, championName, win, kills, deaths, assists, creepScore,
    goldEarned, visionScore,
)

fun MatchSummary.toEntity() = MatchEntity(
    matchId, playerPuuid, gameStartedAt, durationSeconds, queueId, gameVersion,
    championId, championName, win, kills, deaths, assists, creepScore,
    goldEarned, visionScore,
)
