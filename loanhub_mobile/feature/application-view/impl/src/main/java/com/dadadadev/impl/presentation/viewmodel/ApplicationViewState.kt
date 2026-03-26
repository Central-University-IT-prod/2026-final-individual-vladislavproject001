package com.dadadadev.impl.presentation.viewmodel

import com.dadadadev.api.domain.repository.ApplicationComparisonTable
import com.dadadadev.api.ui.PreviewPage

data class ApplicationViewState(
    val isLoading: Boolean = true,
    val pages: List<PreviewPage> = emptyList(),
    val convertToRub: Boolean = true,
    val isConversionLoading: Boolean = false,
    val hasConvertibleCurrency: Boolean = false,
    val comparisonTable: ApplicationComparisonTable? = null,
)
