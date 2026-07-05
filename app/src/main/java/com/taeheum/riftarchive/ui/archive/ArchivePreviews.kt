package com.taeheum.riftarchive.ui.archive

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.taeheum.riftarchive.domain.model.MatchSummary
import com.taeheum.riftarchive.ui.theme.RiftArchiveTheme

@Preview(showBackground = true, backgroundColor = 0xFF09111F)
@Composable
private fun MatchCardPreview() {
    RiftArchiveTheme {
        MatchCard(
            match = MatchSummary(
                "KR_preview", "player", System.currentTimeMillis(), 1920, 420,
                "16.13.1", 103, "Ahri", true, 8, 2, 11, 224, 13800, 34,
            ),
            onClick = {},
        )
    }
}
