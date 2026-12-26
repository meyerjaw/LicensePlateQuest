# Backlog

Ideas that are not built yet and not scheduled. They are not requirements: a feature needs a spec in
`specs/` before it is built (see `CLAUDE.md`). Remove an entry when it ships; shipped work is recorded in
`CHANGELOG.md`, and bugs and open questions in `SPEC.md` §11.

`[playtest #N]` refers to the note numbers from the 2026-06-02 playtest.

## Before release

- **Play Store preparation.** Release signing, a privacy policy, the Data safety form, and the target
  audience settings. The policy must explain the analytics install ID and that stop cities go to
  Android's geocoder. Settle the questions in `SPEC.md` §11 first.
- **TalkBack and large-font pass.** Check content descriptions, contrast of the map fills and check
  marks, clipping at large font sizes, and touch targets of at least 48dp. Include search-cleared
  announcements, player credit and the leaderboard, color swatches, and swipe-to-undo.
- **Widget check on real devices.** Sizing, and whether the map image stays under Android's size limit
  for widgets.

## Trips

- **Dates and notes on stops.** `[playtest #11]` Arrival and departure dates and notes for each stop.
- **Round-trip or one-way choice.** `[playtest #22]` On New Trip and the onboarding trip step.
- **Dates in the onboarding trip step.** Trips made there are undated; dates are added in Manage Trip.
- **Route and journey on the shared image.** Both appear in the app but not in the image.
- **Save resolved city locations.** Stop cities are looked up again each session; storing the result
  would make pins work offline. Needs a schema change.
- **Start from the current location.** `[playtest #8]` An optional shortcut on New Trip. Needs a location
  permission, which the app deliberately doesn't have (`SPEC.md` §3).
- **Clear a shown reminder when its trip ends.** Ending a trip in the app leaves an already-posted
  notification in the shade.

## Playing

- **Photo capture for a find.** `[2026-06-09]` `Spotting.photo_path` is reserved but always null.
  Let a player attach a photo of the actual plate when marking a state (system camera intent or
  CameraX), stored in **app-private** storage with the path on the spotting; show a thumbnail on
  State Detail and optionally in the shared summary; allow retake/remove. Entirely optional. Privacy
  note: photos may show real plates and faces — keep them local, never uploaded, and exclude from
  any share unless the user opts in.
- **Fun fact on a find.** `[2026-06-09]` Show a short, kid-friendly fact when a state is marked, using
  the bundled state data.
- **Player credit on the map and list.** `[playtest #17]` Small player-color markers on found states, and
  remembering the last selection for quick entry.
- **Dim colors already taken.** `[playtest #19]` In the player color picker.
- **More from the stats strip.** `[playtest #21]` Tap a stat to expand it; add a current leader, or the
  closest unfound state when playing solo.
- **"Welcome back" for old finds.** `[playtest #20]` If finds are still waiting to animate after about a
  day, skip the animation and show "Welcome back · N states added".

## Collection and achievements

- **Bigger moment for a new collection state.** Today it is a short message.
- **Share a badge as an image.** Badges are shared as text.

## Widget

- **Update while visible.** Finds don't reach the widget until the app goes to the background, which shows
  in split screen. Options: an observer active only while the app is in the foreground, or updating when a
  find is saved. Don't bring back the app-wide observer (`SPEC.md` §6).

## Quality and engineering

- **Localization.** Move the remaining hard-coded text to `strings.xml` (`SPEC.md` §11), then add a real
  translation, such as Spanish, and check dates and numbers.
- **Schema cleanup.** Drop the unused `plate_image_path` and `spotter_player_id` columns. Needs a
  migration.
- **Run the device tests automatically.** Pull requests run the unit tests but only compile the UI and
  migration tests, which need an emulator.
- **Dedicated tests for the oldest migrations.** 1→2 and 2→3 are covered only by the full-chain test.

## Larger bets

- **Expand beyond the US 50 — Canada & Mexico.** The schema already keys on `country_code` +
  `region_code` (and `RegionBundleDto`/`RegionDto` carry `country_code`), so adding regions is data,
  not a migration. Canada (13 provinces/territories) and Mexico (32), stored with ISO 3166-2 codes
  (`CA-ON`, `MX-JAL`). `[playtest #7]` **Planned phasing (decided 2026-06-11): A → B, door open to
  C.**
    - **Phase A — endpoints only (small).** CA/MX selectable as trip start/destination/stops; game
      stays "spot the 50 US plates." Work: add CA/MX region rows (code, name, center lat/lng); turn
      on
      the region selector's country-filter chips (the deferred placeholder) + per-row flags; teach
      `RegionSeeder` to load multiple bundles (separate `ca.json`/`mx.json`, each with its own
      `data_version` guard). One wrinkle: the route can't be drawn to a foreign endpoint on the
      US-only
      map — skip the foreign leg or clamp it to the edge (drawing it needs CA/MX geometry).
    - **Phase B — findable as a *bonus* (medium; best fit).** US-50 stays the core goal and the
      50/50
      is unchanged; CA/MX (could also fold in DC/territories) become **bonus catches** that count
      toward
      the Passport and feed the rare-catch system — *without* changing the "X / 50" denominator or
      completion. Leans into the existing rare-plate moments (a Québec/Yukon plate on a US trip is
      genuinely rare). Open sub-question: show bonus regions on the map (needs geometry) or
      list-only.
    - **Phase C — fully first-class (large; future major version).** CA/MX count like US states.
      Ripples:
      rebuild the map asset for a North America projection (replaces `AlbersUsaProjection` + golden
      tests, centroids, four-color map, AK/HI insets, route pins); rework `TOTAL_STATES = 50` and
      the
      50/50 completion + `CelebrationTracker` + achievements (`COLLECT_50`, `reachedFiftyOnATrip`)
      into
      a configurable/per-country goal model (likely a "countries in play" field on a trip → schema
      migration); region-set + adjacency for the geography sweep achievements; ~45 flag assets +
      rarity
      data; and graceful handling where US-specific State Detail fields (bird/motto/flower) don't
      apply.
      *Data layer is already multi-country-ready; the map geometry and the "50" assumption are what
      make
      C big — A and B avoid both.*
  - The region picker's country filter, per-row flags, and "recently used" section belong with this work,
    as do per-country achievements.
- **Additional road-trip games** (slug bug, alphabet game, and others), using the existing
  `GameType` → `GameInstance` → `Spotting` structure, which was designed for this.
- **Online backup and sync** across devices. Needs accounts, which are out of scope today.
- **"What's new" screen** after big updates, possibly reusing the onboarding steps.
