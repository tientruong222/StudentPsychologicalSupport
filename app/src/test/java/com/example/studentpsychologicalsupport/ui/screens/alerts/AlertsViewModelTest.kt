package com.example.studentpsychologicalsupport.ui.screens.alerts

import com.example.studentpsychologicalsupport.data.fake.FakeSafeContactRepository
import com.example.studentpsychologicalsupport.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertsViewModelTest {

    @Test
    fun loadAlerts_asContact_success() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = AlertsViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isAccessDenied)
        assertNull(state.errorMessage)
        assertEquals("Nguyễn Văn A", state.studentName)
        assertEquals("Liên hệ chính", state.roleTitle)
        assertEquals(1, state.activeAlerts.size)
        assertEquals("SK-8921", state.activeAlerts.first().eventCode)
        assertEquals(2, state.pastAlerts.size)
    }

    @Test
    fun loadAlerts_asStudent_accessDenied() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = AlertsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertTrue(state.isAccessDenied)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun loadAlerts_error_setsErrorMessage() = runBlocking {
        val repo = FakeSafeContactRepository(shouldReturnError = true)
        val viewModel = AlertsViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun retry_reloadsAlertsSuccessfully() = runBlocking {
        val repo = FakeSafeContactRepository(shouldReturnError = true)
        val viewModel = AlertsViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        assertNotNull(viewModel.uiState.value.errorMessage)

        repo.shouldReturnError = false
        viewModel.retry()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("Nguyễn Văn A", state.studentName)
    }
}
