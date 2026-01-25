"""Shared collection pipeline."""

from __future__ import annotations

from datetime import datetime

from .riot import RiotClient
from .supabase import SupabaseClient
from .transform import summarize_match


def collect_window(
    riot: RiotClient,
    database: SupabaseClient,
    *,
    puuid: str,
    start: datetime,
    end: datetime,
    dry_run: bool = False,
) -> int:
    match_ids = riot.list_match_ids(
        puuid,
        start_time=int(start.timestamp()),
        end_time=int(end.timestamp()),
    )
    rows = [summarize_match(riot.get_match(match_id), puuid) for match_id in match_ids]
    if dry_run:
        return len(rows)
    return database.upsert_matches(rows)

