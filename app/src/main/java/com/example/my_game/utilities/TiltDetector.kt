package com.example.my_game.utilities

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.os.SystemClock

class TiltDetector(
    private val context: Context,
    private val onTilt: (Int) -> Unit,
    private val onSpeedChanged: (Long) -> Unit
) : SensorEventListener {
    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer =
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var lastMoveTime = 0L

    fun start() {
        if (accelerometer != null) {
            sensorManager.registerListener(
                this,
                accelerometer,
                SensorManager.SENSOR_DELAY_GAME
            )
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        val x = event.values[0]
        val z = event.values[2]

        val newDelay = when {
            z > Constants.Game.SPEED_TILT_THRESHOLD ->
                Constants.Game.TILT_FAST_DELAY_MS

            z < -Constants.Game.SPEED_TILT_THRESHOLD ->
                Constants.Game.TILT_SLOW_DELAY_MS

            else -> Constants.Game.SENSORS_DELAY_MS
        }

        onSpeedChanged(newDelay)
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastMoveTime < Constants.Game.TILT_DELAY_MS) {
            return
        }
        if (x > 3f) {
            onTilt(-1)
            lastMoveTime = currentTime
        } else if (x < -3f) {
            onTilt(1)
            lastMoveTime = currentTime
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }
}