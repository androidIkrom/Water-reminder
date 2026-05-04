package com.example.workmanager.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminder_settings")
data class ReminderSetting(
    @PrimaryKey val id: Int = 0,
    val selectedDays: String,
    val frequencyMinutes: Int,
    val startTimeRange: Float,
    val endTimeRange: Float
)
