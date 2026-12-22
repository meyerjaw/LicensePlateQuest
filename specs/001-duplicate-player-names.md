# 001 — Warn about duplicate player names

**Status:** Approved and built 2026-12-22 (`SPEC.md` v1.29)
**Changes:** `SPEC.md` §6 (Onboarding, Players), §10 (Validation), §11 (Known gaps)

## Problem

Add Player and the edit dialog refuse a name another current player already has. The onboarding wizard
has no check, so it creates duplicates without a word. Two such players then can't be edited, not even
to change a color, until one is renamed.

Refusing is also too strict: a family can really have two people with the same name. Finds and trips are
stored by player ID, so duplicates are safe. The only risk is confusing the two on screen.

## Behavior

Duplicate names are allowed everywhere, but saving one asks first. A pop-up titled "Duplicate name" says:

> You already have a player named “Sam”. Are you sure you wish to add a duplicate name?

**Add anyway** saves. **Cancel** closes the pop-up and keeps what was typed.

## In scope

- Add Player (from the roster, New Trip, and Manage Trip), the edit dialog, and the onboarding players
  step.

## Out of scope

- Telling same-named players apart elsewhere, such as in the leaderboard or credit picker. Color does
  that today.
- Merging two players into one.
- Warnings when importing a backup.

## Acceptance criteria

1. On all three screens, saving a name that matches another current player shows the pop-up and saves
   nothing yet. Case and surrounding spaces are ignored.
2. **Add anyway** saves the player.
3. **Cancel**, Back, or tapping outside returns to the screen with the typed name kept.
4. When editing, the pop-up appears only if the name was changed to another player's name. Changing just
   the color of a player who already shares a name saves straight away.
5. Deleted players don't count as duplicates.
6. In onboarding, the check covers the whole roster, including players from before the wizard was
   restarted.
7. A blank name is still refused.

## Data and privacy

No schema, migration, backup, or analytics change. The player table has no uniqueness rule on names.

## Test plan

- **JVM:** ViewModel tests for criteria 1–7 on each screen that applies, and unit tests for the
  shared matching rule in `domain/PlayerNames.kt`, which replaces the old `nameExists` query.
- **Device:** check the pop-up on the three screens, including on top of the edit dialog.
