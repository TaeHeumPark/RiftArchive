package com.taeheum.riftarchive.ui.archive

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.taeheum.riftarchive.domain.model.MatchSummary

@Composable
fun ChampionIcon(match: MatchSummary, modifier: Modifier = Modifier) {
    AsyncImage(
        model = championImageUrl(match.gameVersion, match.championName),
        contentDescription = match.championName,
        modifier = modifier.size(58.dp).clip(RoundedCornerShape(12.dp)),
    )
}

fun championImageUrl(gameVersion: String, championName: String): String {
    val parts = gameVersion.split(".")
    val dataDragonVersion = if (parts.size >= 2) parts[0] + "." + parts[1] + ".1" else gameVersion
    return "https://ddragon.leagueoflegends.com/cdn/" + dataDragonVersion +
        "/img/champion/" + championName + ".png"
}
