package com.taeheum.riftarchive.data.remote

import com.taeheum.riftarchive.domain.model.MatchSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

interface MatchRemoteDataSource {
    suspend fun fetch(playerPuuid: String, limit: Int = 250): List<MatchSummary>
}

class SupabaseMatchRemoteDataSource(
    private val baseUrl: String,
    private val publishableKey: String,
    private val client: OkHttpClient = OkHttpClient(),
    private val parser: RemoteMatchParser = RemoteMatchParser(),
) : MatchRemoteDataSource {
    override suspend fun fetch(playerPuuid: String, limit: Int): List<MatchSummary> =
        withContext(Dispatchers.IO) {
            require(baseUrl.isNotBlank()) { "SUPABASE_URL is not configured" }
            require(publishableKey.isNotBlank()) { "SUPABASE_PUBLISHABLE_KEY is not configured" }
            val url = "$baseUrl/rest/v1/matches".toHttpUrl().newBuilder()
                .addQueryParameter("select", "*")
                .addQueryParameter("player_puuid", "eq.$playerPuuid")
                .addQueryParameter("order", "game_started_at.desc")
                .addQueryParameter("limit", limit.coerceIn(1, 1000).toString())
                .build()
            val request = Request.Builder().url(url)
                .header("apikey", publishableKey)
                .header("Authorization", "Bearer $publishableKey")
                .build()
            client.newCall(request).execute().use { response ->
                check(response.isSuccessful) { "Supabase request failed: ${response.code}" }
                parser.parse(response.body.string()).map(RemoteMatchRow::toDomain)
            }
        }
}
