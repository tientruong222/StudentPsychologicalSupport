package com.example.studentpsychologicalsupport.ui.screens.register

import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RegisterViewModelTest {

    @Test
    fun initialState_isEmpty() {
        val viewModel = RegisterViewModel(
            authRepository = FakeAuthRepository()
        )

        val state = viewModel.uiState.value
        assertEquals("", state.studentId)
        assertEquals("", state.schoolEmail)
        assertEquals("", state.password)
        assertEquals("", state.confirmPassword)
        assertFalse(state.isLoading)
        assertFalse(state.isSuccess)
        assertFalse(state.isRegisterEnabled)
        assertNull(state.errorMessage)
    }

    @Test
    fun inputChanges_enableRegisterButton() {
        val viewModel = RegisterViewModel(
            authRepository = FakeAuthRepository()
        )

        viewModel.onStudentIdChange("21520001")
        viewModel.onSchoolEmailChange("21520001@gm.uit.edu.vn")
        viewModel.onPasswordChange("MatKhau@123")
        viewModel.onConfirmPasswordChange("MatKhau@123")

        val state = viewModel.uiState.value
        assertEquals("21520001", state.studentId)
        assertEquals("21520001@gm.uit.edu.vn", state.schoolEmail)
        assertEquals("MatKhau@123", state.password)
        assertEquals("MatKhau@123", state.confirmPassword)
        assertTrue(state.isRegisterEnabled)
    }

    @Test
    fun passwordMismatch_showsErrorMessageOnClick() = runBlocking {
        val viewModel = RegisterViewModel(
            authRepository = FakeAuthRepository()
        )

        viewModel.onStudentIdChange("21520001")
        viewModel.onSchoolEmailChange("21520001@gm.uit.edu.vn")
        viewModel.onPasswordChange("MatKhau@123")
        viewModel.onConfirmPasswordChange("MatKhau@456")

        val state = viewModel.uiState.value
        // Nút vẫn sáng vì đã điền cả 4 ô
        assertTrue(state.isRegisterEnabled)

        // Khi bấm nút mới báo lỗi cụ thể
        viewModel.onRegisterClick()
        assertEquals("Mật khẩu xác nhận không khớp.", viewModel.uiState.value.errorMessage)
    }

    @Test
    fun register_invalidEmailDomain_showsErrorMessage() = runBlocking {
        val viewModel = RegisterViewModel(
            authRepository = FakeAuthRepository()
        )

        viewModel.onStudentIdChange("21520001")
        viewModel.onSchoolEmailChange("21520001@gmail.com")
        viewModel.onPasswordChange("MatKhau@123")
        viewModel.onConfirmPasswordChange("MatKhau@123")

        viewModel.onRegisterClick()

        val state = viewModel.uiState.value
        assertNotNull(state.errorMessage)
        assertFalse(state.isSuccess)
    }

    @Test
    fun register_validInputs_triggersSuccess() {
        val viewModel = RegisterViewModel(
            authRepository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onStudentIdChange("21520001")
        viewModel.onSchoolEmailChange("21520001@gm.uit.edu.vn")
        viewModel.onPasswordChange("MatKhau@123")
        viewModel.onConfirmPasswordChange("MatKhau@123")

        var isCallbackInvoked = false
        viewModel.onRegisterClick {
            isCallbackInvoked = true
        }

        val state = viewModel.uiState.value
        assertTrue(state.isSuccess)
        assertNull(state.errorMessage)
        assertTrue(isCallbackInvoked)
    }

    @Test
    fun register_serverError_showsMessageAndSkipsCallback() {
        val viewModel = RegisterViewModel(
            authRepository = FakeAuthRepository(shouldReturnError = true),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onStudentIdChange("21520001")
        viewModel.onSchoolEmailChange("21520001@gm.uit.edu.vn")
        viewModel.onPasswordChange("MatKhau@123")
        viewModel.onConfirmPasswordChange("MatKhau@123")

        var isCallbackInvoked = false
        viewModel.onRegisterClick {
            isCallbackInvoked = true
        }

        val state = viewModel.uiState.value
        assertFalse(state.isSuccess)
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertFalse(isCallbackInvoked)
    }
}
