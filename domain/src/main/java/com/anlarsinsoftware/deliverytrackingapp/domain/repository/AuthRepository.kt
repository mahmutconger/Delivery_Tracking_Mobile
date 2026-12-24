package com.anlarsinsoftware.deliverytrackingapp.domain.repository

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signUp(
        email: String,
        password: String,
        displayName: String
    ): AppResult<DriverSession>
    suspend fun signIn(email: String, password: String): AppResult<DriverSession>
    suspend fun signOut(): AppResult<Unit>
    fun observeAuthState(): Flow<DriverSession?>
    suspend fun getCurrentUserSession(): AppResult<DriverSession?>
    suspend fun updateDisplayName(displayName: String): AppResult<Unit>
}
