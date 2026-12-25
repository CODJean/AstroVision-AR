package com.astrovision.ar.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.astrovision.ar.MainActivity
import com.astrovision.ar.events.AstronomicalEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object AstroNotificationHelper {
    const val CHANNEL_ID = "astro_events_channel"
    private const val PREFS_NAME = "astro_reminders"
    private const val KEY_SUBSCRIBED = "subscribed_ids"
    private const val PERIODIC_WORK_NAME = "astro_daily_event_check"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Eventos Astronómicos",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos de lluvias de estrellas, fases lunares, eclipses y conjunciones."
        }
        manager.createNotificationChannel(channel)
    }

    fun getSubscribedEventIds(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_SUBSCRIBED, emptySet())?.toSet() ?: emptySet()
    }

    fun setEventReminderEnabled(context: Context, event: AstronomicalEvent, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getSubscribedEventIds(context).toMutableSet()
        val workName = "event_reminder_${event.id}"

        if (enabled) {
            current.add(event.id)
            val delayMs = (event.timestampMillis - 2 * 3_600_000L - System.currentTimeMillis())
                .coerceAtLeast(10_000L)
            val data = Data.Builder()
                .putString(EventNotificationWorker.KEY_TITLE, "Próximo: ${event.titleEs}")
                .putString(EventNotificationWorker.KEY_BODY, event.descriptionEs)
                .putInt(EventNotificationWorker.KEY_NOTIF_ID, event.id.hashCode())
                .build()
            val req = OneTimeWorkRequestBuilder<EventNotificationWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .build()
            WorkManager.getInstance(context)
                .enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, req)
        } else {
            current.remove(event.id)
            WorkManager.getInstance(context).cancelUniqueWork(workName)
        }
        prefs.edit().putStringSet(KEY_SUBSCRIBED, current).apply()
    }

    fun schedulePeriodicCheck(context: Context) {
        val req = PeriodicWorkRequestBuilder<EventNotificationWorker>(12, TimeUnit.HOURS).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            req
        )
    }

    fun showNotification(context: Context, notifId: Int, title: String, body: String): Boolean {
        ensureChannel(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.btn_star_big_on)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
            true
        }.getOrDefault(false)
    }

    fun sendTestNotification(context: Context, nextEvent: AstronomicalEvent?): Boolean {
        val dateFmt = SimpleDateFormat("d MMM, HH:mm", Locale("es", "ES"))
        val title = if (nextEvent != null) "Alerta AstroVision: ${nextEvent.titleEs}" else "AstroVision AR activo"
        val body = if (nextEvent != null) {
            "Fecha: ${dateFmt.format(Date(nextEvent.timestampMillis))} — ${nextEvent.descriptionEs}"
        } else {
            "Las notificaciones de eventos astronómicos están funcionando correctamente."
        }
        return showNotification(context, 9001, title, body)
    }
}
