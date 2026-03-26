package com.dadadadev.impl.domain.usecase

import com.dadadadev.api.domain.repository.ExchangeRepository
import com.dadadadev.api.domain.usecase.GetExchangeRateUseCase

class GetExchangeRateUseCaseImpl(
    private val exchangeRepository: ExchangeRepository,
) : GetExchangeRateUseCase {
    override suspend fun invoke(fromCode: String, toCode: String) =
        exchangeRepository.getRate(fromCode, toCode)
}
