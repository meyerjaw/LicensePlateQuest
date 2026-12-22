# License Plate Quest — Product Specification

**Project:** License Plate Quest (launcher label "LP Quest")
**Platform:** Android (native, Kotlin + Jetpack Compose)
**Document version:** 1.29
**Status:** MVP shipped; in active post-MVP iteration, not yet released on the Play Store

This document describes how the app behaves **now**. Change it in the same commit as the behavior it
describes. History lives in `CHANGELOG.md`, unscheduled ideas in `BACKLOG.md`, test mechanics in
`TESTING.md`, and the analytics event catalog in `ANALYTICS.md`. Code comments cite section numbers
here ("SPEC §6"), so do not renumber sections.

---

## 1. Vision and Goals

An Android app that lets families play the License Plate Game on road trips: spot license plates from
other vehicles and track which U.S. states you've seen. It is a single-device experience: one phone
is passed around or used by a passenger to log finds for the whole car.

The architecture is deliberately built to grow into a multi-game platform (slug bug, alphabet game,
state trivia, and others) without rework.

### Success criteria

- A family can install the app, create players once, create a trip, and start playing within 60 seconds.
- Marking a found state takes no more than two taps.
- Gameplay works fully offline.
- Trip data persists reliably across app restarts, device reboots, and app updates.
- All 50 U.S. states are supported with full info screens.

---

## 2. Target Users

- **Primary:** Families on road trips, kids through adults.
- **Device user:** Typically a passenger (not the driver). Designed for one-handed use in a moving vehicle.
- **Usability target:** Approachable for ages 7+ with light parental help, with state facts at a
  suitable reading level.
- **Store audience:** Listed for teens and adults, **not** as a child-directed app. The analytics
  design depends on this (see `ANALYTICS.md` and the open question in §11).

---

## 3. Scope

### In scope (shipped)

**Trips**
- Multiple trips, with at most one active at a time; list grouped into Active, In Progress, Completed
- Ordered multi-stop routes (start, optional pit stops, destination)
- Optional end date, overdue flag, and overdue reminders (local notifications)
- Edit a trip after creation, end it manually, delete it

**Playing**
- Tappable, zoomable vector map of the 50 states, plus a searchable, filterable list
- State detail with flag, bird, flower, motto, and fun facts
- Optional credit for each find to one or more players
- Find feedback: map fill animation, confetti, sound, vibration
- Rare-plate, new-to-your-collection, and achievement moments

**Looking back**
- 50/50 celebration, end-of-trip celebration, and read-only trip summary with stats and leaderboard
- Share a trip summary as an image
- Plate Passport: the lifetime collection across all trips
- 22 achievements

**App-wide**
- Player roster with colors
- First-run onboarding wizard
- Settings: theme, vibration, sound, trip reminders, usage data, home location, backup
- Home-screen widget
- Backup export and import to a file

### Out of scope

Not built. Do not add these without a feature spec; some have notes in `BACKLOG.md`.

- Accounts, login, cloud sync, or multi-device play
- Server-sent push notifications
- Regions beyond the 50 states: DC, territories, Canada, Mexico (and the country filter and per-row
  flags in the region picker, which depend on them)
- Other road trip games
- Photo capture
- Device location of any kind (no location permission, GPS auto-end, or location on a find)
- Editing a find beyond who is credited (no note, photo, or time editing)
- Dates or notes on individual stops, and one-way versus round-trip handling
- The route or the journey timeline on the shared image
- Running player scores across trips
- Rarity based on real spotting data

---

## 4. User Stories

### Getting started
- As a new user, I want a short guided setup that I can skip, so I'm not dropped onto an empty screen.
- As someone changing phones, I want to export my data to a file and import it on the new phone.

### Players
- As a parent, I want to create player profiles once so I don't have to re-enter family names every trip.
- As a parent, I want to add, edit, recolor, and delete players from a dedicated screen.
- As a user, I want to add a new player while creating or editing a trip without losing my place.

