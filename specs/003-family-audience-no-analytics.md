# 003 — Family audience, no analytics

**Status:** Approved and built 2026-12-22 (`SPEC.md` v1.31)
**Changes:** `SPEC.md` §2 (Users), §3 (Scope), §6 (Settings, Backup), §9 (Privacy), §11; retires `ANALYTICS.md`

## Problem

The app is for families, children included (decided 2026-12-22). The analytics design assumed teens and
adults only, and said to revisit everything if that changed.

Analytics sends nothing today, but the Firebase library is still in the app. It adds advertising ID and
ad attribution permissions, which a children's app shouldn't have, and the Settings screen offers a
"usage data" switch that does nothing.

## In scope

- Remove the Firebase library, the Google Services plugin entry, and all analytics code and events.
- Remove **Anonymous usage data** from Settings and from new backups.
- Delete `ANALYTICS.md`, and update the documents that refer to it.
- Update the audience in `SPEC.md` to families with children of all ages, and resolve the open question.
- An automatic check that the built app requests no advertising or internet permission.

## Out of scope

- The privacy policy, Data safety form, and Play Console audience settings. These come next, and need
  the owner.
- Looking up stop cities through Android's geocoder. It stays as it is, and the privacy policy must
  mention it.
- Crash reporting. Google Play already provides basic crash reports without a library.

## Acceptance criteria

1. The built app contains no Firebase or Google analytics library.
2. The built app doesn't request the advertising ID, ad attribution, install referrer, or internet
   permission. Reminders, the widget, and route pins still work.
3. Settings no longer shows **Anonymous usage data**, and the saved preference is removed on update.
4. Backups made by earlier versions, which include that setting, still import. New ones leave it out.
5. A pull request fails its automatic checks if one of those permissions comes back.
6. All other behavior is unchanged. The local event history (`EventLog`) stays: it never leaves the
   device except in a backup the user exports.

## Data and privacy

No schema change. The app itself no longer has any way to use the internet. Data leaves the device only
when the user shares or exports something, and through Android's geocoder.

## Test plan

- **JVM:** importing a backup that contains the old setting; removing the saved preference. Tests that
  only cover analytics are deleted; the rest must still pass.
- **Automatic check:** the permission check runs on every pull request, and is first shown to fail
  against the current app.
- **Device:** route pins still find cities, and a reminder and the widget still work.
