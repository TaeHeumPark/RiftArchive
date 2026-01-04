"""Transform large Riot match payloads into compact app rows."""

from __future__ import annotations

from datetime import datetime, timezone
from typing import Any


def summarize_match(payload: dict[str, Any], player_puuid: str) -> dict[str, Any]:
    metadata = payload["metadata"]
    info = payload["info"]
    participant = next(
        row for row in info["participants"] if row["puuid"] == player_puuid
    )
    started_at = datetime.fromtimestamp(
        int(info["gameStartTimestamp"]) / 1000,
        tz=timezone.utc,
    ).isoformat().replace("+00:00", "Z")
    return {
        "match_id": str(metadata["matchId"]),
        "player_puuid": player_puuid,
        "game_started_at": started_at,
        "duration_seconds": int(info["gameDuration"]),
        "queue_id": int(info["queueId"]),
        "game_version": str(info.get("gameVersion", "")),
        "champion_id": int(participant["championId"]),
        "champion_name": str(participant["championName"]),
        "win": bool(participant["win"]),
        "kills": int(participant.get("kills", 0)),
        "deaths": int(participant.get("deaths", 0)),
        "assists": int(participant.get("assists", 0)),
        "creep_score": int(participant.get("totalMinionsKilled", 0))
        + int(participant.get("neutralMinionsKilled", 0)),
        "gold_earned": int(participant.get("goldEarned", 0)),
        "vision_score": int(participant.get("visionScore", 0)),
    }
