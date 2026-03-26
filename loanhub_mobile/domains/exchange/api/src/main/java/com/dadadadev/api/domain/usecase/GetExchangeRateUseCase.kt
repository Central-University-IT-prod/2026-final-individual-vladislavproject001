package com.dadadadev.api.domain.usecase

import com.dadadadev.api.domain.model.ExchangeQuote
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface GetExchangeRateUseCase {
    suspend operator fun invoke(fromCode: String, toCode: String): AppResult<ExchangeQuote, CustomDomainError>
}
