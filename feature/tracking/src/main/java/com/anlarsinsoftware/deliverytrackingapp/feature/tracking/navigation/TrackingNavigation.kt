package com.anlarsinsoftware.deliverytrackingapp.feature.tracking.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.presentation.TrackingPermissionRoute

const val TRACKING_ROUTE = "tracking_permissions"

fun NavGraphBuilder.trackingScreen() {
    composable(route = TRACKING_ROUTE) {
        TrackingPermissionRoute()
    }
}
