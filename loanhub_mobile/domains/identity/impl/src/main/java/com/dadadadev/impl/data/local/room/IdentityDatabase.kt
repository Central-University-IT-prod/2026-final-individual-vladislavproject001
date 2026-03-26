package com.dadadadev.impl.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dadadadev.impl.data.local.room.dao.PassportDao
import com.dadadadev.impl.data.local.room.dao.ProfilePresetDao
import com.dadadadev.impl.data.local.room.entity.PassportEntity
import com.dadadadev.impl.data.local.room.entity.ProfilePresetEntity

@Database(
    entities = [PassportEntity::class, ProfilePresetEntity::class],
    version = 5,
    exportSchema = false,
)
abstract class IdentityDatabase : RoomDatabase() {
    abstract fun passportDao(): PassportDao
    abstract fun profilePresetDao(): ProfilePresetDao
}
