package com.taeheum.riftarchive.data.local

import com.taeheum.riftarchive.domain.model.MatchSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface MatchLocalDataSource {
    fun observe(playerPuuid: String): Flow<List<MatchSummary>>
    suspend fun replaceOrInsert(matches: List<MatchSummary>)
    suspend fun latestTimestamp(playerPuuid: String): Long?
    suspend fun pruneBefore(playerPuuid: String, cutoff: Long): Int
}

class RoomMatchLocalDataSource(private val dao: MatchDao) : MatchLocalDataSource {
    override fun observe(playerPuuid: String): Flow<List<MatchSummary>> =
        dao.observeByPlayer(playerPuuid).map { rows -> rows.map(MatchEntity::toDomain) }
    override suspend fun replaceOrInsert(matches: List<MatchSummary>) =
        dao.upsertAll(matches.map(MatchSummary::toEntity))
    override suspend fun latestTimestamp(playerPuuid: String): Long? =
        dao.latestTimestamp(playerPuuid)
    override suspend fun pruneBefore(playerPuuid: String, cutoff: Long): Int =
        dao.pruneBefore(playerPuuid, cutoff)
}
