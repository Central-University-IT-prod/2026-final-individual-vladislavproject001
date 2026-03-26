// REDESIGN: added for MD3 Expressive update
package com.dadadadev.impl.data.local.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.dadadadev.impl.data.local.room.entity.ProfilePresetEntity

@Dao
interface ProfilePresetDao {
    @Query("SELECT * FROM user_profile_preset ORDER BY id DESC")
    suspend fun getAll(): List<ProfilePresetEntity>

    @Insert
    suspend fun insert(entity: ProfilePresetEntity)

    @Query("DELETE FROM user_profile_preset")
    suspend fun deleteAll()
}
