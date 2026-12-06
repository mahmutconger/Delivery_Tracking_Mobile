package com.anlarsinsoftware.deliverytrackingapp.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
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
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumSecondaryButton
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTextField
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.DeliveryTrackingAppTheme
import com.anlarsinsoftware.deliverytrackingapp.feature.auth.R

@Composable
fun AuthRoute(
    onNavigateRegister: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AuthScreen(
        uiState = uiState,
        onEmailChanged = { viewModel.onEvent(AuthUiEvent.EmailChanged(it)) },
        onPasswordChanged = { viewModel.onEvent(AuthUiEvent.PasswordChanged(it)) },
        onSubmit = { viewModel.onEvent(AuthUiEvent.Submit) },
        onNavigateRegister = onNavigateRegister
    )
}

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onNavigateRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        FullScreenLoading(modifier = modifier)
        return
    }

    PremiumScreenBackground(
        modifier = modifier.fillMaxSize()
    ) {
        AuthScreenContent(
            uiState = uiState,
            onEmailChanged = onEmailChanged,
            onPasswordChanged = onPasswordChanged,
            onSubmit = onSubmit,
            onNavigateRegister = onNavigateRegister,
            innerPadding = PaddingValues(0.dp)
        )
    }
}

@Composable
private fun AuthScreenContent(
    uiState: AuthUiState,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onNavigateRegister: () -> Unit,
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
                title = stringResource(R.string.auth_title),
                subtitle = stringResource(R.string.auth_subtitle),
                badgeText = stringResource(R.string.auth_badge),
                footer = {
                    Text(
                        text = stringResource(R.string.auth_hero_footer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.84f)
                    )
                }
            )
        }

        AnimatedReveal(index = 1) {
            PremiumCard {
                Text(
                    text = stringResource(R.string.auth_form_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(R.string.auth_form_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))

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

                uiState.errorMessage?.let { message ->
                    PremiumInfoCard(
                        title = stringResource(R.string.auth_login_error_title),
                        description = message
                    )
                }

                PremiumPrimaryButton(
                    text = stringResource(R.string.auth_action_login),
                    onClick = onSubmit
                )
                PremiumSecondaryButton(
                    text = stringResource(R.string.auth_action_go_register),
                    onClick = onNavigateRegister
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AuthScreenPreview() {
    DeliveryTrackingAppTheme {
        AuthScreen(
            uiState = AuthUiState(
                isLoading = false,
                email = "surucu@example.com",
                password = "123456"
            ),
            onEmailChanged = {},
            onPasswordChanged = {},
            onSubmit = {},
            onNavigateRegister = {}
        )
    }
}
