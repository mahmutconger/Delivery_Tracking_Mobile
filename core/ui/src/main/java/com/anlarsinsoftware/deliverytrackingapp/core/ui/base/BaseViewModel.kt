package com.anlarsinsoftware.deliverytrackingapp.core.ui.base

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

abstract class BaseViewModel<STATE : UiState, EVENT : UiEvent, EFFECT : UiEffect>(
    initialState: STATE
) : ViewModel() {

    private val _uiState = MutableStateFlow(initialState)
    val uiState = _uiState.asStateFlow()

    private val _uiEffect = MutableSharedFlow<EFFECT>()
    val uiEffect = _uiEffect.asSharedFlow()

    protected fun updateState(reducer: STATE.() -> STATE) {
        _uiState.update { currentState ->
            currentState.reducer()
        }
    }

    protected suspend fun emitEffect(effect: EFFECT) {
        _uiEffect.emit(effect)
    }

    abstract fun onEvent(event: EVENT)
}
