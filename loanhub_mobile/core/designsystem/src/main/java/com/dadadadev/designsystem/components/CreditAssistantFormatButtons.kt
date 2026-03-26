package com.dadadadev.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CreditAssistantFormatButtons(
    onJsonClick: () -> Unit,
    onCsvClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    jsonLabel: String = "JSON",
    csvLabel: String = "CSV",
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FilledTonalButton(
                onClick = onJsonClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                enabled = enabled,
            ) {
                Text(jsonLabel)
            }
            FilledTonalButton(
                onClick = onCsvClick,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(20.dp),
                enabled = enabled,
            ) {
                Text(csvLabel)
            }
        }
    }
}
