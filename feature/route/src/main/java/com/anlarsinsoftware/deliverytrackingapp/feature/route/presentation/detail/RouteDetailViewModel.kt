package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route.DownloadOfflineRegionUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route.ObserveRouteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class RouteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeRouteUseCase: ObserveRouteUseCase,
    private val downloadOfflineRegionUseCase: DownloadOfflineRegionUseCase
) : BaseViewModel<RouteDetailUiState, RouteDetailUiEvent, RouteDetailUiEffect>(
    initialState = RouteDetailUiState()
) {

    private val routeId: String = checkNotNull(savedStateHandle["routeId"])
    private var hasDownloadedOfflineRegion = false

    init {
        viewModelScope.launch {
            observeRouteUseCase(routeId).collectLatest { result ->
                when (result) {
                    is AppResult.Error -> updateState {
                        copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }

                    AppResult.Loading -> updateState { copy(isLoading = true) }

                    is AppResult.Success -> {
                        updateState {
                            copy(
                                isLoading = false,
                                isFromCache = result.fromCache,
                                route = result.data,
                                errorMessage = null
                            )
                        }
                        if (!hasDownloadedOfflineRegion) {
                            hasDownloadedOfflineRegion = true
                            downloadOfflineRegionUseCase(result.data)
                        }
                    }
                }
            }
        }
    }

    override fun onEvent(event: RouteDetailUiEvent) = Unit
}
