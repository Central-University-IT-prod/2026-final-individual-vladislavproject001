package com.dadadadev.designsystem.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun CreditAssistantProgressBanner(
    message: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.95f),
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    indicatorColor: Color = MaterialTheme.colorScheme.secondary,
) {
    CreditAssistantProgressPill(
        message = message,
        modifier = modifier,
        containerColor = containerColor,
        contentColor = contentColor,
        indicatorColor = indicatorColor,
    )
}
