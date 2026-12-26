# 003 — Child-safe analytics

**Status:** Approved and built 2026-12-26 (`SPEC.md` v1.31)
**Changes:** `SPEC.md` §2 (Users), §6 (Settings), §9 (Privacy), §11; `ANALYTICS.md`

## Problem

The owner wants to learn how the app is used. Three things stand in the way:

- Firebase isn't set up in the build, so no events are sent.
- Seven planned events were never added.
- The design assumes teens and adults, but children will use the app too. Firebase currently brings in
  advertising ID and ad attribution permissions.

## In scope

**Make it work**
- Apply the Google Services plugin again. Builds without `google-services.json`, such as the automatic
  checks, must still succeed and simply send nothing.
- Keep test builds out of the real numbers: only release builds send events, unless a developer turns
  sending on for a debug build.

**Make it child-safe**
- Remove the advertising ID, ad attribution, and install referrer permissions.
- Turn off collection of the advertising ID, ad personalization, and ad storage.
- Never set a user ID, and never record anything about an individual player.
- Firebase must not collect anything before the saved setting has been read.
- Keep the switch in Settings, on by default, and explain it in plain words for parents.

**Track more**

| Event | Details sent | Question it answers |
|---|---|---|
| `tap_trip_row` | trip status | Do people reopen old trips? |
| `tap_state` | map or list, state code | Which view do people use? |
| `tap_overflow_menu`, `tap_end_trip` | none | Can people find how to end a trip? |
| `tap_achievement` | achievement | Do achievements matter to people? |
| `trip_completed` | states found, length in days | How far do families get? |
| `fifty_reached` | none | Does anyone find all 50? |
| `onboarding_step` (new) | step number | Where do people drop out of setup? |
| `backup_exported`, `backup_imported` (new) | success or failure | Is backup used, and does it work? |
| `widget_added` (new) | none; first widget only | Is the widget worth more work? |

The events already in the code stay as they are.

## Out of scope

- Ads, crash reporting, or any other new library.
- Player names, trip names, cities, plate numbers, or location in any event.
- The privacy policy and Play Console forms. They are separate work, but **the app must not be released
  with analytics on until they are done**.

## Acceptance criteria

1. With `google-services.json` present, a release build sends events. Without it, the app builds and runs
   and sends nothing.
2. The built app doesn't request the advertising ID, ad attribution, or install referrer permission. A
   pull request fails its automatic checks if one returns.
3. The built app has advertising ID collection, ad personalization, and ad storage turned off, and an
   automatic check confirms it.
4. With the switch off, nothing is sent, including Firebase's automatic events and anything at startup.
5. Every event in the table is sent once per action, with only the details listed.
6. No event contains a player name, trip name, or city.
7. Debug builds send nothing by default.
8. The spec describes the audience as families, including children.

## Data and privacy

No schema change. Firebase gives each install its own ID. That ID can count as a child's personal
information under the U.S. children's privacy rule (COPPA). The rule has an exception for running and
improving the app's own service, without parental consent, if:

- no other personal information is collected with it,
- it isn't used to contact anyone or build a profile, and
- the privacy policy says what it is used for and how misuse is prevented.

This design is meant to fit that exception. It isn't legal advice.

## To confirm before release

- **Google's own terms.** Whether Google's Analytics terms allow use in an app whose audience includes
  children, and with which settings. No clear statement was found while writing this. If they don't,
  keep the events and switch provider; only the Firebase client would change.
- **Target ages in Play Console.** Google Play is stricter about libraries in apps meant only for
  children than in apps for children and adults. This spec assumes the second.
- **Where the app is offered.** This spec assumes the U.S. only. Other countries, especially in Europe,
  may need consent before anything is collected.

## Changed while building

The draft also turned off collection of the Android device ID. The Firebase version in use (23.2.0) has no
such setting, and its code doesn't read that ID, so there was nothing to turn off.

## Test plan

- **JVM:** one test per new event; nothing sent when the switch is off; permission and settings checks,
  first shown to fail against the current app.
- **Automatic checks:** build without `google-services.json`.
- **Device:** events appear in Firebase's live view, and stop when the switch is turned off.
