# 002 — Allow trips without players

**Status:** Approved and built 2026-12-22 (`SPEC.md` v1.30)
**Changes:** `SPEC.md` §6 (New Trip, Manage Trip, Celebration), §10 (Validation), §11 (Open questions)

## Problem

Onboarding can create a trip with no players, but New Trip and Manage Trip require at least one. So a
trip made in onboarding can't be edited, not even renamed, until a player is added. Crediting a find to
a player is already optional, so there is no reason to require one.

## In scope

- New Trip and Manage Trip save with no players selected.
- The section is labeled "Players (optional)", and its empty text says players can be added later.

## Out of scope

- Any change to how finds are credited, or a separate solo mode.

## Acceptance criteria

1. New Trip creates a trip with no players selected.
2. Manage Trip saves edits to a trip that has no players, and can remove a trip's last player.
3. The other required fields are unchanged: a name, and at least two stops with a city and state.
4. On a trip with no players, finds are saved without credit and State Detail shows no credit picker.
5. The summary of a trip with no players has no leaderboard. "Family Find" is part of the leaderboard, so
   it isn't shown either.
6. Adding players later works, and earlier finds can then be credited if the trip has two or more.

Criteria 4–6 describe what the app already does for trips made in onboarding.

## Data and privacy

No schema, migration, or backup change. The existing `trip_created` event can now report a player count
of 0; no new event or field.

## Test plan

- **JVM:** form validation without players; creating a trip, editing one, and removing the last player.
- **Device:** create a trip with no players, mark a state, end the trip, and check the summary.
