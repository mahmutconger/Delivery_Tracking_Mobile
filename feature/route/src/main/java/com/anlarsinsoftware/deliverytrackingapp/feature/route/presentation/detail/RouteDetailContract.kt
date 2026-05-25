package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute

data class RouteDetailUiState(
    val isLoading: Boolean = true,
    val isFromCache: Boolean = false,
    val route: DailyRoute? = null,
    val errorMessage: String? = null
) : UiState

sealed interface RouteDetailUiEvent : UiEvent

sealed interface RouteDetailUiEffect : UiEffect