### Trips
- As a family, I want to create a trip with a name, a route with pit stops, dates, and the players in the car.
- As a user, I want the trip name filled in with something sensible so I can just accept it.
- As a user, I want to see all my trips in one list, grouped by status, and switch between them.
- As a user, I want to fix a trip's details or players after I've started it.
- As a user, I want to end a trip manually, and be reminded if I forget.
- As a user, I want to delete a trip I no longer want, and undo a swipe I didn't mean.

### Gameplay
- As a passenger, I want to tap a state on the map when I see its license plate.
- As a player, I want marking to be one deliberate tap, but unmarking to be confirmed so I don't lose
  progress by accident.
- As a player, I want to be credited for the plates I spot.
- As a player, I want to see fun information about each state.
- As a player, I want to see how many states we've found, and list them by order found or A–Z.
- As a passenger, I want to check progress from my home screen without opening the app.

### Celebrations and collection
- As a family, we want a fun moment each time we find a state, and a bigger one for a rare plate.
- As a family, we want a big celebration when we find all 50, and one when we finish a trip.
- As a family, we want to share how our trip went.
- As a family, we want a lifetime collection and badges to work toward across trips.

---

## 5. Screen Inventory

| # | Screen | Purpose |
|---|--------|---------|
| 1 | Trip List (Trips tab, home) | All trips, grouped by status. Shown when no trip is active, or on Back from the active trip. |
| 2 | Active Trip | Full-screen **Map** and **List** tabs for the active trip. Shown first when a trip is active. |
| 3 | State Detail | State info, player credit, and marking or unmarking. |
| 4 | New Trip | Create a trip. |
| 5 | Players (tab) | The global player roster. |
| 6 | 50/50 Celebration | Shown when the 50th state is found. The trip continues afterward. |
| 7 | Manual-End Celebration | "Made it home!" celebration when a trip is ended in the app. |
| 8 | Manage Trip | Edit an existing trip, including its players. |
| 9 | Trip Summary | Read-only version of the celebration screen for a completed trip. |
| 10 | Passport (tab) | Lifetime collection and achievements. |
| 11 | Settings | Preferences, home location, backup, and restarting the wizard. |
| 12 | Add Player | Create a player; shared by the roster, New Trip, and Manage Trip. |
| 13 | Onboarding | Five-step first-run wizard, shown in place of the app until finished or skipped. |

The home-screen widget (§6) is a launcher surface rather than a screen.

### Navigation

- Bottom navigation has three tabs: **Trips**, **Passport**, **Players**. It is hidden on the Active
  Trip view and on every screen pushed on top of a tab.
- The Trips tab opens the Active Trip view if a trip is active, otherwise the Trip List.
- Tapping an active or in-progress trip makes it active and opens it. Tapping a completed trip opens
  its Trip Summary and does not reactivate it.
- State Detail opens from the map, a List row, or a collected state on the Passport. After marking or
  saving credit, it returns to the previous screen.
- Settings opens from the gear icon on the three tabs.
- The Active Trip overflow menu holds **Manage trip** and **End trip**.
- Finding the 50th state opens the 50/50 Celebration. Ending a trip opens the Manual-End Celebration,
  then returns to the Trip List.
- **Back:** Active Trip → Trip List. Passport or Players → Trips tab. On the Trip List, a second press
  within 3 seconds exits the app (the first press shows a toast).

### Empty states

Trip List and Players show an illustration with the message.

- **Trip List:** "No trips yet — tap + to start your first one."
- **Players:** "Add your first player to get started."
- **Passport:** explains that spotted states are collected there.

---

## 6. Detailed Screen Specs

### Onboarding

- Five steps: **Welcome → Set home → Add players → Create first trip → Ready**. "Skip setup" on Welcome
  ends the wizard; the home, players, and trip steps can each be skipped.
