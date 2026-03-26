package com.dadadadev.impl.presentation.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dadadadev.designsystem.components.CreditAssistantErrorBanner
import com.dadadadev.designsystem.components.CreditAssistantProgressBanner

@Composable
fun InternetWarningCard(
    modifier: Modifier = Modifier,
) {
    CreditAssistantErrorBanner(
        modifier = modifier,
        message = "Нет интернета. Включите соединение, чтобы авторизоваться. После восстановления сети вход выполнится автоматически.",
    )
}

@Composable
fun GuestAuthProgressCard(
    modifier: Modifier = Modifier,
) {
    CreditAssistantProgressBanner(
        message = "Авторизуем аккаунт...",
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.95f),
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        indicatorColor = MaterialTheme.colorScheme.secondary,
    )
}

@Composable
fun FileOperationProgressCard(
    message: String,
    modifier: Modifier = Modifier,
) {
    CreditAssistantProgressBanner(
        message = message,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.95f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.secondary,
    )
}
