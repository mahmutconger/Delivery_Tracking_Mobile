package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth

import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DriverSession
import com.anlarsinsoftware.deliverytrackingapp.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCurrentUserSessionUseCaseTest {

    @Test
    fun `kullanici oturumu repodan use case katmanina aynen aktarilir`() = runTest {
        val beklenenSonuc = AppResult.Success(
            DriverSession(
                userId = "surucu-1",
                displayName = "Sürücü Test",
                email = "surucu@test.com"
            )
        )
        val useCase = GetCurrentUserSessionUseCase(
            authRepository = FakeAuthRepository(beklenenSonuc)
        )

        val gercekSonuc = useCase()

        assertEquals(beklenenSonuc, gercekSonuc)
    }

    private class FakeAuthRepository(
        private val result: AppResult<DriverSession?>
    ) : AuthRepository {
        override suspend fun signUp(email: String, password: String, displayName: String) =
            AppResult.Error("Yok")
        override suspend fun signIn(email: String, password: String) = AppResult.Error("Yok")
        override suspend fun signOut() = AppResult.Success(Unit)
        override fun observeAuthState() = kotlinx.coroutines.flow.emptyFlow<DriverSession?>()
        override suspend fun getCurrentUserSession(): AppResult<DriverSession?> = result
        override suspend fun updateDisplayName(displayName: String) = AppResult.Success(Unit)
    }
}
