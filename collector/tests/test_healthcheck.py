import unittest

import httpx

from rift_collector.healthcheck import check_supabase


class HealthcheckTests(unittest.TestCase):
    def test_requests_read_only_match_probe(self) -> None:
        def handler(request: httpx.Request) -> httpx.Response:
            self.assertEqual(request.method, "GET")
            self.assertEqual(request.url.params["limit"], "1")
            self.assertEqual(request.headers["apikey"], "secret")
            return httpx.Response(200, json=[])

        check_supabase(
            "https://example.supabase.co",
            "secret",
            client=httpx.Client(transport=httpx.MockTransport(handler)),
        )
