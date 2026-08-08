import unittest
from datetime import datetime, timezone

from rift_collector.sync_core import collect_window
from rift_collector.sync_recent import recent_window
from rift_collector.backfill import build_parser, resolve_window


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

    def test_recent_window_keeps_overlap_for_late_matches(self) -> None:
        now = datetime(2026, 2, 7, 1, 0, tzinfo=timezone.utc)
        start, end = recent_window(now, 36)
        self.assertEqual((end - start).total_seconds(), 36 * 3600)
        self.assertEqual(end, now)

    def test_backfill_accepts_exact_utc_dates(self) -> None:
        args = build_parser().parse_args(["--start", "2025-08-01", "--end", "2026-08-01"])
        start, end = resolve_window(args, datetime(2026, 8, 8, tzinfo=timezone.utc))
        self.assertEqual(start.date().isoformat(), "2025-08-01")
        self.assertEqual(end.date().isoformat(), "2026-08-01")
