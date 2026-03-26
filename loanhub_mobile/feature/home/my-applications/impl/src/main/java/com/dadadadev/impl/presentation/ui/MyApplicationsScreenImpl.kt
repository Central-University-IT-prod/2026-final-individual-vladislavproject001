package com.dadadadev.impl.presentation.ui

import androidx.compose.runtime.Composable
import com.dadadadev.api.NavBarScrollProvider
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.navigation.MyApplicationsScreenContract
import com.dadadadev.domain.model.ApplicationType

class MyApplicationsScreenImpl : MyApplicationsScreenContract {
    @Composable
    override fun Screen(
        scrollProvider: (NavBarScrollProvider) -> Unit,
        onNavigateToCreateApplication: () -> Unit,
        onNavigateToUserApplication: (
            applicationId: ApplicationId,
            applicationType: ApplicationType,
            status: ApplicationStatus,
        ) -> Unit,
    ) {
        MyApplicationsScreen(
            scrollProvider = scrollProvider,
            onNavigateToCreateApplication = onNavigateToCreateApplication,
            onNavigateToUserApplication = onNavigateToUserApplication,
        )
    }
}
