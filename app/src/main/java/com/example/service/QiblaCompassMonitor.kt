package com.example.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import com.example.data.model.QiblaSensorState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class QiblaCompassMonitor(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager

    private val rotationSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val _sensorState = MutableStateFlow(
        QiblaSensorState(
            sensorAvailable = rotationSensor != null || (accelSensor != null && magnetSensor != null),
        )
    )
    val sensorState: StateFlow<QiblaSensorState> = _sensorState.asStateFlow()

    private val rotationMatrix = FloatArray(9)
    private val adjustedMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)
    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasMagnet = false
    private var smoothedSin = 0f
    private var smoothedCos = 1f
    private var initializedSmoothing = false
    private var isStarted = false

    fun start() {
        if (isStarted || sensorManager == null) return
        val available = rotationSensor != null || (accelSensor != null && magnetSensor != null)
        if (!available) {
            _sensorState.value = _sensorState.value.copy(sensorAvailable = false)
            return
        }
        isStarted = true
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
            magnetSensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        }
        _sensorState.value = _sensorState.value.copy(sensorAvailable = true)
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                emitAzimuthFromMatrix()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, gravity, 0, minOf(event.values.size, 3))
                hasGravity = true
                if (hasMagnet && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                    emitAzimuthFromMatrix()
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, geomagnetic, 0, minOf(event.values.size, 3))
                hasMagnet = true
                if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                    emitAzimuthFromMatrix()
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
        if (sensor.type == Sensor.TYPE_MAGNETIC_FIELD || sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
            val low = accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
                accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW
            _sensorState.value = _sensorState.value.copy(
                accuracy = accuracy,
                needsCalibration = low,
            )
        }
    }

    private fun emitAzimuthFromMatrix() {
        val displayRotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
        when (displayRotation) {
            Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_Y,
                SensorManager.AXIS_MINUS_X,
                adjustedMatrix,
            )
            Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_MINUS_X,
                SensorManager.AXIS_MINUS_Y,
                adjustedMatrix,
            )
            Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(
                rotationMatrix,
                SensorManager.AXIS_MINUS_Y,
                SensorManager.AXIS_X,
                adjustedMatrix,
            )
            else -> System.arraycopy(rotationMatrix, 0, adjustedMatrix, 0, 9)
        }

        SensorManager.getOrientation(adjustedMatrix, orientationAngles)
        val rawRad = orientationAngles[0].toDouble()
        val s = sin(rawRad).toFloat()
        val c = cos(rawRad).toFloat()

        if (!initializedSmoothing) {
            smoothedSin = s
            smoothedCos = c
            initializedSmoothing = true
        } else {
            val alpha = 0.18f
            smoothedSin += alpha * (s - smoothedSin)
            smoothedCos += alpha * (c - smoothedCos)
        }
        val deg = ((Math.toDegrees(atan2(smoothedSin.toDouble(), smoothedCos.toDouble())) + 360.0) % 360.0).toFloat()
        _sensorState.value = _sensorState.value.copy(
            deviceAzimuthDeg = deg,
            sensorAvailable = true,
        )
    }
}
