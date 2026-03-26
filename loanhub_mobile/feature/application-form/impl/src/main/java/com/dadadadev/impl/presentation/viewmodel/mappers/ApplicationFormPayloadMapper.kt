package com.dadadadev.impl.presentation.viewmodel.mappers

import com.dadadadev.domain.model.Currency
import com.dadadadev.api.domain.model.Money
import com.dadadadev.api.domain.model.common.Applicant
import com.dadadadev.api.domain.model.common.Contacts
import com.dadadadev.api.domain.model.common.Documents
import com.dadadadev.api.domain.model.common.EmployerInfo
import com.dadadadev.api.domain.model.common.Passport
import com.dadadadev.api.domain.model.common.PersonName
import com.dadadadev.api.domain.model.common.PostalAddress
import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.model.payload.AutoLoanPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.CreditCardPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.model.payload.MortgagePayload
import com.dadadadev.api.domain.model.payload.auto.VehicleInfo
import com.dadadadev.domain.model.ApplicationType
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.viewmodel.ApplicationFormState
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

internal data class ApplicationFormPrefill(
    val values: Map<FieldKey, String>,
    val moneyCurrencies: Map<FieldKey, Currency>,
)

internal object ApplicationFormPayloadMapper {

    fun payloadToFormData(payload: ApplicationPayload): ApplicationFormPrefill {
        val values = LinkedHashMap<FieldKey, String>()
        val moneyCurrencies = LinkedHashMap<FieldKey, Currency>()

        val applicant = when (payload) {
            is ConsumerCreditPayload -> payload.applicant
            is MortgagePayload -> payload.applicant
            is AutoLoanPayload -> payload.applicant
            is CreditCardPayload -> payload.applicant
            is LeasingPayload -> payload.applicant
        }

        val name = applicant.name
        if (payload is AutoLoanPayload || payload is LeasingPayload) {
            values[FieldKey.LAST_NAME] = name.lastName
            values[FieldKey.FIRST_NAME] = name.firstName
            name.middleName?.takeIf { it.isNotBlank() }?.let { values[FieldKey.MIDDLE_NAME] = it }
        } else {
            val fullName = listOfNotNull(
                name.lastName.takeIf { it.isNotBlank() },
                name.firstName.takeIf { it.isNotBlank() },
                name.middleName?.takeIf { it.isNotBlank() },
            ).joinToString(" ")
            if (fullName.isNotBlank()) values[FieldKey.FULL_NAME] = fullName
        }
        applicant.birthDate?.format(FORM_DATE_FORMATTER)?.let { values[FieldKey.BIRTH_DATE] = it }

        applicant.documents.inn?.takeIf { it.isNotBlank() }?.let { values[FieldKey.INN] = digits(it) }
        applicant.documents.snils?.takeIf { it.isNotBlank() }?.let { values[FieldKey.SNILS] = digits(it) }

        val passport = applicant.documents.passport
        val passportDigits = digits(passport.series + passport.number)
        if (passportDigits.isNotBlank()) values[FieldKey.PASSPORT] = passportDigits
        extractIssuedBy(passport.issuedBy).takeIf { it.isNotBlank() }?.let { values[FieldKey.PASSPORT_ISSUED_BY] = it }
        val passportIssueDate = digits(passport.issueDate)
        if (passportIssueDate.isNotBlank()) values[FieldKey.PASSPORT_ISSUE_DATE] = passportIssueDate
        extractDivisionCode(passport.issuedBy)?.let { values[FieldKey.PASSPORT_DIVISION_CODE] = it }

        val phone = digits(applicant.contacts.phone)
        if (phone.isNotBlank()) values[FieldKey.PHONE] = phone
        applicant.contacts.email?.takeIf { it.isNotBlank() }?.let { values[FieldKey.EMAIL] = it }

        val registrationParts = parseRegistration(applicant.registrationAddress?.raw)
        registrationParts.address.takeIf { it.isNotBlank() }?.let { values[FieldKey.REGISTRATION_ADDRESS] = it }
        registrationParts.postalCode?.let { values[FieldKey.POSTAL_CODE] = it }
        applicant.residenceAddress?.raw?.takeIf { it.isNotBlank() }?.let { values[FieldKey.RESIDENCE_ADDRESS] = it }

        val employerRaw = when (payload) {
            is ConsumerCreditPayload -> payload.employer?.name
            is MortgagePayload -> payload.employer?.name
            is AutoLoanPayload -> payload.employer?.name
            is CreditCardPayload -> payload.employer?.name
            is LeasingPayload -> payload.employer?.name
        }
        val employer = parseEmployer(employerRaw)
        employer.name.takeIf { it.isNotBlank() }?.let { values[FieldKey.EMPLOYER_NAME] = it }
        employer.inn?.takeIf { it.isNotBlank() }?.let { values[FieldKey.EMPLOYER_INN] = it }

        val income = when (payload) {
            is ConsumerCreditPayload -> payload.monthlyIncome
            is MortgagePayload -> payload.monthlyIncome
            is AutoLoanPayload -> payload.monthlyIncome
            is CreditCardPayload -> payload.monthlyIncome
            is LeasingPayload -> payload.monthlyIncome
        }
        moneyCurrencies[FieldKey.MONTHLY_INCOME] = income.currency
        if (income.amount > BigDecimal.ZERO) {
            values[FieldKey.MONTHLY_INCOME] = moneyToFieldValue(income)
        }

        when (payload) {
            is ConsumerCreditPayload -> {
                moneyCurrencies[FieldKey.CONSUMER_AMOUNT] = payload.amount.currency
                if (payload.amount.amount > BigDecimal.ZERO) {
                    values[FieldKey.CONSUMER_AMOUNT] = moneyToFieldValue(payload.amount)
                }
                if (payload.termMonths > 0) values[FieldKey.CONSUMER_TERM] = payload.termMonths.toString()
            }
            is MortgagePayload -> {
                moneyCurrencies[FieldKey.MORTGAGE_AMOUNT] = payload.amount.currency
                if (payload.amount.amount > BigDecimal.ZERO) {
                    values[FieldKey.MORTGAGE_AMOUNT] = moneyToFieldValue(payload.amount)
                }
                if (payload.termMonths > 0) values[FieldKey.MORTGAGE_TERM] = payload.termMonths.toString()
                payload.propertyAddress?.raw?.takeIf { it.isNotBlank() }?.let { values[FieldKey.PROPERTY_ADDRESS] = it }
            }
            is AutoLoanPayload -> {
                moneyCurrencies[FieldKey.AUTO_AMOUNT] = payload.amount.currency
                if (payload.amount.amount > BigDecimal.ZERO) {
                    values[FieldKey.AUTO_AMOUNT] = moneyToFieldValue(payload.amount)
                }
                if (payload.termMonths > 0) values[FieldKey.AUTO_TERM] = payload.termMonths.toString()
                payload.vehicle.brand.takeIf { it.isNotBlank() }?.let { values[FieldKey.VEHICLE_BRAND] = it }
            }
            is CreditCardPayload -> Unit
            is LeasingPayload -> {
                payload.leasingSubject.takeIf { it.isNotBlank() }?.let { values[FieldKey.LEASING_SUBJECT] = it }
                moneyCurrencies[FieldKey.LEASING_ITEM_PRICE] = payload.leasingItemPrice.currency
                if (payload.leasingItemPrice.amount > BigDecimal.ZERO) {
                    values[FieldKey.LEASING_ITEM_PRICE] = moneyToFieldValue(payload.leasingItemPrice)
                }
                if (payload.advancePaymentPercent > BigDecimal.ZERO) {
                    values[FieldKey.LEASING_ADVANCE_PAYMENT_PERCENT] =
                        payload.advancePaymentPercent.stripTrailingZeros().toPlainString()
                }
                if (payload.termMonths > 0) values[FieldKey.LEASING_TERM] = payload.termMonths.toString()
            }
        }

        return ApplicationFormPrefill(values = values, moneyCurrencies = moneyCurrencies)
    }

