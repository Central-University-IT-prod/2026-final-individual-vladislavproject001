package com.dadadadev.impl.domain.repository

import com.dadadadev.api.data.source.ApplicationsLocalSource
import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.ApplicationId
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.payload.AutoLoanPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.CreditCardPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.model.payload.MortgagePayload
import com.dadadadev.api.domain.repository.ApplicationComparisonRow
import com.dadadadev.api.domain.repository.ApplicationComparisonTable
import com.dadadadev.api.domain.repository.ApplicationsAnalytics
import com.dadadadev.api.domain.repository.ComparisonCell
import com.dadadadev.api.domain.repository.ComparisonMetric
import com.dadadadev.api.mappers.ApplicationToSummaryMapper
import com.dadadadev.common.result.AppResult
import com.dadadadev.common.result.getOrNull
import com.dadadadev.common.ui.formatters.formatAsApplicationDate
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.domain.model.ApplicationType
import kotlinx.coroutines.flow.first

class ApplicationsAnalyticsImpl(
    private val localSource: ApplicationsLocalSource,
    private val approvalCalculator: ApprovalCalculator,
    private val applicationToSummaryMapper: ApplicationToSummaryMapper
) : ApplicationsAnalytics {

    override suspend fun compareWithSameType(id: ApplicationId): AppResult<ApplicationComparisonTable, CustomDomainError> {
        val appResult = localSource.getById(id)
        val app = (appResult as? AppResult.Success)?.data ?: return appResult as AppResult.Error
        val all = localSource.observeAll().first()
        val sameType = all.filter { it.type == app.type }
        val columns = sameType.map { applicationToSummaryMapper.toSummary(it, approvalCalculator) }
        val rows = buildComparisonRows(sameType)
        return AppResult.Success(ApplicationComparisonTable(columns = columns, rows = rows))
    }

    private fun buildComparisonRows(applications: List<Application>): List<ApplicationComparisonRow> {
        if (applications.isEmpty()) return emptyList()

        val metrics = getMetricsForType(applications.first().type)

        return metrics.map { metric ->
            val cells = applications.map { app ->
                val value = getDisplayValue(app, metric)
                ComparisonCell(app.id, value)
            }.highlightDifferences()

            ApplicationComparisonRow(
                metric = metric,
                title = metric.label,
                cells = cells,
            )
        }
    }

    private fun getMetricsForType(type: ApplicationType): List<ComparisonMetric> {
        val base = listOf(
            ComparisonMetric.STATUS,
            ComparisonMetric.CREATED_AT,
            ComparisonMetric.MONTHLY_INCOME,
            ComparisonMetric.EMPLOYER,
        )

        val withApproval = base + ComparisonMetric.APPROVAL_PROBABILITY

        return when (type) {
            ApplicationType.CONSUMER_CREDIT -> withApproval + listOf(
                ComparisonMetric.AMOUNT,
                ComparisonMetric.TERM_MONTHS,
            )
            ApplicationType.MORTGAGE -> withApproval + listOf(
                ComparisonMetric.AMOUNT,
                ComparisonMetric.TERM_MONTHS,
            )
            ApplicationType.AUTO_LOAN -> withApproval + listOf(
                ComparisonMetric.AMOUNT,
                ComparisonMetric.TERM_MONTHS,
                ComparisonMetric.VEHICLE_INFO,
            )
            ApplicationType.LEASING -> withApproval + listOf(
                ComparisonMetric.AMOUNT,
                ComparisonMetric.TERM_MONTHS,
            )
            ApplicationType.CREDIT_CARD -> base
        }
    }

    private fun getDisplayValue(application: Application, metric: ComparisonMetric): String {
        val payload = application.payload
        return when (metric) {
            ComparisonMetric.STATUS -> application.status.title
            ComparisonMetric.CREATED_AT -> application.createdAt.formatAsApplicationDate()
            ComparisonMetric.AMOUNT -> when (payload) {
                is ConsumerCreditPayload -> formatMoney(payload.amount)
                is MortgagePayload -> formatMoney(payload.amount)
                is AutoLoanPayload -> formatMoney(payload.amount)
                is LeasingPayload -> formatMoney(payload.leasingItemPrice)
                else -> "—"
            }
            ComparisonMetric.TERM_MONTHS -> when (payload) {
                is ConsumerCreditPayload -> payload.termMonths.toString()
                is MortgagePayload -> payload.termMonths.toString()
                is AutoLoanPayload -> payload.termMonths.toString()
                is LeasingPayload -> payload.termMonths.toString()
                else -> "—"
            }
            ComparisonMetric.MONTHLY_INCOME -> when (payload) {
                is ConsumerCreditPayload -> formatMoney(payload.monthlyIncome)
                is MortgagePayload -> formatMoney(payload.monthlyIncome)
                is AutoLoanPayload -> formatMoney(payload.monthlyIncome)
                is CreditCardPayload -> formatMoney(payload.monthlyIncome)
                is LeasingPayload -> formatMoney(payload.monthlyIncome)
            }
            ComparisonMetric.MONTHLY_PAYMENT -> "—"
            ComparisonMetric.PROPERTY_PRICE -> when (payload) {
                is MortgagePayload -> formatMoney(payload.propertyPrice)
                else -> "—"
            }
            ComparisonMetric.DOWN_PAYMENT -> when (payload) {
                is MortgagePayload -> formatMoney(payload.downPayment)
                is AutoLoanPayload -> formatMoney(payload.downPayment)
                else -> "—"
            }
            ComparisonMetric.VEHICLE_PRICE -> when (payload) {
                is AutoLoanPayload -> formatMoney(payload.vehiclePrice)
                else -> "—"
            }
            ComparisonMetric.DESIRED_LIMIT -> when (payload) {
                is CreditCardPayload -> formatMoney(payload.desiredLimit)
                else -> "—"
            }
            ComparisonMetric.PURPOSE -> when (payload) {
                is ConsumerCreditPayload -> payload.purpose.title
                else -> "—"
            }
            ComparisonMetric.HAS_CO_BORROWER -> when (payload) {
                is MortgagePayload -> if (payload.hasCoBorrower) "Да" else "Нет"
                else -> "—"
            }
            ComparisonMetric.VEHICLE_INFO -> when (payload) {
                is AutoLoanPayload -> {
                    val v = payload.vehicle
                    v.brand
                }
                else -> "—"
            }
            ComparisonMetric.DEALER -> when (payload) {
                is AutoLoanPayload -> payload.dealer ?: "—"
                else -> "—"
            }
            ComparisonMetric.PRODUCT_NAME -> when (payload) {
                is CreditCardPayload -> payload.productName ?: "—"
                else -> "—"
            }
            ComparisonMetric.COMMENT -> when (payload) {
                is ConsumerCreditPayload -> payload.comment ?: "—"
                else -> "—"
            }
            ComparisonMetric.EMPLOYER -> when (payload) {
                is ConsumerCreditPayload -> payload.employer?.name ?: "—"
                is MortgagePayload -> payload.employer?.name ?: "—"
                is AutoLoanPayload -> payload.employer?.name ?: "—"
                is CreditCardPayload -> payload.employer?.name ?: "—"
                is LeasingPayload -> payload.employer?.name ?: "—"
            }
            ComparisonMetric.APPROVAL_PROBABILITY -> approvalCalculator
                .calculateForApplication(application)
                .getOrNull()
                ?.let { (it as? ApprovalProbability.Value)?.level?.title ?: "—" }
                ?: "—"
        }
    }

    private fun formatMoney(money: Money): String =
        if (money.currency.code == "RUB") "₽ ${money.amount}" else "${money.amount} ${money.currency.code}"

    private fun List<ComparisonCell>.highlightDifferences(): List<ComparisonCell> {
        val values = map { it.displayValue }
        val frequency = values.groupingBy { it }.eachCount()
        val maxCount = frequency.values.maxOrNull() ?: 0
        val mostFrequent = if (maxCount > 1) {
            frequency.filter { it.value == maxCount }.keys.firstOrNull()
        } else null

        return map { cell ->
            val isDifferent = when {
                mostFrequent != null -> cell.displayValue != mostFrequent
                else -> true
            }
            cell.copy(isDifferent = isDifferent)
        }
    }
}
