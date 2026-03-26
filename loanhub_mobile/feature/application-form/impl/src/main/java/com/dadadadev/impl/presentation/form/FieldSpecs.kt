package com.dadadadev.impl.presentation.form

import androidx.compose.ui.text.input.KeyboardType
import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.api.domain.validation.ValidationField

data class TextFieldSpec(
    override val key: FieldKey,
    override val label: String,
    override val required: Boolean = true,
    override val placeholder: String? = null,
    override val keyboardType: KeyboardType = KeyboardType.Text,
    val maxLength: Int? = null,
    override val validationFields: Set<ValidationField> = defaultValidationFields(key),
) : FieldSpec

data class NumberFieldSpec(
    override val key: FieldKey,
    override val label: String,
    override val required: Boolean = true,
    override val placeholder: String? = null,
    override val keyboardType: KeyboardType = KeyboardType.Number,
    val maxLength: Int? = null,
    override val validationFields: Set<ValidationField> = defaultValidationFields(key),
) : FieldSpec

data class MoneyFieldSpec(
    override val key: FieldKey,
    override val label: String,
    override val required: Boolean = true,
    val allowCurrencySelection: Boolean = false,
    override val placeholder: String? = null,
    override val keyboardType: KeyboardType = KeyboardType.Number,
    override val validationFields: Set<ValidationField> = defaultValidationFields(key),
) : FieldSpec

data class DateFieldSpec(
    override val key: FieldKey,
    override val label: String,
    override val required: Boolean = true,
    override val placeholder: String? = "ДД.ММ.ГГГГ",
    override val keyboardType: KeyboardType = KeyboardType.Number,
    override val validationFields: Set<ValidationField> = defaultValidationFields(key),
) : FieldSpec

data class MaskedFieldSpec(
    override val key: FieldKey,
    override val label: String,
    val mask: String,
    val maxRawLength: Int,
    override val required: Boolean = true,
    override val placeholder: String? = null,
    override val keyboardType: KeyboardType = KeyboardType.Number,
    override val validationFields: Set<ValidationField> = defaultValidationFields(key),
) : FieldSpec

data class SuggestFieldSpec(
    override val key: FieldKey,
    override val label: String,
    val suggestField: SuggestField,
    val minQuery: Int = 3,
    override val required: Boolean = true,
    override val placeholder: String? = null,
    override val keyboardType: KeyboardType = KeyboardType.Text,
    override val validationFields: Set<ValidationField> = defaultValidationFields(key),
) : FieldSpec

private fun defaultValidationFields(key: FieldKey): Set<ValidationField> = when (key) {
    FieldKey.FULL_NAME -> setOf(ValidationField.FIRST_NAME, ValidationField.LAST_NAME, ValidationField.MIDDLE_NAME)
    FieldKey.LAST_NAME -> setOf(ValidationField.LAST_NAME)
    FieldKey.FIRST_NAME -> setOf(ValidationField.FIRST_NAME)
    FieldKey.MIDDLE_NAME -> setOf(ValidationField.MIDDLE_NAME)
    FieldKey.BIRTH_DATE -> setOf(ValidationField.BIRTH_DATE)
    FieldKey.PASSPORT -> setOf(ValidationField.PASSPORT_SERIES, ValidationField.PASSPORT_NUMBER)
    FieldKey.PASSPORT_ISSUED_BY -> setOf(ValidationField.PASSPORT_ISSUED_BY)
    FieldKey.PASSPORT_ISSUE_DATE -> setOf(ValidationField.PASSPORT_ISSUE_DATE)
    FieldKey.PASSPORT_DIVISION_CODE -> setOf(ValidationField.PASSPORT_DIVISION_CODE)
    FieldKey.INN -> setOf(ValidationField.INN)
    FieldKey.SNILS -> setOf(ValidationField.SNILS)
    FieldKey.REGISTRATION_ADDRESS -> setOf(ValidationField.REGISTRATION_ADDRESS)
    FieldKey.RESIDENCE_ADDRESS -> setOf(ValidationField.RESIDENCE_ADDRESS)
    FieldKey.POSTAL_CODE -> setOf(ValidationField.POSTAL_CODE)
    FieldKey.EMAIL -> setOf(ValidationField.EMAIL)
    FieldKey.PHONE -> setOf(ValidationField.PHONE)
    FieldKey.EMPLOYER_NAME -> setOf(ValidationField.EMPLOYER_NAME)
    FieldKey.EMPLOYER_INN -> setOf(ValidationField.EMPLOYER_INN)
    FieldKey.MONTHLY_INCOME -> setOf(ValidationField.MONTHLY_INCOME)
    FieldKey.CONSUMER_AMOUNT -> setOf(ValidationField.CONSUMER_AMOUNT)
    FieldKey.CONSUMER_TERM -> setOf(ValidationField.CONSUMER_TERM)
    FieldKey.MORTGAGE_AMOUNT -> setOf(ValidationField.MORTGAGE_AMOUNT)
    FieldKey.MORTGAGE_TERM -> setOf(ValidationField.MORTGAGE_TERM)
    FieldKey.PROPERTY_ADDRESS -> setOf(ValidationField.PROPERTY_ADDRESS)
    FieldKey.AUTO_AMOUNT -> setOf(ValidationField.AUTO_AMOUNT)
    FieldKey.AUTO_TERM -> setOf(ValidationField.AUTO_TERM)
    FieldKey.VEHICLE_BRAND -> setOf(ValidationField.VEHICLE_MAKE)
    FieldKey.DESIRED_LIMIT -> setOf(ValidationField.DESIRED_LIMIT)
    FieldKey.LEASING_SUBJECT -> setOf(ValidationField.LEASING_SUBJECT)
    FieldKey.LEASING_ITEM_PRICE -> setOf(ValidationField.LEASING_ITEM_PRICE)
    FieldKey.LEASING_ADVANCE_PAYMENT_PERCENT -> setOf(ValidationField.LEASING_ADVANCE_PAYMENT_PERCENT)
    FieldKey.LEASING_TERM -> setOf(ValidationField.LEASING_TERM)
}
