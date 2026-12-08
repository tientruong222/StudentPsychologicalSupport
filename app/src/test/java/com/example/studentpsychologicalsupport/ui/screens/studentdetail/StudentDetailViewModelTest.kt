package com.example.studentpsychologicalsupport.ui.screens.studentdetail

import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
import com.example.studentpsychologicalsupport.data.fake.FakeStudentProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentDetailViewModelTest {

    @Test
    fun loadStudentProfile_success_populatesProfile() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = false)
        val viewModel = StudentDetailViewModel(
            repository = fakeRepo,
            authRepository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertNotNull(state.profile)
        assertEquals("Nguyễn Văn An", state.profile!!.fullName)
        assertEquals("20210001", state.profile!!.studentCode)
        assertEquals("Công nghệ Thông tin", state.profile!!.faculty)
        assertEquals("K66-CLC", state.profile!!.className)
        assertEquals(1, state.profile!!.verifiedContactsCount)
        assertEquals(1, state.profile!!.pendingContactsCount)
        assertNotNull(state.profile!!.psychologicalHistoryNotes)
    }

    @Test
    fun loadStudentProfile_error_setsErrorMessage() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = true)
        val viewModel = StudentDetailViewModel(
            repository = fakeRepo,
            authRepository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.profile)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Lỗi mô phỏng"))
    }

    @Test
    fun logoutFlow_showConfirmDismiss() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = false)
        val viewModel = StudentDetailViewModel(
            repository = fakeRepo,
            authRepository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        assertFalse(viewModel.uiState.value.showLogoutDialog)

        viewModel.onLogoutClicked()
        assertTrue(viewModel.uiState.value.showLogoutDialog)

        viewModel.onDismissLogoutDialog()
        assertFalse(viewModel.uiState.value.showLogoutDialog)

        viewModel.onLogoutClicked()
        assertTrue(viewModel.uiState.value.showLogoutDialog)

        viewModel.onConfirmLogout()
        assertFalse(viewModel.uiState.value.showLogoutDialog)
        assertTrue(viewModel.uiState.value.isLoggedOut)
    }

    @Test
    fun retry_reloadsProfileSuccessfully() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = true)
        val viewModel = StudentDetailViewModel(
            repository = fakeRepo,
            authRepository = FakeAuthRepository(),
            dispatcher = Dispatchers.Unconfined
        )

        assertNotNull(viewModel.uiState.value.errorMessage)

        fakeRepo.shouldReturnError = false
        viewModel.retry()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("Nguyễn Văn An", state.profile?.fullName)
    }
}