    fun buildPayload(applicationFormState: ApplicationFormState): ApplicationPayload {
        val values = applicationFormState.values
        val currencies = applicationFormState.moneyCurrencies
        val registrationRaw = values[FieldKey.REGISTRATION_ADDRESS].orEmpty()
        val postalCode = values[FieldKey.POSTAL_CODE].orEmpty()
        val registrationAddress = registrationRaw
            .takeIf { it.isNotBlank() }
            ?.let { raw ->
                val withIndex = if (postalCode.isNotBlank()) "$postalCode, $raw" else raw
                PostalAddress(raw = withIndex)
            }
        val residenceAddress = values[FieldKey.RESIDENCE_ADDRESS]
            ?.takeIf { it.isNotBlank() }
            ?.let { PostalAddress(raw = it) }

        val applicant = Applicant(
            name = buildPersonName(applicationFormState, values),
            birthDate = parseLocalDate(values[FieldKey.BIRTH_DATE].orEmpty()),
            contacts = Contacts(
                phone = normalizePhone(values[FieldKey.PHONE].orEmpty()),
                email = values[FieldKey.EMAIL].orEmpty().ifBlank { null },
            ),
            documents = Documents(
                passport = buildPassport(values),
                inn = values[FieldKey.INN].orEmpty().ifBlank { null },
                snils = values[FieldKey.SNILS].orEmpty().ifBlank { null },
            ),
            registrationAddress = registrationAddress,
            residenceAddress = residenceAddress,
        )

        val employerName = values[FieldKey.EMPLOYER_NAME].orEmpty()
        val employerInn = values[FieldKey.EMPLOYER_INN].orEmpty()
        val employerInfo = employerName.takeIf { it.isNotBlank() }?.let { name ->
            val fullName = if (employerInn.isNotBlank()) "$name (ИНН $employerInn)" else name
            EmployerInfo(name = fullName)
        }

        val income = parseMoney(
            values[FieldKey.MONTHLY_INCOME].orEmpty(),
            currencies[FieldKey.MONTHLY_INCOME] ?: Currency.RUB,
        )

        return when (applicationFormState.applicationType) {
            ApplicationType.CONSUMER_CREDIT -> ConsumerCreditPayload(
                applicant = applicant,
                monthlyIncome = income,
                amount = parseMoney(
                    values[FieldKey.CONSUMER_AMOUNT].orEmpty(),
                    currencies[FieldKey.CONSUMER_AMOUNT] ?: Currency.RUB,
                ),
                termMonths = values[FieldKey.CONSUMER_TERM].orEmpty().toIntOrNull() ?: 0,
                employer = employerInfo,
            )

            ApplicationType.CREDIT_CARD -> CreditCardPayload(
                applicant = applicant,
                monthlyIncome = income,
                desiredLimit = Money.of(10000L, Currency.RUB),
                employer = employerInfo,
            )

            ApplicationType.MORTGAGE -> {
                val amountCurrency = currencies[FieldKey.MORTGAGE_AMOUNT] ?: Currency.RUB
                val amount = parseMoney(values[FieldKey.MORTGAGE_AMOUNT].orEmpty(), amountCurrency)
                MortgagePayload(
                    applicant = applicant,
                    monthlyIncome = income,
                    amount = amount,
                    termMonths = values[FieldKey.MORTGAGE_TERM].orEmpty().toIntOrNull() ?: 0,
                    propertyPrice = amount,
                    downPayment = Money.of(0L, amountCurrency),
                    propertyAddress = values[FieldKey.PROPERTY_ADDRESS]
                        ?.takeIf { it.isNotBlank() }
                        ?.let { PostalAddress(raw = it) },
                    employer = employerInfo,
                )
            }

            ApplicationType.AUTO_LOAN -> {
                val amountCurrency = currencies[FieldKey.AUTO_AMOUNT] ?: Currency.RUB
                val amount = parseMoney(values[FieldKey.AUTO_AMOUNT].orEmpty(), amountCurrency)
                AutoLoanPayload(
                    applicant = applicant,
                    monthlyIncome = income,
                    amount = amount,
                    termMonths = values[FieldKey.AUTO_TERM].orEmpty().toIntOrNull() ?: 0,
                    vehiclePrice = amount,
                    downPayment = Money.of(0L, amountCurrency),
                    vehicle = VehicleInfo(
                        brand = values[FieldKey.VEHICLE_BRAND].orEmpty(),
                        model = "",
                    ),
                    employer = employerInfo,
                )
            }

            ApplicationType.LEASING -> {
                val itemPriceCurrency = currencies[FieldKey.LEASING_ITEM_PRICE] ?: Currency.RUB
                LeasingPayload(
                    applicant = applicant,
                    monthlyIncome = income,
                    leasingSubject = values[FieldKey.LEASING_SUBJECT].orEmpty(),
                    leasingItemPrice = parseMoney(
                        values[FieldKey.LEASING_ITEM_PRICE].orEmpty(),
                        itemPriceCurrency,
                    ),
                    advancePaymentPercent = parsePercent(values[FieldKey.LEASING_ADVANCE_PAYMENT_PERCENT].orEmpty()),
                    termMonths = values[FieldKey.LEASING_TERM].orEmpty().toIntOrNull() ?: 0,
                    employer = employerInfo,
                )
            }
        }
    }

