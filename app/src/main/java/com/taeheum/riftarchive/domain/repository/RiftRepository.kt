package com.taeheum.riftarchive.domain.repository

import com.taeheum.riftarchive.domain.model.MatchSummary
import kotlinx.coroutines.flow.Flow

interface RiftRepository {
    fun observeMatches(playerPuuid: String): Flow<List<MatchSummary>>
    suspend fun refresh(playerPuuid: String): Result<Int>
}

