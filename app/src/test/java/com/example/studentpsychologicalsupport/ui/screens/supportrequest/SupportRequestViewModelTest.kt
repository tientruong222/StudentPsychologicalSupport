package com.example.studentpsychologicalsupport.ui.screens.supportrequest

import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SupportRequestViewModelTest {

    @Test
    fun selectCategory_updatesSelection() {
        val viewModel = SupportRequestViewModel(
            dispatcher = Dispatchers.Unconfined
        )

        assertEquals("Học tập", viewModel.uiState.value.selectedCategory)
        viewModel.selectCategory("Tài chính")
        assertEquals("Tài chính", viewModel.uiState.value.selectedCategory)
    }

    @Test
    fun submitRequest_emptyDescription_setsError() {
        val viewModel = SupportRequestViewModel(
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onDescriptionChange("")
        viewModel.submitRequest()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(viewModel.uiState.value.isSubmitSuccess)
    }

    @Test
    fun submitRequest_descriptionLessThan10CharsAfterTrim_setsError() {
        val viewModel = SupportRequestViewModel(
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onDescriptionChange("   ngắn   ")
        viewModel.submitRequest()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertTrue(viewModel.uiState.value.errorMessage!!.contains("10 ký tự"))
        assertFalse(viewModel.uiState.value.isSubmitSuccess)
    }

    @Test
    fun onDescriptionChange_maxLength1000_doesNotExceed() {
        val viewModel = SupportRequestViewModel(
            dispatcher = Dispatchers.Unconfined
        )

        val text1000 = "a".repeat(1000)
        viewModel.onDescriptionChange(text1000)
        assertEquals(1000, viewModel.uiState.value.description.length)

        val text1005 = "a".repeat(1005)
        viewModel.onDescriptionChange(text1005)
        assertEquals(1000, viewModel.uiState.value.description.length)
    }

    @Test
    fun submitRequest_success_setsSuccessFlag() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = SupportRequestViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.selectCategory("Quan hệ")
        viewModel.onDescriptionChange("Em gặp bất đồng với bạn cùng phòng.")
        viewModel.submitRequest()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNull(state.errorMessage)
        assertTrue(state.isSubmitSuccess)
    }

    @Test
    fun submitRequest_error_setsErrorMessage() = runBlocking {
        val fakeRepo = FakeSupportRepository(shouldReturnError = true)
        val viewModel = SupportRequestViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.onDescriptionChange("Em cần hỗ trợ vì áp lực học tập quá lớn.")
        viewModel.submitRequest()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertNotNull(state.errorMessage)
        assertFalse(state.isSubmitSuccess)
    }
}
