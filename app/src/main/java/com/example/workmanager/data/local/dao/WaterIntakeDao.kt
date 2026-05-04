package com.example.workmanager.data.local.dao

import androidx.room.*
import com.example.workmanager.data.local.entities.WaterIntake
import kotlinx.coroutines.flow.Flow

@Dao
interface WaterIntakeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIntake(intake: WaterIntake)

    @Query("SELECT * FROM water_intakes ORDER BY timestamp DESC")
    fun getAllIntakes(): Flow<List<WaterIntake>>

    @Query("SELECT * FROM water_intakes WHERE timestamp >= :startOfDay AND timestamp <= :endOfDay ORDER BY timestamp DESC")
    fun getIntakesByDate(startOfDay: Long, endOfDay: Long): Flow<List<WaterIntake>>

    @Delete
    suspend fun deleteIntake(intake: WaterIntake)

    @Query("SELECT strftime('%Y-%m-%d', datetime(timestamp / 1000, 'unixepoch')) as day, SUM(amountMl) as totalAmount FROM water_intakes WHERE timestamp >= :since GROUP BY day ORDER BY day ASC")
    fun getWeeklyStats(since: Long): Flow<List<DayStat>>
}

data class DayStat(
    val day: String,
    val totalAmount: Int
)
