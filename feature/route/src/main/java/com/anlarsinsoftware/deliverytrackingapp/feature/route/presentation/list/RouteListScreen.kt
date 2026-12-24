package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.AnimatedReveal
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.FullScreenLoading
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumHeroCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumInfoCard
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumPill
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumPrimaryButton
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumScreenBackground
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumSecondaryButton
import com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumSectionHeader
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Indigo500
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Mint500
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.PureWhite
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DailyRoute
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.domain.model.RouteStatus
import com.anlarsinsoftware.deliverytrackingapp.feature.route.R
import com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.profile.InitialsAvatar
import com.anlarsinsoftware.deliverytrackingapp.feature.tracking.service.DriverLocationForegroundService

@Composable
fun RouteListRoute(
    onOpenRoute: (String) -> Unit,
    onOpenTracking: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: RouteListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.isLoading) {
        if (!uiState.isLoading) {
            DriverLocationForegroundService.start(context)
        }
    }

    RouteListScreen(
        uiState = uiState,
        onOpenRoute = onOpenRoute,
        onOpenTracking = onOpenTracking,
        onOpenProfile = onOpenProfile,
        onSignOut = {
            viewModel.onEvent(RouteListUiEvent.SignOut)
        }
    )
}

@Composable
private fun RouteListScreen(
    uiState: RouteListUiState,
    onOpenRoute: (String) -> Unit,
    onOpenTracking: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    if (uiState.isLoading) {
        FullScreenLoading()
        return
    }

    val deliveredCount = uiState.routes.sumOf { route ->
        route.stops.count { stop -> stop.status == DeliveryStatus.DELIVERED }
    }
    val activeRoutes = uiState.routes.count { route -> route.status != RouteStatus.COMPLETED }

    PremiumScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AnimatedReveal {
                PremiumHeroCard(
                    title = stringResource(
                        R.string.route_list_title,
                        uiState.driverName.ifBlank { stringResource(R.string.route_driver_fallback) }
                    ),
                    subtitle = stringResource(R.string.route_list_subtitle),
                    badgeText = if (uiState.isFromCache) {
                        stringResource(R.string.route_header_badge_offline)
                    } else {
                        stringResource(R.string.route_header_badge_online)
                    },
                    trailing = {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable(onClick = onOpenProfile)
                        ) {
                            InitialsAvatar(name = uiState.driverName)
                        }
                    },
                    footer = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RouteMetric(
                                value = uiState.routes.size.toString(),
                                label = stringResource(R.string.route_metric_total)
                            )
                            RouteMetric(
                                value = activeRoutes.toString(),
                                label = stringResource(R.string.route_metric_active)
                            )
                            RouteMetric(
                                value = deliveredCount.toString(),
                                label = stringResource(R.string.route_metric_delivered)
                            )
                        }
                    }
                )
            }

            if (uiState.isFromCache) {
                AnimatedReveal(index = 1) {
                    PremiumInfoCard(
                        title = stringResource(R.string.route_offline_badge_title),
                        description = stringResource(R.string.route_offline_badge_description)
                    )
                }
            }
            uiState.errorMessage?.let { message ->
                AnimatedReveal(index = 2) {
                    PremiumInfoCard(
                        title = stringResource(R.string.route_error_title),
                        description = message
                    )
                }
            }

            AnimatedReveal(index = 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PremiumPrimaryButton(
                        text = stringResource(R.string.route_tracking_button),
                        onClick = onOpenTracking,
                        modifier = Modifier.weight(1f)
                    )
                    PremiumSecondaryButton(
                        text = stringResource(R.string.route_sign_out_button),
                        onClick = onSignOut,
                        enabled = !uiState.isSigningOut,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.routes.isEmpty()) {
                AnimatedReveal(index = 4) {
                    PremiumInfoCard(
                        title = stringResource(R.string.route_empty_title),
                        description = stringResource(R.string.route_empty_description)
                    )
                }
            } else {
                PremiumSectionHeader(
                    title = stringResource(R.string.route_section_title),
                    subtitle = stringResource(R.string.route_section_subtitle)
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = uiState.routes,
                        key = { it.routeId }
                    ) { route ->
                        AnimatedReveal(index = uiState.routes.indexOf(route) + 5) {
                            RouteListItem(
                                route = route,
                                onClick = { onOpenRoute(route.routeId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteListItem(
    route: DailyRoute,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = route.routeName,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = route.routeDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PremiumPill(
                    text = route.status.displayName
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RouteInfoBadge(
                    text = stringResource(R.string.route_stop_count, route.stopCount),
                    accent = Mint500
                )
                RouteInfoBadge(
                    text = stringResource(
                        R.string.route_delivered_count,
                        route.stops.count { it.status == DeliveryStatus.DELIVERED }
                    ),
                    accent = Indigo500
                )
            }
        }
    }
}

@Composable
private fun RouteMetric(
    value: String,
    label: String
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(22.dp))
            .background(PureWhite.copy(alpha = 0.14f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            color = PureWhite,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = label,
            color = PureWhite.copy(alpha = 0.82f),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun RouteInfoBadge(
    text: String,
    accent: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .background(accent.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(8.dp)
                .height(8.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
