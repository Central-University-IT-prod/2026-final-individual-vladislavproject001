package com.dadadadev.impl.domain.draft

import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.usecase.CreateDraftUseCase
import com.dadadadev.api.domain.usecase.GetApplicationUseCase
import com.dadadadev.api.domain.usecase.SubmitDraftUseCase
import com.dadadadev.api.domain.usecase.UpdateDraftUseCase
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.domain.model.ApplicationType

class ApplicationFormDraftInteractor(
    private val createDraftUseCase: CreateDraftUseCase,
    private val getApplicationUseCase: GetApplicationUseCase,
    private val updateDraftUseCase: UpdateDraftUseCase,
    private val submitDraftUseCase: SubmitDraftUseCase,
) {

    suspend fun loadEditableDraft(rawDraftId: String?): DraftLoadResult {
        if (rawDraftId.isNullOrBlank()) return DraftLoadResult()

        return when (val result = getApplicationUseCase(ApplicationId(rawDraftId))) {
            is AppResult.Success -> {
                if (result.data.status == ApplicationStatus.DRAFT) {
                    DraftLoadResult(application = result.data)
                } else {
                    DraftLoadResult(errorMessage = "Можно редактировать только черновики")
                }
            }

            is AppResult.Error -> DraftLoadResult(errorMessage = "Не удалось загрузить черновик")
        }
    }

    suspend fun ensureDraftId(
        currentDraftId: String?,
        hasAnyInput: Boolean,
        applicationType: ApplicationType,
    ): DraftCreationResult {
        if (currentDraftId != null) return DraftCreationResult(draftId = currentDraftId)
        if (!hasAnyInput) return DraftCreationResult(draftId = null)

        return when (val result = createDraftUseCase(applicationType)) {
            is AppResult.Success -> DraftCreationResult(draftId = result.data.raw)
            is AppResult.Error -> DraftCreationResult(
                draftId = null,
                errorMessage = "Не удалось создать черновик",
            )
        }
    }

    suspend fun saveDraft(
        draftId: String,
        payload: ApplicationPayload,
    ): AppResult<Unit, CustomDomainError> {
        return updateDraftUseCase(ApplicationId(draftId), payload)
    }

    suspend fun submitDraft(draftId: String): AppResult<Unit, CustomDomainError> {
        return submitDraftUseCase(ApplicationId(draftId))
    }
}

data class DraftLoadResult(
    val application: Application? = null,
    val errorMessage: String? = null,
)

data class DraftCreationResult(
    val draftId: String?,
    val errorMessage: String? = null,
)
