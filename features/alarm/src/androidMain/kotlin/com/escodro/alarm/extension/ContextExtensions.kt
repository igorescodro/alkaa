@file:JvmName("extension-context")

package com.escodro.alarm.extension

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.AlarmManagerCompat
import com.escodro.domain.provider.DateTimeProvider
import logcat.LogPriority
import logcat.logcat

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
 * @param dateTimeProvider provider to get the current date and time
 * @param type type to define how the alarm will behave
 */
@Suppress("ReturnCount")
fun Context.setExactAlarm(
    triggerAtMillis: Long,
    operation: PendingIntent?,
    dateTimeProvider: DateTimeProvider,
    type: Int = AlarmManager.RTC_WAKEUP,
) {
    val currentTime = dateTimeProvider.getCurrentInstant().toEpochMilliseconds()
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
