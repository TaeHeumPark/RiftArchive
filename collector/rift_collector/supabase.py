"""Small server-side Supabase REST client."""

from __future__ import annotations

from collections.abc import Iterable
from typing import Any

import httpx


class SupabaseClient:
    def __init__(
        self,
        base_url: str,
        secret_key: str,
        *,
        client: httpx.Client | None = None,
    ) -> None:
        self.base_url = base_url.rstrip("/")
        self.client = client or httpx.Client(timeout=30)
        self.headers = {
            "apikey": secret_key,
            "Authorization": f"Bearer {secret_key}",
            "Content-Type": "application/json",
        }

    def upsert_matches(
        self,
        rows: Iterable[dict[str, Any]],
        *,
        batch_size: int = 100,
    ) -> int:
        items = list(rows)
        total = 0
        for start in range(0, len(items), batch_size):
            batch = items[start : start + batch_size]
            response = self.client.post(
                f"{self.base_url}/rest/v1/matches",
                params={"on_conflict": "match_id,player_puuid"},
                headers={**self.headers, "Prefer": "resolution=merge-duplicates"},
                json=batch,
            )
            response.raise_for_status()
            total += len(batch)
        return total
