package com.dadadadev.impl.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.dadadadev.impl.data.local.room.entity.PassportEntity

@Dao
interface PassportDao {
    @Query("SELECT * FROM user_passport ORDER BY id DESC")
    suspend fun getAll(): List<PassportEntity>

    @Insert
    suspend fun insert(entity: PassportEntity)

    @Query("DELETE FROM user_passport")
    suspend fun deleteAll()
}
