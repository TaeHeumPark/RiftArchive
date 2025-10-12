package com.taeheum.riftarchive.domain.model

data class MatchSummary(
    val matchId: String,
    val playerPuuid: String,
    val gameStartedAt: Long,
    val durationSeconds: Int,
    val queueId: Int,
    val gameVersion: String,
    val championId: Int,
    val championName: String,
    val win: Boolean,
    val kills: Int,
    val deaths: Int,
    val assists: Int,
    val creepScore: Int,
    val goldEarned: Int,
    val visionScore: Int,
) {
    val kda: Double get() = (kills + assists).toDouble() / deaths.coerceAtLeast(1)
}
