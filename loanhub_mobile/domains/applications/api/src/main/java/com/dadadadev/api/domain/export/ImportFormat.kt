package com.dadadadev.api.domain.export

import kotlinx.serialization.Serializable

/** Формат импорта заявок (контракт домена). */
@Serializable
enum class ImportFormat {
    JSON,
    CSV,
}
