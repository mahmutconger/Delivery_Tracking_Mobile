package com.anlarsinsoftware.deliverytrackingapp.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun StatusInfoCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    PremiumInfoCard(
        title = title,
        description = description,
        modifier = modifier
    )
}
