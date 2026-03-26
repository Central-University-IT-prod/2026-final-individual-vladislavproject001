package com.dadadadev.api.data.source

import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.flow.Flow

/**
 * Порт локального хранилища заявок (БД, кэш).
 * Реализации — в data-impl; домен от них не зависит (dependency inversion).
 */
interface ApplicationsLocalSource {

    /** Поток всех заявок (репозиторий применяет фильтр и маппинг в summary). */
    fun observeAll(): Flow<List<Application>>

    suspend fun getById(id: ApplicationId): AppResult<Application, CustomDomainError>

    suspend fun save(application: Application): AppResult<Unit, CustomDomainError>

    suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError>
}
