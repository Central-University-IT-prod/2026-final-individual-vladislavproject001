package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface SearchPartnersUseCase {
    suspend operator fun invoke(query: String, limit: Int): AppResult<List<PartnerProduct>, CustomDomainError>
}
