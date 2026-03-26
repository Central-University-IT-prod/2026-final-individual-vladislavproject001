package com.dadadadev.impl.domain.validation.validators

import com.dadadadev.api.domain.validation.ValidationField
import com.dadadadev.api.domain.validation.ValidationIssue
import com.dadadadev.common.result.AppResult

object InnValidator {
    fun validate(raw: String): AppResult<Unit, ValidationIssue> {
        val v = raw.trim()
        val ok = v.all(Char::isDigit) && (v.length == 10 || v.length == 12)
        if (!ok) {
            return AppResult.Error(ValidationIssue(ValidationField.INN))
        }
        return AppResult.Success(Unit)
    }
}
