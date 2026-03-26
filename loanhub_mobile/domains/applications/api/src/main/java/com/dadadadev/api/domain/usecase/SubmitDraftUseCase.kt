package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/** Отправить черновик как заявку (черновик превращается в поданную заявку). */
interface SubmitDraftUseCase {
    suspend operator fun invoke(id: ApplicationId): AppResult<Unit, CustomDomainError>
}
