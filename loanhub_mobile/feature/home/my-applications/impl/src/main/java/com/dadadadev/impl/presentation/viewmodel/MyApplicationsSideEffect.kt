package com.dadadadev.impl.presentation.viewmodel

import com.dadadadev.api.domain.export.ExportFormat
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.domain.model.ApplicationType


sealed interface MyApplicationsSideEffect {
    data class NavigateToUserApplication(
        val applicationId: ApplicationId,
        val applicationType: ApplicationType,
        val status: ApplicationStatus,
    ) : MyApplicationsSideEffect

    data object NavigateToCreateApplication : MyApplicationsSideEffect

    data class ShowError(val message: String) : MyApplicationsSideEffect
    data class ShowMessage(val message: String) : MyApplicationsSideEffect
    data class SaveExportFile(
        val bytes: ByteArray,
        val format: ExportFormat,
        val suggestedFileName: String,
    ) : MyApplicationsSideEffect
}
