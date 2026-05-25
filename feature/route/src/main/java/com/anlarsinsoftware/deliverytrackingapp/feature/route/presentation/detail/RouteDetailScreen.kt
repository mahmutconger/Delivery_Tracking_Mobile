package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStop
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.feature.route.R

@Composable
fun RouteDetailRoute(
    onOpenDelivery: (String, String) -> Unit,
    viewModel: RouteDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RouteDetailScreen(
        uiState = uiState,
        onOpenDelivery = onOpenDelivery
    )
}

@Composable
private fun RouteDetailScreen(
    uiState: RouteDetailUiState,
    onOpenDelivery: (String, String) -> Unit
) {
    val context = LocalContext.current
    if (uiState.isLoading) {
        FullScreenLoading()
        return
    }

    val route = uiState.route ?: return
    PremiumScreenBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AnimatedReveal {
                    PremiumHeroCard(
                        title = route.routeName,
                        subtitle = stringResource(
                            R.string.route_detail_subtitle,
                            route.stops.size,
                            route.stops.count { it.status == DeliveryStatus.DELIVERED }
                        ),
                        badgeText = route.status.displayName
                    )
                }
            }
            if (uiState.isFromCache) {
                item {
                    AnimatedReveal(index = 1) {
                        PremiumInfoCard(
                            title = stringResource(R.string.route_offline_badge_title),
                            description = stringResource(R.string.route_detail_offline_description)
                        )
                    }
                }
            }
            uiState.errorMessage?.let { message ->
                item {
                    AnimatedReveal(index = 2) {
                        PremiumInfoCard(
                            title = stringResource(R.string.route_error_title),
                            description = message
                        )
                    }
                }
            }
            item {
                AnimatedReveal(index = 3) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumSectionHeader(
                            title = stringResource(R.string.route_map_title),
                            subtitle = stringResource(R.string.route_map_subtitle)
                        )
                        Card(
                            shape = RoundedCornerShape(28.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite)
                        ) {
                            Box(modifier = Modifier.padding(10.dp)) {
                                OfflineRouteMap(route = route)
                            }
                        }
                    }
                }
            }
            item {
                PremiumSectionHeader(
                    title = stringResource(R.string.route_stops_title),
                    subtitle = stringResource(R.string.route_stops_subtitle)
                )
            }
            items(route.stops, key = { it.stopId }) { stop ->
                AnimatedReveal(index = route.stops.indexOf(stop) + 4) {
                    StopCard(
                        stop = stop,
                        onNavigate = {
                            val uri = Uri.parse("google.navigation:q=${stop.latitude},${stop.longitude}")
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        },
                        onComplete = {
                            onOpenDelivery(route.routeId, stop.stopId)
                        }
                    )
                }
            }
            item {
                Box(modifier = Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun StopCard(
    stop: DeliveryStop,
    onNavigate: () -> Unit,
    onComplete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        text = "${stop.sequence}. ${stop.customerName}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = stop.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PremiumPill(
                    text = stringResource(statusText(stop.status)),
                    tone = when (stop.status) {
                        DeliveryStatus.DELIVERED -> com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTone.Basarili
                        DeliveryStatus.IN_PROGRESS -> com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTone.Uyari
                        DeliveryStatus.PENDING -> com.anlarsinsoftware.deliverytrackingapp.core.ui.component.PremiumTone.Varsayilan
                    }
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StopMetaBadge(
                    text = stringResource(R.string.route_stop_meta_coordinates),
                    accent = Indigo500
                )
                stop.deliveredAtMillis?.let {
                    StopMetaBadge(
                        text = stringResource(R.string.route_stop_meta_delivered),
                        accent = Mint500
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PremiumSecondaryButton(
                    text = stringResource(R.string.route_open_navigation),
                    onClick = onNavigate,
                    modifier = Modifier.weight(1f)
                )
                PremiumPrimaryButton(
                    text = stringResource(R.string.route_complete_delivery),
                    onClick = onComplete,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StopMetaBadge(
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
                .size(8.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun statusText(status: DeliveryStatus): Int {
    return when (status) {
        DeliveryStatus.PENDING -> R.string.route_status_pending
        DeliveryStatus.IN_PROGRESS -> R.string.route_status_in_progress
        DeliveryStatus.DELIVERED -> R.string.route_status_delivered
    }
}
