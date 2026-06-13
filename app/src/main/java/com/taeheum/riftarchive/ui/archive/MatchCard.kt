package com.taeheum.riftarchive.ui.archive

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.taeheum.riftarchive.domain.model.MatchSummary
import com.taeheum.riftarchive.domain.model.queueTypeOf
import com.taeheum.riftarchive.ui.formatKda
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun MatchCard(
    match: MatchSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val result = if (match.win) "승리" else "패배"
    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = match.championName + ", " + result + ", " +
                    "%d킬 %d데스 %d어시스트".format(
                        match.kills,
                        match.deaths,
                        match.assists,
                    )
            }
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ChampionIcon(match)
            Column(modifier = Modifier.weight(1f)) {
                Text(match.championName, fontWeight = FontWeight.Bold)
                Text(queueTypeOf(match.queueId).label)
                Text(formatMatchTime(match.gameStartedAt))
            }
            Column {
                Text(result, fontWeight = FontWeight.Bold)
                Text(formatKda(match.kills, match.deaths, match.assists))
                Text("CS %d".format(match.creepScore))
            }
        }
    }
}

private fun formatMatchTime(epochMillis: Long): String =
    DateTimeFormatter.ofPattern("MM.dd HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(epochMillis))
