package com.example.my_game.logic
import com.example.my_game.utilities.Constants
import com.example.my_game.utilities.Constants.Game.ROWS
import com.example.my_game.utilities.Constants.Game.COLS
import kotlin.random.Random
class GameManager {
    private val obstacles = Array(ROWS) { BooleanArray(COLS) }

    var playerColumn = COLS / 2
        private set
    var lives = Constants.Game.LIVES
        private set

    fun movePlayer(direction: Int) {
        val newColumn = playerColumn + direction
        playerColumn = newColumn.coerceIn(0, COLS - 1)
    }


    fun hasObstacleAt(row: Int, column: Int): Boolean {
        return obstacles[row][column]
    }

    fun checkCollision(): Boolean {
        val bottomRow = obstacles.last()

        if (!bottomRow[playerColumn]) {
            return false
        }

        bottomRow[playerColumn] = false
        return true
    }
    fun loseLife() {
        lives--
        if (lives <= 0) {
            lives = Constants.Game.LIVES
        }
    }

    fun getObstaclesState(): BooleanArray {
        val flat = BooleanArray(ROWS * COLS)
        for (row in 0 until ROWS) {
            for (column in 0 until COLS) {
                flat[row * COLS + column] = obstacles[row][column]
            }
        }
        return flat
    }

    fun restoreState(savedLives: Int, savedPlayerColumn: Int, savedObstacles: BooleanArray) {
        lives = savedLives.coerceIn(0, Constants.Game.LIVES)
        playerColumn = savedPlayerColumn.coerceIn(0, COLS - 1)

        if (savedObstacles.size == ROWS * COLS) {
            for (row in 0 until ROWS) {
                for (column in 0 until COLS) {
                    obstacles[row][column] = savedObstacles[row * COLS + column]
                }
            }
        }
    }

    fun advanceObstacles() {
        moveObstaclesDown()
        spawnNewObstacle()
    }

    private fun moveObstaclesDown() {
        for (row in ROWS - 1 downTo 1) {
            for (column in 0 until COLS) {
                obstacles[row][column] = obstacles[row - 1][column]
            }
        }
    }

    private fun spawnNewObstacle() {
        val topRow = obstacles[0]
        topRow.fill(false)

        if (Random.nextBoolean()) {
            val randomColumn = Random.nextInt(COLS)
            topRow[randomColumn] = true
        }
    }
}