# Quiz App

[![CI](https://github.com/Gatallah-de/quizapp/actions/workflows/ci.yml/badge.svg)](https://github.com/Gatallah-de/quizapp/actions/workflows/ci.yml)

An offline Android quiz app built with Kotlin, Jetpack Compose and Room. Play
singleplayer rounds or pass one phone around for local multiplayer (2–4
players), manage your own question catalogue, and look back at past rounds on
the scoreboard.

The app was built as a team project for the module **Android Application
Development** at **Fachhochschule Erfurt** (University of Applied Sciences
Erfurt). After the course it was reworked into a portfolio project; see
[Improvements after the course](#improvements-after-the-course).

<p>
  <img src="docs/screenshots/home.png" width="200" alt="Home screen">
  <img src="docs/screenshots/answer-wrong.png" width="200" alt="A wrong answer highlighted in red, the correct one in green">
  <img src="docs/screenshots/multiplayer-result.png" width="200" alt="Multiplayer result with ranking">
  <img src="docs/screenshots/question-list.png" width="200" alt="Question management list with filters">
</p>

## Features

- **Singleplayer:** choose a category, a difficulty and the number of
  questions; each answer is marked right or wrong immediately.
- **Local multiplayer:** 2–4 players take turns on one device and get the
  same number of questions each; the result screen ranks them.
- **Question management:** create, edit and delete questions, search them and
  filter them by category and difficulty, or restore the 20 sample questions.
  The form rejects empty fields and duplicate answer options.
- **Scoreboard:** every finished round is stored, can be filtered by game mode,
  and opens a per-question breakdown.
- **Dark mode** and an **English / German** interface (German follows the
  device language).
- Works fully offline; all data stays on the device.

## Screenshots

| | | |
|---|---|---|
| <img src="docs/screenshots/home.png" width="240" alt="Home"> | <img src="docs/screenshots/home-dark.png" width="240" alt="Home in dark mode"> | <img src="docs/screenshots/singleplayer-setup.png" width="240" alt="Singleplayer setup"> |
| Home | Dark mode | Singleplayer setup |
| <img src="docs/screenshots/singleplayer-question.png" width="240" alt="A question"> | <img src="docs/screenshots/answer-correct.png" width="240" alt="Correct answer"> | <img src="docs/screenshots/answer-wrong.png" width="240" alt="Wrong answer"> |
| Question | Correct answer | Wrong answer |
| <img src="docs/screenshots/multiplayer-setup.png" width="240" alt="Multiplayer setup"> | <img src="docs/screenshots/multiplayer-answered.png" width="240" alt="Multiplayer turn"> | <img src="docs/screenshots/multiplayer-result.png" width="240" alt="Multiplayer result"> |
| Multiplayer setup | Multiplayer turn | Multiplayer result |
| <img src="docs/screenshots/scoreboard.png" width="240" alt="Scoreboard"> | <img src="docs/screenshots/question-list.png" width="240" alt="Question list"> | <img src="docs/screenshots/question-list-german.png" width="240" alt="Question list in German"> |
| Scoreboard | Question management | German interface |
| <img src="docs/screenshots/question-edit.png" width="240" alt="Edit question form"> | <img src="docs/screenshots/question-validation-error.png" width="240" alt="Validation error for a duplicate option"> | |
| Edit question | Validation | |

The sample questions are in English in both languages: they are data, not
interface text.

## Tech stack

| Area | Used |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose (BOM 2024.06), Material 3, Navigation Compose |
| Architecture | MVVM: Compose screens → ViewModels with `StateFlow` UI state → repositories → Room DAOs |
| Persistence | Room 2.6 (SQLite) with exported schema; `SharedPreferences` for the theme |
| Async | Kotlin coroutines and `Flow`; screens observe the database and update live |
| Tests | JUnit 4, kotlinx-coroutines-test, Compose UI tests (AndroidX Test / Espresso) |
| Build | Gradle 9 (Kotlin DSL), Android Gradle Plugin 8.5, KSP |
| CI | GitHub Actions: Gradle wrapper validation, unit tests, debug build, UI test build, lint |

Android 10 (API 29) or newer; built against API 35.

### Project structure

```text
app/src/main/java/dev/quizapp/
├── data/
│   ├── local/          # Room database, DAOs, entities, seed data
│   └── repository/     # one repository per entity, used by the ViewModels
├── domain/             # QuizRound (the game engine), GameMode, Difficulty
├── ui/                 # Compose screens, components, navigation, theme
├── utils/              # question validation and filtering
└── viewmodel/          # one ViewModel per screen area
```

Singleplayer and multiplayer share one game engine, `QuizRound`: an immutable
value that holds the questions, players and answers and derives scores and
turns from them, so the game rules are tested without Android.

## Building and running

### With Android Studio

Open the project folder, let Gradle sync, and run the `app` configuration on
an emulator or a device with USB debugging enabled.

### From the command line

You need **JDK 17 or newer** and the **Android SDK**. Android Studio installs
both; without it:

1. Download the *Command line tools only* package from
   <https://developer.android.com/studio#command-line-tools-only> and unpack
   it so that `sdkmanager` ends up at
   `<sdk>/cmdline-tools/latest/bin/sdkmanager`.
2. Install the packages the build needs and accept the licences:

   ```bash
   sdkmanager "platform-tools" "platforms;android-35" "build-tools;34.0.0"
   sdkmanager --licenses
   ```

3. Tell Gradle where the SDK is, either with an environment variable

   ```bash
   export ANDROID_HOME=/path/to/android-sdk        # macOS / Linux
   setx ANDROID_HOME "C:\path\to\android-sdk"      # Windows (new terminals)
   ```

   or with a `local.properties` file in the project root (it is git-ignored):

   ```properties
   sdk.dir=/path/to/android-sdk
   ```

Then build, and install on a running emulator or connected device:

```bash
./gradlew assembleDebug     # APK in app/build/outputs/apk/debug/
./gradlew installDebug
```

On Windows use `gradlew.bat` (or `./gradlew` in Git Bash).

## Testing

```bash
./gradlew testDebugUnitTest            # 77 JVM unit tests, no device needed
./gradlew connectedDebugAndroidTest    # 3 Compose UI tests on an emulator or device
./gradlew lintDebug
```

- **Unit tests** cover the game engine, both game modes, question management,
  the scoreboard, validation, filtering, the Room type converters and the
  database error paths. ViewModels are tested against fake DAOs, including one
  that delays reads like Room and ones that throw like a broken database.
- **UI tests** run the real app on a fresh in-memory database: a complete
  singleplayer round through to the scoreboard, editing a question while the
  list is still loading, and recovering from a round lost to process death.

For the UI tests, start an emulator first. To create one from the command
line:

```bash
sdkmanager "emulator" "system-images;android-35;google_apis;x86_64"
avdmanager create avd -n quiz -d pixel_7 -k "system-images;android-35;google_apis;x86_64"
emulator -avd quiz
```

On Apple Silicon, use `arm64-v8a` instead of `x86_64` in both commands.

CI builds the UI tests but cannot run them (it has no emulator), so run them
locally before pushing UI changes.

## Improvements after the course

The submitted version is preserved as the first commit. Since then, each fix
is its own commit, with a regression test where one was possible.

### Bugs fixed

- **Duplicate scores:** tapping "Show result" twice before the screen changed
  saved the same round twice.
- **Editing reset the correct answer:** the edit form preselected no answer,
  and saving without touching it silently made option D correct.
- **Old result after "Back":** starting a new game after leaving the result
  screen with the system Back button jumped straight to the previous result.
- **Deleted questions came back:** sample data was re-inserted whenever a
  table was empty, which undid "Delete all questions". Three screens also ran
  this check at the same time on first launch, which could duplicate
  categories. Seeding now happens once, when the database is created.
- **Filters were ignored:** a category/difficulty combination with no
  questions started a round with random questions from every category instead
  of saying that none were found.
- **Player names broke navigation:** the name was put into the navigation
  route, so a name containing `?` or `#` made its scoreboard entry
  impossible to open.
- **Orphaned data:** deleting scores left their per-question results in the
  database.
- **Ambiguous questions:** two identical answer options were accepted,
  although the correct answer is stored as text.
- **Duplicate question after a restart:** if Android restored the app on the
  edit screen, the form opened empty and saving created a new question.
- **Endless spinner:** if Android killed the app mid-game, the restored game
  screen showed a progress indicator forever; it now returns to the setup
  screen.
- **Crashes on database errors:** any failed database call crashed the app;
  failures now show a message instead.

Found while testing on an emulator:

- An empty band above every top bar (the status bar inset was applied twice).
- Radio button and "Dark mode" labels did not react to taps, and screen
  readers announced the radio buttons without their labels.
- Results were truncated instead of rounded (2 of 3 showed as 66%).

### Engineering

- Singleplayer and multiplayer logic merged into one tested game engine.
- Screens observe Room through `Flow` instead of reloading after every write.
- Mode, difficulty and filter strings replaced by enums.
- All interface text moved to string resources, with English as the default
  and German as a translation.
- Package and application ID renamed from `com.example.quizapp` to
  `dev.quizapp`; dead code removed; an adaptive launcher icon added.
- Room schema exported for future migrations; release build fixed (missing
  ProGuard file, too little Gradle memory).
- Compose UI tests and GitHub Actions CI added.

## Team

Built together by **George Atallah**, **Thomas Engstler** and **Long Do** as a
shared team project for the FH Erfurt course.

The improvements after the course were made by George Atallah with the help
of Claude Code, as the `Co-Authored-By` lines in those commits show.

## License

[MIT](LICENSE) © 2026 George Atallah, Thomas Engstler, Long Do
