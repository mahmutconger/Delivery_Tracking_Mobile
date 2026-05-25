package com.anlarsinsoftware.deliverytrackingapp.feature.delivery.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.anlarsinsoftware.deliverytrackingapp.feature.delivery.presentation.DeliveryRoute

const val DELIVERY_ROUTE = "delivery"

fun NavGraphBuilder.deliveryScreen(
    onNavigateBack: () -> Unit
) {
    composable(
        route = "$DELIVERY_ROUTE/{routeId}/{stopId}",
        arguments = listOf(
            navArgument("routeId") { type = NavType.StringType },
            navArgument("stopId") { type = NavType.StringType }
        )
    ) {
        DeliveryRoute(onNavigateBack = onNavigateBack)
    }
}
