package com.example.studentpsychologicalsupport.ui.screens.contactregister

import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactRegisterViewModelTest {

    private fun filledViewModel(repo: FakeAuthRepository = FakeAuthRepository()): ContactRegisterViewModel {
        val vm = ContactRegisterViewModel(authRepository = repo, dispatcher = Dispatchers.Unconfined)
        vm.onPhoneChange("0912345678")
        vm.onCodeChange("123456")
        vm.onPasswordChange("MatKhau123")
        vm.onConfirmPasswordChange("MatKhau123")
        return vm
    }

    @Test
    fun initialState_submitDisabled() {
        val vm = ContactRegisterViewModel(authRepository = FakeAuthRepository())
        assertFalse(vm.uiState.value.isSubmitEnabled)
    }

    @Test
    fun codeInput_acceptsOnlySixDigits() {
        val vm = ContactRegisterViewModel(authRepository = FakeAuthRepository())
        vm.onCodeChange("12a")
        assertEquals("", vm.uiState.value.invitationCode)
        vm.onCodeChange("1234567")
        assertEquals("", vm.uiState.value.invitationCode)
        vm.onCodeChange("482913")
        assertEquals("482913", vm.uiState.value.invitationCode)
    }

    @Test
    fun validInput_registersAndFlagsSuccess() {
        val vm = filledViewModel()
        assertTrue(vm.uiState.value.isSubmitEnabled)
        vm.submit()
        assertTrue(vm.uiState.value.isRegisterSuccess)
        assertNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun passwordMismatch_showsErrorWithoutCallingServer() {
        val vm = filledViewModel()
        vm.onConfirmPasswordChange("MatKhau124")
        vm.submit()
        assertFalse(vm.uiState.value.isRegisterSuccess)
        assertEquals("Mật khẩu nhập lại không khớp.", vm.uiState.value.errorMessage)
    }

    @Test
    fun weakPassword_showsPolicyError() {
        val vm = filledViewModel()
        vm.onPasswordChange("matkhau123")
        vm.onConfirmPasswordChange("matkhau123")
        vm.submit()
        assertFalse(vm.uiState.value.isRegisterSuccess)
        assertNotNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun wrongCode_showsServerError() {
        val vm = filledViewModel(FakeAuthRepository(mockValidOtp = "999999"))
        vm.submit()
        assertFalse(vm.uiState.value.isRegisterSuccess)
        assertFalse(vm.uiState.value.isLoading)
        assertEquals("Mã lời mời không đúng hoặc đã hết hạn.", vm.uiState.value.errorMessage)
    }
}
