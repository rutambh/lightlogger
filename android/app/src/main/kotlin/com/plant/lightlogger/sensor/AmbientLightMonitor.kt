package com.plant.lightlogger.sensor

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SensorCapabilities(
    val hasLightSensor: Boolean,
    val maxRangeLux: Float,
    val resolutionLux: Float,
)

class AmbientLightMonitor(private val context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    private val _currentLux = MutableStateFlow(0f)
    val currentLux: StateFlow<Float> = _currentLux.asStateFlow()

    private val _isSaturated = MutableStateFlow(false)
    val isSaturated: StateFlow<Boolean> = _isSaturated.asStateFlow()

    private val readingsLock = Any()
    private val intervalBuffer = mutableListOf<Double>()

    val capabilities: SensorCapabilities = SensorCapabilities(
        hasLightSensor = lightSensor != null,
        maxRangeLux = lightSensor?.maximumRange ?: 0f,
        resolutionLux = lightSensor?.resolution ?: 0f,
    )

    fun start() {
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    fun drainIntervalAverage(): Pair<Double, Boolean> {
        synchronized(readingsLock) {
            if (intervalBuffer.isEmpty()) {
                val cur = _currentLux.value.toDouble()
                val sat = capabilities.maxRangeLux > 0f && cur >= capabilities.maxRangeLux * 0.98
                return cur to sat
            }
            val avg = intervalBuffer.average()
            val sat = capabilities.maxRangeLux > 0f &&
                intervalBuffer.any { it >= capabilities.maxRangeLux * 0.98 }
            intervalBuffer.clear()
            return avg to sat
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_LIGHT && event.values.isNotEmpty()) {
            val raw = event.values[0].coerceAtLeast(0f)
            _currentLux.value = raw
            _isSaturated.value = capabilities.maxRangeLux > 0f && raw >= capabilities.maxRangeLux * 0.98f
            synchronized(readingsLock) {
                intervalBuffer.add(raw.toDouble())
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    fun batteryPercent(): Int {
        val status = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = status?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = status?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        return if (level >= 0 && scale > 0) (level * 100) / scale else 100
    }
}
