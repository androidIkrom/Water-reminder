package com.example.workmanager.ui.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.BackoffPolicy
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkRequest
import com.example.workmanager.data.MyWorker
import com.example.workmanager.data.local.dao.DayStat
import com.example.workmanager.data.local.entities.ReminderSetting
import com.example.workmanager.data.local.entities.UserSetting
import com.example.workmanager.data.local.entities.WaterIntake
import com.example.workmanager.data.repository.WaterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class WaterViewModel @Inject constructor(
    private val repository: WaterRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    val allIntakes: StateFlow<List<WaterIntake>> = repository.getAllIntakes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayIntakes: StateFlow<List<WaterIntake>> = flow {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis
        
        emitAll(repository.getIntakesByDate(startOfDay, endOfDay))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weeklyStats: StateFlow<List<DayStat>> = flow {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        emitAll(repository.getWeeklyStats(calendar.timeInMillis))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSettings: StateFlow<UserSetting?> = repository.getUserSetting()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val reminderSettings: StateFlow<ReminderSetting?> = repository.getReminderSetting()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun addIntake(beverageName: String, amountStr: String) {
        viewModelScope.launch {
            val amountMl = amountStr.replace(" ml", "").replace("ml", "").toIntOrNull() ?: 0
            val intake = WaterIntake(
                beverageName = beverageName,
                amountMl = amountMl,
                timestamp = System.currentTimeMillis()
            )
            repository.insertIntake(intake)
        }
    }

    fun deleteIntake(intake: WaterIntake) {
        viewModelScope.launch {
            repository.deleteIntake(intake)
        }
    }

    fun saveUserSettings(age: Int, weight: Float, height: Float, bedTime: String, wakeTime: String) {
        viewModelScope.launch {
            repository.saveUserSetting(
                UserSetting(age = age, weight = weight, height = height, bedTime = bedTime, wakeTime = wakeTime)
            )
            Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
        }
    }

    fun saveReminderSettings(days: String, frequencyMinutes: Int, range: ClosedFloatingPointRange<Float>) {
        viewModelScope.launch {
            repository.saveReminderSetting(
                ReminderSetting(
                    selectedDays = days,
                    frequencyMinutes = frequencyMinutes,
                    startTimeRange = range.start,
                    endTimeRange = range.endInclusive
                )
            )
            setupWorkManager(frequencyMinutes)
            Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupWorkManager(minutes: Int) {
        val periodicWorkRequest = PeriodicWorkRequestBuilder<MyWorker>(
            minutes.toLong().coerceAtLeast(15L), TimeUnit.MINUTES
        ).setBackoffCriteria(BackoffPolicy.LINEAR,
            WorkRequest.MIN_BACKOFF_MILLIS,
            TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "WaterReminderWork",
            ExistingPeriodicWorkPolicy.REPLACE,
            periodicWorkRequest
        )

        if (minutes == 1) {
            val testWork = OneTimeWorkRequestBuilder<MyWorker>().build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "WaterReminderWork_Test_Immediate",
                ExistingWorkPolicy.REPLACE,
                testWork
            )
        }
    }
}
