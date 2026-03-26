package com.dadadadev.impl.domain.validation

import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.usecase.ValidatePayloadIssuesUseCase
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormPage
import com.dadadadev.impl.presentation.viewmodel.mappers.ApplicationFormValidationMapper

class ApplicationFormValidationInteractor(
    private val validatePayloadIssuesUseCase: ValidatePayloadIssuesUseCase,
) {

    suspend fun validateCurrentStep(
        payload: ApplicationPayload,
        pages: List<FormPage>,
        pageIndex: Int,
        touched: Set<FieldKey>,
        showAllVisible: Boolean,
    ): ApplicationFormValidationResult {
        val blockingErrors = validateBlockingErrors(
            payload = payload,
            pages = pages,
            pageIndex = pageIndex,
        )
        val visibleErrors = if (showAllVisible) {
            blockingErrors
        } else {
            blockingErrors.filterKeys(touched::contains)
        }
        val canGoNext = blockingErrors.isEmpty()
        val canSubmit = canGoNext && pageIndex == pages.lastIndex

        return ApplicationFormValidationResult(
            visibleErrors = visibleErrors,
            blockingErrors = blockingErrors,
            canGoNext = canGoNext,
            canSubmit = canSubmit,
        )
    }

    suspend fun validateEntirePayload(
        payload: ApplicationPayload,
        pages: List<FormPage>,
    ): Map<FieldKey, String?> {
        val issues = validatePayloadIssuesUseCase(payload, scope = null)
        return ApplicationFormValidationMapper.issuesToErrorMap(issues, pages)
    }

    fun resolveTargetPageIndex(
        errors: Map<FieldKey, String?>,
        pages: List<FormPage>,
        fallbackIndex: Int,
    ): Int? {
        val firstKey = errors.keys.firstOrNull() ?: return null
        return pages.indexOfFirst { page ->
            page.fields.any { it.key == firstKey }
        }.takeIf { it >= 0 } ?: fallbackIndex
    }

    private suspend fun validateBlockingErrors(
        payload: ApplicationPayload,
        pages: List<FormPage>,
        pageIndex: Int,
    ): Map<FieldKey, String?> {
        val page = pages.getOrNull(pageIndex) ?: return emptyMap()
        val scope = page.fields.flatMap { it.validationFields }.toSet()
        if (scope.isEmpty()) return emptyMap()

        val issues = validatePayloadIssuesUseCase(payload, scope)
        return ApplicationFormValidationMapper.issuesToErrorMap(issues, pages)
    }
}

data class ApplicationFormValidationResult(
    val visibleErrors: Map<FieldKey, String?>,
    val blockingErrors: Map<FieldKey, String?>,
    val canGoNext: Boolean,
    val canSubmit: Boolean,
)
