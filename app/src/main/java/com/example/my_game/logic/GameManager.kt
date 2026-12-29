package com.example.my_game.logic
import com.example.my_game.utilities.Constants
import com.example.my_game.utilities.Constants.Game.ROWS
import com.example.my_game.utilities.Constants.Game.COLS
import kotlin.random.Random
class GameManager {
    private val obstacles = Array(ROWS) { BooleanArray(COLS) }
    private val coinCells = Array(ROWS) { BooleanArray(COLS) }
    var distance = 0
        private set

    var coins = 0
        private set

    val score: Int
        get() = distance + coins * Constants.Game.COIN_VALUE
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
    fun hasCoinAt(row: Int, column: Int): Boolean {
        return coinCells[row][column]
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
    }

    fun isGameOver(): Boolean {
        return lives <= 0
    }

    fun resetGame() {
        lives = Constants.Game.LIVES
        playerColumn = COLS / 2
        distance = 0
        coins = 0

        for (row in obstacles) {
            row.fill(false)
        }

        for (row in coinCells) {
            row.fill(false)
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

    fun getCoinsState(): BooleanArray {
        val flat = BooleanArray(ROWS * COLS)
        for (row in 0 until ROWS) {
            for (column in 0 until COLS) {
                flat[row * COLS + column] = coinCells[row][column]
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

    fun restoreCoinsState(
        savedDistance: Int,
        savedCoins: Int,
        savedCoinCells: BooleanArray
    ) {
        distance = savedDistance
        coins = savedCoins

        if (savedCoinCells.size == ROWS * COLS) {
            for (row in 0 until ROWS) {
                for (column in 0 until COLS) {
                    coinCells[row][column] =
                        savedCoinCells[row * COLS + column]
                }
            }
        }
    }

    fun advanceObstacles() {
        moveObstaclesDown()
        moveCoinsDown()
        spawnNewObstacle()
        spawnNewCoin()
        distance++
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

    private fun spawnNewCoin() {
        val topRow = coinCells[0]
        topRow.fill(false)

        if (Random.nextBoolean()) {
            val randomColumn = Random.nextInt(COLS)

            if (!obstacles[0][randomColumn]) {
                topRow[randomColumn] = true
            }
        }
    }

    private fun moveCoinsDown() {
        for (row in ROWS - 1 downTo 1) {
            for (column in 0 until COLS) {
                coinCells[row][column] = coinCells[row - 1][column]
            }
        }
    }

    fun collectCoin() {
        val bottomRow = coinCells.last()

        if (bottomRow[playerColumn]) {
            bottomRow[playerColumn] = false
            coins++
        }
    }
}