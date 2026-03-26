package com.dadadadev.impl.domain.validation.validators

import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue
import com.dadadadev.common.result.AppResult

object PhoneNumberValidator {
    private val regex = Regex("^\\+?[0-9]{10,15}$")

    fun validate(raw: String): AppResult<Unit, ValidationIssue> {
        val v = raw.trim().replace(" ", "").replace("-", "")
        if (!regex.matches(v)) {
            return AppResult.Error(ValidationIssue(ValidationField.PHONE))
        }
        return AppResult.Success(Unit)
    }
}
