package com.dadadadev.designsystem.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun CreditAssistantFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainerColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
    unselectedContainerColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
    selectedBorderColor: Color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f),
    unselectedBorderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
    selectedTextColor: Color = MaterialTheme.colorScheme.secondary,
    unselectedTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    val horizontalPadding by animateDpAsState(
        targetValue = if (selected) 16.dp else 12.dp,
        animationSpec = tween(260),
        label = "filter_chip_width",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) selectedContainerColor else unselectedContainerColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) selectedBorderColor else unselectedBorderColor,
        ),
        onClick = onClick,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) selectedTextColor else unselectedTextColor,
        )
    }
}
