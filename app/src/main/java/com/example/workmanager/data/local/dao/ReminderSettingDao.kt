package com.example.workmanager.data.local.dao

import androidx.room.*
import com.example.workmanager.data.local.entities.ReminderSetting
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderSettingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(reminderSetting: ReminderSetting)

    @Query("SELECT * FROM reminder_settings WHERE id = 0")
    fun getReminderSetting(): Flow<ReminderSetting?>
}
