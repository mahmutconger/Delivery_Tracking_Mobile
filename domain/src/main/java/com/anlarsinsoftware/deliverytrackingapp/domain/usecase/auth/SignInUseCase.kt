package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): AppResult<DriverSession> {
        return authRepository.signIn(email = email, password = password)
    }
}
