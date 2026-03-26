package com.dadadadev.impl.presentation.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.designsystem.components.CreditAssistantCardSurface
import java.math.BigDecimal

@Composable
fun SummaryStrip(applications: List<ApplicationSummary>) {
    val currency = applications.firstNotNullOfOrNull { it.amount?.currency }
    val totalDebt = applications
        .mapNotNull { it.amount?.amount }
        .fold(BigDecimal.ZERO) { acc, amount -> acc + amount }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SummaryCard(
            modifier = Modifier.fillMaxWidth(),
            title = "Общий долг",
            value = if (currency == null) "—" else Money(totalDebt, currency).toFormattedMoney(),
            subtitle = "По активным кредитам",
            valueColor = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier,
    title: String,
    value: String,
    subtitle: String,
    valueColor: Color,
) {
    CreditAssistantCardSurface(
        modifier = modifier,
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedCounterText(
                targetText = value,
                style = MaterialTheme.typography.titleMedium.merge(
                    TextStyle(fontFeatureSettings = "tnum"),
                ),
                color = valueColor,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AnimatedCounterText(
    targetText: String,
    style: TextStyle,
    color: Color,
) {
    val hasDigits = targetText.any { it.isDigit() }
    if (!hasDigits) {
        Text(text = targetText, style = style, color = color)
        return
    }

    val digitsOnly = targetText.filter { it.isDigit() }
    val targetNumber = digitsOnly.toLongOrNull() ?: 0L
    val animated = remember(targetNumber) { Animatable(0f) }

    LaunchedEffect(targetNumber) {
        animated.snapTo(0f)
        animated.animateTo(
            targetValue = targetNumber.toFloat(),
            animationSpec = tween(durationMillis = 800),
        )
    }

    val display = targetText.replace(digitsOnly, animated.value.toLong().toString())
    Text(text = display, style = style, color = color)
}
