package com.dadadadev.impl.presentation.viewmodel

sealed interface OffersListSideEffect {
    data class ShowError(val message: String) : OffersListSideEffect
}
