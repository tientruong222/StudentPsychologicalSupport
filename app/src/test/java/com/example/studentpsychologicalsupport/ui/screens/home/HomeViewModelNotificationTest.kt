package com.example.studentpsychologicalsupport.ui.screens.home

import com.example.studentpsychologicalsupport.data.fake.FakeNotificationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelNotificationTest {

    @Test
    fun init_loadsUnreadNotificationsBadge() = runBlocking {
        val repo = FakeNotificationRepository()
        val viewModel = HomeViewModel(
            sosRepository = null,
            dispatcher = Dispatchers.Unconfined,
            supportRepository = null,
            notificationRepository = repo
        )

        val state = viewModel.uiState.value
        assertTrue(state.hasUnreadNotifications)
        assertEquals(1, state.unreadNotificationCount)
        assertEquals(2, state.notifications.size)
    }

    @Test
    fun bellClick_opensSheet_andClickingUnreadItemMarksReadAndNavigates() = runBlocking {
        val repo = FakeNotificationRepository()
        val viewModel = HomeViewModel(
            sosRepository = null,
            dispatcher = Dispatchers.Unconfined,
            supportRepository = null,
            notificationRepository = repo
        )

        viewModel.onNotificationBellClicked()
        assertTrue(viewModel.uiState.value.showNotificationsSheet)

        var navigated = false
        val firstUnread = viewModel.uiState.value.notifications.first()
        viewModel.onNotificationItemClicked(firstUnread) { navigated = true }

        assertTrue(navigated)
        assertFalse(viewModel.uiState.value.showNotificationsSheet)
        assertFalse(viewModel.uiState.value.hasUnreadNotifications)
        assertEquals(0, viewModel.uiState.value.unreadNotificationCount)
        assertEquals(0, repo.getMyNotifications().getOrThrow().unreadCount)
    }

    @Test
    fun markAllRead_clearsBadgeAndUpdatesAllItems() = runBlocking {
        val repo = FakeNotificationRepository()
        val viewModel = HomeViewModel(
            sosRepository = null,
            dispatcher = Dispatchers.Unconfined,
            supportRepository = null,
            notificationRepository = repo
        )

        viewModel.onMarkAllNotificationsRead()

        assertFalse(viewModel.uiState.value.hasUnreadNotifications)
        assertEquals(0, viewModel.uiState.value.unreadNotificationCount)
        assertTrue(viewModel.uiState.value.notifications.all { it.isRead })
        assertEquals(0, repo.getMyNotifications().getOrThrow().unreadCount)
    }
}
