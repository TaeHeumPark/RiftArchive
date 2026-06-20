package com.taeheum.riftarchive.data.repository

import com.taeheum.riftarchive.data.local.MatchLocalDataSource
import com.taeheum.riftarchive.data.remote.MatchRemoteDataSource
import com.taeheum.riftarchive.domain.model.MatchSummary
import com.taeheum.riftarchive.domain.repository.RiftRepository
import kotlinx.coroutines.flow.Flow

class OfflineFirstRiftRepository(
    private val local: MatchLocalDataSource,
    private val remote: MatchRemoteDataSource,
) : RiftRepository {
    override fun observeMatches(playerPuuid: String): Flow<List<MatchSummary>> =
        local.observe(playerPuuid)
    override suspend fun refresh(playerPuuid: String): Result<Int> = runCatching {
        val matches = remote.fetch(playerPuuid)
        local.replaceOrInsert(matches)
        val retentionMillis = 400L * 24 * 60 * 60 * 1000
        local.pruneBefore(playerPuuid, System.currentTimeMillis() - retentionMillis)
        matches.size
    }
}
