import json
import unittest

import httpx

from rift_collector.supabase import SupabaseClient


class SupabaseClientTests(unittest.TestCase):
    def test_batches_upserts_and_sets_conflict_columns(self) -> None:
        sizes: list[int] = []

        def handler(request: httpx.Request) -> httpx.Response:
            sizes.append(len(json.loads(request.content)))
            self.assertEqual(request.url.params["on_conflict"], "match_id,player_puuid")
            self.assertIn("resolution=merge-duplicates", request.headers["Prefer"])
            return httpx.Response(201)

        client = SupabaseClient(
            "https://example.supabase.co",
            "secret",
            client=httpx.Client(transport=httpx.MockTransport(handler)),
        )
        rows = [{"match_id": str(index)} for index in range(205)]
        self.assertEqual(client.upsert_matches(rows), 205)
        self.assertEqual(sizes, [100, 100, 5])
