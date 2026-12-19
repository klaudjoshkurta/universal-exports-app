package com.klaudjoshkurta.qlabs.core.security.hardware

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SpiritLevelData(
    val pitch: Float = 0f,
    val roll: Float = 0f,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
)

interface SensorManagerWrapper {
    val compassHeading: StateFlow<Float>
    val spiritLevelData: StateFlow<SpiritLevelData>
    fun startSensors()
    fun stopSensors()
}

@Singleton
class AndroidSensorManagerWrapper @Inject constructor(
    @ApplicationContext private val context: Context
) : SensorManagerWrapper, SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _compassHeading = MutableStateFlow(0f)
    override val compassHeading: StateFlow<Float> = _compassHeading.asStateFlow()

    private val _spiritLevelData = MutableStateFlow(SpiritLevelData())
    override val spiritLevelData: StateFlow<SpiritLevelData> = _spiritLevelData.asStateFlow()

    private var gravity = FloatArray(3)
    private var geomagnetic = FloatArray(3)
    private var isRunning = false

    override fun startSensors() {
        if (isRunning) return
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        magnetometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        isRunning = true
    }

    override fun stopSensors() {
        if (!isRunning) return
        sensorManager?.unregisterListener(this)
        isRunning = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                gravity = event.values.clone()
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val pitch = Math.toDegrees(kotlin.math.atan2(y.toDouble(), kotlin.math.sqrt((x * x + z * z).toDouble()))).toFloat()
                val roll = Math.toDegrees(kotlin.math.atan2(-x.toDouble(), kotlin.math.sqrt((y * y + z * z).toDouble()))).toFloat()

                _spiritLevelData.value = SpiritLevelData(pitch = pitch, roll = roll, x = x, y = y, z = z)
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                geomagnetic = event.values.clone()
            }
        }

        val r = FloatArray(9)
        val i = FloatArray(9)
        if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(r, orientation)
            var azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
            azimuth = (azimuth + 360) % 360
            _compassHeading.value = azimuth
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed
    }
}
