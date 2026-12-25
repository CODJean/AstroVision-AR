package com.astrovision.ar.astro

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

data class ScreenPoint(val x: Float, val y: Float)

data class TargetGuidance(
    val screenAngleRad: Float,
    val angularDistanceDeg: Double,
    val isInFrontAndVisible: Boolean
)

/**
 * Singularity-free 3D unit-vector pinhole projection for AR celestial sky rendering.
 * Handles North wrap-around (`359° -> 0°`) and near-zenith pointing (`+90°`) cleanly.
 */
object SkyProjector {
    private const val DEG_TO_RAD = PI / 180.0

    /**
     * Converts horizontal `(azDeg, altDeg)` to ENU unit vector `(East, North, Up)`.
     */
    private fun toEnuVector(azDeg: Double, altDeg: Double): DoubleArray {
        val az = azDeg * DEG_TO_RAD
        val alt = altDeg * DEG_TO_RAD
        val cosAlt = cos(alt)
        return doubleArrayOf(
            cosAlt * sin(az), // East
            cosAlt * cos(az), // North
            sin(alt)          // Up
        )
    }

    private fun dot(a: DoubleArray, b: DoubleArray): Double = a[0] * b[0] + a[1] * b[1] + a[2] * b[2]

    private fun cross(a: DoubleArray, b: DoubleArray): DoubleArray = doubleArrayOf(
        a[1] * b[2] - a[2] * b[1],
        a[2] * b[0] - a[0] * b[2],
        a[0] * b[1] - a[1] * b[0]
    )

    private fun normalize(v: DoubleArray): DoubleArray {
        val len = kotlin.math.sqrt(dot(v, v)).coerceAtLeast(1e-9)
        return doubleArrayOf(v[0] / len, v[1] / len, v[2] / len)
    }

    private fun cameraBasis(camAzDeg: Double, camAltDeg: Double): Triple<DoubleArray, DoubleArray, DoubleArray> {
        val forward = toEnuVector(camAzDeg, camAltDeg)
        val worldUp = if (kotlin.math.abs(camAltDeg) > 88.5) {
            // Avoid parallel cross product exactly at zenith/nadir
            doubleArrayOf(-sin(camAzDeg * DEG_TO_RAD), -cos(camAzDeg * DEG_TO_RAD), 0.0)
        } else {
            doubleArrayOf(0.0, 0.0, 1.0)
        }
        val right = normalize(cross(forward, worldUp))
        val up = normalize(cross(right, forward))
        return Triple(forward, right, up)
    }

    /**
     * Projects an object at `(objAzDeg, objAltDeg)` onto screen coordinates for a camera
     * pointing at `(camAzDeg, camAltDeg)` with horizontal FOV [hFovDeg].
     * Returns `null` when the object is behind the camera hemisphere.
     */
    fun projectToScreen(
        objAzDeg: Double,
        objAltDeg: Double,
        camAzDeg: Double,
        camAltDeg: Double,
        hFovDeg: Double,
        screenWidth: Float,
        screenHeight: Float
    ): ScreenPoint? {
        if (screenWidth <= 0f || screenHeight <= 0f) return null
        val (forward, right, up) = cameraBasis(camAzDeg, camAltDeg)
        val obj = toEnuVector(objAzDeg, objAltDeg)

        val z = dot(obj, forward)
        if (z <= 0.08) return null // behind camera plane

        val x = dot(obj, right)
        val y = dot(obj, up)

        val focalPx = (screenWidth / 2.0) / tan((hFovDeg.coerceIn(25.0, 110.0) * 0.5) * DEG_TO_RAD)
        val sx = (screenWidth / 2.0) + (x / z) * focalPx
        val sy = (screenHeight / 2.0) - (y / z) * focalPx
        return ScreenPoint(sx.toFloat(), sy.toFloat())
    }

    /**
     * Computes a directional arrow angle (radians in screen coordinates where `0 = right`,
     * `PI/2 = down`, `-PI/2 = up`) pointing from the center of the view toward a target body.
     */
    fun computeTargetGuidance(
        targetAzDeg: Double,
        targetAltDeg: Double,
        camAzDeg: Double,
        camAltDeg: Double
    ): TargetGuidance {
        val (forward, right, up) = cameraBasis(camAzDeg, camAltDeg)
        val obj = toEnuVector(targetAzDeg, targetAltDeg)
        val z = dot(obj, forward)
        val x = dot(obj, right)
        val y = dot(obj, up)
        val sep = AstronomyEngine.angularSeparationDeg(camAzDeg, camAltDeg, targetAzDeg, targetAltDeg)
        val angle = atan2(-y, x).toFloat()
        return TargetGuidance(
            screenAngleRad = angle,
            angularDistanceDeg = sep,
            isInFrontAndVisible = z > 0.25 && sep < 24.0
        )
    }
}
