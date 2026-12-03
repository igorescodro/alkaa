package com.escodro.alkaa.fake

import com.escodro.alarm.notification.IosNotificationCenter
import platform.Foundation.NSError
import platform.UserNotifications.UNNotificationCategory
import platform.UserNotifications.UNNotificationRequest

internal class IosNotificationCenterFake : IosNotificationCenter {

    var registeredCategories: Set<UNNotificationCategory> = emptySet()
        private set

    val pendingRequests: MutableMap<String, UNNotificationRequest> = mutableMapOf()

    val removedPendingIdentifiers: MutableList<String> = mutableListOf()

    val removedDeliveredIdentifiers: MutableList<String> = mutableListOf()

    override fun setNotificationCategories(categories: Set<UNNotificationCategory>) {
        registeredCategories = categories
    }

    override fun addNotificationRequest(
        request: UNNotificationRequest,
        onCompletion: (NSError?) -> Unit,
    ) {
        pendingRequests[request.identifier] = request
        onCompletion(null)
    }

    override fun removePendingNotifications(identifiers: List<String>) {
        removedPendingIdentifiers.addAll(identifiers)
        identifiers.forEach { pendingRequests.remove(it) }
    }

    override fun removeDeliveredNotifications(identifiers: List<String>) {
        removedDeliveredIdentifiers.addAll(identifiers)
    }

    fun clear() {
        registeredCategories = emptySet()
        pendingRequests.clear()
        removedPendingIdentifiers.clear()
        removedDeliveredIdentifiers.clear()
    }
}
