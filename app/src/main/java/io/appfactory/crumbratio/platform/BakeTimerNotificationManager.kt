package io.appfactory.crumbratio.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.glance.appwidget.updateAll
import io.appfactory.crumbratio.CrumbRatioApplication
import io.appfactory.crumbratio.MainActivity
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.domain.model.ActiveBakeSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Local Fold & Bulk-Fermentation Notification Manager with inline
 * "Mark Fold Done" and "+15 min" actions.
 */
object BakeTimerNotificationManager {
    const val CHANNEL_ID = "crumbratio_fold_timer"
    const val NOTIF_ID = 4108
    const val ACTION_MARK_FOLD_DONE = "io.appfactory.crumbratio.ACTION_MARK_FOLD_DONE"
    const val ACTION_SNOOZE_15_MIN = "io.appfactory.crumbratio.ACTION_SNOOZE_15_MIN"

    fun ensureChannel(context: Context) {
        val localized = AppLocaleManager.wrapContext(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    localized.getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = localized.getString(R.string.notif_channel_description)
                }
            manager.createNotificationChannel(channel)
        }
    }

    fun postActiveStageNotification(context: Context, session: ActiveBakeSession): Boolean {
        val localized = AppLocaleManager.wrapContext(context)
        ensureChannel(localized)
        if (!hasNotificationPermission(context)) return false

        val stage = session.stages.getOrNull(session.currentStageIndex)
        val title = stage?.title ?: localized.getString(R.string.notif_bake_complete_title)
        val body =
            if (stage != null) {
                localized.getString(
                    R.string.notif_stage_body,
                    session.formulaName,
                    stage.subtitle,
                    stage.durationMinutes,
                )
            } else {
                localized.getString(R.string.notif_done_body, session.formulaName)
            }

        val openIntent =
            Intent(context, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_START_TAB, "bake")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        val openPending =
            PendingIntent.getActivity(
                context,
                100,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val donePending =
            PendingIntent.getBroadcast(
                context,
                101,
                Intent(context, BakeNotificationActionReceiver::class.java).setAction(ACTION_MARK_FOLD_DONE),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val snoozePending =
            PendingIntent.getBroadcast(
                context,
                102,
                Intent(context, BakeNotificationActionReceiver::class.java).setAction(ACTION_SNOOZE_15_MIN),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(openPending)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(false)
                .apply {
                    if (stage != null) {
                        addAction(0, localized.getString(R.string.notif_action_mark_fold_done), donePending)
                        addAction(0, localized.getString(R.string.notif_action_snooze_15_min), snoozePending)
                    }
                }.build()

        return try {
            val missingPerm =
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED
            if (missingPerm) {
                false
            } else {
                NotificationManagerCompat.from(context).notify(NOTIF_ID, notification)
                true
            }
        } catch (_: SecurityException) {
            false
        }
    }

    fun cancel(context: Context) {
        runCatching { NotificationManagerCompat.from(context).cancel(NOTIF_ID) }
    }

    fun hasNotificationPermission(context: Context): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
}

class BakeNotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? CrumbRatioApplication
                val repo = app?.container?.repository ?: return@launch
                val updated =
                    when (action) {
                        BakeTimerNotificationManager.ACTION_MARK_FOLD_DONE -> repo.markCurrentStageDone()
                        BakeTimerNotificationManager.ACTION_SNOOZE_15_MIN -> repo.snoozeActiveStageMinutes(15)
                        else -> null
                    }
                if (updated != null) {
                    BakeTimerNotificationManager.postActiveStageNotification(context, updated)
                } else {
                    BakeTimerNotificationManager.cancel(context)
                }
                runCatching { ActiveBakeGlanceWidget().updateAll(context) }
            } catch (_: Exception) {
                // Prevent background receiver crashes on transient DB/notification errors
            } finally {
                pendingResult.finish()
            }
        }
    }
}
