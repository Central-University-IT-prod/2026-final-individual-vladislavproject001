package com.dadadadev.impl.presentation.ui

import androidx.compose.runtime.Composable
import com.dadadadev.api.NavBarScrollProvider
import com.dadadadev.api.navigation.OffersListScreenContract

class OffersListScreenImpl : OffersListScreenContract {
    @Composable
    override fun Screen(
        scrollProvider: (NavBarScrollProvider) -> Unit,
        onTakeInCreditClick: (Long) -> Unit,
    ) {
        OffersListScreen(
            scrollProvider = scrollProvider,
            onTakeInCreditClick = onTakeInCreditClick,
        )
    }
}