- Shows a progress indicator with an announced "Step X of 5", and Back on every step but Welcome.
- Data is written as the user advances, so leaving early loses nothing.
- Players are optional here. The first trip has two stops, is undated (start date is today), pre-fills
  its origin from home, and includes any players just added.
- The wizard resumes at the same step if the app is killed. It stops appearing once finished or
  skipped; **Restart setup wizard** in Settings shows it again.

### Trip List (Home)

- Sections in order: Active (at most one trip), In Progress, Completed. Empty sections are hidden.
- Each row shows the trip name, a status chip, dates, and X/50 with a progress bar. With an end date
  the row shows the date range; otherwise the start date, plus the duration once the trip has ended.
- **Overdue** badge on trips past their end date that haven't been ended.
- Trips with all 50 states get a gold outline, accent background, and star, whatever their status.
- "+" button creates a trip.
- **Swipe** a row to delete it, with an in-place **Undo** for 3 seconds. **Long-press** to delete
  through a confirmation dialog.

### Active Trip

- **Top bar:** Back, trip name, and the overflow menu (**Manage trip**, **End trip**). End trip asks
  for confirmation, then ends the trip immediately, before the celebration is shown.
- **Tabs:** **Map** and **List**, each with an icon. The last-used tab is remembered.

**Map tab**
- Pinch to zoom, drag to pan, tap a state to open State Detail. Small states have extra tap tolerance.
- Unfound states have a subtle tint and their 2-letter code. Found states have a vivid fill and a check
  mark, so found status never depends on color alone. No two bordering states share a color, in either
  the found or unfound palette.
- The route is drawn as a line through numbered pins, one per stop. Each pin sits at the stop's city
  when the device can look it up, otherwise at the state's visual center.
- An X/50 counter overlays the map. A strip beneath it shows states found, percent complete, last find
  and how long ago, day of trip, and states found today. "Day of trip" counts from when the trip was
  created in the app, not its start date.
- A one-time tip ("Tap a state on the map when you spot its plate!") goes away when dismissed or on the
  first find.

**List tab**
- X/50 count, sort by **Order found** (default, newest first) or **A–Z**, and search by state name.
- Independent **Found** and **Unfound** filters, both on by default and remembered. If a search matches
  states hidden by a filter, a tappable hint offers to show them.
- With "Order found", unfound states follow the found ones alphabetically.
- Rows show the flag, name, spotted date or "Not found yet", the state's map color, a found check, and a
  **Rare** badge where it applies. Unfound rows are dimmed.
- The search clears itself after a find.

**When a state is found**
- Confetti, a chime, and a vibration play. Sound and vibration follow their Settings toggles; sound
  also stays quiet when the phone is on silent or vibrate.
- The state's fill animates on the map. Finds not yet animated wait for the next visit to the Map tab:
  2–5 play as a staggered cascade, and 6 or more play as a fast combo with a "+N states!" banner. Each
  find animates only once.
- **Rare plate:** a gold sparkle, a distinct sound, and a "Rare plate!" message are added.
- **New to the collection:** a short message appears if no other trip has found this state.
- **Achievement unlocked:** a banner with a fanfare. Several unlocks show one at a time.

### State Detail

- Shows the flag, a **Rare find** chip where it applies, state symbols (bird, flower, motto), and fun
  facts. The main action is pinned to the bottom. Found status is always for the **active** trip.
- **Unfound:** "Mark as found" commits at once and returns to the previous screen.
- **Found:** also shows when it was found and on which trip. "Unmark" asks for confirmation first.
- **No active trip:** the action is replaced by "Start or select a trip to mark states."
- **Player credit:** shown when the trip has two or more players; any number can be selected, including
  none. On a found state, changes are saved with the ✓ in the top bar, and leaving with unsaved changes
  asks for confirmation. With one player on the trip, that player is credited automatically and the
  picker is hidden.

### New Trip

