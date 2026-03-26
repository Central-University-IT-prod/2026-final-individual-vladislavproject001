package com.dadadadev.impl.mappers

import com.dadadadev.api.domain.calculations.ApprovalProbability
import com.dadadadev.api.domain.model.Application
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.EmployerInfo
import com.dadadadev.api.domain.model.payload.AutoLoanPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.CreditCardPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.model.payload.MortgagePayload
import com.dadadadev.api.mappers.ApplicationPreviewMapper
import com.dadadadev.api.ui.HighlightColor
import com.dadadadev.api.ui.PreviewPage
import com.dadadadev.api.ui.PreviewRow
import java.math.BigDecimal
import java.math.RoundingMode

class ApplicationPreviewMapperImpl : ApplicationPreviewMapper {
    override fun toPages(
        app: Application,
        rateToRub: (String) -> Double,
        approval: ApprovalProbability?,
        convertToRub: Boolean,
        showConversionLoading: Boolean,
    ): List<PreviewPage> {
        val pages = when (val p = app.payload) {
            is ConsumerCreditPayload -> consumerPages(p, rateToRub, convertToRub, showConversionLoading)
            is MortgagePayload -> mortgagePages(p, rateToRub, convertToRub, showConversionLoading)
            is AutoLoanPayload -> autoLoanPages(p, rateToRub, convertToRub, showConversionLoading)
            is CreditCardPayload -> creditCardPages(p, rateToRub, convertToRub, showConversionLoading)
            is LeasingPayload -> leasingPages(p, rateToRub, convertToRub, showConversionLoading)
        }
        return if (approval != null) pages.withApprovalRow(approval) else pages
    }

    private fun consumerPages(
        p: ConsumerCreditPayload,
        rate: (String) -> Double,
        convertToRub: Boolean,
        showConversionLoading: Boolean,
    ) = listOfNotNull(
        applicantPage(p.applicant),
        page("Параметры кредита") {
            rowMoney("Ежемесячный доход", p.monthlyIncome, rate, convertToRub, showConversionLoading, floor = true)
            rowMoney("Желаемая сумма", p.amount, rate, convertToRub, showConversionLoading, floor = false)
            row("Срок", "${p.termMonths} мес.")
        },
        p.employer?.let { employerPage(it) },
    )

    private fun List<PreviewPage>.withApprovalRow(approval: ApprovalProbability): List<PreviewPage> {
        val value = approval as? ApprovalProbability.Value ?: return this

        val row = PreviewRow(
            label = "Вероятность подтверждения",
            value = value.level.title,
            highlight = when (value.level) {
                ApprovalProbability.Level.HIGH -> HighlightColor.GREEN
                ApprovalProbability.Level.MEDIUM -> HighlightColor.YELLOW
                ApprovalProbability.Level.LOW -> HighlightColor.RED
            },
        )

        val idx = indexOfFirst { it.title.startsWith("Параметры") }
        if (idx < 0) return this

        return toMutableList().apply {
            this[idx] = this[idx].copy(rows = this[idx].rows + row)
        }
    }

    private fun mortgagePages(
        p: MortgagePayload,
        rate: (String) -> Double,
        convertToRub: Boolean,
        showConversionLoading: Boolean,
    ) = listOfNotNull(
        applicantPage(p.applicant),
        page("Параметры ипотеки") {
            rowMoney("Ежемесячный доход", p.monthlyIncome, rate, convertToRub, showConversionLoading, floor = true)
            rowMoney("Желаемая сумма", p.amount, rate, convertToRub, showConversionLoading, floor = false)
            row("Срок", "${p.termMonths} мес.")
            p.propertyAddress?.let { row("Адрес объекта", it.raw) }
        },
        p.employer?.let { employerPage(it) },
    )

    private fun autoLoanPages(
        p: AutoLoanPayload,
        rate: (String) -> Double,
        convertToRub: Boolean,
        showConversionLoading: Boolean,
    ) = listOfNotNull(
        applicantPage(p.applicant),
        page("Параметры кредита") {
            rowMoney("Ежемесячный доход", p.monthlyIncome, rate, convertToRub, showConversionLoading, floor = true)
            rowMoney("Желаемая сумма", p.amount, rate, convertToRub, showConversionLoading, floor = false)
            row("Срок", "${p.termMonths} мес.")
            row("Марка автомобиля", p.vehicle.brand)
        },
        p.employer?.let { employerPage(it) },
    )

