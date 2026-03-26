package com.dadadadev.impl.presentation.viewmodel

import com.dadadadev.domain.model.ApplicationType


sealed interface ApplicationsListSideEffect {
    data class NavigateToApplicationForm(
        val applicationType: ApplicationType,
    ) : ApplicationsListSideEffect

    data class ShowError(val message: String) : ApplicationsListSideEffect
}
