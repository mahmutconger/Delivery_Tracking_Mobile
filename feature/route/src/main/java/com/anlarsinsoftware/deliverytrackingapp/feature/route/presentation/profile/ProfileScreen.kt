package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumSectionHeader
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTextField
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTone
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.PureWhite
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate600
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Violet700
import com.anlarsinsoftware.deliverytrackingapp.feature.route.R

@Composable
fun ProfileRoute(
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        FullScreenLoading()
        return
    }

    ProfileScreen(
        uiState = uiState,
        onDisplayNameChanged = { viewModel.onEvent(ProfileUiEvent.DisplayNameChanged(it)) },
        onSave = { viewModel.onEvent(ProfileUiEvent.Save) },
        onSignOut = { viewModel.onEvent(ProfileUiEvent.SignOut) }
    )
}

@Composable
private fun ProfileScreen(
    uiState: ProfileUiState,
    onDisplayNameChanged: (String) -> Unit,
    onSave: () -> Unit,
    onSignOut: () -> Unit
) {
    PremiumScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedReveal {
                PremiumHeroCard(
                    title = uiState.displayName.ifBlank { stringResource(R.string.route_driver_fallback) },
                    subtitle = uiState.email,
                    badgeText = stringResource(R.string.profile_badge),
                    trailing = {
                        InitialsAvatar(name = uiState.displayName)
                    }
                )
            }

            AnimatedReveal(index = 1) {
                PremiumCard {
                    PremiumSectionHeader(
                        title = stringResource(R.string.profile_section_title)
                    )
                    PremiumTextField(
                        value = uiState.displayName,
                        onValueChange = onDisplayNameChanged,
                        label = stringResource(R.string.profile_field_name)
                    )
                    Text(
                        text = "E-posta: ${uiState.email}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600
                    )
                    if (uiState.phoneNumber.isNotBlank()) {
                        Text(
                            text = "Telefon: ${uiState.phoneNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate600
                        )
                    }
                }
            }

            uiState.errorMessage?.let { message ->
                AnimatedReveal(index = 2) {
                    PremiumInfoCard(
                        title = stringResource(R.string.profile_error_title),
                        description = message,
                        tone = PremiumTone.Hata
                    )
                }
            }

            uiState.successMessage?.let { message ->
                AnimatedReveal(index = 3) {
                    PremiumInfoCard(
                        title = stringResource(R.string.profile_success_title),
                        description = message,
                        tone = PremiumTone.Basarili
                    )
                }
            }

            AnimatedReveal(index = 4) {
                PremiumPrimaryButton(
                    text = if (uiState.isSaving) {
                        stringResource(R.string.profile_saving_button)
                    } else {
                        stringResource(R.string.profile_save_button)
                    },
                    onClick = onSave,
                    enabled = !uiState.isSaving
                )
            }

            AnimatedReveal(index = 5) {
                PremiumSecondaryButton(
                    text = stringResource(R.string.profile_sign_out_button),
                    onClick = onSignOut
                )
            }
        }
    }
}

@Composable
internal fun InitialsAvatar(
    name: String,
    modifier: Modifier = Modifier
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(PureWhite.copy(alpha = 0.22f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            color = PureWhite,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
