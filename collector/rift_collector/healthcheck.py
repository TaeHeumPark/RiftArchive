"""Validate Riot and Supabase credentials without writing match data."""

from __future__ import annotations

import httpx

from .config import Settings
from .riot import RiotClient


def check_supabase(url: str, key: str, *, client: httpx.Client | None = None) -> None:
    http = client or httpx.Client(timeout=15)
    response = http.get(
        url.rstrip("/") + "/rest/v1/matches",
        params={"select": "match_id", "limit": "1"},
        headers={"apikey": key, "Authorization": f"Bearer {key}"},
    )
    response.raise_for_status()


def main() -> None:
    settings = Settings.from_env()
    account = RiotClient(
        settings.riot_api_key,
        regional_route=settings.regional_route,
    ).resolve_account(settings.riot_game_name, settings.riot_tag_line)
    check_supabase(settings.supabase_url, settings.supabase_secret_key)
    print("Riot account and Supabase access are ready for PUUID " + account["puuid"])
