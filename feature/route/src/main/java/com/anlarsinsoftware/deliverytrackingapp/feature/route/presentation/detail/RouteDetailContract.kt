package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStop
import com.anlarsinsoftware.deliverytrackingapp.domain.model.NavigationLink
import com.anlarsinsoftware.deliverytrackingapp.domain.model.OptimizedRoutePlan

data class RouteDetailUiState(
    val isLoading: Boolean = true,
    val isFromCache: Boolean = false,
    val route: DailyRoute? = null,
    val errorMessage: String? = null,
    val isOptimizing: Boolean = false,
    val plan: OptimizedRoutePlan? = null,
    val navigationLinks: List<NavigationLink> = emptyList()
) : UiState {

    /** Plan varsa duraklar optimize sırayla, teslim edilenler sona alınarak listelenir. */
    val displayStops: List<DeliveryStop>
        get() {
            val activePlan = plan ?: return route?.stops.orEmpty()
            val plannedIds = activePlan.orderedStops.map { it.stopId }.toSet()
            val remaining = route?.stops.orEmpty().filterNot { it.stopId in plannedIds }
            return activePlan.orderedStops + remaining
        }

    fun optimizedPositionOf(stopId: String): Int? =
        plan?.orderedStops?.indexOfFirst { it.stopId == stopId }
            ?.takeIf { it >= 0 }
            ?.plus(1)
}

sealed interface RouteDetailUiEvent : UiEvent {
    data class DriverLocationResolved(
        val latitude: Double,
        val longitude: Double
    ) : RouteDetailUiEvent

    data object OptimizeRequested : RouteDetailUiEvent

    data class StartNavigationPart(val partIndex: Int) : RouteDetailUiEvent
}

sealed interface RouteDetailUiEffect : UiEffect {
    data class OpenNavigation(val url: String) : RouteDetailUiEffect
}
