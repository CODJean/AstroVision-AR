package com.astrovision.ar.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import com.astrovision.ar.astro.AstronomyEngine
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.sqrt

enum class CompassAccuracy(val labelEs: String) {
    HIGH("Alta"),
    MEDIUM("Media"),
    LOW("Baja — haz figura de 8"),
    UNAVAILABLE("Sin brújula")
}

data class CompassOrientation(
    val azimuthDeg: Double = 0.0,
    val altitudeDeg: Double = 25.0,
    val accuracy: CompassAccuracy = CompassAccuracy.UNAVAILABLE,
    val hasLiveSensor: Boolean = false
)

/**
 * Fuses `TYPE_ROTATION_VECTOR` (or `ACCELEROMETER + MAGNETIC_FIELD` fallback)
 * to extract the rear camera's true sky pointing `(azimuthDeg 0..360, altitudeDeg -90..+90)`,
 * automatically remapped for portrait & landscape tablets.
 */
class CompassSensorController(
    private val context: Context,
    private val onUpdate: (CompassOrientation) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val rotationMatrix = FloatArray(9)
    private val remappedMatrix = FloatArray(9)
    private val gravity = FloatArray(3)
    private val geomagnetic = FloatArray(3)
    private var hasGravity = false
    private var hasGeo = false

    private var smoothDirX = 0.0
    private var smoothDirY = 1.0
    private var smoothDirZ = 0.35
    private var initializedSmooth = false
    private var currentAccuracy = CompassAccuracy.MEDIUM

    val isAvailable: Boolean get() = rotationSensor != null || (accelSensor != null && magSensor != null)

    fun start() {
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_GAME)
        } else if (accelSensor != null && magSensor != null) {
            sensorManager.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_GAME)
            sensorManager.registerListener(this, magSensor, SensorManager.SENSOR_DELAY_GAME)
        } else {
            onUpdate(CompassOrientation(accuracy = CompassAccuracy.UNAVAILABLE, hasLiveSensor = false))
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        currentAccuracy = when (accuracy) {
            SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> CompassAccuracy.HIGH
            SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> CompassAccuracy.MEDIUM
            SensorManager.SENSOR_STATUS_ACCURACY_LOW,
            SensorManager.SENSOR_STATUS_UNRELIABLE -> CompassAccuracy.LOW
            else -> CompassAccuracy.MEDIUM
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                emitFromRotationMatrix(rotationMatrix)
            }
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, gravity, 0, 3)
                hasGravity = true
                if (hasGeo && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                    emitFromRotationMatrix(rotationMatrix)
                }
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                hasGeo = true
                if (hasGravity && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                    emitFromRotationMatrix(rotationMatrix)
                }
            }
        }
    }

    private fun currentDisplayRotation(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { context.display?.rotation }.getOrNull() ?: Surface.ROTATION_0
        } else {
            @Suppress("DEPRECATION")
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            @Suppress("DEPRECATION")
            wm.defaultDisplay.rotation
        }
    }

    private fun emitFromRotationMatrix(src: FloatArray) {
        val (axisX, axisY) = when (currentDisplayRotation()) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
        }
        SensorManager.remapCoordinateSystem(src, axisX, axisY, remappedMatrix)

        // Rear camera looks along -Z axis in device coordinates -> columns correspond to world ENU (E, N, U)
        val east = -remappedMatrix[2].toDouble()
        val north = -remappedMatrix[5].toDouble()
        val up = -remappedMatrix[8].toDouble()

        val alpha = 0.20
        if (!initializedSmooth) {
            smoothDirX = east
            smoothDirY = north
            smoothDirZ = up
            initializedSmooth = true
        } else {
            smoothDirX += alpha * (east - smoothDirX)
            smoothDirY += alpha * (north - smoothDirY)
            smoothDirZ += alpha * (up - smoothDirZ)
        }

        val len = sqrt(smoothDirX * smoothDirX + smoothDirY * smoothDirY + smoothDirZ * smoothDirZ)
            .coerceAtLeast(1e-6)
        val nx = smoothDirX / len
        val ny = smoothDirY / len
        val nz = (smoothDirZ / len).coerceIn(-1.0, 1.0)

        val azDeg = AstronomyEngine.normalize360(atan2(nx, ny) * (180.0 / PI))
        val altDeg = asin(nz) * (180.0 / PI)

        onUpdate(
            CompassOrientation(
                azimuthDeg = azDeg,
                altitudeDeg = altDeg,
                accuracy = currentAccuracy,
                hasLiveSensor = true
            )
        )
    }
}
