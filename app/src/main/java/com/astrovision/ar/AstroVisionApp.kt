package com.astrovision.ar

import android.app.Application
import com.astrovision.ar.notifications.AstroNotificationHelper

class AstroVisionApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AstroNotificationHelper.ensureChannel(this)
        AstroNotificationHelper.schedulePeriodicCheck(this)
    }
}
