package com.example.studentpsychologicalsupport.ui.screens.networkerror

import com.example.studentpsychologicalsupport.data.fake.FakeSettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkErrorViewModelTest {

    @Test
    fun checkStatus_success_populatesReportAndCountdown() = runBlocking {
        val repo = FakeSettingsRepository()
        val viewModel = NetworkErrorViewModel(
            repository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isChecking)
        assertNull(state.errorMessage)
        assertNotNull(state.report)
        assertEquals(340, state.report?.latencyMs)
        assertEquals(78, state.report?.progressPercent)
        assertEquals(3, state.report?.services?.size)
        assertEquals(8, state.countdownSeconds)
    }

    @Test
    fun checkStatus_error_setsErrorMessage() = runBlocking {
        val repo = FakeSettingsRepository(shouldReturnError = true)
        val viewModel = NetworkErrorViewModel(
            repository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isChecking)
        assertNotNull(state.errorMessage)
        assertNull(state.report)
    }

    @Test
    fun retryConnection_triggersCheckStatus() = runBlocking {
        val repo = FakeSettingsRepository(shouldReturnError = true)
        val viewModel = NetworkErrorViewModel(
            repository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        assertNotNull(viewModel.uiState.value.errorMessage)

        repo.shouldReturnError = false
        viewModel.retryConnection()

        val state = viewModel.uiState.value
        assertFalse(state.isChecking)
        assertNull(state.errorMessage)
        assertNotNull(state.report)
    }
}
