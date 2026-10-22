package com.example.studentpsychologicalsupport.ui.screens.profile

import com.example.studentpsychologicalsupport.data.fake.FakeStudentProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileViewModelTest {

    @Test
    fun loadProfileData_success_populatesUiState() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = false)
        val viewModel = ProfileViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("ThS. Trần Thị Mai", state.counselorName)
        assertEquals("15/10/2026", state.assignedDate)
        assertEquals("Đang hỗ trợ", state.status)
        assertEquals(2, state.guidances.size)
        assertEquals("BUỔI 18/10/2026", state.guidances[0].sessionTitle)
    }

    @Test
    fun loadProfileData_error_setsErrorMessage() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = true)
        val viewModel = ProfileViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Lỗi mô phỏng"))
    }

    @Test
    fun retry_reloadsDataSuccessfully() = runBlocking {
        val fakeRepo = FakeStudentProfileRepository(shouldReturnError = true)
        val viewModel = ProfileViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        // Initially in error state
        assertNotNull(viewModel.uiState.value.errorMessage)

        // Switch repository to success and retry
        fakeRepo.shouldReturnError = false
        viewModel.retry()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals("ThS. Trần Thị Mai", state.counselorName)
    }
}
