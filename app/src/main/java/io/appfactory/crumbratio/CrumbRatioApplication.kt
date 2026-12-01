package io.appfactory.crumbratio

import android.app.Application
import io.appfactory.crumbratio.platform.BakeTimerNotificationManager

class CrumbRatioApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        BakeTimerNotificationManager.ensureChannel(this)
    }
}
