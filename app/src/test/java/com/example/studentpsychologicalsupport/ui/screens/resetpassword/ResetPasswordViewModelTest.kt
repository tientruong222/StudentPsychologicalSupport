package com.example.studentpsychologicalsupport.ui.screens.resetpassword

import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResetPasswordViewModelTest {

    @Test
    fun initialState_loadsCorrectly() {
        val viewModel = ResetPasswordViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertEquals("sv.2110482@hcmut.edu.vn", state.email)
        assertEquals("", state.newPassword)
        assertEquals("", state.confirmPassword)
        assertTrue(state.logoutAllDevices)
        assertFalse(state.isSubmitEnabled)
        assertNull(state.errorMessage)
    }

    @Test
    fun onPasswordChange_validatesSubmitButton() {
        val viewModel = ResetPasswordViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNewPasswordChange("1234")
        viewModel.onConfirmPasswordChange("1234")
        assertFalse(viewModel.uiState.value.isSubmitEnabled) // length < 8

        viewModel.onNewPasswordChange("Pass1234@")
        viewModel.onConfirmPasswordChange("Pass1234@")
        assertTrue(viewModel.uiState.value.isSubmitEnabled)
    }

    @Test
    fun resetPassword_mismatch_setsErrorMessage() = runBlocking {
        val viewModel = ResetPasswordViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNewPasswordChange("Pass1234@")
        viewModel.onConfirmPasswordChange("PassDifferent1234@")

        viewModel.resetPassword()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isSuccess)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun resetPassword_success() = runBlocking {
        val viewModel = ResetPasswordViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNewPasswordChange("NewStrongPass123@")
        viewModel.onConfirmPasswordChange("NewStrongPass123@")

        var isCalled = false
        viewModel.resetPassword {
            isCalled = true
        }

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isSuccess)
        assertNotNull(state.successMessage)
        assertNull(state.errorMessage)
        assertTrue(isCalled)
    }

    @Test
    fun resetPassword_serverError_setsErrorMessage() = runBlocking {
        val repo = FakeAuthRepository(shouldReturnError = true)
        val viewModel = ResetPasswordViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNewPasswordChange("NewStrongPass123@")
        viewModel.onConfirmPasswordChange("NewStrongPass123@")

        viewModel.resetPassword()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isSuccess)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun resetPassword_weakPasswordMissingUpperLowerOrDigit_rejectsClientSide() = runBlocking {
        var repoCalls = 0
        val recordingRepo = object : com.example.studentpsychologicalsupport.domain.repository.AuthRepository by FakeAuthRepository() {
            override suspend fun resetPassword(email: String, newPassword: String, logoutAllDevices: Boolean): Result<Unit> {
                repoCalls++
                return Result.success(Unit)
            }
        }
        val viewModel = ResetPasswordViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = recordingRepo,
            dispatcher = Dispatchers.Unconfined
        )

        listOf("onlylower1", "ONLYUPPER1", "NoDigitsHere").forEach { weak ->
            viewModel.onNewPasswordChange(weak)
            viewModel.onConfirmPasswordChange(weak)
            viewModel.resetPassword()
            assertFalse(viewModel.uiState.value.isSuccess)
            assertNotNull(viewModel.uiState.value.errorMessage)
        }
        assertEquals(0, repoCalls)
    }
}
