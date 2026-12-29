package com.example.utilities.domain

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Kotlin spherical great-circle Qibla bearing & distance calculator.
 * Kaaba reference coordinates: 21.4225° N, 39.8262° E.
 */
object QiblaCalculator {

    const val KAABA_LATITUDE = 21.4225
    const val KAABA_LONGITUDE = 39.8262
    private const val EARTH_RADIUS_KM = 6371.0
    private const val D2R = PI / 180.0
    private const val R2D = 180.0 / PI

    /**
     * Returns clockwise Qibla bearing from True North in [0.0, 360.0).
     */
    fun bearingToKaabaDegrees(latitude: Double, longitude: Double): Double {
        val phi1 = latitude * D2R
        val phi2 = KAABA_LATITUDE * D2R
        val deltaLambda = (KAABA_LONGITUDE - longitude) * D2R

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val theta = atan2(y, x) * R2D
        return normalizeDegrees(theta)
    }

    /**
     * Returns great-circle distance from (latitude, longitude) to the Kaaba in kilometers.
     */
    fun distanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val phi1 = latitude * D2R
        val phi2 = KAABA_LATITUDE * D2R
        val dPhi = (KAABA_LATITUDE - latitude) * D2R
        val dLambda = (KAABA_LONGITUDE - longitude) * D2R
        val a = sin(dPhi / 2) * sin(dPhi / 2) +
            cos(phi1) * cos(phi2) * sin(dLambda / 2) * sin(dLambda / 2)
        val c = 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
        return EARTH_RADIUS_KM * c
    }

    /**
     * Converts magnetic azimuth to true-north heading using GeomagneticField declination.
     */
    fun applyMagneticDeclination(magneticAzimuthDeg: Double, declinationDeg: Double): Double {
        return normalizeDegrees(magneticAzimuthDeg + declinationDeg)
    }

    /**
     * Computes angle from device top toward Qibla in [0.0, 360.0).
     */
    fun relativeQiblaAngle(qiblaBearingDeg: Double, trueHeadingDeg: Double): Double {
        return normalizeDegrees(qiblaBearingDeg - trueHeadingDeg)
    }

    fun normalizeDegrees(angle: Double): Double {
        val mod = angle % 360.0
        return if (mod < 0.0) mod + 360.0 else mod
    }

    fun cardinalDirection(bearingDeg: Double): Pair<String, String> {
        val b = normalizeDegrees(bearingDeg)
        return when {
            b >= 337.5 || b < 22.5 -> "N" to "উত্তর"
            b < 67.5 -> "NE" to "উত্তর-পূর্ব"
            b < 112.5 -> "E" to "পূর্ব"
            b < 157.5 -> "SE" to "দক্ষিণ-পূর্ব"
            b < 202.5 -> "S" to "দক্ষিণ"
            b < 247.5 -> "SW" to "দক্ষিণ-পশ্চিম"
            b < 292.5 -> "W" to "পশ্চিম"
            else -> "NW" to "উত্তর-পশ্চিম"
        }
    }
}
