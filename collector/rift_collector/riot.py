"""Minimal Riot API client with regional routing."""

from __future__ import annotations

from collections.abc import Callable
from typing import Any
from urllib.parse import quote

import httpx


class RiotApiError(RuntimeError):
    pass


class RiotClient:
    def __init__(
        self,
        api_key: str,
        *,
        regional_route: str = "asia",
        client: httpx.Client | None = None,
    ) -> None:
        self.regional_route = regional_route
        self.client = client or httpx.Client(
            timeout=30,
            headers={"X-Riot-Token": api_key, "User-Agent": "RiftArchive/0.1"},
        )

    @property
    def base_url(self) -> str:
        return f"https://{self.regional_route}.api.riotgames.com"

    def _get(self, path: str, *, params: dict[str, Any] | None = None) -> Any:
        response = self.client.get(f"{self.base_url}{path}", params=params)
        if not response.is_success:
            raise RiotApiError(f"Riot API returned HTTP {response.status_code}")
        return response.json()

    def resolve_account(self, game_name: str, tag_line: str) -> dict[str, str]:
        game = quote(game_name, safe="")
        tag = quote(tag_line, safe="")
        payload = self._get(f"/riot/account/v1/accounts/by-riot-id/{game}/{tag}")
        return {
            "puuid": str(payload["puuid"]),
            "gameName": str(payload.get("gameName", game_name)),
            "tagLine": str(payload.get("tagLine", tag_line)),
        }

    def list_match_ids(
        self,
        puuid: str,
        *,
        start_time: int,
        end_time: int,
        page_size: int = 100,
    ) -> list[str]:
        result: list[str] = []
        offset = 0
        size = min(max(page_size, 1), 100)
        while True:
            page = self._get(
                f"/lol/match/v5/matches/by-puuid/{quote(puuid, safe='')}/ids",
                params={
                    "startTime": start_time,
                    "endTime": end_time,
                    "start": offset,
                    "count": size,
                },
            )
            ids = [str(match_id) for match_id in page]
            result.extend(ids)
            if len(ids) < size:
                break
            offset += len(ids)
        return result

    def get_match(self, match_id: str) -> dict[str, Any]:
        payload = self._get(f"/lol/match/v5/matches/{quote(match_id, safe='')}")
        if not isinstance(payload, dict):
            raise RiotApiError("Riot match response was not an object")
        return payload
