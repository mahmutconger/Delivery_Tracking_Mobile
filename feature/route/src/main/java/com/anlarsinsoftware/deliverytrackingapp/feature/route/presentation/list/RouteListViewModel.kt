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
            RouteListUiEvent.Refresh -> refresh()
        }
    }

    private fun refresh() {
        if (uiState.value.isRefreshing) return
        observeRoutes(isManualRefresh = true)
    }

    /**
     * Rota akışını kurar; [isManualRefresh] ile çağrıldığında mevcut dinleyiciyi kapatıp
     * baştan kurar.
     *
     * Firestore dinleyicisi zaten canlı olduğu için normalde veri kendiliğinden güncelleniyor.
     * Yenile'nin asıl işi, dinleyici bir hatayla (izin, ağ) sonlandığında ya da oturum bilgisi
     * değiştiğinde akışı yeniden ayağa kaldırmak.
     */
    private fun observeRoutes(isManualRefresh: Boolean = false) {
        observeRoutesJob?.cancel()
        observeRoutesJob = viewModelScope.launch {
            if (isManualRefresh) {
                updateState { copy(isRefreshing = true, errorMessage = null) }
            }
            when (val sessionResult = getCurrentUserSessionUseCase()) {
                is AppResult.Success -> {
                    val session = sessionResult.data ?: run {
                        updateState {
                            copy(
                                isLoading = false,
                                isRefreshing = false,
                                errorMessage = "Aktif sürücü oturumu bulunamadı."
                            )
                        }
                        return@launch
                    }
                    updateState {
                        copy(driverName = session.displayName.orEmpty())
                    }
                    observeDailyRoutesUseCase(
                        driverId = session.userId,
                        routeDate = LocalDate.now().toString()
                    ).collectLatest { result ->
                        when (result) {
                            is AppResult.Error -> updateState {
                                copy(
                                    isLoading = false,
                                    isRefreshing = false,
                                    errorMessage = result.message
                                )
                            }

                            AppResult.Loading -> updateState {
                                // Yenilemede liste ekranda kalsın, tam ekran göstergeye dönmesin.
                                copy(isLoading = if (isManualRefresh) isLoading else true)
                            }

                            is AppResult.Success -> updateState {
                                copy(
                                    isLoading = false,
                                    isRefreshing = false,
                                    isFromCache = result.fromCache,
                                    routes = result.data,
                                    errorMessage = null
                                )
                            }
                        }
                    }
                }

                is AppResult.Error -> updateState {
                    copy(
                        isLoading = false,
                        isRefreshing = false,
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
