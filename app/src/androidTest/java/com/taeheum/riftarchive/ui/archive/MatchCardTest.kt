package com.taeheum.riftarchive.ui.archive

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.taeheum.riftarchive.domain.model.MatchSummary
import org.junit.Rule
import org.junit.Test

class MatchCardTest {
    @get:Rule val compose = createComposeRule()

    @Test fun displaysChampionResultAndKda() {
        compose.setContent {
            MatchCard(
                MatchSummary(
                    "KR_1", "p", 1, 1800, 420, "16.9", 103, "Ahri", true,
                    8, 2, 9, 200, 12000, 25,
                ),
                onClick = {},
            )
        }
        compose.onNodeWithText("Ahri").assertIsDisplayed()
        compose.onNodeWithText("승리").assertIsDisplayed()
        compose.onNodeWithText("8 / 2 / 9").assertIsDisplayed()
    }
}
