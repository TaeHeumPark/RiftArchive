package com.taeheum.riftarchive

import android.content.Context
import com.taeheum.riftarchive.data.local.RiftDatabase
import com.taeheum.riftarchive.data.local.RoomMatchLocalDataSource
import com.taeheum.riftarchive.data.remote.SupabaseMatchRemoteDataSource
import com.taeheum.riftarchive.data.repository.OfflineFirstRiftRepository
import com.taeheum.riftarchive.data.repository.PlayerRepository
import com.taeheum.riftarchive.domain.repository.RiftRepository

class AppContainer(context: Context) {
    private val database = RiftDatabase.get(context)
    val repository: RiftRepository = OfflineFirstRiftRepository(
        RoomMatchLocalDataSource(database.matchDao()),
        SupabaseMatchRemoteDataSource(
            BuildConfig.SUPABASE_URL,
            BuildConfig.SUPABASE_PUBLISHABLE_KEY,
        ),
    )
    val playerRepository = PlayerRepository(database.playerDao())
}
