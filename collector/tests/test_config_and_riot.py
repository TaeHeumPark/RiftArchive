import os
import unittest
from unittest.mock import patch

import httpx

from rift_collector.config import Settings
from rift_collector.riot import RiotClient


class SettingsTests(unittest.TestCase):
    def test_loads_required_values(self) -> None:
        env = {
            "RIOT_API_KEY": "riot",
            "SUPABASE_URL": "https://example.supabase.co/",
            "SUPABASE_SECRET_KEY": "secret",
            "RIOT_GAME_NAME": "Player Name",
            "RIOT_TAG_LINE": "KR1",
        }
        with patch.dict(os.environ, env, clear=True):
            settings = Settings.from_env()
        self.assertEqual(settings.supabase_url, "https://example.supabase.co")
        self.assertEqual(settings.regional_route, "asia")


class RiotClientTests(unittest.TestCase):
    def test_resolves_encoded_riot_id(self) -> None:
        def handler(request: httpx.Request) -> httpx.Response:
            self.assertIn("Player%20Name/KR1", str(request.url))
            return httpx.Response(
                200,
                json={"puuid": "p-123", "gameName": "Player Name", "tagLine": "KR1"},
            )

        client = RiotClient("key", client=httpx.Client(transport=httpx.MockTransport(handler)))
        self.assertEqual(client.resolve_account("Player Name", "KR1")["puuid"], "p-123")

    def test_paginates_until_short_page(self) -> None:
        offsets: list[int] = []

        def handler(request: httpx.Request) -> httpx.Response:
            offset = int(request.url.params["start"])
            offsets.append(offset)
            count = int(request.url.params["count"])
            rows = [f"KR_{index}" for index in range(offset, offset + count)]
            if offset >= 200:
                rows = rows[:3]
            return httpx.Response(200, json=rows)

        client = RiotClient("key", client=httpx.Client(transport=httpx.MockTransport(handler)))
        ids = client.list_match_ids("p", start_time=1, end_time=2)
        self.assertEqual(len(ids), 203)
        self.assertEqual(offsets, [0, 100, 200])

    def test_retries_rate_limited_requests(self) -> None:
        responses = iter([
            httpx.Response(429, headers={"Retry-After": "0.25"}),
            httpx.Response(200, json={"metadata": {}, "info": {}}),
        ])
        delays: list[float] = []
        transport = httpx.MockTransport(lambda request: next(responses))
        client = RiotClient(
            "key",
            client=httpx.Client(transport=transport),
            sleeper=delays.append,
        )
        self.assertIn("metadata", client.get_match("KR_1"))
        self.assertEqual(delays, [0.25])


if __name__ == "__main__":
    unittest.main()
