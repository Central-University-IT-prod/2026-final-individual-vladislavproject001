package com.dadadadev.impl.presentation.viewmodel

import com.dadadadev.domain.model.ApplicationType

data class ApplicationsListState(
    val applicationsList: List<ApplicationType> = emptyList(),
    val isLoading: Boolean = false,
)