    private fun creditCardPages(
        p: CreditCardPayload,
        rate: (String) -> Double,
        convertToRub: Boolean,
        showConversionLoading: Boolean,
    ) = listOfNotNull(
        applicantPage(p.applicant),
        page("Параметры карты") {
            rowMoney("Ежемесячный доход", p.monthlyIncome, rate, convertToRub, showConversionLoading, floor = true)
        },
        p.employer?.let { employerPage(it) },
    )

    private fun leasingPages(
        p: LeasingPayload,
        rate: (String) -> Double,
        convertToRub: Boolean,
        showConversionLoading: Boolean,
    ) = listOfNotNull(
        applicantPage(p.applicant),
        page("Параметры лизинга") {
            rowMoney("Ежемесячный доход", p.monthlyIncome, rate, convertToRub, showConversionLoading, floor = true)
            row("Предмет лизинга", p.leasingSubject)
            rowMoney("Стоимость предмета", p.leasingItemPrice, rate, convertToRub, showConversionLoading, floor = false)
            row("Авансовый платёж", "${formatPercent(p.advancePaymentPercent)}%")
            row("Срок", "${p.termMonths} мес.")
        },
        p.employer?.let { employerPage(it) },
    )

    private fun applicantPage(a: Applicant): PreviewPage = page("Личные данные") {
        row("Фамилия", a.name.lastName)
        row("Имя", a.name.firstName)
        a.name.middleName?.let { row("Отчество", it) }
        row("Телефон", a.contacts.phone)
        a.contacts.email?.let { row("Email", it) }
        a.documents.inn?.let { row("ИНН", it) }
        a.documents.snils?.let { row("СНИЛС", it) }
    }

    private fun employerPage(e: EmployerInfo): PreviewPage = page("Работодатель") {
        row("Организация", e.name)
    }

    private fun page(title: String, block: MutableList<PreviewRow>.() -> Unit): PreviewPage {
        val rows = mutableListOf<PreviewRow>().apply(block)
        return PreviewPage(title = title, rows = rows)
    }

    private fun MutableList<PreviewRow>.row(label: String, value: String) {
        add(PreviewRow(label = label, value = value))
    }

    private fun MutableList<PreviewRow>.rowMoney(
        label: String,
        money: Money,
        rate: (String) -> Double,
        convertToRub: Boolean,
        showConversionLoading: Boolean,
        floor: Boolean,
    ) {
        val value = if (floor) money.toDisplayFloor(rate, convertToRub) else money.toDisplayCeil(rate, convertToRub)
        val isConverting = showConversionLoading && !convertToRub && money.currency.code != "RUB"
        add(
            PreviewRow(
                label = label,
                value = value,
                isMoney = true,
                isConverting = isConverting,
            )
        )
    }

    private fun Money.toDisplayCeil(rate: (String) -> Double, convertToRub: Boolean): String {
        return toDisplay(rate, convertToRub, RoundingMode.CEILING)
    }

    private fun Money.toDisplayFloor(rate: (String) -> Double, convertToRub: Boolean): String {
        return toDisplay(rate, convertToRub, RoundingMode.FLOOR)
    }

    private fun Money.toDisplay(
        rate: (String) -> Double,
        convertToRub: Boolean,
        rounding: RoundingMode,
    ): String {
        val original = toOriginal()
        if (currency.code == "RUB" || !convertToRub) return original
        return "$original (≈ ${toRub(rate, rounding)})"
    }

    private fun Money.toRub(rate: (String) -> Double, rounding: RoundingMode): String {
        val rub = if (currency.code == "RUB") amount else amount.multiply(BigDecimal.valueOf(rate(currency.code)))
        return formatRub(rub.setScale(0, rounding).toLong())
    }

    private fun Money.toOriginal(): String {
        val rounded = amount.setScale(currency.defaultFractionDigits, RoundingMode.HALF_UP).stripTrailingZeros()
        val value = rounded.toPlainString()
        return if (currency.code == "RUB") {
            "${formatGrouped(value)} ₽"
        } else {
            "${formatGrouped(value)} ${currency.code}"
        }
    }

    private fun formatGrouped(raw: String): String {
        val parts = raw.split(".")
        val intPart = parts.firstOrNull().orEmpty()
        val fracPart = parts.getOrNull(1)
        val groupedInt = intPart.reversed().chunked(3).joinToString(" ").reversed()
        return if (fracPart.isNullOrBlank()) groupedInt else "$groupedInt.$fracPart"
    }

    private fun formatRub(value: Long): String =
        "%,d ₽".format(value).replace(',', ' ')

    private fun formatPercent(value: BigDecimal): String =
        value.stripTrailingZeros().toPlainString()
}
