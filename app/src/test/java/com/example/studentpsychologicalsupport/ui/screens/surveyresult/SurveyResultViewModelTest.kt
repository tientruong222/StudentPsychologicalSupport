package com.example.studentpsychologicalsupport.ui.screens.surveyresult

import com.example.studentpsychologicalsupport.data.fake.FakeSurveyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class SurveyResultViewModelTest {

    @Test
    fun loadLatestResult_success_populatesResult() = runBlocking {
        val fakeRepo = FakeSurveyRepository()
        val viewModel = SurveyResultViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertNotNull(state.result)
        assertEquals(15, state.result?.maxScore)
        assertEquals(5, state.result?.score)
        assertEquals("Mức độ ghi nhận: Căng thẳng nhẹ (Dữ liệu mẫu tham khảo)", state.result?.levelDescription)
    }

    @Test
    fun loadLatestResult_error_setsErrorMessage() = runBlocking {
        val fakeRepo = FakeSurveyRepository(shouldReturnError = true)
        val viewModel = SurveyResultViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertNull(state.result)
    }

    @Test
    fun retry_reloadsResultSuccessfully() = runBlocking {
        val fakeRepo = FakeSurveyRepository(shouldReturnError = true)
        val viewModel = SurveyResultViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        assertNotNull(viewModel.uiState.value.errorMessage)

        fakeRepo.shouldReturnError = false
        viewModel.retry()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertNotNull(state.result)
    }
}
