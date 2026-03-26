package com.dadadadev.impl.domain.validation

import com.dadadadev.api.domain.model.payload.ApplicationPayload
import com.dadadadev.api.domain.model.payload.AutoLoanPayload
import com.dadadadev.api.domain.model.payload.ConsumerCreditPayload
import com.dadadadev.api.domain.model.payload.CreditCardPayload
import com.dadadadev.api.domain.model.payload.LeasingPayload
import com.dadadadev.api.domain.model.payload.MortgagePayload
import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue
import com.dadadadev.common.result.AppResult
import com.dadadadev.domain.error.CustomDomainError
import com.dadadadev.impl.domain.validation.validators.EmailValidator
import com.dadadadev.impl.domain.validation.validators.InnValidator
import com.dadadadev.impl.domain.validation.validators.PassportValidator
import com.dadadadev.impl.domain.validation.validators.PhoneNumberValidator
import com.dadadadev.impl.domain.validation.validators.SnilsValidator
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Валидация payload перед сохранением черновика.
 * Использует валидаторы из impl.
 */
class PayloadValidator {

    fun validate(payload: ApplicationPayload): AppResult<Unit, CustomDomainError> {
        val issues = validateIssues(payload, scope = presentFields(payload))
        if (issues.isNotEmpty()) {
            val first = issues.first()
            return AppResult.Error(
                CustomDomainError(first.message ?: "Validation failed: ${first.field.name}")
            )
        }
        return AppResult.Success(Unit)
    }

    fun validateIssues(
        payload: ApplicationPayload,
        scope: Set<ValidationField>? = null,
    ): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        fun should(field: ValidationField): Boolean = scope == null || field in scope
        fun add(field: ValidationField, message: String? = null) {
            if (should(field)) issues.add(ValidationIssue(field, message))
        }
        fun addRequired(field: ValidationField, value: String?) {
            if (should(field) && value.isNullOrBlank()) add(field)
        }
        fun addIfError(result: AppResult<Unit, ValidationIssue>) {
            if (result is AppResult.Error) add(result.error.field, result.error.message)
        }

        val applicant = when (payload) {
            is ConsumerCreditPayload -> payload.applicant
            is MortgagePayload -> payload.applicant
            is AutoLoanPayload -> payload.applicant
            is CreditCardPayload -> payload.applicant
            is LeasingPayload -> payload.applicant
        }

        val name = applicant.name
        if (name.lastName.isBlank()) add(ValidationField.LAST_NAME) else if (name.lastName.length < 2) add(ValidationField.LAST_NAME)
        if (name.firstName.isBlank()) add(ValidationField.FIRST_NAME) else if (name.firstName.length < 2) add(ValidationField.FIRST_NAME)
        val middleName = name.middleName
        val requiresMiddleName = payload !is AutoLoanPayload
        if (requiresMiddleName) {
            if (middleName.isNullOrBlank()) {
                add(ValidationField.MIDDLE_NAME)
            } else if (middleName.length < 2) {
                add(ValidationField.MIDDLE_NAME)
            }
        } else {
            middleName
                ?.takeIf { it.isNotBlank() && it.length < 2 }
                ?.let { add(ValidationField.MIDDLE_NAME) }
        }
        if (payload is LeasingPayload) {
            val birthDate = applicant.birthDate
            if (birthDate == null || birthDate.isAfter(LocalDate.now())) {
                add(ValidationField.BIRTH_DATE)
            }
        }

        val passport = applicant.documents.passport
        addRequired(ValidationField.PASSPORT_ISSUED_BY, passport.issuedBy)
        if (passport.issueDate.isBlank()) {
            add(ValidationField.PASSPORT_ISSUE_DATE)
        } else if (!isValidDate(passport.issueDate)) {
            add(ValidationField.PASSPORT_ISSUE_DATE)
        }
        val divisionCode = extractDivisionCode(passport.issuedBy)
        if (divisionCode == null) add(ValidationField.PASSPORT_DIVISION_CODE)

        addIfError(PassportValidator.validateSeries(passport.series))
        addIfError(PassportValidator.validateNumber(passport.number))

        val contacts = applicant.contacts
        if (contacts.phone.isBlank()) {
            add(ValidationField.PHONE)
        } else {
            addIfError(PhoneNumberValidator.validate(contacts.phone))
        }

        val emailRequired = payload !is CreditCardPayload
        val email = contacts.email
        if (emailRequired && email.isNullOrBlank()) {
            add(ValidationField.EMAIL)
        } else {
            email?.takeIf { it.isNotBlank() }?.let {
                addIfError(EmailValidator.validate(it))
            }
        }

        val inn = applicant.documents.inn
        if (inn.isNullOrBlank()) {
            add(ValidationField.INN)
        } else {
            addIfError(InnValidator.validate(inn))
        }

