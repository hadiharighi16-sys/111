package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.worker.MusicScanWorker
import java.util.concurrent.TimeUnit

class VibeatApplication : Application(), Configuration.Provider {

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        scheduleBackgroundMusicRescan()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID_PLAYBACK,
                "Playback Controls",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Media playback controls and album art display"
                setShowBadge(false)
            }

            val serviceChannel = NotificationChannel(
                CHANNEL_ID_SERVICE,
                "Background Audio Service",
                NotificationManager.IMPORTANCE_MIN
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
            manager?.createNotificationChannel(serviceChannel)
        }
    }

    private fun scheduleBackgroundMusicRescan() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val scanRequest = PeriodicWorkRequestBuilder<MusicScanWorker>(6, TimeUnit.HOURS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "VibeatPeriodicMusicScan",
            ExistingPeriodicWorkPolicy.KEEP,
            scanRequest
        )
    }

    companion object {
        const val CHANNEL_ID_PLAYBACK = "vibeat_playback_channel"
        const val CHANNEL_ID_SERVICE = "vibeat_service_channel"
    }
}
