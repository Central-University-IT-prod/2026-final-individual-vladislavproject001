package com.dadadadev.impl.presentation.viewmodel

import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.domain.model.ApplicationType

enum class ApplicationsSortOption(val title: String) {
    SMART_DEFAULT("По умолчанию"),
    NEWEST_FIRST("Сначала новые"),
    OLDEST_FIRST("Сначала старые"),
    AMOUNT_DESC("Сумма: больше"),
    AMOUNT_ASC("Сумма: меньше"),
}

data class MyApplicationsState(
    val applications: List<ApplicationSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isFileOperationInProgress: Boolean = false,
    val fileOperationMessage: String? = null,
    val isInternetAvailable: Boolean = true,
    val isGuestAuthInProgress: Boolean = false,
    val shouldShowInternetWarning: Boolean = false,
    val query: String = "",
    val selectedStatus: ApplicationStatus? = null,
    val selectedType: ApplicationType? = null,
    val sortOption: ApplicationsSortOption = ApplicationsSortOption.SMART_DEFAULT,
)
