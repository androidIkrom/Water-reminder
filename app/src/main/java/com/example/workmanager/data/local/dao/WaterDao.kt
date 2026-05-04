package com.example.workmanager.data.local.dao

import androidx.room.*
import com.example.workmanager.data.local.entities.UserSetting
import com.example.workmanager.data.local.entities.WaterIntake
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterDao {
    @Query("SELECT * FROM user_settings WHERE id = 0")
    fun getUserSettings(): Flow<UserSetting?>

    @Upsert
    suspend fun saveUserSettings(settings: UserSetting)

    @Insert
    suspend fun insertIntake(intake: WaterIntake)

    @Delete
    suspend fun deleteIntake(intake: WaterIntake)

    @Query("SELECT * FROM water_intakes ORDER BY timestamp DESC")
    fun getAllIntakes(): Flow<List<WaterIntake>>

    @Query("SELECT SUM(amountMl) FROM water_intakes WHERE timestamp >= :startOfDay")
    fun getTodayTotalIntake(startOfDay: Long): Flow<Int?>
}
