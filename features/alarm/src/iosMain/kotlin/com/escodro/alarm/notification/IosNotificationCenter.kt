package com.escodro.alarm.notification

import platform.Foundation.NSError
import platform.UserNotifications.UNNotificationCategory
import platform.UserNotifications.UNNotificationRequest

/**
 * Abstraction over Apple's [platform.UserNotifications.UNUserNotificationCenter] to allow
 * dependency injection and deterministic testing on iOS Simulator without requiring an app bundle.
 */
interface IosNotificationCenter {

    /**
     * Registers the notification categories supported by the app.
     *
     * @param categories the set of notification categories to register
     */
    fun setNotificationCategories(categories: Set<UNNotificationCategory>)

    /**
     * Schedules a local notification request.
     *
     * @param request the notification request to schedule
     * @param onCompletion callback invoked with an [NSError] if scheduling failed, or `null`
     */
    fun addNotificationRequest(
        request: UNNotificationRequest,
        onCompletion: (NSError?) -> Unit,
    )

    /**
     * Removes pending notification requests with the specified identifiers.
     *
     * @param identifiers the request identifiers to remove
     */
    fun removePendingNotifications(identifiers: List<String>)

    /**
     * Removes delivered notifications with the specified identifiers.
     *
     * @param identifiers the notification identifiers to remove
     */
    fun removeDeliveredNotifications(identifiers: List<String>)
}
