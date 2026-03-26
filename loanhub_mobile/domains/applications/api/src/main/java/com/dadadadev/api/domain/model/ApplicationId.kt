package com.dadadadev.api.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

/** Идентификатор заявки (типобезопасный wrapper). */
@Serializable
@JvmInline
value class ApplicationId(val raw: String) {
    init {
        require(raw.isNotBlank()) { "ApplicationId must not be blank" }
    }

    override fun toString(): String = raw

    companion object {
        /** Генерация нового id на стороне repository/impl. */
        fun new(): ApplicationId = ApplicationId(UUID.randomUUID().toString())
    }
}
