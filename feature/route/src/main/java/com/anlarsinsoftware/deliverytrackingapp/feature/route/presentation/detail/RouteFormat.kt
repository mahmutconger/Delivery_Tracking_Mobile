package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import java.util.Locale
import kotlin.math.roundToInt

internal object RouteFormat {

    fun duration(seconds: Double): String {
        val totalMinutes = (seconds / 60.0).roundToInt()
        if (totalMinutes < 1) return "1 dk"
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return when {
            hours == 0 -> "$minutes dk"
            minutes == 0 -> "$hours sa"
            else -> "$hours sa $minutes dk"
        }
    }

    fun distance(meters: Double): String = if (meters < 1000) {
        "${meters.roundToInt()} m"
    } else {
        String.format(Locale.getDefault(), "%.1f km", meters / 1000)
    }
}
