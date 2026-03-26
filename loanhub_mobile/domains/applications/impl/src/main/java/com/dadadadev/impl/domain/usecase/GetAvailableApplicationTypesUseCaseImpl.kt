package com.dadadadev.impl.domain.usecase

import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.api.domain.usecase.GetAvailableApplicationTypesUseCase

class GetAvailableApplicationTypesUseCaseImpl : GetAvailableApplicationTypesUseCase {
    override suspend fun invoke(): List<ApplicationType> = listOf(
        ApplicationType.CONSUMER_CREDIT,
        ApplicationType.CREDIT_CARD,
        ApplicationType.MORTGAGE,
        ApplicationType.AUTO_LOAN,
        ApplicationType.LEASING,
    )
}
