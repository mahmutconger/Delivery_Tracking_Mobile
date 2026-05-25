package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidateCredentialsUseCaseTest {

    private val useCase = ValidateCredentialsUseCase()

    @Test
    fun `gecerli e_posta ve sifre icin basarili sonuc doner`() {
        val result = useCase(
            email = "surucu@test.com",
            password = "123456"
        )

        assertTrue(result.isSuccess)
    }

    @Test
    fun `gecersiz e_posta icin hata doner`() {
        val result = useCase(
            email = "surucu-test.com",
            password = "123456"
        )

        assertFalse(result.isSuccess)
    }
}
