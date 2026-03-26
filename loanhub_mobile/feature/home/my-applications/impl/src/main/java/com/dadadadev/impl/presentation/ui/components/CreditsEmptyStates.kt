package com.dadadadev.impl.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dadadadev.designsystem.components.CreditAssistantCardSurface
import com.dadadadev.designsystem.components.CreditAssistantMessageCard
import com.dadadadev.designsystem.components.shimmer

@Composable
fun CreditsEmptyState(onHeroCreateClick: () -> Unit) {
    CreditAssistantCardSurface(
        modifier = Modifier.fillMaxWidth(),
        tonalElevation = 2.dp,
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.material3.Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(36.dp),
                )
            }
            Text(
                text = "Пока нет кредитов",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Нажмите «Добавить кредит» вверху, чтобы начать вести ваш портфель.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            FilledTonalButton(
                onClick = onHeroCreateClick,
                shape = RoundedCornerShape(18.dp),
            ) {
                androidx.compose.material3.Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Добавить кредит")
            }
        }
    }
}

@Composable
fun CreditsFilteredEmptyState(
    onResetFilters: () -> Unit,
) {
    CreditAssistantMessageCard(
        title = "Ничего не найдено",
        message = "Измените параметры поиска или сбросьте фильтры.",
        titleStyle = MaterialTheme.typography.headlineMedium,
        messageStyle = MaterialTheme.typography.bodyLarge,
        action = {
            FilledTonalButton(
                onClick = onResetFilters,
                shape = RoundedCornerShape(18.dp),
            ) {
                Text("Сбросить фильтры")
            }
        },
    )
}

@Composable
fun CreditCardSkeleton() {
    CreditAssistantCardSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(188.dp)
            .shimmer(cornerRadius = 20.dp),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
    ) {}
}
