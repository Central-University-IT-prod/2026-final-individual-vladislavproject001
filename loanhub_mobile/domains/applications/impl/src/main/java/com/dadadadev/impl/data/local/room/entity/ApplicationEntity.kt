package com.dadadadev.impl.data.local.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Заявка в БД. Вся доменная модель хранится в [applicationJson] (сериализованный [com.dadadadev.api.domain.model.Application]).
 */
@Entity(tableName = "applications")
data class ApplicationEntity(
    @PrimaryKey
    val id: String,
    val applicationJson: String,
)
