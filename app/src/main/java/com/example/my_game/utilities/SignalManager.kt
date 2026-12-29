package com.example.my_game.utilities

import android.content.Context
import android.os.VibrationEffect
import android.os.VibratorManager
import android.widget.Toast
import android.media.SoundPool
import android.media.AudioAttributes
import com.example.my_game.R

class SignalManager private constructor(private val context: Context) {

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(1)
        .setAudioAttributes(audioAttributes)
        .build()
    private var isSoundLoaded = false

    private val crashSoundId: Int

    init {
        soundPool.setOnLoadCompleteListener { _, _, status ->
            isSoundLoaded = status == 0
        }

        crashSoundId = soundPool.load(context, R.raw.crash, 1)
    }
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

    fun playCrashSound() {
        if (isSoundLoaded) {
            soundPool.play(crashSoundId, 1f, 1f, 1, 0, 1f)
        }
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