package com.example.my_game.logic

import android.content.Context
import com.example.my_game.models.Score
import com.example.my_game.utilities.Constants
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import android.content.SharedPreferences

class ScoreManager(context: Context) {
    private val preferences = context.getSharedPreferences(
        Constants.Scores.PREFS_NAME,
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    fun getScores(): List<Score> {
        val json = preferences.getString(
            Constants.Scores.KEY, null
        ) ?: return emptyList()
        val type = object : TypeToken<List<Score>>() {}.type
        return gson.fromJson<List<Score>>(json, type)
            ?: emptyList()
    }

    fun addScore(score: Score) {
        val scores = getScores().toMutableList()
        scores.add(score)
        val topScores = scores
            .sortedByDescending { it.score }
            .distinctBy { it.score }
            .take(Constants.Scores.MAX_SCORES)
        val json = gson.toJson(topScores)
        preferences.edit()
            .putString(Constants.Scores.KEY, json)
            .apply()
    }

    fun registerListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        preferences.registerOnSharedPreferenceChangeListener(listener)
    }

    fun unregisterListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
        preferences.unregisterOnSharedPreferenceChangeListener(listener)
    }
}