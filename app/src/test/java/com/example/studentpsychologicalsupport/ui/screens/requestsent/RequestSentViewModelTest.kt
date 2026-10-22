package com.example.studentpsychologicalsupport.ui.screens.requestsent

import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RequestSentViewModelTest {

    @Test
    fun loadRequests_success_populatesAll3Statuses() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = RequestSentViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(3, state.requests.size)
        assertEquals("[YC-mã 3]", state.requests[0].code)
        assertEquals("Học tập", state.requests[0].category)
    }

    @Test
    fun loadRequests_emptyList_handledProperly() = runBlocking {
        val fakeRepo = FakeSupportRepository(returnEmptyList = true)
        val viewModel = RequestSentViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.requests.isEmpty())
    }

    @Test
    fun loadRequests_error_setsErrorMessage() = runBlocking {
        val fakeRepo = FakeSupportRepository(shouldReturnError = true)
        val viewModel = RequestSentViewModel(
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
        val fakeRepo = FakeSupportRepository(shouldReturnError = true)
        val viewModel = RequestSentViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        assertNotNull(viewModel.uiState.value.errorMessage)

        fakeRepo.shouldReturnError = false
        viewModel.retry()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(3, state.requests.size)
    }
}
