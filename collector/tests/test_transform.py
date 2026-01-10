import unittest

from rift_collector.transform import summarize_match


class TransformTests(unittest.TestCase):
    def test_extracts_configured_participant(self) -> None:
        payload = {
            "metadata": {"matchId": "KR_99"},
            "info": {
                "gameStartTimestamp": 1760000000000,
                "gameDuration": 1900,
                "queueId": 420,
                "gameVersion": "16.1.1",
                "participants": [
                    {"puuid": "other", "championId": 1, "championName": "Annie", "win": False},
                    {
                        "puuid": "target", "championId": 103, "championName": "Ahri",
                        "win": True, "kills": 9, "deaths": 2, "assists": 11,
                        "totalMinionsKilled": 205, "neutralMinionsKilled": 14,
                        "goldEarned": 13700, "visionScore": 32,
                    },
                ],
            },
        }
        row = summarize_match(payload, "target")
        self.assertEqual(row["match_id"], "KR_99")
        self.assertEqual(row["creep_score"], 219)
        self.assertTrue(row["win"])
