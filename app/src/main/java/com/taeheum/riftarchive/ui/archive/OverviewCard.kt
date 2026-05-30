package com.taeheum.riftarchive.ui.archive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taeheum.riftarchive.domain.model.ArchiveStats

@Composable
fun OverviewCard(stats: ArchiveStats, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("아카이브 요약", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Stat("게임", stats.matchCount.toString())
                Stat("승률", "%.1f%%".format(stats.winRate * 100))
                Stat("평균 KDA", "%.2f".format(stats.averageKda))
                Stat("플레이", "%.1fh".format(stats.playHours))
            }
            stats.favoriteChampion?.let { Text("가장 많이 플레이: " + it) }
        }
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(value, fontWeight = FontWeight.Bold)
        Text(label)
    }
}
