package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.domain.model.ApplicationType

/**
 * Создать черновик заявки при выборе типа кредита (клик по карточке).
 * Сценарий: пользователь выбирает кредит → вызывается CreateDraft → открывается экран заявки с id → поля правятся (UpdateDraft) → в конце SubmitDraft.
 */
interface CreateDraftUseCase {
    suspend operator fun invoke(type: ApplicationType): AppResult<ApplicationId, CustomDomainError>
}
