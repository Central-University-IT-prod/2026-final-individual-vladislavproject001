package com.dadadadev.impl.presentation.viewmodel

sealed interface ApplicationViewSideEffect {
    data class ShowError(val message: String) : ApplicationViewSideEffect
    data object NavigateBack : ApplicationViewSideEffect
}
