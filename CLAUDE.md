# CLAUDE.md

## UI tests before pushing

Before pushing any change that touches the UI or app startup, run the
instrumented UI tests on the emulator and make sure they pass. CI only builds
these tests; it has no emulator, so it cannot catch a crash on launch.

"Touches the UI or app startup" includes anything under `ui/`, `MainActivity`,
`AppNavHost`, ViewModel factories, `DatabaseProvider` / seeding, resources
(`res/`), the manifest, and Compose or AndroidX dependency versions.

1. Boot the `Pixel_7` AVD if it isn't running. Never pass `-wipe-data`; the AVD
   holds the owner's own data. `-no-snapshot-save` keeps the saved state as is:

       emulator -avd Pixel_7 -no-window -no-audio -no-snapshot-save

2. Run the tests (takes several minutes on a software-rendered emulator):

       ./gradlew connectedDebugAndroidTest

3. If a test fails, fix the cause before pushing; don't skip or weaken the test.
