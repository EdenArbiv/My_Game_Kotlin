package com.example.my_game

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.my_game.utilities.Constants

class MenuActivity : AppCompatActivity() {

    private lateinit var slowButton: Button
    private lateinit var fastButton: Button
    private lateinit var sensorsButton: Button
    private lateinit var scoresButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val systemBars =
                insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        findViews()
        initViews()
    }

    private fun findViews() {
        slowButton = findViewById(R.id.menu_BTN_slow)
        fastButton = findViewById(R.id.menu_BTN_fast)
        sensorsButton = findViewById(R.id.menu_BTN_sensors)
        scoresButton = findViewById(R.id.menu_BTN_scores)
    }

    private fun initViews() {

        slowButton.setOnClickListener {
            startGame(Constants.GameMode.SLOW)
        }

        fastButton.setOnClickListener {
            startGame(Constants.GameMode.FAST)
        }

        sensorsButton.setOnClickListener {
            startGame(Constants.GameMode.SENSORS)
        }

        scoresButton.setOnClickListener {
            val intent = Intent(this, ScoreActivity::class.java)
            startActivity(intent)
        }
    }

    private fun startGame(mode: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra(Constants.GameMode.KEY, mode)
        startActivity(intent)
    }
}