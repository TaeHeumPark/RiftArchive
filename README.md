# Rift Archive

Rift Archive is an Android app for browsing a League of Legends player's match
history over longer periods than a typical recent-match screen. A small
collector retrieves matches from Riot's official API, stores compact summaries
in Supabase, and the app keeps an offline Room cache.

## Goals

- Backfill roughly one year of matches for a configured Riot ID
- Fetch the previous day (or a configurable recent window) on a daily schedule
- Browse results, champions, queues, KDA, CS, and trends from Android
- Run on free tiers: Supabase Free, GitHub Actions, and on-device Room
- Keep Riot and Supabase secret keys out of the Android binary and Git history

> Rift Archive is not endorsed by Riot Games and does not reflect the views or
> opinions of Riot Games or anyone officially involved in producing or managing
> Riot Games properties. Riot Games and all associated properties are
> trademarks or registered trademarks of Riot Games, Inc.
