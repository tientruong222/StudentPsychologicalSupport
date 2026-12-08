package com.example.studentpsychologicalsupport.ui.screens.forgotpassword

import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
import com.example.studentpsychologicalsupport.data.local.PasswordRecoveryDraft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ForgotPasswordViewModelTest {

    @After
    fun tearDown() {
        PasswordRecoveryDraft.clear()
    }

    @Test
    fun initialState_isEmpty() {
        val viewModel = ForgotPasswordViewModel(
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertEquals("", state.studentId)
        assertEquals("", state.universityEmail)
        assertFalse(state.isLoading)
        assertFalse(state.isOtpSent)
        assertFalse(state.isSubmitEnabled)
        assertNull(state.errorMessage)
    }

    @Test
    fun onInputChanges_updatesState() {
        val viewModel = ForgotPasswordViewModel(
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onStudentIdChange("21120485")
        viewModel.onUniversityEmailChange("an.nguyen@hcmut.edu.vn")

        val state = viewModel.uiState.value
        assertEquals("21120485", state.studentId)
        assertEquals("an.nguyen@hcmut.edu.vn", state.universityEmail)
        assertTrue(state.isSubmitEnabled)
    }

    @Test
    fun sendRecoveryOtp_emptyInputs_setsErrorMessage() = runBlocking {
        val viewModel = ForgotPasswordViewModel(
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.sendRecoveryOtp()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isOtpSent)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun sendRecoveryOtp_validInputs_success() = runBlocking {
        val viewModel = ForgotPasswordViewModel(
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onStudentIdChange("21120485@hcmut.edu.vn")
        viewModel.onUniversityEmailChange(" AN.Nguyen@HCMUT.EDU.VN ")

        var successEmail: String? = null
        viewModel.sendRecoveryOtp { email ->
            successEmail = email
        }

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isOtpSent)
        assertNotNull(state.successMessage)
        assertNull(state.errorMessage)
        assertEquals("an.nguyen@hcmut.edu.vn", successEmail)
        assertEquals("21120485", PasswordRecoveryDraft.studentCode)
        assertEquals("an.nguyen@hcmut.edu.vn", PasswordRecoveryDraft.email)
    }

    @Test
    fun sendRecoveryOtp_repositoryError_setsErrorMessage() = runBlocking {
        val repo = FakeAuthRepository(shouldReturnError = true)
        val viewModel = ForgotPasswordViewModel(
            repository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onStudentIdChange("21120485")
        viewModel.onUniversityEmailChange("an.nguyen@hcmut.edu.vn")

        viewModel.sendRecoveryOtp()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isOtpSent)
        assertNotNull(state.errorMessage)
    }
}
