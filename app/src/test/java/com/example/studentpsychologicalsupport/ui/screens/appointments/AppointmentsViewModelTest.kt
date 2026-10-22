package com.example.studentpsychologicalsupport.ui.screens.appointments

import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppointmentsViewModelTest {

    @Test
    fun loadAppointments_success_populatesData() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(2, state.upcomingAppointments.size)
        assertEquals(1, state.pastAppointments.size)
        assertEquals("09:00 · Trực tiếp", state.upcomingAppointments[0].title)
    }

    @Test
    fun loadAppointments_emptyList_handledProperly() = runBlocking {
        val fakeRepo = FakeSupportRepository(returnEmptyList = true)
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.upcomingAppointments.isEmpty())
        assertTrue(state.pastAppointments.isEmpty())
    }

    @Test
    fun loadAppointments_error_setsErrorMessage() = runBlocking {
        val fakeRepo = FakeSupportRepository(shouldReturnError = true)
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.errorMessage)
        assertTrue(state.errorMessage!!.contains("Lỗi mô phỏng"))
    }

    @Test
    fun selectTab_switchesCorrectly() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        assertEquals(AppointmentsTab.UPCOMING, viewModel.uiState.value.selectedTab)
        viewModel.selectTab(AppointmentsTab.PAST)
        assertEquals(AppointmentsTab.PAST, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun cancelAppointment_dialogAndConfirm() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val target = viewModel.uiState.value.upcomingAppointments.first()
        viewModel.onCancelClicked(target)
        assertEquals(target, viewModel.uiState.value.appointmentToCancel)

        viewModel.dismissCancelDialog()
        assertNull(viewModel.uiState.value.appointmentToCancel)

        viewModel.onCancelClicked(target)
        viewModel.confirmCancelAppointment()
        assertNull(viewModel.uiState.value.appointmentToCancel)
        assertEquals(1, viewModel.uiState.value.upcomingAppointments.size)
    }

    @Test
    fun rescheduleAppointment_dialogAndConfirm() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val target = viewModel.uiState.value.upcomingAppointments.first()
        viewModel.onRescheduleClicked(target)
        assertEquals(target, viewModel.uiState.value.appointmentToReschedule)

        viewModel.dismissRescheduleDialog()
        assertNull(viewModel.uiState.value.appointmentToReschedule)

        viewModel.onRescheduleClicked(target)
        viewModel.confirmRescheduleAppointment()
        assertNull(viewModel.uiState.value.appointmentToReschedule)
        assertNotNull(viewModel.uiState.value.actionSuccessMessage)
    }
}
