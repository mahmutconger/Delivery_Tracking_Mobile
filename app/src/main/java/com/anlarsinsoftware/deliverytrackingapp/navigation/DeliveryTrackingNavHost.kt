package com.anlarsinsoftware.deliverytrackingapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.FullScreenLoading
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.navigation.AUTH_ROUTE
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.navigation.authScreen
import com.anlarsinsoftware.deliverytrackingapp.feature.delivery.navigation.deliveryScreen
import com.anlarsinsoftware.deliverytrackingapp.feature.route.navigation.PROFILE_ROUTE
import com.anlarsinsoftware.deliverytrackingapp.feature.route.navigation.ROUTE_LIST_ROUTE
import com.anlarsinsoftware.deliverytrackingapp.feature.route.navigation.routeGraph
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.navigation.TRACKING_ROUTE
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.navigation.trackingScreen
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.service.DriverLocationForegroundService

private const val SPLASH_ROUTE = "splash"

@Composable
fun DeliveryTrackingNavHost(
    viewModel: AppShellViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    if (uiState.isLoading) {
        DeliveryTrackingSplash()
        return
    }

    LaunchedEffect(uiState.sessionGateState, uiState.isInitialSessionCheckCompleted) {
        if (!uiState.isInitialSessionCheckCompleted) return@LaunchedEffect

        if (uiState.isAuthenticated) {
            if (navController.currentDestination?.route != ROUTE_LIST_ROUTE) {
                navController.navigateAndClearBackStack(ROUTE_LIST_ROUTE)
            }
        } else {
            DriverLocationForegroundService.stop(context)
            if (navController.currentDestination?.route != AUTH_ROUTE) {
                navController.navigateAndClearBackStack(AUTH_ROUTE)
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = SPLASH_ROUTE
    ) {
        composable(route = SPLASH_ROUTE) {
            DeliveryTrackingSplash()
        }
        authScreen(navController = navController)
        routeGraph(
            onOpenRoute = { routeId ->
                navController.navigate("route_detail/$routeId")
            },
            onOpenTracking = {
                navController.navigate(TRACKING_ROUTE)
            },
            onOpenDelivery = { routeId, stopId ->
                navController.navigate("delivery/$routeId/$stopId")
            },
            onOpenProfile = {
                navController.navigate(PROFILE_ROUTE)
            }
        )
        trackingScreen()
        deliveryScreen(
            onNavigateBack = {
                navController.popBackStack()
            }
        )
    }
}

@Composable
private fun DeliveryTrackingSplash() {
    FullScreenLoading()
}

private fun NavHostController.navigateAndClearBackStack(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationId) {
            inclusive = true
        }
        launchSingleTop = true
    }
}
