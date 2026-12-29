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

    private fun flattenMatrix(matrix: Array<BooleanArray>): BooleanArray {
        val flat = BooleanArray(ROWS * COLS)
        for (row in 0 until ROWS) {
            for (column in 0 until COLS) {
                flat[row * COLS + column] = matrix[row][column]
            }
        }
        return flat
    }

    fun getObstaclesState(): BooleanArray {
        return flattenMatrix(obstacles)
    }

    fun getCoinsState(): BooleanArray {
        return flattenMatrix(coinCells)
    }

    private fun restoreMatrix(
        matrix: Array<BooleanArray>,
        savedMatrix: BooleanArray
    ) {
        if (savedMatrix.size == ROWS * COLS) {
            for (row in 0 until ROWS) {
                for (column in 0 until COLS) {
                    matrix[row][column] = savedMatrix[row * COLS + column]
                }
            }
        }
    }

    fun restoreState(
        savedLives: Int,
        savedPlayerColumn: Int,
        savedObstacles: BooleanArray
    ) {
        lives = savedLives.coerceIn(0, Constants.Game.LIVES)
        playerColumn = savedPlayerColumn.coerceIn(0, COLS - 1)
        restoreMatrix(obstacles, savedObstacles)
    }

    fun restoreCoinsState(
        savedDistance: Int,
        savedCoins: Int,
        savedCoinCells: BooleanArray
    ) {
        distance = savedDistance
        coins = savedCoins
        restoreMatrix(coinCells, savedCoinCells)
    }


    fun advanceObstacles() {
        moveDown(obstacles)
        moveDown(coinCells)
        spawnNewObstacle()
        spawnNewCoin()
        distance++
    }

    private fun moveDown(matrix: Array<BooleanArray>) {
        for (row in ROWS - 1 downTo 1) {
            for (column in 0 until COLS) {
                matrix[row][column] = matrix[row - 1][column]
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


    fun collectCoin() {
        val bottomRow = coinCells.last()

        if (bottomRow[playerColumn]) {
            bottomRow[playerColumn] = false
            coins++
        }
    }
}