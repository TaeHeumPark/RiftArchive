package com.taeheum.riftarchive.domain.model

private const val DAY_MILLIS = 24L * 60 * 60 * 1000

enum class ArchiveFreshness { CURRENT, STALE, EMPTY }

fun archiveFreshness(
    matches: List<MatchSummary>,
    nowMillis: Long = System.currentTimeMillis(),
): ArchiveFreshness {
    val latest = matches.maxOfOrNull { it.gameStartedAt } ?: return ArchiveFreshness.EMPTY
    return if (nowMillis - latest <= 2 * DAY_MILLIS) ArchiveFreshness.CURRENT
    else ArchiveFreshness.STALE
}
