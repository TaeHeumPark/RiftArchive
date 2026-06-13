package com.taeheum.riftarchive.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.taeheum.riftarchive.domain.model.MatchSummary
import com.taeheum.riftarchive.domain.model.queueTypeOf
import com.taeheum.riftarchive.ui.archive.ChampionIcon
import com.taeheum.riftarchive.ui.formatDuration
import com.taeheum.riftarchive.ui.formatKda

@Composable
fun MatchDetailScreen(match: MatchSummary, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Button(onClick = onBack) { Text("뒤로") }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            ChampionIcon(match)
            Column {
                Text(match.championName, fontWeight = FontWeight.Bold)
                Text(queueTypeOf(match.queueId).label)
                Text(if (match.win) "승리" else "패배")
            }
        }
        Text("K / D / A  " + formatKda(match.kills, match.deaths, match.assists))
        Text("KDA  %.2f".format(match.kda))
        Text("CS  %d".format(match.creepScore))
        Text("골드  %,d".format(match.goldEarned))
        Text("시야 점수  %d".format(match.visionScore))
        Text("게임 시간  " + formatDuration(match.durationSeconds))
        Text("패치  " + match.gameVersion)
    }
}
