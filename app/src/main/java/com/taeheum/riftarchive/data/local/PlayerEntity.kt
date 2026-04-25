package com.taeheum.riftarchive.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val puuid: String,
    val gameName: String,
    val tagLine: String,
    val selected: Boolean,
)

