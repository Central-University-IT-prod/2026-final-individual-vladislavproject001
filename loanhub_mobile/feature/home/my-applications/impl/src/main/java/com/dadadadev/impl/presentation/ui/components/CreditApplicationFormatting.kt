package com.dadadadev.impl.presentation.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Money
import com.dadadadev.domain.model.ApplicationType
import java.math.RoundingMode

internal fun ApplicationType.toApplicationIcon(): ImageVector = when (this) {
    ApplicationType.MORTGAGE -> Icons.Outlined.Home
    ApplicationType.CONSUMER_CREDIT -> Icons.Outlined.ShoppingCart
    ApplicationType.AUTO_LOAN -> Icons.Outlined.DirectionsCar
    ApplicationType.CREDIT_CARD -> Icons.Outlined.CreditCard
    ApplicationType.LEASING -> Icons.Outlined.BusinessCenter
}

internal fun ApprovalProbability?.toApprovalLabel(): String = when (this) {
    is ApprovalProbability.Value -> when (level) {
        ApprovalProbability.Level.HIGH -> "Высокая"
        ApprovalProbability.Level.MEDIUM -> "Средняя"
        ApprovalProbability.Level.LOW -> "Низкая"
    }

    ApprovalProbability.NotApplicable, null -> "—"
}

internal fun Money.toFormattedMoney(): String {
    val rounded = amount.setScale(0, RoundingMode.HALF_UP)
    val grouped = "%,d".format(rounded.toLong()).replace(',', ' ')
    return if (currency.code == "RUB") "$grouped ₽" else "$grouped ${currency.code}"
}
