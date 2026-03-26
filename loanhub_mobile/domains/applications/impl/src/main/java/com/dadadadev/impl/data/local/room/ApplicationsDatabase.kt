package com.dadadadev.impl.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.dadadadev.impl.data.local.room.dao.ApplicationDao
import com.dadadadev.impl.data.local.room.entity.ApplicationEntity

@Database(
    entities = [ApplicationEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ApplicationsDatabase : RoomDatabase() {
    abstract fun applicationDao(): ApplicationDao
}
