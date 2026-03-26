package com.dadadadev.impl.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.domain.model.Currency
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.payload.AutoLoanPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.CreditCardPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.model.payload.MortgagePayload
import com.dadadadev.api.domain.repository.ApplicationsAnalytics
import com.dadadadev.api.domain.usecase.GetApplicationUseCase
import com.dadadadev.api.domain.usecase.GetApprovalProbabilityUseCase
import com.dadadadev.api.domain.usecase.GetExchangeRateUseCase
import com.dadadadev.api.mappers.ApplicationPreviewMapper
import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.getOrElse
import kotlinx.coroutines.launch
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

class ApplicationViewViewModel(
    private val getApplicationUseCase: GetApplicationUseCase,
    private val getApprovalProbabilityUseCase: GetApprovalProbabilityUseCase,
    private val getExchangeRateUseCase: GetExchangeRateUseCase,
    private val applicationPreviewMapper: ApplicationPreviewMapper,
    private val applicationsAnalytics: ApplicationsAnalytics,
) : ViewModel(), ContainerHost<ApplicationViewState, ApplicationViewSideEffect> {
    override val container = container<ApplicationViewState, ApplicationViewSideEffect>(ApplicationViewState())

    private var initialized = false
    private var loadedApplication: Application? = null
    private var loadedRatesToRub: Map<Currency, Double> = emptyMap()
    private var loadedApproval: ApprovalProbability? = null

    fun init(applicationId: String) = intent {
        if (initialized) return@intent
        initialized = true

        reduce { state.copy(isLoading = true) }
        loadApplication(applicationId)
    }

    private fun loadApplication(applicationId: String) {
        viewModelScope.launch {
            val applicationId = ApplicationId(applicationId)

            val application = when (val result = getApplicationUseCase(applicationId)) {
                is AppResult.Success -> result.data
                is AppResult.Error -> {
                    intent {
                        reduce { state.copy(isLoading = false) }
                        postSideEffect(ApplicationViewSideEffect.ShowError("Не удалось загрузить заявку"))
                    }
                    return@launch
                }
            }

            val approval = when (val result = getApprovalProbabilityUseCase(applicationId)) {
                is AppResult.Success -> result.data
                is AppResult.Error -> {
                    intent {
                        reduce { state.copy(isLoading = false) }
                        postSideEffect(ApplicationViewSideEffect.ShowError("Не удалось рассчитать вероятность"))
                    }
                    return@launch
                }
            }

            val comparison = when (val result = applicationsAnalytics.compareWithSameType(applicationId)) {
                is AppResult.Success -> result.data
                is AppResult.Error -> {
                    intent {
                        reduce { state.copy(isLoading = false) }
                        postSideEffect(ApplicationViewSideEffect.ShowError("Не удалось сравнить с похожими заявками"))
                    }
                    return@launch
                }
            }

            val hasConvertibleCurrency = extractNonRubCurrencies(application).isNotEmpty()
            loadedApplication = application
            loadedApproval = approval

            val pages = applicationPreviewMapper.toPages(
                app = application,
                rateToRub = previewRateResolver(loadedRatesToRub),
                approval = approval,
                convertToRub = false,
                showConversionLoading = hasConvertibleCurrency,
            )

            intent {
                reduce {
                    state.copy(
                        isLoading = false,
                        pages = pages,
                        comparisonTable = comparison,
                        hasConvertibleCurrency = hasConvertibleCurrency,
                        convertToRub = false,
                        isConversionLoading = hasConvertibleCurrency,
                    )
                }
            }

            if (hasConvertibleCurrency) {
                launchConversion(application, approval)
            }
        }
    }

    fun onBack() = intent {
        postSideEffect(ApplicationViewSideEffect.NavigateBack)
    }

    private suspend fun loadRatesToRub(application: Application): Map<Currency, Double> {
        val rates = LinkedHashMap<Currency, Double>()
        extractNonRubCurrencies(application).forEach { currency ->
            val exchangeResult = getExchangeRateUseCase(currency.code, Currency.RUB.code)
            val exchangeData = exchangeResult.getOrElse { return emptyMap() }
            rates[currency] = exchangeData.rate.toDouble()
        }
        return rates
    }

    private fun launchConversion(application: Application, approval: ApprovalProbability?) {
        viewModelScope.launch {
            val rates = loadRatesToRub(application)
            intent {
                if (rates.isEmpty()) {
                    reduce { state.copy(isConversionLoading = false, convertToRub = false) }
                    postSideEffect(ApplicationViewSideEffect.ShowError("Не удалось загрузить курсы валют"))
                    return@intent
                }

                loadedRatesToRub = rates
                val pages = applicationPreviewMapper.toPages(
                    app = application,
                    rateToRub = previewRateResolver(rates),
                    approval = approval,
                    convertToRub = true,
                    showConversionLoading = false,
                )
                reduce {
                    state.copy(
                        pages = pages,
                        convertToRub = true,
                        isConversionLoading = false,
                    )
                }
            }
        }
    }

    private fun extractNonRubCurrencies(application: Application): Set<Currency> {
        val payload = application.payload
        val moneyFields = mutableListOf<Money>()
        when (payload) {
            is ConsumerCreditPayload -> {
                moneyFields += payload.monthlyIncome
                moneyFields += payload.amount
            }
            is MortgagePayload -> {
                moneyFields += payload.monthlyIncome
                moneyFields += payload.amount
                moneyFields += payload.propertyPrice
                moneyFields += payload.downPayment
            }
            is AutoLoanPayload -> {
                moneyFields += payload.monthlyIncome
                moneyFields += payload.amount
                moneyFields += payload.vehiclePrice
                moneyFields += payload.downPayment
            }
            is CreditCardPayload -> {
                moneyFields += payload.monthlyIncome
                moneyFields += payload.desiredLimit
            }
            is LeasingPayload -> {
                moneyFields += payload.monthlyIncome
                moneyFields += payload.leasingItemPrice
            }
        }
        return moneyFields.map { it.currency }.filter { it != Currency.RUB }.toSet()
    }

    private fun previewRateResolver(ratesToRub: Map<Currency, Double>): (String) -> Double = { code ->
        ratesToRub.entries.firstOrNull { it.key.code == code }?.value ?: 1.0
    }
}
