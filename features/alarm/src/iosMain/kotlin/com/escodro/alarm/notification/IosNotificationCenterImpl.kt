package com.escodro.alarm.notification

import platform.Foundation.NSError
import platform.UserNotifications.UNNotificationCategory
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

internal class IosNotificationCenterImpl : IosNotificationCenter {

    private val notificationCenter: UNUserNotificationCenter
        get() = UNUserNotificationCenter.currentNotificationCenter()

    override fun setNotificationCategories(categories: Set<UNNotificationCategory>) {
        notificationCenter.setNotificationCategories(categories)
    }

    override fun addNotificationRequest(
        request: UNNotificationRequest,
        onCompletion: (NSError?) -> Unit,
    ) {
        notificationCenter.addNotificationRequest(request, onCompletion)
    }

    override fun removePendingNotifications(identifiers: List<String>) {
        notificationCenter.removePendingNotificationRequestsWithIdentifiers(identifiers)
    }

    override fun removeDeliveredNotifications(identifiers: List<String>) {
        notificationCenter.removeDeliveredNotificationsWithIdentifiers(identifiers)
    }
}