- **Stops:** an ordered route with at least two stops. The first is the start and the last is the
  destination. Each needs a city (typed) and a state (region picker). Stops can be added, removed down
  to two, and moved up or down. The first stop pre-fills from the home location if one is set.
- **Trip name:** required. Fills in automatically from the stops and start month until the user edits
  it. Every stop is listed and the last one includes its state, for example
  `Springboro to Louisville to Nashville, TN - May 2026`. With only one stop known it reads
  `Springboro to `.
- **Start date:** defaults to today.
- **End date:** optional. Moving the start date past it pushes the end date forward to match.
- **Players:** at least one, chosen from the roster, with "+ Add new".
- Saving creates the trip, makes it active, and opens it.

The **region picker** is a bottom sheet that searches states by name or abbreviation. It is shared by
New Trip, Manage Trip, Settings, and Onboarding.

### Manage Trip

- Edits the name, stops, dates, and players of an existing trip, with the same fields and validation as
  New Trip. The name is not auto-filled here.
- Nothing is saved until **Save changes**. Leaving with unsaved changes asks for confirmation.
- Removing a player unlinks them from this trip only; they stay in the roster.
- Changing the end date reschedules or cancels the reminder.
- Saving a past end date on a trip that hasn't ended asks whether to **End trip** or **Keep active**.
  "End trip" here saves and ends the trip without showing the celebration.

### Players

- The global roster. Each row shows the player's color, name, number of trips, and last played date.
- "+" opens Add Player. Tapping a row edits the name and color.
- **Duplicate names** are allowed. Saving a name another current player already has opens a pop-up with **Add
  anyway** and **Cancel**, which keeps the typed name. Add Player, the edit dialog, and onboarding all do
  this. Editing asks only if the name was changed.
- Colors come from a fixed palette. A player with no chosen color gets a stable default.
- Swipe to delete, with an in-place **Undo** for 3 seconds and no confirmation dialog. Past trips keep
  the player's name and credits.

### Celebration and Summary

One screen with three modes:

| Mode | Headline | Confetti | Button |
|---|---|---|---|
| 50/50 | "All 50!" | Large, with a fanfare | **Continue** → Active Trip; the trip stays active |
| Manual end | "Made it home!" | Yes | **Done** → Trip List |
| Summary | "Trip summary" | None | **Done** → Trip List |

All modes show, in order (anything without data is left out):

- A one-line recap, the filled map, and **Your journey** (flags in the order found)
- Tiles: states found, trip duration, estimated distance
- Timing: average, longest, and shortest time between finds
- Highlights: first state, last state, busiest day, longest streak (two or more consecutive days with a
  find), furthest state from the trip's first stop, and rarest state
- **Leaderboard:** each player's credited finds, highest first, with a crown for the leader or tied
  leaders, plus a "Family Find" count for uncredited finds
- **Player highlights:** each credited player's count and rare catch; shown only if someone was credited
  with a rare plate

Estimated distance adds up straight lines between state centers in the order found; an info button
explains this. Duration runs from when the trip was created in the app to when it ended.

**Share** sends an image of the trip name, count, map, stats, and an app footer with the date through
the system share sheet. The recap line and journey are not in the image.

### Passport

- "X of 50 states collected" across all trips, a filled lifetime map (display only), achievements, then
  the collected states with their first-spotted date and trip.
- Each state can carry one badge: **Rare**, or otherwise **New!** if it was first found on the active
  trip. Tapping a state opens State Detail.
- **Achievements:** 22 badges for collection milestones, single-trip feats, rare plates, regions, and
  play style. `domain/Achievement.kt` is the definitive list. Locked badges with several steps show
  progress. Tapping a badge shows its description and either the earned date or progress; earned badges
  can be shared as text.
- Achievements are checked after each find and when a trip is ended from the Active Trip screen. Once
  earned, a badge is kept even if the finds behind it are removed.

### Settings

