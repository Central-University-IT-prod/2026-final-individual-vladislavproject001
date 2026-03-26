package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.PartnersRemoteSource
import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.api.domain.repository.PartnersRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

class PartnersRepositoryImpl(
    private val remoteSource: PartnersRemoteSource,
) : PartnersRepository {
    override suspend fun search(query: String, limit: Int): AppResult<List<PartnerProduct>, CustomDomainError> {
        val normalizedLimit = limit.coerceIn(MIN_LIMIT, MAX_LIMIT)
        return remoteSource.search(query = query.trim(), limit = normalizedLimit)
    }

    private companion object {
        const val MIN_LIMIT = 1
        const val MAX_LIMIT = 100
    }
}
