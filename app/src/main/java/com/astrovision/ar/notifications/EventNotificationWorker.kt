package com.astrovision.ar.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.astrovision.ar.events.AstronomicalEventsEngine

class EventNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val explicitTitle = inputData.getString(KEY_TITLE)
        val explicitBody = inputData.getString(KEY_BODY)
        if (!explicitTitle.isNullOrBlank() && !explicitBody.isNullOrBlank()) {
            val id = inputData.getInt(KEY_NOTIF_ID, 4040)
            AstroNotificationHelper.showNotification(applicationContext, id, explicitTitle, explicitBody)
            return Result.success()
        }

        // Periodic scan: notify if any subscribed event happens within the next 24h
        val now = System.currentTimeMillis()
        val windowEnd = now + 24L * 3_600_000L
        val subscribed = AstroNotificationHelper.getSubscribedEventIds(applicationContext)
        val upcoming = AstronomicalEventsEngine.generateUpcomingEvents(now, daysAhead = 2)
            .filter { it.timestampMillis in now..windowEnd && subscribed.contains(it.id) }

        upcoming.forEach { ev ->
            AstroNotificationHelper.showNotification(
                applicationContext,
                ev.id.hashCode(),
                "Evento hoy: ${ev.titleEs}",
                ev.descriptionEs
            )
        }
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
        const val KEY_NOTIF_ID = "notif_id"
    }
}
