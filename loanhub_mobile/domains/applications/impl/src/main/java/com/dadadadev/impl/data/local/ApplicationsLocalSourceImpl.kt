package com.dadadadev.impl.data.local

import com.dadadadev.api.data.source.ApplicationsLocalSource
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.impl.data.local.room.dao.ApplicationDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ApplicationsLocalSourceImpl(
    private val dao: ApplicationDao,
) : ApplicationsLocalSource {

    override fun observeAll(): Flow<List<Application>> =
        dao.observeAll().map { list -> list.map { ApplicationEntityMapper.toApplication(it) } }

    override suspend fun getById(id: ApplicationId): AppResult<Application, CustomDomainError> {
        val entity = dao.getById(id.raw) ?: return AppResult.Error(CustomDomainError("Application ${id.raw} not found"))
        return AppResult.Success(ApplicationEntityMapper.toApplication(entity))
    }

    override suspend fun save(application: Application): AppResult<Unit, CustomDomainError> {
        return try {
            dao.insert(ApplicationEntityMapper.toEntity(application))
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to save", e))
        }
    }

    override suspend fun delete(id: ApplicationId): AppResult<Unit, CustomDomainError> {
        return try {
            dao.deleteById(id.raw)
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError(e.message ?: "Failed to delete", e))
        }
    }
}
