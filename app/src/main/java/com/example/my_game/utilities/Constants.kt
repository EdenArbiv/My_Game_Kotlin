package com.example.my_game.utilities

object Constants {

    object Game {
        const val ROWS = 6
        const val COLS = 3
        const val LIVES = 3
        const val VIBRATION_MS: Long = 300L
    }

    object StateKeys {
        const val LIVES: String = "LIVES"
        const val PLAYER_COLUMN: String = "PLAYER_COLUMN"
        const val OBSTACLES: String = "OBSTACLES"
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
}