package com.example.workmanager.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.workmanager.data.local.dao.UserSettingDao
import com.example.workmanager.data.local.dao.WaterIntakeDao
import com.example.workmanager.data.local.dao.ReminderSettingDao
import com.example.workmanager.data.local.entities.ReminderSetting
import com.example.workmanager.data.local.entities.UserSetting
import com.example.workmanager.data.local.entities.WaterIntake

@Database(
    entities = [UserSetting::class, WaterIntake::class, ReminderSetting::class],
    version = 2,
    exportSchema = false
)
abstract class WaterDatabase : RoomDatabase() {
    abstract val userSettingDao: UserSettingDao
    abstract val waterIntakeDao: WaterIntakeDao
    abstract val reminderSettingDao: ReminderSettingDao
}
