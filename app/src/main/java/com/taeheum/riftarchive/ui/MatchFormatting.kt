package com.taeheum.riftarchive.ui

fun formatKda(kills: Int, deaths: Int, assists: Int): String =
    "%d / %d / %d".format(kills, deaths, assists)

fun formatDuration(seconds: Int): String {
    val minutes = seconds.coerceAtLeast(0) / 60
    val hours = minutes / 60
    val remaining = minutes % 60
    return if (hours > 0) "%d시간 %d분".format(hours, remaining)
    else "%d분".format(remaining)
}