        val snils = applicant.documents.snils
        if (snils.isNullOrBlank()) {
            add(ValidationField.SNILS)
        } else {
            addIfError(SnilsValidator.validate(snils))
        }

        val registration = applicant.registrationAddress?.raw
        addRequired(ValidationField.REGISTRATION_ADDRESS, registration)
        if (payload is LeasingPayload) {
            addRequired(ValidationField.RESIDENCE_ADDRESS, applicant.residenceAddress?.raw)
        }

        if (payload is CreditCardPayload) {
            val postalCode = registration?.trim()?.take(6)
            val validPostal = postalCode?.length == 6 && postalCode.all(Char::isDigit)
            if (!validPostal) add(ValidationField.POSTAL_CODE)
        }

        val employerName = when (payload) {
            is ConsumerCreditPayload -> payload.employer?.name
            is MortgagePayload -> payload.employer?.name
            is AutoLoanPayload -> payload.employer?.name
            is CreditCardPayload -> payload.employer?.name
            is LeasingPayload -> payload.employer?.name
        }
        addRequired(ValidationField.EMPLOYER_NAME, employerName)
        val employerInn = employerName?.let(::extractEmployerInn)
        if (employerName.isNullOrBlank()) {
            // skip INN if employer missing
        } else if (employerInn == null) {
            add(ValidationField.EMPLOYER_INN)
        } else {
            addIfError(InnValidator.validate(employerInn))
        }

        val income = when (payload) {
            is ConsumerCreditPayload -> payload.monthlyIncome
            is MortgagePayload -> payload.monthlyIncome
            is AutoLoanPayload -> payload.monthlyIncome
            is CreditCardPayload -> payload.monthlyIncome
            is LeasingPayload -> payload.monthlyIncome
        }
        if (income.amount <= BigDecimal.ZERO) add(ValidationField.MONTHLY_INCOME)

        when (payload) {
            is ConsumerCreditPayload -> {
                if (payload.amount.amount <= BigDecimal.ZERO) add(ValidationField.CONSUMER_AMOUNT)
                if (payload.termMonths <= 0) add(ValidationField.CONSUMER_TERM)
            }
            is MortgagePayload -> {
                if (payload.amount.amount <= BigDecimal.ZERO) add(ValidationField.MORTGAGE_AMOUNT)
                if (payload.termMonths <= 0) add(ValidationField.MORTGAGE_TERM)
                val property = payload.propertyAddress?.raw
                addRequired(ValidationField.PROPERTY_ADDRESS, property)
            }
            is AutoLoanPayload -> {
                if (payload.amount.amount <= BigDecimal.ZERO) add(ValidationField.AUTO_AMOUNT)
                if (payload.termMonths <= 0) add(ValidationField.AUTO_TERM)
                if (payload.vehicle.brand.isBlank()) add(ValidationField.VEHICLE_MAKE)
            }
            is CreditCardPayload -> Unit
            is LeasingPayload -> {
                if (payload.leasingSubject.isBlank()) add(ValidationField.LEASING_SUBJECT)
                if (payload.leasingItemPrice.amount <= BigDecimal.ZERO) add(ValidationField.LEASING_ITEM_PRICE)
                if (payload.advancePaymentPercent < BigDecimal.ZERO || payload.advancePaymentPercent > BigDecimal("100")) {
                    add(ValidationField.LEASING_ADVANCE_PAYMENT_PERCENT)
                }
                if (payload.termMonths <= 0) add(ValidationField.LEASING_TERM)
            }
        }

