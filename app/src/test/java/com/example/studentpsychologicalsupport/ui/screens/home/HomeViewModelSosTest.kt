package com.example.studentpsychologicalsupport.ui.screens.home

import com.example.studentpsychologicalsupport.domain.model.*
import com.example.studentpsychologicalsupport.domain.repository.SosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HomeViewModelSosTest {

    private class MockSosRepository(
        var triggerResult: Result<SosEvent> = Result.success(
            SosEvent(
                id = "1",
                eventCode = "SOS-20261103-0001",
                timestamp = "2026-11-03T18:00:00",
                status = SosStatus.SENT
            )
        )
    ) : SosRepository {
        var triggerCallCount = 0

        override suspend fun triggerSos(role: UserRole): Result<SosEvent> {
            triggerCallCount++
            return triggerResult
        }

        override suspend fun retrySos(role: UserRole): Result<SosEvent> = triggerSos(role)

        override suspend fun getSosEvent(eventId: String, role: UserRole): Result<SosEvent> = triggerResult

        override suspend fun sendSupplementaryNote(eventId: String, note: String, role: UserRole): Result<Unit> = Result.success(Unit)

        override suspend fun cancelSosMisclick(eventId: String, role: UserRole): Result<Unit> = Result.success(Unit)
    }

    @Test
    fun triggerSos_success_invokesSuccessCallback() = runBlocking {
        val repo = MockSosRepository()
        val viewModel = HomeViewModel(
            sosRepository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        var successCalled = false
        var failureCalled = false

        viewModel.onSosTriggered(
            onSuccess = { successCalled = true },
            onFailure = { failureCalled = true }
        )

        assertTrue(successCalled)
        assertFalse(failureCalled)
        assertEquals(1, repo.triggerCallCount)
        assertFalse(viewModel.uiState.value.isSosSending)
    }

    @Test
    fun triggerSos_debounce_blocksSecondCallWithin5sAfterSuccess() = runBlocking {
        val repo = MockSosRepository()
        val viewModel = HomeViewModel(
            sosRepository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        var successCount = 0

        // Lần 1: Thành công
        viewModel.onSosTriggered(
            onSuccess = { successCount++ },
            onFailure = {}
        )
        assertEquals(1, successCount)
        assertEquals(1, repo.triggerCallCount)

        // Lần 2: Bấm ngay lập tức (trong vòng 5s) -> Bị debounce chặn
        viewModel.onSosTriggered(
            onSuccess = { successCount++ },
            onFailure = {}
        )
        assertEquals(1, successCount)
        assertEquals(1, repo.triggerCallCount) // Không tăng!
    }

    @Test
    fun triggerSos_failure_allowsImmediateRetryWithoutDebounce() = runBlocking {
        val repo = MockSosRepository(
            triggerResult = Result.failure(NetworkSosException())
        )
        val viewModel = HomeViewModel(
            sosRepository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        var failureCount = 0

        // Lần 1: Thất bại do mất mạng
        viewModel.onSosTriggered(
            onSuccess = {},
            onFailure = { failureCount++ }
        )
        assertEquals(1, failureCount)
        assertEquals(1, repo.triggerCallCount)

        // Lần 2: Bấm lại ngay sau khi thất bại -> KHÔNG bị chặn, cho phép gọi lại lập tức!
        viewModel.onSosTriggered(
            onSuccess = {},
            onFailure = { failureCount++ }
        )
        assertEquals(2, failureCount)
        assertEquals(2, repo.triggerCallCount)
    }

    @Test
    fun triggerSos_401_reportsUnauthorizedException() = runBlocking {
        val repo = MockSosRepository(
            triggerResult = Result.failure(UnauthorizedSosException())
        )
        val viewModel = HomeViewModel(
            sosRepository = repo,
            dispatcher = Dispatchers.Unconfined
        )

        var capturedError: Throwable? = null

        viewModel.onSosTriggered(
            onSuccess = {},
            onFailure = { capturedError = it }
        )

        assertNotNull(capturedError)
        assertTrue(capturedError is UnauthorizedSosException)
    }
}
