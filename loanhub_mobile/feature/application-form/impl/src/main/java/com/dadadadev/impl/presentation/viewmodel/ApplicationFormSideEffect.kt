package com.dadadadev.impl.presentation.viewmodel

sealed interface ApplicationFormSideEffect {
    data class ShowSnackbar(val message: String) : ApplicationFormSideEffect
    data object NavigateBack : ApplicationFormSideEffect
    data class NavigateSuccess(val applicationId: String) : ApplicationFormSideEffect
}