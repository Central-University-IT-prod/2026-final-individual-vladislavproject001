package com.dadadadev.api.navigation

import androidx.compose.runtime.Composable
import com.dadadadev.api.NavBarScrollProvider
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.domain.model.ApplicationType

interface MyApplicationsScreenContract {
    @Composable
    fun Screen(
        scrollProvider: (NavBarScrollProvider) -> Unit,
        onNavigateToCreateApplication: () -> Unit,
        onNavigateToUserApplication: (
            applicationId: ApplicationId,
            applicationType: ApplicationType,
            status: ApplicationStatus,
        ) -> Unit,
    )
}
