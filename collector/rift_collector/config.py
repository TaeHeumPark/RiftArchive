"""Environment-backed collector configuration."""

from __future__ import annotations

import os
from dataclasses import dataclass


@dataclass(frozen=True, slots=True)
class Settings:
    riot_api_key: str
    supabase_url: str
    supabase_secret_key: str
    riot_game_name: str
    riot_tag_line: str
    regional_route: str = "asia"
    lookback_hours: int = 36

    @classmethod
    def from_env(cls) -> "Settings":
        values = {
            "riot_api_key": os.getenv("RIOT_API_KEY", ""),
            "supabase_url": os.getenv("SUPABASE_URL", "").rstrip("/"),
            "supabase_secret_key": os.getenv("SUPABASE_SECRET_KEY", ""),
            "riot_game_name": os.getenv("RIOT_GAME_NAME", ""),
            "riot_tag_line": os.getenv("RIOT_TAG_LINE", ""),
        }
        missing = [name.upper() for name, value in values.items() if not value]
        if missing:
            raise ValueError(f"missing required environment values: {', '.join(missing)}")
        return cls(
            **values,
            regional_route=os.getenv("RIOT_REGIONAL_ROUTE", "asia").lower(),
            lookback_hours=int(os.getenv("LOOKBACK_HOURS", "36")),
        )
