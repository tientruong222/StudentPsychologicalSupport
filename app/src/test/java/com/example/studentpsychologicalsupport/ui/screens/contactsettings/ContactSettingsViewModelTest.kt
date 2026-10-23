package com.example.studentpsychologicalsupport.ui.screens.contactsettings

import com.example.studentpsychologicalsupport.data.fake.FakeSettingsRepository
import com.example.studentpsychologicalsupport.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactSettingsViewModelTest {

    @Test
    fun loadSettings_asStudent_populatesData() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ContactSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isAccessDenied)
        assertNull(state.errorMessage)
        assertNotNull(state.contactSettings)
        assertEquals("CT-89420", state.contactSettings?.id)
        assertEquals("Bà Lê Thị Thu Dung", state.contactSettings?.contactName)
        assertTrue(state.allowSosAlert)
        assertTrue(state.allowCounselorCall)
        assertTrue(state.allowEmergencyLocation)
    }

    @Test
    fun loadSettings_asContact_accessDenied() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ContactSettingsViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isAccessDenied)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun loadSettings_error_setsErrorMessage() = runBlocking {
        val repo = FakeSettingsRepository(shouldReturnError = true)
        val viewModel = ContactSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun saveSettings_success_updatesStateAndShowsSuccess() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ContactSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onAllowSosAlertChanged(false)
        viewModel.onAllowCounselorCallChanged(false)
        viewModel.saveSettings()

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertNotNull(state.successMessage)
        assertFalse(state.contactSettings?.allowSosAlert ?: true)
        assertFalse(state.contactSettings?.allowCounselorCall ?: true)
    }

    @Test
    fun saveSettings_repoError_showsErrorMessage() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ContactSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        repo.shouldReturnError = true
        viewModel.saveSettings()

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun unlinkContact_success_marksUnlinked() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ContactSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.confirmUnlink()

        val state = viewModel.uiState.value
        assertFalse(state.isUnlinking)
        assertTrue(state.isUnlinked)
        assertNotNull(state.successMessage)
    }

    @Test
    fun unlinkContact_error_showsErrorMessage() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ContactSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        repo.shouldReturnError = true
        viewModel.confirmUnlink()

        val state = viewModel.uiState.value
        assertFalse(state.isUnlinking)
        assertFalse(state.isUnlinked)
        assertNotNull(state.errorMessage)
    }
}
