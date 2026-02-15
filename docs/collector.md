# Match collector

The collector is the only component that talks to Riot. API keys are never
shipped in the Android app.

## Initial backfill

1. Create a Riot developer account and obtain a key.
2. Create a Supabase Free project and run "supabase/migrations/001_initial.sql".
3. Copy "collector/.env.example" values into your shell environment.
4. Install with "python -m pip install -e collector".
5. Preview with "rift-backfill --days 365 --dry-run".
6. Store the results with "rift-backfill --days 365".

Match-v5 pages at 100 IDs per request. The backfill keeps requesting pages until
the final short page, then retrieves and upserts each match summary.

## Daily sync

Add the values from ".env.example" as GitHub Actions repository secrets. The
workflow runs daily with a 36-hour overlap. Upserts use the composite match and
player key, so overlap is safe and idempotent.

Development Riot keys expire every 24 hours. Long-running unattended sync
requires a personal key registered for this private/personal statistics use.
