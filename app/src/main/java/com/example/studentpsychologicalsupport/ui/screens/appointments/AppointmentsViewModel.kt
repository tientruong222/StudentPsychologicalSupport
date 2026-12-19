package com.example.studentpsychologicalsupport.ui.screens.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteRatingRepository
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
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val ratingRepository: RemoteRatingRepository = RemoteRatingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentsUiState(isLoading = true))
    val uiState: StateFlow<AppointmentsUiState> = _uiState.asStateFlow()

    private var skipNextResumeRefresh: Boolean = true

    init {
        loadAppointments()
    }

    fun onScreenResumed() {
        if (skipNextResumeRefresh) {
            skipNextResumeRefresh = false
            return
        }
        loadAppointments(showLoading = false, preserveActionMessage = true)
    }

    fun loadAppointments(
        showLoading: Boolean = true,
        preserveActionMessage: Boolean = false
    ) {
        _uiState.update {
            it.copy(
                isLoading = if (showLoading) true else it.isLoading,
                errorMessage = null,
                actionSuccessMessage = if (preserveActionMessage) it.actionSuccessMessage else null
            )
        }
        viewModelScope.launch(dispatcher) {
            refreshAppointmentsInternal(preserveActionMessage = preserveActionMessage)
        }
    }

    private suspend fun refreshAppointmentsInternal(preserveActionMessage: Boolean) {
        val upcomingResult = repository.getUpcomingAppointments()
        val pastResult = repository.getPastAppointments()

        if (upcomingResult.isSuccess && pastResult.isSuccess) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = null,
                    actionSuccessMessage = if (preserveActionMessage) it.actionSuccessMessage else null,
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

    private suspend fun syncListsSilently() {
        val upcomingResult = repository.getUpcomingAppointments()
        val pastResult = repository.getPastAppointments()
        if (upcomingResult.isSuccess && pastResult.isSuccess) {
            _uiState.update {
                it.copy(
                    upcomingAppointments = upcomingResult.getOrDefault(emptyList()),
                    pastAppointments = pastResult.getOrDefault(emptyList())
                )
            }
        }
    }

    fun selectTab(tab: AppointmentsTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun onCancelClicked(appointment: Appointment) {
        _uiState.update {
            it.copy(
                appointmentToCancel = appointment,
                cancelReasonInput = "",
                dialogInputError = null,
                actionSuccessMessage = null
            )
        }
    }

    fun onCancelReasonChanged(value: String) {
        _uiState.update { it.copy(cancelReasonInput = value, dialogInputError = null) }
    }

    fun dismissCancelDialog() {
        if (_uiState.value.isSubmittingAction) return
        _uiState.update {
            it.copy(
                appointmentToCancel = null,
                cancelReasonInput = "",
                dialogInputError = null
            )
        }
    }

    fun confirmCancelAppointment() {
        val apt = _uiState.value.appointmentToCancel ?: return
        submitAppointmentAction(
            inputText = _uiState.value.cancelReasonInput,
            blankError = "Vui lòng nhập lý do hủy lịch hẹn.",
            maxLengthError = "Lý do hủy lịch tối đa $MAX_INPUT_LENGTH ký tự.",
            successMessage = "Đã hủy lịch hẹn thành công.",
            defaultFailureMessage = "Hủy lịch hẹn thất bại.",
            clearDialogState = { copy(appointmentToCancel = null, cancelReasonInput = "") }
        ) { reason ->
            repository.cancelAppointment(apt.id, reason)
        }
    }

    fun onRescheduleClicked(appointment: Appointment) {
        _uiState.update {
            it.copy(
                appointmentToReschedule = appointment,
                rescheduleNoteInput = "",
                dialogInputError = null,
                actionSuccessMessage = null
            )
        }
    }

    fun onRescheduleNoteChanged(value: String) {
        _uiState.update { it.copy(rescheduleNoteInput = value, dialogInputError = null) }
    }

    fun dismissRescheduleDialog() {
        if (_uiState.value.isSubmittingAction) return
        _uiState.update {
            it.copy(
                appointmentToReschedule = null,
                rescheduleNoteInput = "",
                dialogInputError = null
            )
        }
    }

    fun confirmRescheduleAppointment() {
        val apt = _uiState.value.appointmentToReschedule ?: return
        submitAppointmentAction(
            inputText = _uiState.value.rescheduleNoteInput,
            blankError = "Vui lòng nhập ghi chú đề nghị đổi lịch.",
            maxLengthError = "Ghi chú đề nghị đổi lịch tối đa $MAX_INPUT_LENGTH ký tự.",
            successMessage = "Đã gửi đề nghị đổi lịch tới chuyên viên.",
            defaultFailureMessage = "Gửi đề nghị đổi lịch thất bại.",
            clearDialogState = { copy(appointmentToReschedule = null, rescheduleNoteInput = "") }
        ) { note ->
            repository.requestRescheduleAppointment(apt.id, note)
        }
    }

    private fun submitAppointmentAction(
        inputText: String,
        blankError: String,
        maxLengthError: String,
        successMessage: String,
        defaultFailureMessage: String,
        clearDialogState: AppointmentsUiState.() -> AppointmentsUiState,
        action: suspend (String) -> Result<Unit>
    ) {
        if (_uiState.value.isSubmittingAction) return
        val trimmed = inputText.trim()
        if (trimmed.isBlank()) {
            _uiState.update { it.copy(dialogInputError = blankError) }
            return
        }
        if (trimmed.length > MAX_INPUT_LENGTH) {
            _uiState.update { it.copy(dialogInputError = maxLengthError) }
            return
        }

        _uiState.update { it.copy(isSubmittingAction = true, dialogInputError = null, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val res = action(trimmed)
            if (res.isSuccess) {
                _uiState.update {
                    it.clearDialogState().copy(
                        dialogInputError = null,
                        isSubmittingAction = false,
                        actionSuccessMessage = successMessage
                    )
                }
                refreshAppointmentsInternal(preserveActionMessage = true)
            } else {
                _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        dialogInputError = res.exceptionOrNull()?.message ?: defaultFailureMessage
                    )
                }
                syncListsSilently()
            }
        }
    }

    fun onRateClicked(appointment: Appointment) {
        _uiState.update {
            it.copy(
                appointmentToRate = appointment,
                ratingError = null,
                actionSuccessMessage = null
            )
        }
    }

    fun dismissRatingDialog() {
        if (_uiState.value.isSubmittingRating) return
        _uiState.update {
            it.copy(appointmentToRate = null, ratingError = null)
        }
    }

    fun submitRating(stars: Int, comment: String?) {
        val apt = _uiState.value.appointmentToRate ?: return
        val aptId = apt.id.toIntOrNull() ?: return
        if (_uiState.value.isSubmittingRating) return

        _uiState.update { it.copy(isSubmittingRating = true, ratingError = null) }
        viewModelScope.launch(dispatcher) {
            ratingRepository.submitRating("APPOINTMENT", aptId, stars, comment)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmittingRating = false,
                            appointmentToRate = null,
                            ratingError = null,
                            actionSuccessMessage = "Cảm ơn bạn đã gửi đánh giá ($stars/5 sao)."
                        )
                    }
                    refreshAppointmentsInternal(preserveActionMessage = true)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isSubmittingRating = false,
                            ratingError = err.message ?: "Không thể gửi đánh giá."
                        )
                    }
                }
        }
    }

    fun clearActionMessage() {
        _uiState.update { it.copy(actionSuccessMessage = null) }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun retry() {
        loadAppointments()
    }

    private companion object {
        const val MAX_INPUT_LENGTH = 1000
    }
}
