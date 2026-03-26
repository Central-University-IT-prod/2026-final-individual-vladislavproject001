package com.dadadadev.impl.domain.validation.validators

import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue
import com.dadadadev.common.result.AppResult

object SnilsValidator {
    fun validate(raw: String): AppResult<Unit, ValidationIssue> {
        val v = raw.trim().replace("-", "").replace(" ", "")
        val ok = v.all(Char::isDigit) && v.length == 11
        if (!ok) {
            return AppResult.Error(ValidationIssue(ValidationField.SNILS))
        }
        return AppResult.Success(Unit)
    }
}
