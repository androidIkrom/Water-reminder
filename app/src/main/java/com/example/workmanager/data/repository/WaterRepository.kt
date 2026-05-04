package com.example.workmanager.data.repository

import com.example.workmanager.data.local.dao.ReminderSettingDao
import com.example.workmanager.data.local.dao.UserSettingDao
import com.example.workmanager.data.local.dao.WaterIntakeDao
import com.example.workmanager.data.local.entities.ReminderSetting
import com.example.workmanager.data.local.entities.UserSetting
import com.example.workmanager.data.local.entities.WaterIntake
import com.example.workmanager.data.local.dao.DayStat
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaterRepository @Inject constructor(
    private val waterIntakeDao: WaterIntakeDao,
    private val userSettingDao: UserSettingDao,
    private val reminderSettingDao: ReminderSettingDao
) {
    fun getAllIntakes(): Flow<List<WaterIntake>> = waterIntakeDao.getAllIntakes()
    
    fun getIntakesByDate(start: Long, end: Long): Flow<List<WaterIntake>> = 
        waterIntakeDao.getIntakesByDate(start, end)

    suspend fun insertIntake(intake: WaterIntake) = waterIntakeDao.insertIntake(intake)

    suspend fun deleteIntake(intake: WaterIntake) = waterIntakeDao.deleteIntake(intake)
    
    fun getWeeklyStats(since: Long): Flow<List<DayStat>> = waterIntakeDao.getWeeklyStats(since)

    fun getUserSetting(): Flow<UserSetting?> = userSettingDao.getUserSetting()
    
    suspend fun saveUserSetting(setting: UserSetting) = userSettingDao.insertOrUpdate(setting)

    fun getReminderSetting(): Flow<ReminderSetting?> = reminderSettingDao.getReminderSetting()
    
    suspend fun saveReminderSetting(setting: ReminderSetting) = reminderSettingDao.insertOrUpdate(setting)
}
