package com.example.studentpsychologicalsupport.ui.screens.survey

import com.example.studentpsychologicalsupport.data.fake.FakeSurveyRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SurveyViewModelTest {

    @Test
    fun loadSurvey_success_populatesQuestions() = runBlocking {
        val fakeRepo = FakeSurveyRepository()
        val viewModel = SurveyViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertNotNull(state.survey)
        assertEquals(5, state.totalQuestions)
        assertEquals(0, state.currentQuestionIndex)
        assertEquals("q1", state.currentQuestion?.id)
    }

    @Test
    fun navigation_nextAndPrevious() = runBlocking {
        val fakeRepo = FakeSurveyRepository()
        val viewModel = SurveyViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        assertFalse(viewModel.uiState.value.canGoBack)
        assertTrue(viewModel.uiState.value.canGoNext)

        viewModel.nextQuestion()
        assertEquals(1, viewModel.uiState.value.currentQuestionIndex)
        assertTrue(viewModel.uiState.value.canGoBack)

        viewModel.previousQuestion()
        assertEquals(0, viewModel.uiState.value.currentQuestionIndex)
    }

    @Test
    fun selectOption_andSubmitValidation() = runBlocking {
        val surveyRepo = FakeSurveyRepository()
        val viewModel = SurveyViewModel(
            repository = surveyRepo,
            dispatcher = Dispatchers.Unconfined
        )

        // Only answer question 1
        viewModel.selectOption("q1", 2)
        assertEquals(2, viewModel.uiState.value.answers["q1"])
        assertFalse(viewModel.uiState.value.isAllRequiredAnswered)

        // Try submitting when incomplete
        viewModel.submitSurvey()
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSubmitSuccess)

        // Answer all questions
        viewModel.selectOption("q2", 1)
        viewModel.selectOption("q3", 0)
        viewModel.selectOption("q4", 1)
        viewModel.selectOption("q5", 2)
        assertTrue(viewModel.uiState.value.isAllRequiredAnswered)

        // Submit complete survey
        viewModel.submitSurvey()
        assertFalse(viewModel.uiState.value.isSubmitting)
        assertTrue(viewModel.uiState.value.isSubmitSuccess)
    }

    @Test
    fun submitSurvey_error_setsErrorMessage() = runBlocking {
        val surveyRepo = FakeSurveyRepository(shouldReturnError = true)
        val viewModel = SurveyViewModel(
            repository = surveyRepo,
            dispatcher = Dispatchers.Unconfined
        )

        // Initially in error state
        assertNotNull(viewModel.uiState.value.errorMessage)

        // Reload survey successfully
        surveyRepo.shouldReturnError = false
        viewModel.retry()
        assertNull(viewModel.uiState.value.errorMessage)

        // Fill all answers
        viewModel.selectOption("q1", 0)
        viewModel.selectOption("q2", 0)
        viewModel.selectOption("q3", 0)
        viewModel.selectOption("q4", 0)
        viewModel.selectOption("q5", 0)

        // Make submit fail
        surveyRepo.shouldReturnError = true
        viewModel.submitSurvey()

        assertFalse(viewModel.uiState.value.isSubmitting)
        assertFalse(viewModel.uiState.value.isSubmitSuccess)
        assertNotNull(viewModel.uiState.value.errorMessage)
    }
}
