package com.taeheum.riftarchive.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches WHERE playerPuuid = :playerPuuid ORDER BY gameStartedAt DESC")
    fun observeByPlayer(playerPuuid: String): Flow<List<MatchEntity>>

    @Upsert suspend fun upsertAll(matches: List<MatchEntity>)

    @Query("SELECT MAX(gameStartedAt) FROM matches WHERE playerPuuid = :playerPuuid")
    suspend fun latestTimestamp(playerPuuid: String): Long?

    @Query("DELETE FROM matches WHERE playerPuuid = :playerPuuid")
    suspend fun deleteByPlayer(playerPuuid: String)

    @Query("DELETE FROM matches WHERE playerPuuid = :playerPuuid AND gameStartedAt < :cutoff")
    suspend fun pruneBefore(playerPuuid: String, cutoff: Long): Int
}
