package com.anlarsinsoftware.deliverytrackingapp.core.common.result

sealed interface AppResult<out T> {
    data object Loading : AppResult<Nothing>

    data class Success<T>(
        val data: T,
        val fromCache: Boolean = false
    ) : AppResult<T>

    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : AppResult<Nothing>
}
