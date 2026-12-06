package com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.AnimatedReveal
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.FullScreenLoading
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumHeroCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumInfoCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumPrimaryButton
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumScreenBackground
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTextField
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.R

@Composable
fun RegisterRoute(
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RegisterScreen(
        uiState = uiState,
        onDisplayNameChanged = { viewModel.onEvent(RegisterUiEvent.DisplayNameChanged(it)) },
        onEmailChanged = { viewModel.onEvent(RegisterUiEvent.EmailChanged(it)) },
        onPasswordChanged = { viewModel.onEvent(RegisterUiEvent.PasswordChanged(it)) },
        onConfirmPasswordChanged = { viewModel.onEvent(RegisterUiEvent.ConfirmPasswordChanged(it)) },
        onSubmit = { viewModel.onEvent(RegisterUiEvent.Submit) }
    )
}

@Composable
private fun RegisterScreen(
    uiState: RegisterUiState,
    onDisplayNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    if (uiState.isLoading) {
        FullScreenLoading()
        return
    }

    PremiumScreenBackground(modifier = Modifier.fillMaxSize()) {
        RegisterContent(
            uiState = uiState,
            onDisplayNameChanged = onDisplayNameChanged,
            onEmailChanged = onEmailChanged,
            onPasswordChanged = onPasswordChanged,
            onConfirmPasswordChanged = onConfirmPasswordChanged,
            onSubmit = onSubmit,
            innerPadding = PaddingValues(0.dp)
        )
    }
}

@Composable
private fun RegisterContent(
    uiState: RegisterUiState,
    onDisplayNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    innerPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(innerPadding)
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        AnimatedReveal {
            PremiumHeroCard(
                title = stringResource(R.string.register_title),
                subtitle = stringResource(R.string.register_subtitle),
                badgeText = stringResource(R.string.register_badge),
                footer = {
                    Text(
                        text = stringResource(R.string.register_hero_footer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.84f)
                    )
                }
            )
        }

        AnimatedReveal(index = 1) {
            PremiumCard {
                Text(
                    text = stringResource(R.string.register_form_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(R.string.register_form_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))

                PremiumTextField(
                    value = uiState.displayName,
                    onValueChange = onDisplayNameChanged,
                    label = stringResource(R.string.register_display_name_label),
                    isError = uiState.displayNameError != null
                )
                uiState.displayNameError?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                PremiumTextField(
                    value = uiState.email,
                    onValueChange = onEmailChanged,
                    label = stringResource(R.string.auth_email_label),
                    isError = uiState.emailError != null
                )
                uiState.emailError?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                PremiumTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChanged,
                    label = stringResource(R.string.auth_password_label),
                    isError = uiState.passwordError != null,
                    visualTransformation = PasswordVisualTransformation()
                )
                uiState.passwordError?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                PremiumTextField(
                    value = uiState.confirmPassword,
                    onValueChange = onConfirmPasswordChanged,
                    label = stringResource(R.string.register_confirm_password_label),
                    isError = uiState.confirmPasswordError != null,
                    visualTransformation = PasswordVisualTransformation()
                )
                uiState.confirmPasswordError?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                uiState.errorMessage?.let { message ->
                    PremiumInfoCard(
                        title = stringResource(R.string.register_error_title),
                        description = message
                    )
                }

                PremiumPrimaryButton(
                    text = stringResource(R.string.register_action_create_account),
                    onClick = onSubmit
                )
            }
        }
    }
}