        return if (scope == null) issues else issues.filter { it.field in scope }
    }

    private fun presentFields(payload: ApplicationPayload): Set<ValidationField> {
        val fields = linkedSetOf<ValidationField>()
        val applicant = when (payload) {
            is ConsumerCreditPayload -> payload.applicant
            is MortgagePayload -> payload.applicant
            is AutoLoanPayload -> payload.applicant
            is CreditCardPayload -> payload.applicant
            is LeasingPayload -> payload.applicant
        }
        if (applicant.name.lastName.isNotBlank()) fields.add(ValidationField.LAST_NAME)
        if (applicant.name.firstName.isNotBlank()) fields.add(ValidationField.FIRST_NAME)
        if (!applicant.name.middleName.isNullOrBlank()) fields.add(ValidationField.MIDDLE_NAME)
        if (applicant.birthDate != null) fields.add(ValidationField.BIRTH_DATE)

        val passport = applicant.documents.passport
        if (passport.series.isNotBlank()) fields.add(ValidationField.PASSPORT_SERIES)
        if (passport.number.isNotBlank()) fields.add(ValidationField.PASSPORT_NUMBER)
        if (passport.issuedBy.isNotBlank()) fields.add(ValidationField.PASSPORT_ISSUED_BY)
        if (passport.issueDate.isNotBlank()) fields.add(ValidationField.PASSPORT_ISSUE_DATE)
        if (extractDivisionCode(passport.issuedBy) != null) fields.add(ValidationField.PASSPORT_DIVISION_CODE)

        if (applicant.contacts.phone.isNotBlank()) fields.add(ValidationField.PHONE)
        if (!applicant.contacts.email.isNullOrBlank()) fields.add(ValidationField.EMAIL)

        if (!applicant.documents.inn.isNullOrBlank()) fields.add(ValidationField.INN)
        if (!applicant.documents.snils.isNullOrBlank()) fields.add(ValidationField.SNILS)

        if (!applicant.registrationAddress?.raw.isNullOrBlank()) fields.add(ValidationField.REGISTRATION_ADDRESS)
        if (!applicant.residenceAddress?.raw.isNullOrBlank()) fields.add(ValidationField.RESIDENCE_ADDRESS)
        if (payload is CreditCardPayload) {
            val postalCode = applicant.registrationAddress?.raw?.trim()?.take(6)
            val validPostal = postalCode?.length == 6 && postalCode.all(Char::isDigit)
            if (validPostal) fields.add(ValidationField.POSTAL_CODE)
        }

        val employerName = when (payload) {
            is ConsumerCreditPayload -> payload.employer?.name
            is MortgagePayload -> payload.employer?.name
            is AutoLoanPayload -> payload.employer?.name
            is CreditCardPayload -> payload.employer?.name
            is LeasingPayload -> payload.employer?.name
        }
        if (!employerName.isNullOrBlank()) fields.add(ValidationField.EMPLOYER_NAME)
        val employerInn = employerName?.let(::extractEmployerInn)
        if (!employerInn.isNullOrBlank()) fields.add(ValidationField.EMPLOYER_INN)

        val income = when (payload) {
            is ConsumerCreditPayload -> payload.monthlyIncome
            is MortgagePayload -> payload.monthlyIncome
            is AutoLoanPayload -> payload.monthlyIncome
            is CreditCardPayload -> payload.monthlyIncome
            is LeasingPayload -> payload.monthlyIncome
        }
        if (income.amount > BigDecimal.ZERO) fields.add(ValidationField.MONTHLY_INCOME)

        when (payload) {
            is ConsumerCreditPayload -> {
                if (payload.amount.amount > BigDecimal.ZERO) fields.add(ValidationField.CONSUMER_AMOUNT)
                if (payload.termMonths > 0) fields.add(ValidationField.CONSUMER_TERM)
            }
            is MortgagePayload -> {
                if (payload.amount.amount > BigDecimal.ZERO) fields.add(ValidationField.MORTGAGE_AMOUNT)
                if (payload.termMonths > 0) fields.add(ValidationField.MORTGAGE_TERM)
                if (!payload.propertyAddress?.raw.isNullOrBlank()) fields.add(ValidationField.PROPERTY_ADDRESS)
            }
            is AutoLoanPayload -> {
                if (payload.amount.amount > BigDecimal.ZERO) fields.add(ValidationField.AUTO_AMOUNT)
                if (payload.termMonths > 0) fields.add(ValidationField.AUTO_TERM)
                if (payload.vehicle.brand.isNotBlank()) fields.add(ValidationField.VEHICLE_MAKE)
            }
            is CreditCardPayload -> Unit
            is LeasingPayload -> {
                if (payload.leasingSubject.isNotBlank()) fields.add(ValidationField.LEASING_SUBJECT)
                if (payload.leasingItemPrice.amount > BigDecimal.ZERO) fields.add(ValidationField.LEASING_ITEM_PRICE)
                if (payload.advancePaymentPercent >= BigDecimal.ZERO && payload.advancePaymentPercent <= BigDecimal("100")) {
                    fields.add(ValidationField.LEASING_ADVANCE_PAYMENT_PERCENT)
                }
                if (payload.termMonths > 0) fields.add(ValidationField.LEASING_TERM)
            }
        }
        return fields
    }

    private fun isValidDate(raw: String): Boolean {
        val trimmed = raw.trim()
        if (!Regex("^\\d{2}\\.\\d{2}\\.\\d{4}$").matches(trimmed)) return false
        return runCatching {
            LocalDate.parse(trimmed, DateTimeFormatter.ofPattern("dd.MM.yyyy"))
        }.isSuccess
    }

    private fun extractDivisionCode(issuedBy: String?): String? {
        if (issuedBy.isNullOrBlank()) return null
        val match = Regex("(\\d{3}-?\\d{3})").find(issuedBy) ?: return null
        val raw = match.groupValues[1].replace("-", "")
        return if (raw.length == 6) raw else null
    }

    private fun extractEmployerInn(name: String): String? {
        val match = Regex("ИНН\\s*(\\d{10}|\\d{12})", RegexOption.IGNORE_CASE).find(name) ?: return null
        return match.groupValues[1]
    }
}
