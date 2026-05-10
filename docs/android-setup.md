# Android setup

The app reads only compact match summaries from Supabase and mirrors them to an
on-device Room database.

Add these values to the user Gradle properties file or environment before
building:

- SUPABASE_URL: project URL
- SUPABASE_PUBLISHABLE_KEY: client-safe publishable key
- DEFAULT_PLAYER_PUUID: PUUID returned by the collector account lookup

Do not use SUPABASE_SECRET_KEY or RIOT_API_KEY in the Android configuration.
Those values belong only in the collector environment and GitHub Actions
secrets.

Build and test with:

    gradlew testDebugUnitTest
    gradlew assembleDebug
