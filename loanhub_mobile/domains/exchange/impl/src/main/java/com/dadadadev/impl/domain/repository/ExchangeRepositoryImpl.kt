package com.dadadadev.impl.domain.repository

import com.dadadadev.api.domain.model.ExchangeQuote
import com.dadadadev.api.domain.repository.ExchangeRepository
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.api.data.source.ExchangeRemoteSource
import java.math.BigDecimal
import java.time.Instant

class ExchangeRepositoryImpl(
    private val remoteSource: ExchangeRemoteSource,
) : ExchangeRepository {
    override suspend fun getRate(fromCode: String, toCode: String): AppResult<ExchangeQuote, CustomDomainError> {
        return try {
            val normalizedFrom = fromCode.uppercase()
            val normalizedTo = toCode.uppercase()
            if (normalizedFrom == normalizedTo) {
                AppResult.Success(
                    ExchangeQuote(
                        fromCode = normalizedFrom,
                        toCode = normalizedTo,
                        rate = BigDecimal.ONE,
                        asOf = Instant.now(),
                    )
                )
            } else {
                val rate = remoteSource.fetchRate(normalizedFrom, normalizedTo)
                AppResult.Success(
                    ExchangeQuote(
                        fromCode = normalizedFrom,
                        toCode = normalizedTo,
                        rate = BigDecimal.valueOf(rate),
                        asOf = Instant.now(),
                    )
                )
            }
        } catch (e: Exception) {
            AppResult.Error(CustomDomainError("Failed to load exchange rate $fromCode->$toCode", e))
        }
    }
}
