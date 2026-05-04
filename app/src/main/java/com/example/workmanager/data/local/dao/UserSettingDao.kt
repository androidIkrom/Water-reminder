package com.example.workmanager.data.local.dao

import androidx.room.*
import com.example.workmanager.data.local.entities.UserSetting
import kotlinx.coroutines.flow.Flow

@Dao
interface UserSettingDao {
    @Upsert
    suspend fun insertOrUpdate(userSetting: UserSetting)

    @Query("SELECT * FROM user_settings WHERE id = 0")
    fun getUserSetting(): Flow<UserSetting?>
}
