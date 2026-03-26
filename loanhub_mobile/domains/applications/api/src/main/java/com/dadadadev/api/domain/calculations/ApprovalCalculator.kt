package com.dadadadev.api.domain.calculations

import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.Money
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError

interface ApprovalCalculator {
    fun calculateForApplication(application: Application): AppResult<ApprovalProbability, CustomDomainError>
    fun calculate(monthlyPayment: Money, monthlyIncome: Money): AppResult<ApprovalProbability, CustomDomainError>
}
