package com.dadadadev.impl.presentation.form.pages

import androidx.compose.ui.text.input.KeyboardType
import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormPage
import com.dadadadev.impl.presentation.form.MaskedFieldSpec
import com.dadadadev.impl.presentation.form.MoneyFieldSpec
import com.dadadadev.impl.presentation.form.NumberFieldSpec
import com.dadadadev.impl.presentation.form.SuggestFieldSpec
import com.dadadadev.impl.presentation.form.TextFieldSpec

internal fun consumerCreditPages(): List<FormPage> = listOf(
    FormPage(
        title = "Личные данные",
        fields = listOf(
            SuggestFieldSpec(key = FieldKey.FULL_NAME, label = "ФИО", suggestField = SuggestField.NAME),
            NumberFieldSpec(key = FieldKey.INN, label = "ИНН", maxLength = 12),
            MaskedFieldSpec(
                key = FieldKey.SNILS,
                label = "СНИЛС",
                mask = "###-###-### ##",
                maxRawLength = 11
            ),
        ),
    ),
    passportPage(),
    FormPage(
        title = "Контакты",
        fields = listOf(
            TextFieldSpec(key = FieldKey.EMAIL, label = "Email", keyboardType = KeyboardType.Email),
            MaskedFieldSpec(
                key = FieldKey.PHONE,
                label = "Номер мобильного телефона",
                mask = "+# (###) ###-##-##",
                maxRawLength = 11,
            ),
        ),
    ),
    FormPage(
        title = "Адрес",
        fields = listOf(
            SuggestFieldSpec(
                key = FieldKey.REGISTRATION_ADDRESS,
                label = "Адрес постоянной регистрации",
                suggestField = SuggestField.ADDRESS,
            ),
        ),
    ),
    FormPage(
        title = "Работа и доход",
        fields = listOf(
            SuggestFieldSpec(
                key = FieldKey.EMPLOYER_NAME,
                label = "Название организации",
                suggestField = SuggestField.ORGANIZATION,
            ),
            NumberFieldSpec(
                key = FieldKey.EMPLOYER_INN,
                label = "ИНН работодателя",
                maxLength = 12
            ),
            MoneyFieldSpec(
                key = FieldKey.MONTHLY_INCOME,
                label = "Ежемесячный доход",
                allowCurrencySelection = true,
            ),
        ),
    ),
    FormPage(
        title = "Параметры кредита",
        fields = listOf(
            MoneyFieldSpec(
                key = FieldKey.CONSUMER_AMOUNT,
                label = "Желаемая сумма кредита",
                allowCurrencySelection = true,
            ),
            NumberFieldSpec(key = FieldKey.CONSUMER_TERM, label = "Срок (мес.)", maxLength = 3),
        ),
    ),
)
