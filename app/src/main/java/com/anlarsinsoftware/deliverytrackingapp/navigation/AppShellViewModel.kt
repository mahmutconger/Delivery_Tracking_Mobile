package com.anlarsinsoftware.deliverytrackingapp.navigation

import androidx.lifecycle.viewModelScope
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEffect
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiEvent
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.UiState
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.GetCurrentUserSessionUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.ObserveAuthStateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

enum class SessionGateState {
    CHECKING,
    AUTHENTICATED,
    UNAUTHENTICATED
}

data class AppShellUiState(
    val sessionGateState: SessionGateState = SessionGateState.CHECKING,
    val currentSession: DriverSession? = null,
    val isInitialSessionCheckCompleted: Boolean = false
) : UiState {
    val isAuthenticated: Boolean
        get() = currentSession != null

    val isLoading: Boolean
        get() = sessionGateState == SessionGateState.CHECKING
}

sealed interface AppShellUiEvent : UiEvent

sealed interface AppShellUiEffect : UiEffect

@HiltViewModel
class AppShellViewModel @Inject constructor(
    private val getCurrentUserSessionUseCase: GetCurrentUserSessionUseCase,
    private val observeAuthStateUseCase: ObserveAuthStateUseCase
) : BaseViewModel<AppShellUiState, AppShellUiEvent, AppShellUiEffect>(
    initialState = AppShellUiState()
) {

    init {
        bootstrapSessionState()
    }

    override fun onEvent(event: AppShellUiEvent) = Unit

    private fun bootstrapSessionState() {
        viewModelScope.launch {
            when (val result = getCurrentUserSessionUseCase()) {
                is AppResult.Success -> {
                    val session = result.data
                    updateState {
                        copy(
                            sessionGateState = if (session != null) {
                                SessionGateState.AUTHENTICATED
                            } else {
                                SessionGateState.UNAUTHENTICATED
                            },
                            currentSession = session,
                            isInitialSessionCheckCompleted = true
                        )
                    }
                }

                is AppResult.Error -> {
                    updateState {
                        copy(
                            sessionGateState = SessionGateState.UNAUTHENTICATED,
                            currentSession = null,
                            isInitialSessionCheckCompleted = true
                        )
                    }
                }

                AppResult.Loading -> Unit
            }

            observeAuthState()
        }
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            observeAuthStateUseCase().collectLatest { session ->
                updateState {
                    copy(
                        sessionGateState = if (session != null) {
                            SessionGateState.AUTHENTICATED
                        } else {
                            SessionGateState.UNAUTHENTICATED
                        },
                        currentSession = session,
                        isInitialSessionCheckCompleted = true
                    )
                }
            }
        }
    }
}
