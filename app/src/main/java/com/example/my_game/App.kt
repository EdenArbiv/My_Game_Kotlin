package com.example.my_game
import android.app.Application
import com.example.my_game.utilities.SignalManager

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        SignalManager.init(this)
    }
}