- **Theme:** system default, light, or dark; applies immediately.
- **Vibration**, **Sound**, **Trip reminders**, **Anonymous usage data:** toggles, all on by default.
  Turning on Trip reminders asks for notification permission, and stays off if it is declined.
- **Home location:** a city and state that pre-fill the start of a new trip. Can be cleared.
- **Backup** (below) and **Restart setup wizard**.
- Debug builds only: seed sample data, and wipe all data (confirmed).

### Backup

- **Export** writes all user data and settings to a JSON file at a location the user picks. No storage
  permission is needed.
- **Import** offers two choices:
  - **Replace all** erases current data, then restores the file, including its settings.
  - **Merge** adds the file's records, skipping any that already exist, and keeps this device's settings.
- When merging, an active trip on the device stays active and the file's active trip is added as In
  Progress. If the device has none, the file's active trip becomes the active one.
- A file that can't be read, or that comes from a newer database version, is refused.
- Bundled state data is not exported, because every install has it with the same IDs.

### Overdue Reminders

- Local notifications, sent only for trips with an end date that haven't been ended.
- The first arrives around 10:00 local time the day after the end date. A follow-up arrives three days
  after the end date.
- Tapping the notification makes the trip active and opens it. Buttons: **End trip** ends it directly,
  **Remind later** repeats it in two days, and **Extend** opens Manage Trip.
- If the trip has already ended, tapping the notification opens the app and leaves the active trip alone.
- Moving the end date reschedules reminders; ending or deleting the trip cancels them. The Settings
  toggle is checked when a reminder is due.
- Permission is requested the first time the user picks an end date, after an in-app explanation. "Not
  now" skips the next two prompts. If Android won't ask again, the app offers a link to system settings.

### Home-Screen Widget

- **Small:** X/50 and a progress bar. **Medium:** adds trip name, day of trip, and last find.
  **Large:** adds a small filled map.
- With no active trip, it prompts the user to start one. Tapping it opens the app.
- Refreshes when the app goes to the background, and about every 30 minutes. **Do not** drive it from an
  app-wide observer: Android restarts the app process to update widgets, which re-triggers the observer
  and causes stale counts.

---

## 7. Data Model

Room (SQLite), database version **6**. Entity classes are in `data/local/entity/`, and exported schemas
in `app/schemas/` are the definitive column list.

IDs are UUIDs, except `Achievement`, which uses its catalog ID. Timestamps are UTC ISO 8601.

### Tables

**Player**
- `id`, `name`, `created_at`, `updated_at`
- `color` (nullable) — palette token
- `deleted` — soft-delete flag

**PlateRegion** — bundled reference data; fields in §8
- `id` is derived from the country and region codes, so it is the same on every install
- `plate_image_path` is retained but **unused**; flags resolve from `region_code`

**Trip**
- `id`, `name`, `start_date`, `created_at`, `updated_at`
- `end_date` (nullable) — planned end; drives the overdue flag and reminders
- `status` — `active`, `in_progress`, or `completed`
- `ended_at` (nullable) — when the user ended the trip
- `origin_city`, `origin_region_id`, `destination_city`, `destination_region_id` — older columns kept in
  sync with the first and last stops

**TripStop** — the trip's route
- `id`, `trip_id` (cascade delete), `position` (0-based), `region_id`, `city`

**TripPlayer** — players on a trip
- `id`, `trip_id` (cascade delete), `player_id`, `joined_at`; unique per trip and player

**GameType** — one row today, `license_plate`
- `id`, `code`, `name`, `description`

**GameInstance** — one game within a trip
- `id`, `trip_id` (cascade delete), `game_type_id`, `created_at`
- Every trip gets one automatically. Users never see it; it exists so more games can be added later.

**Spotting** — a found state
- `id`, `game_instance_id` (cascade delete), `plate_region_id`, `timestamp`, `created_at`
- `celebrated_at` (nullable) — null until the map animation has played
- Unused, reserved: `spotter_player_id` (replaced by SpottingPlayer), `note`, `photo_path`, `gps_lat`,
  `gps_lng`

