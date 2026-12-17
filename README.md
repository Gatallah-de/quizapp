# Quiz App

Eine lokale Android Quiz-App entwickelt im Rahmen des Moduls
**Android Application Development** an der Fachhochschule Erfurt.

## Projektbeschreibung

Die Anwendung ermöglicht das Spielen von Quizrunden im Singleplayer- sowie lokalen Multiplayer-Modus.
Zusätzlich können eigene Fragen verwaltet, bearbeitet und gespeichert werden.

Der Fokus des Projekts liegt auf:

* moderner Android-Entwicklung mit Kotlin
* Jetpack Compose UI
* lokaler Datenhaltung mit Room
* MVVM Architektur
* Offline-First Design

---

# Features

## Spielmodi

* Singleplayer-Modus
* Lokaler Multiplayer-Modus auf einem Gerät

## Fragenverwaltung

* Fragen hinzufügen
* Fragen bearbeiten
* Fragen löschen
* Kategorien und Schwierigkeitsgrade verwalten
* Such- und Filterfunktion

## Scoreboard

* Speicherung gespielter Runden
* Anzeige von Scores und Gewinnern
* Filter nach Spielmodus

## Technische Features

* Jetpack Compose UI
* Room Datenbank
* MVVM Architektur
* Navigation Component
* Portrait- und Landscape-Unterstützung
* Formularvalidierung
* Offline-First Ansatz

---

# Architektur

Die App folgt dem **MVVM-Pattern** mit einer klaren Schichtentrennung:

```text
UI (Jetpack Compose Screens)
        │  beobachtet StateFlow<UiState>, ruft Funktionen auf
        ▼
ViewModel (hält UiState, Business-Logik der Screens)
        │  ruft suspend-Funktionen auf
        ▼
Repository (eine Klasse pro Entität, kapselt DAO-Zugriff)
        │
        ▼
DAO (Room, generiert SQL-Zugriff)
        │
        ▼
SQLite-Datenbank (lokal, offline-first)
```

* Jeder Screen hat ein eigenes **ViewModel**, das seinen Zustand als
  `StateFlow<XyzUiState>` nach außen gibt (unidirektionaler Datenfluss:
  State fließt nach oben zur UI, Events/Funktionsaufrufe fließen nach unten).
