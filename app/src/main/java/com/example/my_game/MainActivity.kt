package com.example.my_game

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.my_game.logic.GameManager
import com.example.my_game.utilities.Constants
import com.example.my_game.utilities.GameTimer
import com.example.my_game.utilities.SignalManager

class MainActivity : AppCompatActivity() {

    private lateinit var gameGrid: GridLayout
    private lateinit var leftButton: View
    private lateinit var rightButton: View
    private lateinit var gameManager: GameManager
    private lateinit var cells: Array<Array<ImageView>>
    private lateinit var gameTimer: GameTimer
    private var isPlayerSquished = false
    private lateinit var hearts: Array<View>

    private val restorePlayerIcon = Runnable {
        isPlayerSquished = false
        updateGameUI()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onCreate")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        gameManager = GameManager()
        savedInstanceState?.let { restoreGameState(it) }
        initViews()
        gameTimer = GameTimer {
            SignalManager.getInstance().cancelToast()
            gameManager.advanceObstacles()
            checkCollisionAndUpdateUI()
        }
    }

    private fun findViews() {
        gameGrid = findViewById(R.id.game_grid)
        leftButton = findViewById(R.id.main_FAB_left)
        rightButton = findViewById(R.id.main_FAB_right)
        hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
    }

    private fun initViews() {
        cells = buildGameGrid()
        updateGameUI()
        updateHeartsUI()
        leftButton.setOnClickListener {
            gameManager.movePlayer(-1)
            checkCollisionAndUpdateUI()
        }

        rightButton.setOnClickListener {
            gameManager.movePlayer(1)
            checkCollisionAndUpdateUI()
        }
    }

    private fun checkCollisionAndUpdateUI() {
        if (gameManager.checkCollision()) {
            gameManager.loseLife()
            updateHeartsUI()
            isPlayerSquished = true
            gameGrid.removeCallbacks(restorePlayerIcon)
            gameGrid.postDelayed(restorePlayerIcon, 1000L)

            SignalManager.getInstance().vibrate()
            SignalManager.getInstance().toast(Constants.GameLogic.CRASHED)
        }
        updateGameUI()
    }

    private fun updateHeartsUI() {
        for (i in hearts.indices) {
            if (i < gameManager.lives) {
                hearts[i].visibility = View.VISIBLE
            } else {
                hearts[i].visibility = View.INVISIBLE
            }
        }
    }

    private fun updateGameUI() {
        for (row in cells.indices) {
            for (column in cells[row].indices) {
                val cell = cells[row][column]
                val isPlayerCell = row == cells.lastIndex &&
                        column == gameManager.playerColumn

                if (isPlayerCell) {
                    val playerIcon = if (isPlayerSquished) {
                        R.drawable.cockroach_squished
                    } else {
                        R.drawable.cockroach
                    }
                    cell.setImageResource(playerIcon)
                    cell.visibility = View.VISIBLE
                } else if (gameManager.hasObstacleAt(row, column)) {
                    cell.setImageResource(R.drawable.flipflop)
                    cell.visibility = View.VISIBLE
                } else {
                    cell.visibility = View.INVISIBLE
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        gameTimer.startTicking()
    }

    override fun onStop() {
        gameTimer.stopTicking()
        gameGrid.removeCallbacks(restorePlayerIcon)
        SignalManager.getInstance().cancelToast()
        super.onStop()
    }

    private fun restoreGameState(state: Bundle) {
        gameManager.restoreState(
            state.getInt(Constants.StateKeys.LIVES, Constants.Game.LIVES),
            state.getInt(Constants.StateKeys.PLAYER_COLUMN, Constants.Game.COLS / 2),
            state.getBooleanArray(Constants.StateKeys.OBSTACLES) ?: BooleanArray(0)
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(Constants.StateKeys.LIVES, gameManager.lives)
        outState.putInt(Constants.StateKeys.PLAYER_COLUMN, gameManager.playerColumn)
        outState.putBooleanArray(Constants.StateKeys.OBSTACLES, gameManager.getObstaclesState())
    }

    private fun buildGameGrid(): Array<Array<ImageView>> {
        return Array(Constants.Game.ROWS) { row ->
            Array(Constants.Game.COLS) { col ->
                val cell = ImageView(this)
                cell.scaleType = ImageView.ScaleType.CENTER_INSIDE

                val params = GridLayout.LayoutParams(
                    GridLayout.spec(row, 1f),
                    GridLayout.spec(col, 1f)
                )
                params.width = 0
                params.height = 0
                gameGrid.addView(cell, params)
                cell
            }
        }
    }


}