**SpottingPlayer** — players credited with a find
- `id`, `spotting_id` (cascade delete), `player_id`; unique per spotting and player

**Achievement** — earned badges only
- `id` (from the catalog), `earned_at`

**EventLog** — local, append-only history, separate from analytics
- `id`, `event_type`, `payload` (JSON), `timestamp`
- Types: `trip_started`, `trip_ended`, `trip_deleted`, `state_found`, `state_unmarked`, `player_added`,
  `player_deleted`

### Stored outside the database

Settings, interface state (last tab, filters, onboarding progress, dismissed tips), which trips have
shown the 50/50 celebration, reminder history, and the applied state-data version are kept in
SharedPreferences. Of these, only the settings are included in backups.

### Key invariants

- At most one trip is `active`. Activating or creating a trip moves the previous one to `in_progress`.
- A trip becomes `completed` only when the user ends it, never by reaching 50. A completed trip is never
  reactivated.
- A trip has at least two stops, and its origin and destination columns match its first and last stops.
- A state is found at most once per trip.
- Deleting a trip deletes its stops, player links, game, finds, and credits.
- Deleting a player is a soft delete, so trip history and credits survive.

---

## 8. State Info Data (Bundled)

State data ships as `app/src/main/assets/regions/us_states.json` and is loaded into `PlateRegion`.

### Per-state fields

- `country_code` ("US"), `region_code` ("OH"), `name` ("Ohio")
- `bird`, `motto`, `flower`
- `fun_facts` — three short facts per state
- `rarity_score` — 0.0–1.0, hand-tuned
- `center_lat`, `center_lng` — the state's geographic center
- `display_order`
- `additional_info` — reserved, `{}` for now
- `plate_image_path` — unused

Flags are bundled at `assets/flags/<code>.png`, and map shapes at `assets/maps/us_states_paths.json`.

### Rarity

Scores of **0.6 or higher** count as rare: Hawaii (0.95), Alaska (0.88), North Dakota (0.75), Wyoming
(0.72), Vermont (0.65), and South Dakota (0.60). When tuning scores, remember that crossing 0.6 changes
which states get the rare treatment and count toward the rare achievements.

### Versioning

The file has a `data_version`. On start, the app reloads the data if the bundled version is newer than
the last one applied, or if the region table is empty. **Bump `data_version` whenever the content
changes**, or existing installs won't pick it up.

---

## 9. Technical Stack and Architecture

### Stack

- **Language and UI:** Kotlin, Jetpack Compose, Material 3. Min SDK 31. Versions are pinned in
  `gradle/libs.versions.toml`.
- **Persistence:** Room with explicit migrations and no destructive fallback; SharedPreferences for
  settings.
- **Map:** bundled vector paths (geoAlbersUsa) drawn on a Compose canvas, with polygon hit-testing and
  custom pan and zoom.
- **Route pins:** the platform `Geocoder` finds each stop's city, and `AlbersUsaProjection` places it on
  the map.
- **Animation:** confetti and the rare sparkle are plain Compose canvas, with no library.
- **Sound:** short bundled files in `res/raw`, played with `SoundPool`.
- **Background work:** WorkManager for reminders. **Widget:** Jetpack Glance.
- **Theme:** the app's own light and dark palettes; Material You dynamic color is off.
- **Strings:** user-facing text belongs in `res/values/strings.xml`. ViewModels surface typed errors
  rather than display text.

### Architecture

- MVVM. ViewModels expose UI state as `StateFlow`; repositories sit between ViewModels and Room DAOs.
- Business rules live in repositories or in pure functions and types under `domain/`.
- Manual dependency injection through `AppContainer`; no DI framework.
- System dependencies sit behind small interfaces so tests can replace them: `ReminderScheduler`,
  `CelebrationSounds`, `CityLocator`, `Analytics`.
