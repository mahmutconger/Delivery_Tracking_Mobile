package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.list

import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute

data class RouteListUiState(
    val isLoading: Boolean = true,
    /** Kullanıcı Yenile'ye bastığında true; ilk açılıştaki [isLoading] ile karışmasın diye ayrı. */
    val isRefreshing: Boolean = false,
    val isFromCache: Boolean = false,
    val isSigningOut: Boolean = false,
    val driverName: String = "",
    val routes: List<DailyRoute> = emptyList(),
    val errorMessage: String? = null
) : UiState

sealed interface RouteListUiEvent : UiEvent {
    data object SignOut : RouteListUiEvent

    data object Refresh : RouteListUiEvent
}

sealed interface RouteListUiEffect : UiEffect {
    data object NavigateToLogin : RouteListUiEffect
}
