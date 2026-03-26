package com.dadadadev.impl.presentation.ui.components

import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.dadadadev.designsystem.components.CreditAssistantErrorBanner
import com.dadadadev.designsystem.components.CreditAssistantMessageCard

@Composable
fun OffersErrorCard(
    message: String,
    onRetryClick: () -> Unit,
) {
    CreditAssistantErrorBanner(
        title = "Ошибка загрузки",
        message = message,
        action = {
            FilledTonalButton(onClick = onRetryClick) {
                Text("Повторить")
            }
        },
    )
}

@Composable
fun EmptyOffersCard() {
    CreditAssistantMessageCard(
        title = "Ничего не найдено",
        message = "Попробуйте изменить запрос или повторить поиск позже.",
        titleStyle = MaterialTheme.typography.headlineSmall,
        messageStyle = MaterialTheme.typography.bodyMedium,
    )
}
