package com.example.workmanager.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_settings")
data class UserSetting(
    @PrimaryKey val id: Int = 0,
    val bedTime: String,
    val wakeTime: String,
    val weight: Float,
    val height: Float,
    val age: Int
)
