package com.example.studentpsychologicalsupport.ui.screens.sossent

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

class SosSentViewModelTest {

    @Test
    fun loadSosEvent_asStudent_populatesEvent() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.SENT)
        val viewModel = SosSentViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.event)
        assertEquals("sos-001", state.event?.id)
        assertEquals("SOS-2026-8841", state.event?.eventCode)
        assertEquals(4, state.event?.timelineSteps?.size)
        assertFalse(state.isCancelled)
        assertNull(state.errorMessage)
    }

    @Test
    fun loadSosEvent_asContact_accessDenied() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.SENT)
        val viewModel = SosSentViewModel(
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
    fun submitSupplementaryNote_success() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.SENT)
        val viewModel = SosSentViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onNoteChanged("Tôi đang ở phòng C302, rất hoang mang.")
        viewModel.submitSupplementaryNote()

        val state = viewModel.uiState.value
        assertFalse(state.isNoteSubmitting)
        assertTrue(state.isNoteSaved)
        assertEquals("Đã lưu ghi chú bổ sung.", state.userMessage)
    }

    @Test
    fun confirmCancelMisclick_success() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.SENT)
        val viewModel = SosSentViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        var callbackCalled = false
        viewModel.confirmCancelMisclick(onCancelledSuccess = { callbackCalled = true })

        val state = viewModel.uiState.value
        assertTrue(state.isCancelled)
        assertTrue(callbackCalled)
        assertEquals("Đã ghi nhận bạn báo bấm nhầm. Chuyên viên sẽ kiểm tra và hoàn tất đóng sự kiện.", state.userMessage)
    }

    @Test
    fun systemError_showsErrorMessage() = runBlocking {
        val repo = FakeSosRepository(shouldReturnError = true)
        val viewModel = SosSentViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun confirmCancelMisclick_preservesCancelledStateAfterReload() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.SENT)
        val viewModel = SosSentViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined,
            enablePolling = false
        )

        viewModel.confirmCancelMisclick()
        assertTrue(viewModel.uiState.value.isCancelled)
        viewModel.refreshSilently()
        assertTrue(viewModel.uiState.value.isCancelled)
    }
}
