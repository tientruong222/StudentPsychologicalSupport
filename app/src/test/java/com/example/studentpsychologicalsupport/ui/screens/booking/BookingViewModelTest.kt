package com.example.studentpsychologicalsupport.ui.screens.booking

import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.BookingDateOption
import com.example.studentpsychologicalsupport.domain.model.Counselor
import com.example.studentpsychologicalsupport.domain.model.SlotTakenException
import com.example.studentpsychologicalsupport.domain.model.TimeSlot
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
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

    @Test
    fun submitBooking_sendsAvailabilityIdOfSelectedSlot() = runBlocking {
        var bookedId: String? = null
        val repo = object : SupportRepository by FakeSupportRepository() {
            override suspend fun bookAppointment(availabilityId: String, reason: String): Result<Appointment> {
                bookedId = availabilityId
                return Result.failure(Exception("x"))
            }
        }
        val viewModel = BookingViewModel(repository = repo, dispatcher = Dispatchers.Unconfined)
        viewModel.selectSlot("13:30")
        viewModel.submitBooking()
        assertEquals("slot-13:30", bookedId)
    }

    @Test
    fun submitBooking_slotTaken_showsErrorAndReloadsSlots() = runBlocking {
        var slotLoads = 0
        val repo = object : SupportRepository by FakeSupportRepository() {
            override suspend fun getTimeSlots(counselorId: String, date: String): Result<List<TimeSlot>> {
                slotLoads++
                // Lần tải lại: suất 08:00 đã biến mất
                return Result.success(
                    if (slotLoads == 1) listOf(TimeSlot("08:00", true, "a"), TimeSlot("10:00", true, "b"))
                    else listOf(TimeSlot("10:00", true, "b"))
                )
            }
            override suspend fun bookAppointment(availabilityId: String, reason: String): Result<Appointment> =
                Result.failure(SlotTakenException("Suất này đã có người đặt"))
        }
        val viewModel = BookingViewModel(repository = repo, dispatcher = Dispatchers.Unconfined)
        assertEquals("08:00", viewModel.uiState.value.selectedSlot)

        viewModel.submitBooking()

        val state = viewModel.uiState.value
        assertEquals(2, slotLoads)
        assertEquals("Suất này đã có người đặt", state.errorMessage)
        assertFalse(state.isBookingSuccess)
        assertEquals(listOf("10:00"), state.slots.map { it.time })
        assertEquals("10:00", state.selectedSlot)
    }

    @Test
    fun selectCounselor_reloadsPerCounselorDaysAndSelectsAvailableDate() = runBlocking {
        val repo = object : SupportRepository by FakeSupportRepository() {
            override suspend fun getAvailableCounselors(): Result<List<Counselor>> = Result.success(
                listOf(
                    Counselor("1", "Chuyên viên 1", "1", "Học tập"),
                    Counselor("2", "Chuyên viên 2", "2", "Cảm xúc")
                )
            )

            override suspend fun getAvailableDays(counselorId: String?): Result<List<BookingDateOption>> =
                when (counselorId) {
                    "1" -> Result.success(listOf(BookingDateOption("T3", "01", "2026-12-01")))
                    "2" -> Result.success(listOf(BookingDateOption("T5", "03", "2026-12-03")))
                    else -> Result.success(emptyList())
                }

            override suspend fun getTimeSlots(counselorId: String, date: String): Result<List<TimeSlot>> =
                when (counselorId to date) {
                    "1" to "2026-12-01" -> Result.success(listOf(TimeSlot("08:00", true, "s1")))
                    "2" to "2026-12-03" -> Result.success(listOf(TimeSlot("14:20", true, "s2")))
                    else -> Result.success(emptyList())
                }
        }

        val viewModel = BookingViewModel(repository = repo, dispatcher = Dispatchers.Unconfined)
        assertEquals("1", viewModel.uiState.value.selectedCounselorId)
        assertEquals(listOf("2026-12-01"), viewModel.uiState.value.days.map { it.fullDateString })
        assertEquals("2026-12-01", viewModel.uiState.value.selectedDate)
        assertEquals("08:00", viewModel.uiState.value.selectedSlot)

        viewModel.selectCounselor("2")
        val updated = viewModel.uiState.value
        assertEquals("2", updated.selectedCounselorId)
        assertEquals(listOf("2026-12-03"), updated.days.map { it.fullDateString })
        assertEquals("2026-12-03", updated.selectedDate)
        assertEquals("14:20", updated.selectedSlot)
    }

    @Test
    fun loadBookingData_emptyCounselors_skipsAvailableDaysAndShowsEmptyState() = runBlocking {
        var availableDaysCalls = 0
        val repo = object : SupportRepository by FakeSupportRepository() {
            override suspend fun getAvailableCounselors(): Result<List<Counselor>> =
                Result.success(emptyList())

            override suspend fun getAvailableDays(counselorId: String?): Result<List<BookingDateOption>> {
                availableDaysCalls++
                return Result.failure(RuntimeException("should not be called"))
            }
        }

        val viewModel = BookingViewModel(repository = repo, dispatcher = Dispatchers.Unconfined)
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertTrue(state.counselors.isEmpty())
        assertTrue(state.days.isEmpty())
        assertTrue(state.slots.isEmpty())
        assertNull(state.selectedCounselorId)
        assertNull(state.selectedDate)
        assertNull(state.selectedSlot)
        assertEquals(0, availableDaysCalls)
    }
}
