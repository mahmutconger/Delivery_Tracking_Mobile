package com.anlarsinsoftware.deliverytrackingapp.feature.tracking.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

data class TrackingPermissionUiState(
    val hasForegroundLocation: Boolean = false,
    val hasBackgroundLocation: Boolean = false,
    val hasNotificationPermission: Boolean = false
) : UiState

sealed interface TrackingPermissionUiEvent : UiEvent {
    data object Refresh : TrackingPermissionUiEvent
}

sealed interface TrackingPermissionUiEffect : UiEffect

@HiltViewModel
class TrackingPermissionViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : BaseViewModel<TrackingPermissionUiState, TrackingPermissionUiEvent, TrackingPermissionUiEffect>(
    initialState = TrackingPermissionUiState()
) {

    init {
        refreshState()
    }

    override fun onEvent(event: TrackingPermissionUiEvent) {
        when (event) {
            TrackingPermissionUiEvent.Refresh -> refreshState()
        }
    }

    private fun refreshState() {
        updateState {
            copy(
                hasForegroundLocation = context.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) ||
                    context.hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION),
                hasBackgroundLocation = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                    context.hasPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
                hasNotificationPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    context.hasPermission(Manifest.permission.POST_NOTIFICATIONS)
            )
        }
    }
}

private fun Context.hasPermission(permission: String): Boolean {
    return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
}
