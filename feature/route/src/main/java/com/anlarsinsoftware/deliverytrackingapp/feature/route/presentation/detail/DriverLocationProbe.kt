package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices

/**
 * Rota optimizasyonunun sürücünün bulunduğu noktadan başlaması için son bilinen
 * konumu okur. İzin yoksa sessizce devre dışı kalır; plan ilk duraktan başlar.
 */
@Composable
internal fun DriverLocationProbe(onLocationResolved: (Double, Double) -> Unit) {
    val context = LocalContext.current
    val callback = rememberUpdatedState(onLocationResolved)

    LaunchedEffect(Unit) {
        if (!context.hasLocationPermission()) return@LaunchedEffect
        requestLastLocation(context) { latitude, longitude ->
            callback.value(latitude, longitude)
        }
    }
}

@SuppressLint("MissingPermission")
private fun requestLastLocation(
    context: Context,
    onLocationResolved: (Double, Double) -> Unit
) {
    runCatching {
        LocationServices.getFusedLocationProviderClient(context)
            .lastLocation
            .addOnSuccessListener { location ->
                location?.let { onLocationResolved(it.latitude, it.longitude) }
            }
    }
}

private fun Context.hasLocationPermission(): Boolean {
    val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
    val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
    return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
}
