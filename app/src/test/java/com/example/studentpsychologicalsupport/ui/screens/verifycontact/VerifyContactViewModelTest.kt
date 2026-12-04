package com.example.studentpsychologicalsupport.ui.screens.verifycontact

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

class VerifyContactViewModelTest {

    @Test
    fun asContact_startsReadyWithoutFakeDetails() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = VerifyContactViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isAccessDenied)
        assertNull(state.errorMessage)
    }

    @Test
    fun asStudent_accessDenied() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = VerifyContactViewModel(
            repository = repo,
            userRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertTrue(state.isAccessDenied)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun onOtpChange_limitsTo6Digits() {
        val repo = FakeSafeContactRepository()
        val viewModel = VerifyContactViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onOtpChange("1234567") // 7 digits
        // Should ignore or not exceed 6
        assertTrue(viewModel.uiState.value.otp.length <= 6)

        viewModel.onOtpChange("123456")
        assertEquals("123456", viewModel.uiState.value.otp)
        assertTrue(viewModel.uiState.value.isOtpComplete)
    }

    @Test
    fun confirmVerify_success() = runBlocking {
        val repo = FakeSafeContactRepository()
        val viewModel = VerifyContactViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onOtpChange("123456")
        viewModel.confirmVerify()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isVerifiedSuccess)
        assertNull(state.errorMessage)
    }

    @Test
    fun confirmVerify_incompleteOtp_error() {
        val repo = FakeSafeContactRepository()
        val viewModel = VerifyContactViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onOtpChange("123")
        viewModel.confirmVerify()

        val state = viewModel.uiState.value
        assertFalse(state.isVerifiedSuccess)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun confirmVerify_backendError_showsMessage() = runBlocking {
        val repo = FakeSafeContactRepository().apply { shouldReturnError = true }
        val viewModel = VerifyContactViewModel(
            repository = repo,
            userRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onOtpChange("123456")
        viewModel.confirmVerify()

        val state = viewModel.uiState.value
        assertFalse(state.isVerifiedSuccess)
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }
}
