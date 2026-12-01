package com.example.studentpsychologicalsupport.ui.screens.appointments

import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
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
        // Lý do trống -> giữ dialog mở và hiển thị lỗi nhập liệu
        assertEquals(target, viewModel.uiState.value.appointmentToCancel)
        assertNotNull(viewModel.uiState.value.dialogInputError)
        assertEquals(2, viewModel.uiState.value.upcomingAppointments.size)

        viewModel.onCancelReasonChanged("  Em bị trùng lịch thi  ")
        assertNull(viewModel.uiState.value.dialogInputError)

        viewModel.confirmCancelAppointment()
        val state = viewModel.uiState.value
        assertNull(state.appointmentToCancel)
        assertFalse(state.isSubmittingAction)
        assertEquals(1, state.upcomingAppointments.size)
        assertEquals(2, state.pastAppointments.size)
        assertEquals(AppointmentStatus.CANCELLED, state.pastAppointments.first().status)
        assertEquals("Em bị trùng lịch thi", state.pastAppointments.first().cancelledReason)
        assertNotNull(state.actionSuccessMessage)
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
        assertEquals(target, viewModel.uiState.value.appointmentToReschedule)
        assertNotNull(viewModel.uiState.value.dialogInputError)

        viewModel.onRescheduleNoteChanged("  Xin đổi sang sáng thứ 5 lúc 09:00  ")
        assertNull(viewModel.uiState.value.dialogInputError)

        viewModel.confirmRescheduleAppointment()
        val state = viewModel.uiState.value
        assertNull(state.appointmentToReschedule)
        assertFalse(state.isSubmittingAction)
        assertEquals(AppointmentStatus.RESCHEDULE_REQUESTED, state.upcomingAppointments.first().status)
        assertEquals("Xin đổi sang sáng thứ 5 lúc 09:00", state.upcomingAppointments.first().rescheduleNote)
        assertNotNull(state.actionSuccessMessage)

        viewModel.clearActionMessage()
        assertNull(viewModel.uiState.value.actionSuccessMessage)
    }

    @Test
    fun cancelAppointment_tooLongReason_setsInputError() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )
        val target = viewModel.uiState.value.upcomingAppointments.first()
        viewModel.onCancelClicked(target)
        viewModel.onCancelReasonChanged("a".repeat(1001))
        viewModel.confirmCancelAppointment()

        assertEquals(target, viewModel.uiState.value.appointmentToCancel)
        assertNotNull(viewModel.uiState.value.dialogInputError)
    }

    @Test
    fun cancelAndReschedule_repositoryFailure_keepsDialogOpenWithError() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )
        val target = viewModel.uiState.value.upcomingAppointments.first()

        fakeRepo.shouldReturnError = true
        viewModel.onCancelClicked(target)
        viewModel.onCancelReasonChanged("Bận đột xuất")
        viewModel.confirmCancelAppointment()

        assertEquals(target, viewModel.uiState.value.appointmentToCancel)
        assertFalse(viewModel.uiState.value.isSubmittingAction)
        assertTrue(viewModel.uiState.value.dialogInputError?.contains("Lỗi mô phỏng") == true)
        viewModel.dismissCancelDialog()

        viewModel.onRescheduleClicked(target)
        viewModel.onRescheduleNoteChanged("Đổi sang thứ 6")
        viewModel.confirmRescheduleAppointment()

        assertEquals(target, viewModel.uiState.value.appointmentToReschedule)
        assertFalse(viewModel.uiState.value.isSubmittingAction)
        assertTrue(viewModel.uiState.value.dialogInputError?.contains("Lỗi mô phỏng") == true)
    }

    @Test
    fun onScreenResumed_skipsFirstCallThenRefreshesPreservingActionMessage() = runBlocking {
        val fakeRepo = FakeSupportRepository()
        val viewModel = AppointmentsViewModel(
            repository = fakeRepo,
            dispatcher = Dispatchers.Unconfined
        )

        val target = viewModel.uiState.value.upcomingAppointments.first()
        viewModel.onRescheduleClicked(target)
        viewModel.onRescheduleNoteChanged("Đổi sang sáng thứ 5")
        viewModel.confirmRescheduleAppointment()
        val msg = viewModel.uiState.value.actionSuccessMessage
        assertNotNull(msg)

        // Lần ON_RESUME đầu tiên ngay khi tạo màn hình được bỏ qua
        fakeRepo.returnEmptyList = true
        viewModel.onScreenResumed()
        assertEquals(2, viewModel.uiState.value.upcomingAppointments.size)
        assertEquals(msg, viewModel.uiState.value.actionSuccessMessage)

        // Lần ON_RESUME tiếp theo (khi quay lại từ màn hình khác) tải mới dữ liệu và giữ banner
        viewModel.onScreenResumed()
        assertTrue(viewModel.uiState.value.upcomingAppointments.isEmpty())
        assertEquals(msg, viewModel.uiState.value.actionSuccessMessage)
    }
}
