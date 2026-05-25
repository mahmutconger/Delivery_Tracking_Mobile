package com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth

import javax.inject.Inject

data class ValidationResult(
    val isSuccess: Boolean,
    val emailError: String? = null,
    val passwordError: String? = null
)

class ValidateCredentialsUseCase @Inject constructor() {
    operator fun invoke(email: String, password: String): ValidationResult {
        val emailError = when {
            email.isBlank() -> "E-posta alanı boş bırakılamaz."
            !Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$").matches(email) ->
                "Geçerli bir e-posta adresi girin."
            else -> null
        }
        val passwordError = when {
            password.isBlank() -> "Şifre alanı boş bırakılamaz."
            password.length < 6 -> "Şifre en az 6 karakter olmalıdır."
            else -> null
        }

        return ValidationResult(
            isSuccess = emailError == null && passwordError == null,
            emailError = emailError,
            passwordError = passwordError
        )
    }
}
