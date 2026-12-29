package com.example.my_game

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.my_game.fragments.ScoresFragment
import com.example.my_game.fragments.MapFragment
import com.example.my_game.models.Score
import android.widget.Button

class ScoreActivity : AppCompatActivity(),
    ScoresFragment.ScoreCallback {
    private lateinit var backButton: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_score)
        backButton = findViewById(R.id.score_BTN_back)
        backButton.setOnClickListener {
            finish()
        }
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
    }

    override fun onScoreClicked(score: Score) {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.score_FCV_map) as? MapFragment
        mapFragment?.showLocation(score)
    }
}