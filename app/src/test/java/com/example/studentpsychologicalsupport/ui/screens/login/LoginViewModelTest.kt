package com.example.studentpsychologicalsupport.ui.screens.login

import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginViewModelTest {

    @Test
    fun initialState_isEmpty() {
        val viewModel = LoginViewModel(
            authRepository = FakeAuthRepository()
        )

        val state = viewModel.uiState.value
        assertEquals("", state.studentId)
        assertEquals("", state.password)
        assertFalse(state.isLoading)
        assertFalse(state.isLoginEnabled)
        assertNull(state.errorMessage)
    }

    @Test
    fun inputChanges_enableLoginButton() {
        val viewModel = LoginViewModel(
            authRepository = FakeAuthRepository()
        )

        viewModel.onStudentIdChange("21522648")
        viewModel.onPasswordChange("MatKhau@123")

        val state = viewModel.uiState.value
        assertEquals("21522648", state.studentId)
        assertEquals("MatKhau@123", state.password)
        assertTrue(state.isLoginEnabled)
    }

    @Test
    fun loginSuccess_triggersSuccessCallback() = runBlocking {
        val viewModel = LoginViewModel(
            authRepository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onStudentIdChange("21522648")
        viewModel.onPasswordChange("MatKhau@123")

        var isSuccessCalled = false
        viewModel.onLoginClick(
            onSuccess = {
                isSuccessCalled = true
            }
        )

        assertTrue(isSuccessCalled)
        assertNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun loginFailure_showsErrorMessage() = runBlocking {
        val fakeRepo = FakeAuthRepository(shouldReturnError = true)
        val viewModel = LoginViewModel(
            authRepository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onStudentIdChange("21522648")
        viewModel.onPasswordChange("SaiMatKhau")

        var isSuccessCalled = false
        viewModel.onLoginClick(
            onSuccess = {
                isSuccessCalled = true
            }
        )

        assertFalse(isSuccessCalled)
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals("Tài khoản hoặc mật khẩu không chính xác.", viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}
