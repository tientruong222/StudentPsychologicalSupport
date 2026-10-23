package com.example.studentpsychologicalsupport.ui.screens.sosfailed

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

class SosFailedViewModelTest {

    @Test
    fun retrySos_asStudent_success_updatesState() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.FAILED)
        val viewModel = SosFailedViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        var successCallbackCalled = false
        viewModel.retrySos(onSuccess = { successCallbackCalled = true })

        val state = viewModel.uiState.value
        assertFalse(state.isRetrying)
        assertTrue(state.isSuccess)
        assertTrue(successCallbackCalled)
        assertNotNull(state.event)
        assertEquals(SosStatus.SENT, state.event?.status)
        assertEquals("Gửi lại SOS thành công!", state.userMessage)
        assertNull(state.errorMessage)
    }

    @Test
    fun retrySos_asContact_accessDenied() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.FAILED)
        val viewModel = SosFailedViewModel(
            repository = repo,
            currentUserRole = UserRole.CONTACT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.retrySos()

        val state = viewModel.uiState.value
        assertFalse(state.isRetrying)
        assertFalse(state.isSuccess)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Chỉ sinh viên"))
    }

    @Test
    fun retrySos_networkStillFails_showsErrorMessage() = runBlocking {
        val repo = FakeSosRepository(targetStatus = SosStatus.FAILED, shouldReturnError = true)
        val viewModel = SosFailedViewModel(
            repository = repo,
            currentUserRole = UserRole.STUDENT,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.retrySos()

        val state = viewModel.uiState.value
        assertFalse(state.isRetrying)
        assertFalse(state.isSuccess)
        assertNotNull(state.errorMessage)
    }
}
