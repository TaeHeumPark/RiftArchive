create table if not exists public.matches (
    match_id text not null,
    player_puuid text not null,
    game_started_at timestamptz not null,
    duration_seconds integer not null check (duration_seconds >= 0),
    queue_id integer not null,
    game_version text not null default '',
    champion_id integer not null,
    champion_name text not null,
    win boolean not null,
    kills integer not null default 0,
    deaths integer not null default 0,
    assists integer not null default 0,
    creep_score integer not null default 0,
    gold_earned integer not null default 0,
    vision_score integer not null default 0,
    synced_at timestamptz not null default now(),
    primary key (match_id, player_puuid)
);

create index if not exists matches_player_started_idx
    on public.matches (player_puuid, game_started_at desc);
create index if not exists matches_player_queue_idx
    on public.matches (player_puuid, queue_id);
create index if not exists matches_player_champion_idx
    on public.matches (player_puuid, champion_id);

alter table public.matches enable row level security;
revoke all on table public.matches from anon, authenticated;
grant select on table public.matches to anon, authenticated;
grant select, insert, update, delete on table public.matches to service_role;

create policy "public can read archived matches"
    on public.matches for select to anon, authenticated using (true);

-- Writes are reserved for the secret key used by the scheduled collector.

create table if not exists public.sync_runs (
    id bigint generated always as identity primary key,
    started_at timestamptz not null default now(),
    finished_at timestamptz,
    window_start timestamptz not null,
    window_end timestamptz not null,
    matches_processed integer,
    status text not null default 'running'
        check (status in ('running', 'succeeded', 'failed')),
    error_message text
);

alter table public.sync_runs enable row level security;
revoke all on table public.sync_runs from anon, authenticated;
grant select, insert, update, delete on table public.sync_runs to service_role;

create or replace view public.player_overview
with (security_invoker = true) as
select
    player_puuid,
    count(*)::integer as match_count,
    count(*) filter (where win)::integer as wins,
    max(game_started_at) as latest_match_at,
    round(avg(kills + assists)::numeric, 2) as average_kill_participation_numerator,
    round(avg(greatest(deaths, 1))::numeric, 2) as average_deaths
from public.matches
group by player_puuid;

grant select on public.player_overview to anon, authenticated;
