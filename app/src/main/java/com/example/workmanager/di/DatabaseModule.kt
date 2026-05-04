package com.example.workmanager.di

import android.content.Context
import androidx.room.Room
import com.example.workmanager.data.local.WaterDatabase
import com.example.workmanager.data.local.dao.ReminderSettingDao
import com.example.workmanager.data.local.dao.UserSettingDao
import com.example.workmanager.data.local.dao.WaterIntakeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WaterDatabase {
        return Room.databaseBuilder(
            context,
            WaterDatabase::class.java,
            "water_tracker.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideWaterIntakeDao(db: WaterDatabase): WaterIntakeDao = db.waterIntakeDao

    @Provides
    fun provideUserSettingDao(db: WaterDatabase): UserSettingDao = db.userSettingDao

    @Provides
    fun provideReminderSettingDao(db: WaterDatabase): ReminderSettingDao = db.reminderSettingDao
}