* ViewModels greifen **nie direkt auf DAOs zu**, sondern immer über ein
  **Repository** – das macht sie einfach mit Fake-Repositories/-DAOs testbar
  (siehe Abschnitt [Tests](#tests)).
* ViewModels werden über eine eigene `Factory` im companion object erzeugt,
  die sich die gemeinsame Datenbankinstanz aus `DatabaseProvider` holt
  (einfache Form von Dependency Injection ohne zusätzliches Framework wie Hilt).
* Die Datenbank (`QuizDatabase`) ist ein Singleton (`DatabaseProvider`), das
  beim ersten Zugriff lazy erzeugt wird.

---

# Technologie-Stack

* Kotlin
* Jetpack Compose
* AndroidX
* Room Database
* MVVM Architektur
* Gradle Kotlin DSL

---

# Projektstruktur

```text
app/src/main/java/com/example/quizapp/

├── data/
│   ├── local/
│   │   ├── database/   # QuizDatabase (Room), DatabaseProvider (Singleton)
│   │   ├── dao/         # CategoryDao, QuestionDao, ScoreDao, GameResultDao
│   │   ├── entity/       # CategoryEntity, QuestionEntity, ScoreEntity, GameResultEntity
│   │   └── SeedData.kt   # Beispiel-Fragen/-Kategorien für Erststart
│   ├── mapper/            # QuestionMapper
│   └── repository/        # Ein Repository pro Entität (siehe Architektur)
├── domain/
│   └── model/              # GameSession, GameStatistics
├── ui/
│   ├── components/          # Wiederverwendbare Composables (z. B. ConfirmDialog)
│   ├── navigation/           # Screen (Routen), AppNavHost (NavGraph + Bottom Nav)
│   ├── screens/                # Ein Package pro Feature-Bereich
│   │   ├── home/
│   │   ├── singleplayer/
│   │   ├── multiplayer/
│   │   ├── questionmanagement/
│   │   └── scoreboard/
│   └── theme/                  # Compose Theme
├── viewmodel/                    # Ein ViewModel pro Screen-Bereich
└── utils/                         # QuestionValidator, QuizOptions/filterBy
```

## Datenmodell

Vier persistente Room-Entitäten bilden die Datenbasis:

| Entität | Zweck |
|---|---|
| `CategoryEntity` | Fragen-Kategorie (Name) |
| `QuestionEntity` | Frage mit 4 Antwortoptionen, korrekter Antwort, Kategorie & Schwierigkeit |
| `ScoreEntity` | Ergebnis einer gespielten Runde (Spieler, Punkte, Modus, Datum) |
| `GameResultEntity` | Antwort auf eine einzelne Frage innerhalb einer Runde (verknüpft mit `ScoreEntity` über `scoreId`), Basis für die Score-Detailansicht |

---

# Tests

Das Projekt enthält **58 lokale Unit-Tests** (`app/src/test/`), die ohne
Emulator laufen:

* **Repositories** (`CategoryRepositoryTest`, `GameRepositoryTest`,
  `QuestionRepositoryTest`, `StatisticsRepositoryTest`) – getestet gegen
  Fake-DAOs (`FakeDaos.kt`), kein echter Datenbankzugriff nötig.
* **ViewModels** (`SingleplayerViewModelTest`, `MultiplayerViewModelTest`,
  `QuestionManagementViewModelTest`, `ScoreboardViewModelTest`,
  `ScoreDetailViewModelTest`) – getestet gegen Fake-Repositories, prüfen
  UI-State-Übergänge (z. B. Punktevergabe, Spielende, Filterlogik).
* **Utils** (`QuestionValidatorTest`, `FilterByTest`) – reine Logiktests für
  Formularvalidierung und die Such-/Filterfunktion.

Ausführen:

```bash
./gradlew testDebugUnitTest
```

Die Testberichte liegen danach unter `app/build/reports/tests/testDebugUnitTest/`.

---

# Voraussetzungen

* Android Studio
* Android SDK API 29 oder höher
* Gradle
* Git

---

# Projekt starten

## Repository klonen

```bash
git clone <repository-url>
```

## Projekt öffnen

Das Projekt in Android Studio öffnen und Gradle synchronisieren lassen.

## Anwendung starten

* Emulator starten
  oder
* Android-Gerät via USB Debugging verbinden

Danach die App über Android Studio ausführen.

---

# Bekannte Einschränkungen

* Kein eigenes App-Icon und keine `res/values`-Ressourcen (Strings sind
  direkt in Kotlin/Compose hinterlegt) – App nutzt das Standard-Theme
  `Theme.DeviceDefault.Light` sowie das Standard-Launcher-Icon.
* Landscape-Verhalten wurde nicht gezielt getestet; es gibt keine
  eigene Landscape-Behandlung im Code (Compose passt sich standardmäßig an,
  eine manuelle Prüfung auf allen Screens steht noch aus).
* `GameSession` (`domain/model`) und `QuestionMapper` sind aktuell im Code
  nicht eingebunden (ViewModels verwalten den Spielzustand direkt über ihre
  eigenen `UiState`-Klassen).
* `QuestionDao` enthält einige Query-Methoden (`getRandomQuestions`,
  `getQuestionsSortedByDifficulty`, `getQuestionsSortedByCategory`,
  `searchCategories`), die von keinem Repository genutzt werden – die
  entsprechende Logik läuft stattdessen in Kotlin auf der bereits geladenen Liste.
* Keine Datenbank-Migrationen definiert (`fallbackToDestructiveMigration`) –
  eine Erhöhung der Schema-Version löscht bestehende lokale Daten.

---

# Teammitglieder

* George Atallah
* Thomas Engstler
* Long Do

---

# Geplante Erweiterungen

* Dark Mode
* Verbesserte Multiplayer-Logik
* Kategorien mit Icons
* Statistiken und Spielerhistorie
* Import/Export von Fragen
