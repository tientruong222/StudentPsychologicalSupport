package com.example.studentpsychologicalsupport.ui.screens.home

import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class HomeViewModelAppointmentTest {

    @Test
    fun init_withSupportRepository_loadsNearestUpcomingAppointment() = runBlocking {
        val repo = FakeSupportRepository()
        val viewModel = HomeViewModel(
            sosRepository = null,
            dispatcher = Dispatchers.Unconfined,
            supportRepository = repo
        )

        val upcoming = viewModel.uiState.value.upcomingAppointment
        assertNotNull(upcoming)
        assertEquals("apt-01", upcoming?.id)
        assertEquals(AppointmentStatus.CONFIRMED, upcoming?.status)
    }

    @Test
    fun init_withEmptyUpcomingList_setsUpcomingAppointmentNull() = runBlocking {
        val repo = FakeSupportRepository(returnEmptyList = true)
        val viewModel = HomeViewModel(
            sosRepository = null,
            dispatcher = Dispatchers.Unconfined,
            supportRepository = repo
        )

        assertNull(viewModel.uiState.value.upcomingAppointment)
    }

    @Test
    fun init_whenSupportRepositoryFails_keepsUpcomingAppointmentNullSafely() = runBlocking {
        val repo = FakeSupportRepository(shouldReturnError = true)
        val viewModel = HomeViewModel(
            sosRepository = null,
            dispatcher = Dispatchers.Unconfined,
            supportRepository = repo
        )

        assertNull(viewModel.uiState.value.upcomingAppointment)
    }

    @Test
    fun refreshUpcomingAppointment_reflectsCancellationAndUpdates() = runBlocking {
        val repo = FakeSupportRepository()
        val viewModel = HomeViewModel(
            sosRepository = null,
            dispatcher = Dispatchers.Unconfined,
            supportRepository = repo
        )

        assertEquals("apt-01", viewModel.uiState.value.upcomingAppointment?.id)

        repo.cancelAppointment("apt-01", "Bận thi").getOrThrow()
        viewModel.refreshUpcomingAppointment()
        assertEquals("apt-02", viewModel.uiState.value.upcomingAppointment?.id)

        repo.cancelAppointment("apt-02", "Đổi kế hoạch").getOrThrow()
        viewModel.refreshUpcomingAppointment()
        assertNull(viewModel.uiState.value.upcomingAppointment)
    }

    @Test
    fun onScreenResumed_skipsFirstCallThenRefreshesUpcomingAppointment() = runBlocking {
        val repo = FakeSupportRepository()
        val viewModel = HomeViewModel(
            sosRepository = null,
            dispatcher = Dispatchers.Unconfined,
            supportRepository = repo
        )

        assertEquals("apt-01", viewModel.uiState.value.upcomingAppointment?.id)

        repo.cancelAppointment("apt-01", "Bận thi").getOrThrow()
        // Lần ON_RESUME đầu tiên ngay lúc init bỏ qua
        viewModel.onScreenResumed()
        assertEquals("apt-01", viewModel.uiState.value.upcomingAppointment?.id)

        // Lần ON_RESUME tiếp theo (khi Back về Home) tải lại lịch mới nhất
        viewModel.onScreenResumed()
        assertEquals("apt-02", viewModel.uiState.value.upcomingAppointment?.id)
    }
}
