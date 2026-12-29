package com.example.my_game.utilities

object Constants {

    object Game {
        const val ROWS = 10
        const val COLS = 5
        const val LIVES = 3
        const val VIBRATION_MS: Long = 300L
        const val COIN_VALUE = 10
        const val TILT_DELAY_MS = 500L
        const val SLOW_DELAY_MS = 1000L
        const val FAST_DELAY_MS = 500L
        const val SENSORS_DELAY_MS = 800L
        const val TILT_FAST_DELAY_MS = 400L
        const val TILT_SLOW_DELAY_MS = 1200L
        const val SPEED_TILT_THRESHOLD = 3.5f
    }

    object StateKeys {
        const val LIVES: String = "LIVES"
        const val PLAYER_COLUMN: String = "PLAYER_COLUMN"
        const val OBSTACLES: String = "OBSTACLES"
        const val DISTANCE = "distance"
        const val COINS = "coins"
        const val COIN_CELLS = "coin_cells"
    }

    object GameLogic {
        const val CRASHED: String = "Ouch! Crashed!"
    }

    object Logging {
        const val LIFECYCLE_TAG: String = "Lifecycle"
    }

    object Timer {
        const val DELAY: Long = 1_000L
    }

    object GameMode {
        const val KEY = "GAME_MODE"
        const val SLOW = "SLOW"
        const val FAST = "FAST"
        const val SENSORS = "SENSORS"
    }

    object Scores {
        const val PREFS_NAME = "scores_preferences"
        const val KEY = "high_scores"
        const val MAX_SCORES = 10
    }
}