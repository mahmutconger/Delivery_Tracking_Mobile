package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth

import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAuthStateUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<DriverSession?> = authRepository.observeAuthState()
}
