# Architecture

Rift Archive deliberately separates credentials, storage, and presentation.

    Riot Match-v5
          |
          | server-side key
          v
    Python collector ---- GitHub Actions schedule
          |
          | secret key, summary rows only
          v
    Supabase Postgres ---- RLS read-only Data API
          |
          | publishable key
          v
    Android repository ---- Room offline cache ---- Compose UI

The collector resolves a Riot ID to a stable PUUID, pages all match IDs in a
time window, reduces each match to the configured player's summary, and upserts
using the match and player composite key.

The Android app never contacts Riot. It can expose only a publishable Supabase
key because row-level security grants clients select access and reserves every
write operation for the server-side secret key.

Only summary columns are retained, keeping a personal one-year archive far
below the Supabase Free database limit. Room mirrors the latest 400 days so the
history remains useful without a network connection.
