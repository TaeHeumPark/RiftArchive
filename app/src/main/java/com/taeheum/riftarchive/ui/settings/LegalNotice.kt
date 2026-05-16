package com.taeheum.riftarchive.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LegalNotice(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(20.dp)) {
        Text("Riot Games 고지")
        Text(
            "Rift Archive is not endorsed by Riot Games and does not reflect " +
                "the views or opinions of Riot Games or anyone officially involved " +
                "in producing or managing Riot Games properties. Riot Games and all " +
                "associated properties are trademarks or registered trademarks of " +
                "Riot Games, Inc.",
        )
    }
}
