# Changelog

What changed in each version of the app and its spec, newest first. This is history: entries describe
the app **as it was at that version** and may since have been superseded. For current behavior, read
`SPEC.md`.

- **v1.31 (2026-12-26)** — Child-safe analytics that actually send (`specs/003-child-safe-analytics.md`):
  - The Google Services plugin is applied again, so release builds with `google-services.json` send
    events. Builds without the file still work and send nothing, as do debug builds.
  - The audience is now families, including children. The advertising ID, ad attribution, and install
    referrer permissions are removed, and Firebase's advertising features are off.
  - New events: `tap_trip_row`, `tap_state`, `tap_overflow_menu`, `tap_end_trip`, `tap_achievement`,
    `trip_completed`, `fifty_reached`, `onboarding_step`, `backup_exported`, `backup_imported`,
    `widget_added`.
  - The setting is renamed from "Anonymous usage data" to **Share app usage** and explained for parents.
  - `PrivacyManifestTest` fails if a library adds a permission or an advertising setting comes back on.
- **v1.30 (2026-12-22)** — Trips without players, and honest reminder wording:
  - New Trip and Manage Trip no longer require a player, matching onboarding
    (`specs/002-trips-without-players.md`). Trips made in onboarding without players can now be edited.
  - The notification prompt promised one reminder per trip, but a follow-up is also sent. It now says "At
    most two reminders per trip" and mentions the follow-up. Reminder behavior is unchanged.
  - `BACKLOG.md` trimmed to work that is still open; shipped entries are covered by this file.
- **v1.29 (2026-12-22)** — Duplicate player names are allowed after confirming (`specs/001-duplicate-player-names.md`):
  - Add Player and the edit dialog used to refuse a name already in use, while onboarding accepted it
    silently. All three now ask first, with **Add anyway** and **Cancel**.
  - Players who already share a name can now be edited without renaming one of them.
  - The rule is `duplicatePlayerName` in `domain/`; the `nameExists` query was removed. No schema change.
- **v1.28 (2026-12-22)** — Fix: an old reminder could deactivate the current trip:
  - Tapping a reminder for a trip that had since ended moved the active trip to In Progress and activated
    nothing. `TripRepository.setActiveTrip` now ignores completed trips, so the active trip stays active.
  - Covered by a new case in `TripRepositoryTest`. No schema change.
- **v1.27 (2026-12-22)** — Fix: importing a backup could leave two active trips:
  - Merging a backup while both the device and the file had an active trip left both active, so new finds
    could be logged to the wrong one. The device's active trip now stays active and the file's comes in
    as In Progress. A file that itself contains several active trips keeps only one active.
  - Devices already in this state are not repaired automatically. Ending or deleting one of the two active
    trips clears it, as does exporting and re-importing with **Replace all**.
  - Covered by three new cases in `BackupRepositoryTest`. No schema change.
- **v1.26 (2026-12-22)** — Spec reconciled with the shipped app (documentation only):
  - `SPEC.md` §1–10 rewritten to describe current behavior. Everything shipped in v1.1–v1.25 that had
    only been recorded in the change log (Passport, achievements, rare plates, sound, onboarding,
    widget, backup, analytics, recap) is now in the body of the spec.
  - The change log moved out of `SPEC.md` §13 into this file. The finished milestone list (old §11)
    and the resolved build-phase questions (old §12) were dropped; §11 now holds open questions and
    known gaps. §1–10 keep their numbers because code comments cite them.
  - Added `CLAUDE.md` with the working rules for this repo.
  - Records a change that never got its own entry: on 2026-06-24 the **widget refresh** moved from an
    app-scoped observer (described under v1.24) to `MainActivity.onStop` plus the 30-minute periodic
    refresh, because the observer caused stale and off-by-one updates.