    fun extractNonRubCurrencies(payload: ApplicationPayload): Set<Currency> {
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

    private fun buildPersonName(
        applicationFormState: ApplicationFormState,
        values: Map<FieldKey, String>,
    ): PersonName {
        return if (
            applicationFormState.applicationType == ApplicationType.AUTO_LOAN ||
            applicationFormState.applicationType == ApplicationType.LEASING
        ) {
            PersonName(
                lastName = values[FieldKey.LAST_NAME].orEmpty(),
                firstName = values[FieldKey.FIRST_NAME].orEmpty(),
                middleName = values[FieldKey.MIDDLE_NAME].orEmpty().ifBlank { null },
            )
        } else {
            val parts = values[FieldKey.FULL_NAME].orEmpty()
                .trim()
                .split(" ")
                .filter { it.isNotBlank() }
            val last = parts.getOrNull(0).orEmpty()
            val first = parts.getOrNull(1).orEmpty()
            val middle = parts.drop(2).joinToString(" ").ifBlank { null }
            PersonName(lastName = last, firstName = first, middleName = middle)
        }
    }

    private fun buildPassport(values: Map<FieldKey, String>): Passport {
        val passportDigits = digits(values[FieldKey.PASSPORT].orEmpty())
        val series = passportDigits.take(4)
        val number = passportDigits.drop(4).take(6)
        val issuedBy = values[FieldKey.PASSPORT_ISSUED_BY].orEmpty()
        val divisionCode = digits(values[FieldKey.PASSPORT_DIVISION_CODE].orEmpty())
        val issuedByFinal = if (divisionCode.isNotBlank()) {
            "$issuedBy, код подразделения $divisionCode"
        } else {
            issuedBy
        }
        val issueDate = formatDate(values[FieldKey.PASSPORT_ISSUE_DATE].orEmpty())
        return Passport(
            series = series,
            number = number,
            issuedBy = issuedByFinal,
            issueDate = issueDate,
        )
    }

    private fun extractIssuedBy(rawIssuedBy: String): String =
        rawIssuedBy.substringBefore(", код подразделения").trim()

    private fun extractDivisionCode(rawIssuedBy: String): String? {
        val marker = "код подразделения"
        val markerIndex = rawIssuedBy.indexOf(marker, ignoreCase = true)
        if (markerIndex < 0) return null
        val codeSource = rawIssuedBy.substring(markerIndex + marker.length)
        val code = digits(codeSource).take(6)
        return code.takeIf { it.length == 6 }
    }

    private fun parseRegistration(raw: String?): RegistrationParts {
        if (raw.isNullOrBlank()) return RegistrationParts(address = "", postalCode = null)
        val match = POSTAL_PREFIX_REGEX.matchEntire(raw.trim())
        return if (match != null) {
            RegistrationParts(
                address = match.groupValues[2].trim(),
                postalCode = match.groupValues[1],
            )
        } else {
            RegistrationParts(address = raw.trim(), postalCode = null)
        }
    }

    private fun parseEmployer(raw: String?): EmployerParts {
        if (raw.isNullOrBlank()) return EmployerParts(name = "", inn = null)
        val match = EMPLOYER_WITH_INN_REGEX.matchEntire(raw.trim())
        return if (match != null) {
            EmployerParts(
                name = match.groupValues[1].trim(),
                inn = match.groupValues[2],
            )
        } else {
            EmployerParts(name = raw.trim(), inn = null)
        }
    }

    private fun moneyToFieldValue(money: Money): String =
        money.amount.toPlainString().substringBefore('.').filter(Char::isDigit)

    private fun parseMoney(raw: String, currency: Currency): Money =
        Money(amount = parseBigDecimal(raw), currency = currency)

    private fun parsePercent(raw: String): BigDecimal =
        parseBigDecimal(raw)

    private fun parseBigDecimal(raw: String): BigDecimal {
        val cleaned = raw
            .replace(" ", "")
            .replace(",", ".")
            .filter { it.isDigit() || it == '.' }
        return cleaned.toBigDecimalOrNull() ?: BigDecimal.ZERO
    }

    private fun digits(raw: String): String = raw.filter(Char::isDigit)

    private fun formatDate(raw: String): String {
        val digits = digits(raw)
        return if (digits.length == 8) {
            "${digits.take(2)}.${digits.substring(2, 4)}.${digits.substring(4, 8)}"
        } else {
            raw
        }
    }

    private fun normalizePhone(raw: String): String {
        val d = digits(raw)
        return when {
            d.startsWith("8") && d.length == 11 -> "+7${d.drop(1)}"
            d.startsWith("7") && d.length == 11 -> "+$d"
            else -> d
        }
    }

    private fun parseLocalDate(raw: String): LocalDate? {
        val digits = digits(raw)
        if (digits.length != 8) return null
        val formatted = "${digits.take(2)}.${digits.substring(2, 4)}.${digits.substring(4, 8)}"
        return runCatching { LocalDate.parse(formatted, DOT_DATE_FORMATTER) }.getOrNull()
    }

    private data class RegistrationParts(
        val address: String,
        val postalCode: String?,
    )

    private data class EmployerParts(
        val name: String,
        val inn: String?,
    )

    private val POSTAL_PREFIX_REGEX = Regex("^(\\d{6})\\s*,\\s*(.+)$")
    private val EMPLOYER_WITH_INN_REGEX = Regex("^(.*)\\s*\\(ИНН\\s*(\\d{10,12})\\)\\s*$")
    private val DOT_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    private val FORM_DATE_FORMATTER = DateTimeFormatter.ofPattern("ddMMyyyy")
}
