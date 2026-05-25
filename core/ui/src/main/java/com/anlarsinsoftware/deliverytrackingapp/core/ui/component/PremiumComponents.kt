package com.anlarsinsoftware.deliverytrackingapp.core.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Amber400
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Cloud50
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Coral400
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Indigo500
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Mint500
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.PureWhite
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate300
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate600
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Slate950
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Violet500
import com.anlarsinsoftware.deliverytrackingapp.core.ui.theme.Violet700

enum class PremiumTone {
    Varsayilan,
    Basarili,
    Uyari,
    Hata
}

@Composable
fun PremiumScreenBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFEDE6FF),
                    Cloud50
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.TopStart)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Violet500.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .size(240.dp)
                .align(Alignment.TopEnd)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Indigo500.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )
        content()
    }
}

@Composable
fun PremiumHeroCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    footer: @Composable (ColumnScope.() -> Unit)? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(30.dp)),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(Violet700, Violet500, Indigo500)
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        badgeText?.let {
                            PremiumPill(
                                text = it,
                                tone = PremiumTone.Uyari
                            )
                        }
                        Text(
                            text = title,
                            color = PureWhite,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = subtitle,
                            color = PureWhite.copy(alpha = 0.86f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    trailing?.invoke()
                }
                footer?.invoke(this)
            }
        }
    }
}

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun PremiumSectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    action: @Composable (RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Slate950
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate600
                )
            }
        }
        action?.invoke(this)
    }
}

@Composable
fun PremiumInfoCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    tone: PremiumTone = PremiumTone.Varsayilan
) {
    val (backgroundColor, borderColor) = when (tone) {
        PremiumTone.Basarili -> Mint500.copy(alpha = 0.12f) to Mint500.copy(alpha = 0.20f)
        PremiumTone.Uyari -> Amber400.copy(alpha = 0.16f) to Amber400.copy(alpha = 0.22f)
        PremiumTone.Hata -> Coral400.copy(alpha = 0.12f) to Coral400.copy(alpha = 0.22f)
        PremiumTone.Varsayilan -> Color(0xFFF5F2FF) to Color(0xFFE6DFFF)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Slate950
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = Slate600
        )
    }
}

@Composable
fun PremiumPill(
    text: String,
    modifier: Modifier = Modifier,
    tone: PremiumTone = PremiumTone.Varsayilan
) {
    val backgroundColor = when (tone) {
        PremiumTone.Basarili -> Mint500.copy(alpha = 0.14f)
        PremiumTone.Uyari -> Amber400.copy(alpha = 0.18f)
        PremiumTone.Hata -> Coral400.copy(alpha = 0.16f)
        PremiumTone.Varsayilan -> PureWhite.copy(alpha = 0.16f)
    }
    val textColor = when (tone) {
        PremiumTone.Varsayilan -> PureWhite
        else -> Slate950
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(99.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PremiumPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Violet700,
            contentColor = PureWhite,
            disabledContainerColor = Violet700.copy(alpha = 0.45f)
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun PremiumSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = PureWhite.copy(alpha = 0.72f),
            contentColor = Violet700,
            disabledContainerColor = PureWhite.copy(alpha = 0.5f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate300),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    singleLine: Boolean = true,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation =
        androidx.compose.ui.text.input.VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        shape = RoundedCornerShape(22.dp),
        singleLine = singleLine,
        isError = isError,
        visualTransformation = visualTransformation,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite.copy(alpha = 0.92f),
            focusedBorderColor = Violet500,
            unfocusedBorderColor = Slate300,
            focusedLabelColor = Violet700,
            unfocusedLabelColor = Slate600,
            cursorColor = Violet700
        )
    )
}

@Composable
fun AnimatedReveal(
    index: Int = 0,
    content: @Composable () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 4 })
    ) {
        Box(
            modifier = Modifier.padding(top = (index * 2).dp)
        ) {
            content()
        }
    }
}
