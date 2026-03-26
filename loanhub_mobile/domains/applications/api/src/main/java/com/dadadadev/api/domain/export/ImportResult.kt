package com.dadadadev.api.domain.export

import com.dadadadev.api.domain.model.ApplicationId

/** Результат импорта заявок (контракт домена). */
data class ImportResult(
    val importedIds: List<ApplicationId>,
    val warnings: List<ImportWarning> = emptyList(),
)

/** Невалидные строки/поля и прочие мягкие проблемы импорта. */
data class ImportWarning(
    val message: String,
    val rowNumber: Int? = null,
)
