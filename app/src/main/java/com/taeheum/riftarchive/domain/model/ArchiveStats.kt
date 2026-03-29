package com.taeheum.riftarchive.domain.model

data class ArchiveStats(
    val matchCount: Int,
    val wins: Int,
    val winRate: Double,
    val averageKda: Double,
    val playHours: Double,
    val favoriteChampion: String?,
)

fun archiveStats(matches: List<MatchSummary>): ArchiveStats {
    if (matches.isEmpty()) return ArchiveStats(0, 0, 0.0, 0.0, 0.0, null)
    val wins = matches.count { it.win }
    val favorite = matches.groupingBy { it.championName }.eachCount()
        .maxWithOrNull(compareBy<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        ?.key
    return ArchiveStats(
        matchCount = matches.size,
        wins = wins,
        winRate = wins.toDouble() / matches.size,
        averageKda = matches.map { it.kda }.average(),
        playHours = matches.sumOf { it.durationSeconds } / 3600.0,
        favoriteChampion = favorite,
    )
}
