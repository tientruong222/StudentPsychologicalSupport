package com.example.studentpsychologicalsupport.ui.screens.sosoffhours

import com.example.studentpsychologicalsupport.data.fake.FakeSosRepository
import com.example.studentpsychologicalsupport.domain.model.SosStatus
import com.example.studentpsychologicalsupport.domain.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SosOffHoursViewModelTest {

    @Test
    fun loadSosEvent_asStudent_populatesOffHoursInfo() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.OFF_HOURS)
        val viewModel = SosOffHoursViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.event)
        assertEquals("sos-003", state.event?.id)
        assertEquals(SosStatus.OFF_HOURS, state.event?.status)
        assertEquals("08:00 sáng mai", state.event?.nextShiftTime)
        assertNull(state.errorMessage)
    }

    @Test
    fun loadSosEvent_asContact_accessDenied() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.OFF_HOURS)
        val viewModel = SosOffHoursViewModel(
            repository = repo,
            currentUserRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.event)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Chỉ sinh viên"))
    }

    @Test
    fun submitNote_success_updatesState() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.OFF_HOURS)
        val viewModel = SosOffHoursViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNoteChanged("Em muốn đăng ký gặp cô vào tiết 3 sáng mai ạ.")
        viewModel.submitNote()

        val state = viewModel.uiState.value
        assertFalse(state.isNoteSubmitting)
        assertTrue(state.isNoteSaved)
        assertEquals("Đã lưu lời nhắn cho ca trực tiếp theo.", state.userMessage)
    }

    @Test
    fun systemError_showsErrorMessage() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.OFF_HOURS, shouldReturnError = true)
        val viewModel = SosOffHoursViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }
}
