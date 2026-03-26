package com.dadadadev.loanhub_manager.feature.catalog.presentation.viewmodel

import com.dadadadev.loanhub_manager.feature.auth.domain.model.AuthToken
import com.dadadadev.loanhub_manager.feature.auth.presentation.AuthUiState
import com.dadadadev.loanhub_manager.feature.catalog.domain.model.CatalogApplication

data class CatalogState(
    val authState: AuthUiState = AuthUiState.IDLE,
    val isLoading: Boolean = false,
    val token: AuthToken? = null,
    val applications: List<CatalogApplication> = emptyList(),
    val confirmingIds: Set<String> = emptySet(),
    val errorMessage: String? = null,
)