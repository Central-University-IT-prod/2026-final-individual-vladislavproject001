package com.dadadadev.impl.domain.preview

import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.ApplicationStatus
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.usecase.GetExchangeRateUseCase
import com.dadadadev.api.mappers.ApplicationPreviewMapper
import com.dadadadev.api.ui.PreviewPage
import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.getOrElse
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.domain.model.Currency
import java.time.Instant

class ApplicationFormPreviewInteractor(
    private val approvalCalculator: ApprovalCalculator,
    private val getExchangeRateUseCase: GetExchangeRateUseCase,
    private val applicationPreviewMapper: ApplicationPreviewMapper,
) {

    fun buildDraftApplication(
        draftId: String?,
        applicationType: ApplicationType,
        payload: ApplicationPayload,
    ): Application {
        return Application(
            id = ApplicationId(draftId ?: ""),
            type = applicationType,
            status = ApplicationStatus.DRAFT,
            createdAt = Instant.now(),
            payload = payload,
        )
    }

    fun hasConvertibleCurrency(payload: ApplicationPayload): Boolean {
        return com.dadadadev.impl.presentation.viewmodel.mappers.ApplicationFormPayloadMapper
            .extractNonRubCurrencies(payload)
            .isNotEmpty()
    }

    suspend fun loadRatesToRub(payload: ApplicationPayload): Map<Currency, Double> {
        val rates = LinkedHashMap<Currency, Double>()
        com.dadadadev.impl.presentation.viewmodel.mappers.ApplicationFormPayloadMapper
            .extractNonRubCurrencies(payload)
            .forEach { currency ->
                val exchangeResult = getExchangeRateUseCase(currency.code, Currency.RUB.code)
                val exchangeData = exchangeResult.getOrElse { return emptyMap() }
                rates[currency] = exchangeData.rate.toDouble()
            }
        return rates
    }

    fun buildPreviewPages(
        app: Application,
        ratesToRub: Map<Currency, Double>,
        convertToRub: Boolean,
        showConversionLoading: Boolean,
    ): List<PreviewPage> {
        return applicationPreviewMapper.toPages(
            app = app,
            rateToRub = previewRateResolver(ratesToRub),
            approval = resolvePreviewApproval(app),
            convertToRub = convertToRub,
            showConversionLoading = showConversionLoading,
        )
    }

    private fun previewRateResolver(ratesToRub: Map<Currency, Double>): (String) -> Double = { code ->
        ratesToRub.entries.firstOrNull { it.key.code == code }?.value ?: 1.0
    }

    private fun resolvePreviewApproval(app: Application): ApprovalProbability? {
        return when (val result = approvalCalculator.calculateForApplication(app)) {
            is AppResult.Success -> result.data as? ApprovalProbability.Value
            is AppResult.Error -> null
        }
    }
}
