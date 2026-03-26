package com.dadadadev.impl.presentation.form.pages

import com.dadadadev.api.domain.model.suggestion.SuggestField
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormPage
import com.dadadadev.impl.presentation.form.MaskedFieldSpec
import com.dadadadev.impl.presentation.form.MoneyFieldSpec
import com.dadadadev.impl.presentation.form.NumberFieldSpec
import com.dadadadev.impl.presentation.form.SuggestFieldSpec

internal fun creditCardPages(): List<FormPage> = listOf(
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
            SuggestFieldSpec(
                key = FieldKey.POSTAL_CODE,
                label = "Почтовый индекс",
                suggestField = SuggestField.ADDRESS,
                minQuery = 3,
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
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
)
