// REDESIGN: added for MD3 Expressive update
package com.dadadadev.impl.data.local.room.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile_preset")
data class ProfilePresetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val lastName: String,
    val firstName: String,
    val middleName: String?,
    val inn: String?,
    val passport: String?,
    val passportIssuedBy: String?,
    val passportIssueDate: String?,
    val passportDivisionCode: String?,
    val snils: String,
    val registrationAddress: String,
    val employerName: String,
    val employerInn: String?,
    val monthlyIncomeAmount: String,
    val monthlyIncomeCurrency: String,
)
