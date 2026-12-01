package com.example.my_game.utilities

import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager
import android.widget.Toast

class SignalManager private constructor(private val context: Context) {

    companion object {
        @Volatile
        private var instance: SignalManager? = null
        private var currentToast: Toast? = null

        // נקראת פעם אחת, מתוך מחלקת App
        fun init(context: Context) {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null) {
                        instance = SignalManager(context.applicationContext)
                    }
                }
            }
        }

        fun getInstance(): SignalManager {
            return instance ?: throw IllegalStateException(
                "SignalManager must be initialized by calling init(context) before use."
            )
        }
    }

    fun toast(text: String, duration: Int = Toast.LENGTH_SHORT) {
        currentToast?.cancel()
        currentToast = Toast.makeText(context, text, duration)
        currentToast?.show()
    }

    fun cancelToast() {
        currentToast?.cancel()
    }

    fun vibrate(duration: Long = Constants.Game.VIBRATION_MS) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator.vibrate(
            VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    }
}