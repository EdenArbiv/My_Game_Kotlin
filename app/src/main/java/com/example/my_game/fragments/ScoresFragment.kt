package com.example.my_game.fragments

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.my_game.R
import com.example.my_game.logic.ScoreManager
import com.example.my_game.models.Score
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.content.SharedPreferences
import com.example.my_game.utilities.Constants

class ScoresFragment : Fragment(R.layout.fragment_scores) {

    private lateinit var scoresLayout: LinearLayout
    private lateinit var scoreManager: ScoreManager
    private val scoreChangeListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == Constants.Scores.KEY) {
                showScores()
            }
        }
    interface ScoreCallback {
        fun onScoreClicked(score: Score)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)
        scoresLayout = view.findViewById(R.id.scores_LAY_list)
        scoreManager = ScoreManager(requireContext())
    }

    private fun showScores() {
        scoresLayout.removeAllViews()
        val scores = scoreManager.getScores()
        for (i in scores.indices) {
            val score = scores[i]
            val medal = when (i) {
                0 -> "🥇"
                1 -> "🥈"
                2 -> "🥉"
                else -> "${i + 1}."
            }
            val textView = TextView(requireContext())
            textView.text = "$medal     ${score.score}     📍"
            textView.textSize = 22f
            textView.setTextColor(Color.parseColor("#593B29"))
            textView.setTypeface(null, Typeface.BOLD)
            textView.gravity = Gravity.CENTER
            textView.setPadding(16, 24, 16, 24)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 16)
            textView.layoutParams = params
            if (i == 0) {
                textView.setBackgroundResource(
                    R.drawable.bg_score_first
                )
            } else {
                textView.setBackgroundResource(
                    R.drawable.bg_score_item
                )
            }
            textView.setOnClickListener {
                for (j in 0 until scoresLayout.childCount) {
                    val item = scoresLayout.getChildAt(j)
                    if (j == 0) {
                        item.setBackgroundResource(R.drawable.bg_score_first)
                    } else {
                        item.setBackgroundResource(R.drawable.bg_score_item)
                    }
                }
                textView.setBackgroundResource(R.drawable.bg_score_selected)
                (activity as? ScoreCallback)?.onScoreClicked(score)
            }
            scoresLayout.addView(textView)
        }
        scoresLayout.post {
            scoresLayout.getChildAt(0)?.performClick()
        }
    }

    override fun onStart() {
        super.onStart()
        scoreManager.registerListener(scoreChangeListener)
        showScores()
    }

    override fun onStop() {
        scoreManager.unregisterListener(scoreChangeListener)
        super.onStop()
    }
}