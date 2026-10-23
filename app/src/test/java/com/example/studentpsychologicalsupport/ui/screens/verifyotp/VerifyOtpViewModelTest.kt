package com.example.studentpsychologicalsupport.ui.screens.verifyotp

import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VerifyOtpViewModelTest {

    @Test
    fun initialState_loadsCorrectly() {
        val viewModel = VerifyOtpViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertEquals("sv.2110482@hcmut.edu.vn", state.email)
        assertEquals(6, state.otpDigits.size)
        assertTrue(state.otpDigits.all { it.isEmpty() })
        assertEquals(300, state.remainingSeconds)
        assertEquals("05:00", state.formattedRemainingTime)
        assertFalse(state.isSubmitEnabled)
        assertNull(state.errorMessage)
    }

    @Test
    fun onDigitChange_updatesSpecificDigit() {
        val viewModel = VerifyOtpViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onDigitChange(0, "5")
        viewModel.onDigitChange(1, "8")
        viewModel.onDigitChange(2, "3")

        val state = viewModel.uiState.value
        assertEquals("5", state.otpDigits[0])
        assertEquals("8", state.otpDigits[1])
        assertEquals("3", state.otpDigits[2])
        assertFalse(state.isSubmitEnabled)

        viewModel.onDigitChange(3, "9")
        viewModel.onDigitChange(4, "1")
        viewModel.onDigitChange(5, "2")

        assertTrue(viewModel.uiState.value.isSubmitEnabled)
        assertEquals("583912", viewModel.uiState.value.otpString)
    }

    @Test
    fun verifyOtp_validCode_success() = runBlocking {
        val viewModel = VerifyOtpViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        listOf("1", "2", "3", "4", "5", "6").forEachIndexed { i, d ->
            viewModel.onDigitChange(i, d)
        }

        var verifiedEmail: String? = null
        viewModel.verifyOtp { email ->
            verifiedEmail = email
        }

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.isVerified)
        assertNull(state.errorMessage)
        assertEquals("sv.2110482@hcmut.edu.vn", verifiedEmail)
    }

    @Test
    fun verifyOtp_invalidCode_fails() = runBlocking {
        val viewModel = VerifyOtpViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        // "000000" simulates invalid OTP in FakeAuthRepository
        listOf("0", "0", "0", "0", "0", "0").forEachIndexed { i, d ->
            viewModel.onDigitChange(i, d)
        }

        viewModel.verifyOtp()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertFalse(state.isVerified)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun resendOtp_resetsTimerAndClearsDigits() {
        val viewModel = VerifyOtpViewModel(
            email = "sv.2110482@hcmut.edu.vn",
            repository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onDigitChange(0, "1")
        viewModel.resendOtp()

        val state = viewModel.uiState.value
        assertEquals(300, state.remainingSeconds)
        assertTrue(state.otpDigits.all { it.isEmpty() })
        assertNotNull(state.infoMessage)
    }
}
