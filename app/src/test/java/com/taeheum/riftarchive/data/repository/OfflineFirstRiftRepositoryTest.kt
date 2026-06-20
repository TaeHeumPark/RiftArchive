package com.taeheum.riftarchive.data.repository

import com.taeheum.riftarchive.data.local.MatchLocalDataSource
import com.taeheum.riftarchive.data.remote.MatchRemoteDataSource
import com.taeheum.riftarchive.domain.model.MatchSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineFirstRiftRepositoryTest {
    @Test fun refreshStoresRemoteRows() = runTest {
        val match = sampleMatch()
        val local = FakeLocal()
        val repository = OfflineFirstRiftRepository(local, object : MatchRemoteDataSource {
            override suspend fun fetch(playerPuuid: String, limit: Int) = listOf(match)
        })
        assertEquals(1, repository.refresh("p").getOrThrow())
        assertEquals(listOf(match), local.rows)
    }

    private class FakeLocal : MatchLocalDataSource {
        var rows = emptyList<MatchSummary>()
        override fun observe(playerPuuid: String): Flow<List<MatchSummary>> = flowOf(rows)
        override suspend fun replaceOrInsert(matches: List<MatchSummary>) { rows = matches }
        override suspend fun latestTimestamp(playerPuuid: String): Long? = null
        override suspend fun pruneBefore(playerPuuid: String, cutoff: Long): Int = 0
    }

    private fun sampleMatch() = MatchSummary(
        "KR_1", "p", 1, 1800, 420, "15.23", 103, "Ahri", true,
        8, 2, 9, 210, 13000, 28,
    )
}
