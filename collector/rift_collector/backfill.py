"""Backfill up to roughly one year of Riot match history."""

from __future__ import annotations

import argparse
from datetime import datetime, timedelta, timezone

from .config import Settings
from .riot import RiotClient
from .supabase import SupabaseClient
from .sync_core import collect_window


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--days", type=int, default=365)
    parser.add_argument("--dry-run", action="store_true")
    return parser


def main() -> None:
    args = build_parser().parse_args()
    settings = Settings.from_env()
    riot = RiotClient(settings.riot_api_key, regional_route=settings.regional_route)
    account = riot.resolve_account(settings.riot_game_name, settings.riot_tag_line)
    end = datetime.now(timezone.utc)
    start = end - timedelta(days=max(args.days, 1))
    count = collect_window(
        riot,
        SupabaseClient(settings.supabase_url, settings.supabase_secret_key),
        puuid=account["puuid"],
        start=start,
        end=end,
        dry_run=args.dry_run,
    )
    print(f"Processed {count} matches for {settings.riot_game_name}#{settings.riot_tag_line}")