- **v1.25 (2026-06-14)** — Local backup (export / import):
  - A **Backup** section in Settings exports all user data to a `.json` file via the Android system
    file picker (Storage Access Framework — no permissions, any local/cloud target) and imports one
    back. Import offers **Replace all** (wipe + restore) or **Merge** (add, skipping ids that already
    exist) in a dialog; Replace is styled destructive and doubles as the confirm. A backup from a
    newer app version is refused.
  - **Scope:** the 9 user-data tables (players, trips, trip_players, trip_stops, game_instances,
    spottings, spotting_players, achievements, event_log) plus settings (theme, home, sound, haptics,
    reminders, analytics consent). Reference data (`plate_region`, `game_type`) is **excluded** — it
    reseeds from bundled assets with deterministic ids (`Ids`), so foreign keys still resolve after a
    restore on any device.
  - **Architecture:** `data/backup/` — serializable DTOs with string ids/dates (decoupled from the
    Room entities), `BackupRepository.export()/import(mode)` over the real DAOs (new bulk
    `getAll()` / `insertAllIgnore()`), and a thin `SettingsViewModel` + SAF layer on top. Round-trip,
    merge-dedupe, and version-guard are unit-tested (`BackupRepositoryTest`). No schema change.
  - Distinct from the planned future **online backup / cloud sync** (still in `BACKLOG.md`).
