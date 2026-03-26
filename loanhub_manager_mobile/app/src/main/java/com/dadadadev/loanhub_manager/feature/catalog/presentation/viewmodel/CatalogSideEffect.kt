package com.dadadadev.loanhub_manager.feature.catalog.presentation.viewmodel

sealed interface CatalogSideEffect {
    data class ShowError(val message: String) : CatalogSideEffect
}
