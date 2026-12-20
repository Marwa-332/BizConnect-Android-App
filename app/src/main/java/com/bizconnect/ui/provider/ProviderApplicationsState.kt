// State shared by screens 13–19 · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.compose.runtime.mutableStateListOf
import com.bizconnect.data.repository.SampleData
import com.bizconnect.domain.model.AppNotification
import com.bizconnect.domain.model.ApplicationStatus
import com.bizconnect.domain.model.NotificationType
import com.bizconnect.domain.model.Opportunity

/** One application sent by the logged-in service provider. */
data class MyApplication(
    val id: Long,
    val opportunity: Opportunity,
    val status: ApplicationStatus,
    val updated: String,
    val coverLetter: String = "",
    val priceOffer: Int = 0,
    val durationDays: Int = 0
) {
    /** Application number shown to the user, e.g. "BC-2048". */
    val reference: String get() = "BC-$id"
}

data class NotificationItem(val id: Int, val notification: AppNotification, val isRead: Boolean)

/**
 * In-memory state for Match → Apply → Submitted → My Applications → Saved → Notifications → Profile,
 * so an application sent on the Apply screen really appears in My Applications and Notifications.
 * It starts from SampleData. Later it can read and write Room (ApplicationDao, saved_opportunity,
 * NotificationDao) without changing the screens.
 */
object ProviderApplicationsState {

    private var nextApplicationId = 2048L

    val applications = mutableStateListOf<MyApplication>().apply {
        SampleData.applications.forEachIndexed { i, a ->
            add(MyApplication(id = 2045L + i, opportunity = a.opportunity, status = a.status, updated = a.updated))
        }
    }

    /** Bookmarked opportunity ids. The prototype shows "تصوير منتجات لمجموعة شتوية" saved. */
    val savedOpportunityIds = mutableStateListOf(2L)

    val notifications = mutableStateListOf<NotificationItem>().apply {
        SampleData.notifications.forEachIndexed { i, n -> add(NotificationItem(id = i, notification = n, isRead = i >= 2)) }
    }

    val unreadCount: Int get() = notifications.count { !it.isRead }

    fun applicationFor(opportunityId: Long): MyApplication? =
        applications.firstOrNull { it.opportunity.id == opportunityId }

    /** Saves a new application (it replaces an older one for the same opportunity) and adds a notification. */
    fun submit(opportunity: Opportunity, coverLetter: String, priceOffer: Int, durationDays: Int): MyApplication {
        applications.removeAll { it.opportunity.id == opportunity.id }
        val application = MyApplication(
            id = nextApplicationId++,
            opportunity = opportunity,
            status = ApplicationStatus.UNDER_REVIEW,
            updated = "اليوم",
            coverLetter = coverLetter,
            priceOffer = priceOffer,
            durationDays = durationDays
        )
        applications.add(0, application)
        notifications.add(
            0,
            NotificationItem(
                id = (notifications.maxOfOrNull { it.id } ?: 0) + 1,
                notification = AppNotification(
                    title = "تم إرسال طلبك",
                    body = "وصل طلبك إلى ${opportunity.organization} وهو الآن قيد المراجعة.",
                    timeAgo = "الآن",
                    type = NotificationType.APPLICATION
                ),
                isRead = false
            )
        )
        return application
    }

    fun toggleSaved(opportunityId: Long) {
        if (!savedOpportunityIds.remove(opportunityId)) savedOpportunityIds.add(opportunityId)
    }

    fun markRead(notificationId: Int) {
        val i = notifications.indexOfFirst { it.id == notificationId }
        if (i >= 0) notifications[i] = notifications[i].copy(isRead = true)
    }

    fun markAllRead() {
        for (i in notifications.indices) notifications[i] = notifications[i].copy(isRead = true)
    }
}
