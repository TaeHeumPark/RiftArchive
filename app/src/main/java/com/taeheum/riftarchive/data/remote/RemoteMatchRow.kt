package com.taeheum.riftarchive.data.remote

import com.google.gson.annotations.SerializedName

data class RemoteMatchRow(
    @SerializedName("match_id") val matchId: String,
    @SerializedName("player_puuid") val playerPuuid: String,
    @SerializedName("game_started_at") val gameStartedAt: String,
    @SerializedName("duration_seconds") val durationSeconds: Int,
    @SerializedName("queue_id") val queueId: Int,
    @SerializedName("game_version") val gameVersion: String,
    @SerializedName("champion_id") val championId: Int,
    @SerializedName("champion_name") val championName: String,
    val win: Boolean,
    val kills: Int,
    val deaths: Int,
    val assists: Int,
    @SerializedName("creep_score") val creepScore: Int,
    @SerializedName("gold_earned") val goldEarned: Int,
    @SerializedName("vision_score") val visionScore: Int,
)
