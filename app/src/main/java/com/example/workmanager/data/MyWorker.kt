package com.example.workmanager.data

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.workmanager.R
import com.example.workmanager.data.local.entities.ReminderSetting
import com.example.workmanager.data.repository.WaterRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.firstOrNull
import java.util.*
import java.util.concurrent.TimeUnit

@HiltWorker
class MyWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParameters: WorkerParameters,
    private val repository: WaterRepository
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        try {
        val settings = repository.getReminderSetting().firstOrNull() ?: return Result.success()

        if (settings.frequencyMinutes == 1 || shouldNotify(settings)) {
            sendNotification()
        }

        if (settings.frequencyMinutes == 1) {
            val nextWork = OneTimeWorkRequestBuilder<MyWorker>()
                .setInitialDelay(20, TimeUnit.SECONDS)
                .build()
            
            WorkManager.getInstance(applicationContext).enqueueUniqueWork(
                "WaterReminderWork_Test",
                ExistingWorkPolicy.REPLACE,
                nextWork
            )
        }
        return Result.success()
        }
        catch (e : Exception){
            Log.d("TAG","${e.message} ${Log.getStackTraceString(e)}")
            return Result.retry()
        }
    }

    private fun shouldNotify(settings: ReminderSetting): Boolean {
        Log.d("TAG", "Checking notification")
        val calendar = Calendar.getInstance()
        
        val dayNames = listOf("Su", "Mo", "Tu", "We", "Th", "Fr", "Sa")
        val currentDay = dayNames[calendar.get(Calendar.DAY_OF_WEEK) - 1]
        val enabledDays = settings.selectedDays.split(",")
        if (!enabledDays.contains(currentDay)) return false

        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)
        val totalMinutesInDay = 24 * 60
        val currentTotalMinutes = currentHour * 60 + currentMinute
        val currentProgress = currentTotalMinutes.toFloat() / totalMinutesInDay

        return currentProgress in settings.startTimeRange..settings.endTimeRange
    }

    private fun sendNotification() {
        Log.d("TAG", "Notification sent")
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "water_reminder_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Water Reminder", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val calendar = Calendar.getInstance()
        val currentTime = String.format(Locale.getDefault(), "%02d:%02d:%02d", 
            calendar.get(Calendar.HOUR_OF_DAY), 
            calendar.get(Calendar.MINUTE),
            calendar.get(Calendar.SECOND)
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle("Suv ichish")
            .setContentText("Vaqt: $currentTime")
            .setSmallIcon(R.drawable.ic_home)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
