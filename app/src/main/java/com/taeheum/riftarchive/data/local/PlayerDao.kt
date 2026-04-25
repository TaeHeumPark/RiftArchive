package com.taeheum.riftarchive.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY selected DESC, gameName")
    fun observeAll(): Flow<List<PlayerEntity>>

    @Upsert suspend fun upsert(player: PlayerEntity)
}

