package com.dadadadev.impl.data.local

import com.dadadadev.api.domain.model.Application
import com.dadadadev.impl.data.local.room.entity.ApplicationEntity
import kotlinx.serialization.json.Json

internal object ApplicationEntityMapper {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun toEntity(application: Application): ApplicationEntity =
        ApplicationEntity(
            id = application.id.raw,
            applicationJson = json.encodeToString(application),
        )

    fun toApplication(entity: ApplicationEntity): Application =
        json.decodeFromString(entity.applicationJson)
}
