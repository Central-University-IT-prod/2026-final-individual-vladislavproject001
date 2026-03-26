package com.dadadadev.api.data.source

import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.SubmittedSyncApplication
import com.dadadadev.api.domain.model.Application
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

/**
 * Порт удалённого API заявок (отправка, подсказки).
 * Реализации — в data-impl; домен от них не зависит (dependency inversion).
 */
interface ApplicationsRemoteSource {
    suspend fun submit(id: ApplicationId): AppResult<Unit, CustomDomainError>

    suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError>

    suspend fun listSubmittedSync(): AppResult<List<SubmittedSyncApplication>, CustomDomainError>

    suspend fun upsertSubmitted(application: Application): AppResult<Unit, CustomDomainError>
}
