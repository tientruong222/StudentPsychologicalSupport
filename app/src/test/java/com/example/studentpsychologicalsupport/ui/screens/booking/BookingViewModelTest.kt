package com.example.studentpsychologicalsupport.ui.screens.booking

import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookingViewModelTest {

    @Test
    fun loadBookingData_success_populatesCounselorsAndDays() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = BookingViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(2, state.counselors.size)
        assertEquals(5, state.days.size)
        assertNotNull(state.selectedCounselorId)
        assertNotNull(state.selectedDate)
        assertEquals(6, state.slots.size)
    }

    @Test
    fun selectCounselorAndDate_updatesSelection() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = BookingViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.selectCounselor("c2")
        assertEquals("c2", viewModel.uiState.value.selectedCounselorId)

        viewModel.selectDate("2026-10-08")
        assertEquals("2026-10-08", viewModel.uiState.value.selectedDate)

        viewModel.selectSlot("13:30")
        assertEquals("13:30", viewModel.uiState.value.selectedSlot)

        viewModel.onReasonChanged("Căng thẳng học tập")
        assertEquals("Căng thẳng học tập", viewModel.uiState.value.reason)
    }

    @Test
    fun submitBooking_success_setsSuccessFlag() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = BookingViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        viewModel.selectSlot("10:00")
        viewModel.onReasonChanged("Áp lực thi")
        viewModel.submitBooking()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertTrue(state.isBookingSuccess)
    }

    @Test
    fun submitBooking_error_setsErrorMessage() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = BookingViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        fakeRepo.shouldReturnError = true
        viewModel.submitBooking()

        val state = viewModel.uiState.value
        assertFalse(state.isSubmitting)
        assertFalse(state.isBookingSuccess)
        assertNotNull(state.errorMessage)
    }
}
