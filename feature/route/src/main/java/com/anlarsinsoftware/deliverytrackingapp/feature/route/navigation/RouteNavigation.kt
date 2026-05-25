package com.anlarsinsoftware.deliverytrackingapp.feature.route.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail.RouteDetailRoute
import com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.list.RouteListRoute
import com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.profile.ProfileRoute

const val ROUTE_LIST_ROUTE = "route_list"
const val ROUTE_DETAIL_ROUTE = "route_detail"
const val PROFILE_ROUTE = "profile"

fun NavGraphBuilder.routeGraph(
    onOpenRoute: (String) -> Unit,
    onOpenTracking: () -> Unit,
    onOpenDelivery: (String, String) -> Unit,
    onOpenProfile: () -> Unit
) {
    composable(route = ROUTE_LIST_ROUTE) {
        RouteListRoute(
            onOpenRoute = onOpenRoute,
            onOpenTracking = onOpenTracking,
            onOpenProfile = onOpenProfile
        )
    }
    composable(
        route = "$ROUTE_DETAIL_ROUTE/{routeId}",
        arguments = listOf(
            navArgument("routeId") {
                type = NavType.StringType
            }
        )
    ) {
        RouteDetailRoute(
            onOpenDelivery = onOpenDelivery
        )
    }
    composable(route = PROFILE_ROUTE) {
        ProfileRoute()
    }
}
