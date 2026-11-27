package com.example.studentpsychologicalsupport.ui.screens.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSupportRepository
import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý logic và trạng thái màn hình Lịch hẹn (Screen 3.1).
 */
class AppointmentsViewModel(
    private val repository: SupportRepository = RemoteSupportRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentsUiState(isLoading = true))
    val uiState: StateFlow<AppointmentsUiState> = _uiState.asStateFlow()

    init {
        loadAppointments()
    }

    fun loadAppointments() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val upcomingResult = repository.getUpcomingAppointments()
            val pastResult = repository.getPastAppointments()

            if (upcomingResult.isSuccess && pastResult.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        upcomingAppointments = upcomingResult.getOrDefault(emptyList()),
                        pastAppointments = pastResult.getOrDefault(emptyList())
                    )
                }
            } else {
                val err = upcomingResult.exceptionOrNull()?.message
                    ?: pastResult.exceptionOrNull()?.message
                    ?: "Không thể tải danh sách lịch hẹn."
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppointmentsTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onCancelClicked(appointment: Appointment) {
        _uiState.update { it.copy(appointmentToCancel = appointment) }
    }

    fun dismissCancelDialog() {
        _uiState.update { it.copy(appointmentToCancel = null) }
    }

    fun confirmCancelAppointment() {
        val apt = _uiState.value.appointmentToCancel ?: return
        _uiState.update { it.copy(appointmentToCancel = null, isLoading = true) }
        viewModelScope.launch(dispatcher) {
            val res = repository.cancelAppointment(apt.id)
            if (res.isSuccess) {
                loadAppointments()
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = res.exceptionOrNull()?.message ?: "Hủy lịch hẹn thất bại."
                    )
                }
            }
        }
    }

    fun onRescheduleClicked(appointment: Appointment) {
        _uiState.update { it.copy(appointmentToReschedule = appointment) }
    }

    fun dismissRescheduleDialog() {
        _uiState.update { it.copy(appointmentToReschedule = null) }
    }

    fun confirmRescheduleAppointment() {
        val apt = _uiState.value.appointmentToReschedule ?: return
        _uiState.update { it.copy(appointmentToReschedule = null, isLoading = true) }
        viewModelScope.launch(dispatcher) {
            val res = repository.requestRescheduleAppointment(apt.id)
            if (res.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        actionSuccessMessage = "Đã gửi đề nghị đổi lịch tới chuyên viên."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = res.exceptionOrNull()?.message ?: "Gửi đề nghị đổi lịch thất bại."
                    )
                }
            }
        }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionSuccessMessage = null) }
    }

    fun retry() {
        loadAppointments()
    }
}
