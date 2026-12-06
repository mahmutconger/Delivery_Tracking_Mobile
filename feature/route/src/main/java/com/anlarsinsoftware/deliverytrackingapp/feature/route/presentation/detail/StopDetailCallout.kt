package com.anlarsinsoftware.deliverytrackingapp.feature.route.presentation.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Indigo500
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Mint500
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.PureWhite
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate600
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate950
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Violet500
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStatus
import com.anlarsinsoftware.deliverytrackingapp.domain.model.DeliveryStop
import com.anlarsinsoftware.deliverytrackingapp.domain.model.RouteLeg
import com.anlarsinsoftware.deliverytrackingapp.feature.route.R

/**
 * Haritada bir durak işaretçisine basıldığında açılan detay kartı.
 *
 * Harita hem liste içinde hem tam ekranda gösterildiği için kart, bir bottom sheet yerine
 * haritanın kendi alanına bindiriliyor; iki modda da aynı şekilde davranıyor.
 */
@Composable
internal fun StopDetailCallout(
    stop: DeliveryStop,
    optimizedPosition: Int?,
    leg: RouteLeg?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SequenceBadge(
                    sequence = optimizedPosition ?: stop.sequence,
                    status = stop.status
                )
                Text(
                    text = stop.customerName,
                    style = MaterialTheme.typography.titleMedium,
                    color = Slate950,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                CloseButton(onClick = onDismiss)
            }

            Text(
                text = stop.address,
                style = MaterialTheme.typography.bodySmall,
                color = Slate600,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // PremiumPill kullanılmıyor: Varsayilan tonu beyaz metni %16 beyaz zemine
                // basıyor, mor hero kart için tasarlanmış. Beyaz kartta okunmuyor.
                StopMetaBadge(
                    text = stringResource(stopStatusLabel(stop.status)),
                    accent = statusAccent(stop.status)
                )
                if (leg != null) {
                    StopMetaBadge(
                        text = stringResource(
                            R.string.route_stop_meta_leg,
                            RouteFormat.duration(leg.durationSeconds),
                            RouteFormat.distance(leg.distanceMeters)
                        ),
                        accent = Violet500
                    )
                }
            }
        }
    }
}

/** Harita işaretçileriyle aynı renk kodu: karttaki rozet hangi pine bastığını doğruluyor. */
private fun statusAccent(status: DeliveryStatus) = when (status) {
    DeliveryStatus.PENDING -> Slate600
    DeliveryStatus.IN_PROGRESS -> Indigo500
    DeliveryStatus.DELIVERED -> Mint500
}

@Composable
private fun SequenceBadge(sequence: Int, status: DeliveryStatus) {
    val color = statusAccent(status)
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (status == DeliveryStatus.DELIVERED) "✓" else sequence.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = PureWhite
        )
    }
}

@Composable
private fun CloseButton(onClick: () -> Unit) {
    val description = stringResource(R.string.route_map_stop_close)
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Slate950.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = description
                role = Role.Button
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(12.dp)) {
            val stroke = size.minDimension * 0.15f
            drawLine(
                color = Slate950,
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Slate950,
                start = Offset(size.width, 0f),
                end = Offset(0f, size.height),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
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
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Slate950
        )
    }
}