- Bundled reference data is kept strictly separate from user data.

### Data and privacy

- **No accounts and no app backend.** Trips, players, and finds are stored on the device.
- **Android cloud backup is disabled.** Direct device-to-device transfer is allowed.
- Data leaves the device in only these ways:
  - The user shares an image or badge, or exports a backup.
  - Stop cities and states are passed to Android's geocoder to place route pins. It may use the network,
    depending on the device; when it is unavailable, pins fall back to state centers.
  - Usage analytics, through Firebase Analytics, when enabled. **Not currently active**; see §11.
- Analytics are on by default, with an opt-out in Settings that stops both the app's own events and
  Firebase's automatic ones. Events must never include player names, trip names, or cities. Rules and
  the event catalog are in `ANALYTICS.md`.

### Testing & development approach

**This project is built test-first.** New behavior starts with a failing test, then the smallest change
that passes it, then cleanup. `TESTING.md` has the layers, patterns, and commands.

- Domain logic, repositories, and ViewModels are covered by fast JVM tests. Compose UI and database
  migrations are covered by tests that need a device or emulator.
- **Every schema change ships with a bumped `AppDatabase.VERSION`, a `Migration`, the exported schema,
  and a migration test** that proves existing data survives.
- Notification posting, widget rendering, and sound need checking on a device.

### Designed for growth

- UUIDs everywhere, so records can sync later without collisions.
- `PlateRegion` is keyed by country and region code, so new regions are new rows. The map, the 50-state
  total, and achievements still assume the U.S.
- `Trip → GameInstance → Spotting` lets other games be added without reworking trips.

---

## 10. Validation and Edge Cases

**Validation**
- New Trip and Manage Trip require a name, at least two stops that each have a city and state, a start
  date, and at least one player. Any end date must be on or after the start date.
- A player name can't be blank. One that matches another current player, ignoring case and surrounding
  spaces, can be saved after confirming (§6 Players).

**Confirmations**
- Asked before: unmarking a state, ending a trip, deleting a trip by long-press, saving a duplicate
  player name, and discarding unsaved changes to a trip or to player credit.
- Not asked before: marking a state, or deleting by swipe (which has a 3-second undo instead).

**Edge cases**
- **Overdue** is worked out from the end date and status; it is not a stored status.
- The 50/50 celebration appears once per trip. Unmarking and re-finding the 50th state doesn't repeat it.
- Unmarking a state after reaching 50 leaves the trip active.
- Marking an already-found state, or ending an already-ended trip, does nothing.
- If the app closes mid-trip, the active trip is still active on reopening. If it closes during the
  end-of-trip celebration, the trip is still ended.

---

## 11. Open Questions and Known Gaps

### Open questions

- **Audience.** §2 targets ages 7+, while the store listing and analytics assume a teen and adult app.
  Google Play's Families rules may apply if children are part of the audience. Settle this before
  release.
- **Solo trips.** Onboarding can create a trip with no players, but Manage Trip requires at least one, so
  such a trip can't be edited without adding a player. Which rule is intended?
- **Reminder wording.** The permission prompt promises "Just one reminder per trip", but a follow-up is
  also sent.

### Known gaps

Places where the code falls short of this spec, found by reading the code on 2026-12-22. Remove each
one when it is fixed.

- **Analytics send nothing.** The Google Services plugin is no longer applied in `app/build.gradle.kts`;
  it was dropped in merge `f113265`. Without it Firebase isn't configured, and the analytics client does
  nothing.
- **Analytics events missing.** These are in the `ANALYTICS.md` catalog but never sent: `tap_trip_row`,
  `tap_state`, `tap_overflow_menu`, `tap_end_trip`, `tap_achievement`, `trip_completed`, `fifty_reached`.
- **Some text is hard-coded** rather than in `strings.xml`, including the widget and the "Press back
  again to exit" toast.
