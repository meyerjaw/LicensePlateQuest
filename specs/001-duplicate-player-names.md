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

Duplicate names are allowed everywhere. When the typed name matches another current player, a message
appears under the name field:

> You already have a player named “Sam”. Are you sure you wish to add a duplicate name?

It is a hint, not an error: normal supporting-text style, no dialog or extra tap. Saving as usual
is the "yes".

## In scope

- Add Player (from the roster, New Trip, and Manage Trip), the edit dialog, and the onboarding players
  step.

## Out of scope

- Telling same-named players apart elsewhere, such as in the leaderboard or credit picker. Color does
  that today.
- Merging two players into one.
- Warnings when importing a backup.

## Acceptance criteria

1. On all three screens, the hint appears while typing, once the name matches another current player.
   Case and surrounding spaces are ignored.
2. The hint goes away when the name no longer matches.
3. Saving with the hint showing creates or updates the player in one tap.
4. When editing, a player's own name doesn't trigger the hint, but another player with that name does.
5. Deleted players don't trigger the hint.
6. In onboarding, the hint covers the whole roster, including players from before the wizard was
   restarted.
7. A blank name is still refused.
8. Screen readers can read the hint, and it doesn't rely on color alone.

## Data and privacy

No schema, migration, backup, or analytics change. The player table has no uniqueness rule on names.

## Test plan

- **JVM:** ViewModel tests for criteria 1–7 on each screen that applies, and unit tests for the
  shared matching rule in `domain/PlayerNames.kt`, which replaces the old `nameExists` query.
- **Device:** check the hint's look and TalkBack on the three screens.
