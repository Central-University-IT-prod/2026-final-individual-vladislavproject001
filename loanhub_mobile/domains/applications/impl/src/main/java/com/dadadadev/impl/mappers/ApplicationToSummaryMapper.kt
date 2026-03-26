package com.dadadadev.impl.mappers

import com.dadadadev.api.domain.calculations.ApprovalCalculator
import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.model.payload.AutoLoanPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.CreditCardPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.model.payload.MortgagePayload
import com.dadadadev.api.mappers.ApplicationToSummaryMapper
import com.dadadadev.api.ui.ApplicationSummary
import com.dadadadev.common.result.getOrNull

class ApplicationToSummaryMapperImpl : ApplicationToSummaryMapper {

    override fun toSummary(
        app: Application,
        approvalCalculator: ApprovalCalculator,
    ): ApplicationSummary {
        val title = buildTitle(app)
        val amount = amountFromPayload(app)
        val termMonths = termMonthsFromPayload(app)
        val approval = approvalCalculator.calculateForApplication(app).getOrNull() as? ApprovalProbability.Value

        return ApplicationSummary(
            id = app.id,
            type = app.type,
            status = app.status,
            createdAt = app.createdAt,
            title = title,
            amount = amount,
            termMonths = termMonths,
            approval = approval,
            searchIndex = buildSearchIndex(
                app = app,
                title = title,
                amount = amount,
                termMonths = termMonths,
                approval = approval,
            ),
        )
    }

    private fun buildTitle(app: Application): String {
        val typeLabel = app.type.title
        val applicantName = applicantShortName(app.payload)
        return if (applicantName != null) "$typeLabel — $applicantName" else typeLabel
    }

    private fun applicantShortName(payload: ApplicationPayload): String? {
        val applicant: Applicant? = when (payload) {
            is ConsumerCreditPayload -> payload.applicant
            is MortgagePayload -> payload.applicant
            is AutoLoanPayload -> payload.applicant
            is CreditCardPayload -> payload.applicant
            is LeasingPayload -> payload.applicant
        }
        val name = applicant?.name ?: return null
        val initial = name.firstName.firstOrNull()?.uppercaseChar()?.let { "$it." } ?: ""
        return "${name.lastName} $initial".trim()
    }

    private fun amountFromPayload(app: Application): Money? = when (val p = app.payload) {
        is ConsumerCreditPayload -> p.amount
        is MortgagePayload -> p.amount
        is AutoLoanPayload -> p.amount
        is CreditCardPayload -> null
        is LeasingPayload -> p.leasingItemPrice
    }

    private fun termMonthsFromPayload(app: Application): Int? = when (val p = app.payload) {
        is ConsumerCreditPayload -> p.termMonths
        is MortgagePayload -> p.termMonths
        is AutoLoanPayload -> p.termMonths
        is CreditCardPayload -> null
        is LeasingPayload -> p.termMonths
    }

    private fun buildSearchIndex(
        app: Application,
        title: String,
        amount: Money?,
        termMonths: Int?,
        approval: ApprovalProbability.Value?,
    ): String {
        val parts = mutableListOf(
            app.id.raw,
            title,
            app.type.title,
            app.type.name,
            app.status.title,
            app.status.name,
            app.createdAt.toString(),
            app.payload.toString(),
        )

        amount?.let { money ->
            val plain = money.amount.toPlainString()
            val trimmed = money.amount.stripTrailingZeros().toPlainString()
            parts += plain
            parts += trimmed
            parts += plain.filter(Char::isDigit)
            parts += money.currency.name
            parts += money.currency.code
        }

        termMonths?.let {
            parts += it.toString()
            parts += "$it месяцев"
        }

        approval?.let {
            parts += it.level.title
            parts += it.level.name
            parts += it.nPercent.toPlainString()
        }

        return parts.joinToString(separator = " ")
    }
}
