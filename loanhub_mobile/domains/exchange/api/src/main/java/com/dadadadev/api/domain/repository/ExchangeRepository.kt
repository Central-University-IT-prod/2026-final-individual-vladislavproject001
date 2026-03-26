package com.dadadadev.api.domain.repository

import com.dadadadev.api.domain.model.ExchangeQuote
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface ExchangeRepository {
    suspend fun getRate(fromCode: String, toCode: String): AppResult<ExchangeQuote, CustomDomainError>
}
