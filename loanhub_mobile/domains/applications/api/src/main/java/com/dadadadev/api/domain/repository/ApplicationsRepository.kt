package com.dadadadev.api.domain.repository

import com.dadadadev.api.domain.export.ExportFormat
import com.dadadadev.api.domain.export.ImportFormat
import com.dadadadev.api.domain.export.ImportResult
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.ui.ApplicationFilter
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import kotlinx.coroutines.flow.Flow

/** Единственная точка входа к данным заявок (DI-инверсия для data layer). */
interface ApplicationsRepository {

    /** Наблюдение списка (обычно “холодный” Flow из impl). */
    fun observeAll(filter: ApplicationFilter = ApplicationFilter.Default): Flow<List<ApplicationSummary>>

    /** Получить заявку по id. */
    suspend fun getById(id: ApplicationId): AppResult<Application, CustomDomainError>

    /** Создать черновик нужного типа и вернуть его id. */
    suspend fun createDraft(type: ApplicationType): AppResult<ApplicationId, CustomDomainError>

    /**
     * Обновить черновик целиком (payload immutable).
     * Под MVI это проще и безопаснее, чем строковые patch-ключи.
     */
    suspend fun updateDraftPayload(id: ApplicationId, payload: ApplicationPayload): AppResult<Unit, CustomDomainError>

    /** Удалить заявку (поведение: hard/soft delete решает impl). */
    suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError>

    /** Отправить заявку. */
    suspend fun submit(id: ApplicationId): AppResult<Unit, CustomDomainError>

    /** Синхронизация отправленных заявок с сервером. */
    suspend fun syncSubmittedApplications(): AppResult<Unit, CustomDomainError>

    /** Экспорт заявки в JSON/CSV. */
    suspend fun export(id: ApplicationId, format: ExportFormat): AppResult<ByteArray, CustomDomainError>

    /** Импорт заявок из JSON/CSV. */
    suspend fun import(bytes: ByteArray, format: ImportFormat): AppResult<ImportResult, CustomDomainError>
}
