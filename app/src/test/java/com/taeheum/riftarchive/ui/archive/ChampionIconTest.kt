package com.taeheum.riftarchive.ui.archive

import org.junit.Assert.assertEquals
import org.junit.Test

class ChampionIconTest {
    @Test fun buildsDataDragonVersionFromMatchPatch() {
        assertEquals(
            "https://ddragon.leagueoflegends.com/cdn/16.6.1/img/champion/Ahri.png",
            championImageUrl("16.6.123.456", "Ahri"),
        )
    }
}
