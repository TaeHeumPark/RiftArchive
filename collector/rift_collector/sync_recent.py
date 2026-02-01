"""Fetch matches from the previous day or another recent window."""

from __future__ import annotations

import argparse
from datetime import datetime, timedelta, timezone

from .config import Settings
from .riot import RiotClient
from .supabase import SupabaseClient
from .sync_core import collect_window


def recent_window(now: datetime, hours: int) -> tuple[datetime, datetime]:
    return now - timedelta(hours=max(hours, 1)), now


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--hours", type=int)
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()
    settings = Settings.from_env()
    hours = args.hours or settings.lookback_hours
    start, end = recent_window(datetime.now(timezone.utc), hours)
    riot = RiotClient(settings.riot_api_key, regional_route=settings.regional_route)
    account = riot.resolve_account(settings.riot_game_name, settings.riot_tag_line)
    count = collect_window(
        riot,
        SupabaseClient(settings.supabase_url, settings.supabase_secret_key),
        puuid=account["puuid"],
        start=start,
        end=end,
        dry_run=args.dry_run,
    )
    print(f"Synced {count} matches from the last {hours} hours")
