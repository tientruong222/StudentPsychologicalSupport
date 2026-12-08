package com.example.studentpsychologicalsupport.ui.screens.changepassword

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

class ChangePasswordViewModelTest {

    @Test
    fun submitChangePassword_asStudent_validInputs_success() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ChangePasswordViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onCurrentPasswordChange("oldPassword123")
        viewModel.onNewPasswordChange("NewStrongPassword!2026")
        viewModel.onConfirmPasswordChange("NewStrongPassword!2026")
        viewModel.submitChangePassword()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isSuccess)
        assertNotNull(state.successMessage)
        assertNull(state.currentPasswordError)
        assertNull(state.newPasswordError)
        assertNull(state.confirmPasswordError)
    }

    @Test
    fun submitChangePassword_asContact_accessDenied() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ChangePasswordViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onCurrentPasswordChange("oldPassword123")
        viewModel.onNewPasswordChange("NewStrongPassword!2026")
        viewModel.onConfirmPasswordChange("NewStrongPassword!2026")
        viewModel.submitChangePassword()

        val state = viewModel.uiState.value
        assertTrue(state.isAccessDenied)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun submitChangePassword_emptyCurrentPassword_setsError() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ChangePasswordViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onCurrentPasswordChange("")
        viewModel.onNewPasswordChange("NewPassword123")
        viewModel.onConfirmPasswordChange("NewPassword123")
        viewModel.submitChangePassword()

        val state = viewModel.uiState.value
        assertNotNull(state.currentPasswordError)
        assertFalse(state.isSuccess)
    }

    @Test
    fun submitChangePassword_shortNewPassword_setsError() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ChangePasswordViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onCurrentPasswordChange("oldPassword123")
        viewModel.onNewPasswordChange("short")
        viewModel.onConfirmPasswordChange("short")
        viewModel.submitChangePassword()

        val state = viewModel.uiState.value
        assertNotNull(state.newPasswordError)
        assertFalse(state.isSuccess)
    }

    @Test
    fun submitChangePassword_mismatchedConfirmPassword_setsError() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ChangePasswordViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onCurrentPasswordChange("oldPassword123")
        viewModel.onNewPasswordChange("Password1234")
        viewModel.onConfirmPasswordChange("PasswordDifferent")
        viewModel.submitChangePassword()

        val state = viewModel.uiState.value
        assertNotNull(state.confirmPasswordError)
        assertFalse(state.isSuccess)
    }

    @Test
    fun passwordStrength_calculatesScoreCorrectly() {
        val viewModel = ChangePasswordViewModel(
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNewPasswordChange("abc")
        assertEquals(0, viewModel.uiState.value.passwordStrengthScore)

        viewModel.onNewPasswordChange("abcdefgh")
        assertEquals(1, viewModel.uiState.value.passwordStrengthScore)

        viewModel.onNewPasswordChange("Abcdefgh")
        assertEquals(2, viewModel.uiState.value.passwordStrengthScore)

        viewModel.onNewPasswordChange("Abcdefgh1")
        assertEquals(3, viewModel.uiState.value.passwordStrengthScore)
    }

    @Test
    fun submitChangePassword_repoError_setsErrorMessage() = runBlocking {
        val repo = FakeSettingsRepository(shouldReturnError = true)
        val viewModel = ChangePasswordViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onCurrentPasswordChange("oldPassword123")
        viewModel.onNewPasswordChange("NewStrongPassword!2026")
        viewModel.onConfirmPasswordChange("NewStrongPassword!2026")
        viewModel.submitChangePassword()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isSuccess)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun submitChangePassword_weakPassword_setsPolicyError() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ChangePasswordViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onCurrentPasswordChange("oldPassword123")
        viewModel.onNewPasswordChange("lowercaseonly123")
        viewModel.onConfirmPasswordChange("lowercaseonly123")
        viewModel.submitChangePassword()

        val state = viewModel.uiState.value
        assertNotNull(state.newPasswordError)
        assertFalse(state.isSuccess)
    }

    @Test
    fun submitChangePassword_sameAsCurrent_setsErrorWithoutTrimming() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = ChangePasswordViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onCurrentPasswordChange("OldStrong123")
        viewModel.onNewPasswordChange("OldStrong123")
        viewModel.onConfirmPasswordChange("OldStrong123")
        viewModel.submitChangePassword()

        val state = viewModel.uiState.value
        assertNotNull(state.newPasswordError)
        assertFalse(state.isSuccess)
    }
}
