package com.dadadadev.api.domain.model.common

import kotlinx.serialization.Serializable

/** Почтовый адрес (как строка + опциональный внешний идентификатор подсказки). */
@Serializable
data class PostalAddress(
    val raw: String,
    val suggestionId: String? = null,
)
