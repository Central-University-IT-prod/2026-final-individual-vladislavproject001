package com.dadadadev.api.domain.model

import kotlinx.serialization.Serializable

/** Статус жизненного цикла заявки. */
@Serializable
enum class ApplicationStatus(val title: String) {
    /** Черновик, редактируемый пользователем. */
    DRAFT("Черновик"),

    /** Отправлено (submit прошёл успешно). */
    SUBMITTED("Отправлено"),

    /** Загружено импортом (JSON/CSV) и ещё не обязательно отправлено. */
    IMPORTED("Загружена"),

    /** Загружено импортом (JSON/CSV) и ещё не обязательно отправлено. */
    APPROVED("Одобрена"),
}
