package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.list

import androidx.lifecycle.viewModelScope
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.GetCurrentUserSessionUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.SignOutUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.route.ObserveDailyRoutesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@HiltViewModel
class RouteListViewModel @Inject constructor(
    private val getCurrentUserSessionUseCase: GetCurrentUserSessionUseCase,
    private val observeDailyRoutesUseCase: ObserveDailyRoutesUseCase,
    private val signOutUseCase: SignOutUseCase
) : BaseViewModel<RouteListUiState, RouteListUiEvent, RouteListUiEffect>(
    initialState = RouteListUiState()
) {

    private var observeRoutesJob: Job? = null

    init {
        observeRoutes()
    }

    override fun onEvent(event: RouteListUiEvent) {
        when (event) {
            RouteListUiEvent.SignOut -> signOut()
        }
    }

    private fun observeRoutes() {
        viewModelScope.launch {
            when (val sessionResult = getCurrentUserSessionUseCase()) {
                is AppResult.Success -> {
                    val session = sessionResult.data ?: run {
                        updateState {
                            copy(
                                isLoading = false,
                                errorMessage = "Aktif sürücü oturumu bulunamadı."
                            )
                        }
                        return@launch
                    }
                    updateState {
                        copy(driverName = session.displayName.orEmpty())
                    }
                    observeRoutesJob?.cancel()
                    observeRoutesJob = viewModelScope.launch {
                        observeDailyRoutesUseCase(
                            driverId = session.userId,
                            routeDate = LocalDate.now().toString()
                        ).collectLatest { result ->
                            when (result) {
                                is AppResult.Error -> updateState {
                                    copy(
                                        isLoading = false,
                                        errorMessage = result.message
                                    )
                                }

                                AppResult.Loading -> updateState {
                                    copy(isLoading = true)
                                }

                                is AppResult.Success -> updateState {
                                    copy(
                                        isLoading = false,
                                        isFromCache = result.fromCache,
                                        routes = result.data,
                                        errorMessage = null
                                    )
                                }
                            }
                        }
                    }
                }

                is AppResult.Error -> updateState {
                    copy(
                        isLoading = false,
                        errorMessage = sessionResult.message
                    )
                }

                AppResult.Loading -> Unit
            }
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            updateState { copy(isSigningOut = true) }
            signOutUseCase()
            updateState { copy(isSigningOut = false) }
            emitEffect(RouteListUiEffect.NavigateToLogin)
        }
    }
}
