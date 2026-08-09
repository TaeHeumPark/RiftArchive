# Rift Archive

Version 1.0 includes the Android archive, one-year backfill, configurable recent
sync, free-tier database schema, offline cache, and automated verification.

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

## Components

- Android: Kotlin, Jetpack Compose, Room, OkHttp, and offline-first repository
- Collector: Python and Riot Account-v1/Match-v5 APIs
- Database: Supabase Postgres with read-only RLS for mobile clients
- Automation: daily GitHub Actions sync with a 36-hour overlap

## Quick start

1. Create a Supabase project and run "supabase/migrations/001_initial.sql".
2. Copy "collector/.env.example" values into environment variables.
3. Install the collector with "python -m pip install -e collector".
4. Run "rift-check" to validate credentials.
5. Run "rift-backfill --days 365" once.
6. Add the same server values as GitHub Actions secrets for daily sync.
7. Configure the three Android values described in "docs/android-setup.md".
8. Build with "gradlew assembleDebug".

Development Riot keys expire every 24 hours. Register this personal statistics
project for a personal key before relying on unattended daily collection.

Detailed guides:

- Collector and scheduling: docs/collector.md
- Android configuration: docs/android-setup.md
- Security and data flow: docs/architecture.md
- 실제 출시·운영 로드맵 (한국어): docs/release-and-operations-ko.md
