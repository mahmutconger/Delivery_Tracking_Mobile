package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.AuthRepository
import javax.inject.Inject

class UpdateDisplayNameUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(displayName: String): AppResult<Unit> =
        authRepository.updateDisplayName(displayName)
}
