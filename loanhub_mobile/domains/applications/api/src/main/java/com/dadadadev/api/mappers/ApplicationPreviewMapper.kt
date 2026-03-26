package com.dadadadev.api.mappers

import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.ui.PreviewPage

interface ApplicationPreviewMapper {
    fun toPages(
        app: Application,
        rateToRub: (currency: String) -> Double,
        approval: ApprovalProbability? = null,
        convertToRub: Boolean = true,
        showConversionLoading: Boolean = false,
    ): List<PreviewPage>
}
