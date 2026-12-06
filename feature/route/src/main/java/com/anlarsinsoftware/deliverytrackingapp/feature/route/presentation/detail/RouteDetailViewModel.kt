package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anlarsinsoftware.deliverytrackingapp.core.common.coroutine.DispatcherProvider
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.domain.model.GeoPoint
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route.BuildNavigationLinksUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route.DownloadOfflineRegionUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route.ObserveRouteUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route.OptimizeRouteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class RouteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeRouteUseCase: ObserveRouteUseCase,
    private val downloadOfflineRegionUseCase: DownloadOfflineRegionUseCase,
    private val optimizeRouteUseCase: OptimizeRouteUseCase,
    private val buildNavigationLinksUseCase: BuildNavigationLinksUseCase,
    private val dispatcherProvider: DispatcherProvider
) : BaseViewModel<RouteDetailUiState, RouteDetailUiEvent, RouteDetailUiEffect>(
    initialState = RouteDetailUiState()
) {

    private val routeId: String = checkNotNull(savedStateHandle["routeId"])
    private var hasDownloadedOfflineRegion = false
    private var driverPoint: GeoPoint? = null
    private var optimizationJob: Job? = null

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
                        optimize()
                        if (!hasDownloadedOfflineRegion) {
                            hasDownloadedOfflineRegion = true
                            downloadOfflineRegionUseCase(result.data)
                        }
                    }
                }
            }
        }
    }

    override fun onEvent(event: RouteDetailUiEvent) {
        when (event) {
            is RouteDetailUiEvent.DriverLocationResolved -> {
                val resolved = GeoPoint(event.latitude, event.longitude)
                if (resolved != driverPoint) {
                    driverPoint = resolved
                    optimize()
                }
            }

            RouteDetailUiEvent.OptimizeRequested -> optimize()

            is RouteDetailUiEvent.StartNavigationPart -> viewModelScope.launch {
                uiState.value.navigationLinks
                    .getOrNull(event.partIndex)
                    ?.let { link -> emitEffect(RouteDetailUiEffect.OpenNavigation(link.url)) }
            }
        }
    }

    private fun optimize() {
        val route = uiState.value.route ?: return
        optimizationJob?.cancel()
        optimizationJob = viewModelScope.launch {
            updateState { copy(isOptimizing = true) }
            val plan = withContext(dispatcherProvider.default) {
                optimizeRouteUseCase(route, driverPoint)
            }
            val links = plan?.let(buildNavigationLinksUseCase::invoke).orEmpty()
            updateState {
                copy(
                    isOptimizing = false,
                    plan = plan,
                    navigationLinks = links
                )
            }
        }
    }
}
