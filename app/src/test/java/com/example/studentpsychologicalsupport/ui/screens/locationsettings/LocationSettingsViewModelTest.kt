package com.example.studentpsychologicalsupport.ui.screens.locationsettings

import com.example.studentpsychologicalsupport.data.fake.FakeSettingsRepository
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacyMode
import com.example.studentpsychologicalsupport.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationSettingsViewModelTest {

    @Test
    fun loadSettings_asStudent_populatesData() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = LocationSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isAccessDenied)
        assertNull(state.errorMessage)
        assertTrue(state.isGpsMasterEnabled)
        assertEquals(LocationPrivacyMode.SOS_ONLY, state.selectedPrivacyMode)
    }

    @Test
    fun loadSettings_asContact_accessDenied() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = LocationSettingsViewModel(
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
        val viewModel = LocationSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun onGpsMasterToggle_updatesMasterState() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = LocationSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onGpsMasterToggle(false)
        assertFalse(viewModel.uiState.value.isGpsMasterEnabled)
    }

    @Test
    fun onPrivacyModeSelected_whenGpsEnabled_updatesMode() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = LocationSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onPrivacyModeSelected(LocationPrivacyMode.APPOINTMENT_CHECKIN)
        assertEquals(LocationPrivacyMode.APPOINTMENT_CHECKIN, viewModel.uiState.value.selectedPrivacyMode)
    }

    @Test
    fun onPrivacyModeSelected_whenGpsDisabled_doesNotUpdateMode() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = LocationSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onGpsMasterToggle(false)
        viewModel.onPrivacyModeSelected(LocationPrivacyMode.NEVER)
        // Should remain default SOS_ONLY because GPS master is disabled
        assertEquals(LocationPrivacyMode.SOS_ONLY, viewModel.uiState.value.selectedPrivacyMode)
    }

    @Test
    fun saveSettings_success_updatesStateAndShowsSuccess() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = LocationSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onPrivacyModeSelected(LocationPrivacyMode.APPOINTMENT_CHECKIN)
        viewModel.saveSettings()

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertTrue(state.isSuccess)
        assertNotNull(state.successMessage)
    }

    @Test
    fun saveSettings_error_showsErrorMessage() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = LocationSettingsViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        repo.shouldReturnError = true
        viewModel.saveSettings()

        val state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertFalse(state.isSuccess)
        assertNotNull(state.errorMessage)
    }
}
