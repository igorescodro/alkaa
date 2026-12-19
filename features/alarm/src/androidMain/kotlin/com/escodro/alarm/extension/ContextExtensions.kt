@file:JvmName("extension-context")

package com.escodro.alarm.extension

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.AlarmManagerCompat
import logcat.LogPriority
import logcat.logcat
import kotlin.time.Clock

/**
 * Sets a alarm using [AlarmManagerCompat] to be triggered based on the given parameter.
 *
 * **This function can only be called if the permission `SCHEDULE_EXACT_ALARM` is granted to
 * the application.**
 *
 * @see [android.Manifest.permission.SCHEDULE_EXACT_ALARM]
 *
 * @param triggerAtMillis time in milliseconds that the alarm should go off, using the
 * appropriate clock (depending on the alarm type).
 * @param operation action to perform when the alarm goes off
 * @param clock clock to get the current instant
 * @param type type to define how the alarm will behave
 */
@Suppress("ReturnCount")
fun Context.setExactAlarm(
    triggerAtMillis: Long,
    operation: PendingIntent?,
    clock: Clock,
    type: Int = AlarmManager.RTC_WAKEUP,
) {
    val currentTime = clock.now().toEpochMilliseconds()
    if (triggerAtMillis <= currentTime) {
        logcat(LogPriority.WARN) { "It is not possible to set alarm in the past" }
        return
    }

    if (operation == null) {
        logcat(LogPriority.ERROR) { "PendingIntent is null" }
        return
    }

    val manager = getAlarmManager()
    if (manager == null) {
        logcat(LogPriority.ERROR) { "AlarmManager is null" }
        return
    }
    AlarmManagerCompat.setExactAndAllowWhileIdle(manager, type, triggerAtMillis, operation)
}

/**
 * Cancels a alarm set on [AlarmManager], based on the given [PendingIntent].
 *
 * @param operation action to be canceled
 */
fun Context.cancelAlarm(operation: PendingIntent?) {
    if (operation == null) {
        logcat(LogPriority.ERROR) { "PendingIntent is null" }
        return
    }

    val manager = getAlarmManager() ?: return
    manager.cancel(operation)
}
