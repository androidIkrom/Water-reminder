package com.example.workmanager.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_intakes")
data class WaterIntake(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val beverageName: String,
    val amountMl: Int,
    val timestamp: Long
)
