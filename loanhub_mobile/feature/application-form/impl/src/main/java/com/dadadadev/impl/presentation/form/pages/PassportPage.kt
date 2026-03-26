package com.dadadadev.impl.presentation.form.pages

import com.dadadadev.impl.presentation.form.DateFieldSpec
import com.dadadadev.impl.presentation.form.FieldKey
import com.dadadadev.impl.presentation.form.FormPage
import com.dadadadev.impl.presentation.form.MaskedFieldSpec
import com.dadadadev.impl.presentation.form.TextFieldSpec

internal fun passportPage(
    includeBirthDate: Boolean = false,
): FormPage = FormPage(
    title = "Паспорт",
    fields = buildList {
        if (includeBirthDate) {
            add(DateFieldSpec(key = FieldKey.BIRTH_DATE, label = "Дата рождения"))
        }
        add(
            MaskedFieldSpec(
                key = FieldKey.PASSPORT,
                label = "Серия и номер паспорта",
                mask = "#### ######",
                maxRawLength = 10,
            )
        )
        add(TextFieldSpec(key = FieldKey.PASSPORT_ISSUED_BY, label = "Кем выдан"))
        add(DateFieldSpec(key = FieldKey.PASSPORT_ISSUE_DATE, label = "Дата выдачи"))
        add(
            MaskedFieldSpec(
                key = FieldKey.PASSPORT_DIVISION_CODE,
                label = "Код подразделения",
                mask = "###-###",
                maxRawLength = 6,
            )
        )
    },
)
