package com.dadadadev.api.data.source

import com.dadadadev.api.domain.model.PartnerProduct
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface PartnersRemoteSource {
    suspend fun search(query: String, limit: Int): AppResult<List<PartnerProduct>, CustomDomainError>
}
