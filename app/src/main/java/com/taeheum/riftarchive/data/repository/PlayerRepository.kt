package com.taeheum.riftarchive.data.repository

import com.taeheum.riftarchive.data.local.PlayerDao
import com.taeheum.riftarchive.data.local.PlayerEntity
import kotlinx.coroutines.flow.Flow

class PlayerRepository(private val dao: PlayerDao) {
    fun observePlayers(): Flow<List<PlayerEntity>> = dao.observeAll()

    suspend fun save(
        puuid: String,
        gameName: String,
        tagLine: String,
        selected: Boolean = true,
    ) {
        require(puuid.isNotBlank())
        require(gameName.isNotBlank())
        require(tagLine.isNotBlank())
        dao.upsert(PlayerEntity(puuid, gameName.trim(), tagLine.trim(), selected))
    }
}

