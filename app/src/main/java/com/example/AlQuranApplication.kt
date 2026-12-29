package com.example

import android.app.Application
import com.example.di.AppContainer

class AlQuranApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        com.example.utilities.notifications.PrayerNotificationChannels.ensureCreated(this)
        com.example.utilities.notifications.PrayerRefreshWorker.scheduleDaily(this)
    }
}
