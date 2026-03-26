package com.dadadadev.api

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.LocalGroceryStore
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.ui.graphics.vector.ImageVector

enum class HomeTab(
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
) {
    Credits(
        label = "Кредиты",
        activeIcon = Icons.Filled.CreditCard,
        inactiveIcon = Icons.Outlined.CreditCard,
    ),
    Offers(
        label = "Предложения",
        activeIcon = Icons.Filled.LocalGroceryStore,
        inactiveIcon = Icons.Outlined.LocalGroceryStore,
    ),
//    Account(
//        label = "Аккаунт",
//        activeIcon = Icons.Filled.Person,
//        inactiveIcon = Icons.Outlined.Person,
//    ),
}