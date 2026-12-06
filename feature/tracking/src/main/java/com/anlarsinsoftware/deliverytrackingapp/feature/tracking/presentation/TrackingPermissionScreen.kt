package com.anlarsinsoftware.deliverytrackingapp.feature.tracking.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.AnimatedReveal
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumHeroCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumInfoCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumPrimaryButton
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumScreenBackground
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTone
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Mint500
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.PureWhite
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate300
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Violet700
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.R
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.service.DriverLocationForegroundService

@Composable
fun TrackingPermissionRoute(
    viewModel: TrackingPermissionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val foregroundLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.onEvent(TrackingPermissionUiEvent.Refresh)
    }
    val backgroundLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.onEvent(TrackingPermissionUiEvent.Refresh)
    }
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.onEvent(TrackingPermissionUiEvent.Refresh)
    }

    LaunchedEffect(
        uiState.hasForegroundLocation,
        uiState.hasBackgroundLocation,
        uiState.hasNotificationPermission
    ) {
        val readyForTracking = uiState.hasForegroundLocation &&
            uiState.hasBackgroundLocation &&
            uiState.hasNotificationPermission
        if (readyForTracking) {
            DriverLocationForegroundService.start(context)
        }
    }

    val completedPermissions = listOf(
        uiState.hasForegroundLocation,
        uiState.hasBackgroundLocation,
        uiState.hasNotificationPermission
    ).count { it }

    PremiumScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedReveal {
                PremiumHeroCard(
                    title = stringResource(R.string.tracking_title),
                    subtitle = stringResource(R.string.tracking_subtitle),
                    badgeText = stringResource(R.string.tracking_badge),
                    footer = {
                        Text(
                            text = stringResource(R.string.tracking_progress, completedPermissions),
                            style = MaterialTheme.typography.bodyMedium,
                            color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.84f)
                        )
                    }
                )
            }

            AnimatedReveal(index = 1) {
                PermissionStepBar(
                    steps = listOf(
                        uiState.hasForegroundLocation,
                        uiState.hasBackgroundLocation,
                        uiState.hasNotificationPermission
                    )
                )
            }

            AnimatedReveal(index = 2) {
                PermissionBlock(
                    icon = "📍",
                    title = stringResource(R.string.tracking_foreground_title),
                    description = if (uiState.hasForegroundLocation) {
                        stringResource(R.string.tracking_permission_granted_description)
                    } else {
                        stringResource(R.string.tracking_permission_missing_description)
                    },
                    whyText = stringResource(R.string.tracking_why_foreground),
                    actionText = stringResource(R.string.tracking_request_foreground),
                    isGranted = uiState.hasForegroundLocation,
                    onAction = {
                        foregroundLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    }
                )
            }

            AnimatedReveal(index = 3) {
                PermissionBlock(
                    icon = "🗺️",
                    title = stringResource(R.string.tracking_background_title),
                    description = if (uiState.hasBackgroundLocation) {
                        stringResource(R.string.tracking_background_granted_description)
                    } else {
                        stringResource(R.string.tracking_background_missing_description)
                    },
                    whyText = stringResource(R.string.tracking_why_background),
                    actionText = stringResource(R.string.tracking_request_background),
                    isGranted = uiState.hasBackgroundLocation,
                    onAction = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        }
                    }
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                AnimatedReveal(index = 4) {
                    PermissionBlock(
                        icon = "🔔",
                        title = stringResource(R.string.tracking_notification_title),
                        description = if (uiState.hasNotificationPermission) {
                            stringResource(R.string.tracking_notification_granted_description)
                        } else {
                            stringResource(R.string.tracking_notification_missing_description)
                        },
                        whyText = stringResource(R.string.tracking_why_notification),
                        actionText = stringResource(R.string.tracking_request_notification),
                        isGranted = uiState.hasNotificationPermission,
                        onAction = {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    )
                }
            }

            if (completedPermissions == 3) {
                AnimatedReveal(index = 5) {
                    PremiumInfoCard(
                        title = stringResource(R.string.tracking_ready_title),
                        description = stringResource(R.string.tracking_ready_description),
                        tone = PremiumTone.Basarili
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionStepBar(
    steps: List<Boolean>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, completed ->
            val isActive = !completed && steps.take(index).all { it }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            completed -> Mint500
                            isActive -> Violet700
                            else -> Slate300
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (completed) "✓" else (index + 1).toString(),
                    color = PureWhite,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(if (steps[index]) Mint500 else Slate300)
                )
            }
        }
    }
}

@Composable
private fun PermissionBlock(
    icon: String,
    title: String,
    description: String,
    whyText: String,
    actionText: String,
    isGranted: Boolean,
    onAction: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PremiumInfoCard(
            title = "$icon $title",
            description = if (isGranted) description else "$description\n\n$whyText",
            tone = if (isGranted) PremiumTone.Basarili else PremiumTone.Varsayilan
        )
        if (!isGranted) {
            PremiumPrimaryButton(
                text = actionText,
                onClick = onAction
            )
        }
    }
}