- **v1.24 (2026-06-11)** — Home-screen widget (Jetpack Glance):
  - A glanceable launcher widget for the active trip, responsive across sizes: **small** shows the
    "X / 50" count + a progress bar; **medium** adds the trip name, day-of-trip, and last find with
    a
    relative "time ago"; **large** adds a **mini filled US map**. No active trip → a "Start a road
    trip" prompt. Tapping anywhere opens the app.
  - Built with `androidx.glance:glance-appwidget` 1.1.1 (`TripWidget` + `TripWidgetReceiver`,
    provider
    XML, manifest entry). Data is loaded fresh per update from the active trip (count, found codes,
    last find name+time, day-of-trip). Glance can't host the in-app Compose `UsMap`, so the map is
    drawn to a `Bitmap` with `android.graphics` (`WidgetMapRenderer`), **reusing the already-parsed
    `UsMapShapes` geometry** (`StateShape.path.asAndroidPath()`) — no second SVG parse.
  - **Refresh:** an app-scoped observer combines `observeActiveTrip()` +
    `observeFoundCodesForActiveTrip()`
    and calls `updateAll()` on any change (instant update on a catch); the provider XML also
    refreshes
    every 30 min so the relative time stays roughly honest. The pure `relativeTimeLabel` is
    unit-tested.
  - Needs an on-device check (widget sizing + the map bitmap can't be verified off-device).
- **v1.23 (2026-06-11)** — First-run onboarding wizard:
  - A skippable, five-step first-run flow — **Welcome → Set home (optional) → Add players → Create
    first trip → Ready** — shown instead of an empty trip list on a fresh install. Each step is its
    own screen with Back, a top progress indicator (dots + an announced "Step X of 5"), and a Skip;
    the Welcome corner "Skip setup" bypasses the whole thing.
  - **Reuses** the shared `RegionPickerField` and `PlayerColorPicker`, and writes through the real
    repositories **as the user advances** (players on add, home on the home step, the trip on the
    trip step) — so bailing out never loses work. Players are optional (zero = solo); the first
    trip's origin pre-fills from the chosen home and auto-includes the added players.
  - **Gating:** a `hasCompletedOnboarding` flag in `UiPreferences`, exposed as an observable
    `onboardingComplete` flow the app root watches to swap between the wizard and the main app. The
    flag flips on completion **or** an explicit skip; the current step is persisted for force-quit
    resume. A **"Restart setup wizard"** row in Settings clears the flag and re-shows the wizard
    immediately. Lands on the active-trip map, where the existing "tap a state" coachmark takes
    over.
  - `OnboardingViewModel` orchestration is unit-tested (step nav, validation gate, completion). No
    schema change. Still open v1.1: optional dates / round-trip toggle in the in-wizard trip step
    (today the trip starts undated; add stops/dates later from Manage trip).
- **v1.22 (2026-06-11)** — Achievements v2: progress, more milestones, detail/share, richer unlock:
  - **Six new badges** (catalog now 22): three geography sweeps (**Great Lakes**, **Deep South**,
    **Mountain West**), **Coast to Coast** (a Pacific- and an Atlantic-coast state), **Night Owl**
    (a find after 9 p.m.), and **Weekend Warrior** (finds on both a Saturday and a Sunday). New
    region sets + the supporting stats (`maxStatesOnATrip`, `latestFindHour`,
    `foundOnSaturday/Sunday`)
    are pure and unit-tested.
  - **Progress model:** each achievement now exposes a pure `progress(stats) → AchievementProgress`
    (current / target); `evaluateAchievements` derives "earned" from it. Locked, multi-step badges
    on
    the Passport show a **progress bar + "3 / 6"** so kids can see how close they are. No schema
    change for any of this (still a read-derive over existing data).
  - **Tap-to-detail + share:** tapping any badge opens a bottom sheet with the full description and
    either the **earned date** or live progress; earned badges get a **Share** button (plain-text
    system share). Backed by a new `AchievementDao.observeEarned()` (ids + `earned_at`).
  - **Richer unlock moment:** the plain toast is replaced by a celebratory **badge-reveal banner**
    (`AchievementUnlockBanner`, a bouncy scale/fade pop-in) on the Active Trip screen, with a
    fanfare
    sound; multiple simultaneous unlocks queue and show one at a time.
  - **Passport perf:** the progress snapshot is computed off the critical render path (it no longer
    gates first paint), and `PassportContent` is now a `LazyColumn` so the map, ~22 badges, and up
    to
    50 state cards compose lazily instead of all at once — fixes the slow Passport open.
  - Still open: a richer (image) share card for a badge, and per-country sweeps once CA/MX land.
- **v1.21 (2026-06-11)** — Recap follow-ups: per-player highlights + longest streak:
  - The end-of-trip recap gains a **"Player highlights"** section — each credited player (color
    dot +
    name) with their plate count and a **✦ <state>** flourish for anyone who caught a rare plate.
    The section only appears when **at least one player caught a rare plate** (otherwise it's just a
    duplicate of the leaderboard). Also a **"Longest streak"** stat (the longest run of consecutive
    days with a find).
  - Backed by `CelebrationStats.playerHighlights` + `longestStreakText`
    (`SpottingPlayerDao.creditedFindsForGame` for per-player finds/rarity; pure, unit-tested
    `longestConsecutiveDayStreak`). Repo tests added. No schema change.
  - Still open on the recap: folding the journey/route into the shared summary image.
- **v1.20 (2026-06-11)** — Distinct rare-plate animation:
  - Catching a rare plate now fires a bold gold **`RareSparkle`** overlay — a bright central glow, a
    gold ring bursting outward, a large 8-point "hero" star that pops in with overshoot and lingers,
    and a scatter of twinkling stars drifting up and out — layered over the usual find confetti so a
    rare catch reads as clearly *more*. Pure Compose Canvas (no dependencies), trigger-keyed like
    `Confetti`, fired from the same rare-find event as the rare sound + badge.
  - This completes the rare-plate moment (badge + sound + animation + the `rare_catch` achievement).
- **v1.19 (2026-06-11)** — Celebration sound (the deferred MVP item):
  - A short **chime** now plays on each find and an **ascending fanfare** on the 50/50 win, finally
    completing the celebration (firework + haptics + sound). The two sounds are **synthesized**
    (procedurally generated bell-ish tones) and bundled in `res/raw` (`sfx_find.wav`,
    `sfx_fifty.wav`), so they're swappable without code changes.
  - Played through a `CelebrationSounds` seam (`SoundPoolCelebrationSounds`, media stream) that
    **self-gates** on a new **Sound** setting, the device ringer (silent/vibrate → quiet), and media
    volume. Wired to the per-find confetti event and the FIFTY_FIFTY celebration in
    `ActiveTripScreen`.
  - New `SettingsRepository.soundEnabled` (default on) + a **Sound** toggle in Settings (mirrors the
    vibration toggle). Repo test added. No schema change.
  - A distinct **rare-plate sound** (a sparkly twinkle, `sfx_rare.wav`) layers over the find chime
    on
    a rare catch (`CelebrationSounds.playRare()`, fired from the rare-find event). Also fixed a
    latent
    `RegionSeeder` bug surfaced by the seeder test: re-seed when the data-version flag is current
    but
    the region table is empty (flag/table divergence), via a new `PlateRegionDao.count()`.
- **v1.18 (2026-06-10)** — Deferred-find celebration: cascade + combo (playtest #20 follow-up):
  - A batch of queued finds no longer all flash at once on the next map visit. **2–5** finds now
    play as a **staggered cascade** (a spatial top-left→bottom-right sweep), and **6+** play as a
    fast **combo** with a brief **"+N states!"** overlay banner over the map. A single find is
    unchanged.
  - Timing/thresholds live in a pure, unit-tested `celebrationTiming(count)` (`CelebrationTiming`:
    stagger, fill duration, combo flag) so the feel is tunable without touching the renderer;
    `UsMap`
    drives one master clock and computes each state's own fill progress from its cascade slot. No
    schema change; no new gameplay data.
  - Still open (the remaining #20 piece): the cross-restart "Welcome back · N states added" toast
    for
    finds queued in a previous session, with a ~24h silent expiry.
- **v1.17 (2026-06-10)** — Real city pins on the route (playtest #11 follow-up):
  - The active-trip map route now pins each stop at its **actual city** rather than the state's
    center. Two new pieces: a pure **`AlbersUsaProjection`** that reimplements the bundled map's
    `geoAlbersUsa` composite (lower-48 Albers + Alaska/Hawaii insets) and the asset's crop shift, so
    a latitude/longitude lands in the same viewBox space as the bundled centroids; and a
    **`CityLocator`** seam (`AndroidCityLocator` over the platform `Geocoder`, run on IO, degrading
    to null when no backend is present). The Active Trip ViewModel geocodes each stop's city,
    projects it, and exposes per-stop points (`routeCityPoints`, parallel to `routeStops`); the map
    pins the city when resolved and **falls back to the state center** otherwise. Results are cached
    per city; no schema change.
  - The projection was **validated offline** against the bundled geometry (a spread of known cities
    each projects inside the correct state polygon) and is unit-tested with golden values; a
    ViewModel test covers geocode → project → pin with state-center fallback.
  - Still open: persisting resolved coordinates on the stop (currently re-geocoded per session), and
    drawing the route on the summary/shared image.
- **v1.16 (2026-06-10)** — Richer debug sample data (dev-only, no release impact):
    - The debug "Seed sample data" action (Settings → Developer, `BuildConfig.DEBUG` only) now
      builds a
      full, varied dataset via a new `SampleDataSeeder`: a **6-player** roster with distinct colors;
      **3 completed** trips (one a full **50/50** cross-country sweep — completed-map styling + a
      filled
      Passport); **2 in-progress** trips (one **overdue**); and the **active** multi-stop trip. Each
      trip has its own finds with mixed single / multi-player / unattributed credit and **back-dated
      **
      dates + timestamps, so durations, date ranges, Passport first-spotted dates, and the recap all
      read like real history. Achievements are pre-evaluated so earned badges show immediately.
    - Built on the real repositories (create/mark/end), with direct DAO writes only to back-date
      timestamps the public API stamps as "now" (`SpottingDao.backdateSpotting`).
      `SettingsViewModel`
      now delegates seeding to `SampleDataSeeder`. Robolectric-tested. No schema change.
    - Added a separate **"Wipe all data"** developer action (confirmed, destructive-styled) that
      erases
      all trips, players, achievements, and the event log — keeping the bundled regions so the app
      still works — for a clean slate between test runs (`SampleDataSeeder.wipeAllData()` via
      FK-cascading
      `deleteAll()` DAO methods, in a transaction). Also tested.
- **v1.15 (2026-06-10)** — "New for your collection!" at-catch flourish (Passport follow-up):
  - Catching a state that's **brand-new to the lifetime collection** (no other trip has ever spotted
    it) now fires a gentle, non-blocking toast — "✨ <State> — new for your collection!" — alongside
    the usual find confetti. It's purely additive (a short toast), so it doesn't interrupt the
    marking flow.
  - Backed by `SpottingRepository.isNewToCollection(code)` (`SpottingDao.countOtherTripsWithRegion`
    == 0). The Active Trip ViewModel detects newly-found codes and routes them through a dedicated
    off-pipeline collector (like the achievement check) that runs the DB lookup and emits
    `newCollectionEvents`. No schema change.
  - Tested: a repository test (first-ever catch true; repeat on a later trip false) and a ViewModel
    test (a first catch emits the flourish).
  - Complements the Passport's existing **New!** badge on states first caught on the active trip.
- **v1.14 (2026-06-09)** — Test-stability hardening (no user-facing change):
  - **Notification primer is now context-tolerant:** `rememberNotificationPermissionPrimer()`
    resolves its prefs via a safe cast and **no-ops when the host isn't `LicensePlateQuestApp`** (
    e.g.
    an isolated Compose UI test, or any half-initialized state) instead of crashing composition.
    This
    keeps `NewTripScreen` / Manage trip / Settings renderable in tests without full app startup.
  - **Achievement re-evaluation decoupled from the find pipeline:** on a find the Active Trip
    ViewModel now only signals a **conflated channel**; a single dedicated collector runs
    `evaluateAndPersist()` off the reactive `foundCodes` path, **non-overlapping** and wrapped in
    try/catch, so achievement bookkeeping (and its background DB work) can never run inline within
    or
    disturb the state pipeline. Fixes flaky `ActiveTripViewModelTest` behavior.
  - *(Ops note: a corrupt local git index — `bad index file sha1 signature` — was producing phantom
    "modified" entries and unreliable diffs; rebuilt via `rm .git/index && git reset`, which leaves
    working files untouched.)*
- **v1.13 (2026-06-09)** — Richer end-of-trip recap (v1):
  - The celebration/summary screen now opens with a **one-line narrative recap** ("You spotted N
    states over <duration>, covering ~<distance>"), shows a **"Your journey"** timeline (a scrolling
    row of flag chips in the order states were found), and adds a **busiest day** highlight to the
    stats. All derived from existing spottings — `CelebrationStats` gains `timeline` +
    `busiestDayText` (computed in `CelebrationRepository`; repo test). The journey is on-screen only
    (kept out of the shared image to bound its height); the busiest-day stat appears in both.
  - **Still open (backlog):** per-player highlights, a biggest single-day streak, and folding the
    journey into the shared image.
- **v1.12 (2026-06-09)** — Achievements (v1):
  - A **16-achievement** catalog earned from existing data: collection milestones (first plate,
    10/25/40/50 lifetime), single-trip feats (first trip, 50/50, 10-in-a-day), rarity (rare catch,
    treasure hunter), geography sweeps (New England / West Coast / Four Corners / "good neighbors" —
    a 5-state connected cluster via the state-adjacency graph), and social/time (team effort, early
    bird). Each is a **pure, unit-tested predicate** over an `AchievementStats` snapshot; titles and
    icons live in the UI layer so the catalog stays Android-free.
  - **Schema:** a new `achievement` table (id + earnedAt); DB bumped to **v6** with a v5→v6
    migration
    test. `AchievementRepository` builds the stats snapshot from spottings/trips, evaluates the
    catalog, and persists newly-earned (earned-once) — no new writes to gameplay tables.
  - **Surfacing:** re-evaluated on each find and on trip-end; newly-unlocked ones fire an
    **"Achievement unlocked"** toast, and the **Passport** gains an **Achievements section** (earned
    vs locked badges with an earned/total count). The state-adjacency data moved to the domain layer
    (`STATE_ADJACENCY`) so achievements and the map test share it.
  - **Still open (backlog):** per-achievement detail/share, more milestones, and a richer unlock
    animation.
- **v1.11 (2026-06-09)** — Rare-plate moments (v1):
  - The bundled `rarity_score` now earns a little fanfare. A pure `isRarePlate(score)` (threshold
    0.6 → ~6 states: HI, AK, ND, WY, VT, SD) drives a **Rare** badge on the Active Trip list and
    Passport rows, a **✦ Rare find** chip on State Detail, and a **"Rare plate!"** toast the moment
    a
    rare plate is spotted. No schema change; classifier unit-tested.
  - **Still open (backlog):** a richer rare flourish (distinct animation/sound) and feeding a
    rare-catch achievement.
- **v1.10 (2026-06-09)** — Richer state rows + summary stats:
  - **Collectible state cards:** the Active Trip **List** rows and the **Passport** collection now
    use a shared `StateCard` — flag, bold name, a subtitle (spotted/first-spotted date or "Not found
    yet"), a colored accent stripe in the state's **map color**, and a found check badge (unfound
    states dimmed). The per-state hue is exposed via `stateAccentColor(code)` so lists echo the map.
  - **Summary stat tiles:** the celebration/summary screen leads with a row of **stat tiles** (
    icon +
    big value + label) for the headline numbers — states found, duration, and estimated distance —
    above the detail rows.
- **v1.9 (2026-06-09)** — Lifetime Plate Passport (v1):
  - A new **Passport** bottom tab (third top-level destination) holding the family's **cross-trip
    collection**: a filled **lifetime map**, an all-time **"X of 50 collected"** counter (with an
    "N to go" line), and the collected states listed with their **first-spotted dates** (friendly
    empty state until the first catch). Read-only.
  - Backed by `SpottingRepository.observeLifetimeStates()` → `SpottingDao.observeLifetimeFound`
    (DISTINCT region across **all** trips' spottings, earliest timestamp via `MIN`). **No schema
    change** — it's a new read over existing data. Repository + ViewModel tests added.
  - **Passport follow-ups (2026-06-09):** each collected state now shows **which trip first caught
    it** ("First spotted <date> · <trip>"), states first caught on the **current active trip** get a
    **New!** badge, and tapping a collected state opens its **State Detail**.
  - **Still open (backlog):** an at-catch "new for your collection!" flourish on the map/celebration
    the moment a brand-new lifetime state is marked.
- **v1.8 (2026-06-09)** — List filters, onboarding hint, and notification priming:
  - **Independent List filters:** the List tab now has separate **Found** and **Unfound** section
    toggles (both on by default, remembered via `UiPreferences`) in place of the single "show
    unfound" switch — so the list shows all states by default. When a search matches a state in a
    switched-off section, a **tappable hint** offers to reveal it.
  - **First-run map hint:** a one-time, dismissible tip on the active-trip map ("Tap a state when
    you spot its plate"), persisted in `UiPreferences` and auto-retired on the first find.
  - **Pre-permission priming for notifications:** before Android's `POST_NOTIFICATIONS` dialog we
    show a friendly in-app rationale (graphic + benefit points), and once permanently denied a
    "turn it on in Settings" deep-link variant. Reusable `rememberNotificationPermissionPrimer()`
    with a pure, unit-tested decision (`notificationPrimerAction` / `resolveSnooze`). Triggers on
    the first end-date set (New Trip + Manage trip) and on the Settings **Trip reminders** toggle
    (which now reflects the real permission outcome — declining leaves it off). "Not now" snoozes
    the primer for the next 2 end-date picks.
  - **Find-animation polish:** slower fill sweep (850 ms) and a fix so a find marked in State
    Detail animates after the return transition instead of behind it.
  - **Debug seed hardening:** the debug "Seed sample data" action ensures regions are seeded first
    (no more silent no-op on a fresh install) and always reports a detailed result.
  - **Still deferred:** the richer #20 batch; celebration sound; per-stop dates/notes; route on the
    summary/shared image; actual city pins; plus the newer ideas captured in `BACKLOG.md` (lifetime
    Plate Passport, achievements, rare-plate moments, photo capture, widget, recap, export/import).
- **v1.7 (2026-06-08)** — UX & polish round:
  - **Deferred find animation (#20):** a find marked **off the map** (from the list or State Detail)
    no longer misses its fill sweep — it's queued and plays on the **next map visit**. Backed by a
    new nullable `Spotting.celebrated_at`; the map animates the pending finds, then stamps them
    celebrated (so they never replay), and on-map finds animate immediately through the same path.
    *Schema: `spotting.celebrated_at`; DB bumped to **v5** (with a v4→v5 migration test).*
  - **Four-color base map (#6):** the **unfound** base is now a subtle 4-colored mosaic (a gentle
    tint over the themed neutral) instead of flat gray — no two neighbors share a tint.
    Color/adjacency data moved to a pure, unit-tested `StateColorData` (a test proves both the found
    mosaic and the base are conflict-free).
  - **Empty-state illustration:** the Trips and Players empty screens show a friendly camper-van
    illustration instead of a plain icon.
  - **Tap targets:** the map's `hitTest` gains a small nearest-anchor tolerance so tiny northeastern
    states are easier to tap (AK/HI placement verified — no change needed).
  - **Still deferred:** the richer #20 batch (staggered cascade, "+N states" combo overlay,
    cross-restart toast); celebration sound; pre-permission priming; first-run onboarding; one-way
    trips (#22).
- **v1.6 (2026-06-08)** — Multi-leg trips + a migration-test safety net:
  - **Pit stops / multi-leg trips (#11):** a trip is now an ordered list of **stops** (first = start, last = destination, optional pit stops between). New Trip and Manage trip add/remove/reorder stops (up/down); the name auto-prefill spans N stops. The active-trip **map draws the route** as a connecting line with numbered pins at each stop's visual center. Plate counting stays global to the trip. *Schema: new `trip_stop` table; DB bumped to **v4**. The repository writes ordered stops and keeps the legacy `origin_*`/`destination_*` columns in sync with the first/last stop, so existing stats and name prefill are untouched. Built test-first across the data, repository, and ViewModel layers.*
  - **Database migration tests (new discipline):** added `androidx.room:room-testing` and instrumented `MigrationTestHelper` tests (exported schemas wired into androidTest assets). They prove the v3→v4 migration preserves trip data and validate the full 1→2→3→4 chain against the schemas. **Going forward every migration ships with a test** (see §9). This was prompted by a dev-environment data wipe that an automated migration test would have caught.
  - **Still deferred:** per-stop arrival/departure dates + notes; route on the summary/shared image; **actual city pins** for the route (pins currently sit at the stop state's center, not the city — see backlog); one-way trips (#22); celebration sound; pre-permission priming.
- **v1.5 (2026-06-05)** — Post-MVP feature drop + a shift to test-driven development:
  - **Trip end dates (#12):** trips carry an optional end date (end ≥ start). The trip list shows the date range and an **Overdue** badge (past end, not completed — a derived flag, not a stored status). *Schema: `Trip.end_date`; DB bumped to **v3**.*
  - **Overdue-trip reminders (#13):** local notifications via **WorkManager**, fired ~1 day after the end date with a **+3-day follow-up**, one-nudge-per-end-date dedup, and a **"Trip reminders" Settings toggle**. `POST_NOTIFICATIONS` is requested contextually the first time an end date is set. The notification has **End trip / Remind later / Extend** action buttons (a `BroadcastReceiver` handles End/Remind; Extend deep-links into Manage trip); tapping the body opens the trip. The `ReminderScheduler` is an interface (impl `WorkManagerReminderScheduler`) so it's fakeable in tests.
  - **Manage trip / edit trip (#14):** a single edit screen (from the Active Trip overflow) for name, dates, origin/destination, and players, prefilled and **committed on Save** with an unsaved-changes warning. It **replaces the standalone Manage Players screen** (player editing is now a section, reconciled as a diff on save). Saving a **past end date** prompts "end now, or keep active?". Date edits reschedule/cancel the reminder.
  - **Shared region picker (#7):** the clunky origin/destination **State dropdowns** are replaced by a reusable searchable **bottom-sheet** picker (search by name/abbreviation, exclude-the-other-endpoint), now used on New Trip, Manage trip, and the Settings home dialog. Country-filter chips, per-row flags, and a recently-used section are deferred until multi-country data exists.
  - **Toolchain upgrade (via the IDE):** AGP 9.1, Gradle 9.5, Kotlin 2.1, Compose BOM 2026.05, and other AndroidX bumps; Java 17 toolchain. Kotlin-coupled libraries (coroutines 1.10.2, serialization 1.8.0) pinned to the Kotlin 2.1 line.
  - **Testing & TDD (new discipline):** introduced a **Robolectric**-based JVM test suite plus initial **Compose UI** tests, and adopted **test-first development** going forward (see the new §9 "Testing & development approach" and `TESTING.md`). Baseline coverage spans the trip lifecycle invariants, spotting/attribution, the 50/50-once rule, players, settings, and the edit flow. Extracted the `ReminderScheduler` interface seam to make trip logic testable without WorkManager.
  - **Still deferred:** celebration sound; pre-permission priming for notifications; multi-leg pit stops (#11); one-way trips (#22); deferred-celebration animation queue (#20); broader polish (empty states, completed-trip styling, onboarding); expanding beyond the US 50.
- **v1.4 (2026-06-04)** — Large feature drop from a round of play-testing (items tagged with their playtest-note number where applicable):
  - **Per-player attribution (flagship).** Players now have a **color** (curated palette, chosen on add/edit, shown as roster dots and colored chips). A find can be credited to **one or more players** via a multi-select on State Detail (shown for 2+ player trips; a solo trip auto-credits its one player; edits are committed via a top-bar ✓, with a discard-changes warning on back). The summary gained a **leaderboard**: each player's credited-plate count, sorted, with a 👑 crown for the (possibly tied) lead, plus a **"Family Find"** line for unattributed plates. *Schema: added `Player.color` and a new `SpottingPlayer` junction; DB bumped to **v2** with the first Room migration.*
  - **Settings screen** (reached from a top-right gear on the Trip List and Players top bars): **theme** (Light / Dark / System, applied live) and a **vibration** toggle (gates the per-find haptic), backed by a reactive `SettingsRepository` (SharedPreferences). Moved from out-of-scope to in-scope (sound toggle still deferred with the celebration sound).
  - **Default home location** (#8): set a home city + state in Settings; the New Trip "From" field pre-fills from it (a suggestion — editable, and clearing doesn't re-populate).
  - **Share a finished trip** (#4): exports a long-screenshot image of the summary (filled map + stats) with an app-icon + name + date watermark, via the system share sheet (FileProvider). Moved from out-of-scope to in-scope.
  - **Filled summary map** (#3): the colorful filled-in US map is now the hero on the celebration/summary screen (and in the shared image), via a non-interactive map mode.
  - **Map polish:** marks/labels sit at each state's **visual center** (pole of inaccessibility, #5); **2-letter abbreviations** show on unfound states (#10); found-state colors are **graph-colored so no two bordering states share a color** while keeping the vibrant mosaic (#6).
  - **Map stats strip** (#21): a tight row of at-a-glance cards under the map (found X/50, percent, last find + how long ago, day of trip, found today).
  - **Quick wins:** an **X/50 counter** on the map tab (#2); **Map/List tab icons** (#23); the list **search clears after a find** (#1); persistent **clear (✕)** controls on the New Trip From/To and trip-name fields (#9); **swipe-to-delete with an in-place 3-second undo** on both the Trip List (#15) and Player roster (#16) via a shared component.
  - **New Trip form:** From/To moved above the trip-name field; the auto-filled name now reads `<From City> to <Dest City>, <ST> - <Month Year>` (includes the destination state; dash before the date) and stays open as `<From City> to ` until a destination is filled.
  - **Bug fixes:** ending a trip now **persists on confirm** (survives app close before the summary's Done; `endTrip` made idempotent); trip **duration measures from the actual "Start trip" tap** (`createdAt`) rather than the start date's midnight; fixed a one-frame **bottom-nav flash** when leaving State Detail.
  - **Still deferred:** trip end dates (#12) and overdue-trip reminders (#13); the full-screen multi-country region selector (#7); multi-leg pit stops (#11); the celebration sound.
- **v1.3 (2026-06-01)** — Visual refresh + full string externalization:
  - New **"sunny road-trip" theme** (sky blue / grass green / sunny orange / coral on warm-cream neutrals), light and dark; Material You **dynamic color disabled** so the brand palette is consistent; rounder corner shapes; warm launch window background.
  - **All user-facing strings externalized** to `res/values/strings.xml` and read via `stringResource` / `Context.getString` (i18n-ready). ViewModel validation now exposes a typed `PlayerNameError` (BLANK / DUPLICATE) that screens resolve to resources; no display strings remain in ViewModels.
- **v1.2 (2026-06-01)** — Active Trip View reworked into a **standalone tabbed screen**:
  - The bottom-sheet found-states list was **removed**; its content now lives in a dedicated **List** top tab, alongside a **Map** top tab.
  - The top-left "all trips" icon was replaced with a **Back** button (returns to the Trip List).
  - The selected tab (Map vs List) is **remembered across sessions** via a new `UiPreferences` (SharedPreferences) store, restored when re-entering a trip.
- **v1.1 (2026-06-01)** — Synced spec to the as-built app after a round of post-MVP polish:
  - State **flags** replace license-plate images everywhere; `plate_image_path` retained but unused (flag path derived from `region_code` → `flags/<code>.png`).
  - **Active Trip View** is now full-screen (bottom nav hidden); found-states sheet gained a **search box**, a **"show unfound states"** toggle, and a collapsed pull-up-handle-only peek.
  - Map found-state fill is now a **multi-color per-state palette** (was a single color).
  - Per-state celebration is a **custom pure-Compose firework** (was planned `konfetti`); **celebration sound deferred** (haptics used for now).
  - **State Detail**: primary action **pinned to the bottom**; marking commits **immediately** on tap, only unmarking is confirmed (was: both confirmed).
  - New **Manage Trip Players** screen (Active Trip overflow menu): add existing roster members, create-and-add new players, and remove players from the trip. "Removing a player from a trip after it starts" moved from out-of-scope to in-scope.
  - **Back navigation** clarified: map→Trip List, Players tab→Trips tab, Trip List double-back-to-exit.
  - **Branding**: custom app icon (white background stripped to transparent) and a short launcher label **"LP Quest"** while the full app name stays "License Plate Quest".
  - Architecture notes: manual DI via `AppContainer`; map uses bundled vector path data with `Path`/`Region` hit-testing and custom gesture pan/zoom.
  - Resolved several §12 build-phase open questions (see inline strikethroughs).
- **v1.0** — Initial MVP spec compiled from planning conversation.
