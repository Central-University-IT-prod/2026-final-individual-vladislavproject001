package com.dadadadev.impl.data.local.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_passport")
data class PassportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val passport: String,
    val issuedBy: String,
    val issueDate: String,
    val divisionCode: String,
)
