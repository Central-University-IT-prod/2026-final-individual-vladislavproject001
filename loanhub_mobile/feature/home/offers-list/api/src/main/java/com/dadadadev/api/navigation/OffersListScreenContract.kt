package com.dadadadev.api.navigation

import androidx.compose.runtime.Composable
import com.dadadadev.api.NavBarScrollProvider

interface OffersListScreenContract {
    @Composable
    fun Screen(
        scrollProvider: (NavBarScrollProvider) -> Unit,
        onTakeInCreditClick: (Long) -> Unit,
    )
}
