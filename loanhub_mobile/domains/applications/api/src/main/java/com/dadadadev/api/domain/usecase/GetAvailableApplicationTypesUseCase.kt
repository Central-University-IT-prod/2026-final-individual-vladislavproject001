package com.dadadadev.api.domain.usecase

import com.dadadadev.domain.model.ApplicationType

fun interface GetAvailableApplicationTypesUseCase {
    suspend operator fun invoke(): List<ApplicationType>
}