package com.example.my_game.utilities

import android.os.Handler
import android.os.Looper

class GameTimer(private val onTick: () -> Unit) {

    private val handler = Handler(Looper.getMainLooper())
    private var timerOn = false

    private val runnable = object : Runnable {
        override fun run() {
            onTick()

            if (timerOn) {
                handler.postDelayed(this, Constants.Timer.DELAY)
            }
        }
    }

    fun startTicking() {
        if (timerOn) return

        timerOn = true
        handler.postDelayed(runnable, Constants.Timer.DELAY)
    }

    fun stopTicking() {
        timerOn = false
        handler.removeCallbacks(runnable)
    }
}