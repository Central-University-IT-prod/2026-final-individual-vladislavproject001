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

internal fun leasingPages(): List<FormPage> = listOf(
    FormPage(
        title = "Личные данные",
        fields = listOf(
            SuggestFieldSpec(
                key = FieldKey.LAST_NAME,
                label = "Фамилия",
                suggestField = SuggestField.NAME,
            ),
            SuggestFieldSpec(
                key = FieldKey.FIRST_NAME,
                label = "Имя",
                suggestField = SuggestField.NAME,
            ),
            SuggestFieldSpec(
                key = FieldKey.MIDDLE_NAME,
                label = "Отчество",
                suggestField = SuggestField.NAME,
            ),
            NumberFieldSpec(key = FieldKey.INN, label = "ИНН", maxLength = 12),
            MaskedFieldSpec(
                key = FieldKey.SNILS,
                label = "СНИЛС",
                mask = "###-###-### ##",
                maxRawLength = 11,
            ),
        ),
    ),
    passportPage(includeBirthDate = true),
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
            SuggestFieldSpec(
                key = FieldKey.RESIDENCE_ADDRESS,
                label = "Адрес фактического проживания",
                suggestField = SuggestField.ADDRESS,
                placeholder = "Если совпадает, укажите тот же адрес",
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
                maxLength = 12,
            ),
            MoneyFieldSpec(
                key = FieldKey.MONTHLY_INCOME,
                label = "Ежемесячный доход",
                allowCurrencySelection = true,
            ),
        ),
    ),
    FormPage(
        title = "Параметры лизинга",
        fields = listOf(
            SuggestFieldSpec(
                key = FieldKey.LEASING_SUBJECT,
                label = "Предмет лизинга",
                suggestField = SuggestField.MKTU,
            ),
            MoneyFieldSpec(
                key = FieldKey.LEASING_ITEM_PRICE,
                label = "Стоимость предмета лизинга",
                allowCurrencySelection = true,
            ),
            NumberFieldSpec(
                key = FieldKey.LEASING_ADVANCE_PAYMENT_PERCENT,
                label = "Желаемый размер авансового платежа (%)",
                maxLength = 3,
            ),
            NumberFieldSpec(
                key = FieldKey.LEASING_TERM,
                label = "Желаемый срок лизинга (мес.)",
                maxLength = 3,
            ),
        ),
    ),
)
