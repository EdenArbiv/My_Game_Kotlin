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
import android.widget.TextView
import com.example.my_game.utilities.TiltDetector
import com.example.my_game.logic.ScoreManager
import com.example.my_game.models.Score
import android.Manifest
import androidx.activity.result.contract.ActivityResultContracts
import com.example.my_game.utilities.LocationHelper

class MainActivity : AppCompatActivity() {

    private lateinit var gameGrid: GridLayout
    private lateinit var leftButton: View
    private lateinit var rightButton: View
    private lateinit var gameManager: GameManager
    private lateinit var cells: Array<Array<ImageView>>
    private lateinit var gameTimer: GameTimer
    private lateinit var tiltDetector: TiltDetector
    private var isPlayerSquished = false
    private lateinit var hearts: Array<View>
    private lateinit var distanceLabel: TextView
    private lateinit var scoreLabel: TextView
    private lateinit var gameMode: String
    private lateinit var scoreManager: ScoreManager
    private lateinit var locationHelper: LocationHelper
    private lateinit var backButton: View

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { }
    private val restorePlayerIcon = Runnable {
        isPlayerSquished = false
        updateGameUI()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        gameMode = intent.getStringExtra(Constants.GameMode.KEY)
            ?: Constants.GameMode.SLOW
        Log.d(Constants.Logging.LIFECYCLE_TAG, "onCreate")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        gameManager = GameManager()
        scoreManager = ScoreManager(this)
        locationHelper = LocationHelper(this)
        requestLocationPermission()
        savedInstanceState?.let { restoreGameState(it) }
        initViews()
        val delay = when (gameMode) {
            Constants.GameMode.SLOW -> Constants.Game.SLOW_DELAY_MS
            Constants.GameMode.FAST -> Constants.Game.FAST_DELAY_MS
            Constants.GameMode.SENSORS -> Constants.Game.SENSORS_DELAY_MS
            else -> Constants.Game.SLOW_DELAY_MS
        }
        gameTimer = GameTimer(delay) {
            SignalManager.getInstance().cancelToast()
            gameManager.advanceObstacles()
            checkCollisionAndUpdateUI()
        }
        tiltDetector = TiltDetector(
            context = this,
            onTilt = { direction ->
                gameManager.movePlayer(direction)
                checkCollisionAndUpdateUI()
            },
            onSpeedChanged = { newDelay ->
                gameTimer.updateDelay(newDelay)
            }
        )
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
        distanceLabel = findViewById(R.id.main_LBL_distance)
        scoreLabel = findViewById(R.id.main_LBL_score)
        backButton = findViewById(R.id.main_FAB_back)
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
        if (gameMode == Constants.GameMode.SENSORS) {
            leftButton.visibility = View.GONE
            rightButton.visibility = View.GONE
        }
        backButton.setOnClickListener {
            finish()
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
            SignalManager.getInstance().playCrashSound()
            SignalManager.getInstance().toast(
                Constants.GameLogic.CRASHED
            )
        }

        gameManager.collectCoin()
        if (gameManager.isGameOver()) {
            saveScore()
            gameManager.resetGame()
            gameGrid.removeCallbacks(restorePlayerIcon)
            isPlayerSquished = false
            updateHeartsUI()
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
        distanceLabel.text = getString(R.string.game_distance) + " " + gameManager.distance
        scoreLabel.text = getString(R.string.game_score) + " " + gameManager.score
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
            } else if (gameManager.hasCoinAt(row, column)) {
                cell.setImageResource(R.drawable.coin)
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
        if (gameMode == Constants.GameMode.SENSORS) {
            tiltDetector.start()
        }
    }

    override fun onStop() {
        gameTimer.stopTicking()
        tiltDetector.stop()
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
        gameManager.restoreCoinsState(
            state.getInt(Constants.StateKeys.DISTANCE, 0),
            state.getInt(Constants.StateKeys.COINS, 0),
            state.getBooleanArray(Constants.StateKeys.COIN_CELLS)
                ?: BooleanArray(0)
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(Constants.StateKeys.LIVES, gameManager.lives)
        outState.putInt(Constants.StateKeys.PLAYER_COLUMN, gameManager.playerColumn)
        outState.putBooleanArray(Constants.StateKeys.OBSTACLES, gameManager.getObstaclesState())
        outState.putInt(Constants.StateKeys.DISTANCE, gameManager.distance)
        outState.putInt(Constants.StateKeys.COINS, gameManager.coins)
        outState.putBooleanArray(Constants.StateKeys.COIN_CELLS, gameManager.getCoinsState())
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

    private fun saveScore() {
        val finalScore = gameManager.score
        locationHelper.getLocation { location ->
            val score = Score(
                score = finalScore,
                latitude = location?.latitude,
                longitude = location?.longitude
            )
            scoreManager.addScore(score)
        }
    }

    private fun requestLocationPermission() {
        if (!locationHelper.hasPermission()) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

}