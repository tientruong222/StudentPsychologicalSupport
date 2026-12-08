package com.example.studentpsychologicalsupport.ui.screens.verifyotp

import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
import com.example.studentpsychologicalsupport.data.local.PasswordRecoveryDraft
import com.example.studentpsychologicalsupport.data.local.RegistrationDraft
import com.example.studentpsychologicalsupport.domain.model.ConsentScopes
import com.example.studentpsychologicalsupport.domain.model.OtpDispatchResult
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

    // ------------------------------------------------------------------ Chế độ đăng ký

    private class RecordingAuthRepository(private val delegate: FakeAuthRepository = FakeAuthRepository()) :
        com.example.studentpsychologicalsupport.domain.repository.AuthRepository by delegate {
        var verifiedWith: Triple<String, String, Set<String>>? = null
        var registerCalls = 0

        override suspend fun verifyRegistration(email: String, otp: String, password: String, consentScopes: Set<String>) =
            delegate.verifyRegistration(email, otp, password, consentScopes).also {
                verifiedWith = Triple(otp, password, consentScopes)
            }

        override suspend fun register(studentCode: String, email: String, fullName: String?, phoneNumber: String?) =
            delegate.register(studentCode, email, fullName, phoneNumber).also { registerCalls++ }
    }

    private fun registrationViewModel(repository: RecordingAuthRepository): VerifyOtpViewModel {
        RegistrationDraft.start("21520001", "21520001@gm.uit.edu.vn", "MatKhau@123")
        RegistrationDraft.consentScopes = ConsentScopes.ALL
        return VerifyOtpViewModel(
            email = "21520001@gm.uit.edu.vn",
            repository = repository,
            dispatcher = Dispatchers.Unconfined,
            purpose = OtpPurpose.REGISTRATION
        )
    }

    @org.junit.After
    fun clearDraft() {
        RegistrationDraft.clear()
        PasswordRecoveryDraft.clear()
    }

    @Test
    fun registration_codeIsValidForTenMinutes() {
        val viewModel = registrationViewModel(RecordingAuthRepository())

        assertEquals(600, viewModel.uiState.value.remainingSeconds)
    }

    @Test
    fun registration_verifySendsPasswordAndConsentsThenClearsDraft() {
        val repository = RecordingAuthRepository()
        val viewModel = registrationViewModel(repository)
        "123456".forEachIndexed { i, c -> viewModel.onDigitChange(i, c.toString()) }

        var verified = false
        viewModel.verifyOtp { verified = true }

        assertTrue(verified)
        assertEquals(Triple("123456", "MatKhau@123", ConsentScopes.ALL), repository.verifiedWith)
        assertFalse(RegistrationDraft.isActive) // mật khẩu không còn nằm trong bộ nhớ
    }

    @Test
    fun registration_wrongCodeKeepsDraftForRetry() {
        val viewModel = registrationViewModel(RecordingAuthRepository())
        "000000".forEachIndexed { i, c -> viewModel.onDigitChange(i, c.toString()) }

        var verified = false
        viewModel.verifyOtp { verified = true }

        assertFalse(verified)
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertTrue(RegistrationDraft.isActive)
    }

    @Test
    fun registration_resendCallsRegisterAgain() {
        val repository = RecordingAuthRepository()
        val viewModel = registrationViewModel(repository)

        viewModel.resendOtp()

        assertEquals(1, repository.registerCalls)
        assertEquals("Đã gửi lại mã xác minh mới đến email trường.", viewModel.uiState.value.infoMessage)
    }

    @Test
    fun passwordRecovery_resendUsesDraftStudentCodeAndSurfacesCooldownError() {
        PasswordRecoveryDraft.start("21520099", "21520099@gm.uit.edu.vn")
        var capturedStudentCode: String? = null
        var shouldFail = false
        val recordingRepo = object : com.example.studentpsychologicalsupport.domain.repository.AuthRepository by FakeAuthRepository() {
            override suspend fun sendPasswordRecoveryOtp(studentId: String, email: String): Result<OtpDispatchResult> {
                capturedStudentCode = studentId
                return if (shouldFail) {
                    Result.failure(Exception("Vui lòng đợi 45 giây trước khi yêu cầu mã xác minh mới"))
                } else {
                    Result.success(OtpDispatchResult(true, email, "Đã gửi lại mã OTP mới", ttlSeconds = 420))
                }
            }
        }
        val viewModel = VerifyOtpViewModel(
            email = "21520099@gm.uit.edu.vn",
            repository = recordingRepo,
            dispatcher = Dispatchers.Unconfined,
            purpose = OtpPurpose.PASSWORD_RECOVERY
        )

        viewModel.resendOtp()
        assertEquals("21520099", capturedStudentCode)
        assertEquals(420, viewModel.uiState.value.remainingSeconds)
        assertEquals("Đã gửi lại mã OTP mới", viewModel.uiState.value.infoMessage)

        shouldFail = true
        viewModel.resendOtp()
        assertEquals("Vui lòng đợi 45 giây trước khi yêu cầu mã xác minh mới", viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.infoMessage)
    }
}
