package com.example.utilities.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.AlQuranApplication
import com.example.MainActivity
import com.example.R
import com.example.utilities.data.PrayerNotificationPrefsEntity
import com.example.utilities.domain.DailyPrayerTimes
import com.example.utilities.domain.PrayerTimeEngine
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object PrayerNotificationChannels {
    const val CHANNEL_SILENT = "prayer_reminders_silent"
    const val CHANNEL_SOUND = "prayer_reminders_sound"

    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val silent = NotificationChannel(
            CHANNEL_SILENT,
            "Prayer Reminders (Silent)",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Silent daily Salah & Sehri reminders"
            setSound(null, null)
        }
        val sound = NotificationChannel(
            CHANNEL_SOUND,
            "Prayer Reminders (Sound)",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Daily Salah & Adhan-style notification alert"
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), null)
        }
        nm.createNotificationChannel(silent)
        nm.createNotificationChannel(sound)
    }
}

class PrayerNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        PrayerNotificationChannels.ensureCreated(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Prayer Time Reminder"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "It is time for Salah."
        val useSound = intent.getBooleanExtra(EXTRA_SOUND, true)
        val notifId = intent.getIntExtra(EXTRA_ID, 2001)

        val openIntent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context, notifId, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            if (useSound) PrayerNotificationChannels.CHANNEL_SOUND else PrayerNotificationChannels.CHANNEL_SILENT
        )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_SOUND = "extra_sound"
        const val EXTRA_ID = "extra_id"
    }
}

/**
 * Play-policy-compliant scheduler using setAndAllowWhileIdle (no SCHEDULE_EXACT_ALARM required).
 * Gracefully cancels alarms when notifications are disabled.
 */
object PrayerAlarmScheduler {

    fun scheduleForToday(
        context: Context,
        times: DailyPrayerTimes,
        timeZoneId: String,
        prefs: PrayerNotificationPrefsEntity
    ) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val items = listOf(
            Triple(201, "ফজর · Fajr" to times.fajr, prefs.notifyFajr),
            Triple(202, "যোহর · Dhuhr" to times.dhuhr, prefs.notifyDhuhr),
            Triple(203, "আসর · Asr" to times.asr, prefs.notifyAsr),
            Triple(204, "মাগরিব · Maghrib" to times.maghrib, prefs.notifyMaghrib),
            Triple(205, "এশা · Isha" to times.isha, prefs.notifyIsha)
        )
        val now = System.currentTimeMillis()
        val useSound = prefs.adhanSoundMode == "SYSTEM_DEFAULT"
        val tz = TimeZone.getTimeZone(timeZoneId)

        items.forEach { (id, labelTime, shouldNotify) ->
            val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
                putExtra(PrayerNotificationReceiver.EXTRA_ID, id)
                putExtra(PrayerNotificationReceiver.EXTRA_TITLE, "${labelTime.first} (${labelTime.second})")
                putExtra(PrayerNotificationReceiver.EXTRA_BODY, "Calculated reminder — verify with your local mosque timetable.")
                putExtra(PrayerNotificationReceiver.EXTRA_SOUND, useSound)
            }
            val pi = PendingIntent.getBroadcast(
                context, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (!prefs.enabled || !shouldNotify) {
                am.cancel(pi)
                return@forEach
            }
            val mins = PrayerTimeEngine.parseMinutes(labelTime.second)
            val triggerCal = Calendar.getInstance(tz).apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, mins / 60)
                set(Calendar.MINUTE, mins % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
            }
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerCal.timeInMillis, pi)
        }
    }
}

/**
 * Periodic WorkManager job refreshing cached monthly timetables once per 24h when connected.
 * Never performs continuous background GPS tracking.
 */
class PrayerRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? AlQuranApplication ?: return Result.success()
        return runCatching {
            app.container.utilitiesRepository.refreshCurrentMonthFromBackground()
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { Result.retry() }
        )
    }

    companion object {
        private const val WORK_NAME = "al_quran_prayer_refresh_daily"

        fun scheduleDaily(context: Context) {
            runCatching {
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
                val req = PeriodicWorkRequestBuilder<PrayerRefreshWorker>(24, TimeUnit.HOURS)
                    .setConstraints(constraints)
                    .build()
                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    req
                )
            }
        }
    }
}
