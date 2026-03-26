package com.dadadadev.impl.domain.file

import com.dadadadev.api.domain.export.ExportFormat
import com.dadadadev.api.domain.export.ImportFormat
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.repository.ApplicationsRepository
import com.dadadadev.common.result.AppResult

class MyApplicationsFileInteractor(
    private val applicationsRepository: ApplicationsRepository,
) {

    suspend fun importApplications(
        bytes: ByteArray,
        format: ImportFormat,
    ): ImportApplicationsResult {
        return when (val result = applicationsRepository.import(bytes, format)) {
            is AppResult.Success -> {
                val imported = result.data.importedIds.size
                val warnings = result.data.warnings.size
                val message = if (warnings > 0) {
                    "Импортировано: $imported, предупреждений: $warnings"
                } else {
                    "Импортировано заявок: $imported"
                }
                ImportApplicationsResult.Success(message)
            }

            is AppResult.Error -> ImportApplicationsResult.Error(
                message = result.error.message.ifBlank { "Не удалось импортировать файл" },
            )
        }
    }

    suspend fun exportApplication(
        applicationId: ApplicationId,
        format: ExportFormat,
    ): ExportApplicationResult {
        return when (val result = applicationsRepository.export(applicationId, format)) {
            is AppResult.Success -> {
                val extension = if (format == ExportFormat.JSON) "json" else "csv"
                ExportApplicationResult.Success(
                    bytes = result.data,
                    format = format,
                    suggestedFileName = "application_${applicationId.raw}.$extension",
                )
            }

            is AppResult.Error -> ExportApplicationResult.Error(
                message = result.error.message.ifBlank { "Не удалось выгрузить заявку" },
            )
        }
    }

    suspend fun deleteApplication(applicationId: ApplicationId): DeleteApplicationResult {
        return when (val result = applicationsRepository.delete(applicationId)) {
            is AppResult.Success -> DeleteApplicationResult.Success
            is AppResult.Error -> DeleteApplicationResult.Error(
                message = result.error.message.ifBlank { "Не удалось удалить заявку" },
            )
        }
    }
}

sealed interface ImportApplicationsResult {
    data class Success(val message: String) : ImportApplicationsResult
    data class Error(val message: String) : ImportApplicationsResult
}

sealed interface ExportApplicationResult {
    data class Success(
        val bytes: ByteArray,
        val format: ExportFormat,
        val suggestedFileName: String,
    ) : ExportApplicationResult

    data class Error(val message: String) : ExportApplicationResult
}

sealed interface DeleteApplicationResult {
    data object Success : DeleteApplicationResult
    data class Error(val message: String) : DeleteApplicationResult
}
