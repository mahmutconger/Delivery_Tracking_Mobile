package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.profile

import androidx.lifecycle.viewModelScope
import com.anlarsinsoftware.deliverytrackingapp.core.common.result.AppResult
import com.anlarsinsoftware.deliverytrackingapp.core.ui.base.BaseViewModel
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.GetCurrentUserSessionUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.SignOutUseCase
import com.anlarsinsoftware.deliverytrackingapp.domain.usecase.auth.UpdateDisplayNameUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getCurrentUserSessionUseCase: GetCurrentUserSessionUseCase,
    private val updateDisplayNameUseCase: UpdateDisplayNameUseCase,
    private val signOutUseCase: SignOutUseCase
) : BaseViewModel<ProfileUiState, ProfileUiEvent, ProfileUiEffect>(
    initialState = ProfileUiState()
) {

    init {
        loadSession()
    }

    override fun onEvent(event: ProfileUiEvent) {
        when (event) {
            is ProfileUiEvent.DisplayNameChanged -> updateState { copy(displayName = event.value, successMessage = null, errorMessage = null) }
            ProfileUiEvent.Save -> save()
            ProfileUiEvent.SignOut -> signOut()
        }
    }

    private fun loadSession() {
        viewModelScope.launch {
            when (val result = getCurrentUserSessionUseCase()) {
                is AppResult.Success -> {
                    val session = result.data
                    updateState {
                        copy(
                            isLoading = false,
                            displayName = session?.displayName.orEmpty(),
                            email = session?.email.orEmpty(),
                            phoneNumber = session?.phoneNumber.orEmpty()
                        )
                    }
                }
                is AppResult.Error -> updateState { copy(isLoading = false) }
                AppResult.Loading -> Unit
            }
        }
    }

    private fun save() {
        viewModelScope.launch {
            updateState { copy(isSaving = true, errorMessage = null, successMessage = null) }
            when (val result = updateDisplayNameUseCase(uiState.value.displayName.trim())) {
                is AppResult.Success -> updateState {
                    copy(isSaving = false, successMessage = "Bilgileriniz başarıyla kaydedildi.")
                }
                is AppResult.Error -> updateState {
                    copy(isSaving = false, errorMessage = result.message)
                }
                AppResult.Loading -> Unit
            }
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            signOutUseCase()
            emitEffect(ProfileUiEffect.NavigateToLogin)
        }
    }
}
