package dev.quizapp.domain

/**
 * Game mode a score was achieved in.
 *
 * @property storageValue The text stored in the `scores.mode` column. Kept
 *   identical to the values written before this enum existed, so existing
 *   databases need no migration.
 *
 * UI labels come from string resources (see [dev.quizapp.ui.labelRes]).
 */
enum class GameMode(val storageValue: String) {
    SINGLEPLAYER("Singleplayer"),
    MULTIPLAYER("Multiplayer");

    companion object {
        /** Returns the mode stored as [value]; fails on values the app never writes. */
        fun fromStorage(value: String): GameMode =
            requireNotNull(entries.firstOrNull { it.storageValue == value }) { "Unknown game mode '$value'" }
    }
}
