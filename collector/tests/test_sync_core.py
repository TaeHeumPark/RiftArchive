import unittest
from datetime import datetime, timezone

from rift_collector.sync_core import collect_window


class FakeRiot:
    def __init__(self) -> None:
        self.window = None

    def list_match_ids(self, puuid, *, start_time, end_time):
        self.window = (puuid, start_time, end_time)
        return ["KR_1"]

    def get_match(self, match_id):
        return {
            "metadata": {"matchId": match_id},
            "info": {
                "gameStartTimestamp": 1760000000000,
                "gameDuration": 1200,
                "queueId": 450,
                "participants": [{
                    "puuid": "p", "championId": 1, "championName": "Annie",
                    "win": True,
                }],
            },
        }


class FakeDatabase:
    def __init__(self) -> None:
        self.rows = []

    def upsert_matches(self, rows):
        self.rows = list(rows)
        return len(self.rows)


class SyncCoreTests(unittest.TestCase):
    def test_collects_inclusive_window_and_upserts(self) -> None:
        riot, database = FakeRiot(), FakeDatabase()
        start = datetime(2026, 1, 1, tzinfo=timezone.utc)
        end = datetime(2026, 2, 1, tzinfo=timezone.utc)
        count = collect_window(riot, database, puuid="p", start=start, end=end)
        self.assertEqual(count, 1)
        self.assertEqual(riot.window, ("p", int(start.timestamp()), int(end.timestamp())))
        self.assertEqual(database.rows[0]["match_id"], "KR_1")
