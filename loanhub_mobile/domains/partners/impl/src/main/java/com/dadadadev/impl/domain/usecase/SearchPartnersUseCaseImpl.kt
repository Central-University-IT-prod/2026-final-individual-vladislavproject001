package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.PartnersRepository
import com.dadadadev.api.domain.usecase.SearchPartnersUseCase

class SearchPartnersUseCaseImpl(
    private val repository: PartnersRepository,
) : SearchPartnersUseCase {
    override suspend fun invoke(query: String, limit: Int) =
        repository.search(query = query, limit = limit)
}
