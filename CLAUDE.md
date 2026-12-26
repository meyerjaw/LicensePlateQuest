# License Plate Quest

Native Android app (Kotlin, Jetpack Compose, Room): a family road-trip game for spotting plates from
all 50 U.S. states. Single device, no accounts, no backend.

## Which document to trust

| Document | Use it for |
|---|---|
| `SPEC.md` | How the app behaves now. **Authoritative.** §11 lists known gaps. |
| `specs/NNN-name.md` | A feature being designed or built (folder is created with the first one) |
| `BACKLOG.md` | Ideas that are still open. Not requirements. |
| `CHANGELOG.md` | History. Entries may be superseded; never implement from it. |
| `TESTING.md` | Test layers, patterns, and fakes |
| `ANALYTICS.md` | Event catalog and privacy rules |
| `HANDOVER.md` | Machine setup and toolchain notes |

If the code and `SPEC.md` disagree, say so and ask which is right. Don't silently change either one.

## Workflow

1. **Spec first.** For a new feature or a change to existing behavior, write `specs/NNN-name.md` and get
   it approved before coding. Include the problem, what's in and out of scope, numbered acceptance
   criteria, data-model and privacy impact, and a test plan. Bug fixes that restore specified behavior,
   refactors, and small copy changes can skip this.
2. **Test first.** Write a failing test, make it pass, then clean up.
3. **Update the docs in the same commit.** Edit the affected sections of `SPEC.md`, add an entry at the
   top of `CHANGELOG.md`, bump the spec's version, and trim the item from `BACKLOG.md`.

Don't renumber `SPEC.md` sections: code comments cite them.

## Commands

```bash
./gradlew testDebugUnitTest            # JVM tests; no device needed
./gradlew connectedDebugAndroidTest    # UI and migration tests; needs a device or emulator
./gradlew assembleDebug
```

These need the Android SDK. If you can't run them, say the change is untested. Pull requests also run the
unit tests and build the app automatically (`.github/workflows/tests.yml`), but not the device tests.

## Rules

- **Schema changes** need all of: a bumped `AppDatabase.VERSION`, a `Migration`, the exported schema in
  `app/schemas/`, and a case in `MigrationTest`. Never use destructive migration. Also update the backup
  models in `data/backup/`, or the new data won't be exported.
- **Bundled state data:** bump `data_version` in `app/src/main/assets/regions/us_states.json` when its
  content changes. The copy at the repo root should stay identical.
- **At most one trip is active.** Change trip status only through `TripRepository`.
- **Privacy:** children use this app. Never put player names, trip names, or cities in analytics events,
  and add nothing for advertising. Don't add a new way for data to leave the device without a spec. If
  `PrivacyManifestTest` fails, find what added the permission; don't just add it to the list.
- **Strings** go in `res/values/strings.xml`; ViewModels expose typed errors, not display text.
- **Structure:** put logic in `domain/` as pure Kotlin where possible, and wrap Android services in a
  small interface with a fake. Dependencies are wired by hand in `di/AppContainer.kt`; don't add Hilt.
- **Widget:** don't refresh it from an app-wide observer (SPEC §6 explains why).
- **Gradle:** don't apply the `kotlin.android` plugin in `app/`; AGP 9 has Kotlin built in and the build
  fails.
- **Git:** stage files by name rather than `git add -A`; line-ending differences can make untouched files
  look modified.
