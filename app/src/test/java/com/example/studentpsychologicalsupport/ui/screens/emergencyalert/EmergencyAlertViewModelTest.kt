package com.example.studentpsychologicalsupport.ui.screens.emergencyalert

import com.example.studentpsychologicalsupport.data.fake.FakeSafeContactRepository
import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencyAlertViewModelTest {

    @Test
    fun loadAlert_asContact_success() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = EmergencyAlertViewModel(
            alertId = "al-01",
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isAccessDenied)
        assertNull(state.errorMessage)
        assertNotNull(state.alert)
        assertEquals("SK-8921", state.alert?.eventCode)
        assertEquals("Nguyễn Văn A", state.alert?.studentName)
    }

    @Test
    fun loadAlert_preselectsSavedServerResponse() = runBlocking {
        val repo = object : com.example.studentpsychologicalsupport.domain.repository.SafeContactRepository by FakeSafeContactRepository() {
            override suspend fun getEmergencyAlert(alertId: String, role: UserRole) = Result.success(
                com.example.studentpsychologicalsupport.domain.model.StudentAlert(
                    id = "9", eventCode = "CB-1", studentName = "SV", timestamp = "—",
                    isClosed = false, statusText = "Có thể hỗ trợ", canHelp = false
                )
            )
        }
        val viewModel = EmergencyAlertViewModel(
            alertId = "9",
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        assertEquals(AlertResponseChoice.CANNOT_SUPPORT, viewModel.uiState.value.selectedChoice)
        assertTrue(viewModel.uiState.value.isConfirmedReceived)
    }

    @Test
    fun loadAlert_unacknowledgedAlert_keepsConfirmButtonEnabled() = runBlocking {
        val repo = object : com.example.studentpsychologicalsupport.domain.repository.SafeContactRepository by FakeSafeContactRepository() {
            override suspend fun getEmergencyAlert(alertId: String, role: UserRole) = Result.success(
                com.example.studentpsychologicalsupport.domain.model.StudentAlert(
                    id = "10", eventCode = "CB-2", studentName = "SV", timestamp = "—",
                    isClosed = false, statusText = "Đang chờ phản hồi", canHelp = null, isAcknowledged = false
                )
            )
        }
        val viewModel = EmergencyAlertViewModel(
            alertId = "10",
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        assertFalse(viewModel.uiState.value.isConfirmedReceived)
        assertNull(viewModel.uiState.value.selectedChoice)
    }

    @Test
    fun loadAlert_asStudent_accessDenied() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = EmergencyAlertViewModel(
            alertId = "al-01",
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertTrue(state.isAccessDenied)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun selectChoice_updatesSelectedChoice() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = EmergencyAlertViewModel(
            alertId = "al-01",
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.selectChoice(AlertResponseChoice.CAN_SUPPORT)

        val state = viewModel.uiState.value
        assertEquals(AlertResponseChoice.CAN_SUPPORT, state.selectedChoice)
        assertEquals("Đã ghi nhận phản hồi của bạn.", state.userMessage)
    }

    @Test
    fun confirmReceived_updatesState() {
        val repo = FakeSafeContactRepository()
        val viewModel = EmergencyAlertViewModel(
            alertId = "al-01",
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.confirmReceived()

        val state = viewModel.uiState.value
        assertTrue(state.isConfirmedReceived)
        assertNotNull(state.userMessage)
    }

    @Test
    fun loadAlert_error_setsErrorMessage() = runBlocking {
        val repo = FakeSafeContactRepository(shouldReturnError = true)
        val viewModel = EmergencyAlertViewModel(
            alertId = "al-01",
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun onDialerUnavailable_setsHelpfulErrorWithPhone() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = EmergencyAlertViewModel(
            alertId = "al-01",
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onDialerUnavailable("0901234567")

        val state = viewModel.uiState.value
        assertTrue(state.errorMessage?.contains("0901234567") == true)
    }

    @Test
    fun refreshAlert_silentTrue_preservesExistingAlertOnError() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = EmergencyAlertViewModel(
            alertId = "al-01",
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )
        assertNotNull(viewModel.uiState.value.alert)

        repo.shouldReturnError = true
        viewModel.refreshAlert(silent = true)

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.alert)
        assertNull(state.errorMessage)
    }
}
