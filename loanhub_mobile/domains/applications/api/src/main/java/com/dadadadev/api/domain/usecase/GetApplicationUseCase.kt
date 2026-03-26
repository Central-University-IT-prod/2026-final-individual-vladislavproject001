package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/** Получить заявку по id (черновик или поданную). */
interface GetApplicationUseCase {
    suspend operator fun invoke(id: ApplicationId): AppResult<Application, CustomDomainError>
}
