package com.dadadadev.api.mappers

import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.ui.ApplicationSummary

interface ApplicationToSummaryMapper {
    fun toSummary(
        app: Application,
        approvalCalculator: ApprovalCalculator,
    ): ApplicationSummary
}
